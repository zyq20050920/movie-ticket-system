<script setup>
import { onMounted, ref } from 'vue'
import {
  ElInput,
  ElMessage,
  ElOption,
  ElPagination,
  ElSelect,
  ElTable,
  ElTableColumn,
} from 'element-plus'
import { Refresh, Search } from '@element-plus/icons-vue'

import '@/styles/admin.css'
import { fetchAdminOrders } from '@/api/orders'
import { resolveErrorMessage } from '@/utils/error'
import {
  formatDateTime,
  formatPrice,
  formatSeatLabel,
  orderStatusClass,
  orderStatusLabel,
} from '@/utils/format'
import { unwrapData } from '@/utils/response'

const PAGE_SIZES = [10, 20, 50]
const STATUS_OPTIONS = [
  { value: '', label: '全部状态' },
  { value: 'PENDING_PAYMENT', label: '待支付' },
  { value: 'PAID', label: '已支付' },
  { value: 'CANCELLED', label: '已取消' },
  { value: 'REFUNDED', label: '已退款' },
]

const items = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)
const statusFilter = ref('')
const keyword = ref('')
const loading = ref(false)
const errorMessage = ref('')

let requestSequence = 0

async function loadOrders() {
  const sequence = ++requestSequence
  loading.value = true
  errorMessage.value = ''
  try {
    const params = { page: page.value, pageSize: pageSize.value }
    if (statusFilter.value) {
      params.status = statusFilter.value
    }
    if (keyword.value.trim()) {
      params.keyword = keyword.value.trim()
    }
    const data = unwrapData(await fetchAdminOrders(params), '订单列表加载失败')
    if (sequence !== requestSequence) {
      return
    }
    items.value = data.items || []
    total.value = data.total || 0
    if (data.totalPages > 0 && page.value > data.totalPages) {
      page.value = data.totalPages
      await loadOrders()
    }
  } catch (error) {
    if (sequence !== requestSequence) {
      return
    }
    items.value = []
    total.value = 0
    errorMessage.value = resolveErrorMessage(error, '订单列表加载失败')
    ElMessage.error(errorMessage.value)
  } finally {
    if (sequence === requestSequence) {
      loading.value = false
    }
  }
}

function handleSearch() {
  page.value = 1
  loadOrders()
}

function handleReset() {
  statusFilter.value = ''
  keyword.value = ''
  page.value = 1
  loadOrders()
}

function handlePageChange(nextPage) {
  page.value = nextPage
  loadOrders()
}

function handleSizeChange(nextSize) {
  pageSize.value = nextSize
  page.value = 1
  loadOrders()
}

onMounted(loadOrders)
</script>

<template>
  <div class="admin-page">
    <div class="admin-content">
      <header class="admin-hero">
        <div>
          <p class="admin-eyebrow"><span></span> ADMIN · ORDERS</p>
          <h1 class="admin-title">订单监控</h1>
          <p class="admin-subtitle">
            查看全部订单，支持按状态及订单号、用户、电影关键字筛选。
          </p>
        </div>
      </header>

      <div class="admin-toolbar">
        <el-input
          v-model="keyword"
          class="admin-search"
          :prefix-icon="Search"
          placeholder="订单号 / 用户 / 电影关键字"
          clearable
          maxlength="100"
          @keyup.enter="handleSearch"
          @clear="handleSearch"
        />
        <el-select
          v-model="statusFilter"
          class="admin-filter-select"
          placeholder="全部状态"
          @change="handleSearch"
        >
          <el-option
            v-for="item in STATUS_OPTIONS"
            :key="item.value"
            :label="item.label"
            :value="item.value"
          />
        </el-select>
        <div class="admin-toolbar__actions">
          <el-button type="primary" :icon="Search" @click="handleSearch">搜索</el-button>
          <el-button :icon="Refresh" @click="handleReset">重置</el-button>
        </div>
        <span class="admin-toolbar__count">共 {{ total }} 笔订单</span>
      </div>

      <section v-if="errorMessage" class="admin-card admin-error-panel" role="alert">
        <p>{{ errorMessage }}</p>
        <el-button type="primary" @click="loadOrders">重新加载</el-button>
      </section>

      <section v-else class="admin-card" aria-label="全部订单列表">
        <el-table
          :data="items"
          row-key="id"
          :empty-text="loading ? '正在加载订单…' : '暂无订单数据'"
          style="width: 100%"
        >
          <el-table-column label="订单号" min-width="190">
            <template #default="{ row }">
              <div class="admin-table-title">
                <strong>{{ row.orderNo }}</strong>
                <small>{{ formatDateTime(row.createdAt) }} 下单</small>
                <small v-if="row.paidAt">{{ formatDateTime(row.paidAt) }} 支付</small>
                <small v-else>尚未支付</small>
              </div>
            </template>
          </el-table-column>

          <el-table-column label="用户" width="132">
            <template #default="{ row }">
              <div class="admin-table-title">
                <strong>{{ row.nickname }}</strong>
                <small>{{ row.username }}</small>
              </div>
            </template>
          </el-table-column>

          <el-table-column label="电影 / 影厅" min-width="200">
            <template #default="{ row }">
              <div class="admin-table-title">
                <strong>{{ row.movieTitle }}</strong>
                <small>{{ row.hallName }} · {{ row.hallType }}</small>
              </div>
            </template>
          </el-table-column>

          <el-table-column label="场次时间" width="150">
            <template #default="{ row }">{{ formatDateTime(row.startTime) }}</template>
          </el-table-column>

          <el-table-column label="座位" min-width="150">
            <template #default="{ row }">
              <div class="admin-order-seats">
                <span
                  v-for="seat in row.seats"
                  :key="`${seat.rowNo}:${seat.colNo}`"
                  class="order-seat-chip"
                >
                  {{ formatSeatLabel(seat.rowNo, seat.colNo) }}
                </span>
              </div>
            </template>
          </el-table-column>

          <el-table-column label="金额" width="100">
            <template #default="{ row }">
              <span class="admin-price">{{ formatPrice(row.totalAmount) }}</span>
            </template>
          </el-table-column>

          <el-table-column label="状态" width="132">
            <template #default="{ row }">
              <span class="order-status" :class="orderStatusClass(row.status)">
                {{ orderStatusLabel(row.status) }}
              </span>
            </template>
          </el-table-column>

          <el-table-column label="取票码" width="128">
            <template #default="{ row }">
              <span
                v-if="row.pickupCode"
                class="admin-pickup-code"
                :class="{ 'is-invalid': row.status === 'REFUNDED' }"
              >
                {{ row.pickupCode }}
              </span>
              <span v-else class="admin-muted">—</span>
            </template>
          </el-table-column>
        </el-table>

        <div class="admin-pagination">
          <el-pagination
            background
            layout="total, sizes, prev, pager, next"
            :total="total"
            :page-sizes="PAGE_SIZES"
            :page-size="pageSize"
            :current-page="page"
            @current-change="handlePageChange"
            @size-change="handleSizeChange"
          />
        </div>
      </section>
    </div>
  </div>
</template>

<style scoped>
.admin-order-seats {
  display: flex;
  flex-wrap: wrap;
  gap: 5px;
}

.admin-pickup-code {
  font-family: ui-monospace, SFMono-Regular, Menlo, Consolas, monospace;
  font-size: 13px;
  font-weight: 600;
  letter-spacing: 0.06em;
  color: #e7dcc5;
  white-space: nowrap;
}

.admin-pickup-code.is-invalid {
  color: #7d8899;
  text-decoration: line-through;
}

.admin-muted {
  color: var(--faint);
}

.admin-error-panel {
  display: flex;
  flex-direction: column;
  gap: 14px;
  align-items: center;
  justify-content: center;
  min-height: 260px;
  padding: 40px 24px;
  color: var(--muted);
  text-align: center;
}

.admin-error-panel p {
  margin: 0;
  font-size: 14px;
}
</style>
