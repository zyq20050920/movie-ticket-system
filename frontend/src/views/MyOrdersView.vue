<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox, ElPagination } from 'element-plus'
import { Tickets } from '@element-plus/icons-vue'

import PosterImage from '@/components/PosterImage.vue'
import { cancelOrder, fetchMyOrders, payOrder, refundOrder } from '@/api/orders'
import { resolveErrorMessage } from '@/utils/error'
import {
  formatDateTime,
  formatPrice,
  formatSeatLabel,
  formatTime,
  orderStatusClass,
  orderStatusLabel,
} from '@/utils/format'
import { unwrapData } from '@/utils/response'

const STATUS_TABS = [
  { value: '', label: '全部' },
  { value: 'PENDING_PAYMENT', label: '待支付' },
  { value: 'PAID', label: '已支付' },
  { value: 'CANCELLED', label: '已取消' },
  { value: 'REFUNDED', label: '已退款' },
]
const PAGE_SIZE = 5

const route = useRoute()
const router = useRouter()

function normalizeStatus(value) {
  return typeof value === 'string' && STATUS_TABS.some((tab) => tab.value === value) ? value : ''
}

const statusFilter = ref(normalizeStatus(route.query.status))
const orders = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = PAGE_SIZE
const loading = ref(true)
const errorMessage = ref('')
const actionOrderId = ref(null)

let requestSequence = 0

const emptyText = computed(() =>
  statusFilter.value
    ? '当前状态下暂无订单，试试切换其他状态。'
    : '还没有订单，去电影广场挑一部喜欢的电影吧。',
)

async function loadOrders() {
  const sequence = ++requestSequence
  loading.value = true
  errorMessage.value = ''
  try {
    const params = { page: page.value, pageSize }
    if (statusFilter.value) {
      params.status = statusFilter.value
    }
    const data = unwrapData(await fetchMyOrders(params), '订单加载失败')
    if (sequence !== requestSequence) {
      return
    }
    orders.value = data.items || []
    total.value = data.total || 0
    if (data.totalPages > 0 && page.value > data.totalPages) {
      page.value = data.totalPages
      await loadOrders()
    }
  } catch (error) {
    if (sequence !== requestSequence) {
      return
    }
    orders.value = []
    total.value = 0
    errorMessage.value = resolveErrorMessage(error, '订单加载失败')
  } finally {
    if (sequence === requestSequence) {
      loading.value = false
    }
  }
}

function changeStatus(status) {
  if (actionOrderId.value || statusFilter.value === status) {
    return
  }
  statusFilter.value = status
  page.value = 1
  router.replace({ name: 'my-orders', query: status ? { status } : {} })
  loadOrders()
}

function handlePageChange(nextPage) {
  if (actionOrderId.value) {
    return
  }
  page.value = nextPage
  loadOrders()
}

function goPlaza() {
  router.push({ name: 'home' })
}

async function refreshAfterStatusChange(nextStatus) {
  const shouldMoveFilter =
    (statusFilter.value === 'PENDING_PAYMENT' &&
      (nextStatus === 'PAID' || nextStatus === 'CANCELLED')) ||
    (statusFilter.value === 'PAID' && nextStatus === 'REFUNDED')
  if (shouldMoveFilter) {
    statusFilter.value = nextStatus
    page.value = 1
    await router.replace({ name: 'my-orders', query: { status: nextStatus } })
  }
  await loadOrders()
}

async function confirmAction({ title, message, confirmButtonText }) {
  try {
    await ElMessageBox.confirm(message, title, {
      confirmButtonText,
      cancelButtonText: '取消',
      type: 'warning',
      closeOnClickModal: false,
    })
    return true
  } catch {
    return false
  }
}

async function handlePay(order) {
  if (actionOrderId.value) {
    return
  }
  const confirmed = await confirmAction({
    title: '模拟支付',
    message: `确认支付订单 ${order.orderNo}，金额 ${formatPrice(order.totalAmount)} 吗？支付成功后将生成取票码。`,
    confirmButtonText: '确认支付',
  })
  if (!confirmed) {
    return
  }

  actionOrderId.value = order.id
  try {
    const updated = unwrapData(await payOrder(order.id), '支付失败')
    ElMessage.success(`支付成功，取票码：${updated.pickupCode}`)
    await refreshAfterStatusChange('PAID')
  } catch (error) {
    ElMessage.error(resolveErrorMessage(error, '支付失败'))
    if (error?.response?.status === 409) {
      await loadOrders()
    }
  } finally {
    actionOrderId.value = null
  }
}

async function handleCancel(order) {
  if (actionOrderId.value) {
    return
  }
  const confirmed = await confirmAction({
    title: '取消订单',
    message: `确定取消订单 ${order.orderNo} 吗？取消后座位将立即释放。`,
    confirmButtonText: '取消订单',
  })
  if (!confirmed) {
    return
  }

  actionOrderId.value = order.id
  try {
    await cancelOrder(order.id)
    ElMessage.success('订单已取消，座位已释放')
    await refreshAfterStatusChange('CANCELLED')
  } catch (error) {
    ElMessage.error(resolveErrorMessage(error, '取消订单失败'))
    if (error?.response?.status === 409) {
      await loadOrders()
    }
  } finally {
    actionOrderId.value = null
  }
}

async function handleRefund(order) {
  if (actionOrderId.value) {
    return
  }
  const confirmed = await confirmAction({
    title: '模拟退款',
    message: `确认对订单 ${order.orderNo} 申请模拟退款吗？退款后座位将释放，取票码将失效。`,
    confirmButtonText: '模拟退款',
  })
  if (!confirmed) {
    return
  }

  actionOrderId.value = order.id
  try {
    await refundOrder(order.id)
    ElMessage.success('退款成功，座位已释放')
    await refreshAfterStatusChange('REFUNDED')
  } catch (error) {
    ElMessage.error(resolveErrorMessage(error, '退款失败'))
    if (error?.response?.status === 409) {
      await loadOrders()
    }
  } finally {
    actionOrderId.value = null
  }
}

onMounted(loadOrders)
</script>

<template>
  <div class="orders-page">
    <div class="orders-content">
      <header class="orders-hero">
        <div>
          <p class="eyebrow"><span></span> MY TICKETS</p>
          <h1>我的订单</h1>
          <p class="orders-subtitle">
            查看订单进度与取票码，继续支付、取消或申请模拟退款。
          </p>
        </div>
        <div class="orders-hero__side">
          <div class="orders-total" aria-live="polite">
            <strong>{{ total }}</strong>
            <span>笔订单</span>
          </div>
          <el-button @click="goPlaza">去选电影</el-button>
        </div>
      </header>

      <div class="order-tabs" role="tablist" aria-label="订单状态筛选">
        <button
          v-for="tab in STATUS_TABS"
          :key="tab.value"
          type="button"
          role="tab"
          class="order-tab"
          :class="{ 'is-active': statusFilter === tab.value }"
          :aria-selected="statusFilter === tab.value"
          :disabled="Boolean(actionOrderId)"
          @click="changeStatus(tab.value)"
        >
          {{ tab.label }}
        </button>
      </div>

      <div v-if="loading" class="orders-state" role="status">
        <span class="orders-spinner"></span>
        <p>正在加载订单…</p>
      </div>

      <div v-else-if="errorMessage" class="orders-state orders-state--error" role="alert">
        <p>{{ errorMessage }}</p>
        <el-button type="primary" @click="loadOrders">重新加载</el-button>
      </div>

      <div v-else-if="!orders.length" class="orders-state">
        <el-icon :size="34"><Tickets /></el-icon>
        <p>{{ emptyText }}</p>
        <el-button v-if="statusFilter" @click="changeStatus('')">查看全部订单</el-button>
        <el-button v-else type="primary" @click="goPlaza">去电影广场</el-button>
      </div>

      <template v-else>
        <div class="order-list">
          <article v-for="order in orders" :key="order.id" class="order-card">
            <header class="order-card__head">
              <div class="order-card__no">
                <span class="order-ticket-mark">E-TICKET</span>
                <span>订单号</span>
                <strong>{{ order.orderNo }}</strong>
              </div>
              <span class="order-status" :class="orderStatusClass(order.status)">
                {{ orderStatusLabel(order.status) }}
              </span>
            </header>

            <div class="order-card__body">
              <div class="order-poster">
                <PosterImage
                  :src="order.moviePosterUrl"
                  :alt="`${order.movieTitle} 海报`"
                  :title="order.movieTitle"
                />
              </div>

              <div class="order-info">
                <h2>{{ order.movieTitle }}</h2>
                <p class="order-info__meta">{{ order.hallName }} · {{ order.hallType }}</p>
                <p class="order-info__meta">
                  {{ formatDateTime(order.startTime) }} - {{ formatTime(order.endTime) }}
                </p>
                <div class="order-info__seats">
                  <span>座位</span>
                  <div>
                    <span
                      v-for="seat in order.seats"
                      :key="`${seat.rowNo}:${seat.colNo}`"
                      class="order-seat-chip"
                    >
                      {{ formatSeatLabel(seat.rowNo, seat.colNo) }}
                    </span>
                  </div>
                </div>
              </div>

              <div class="order-detail">
                <div class="order-amount">
                  <span>订单金额</span>
                  <strong>{{ formatPrice(order.totalAmount) }}</strong>
                </div>
                <div class="order-code">
                  <span>取票码</span>
                  <template v-if="order.pickupCode">
                    <strong
                      class="order-code__value"
                      :class="{ 'is-invalid': order.status === 'REFUNDED' }"
                    >
                      {{ order.pickupCode }}
                    </strong>
                    <small v-if="order.status === 'REFUNDED'">已失效</small>
                  </template>
                  <em v-else>
                    {{ order.status === 'PENDING_PAYMENT' ? '支付后生成' : '未出票' }}
                  </em>
                </div>
              </div>
            </div>

            <footer class="order-card__foot">
              <div class="order-times">
                <span>下单 {{ formatDateTime(order.createdAt) }}</span>
                <span v-if="order.paidAt">支付 {{ formatDateTime(order.paidAt) }}</span>
                <span v-if="order.refundedAt">退款 {{ formatDateTime(order.refundedAt) }}</span>
              </div>

              <div class="order-actions">
                <template v-if="order.status === 'PENDING_PAYMENT'">
                  <el-button
                    type="primary"
                    :loading="actionOrderId === order.id"
                    :disabled="actionOrderId !== null && actionOrderId !== order.id"
                    @click="handlePay(order)"
                  >
                    继续支付
                  </el-button>
                  <el-button :disabled="actionOrderId !== null" @click="handleCancel(order)">
                    取消订单
                  </el-button>
                </template>
                <template v-else-if="order.status === 'PAID'">
                  <el-button
                    type="danger"
                    plain
                    :loading="actionOrderId === order.id"
                    :disabled="actionOrderId !== null && actionOrderId !== order.id"
                    @click="handleRefund(order)"
                  >
                    模拟退款
                  </el-button>
                </template>
              </div>
            </footer>
          </article>
        </div>

        <div class="orders-pagination">
          <el-pagination
            background
            layout="prev, pager, next"
            :total="total"
            :page-size="pageSize"
            :current-page="page"
            @current-change="handlePageChange"
          />
        </div>
      </template>
    </div>
  </div>
</template>

<style scoped>
.orders-page {
  position: relative;
  min-height: 100vh;
  padding: 0 clamp(20px, 5vw, 48px) 64px;
  overflow: hidden;
  color: #f2ece0;
  background:
    radial-gradient(circle at 86% 2%, rgba(229, 173, 75, 0.13), transparent 28rem),
    radial-gradient(circle at 4% 40%, rgba(150, 40, 52, 0.14), transparent 26rem),
    linear-gradient(180deg, #080b12 0%, #0b0f18 46%, #080b12 100%);
}

.orders-page::before {
  position: absolute;
  inset: 0;
  pointer-events: none;
  content: '';
  background-image:
    linear-gradient(rgba(255, 255, 255, 0.024) 1px, transparent 1px),
    linear-gradient(90deg, rgba(255, 255, 255, 0.024) 1px, transparent 1px);
  background-size: 72px 72px;
  -webkit-mask-image: linear-gradient(180deg, rgba(0, 0, 0, 0.55), transparent 55%);
  mask-image: linear-gradient(180deg, rgba(0, 0, 0, 0.55), transparent 55%);
}

.orders-content {
  position: relative;
  z-index: 1;
  max-width: 1180px;
  padding-top: clamp(32px, 4.5vw, 54px);
  margin: 0 auto;
}

.orders-hero {
  display: flex;
  flex-wrap: wrap;
  gap: 18px 28px;
  align-items: flex-end;
  justify-content: space-between;
  margin-bottom: 22px;
}

.eyebrow {
  display: flex;
  gap: 10px;
  align-items: center;
  margin: 0 0 10px;
  font-size: 11px;
  font-weight: 700;
  letter-spacing: 0.2em;
  color: var(--gold);
}

.eyebrow span {
  width: 26px;
  height: 1px;
  background: currentColor;
  opacity: 0.75;
}

.orders-hero h1 {
  margin: 0;
  font-family: var(--font-serif);
  font-size: clamp(34px, 4vw, 50px);
  font-weight: 700;
  line-height: 1.16;
  color: #f9f4e9;
}

.orders-subtitle {
  max-width: 620px;
  margin: 12px 0 0;
  font-size: 14px;
  line-height: 1.8;
  color: var(--muted);
}

.orders-hero__side {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
  align-items: center;
}

.orders-total {
  display: flex;
  gap: 7px;
  align-items: baseline;
  color: var(--faint);
}

.orders-total strong {
  font-family: Georgia, serif;
  font-size: 38px;
  font-weight: 400;
  line-height: 1;
  color: var(--gold);
}

.orders-total span {
  font-size: 13px;
}

.order-tabs {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 22px;
}

.order-tab {
  padding: 8px 14px;
  font-family: inherit;
  font-size: 13px;
  color: #b9c3d2;
  cursor: pointer;
  background: rgba(255, 255, 255, 0.035);
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 999px;
  transition:
    color 0.2s ease,
    background 0.2s ease,
    border-color 0.2s ease;
}

.order-tab:hover:not(:disabled) {
  color: #f0d59d;
  border-color: rgba(240, 195, 106, 0.28);
}

.order-tab.is-active {
  font-weight: 700;
  color: #1a1307;
  background: linear-gradient(180deg, #f0c573, #d7a94f);
  border-color: #f0c573;
}

.order-tab:disabled {
  cursor: wait;
  opacity: 0.65;
}

.orders-state {
  display: flex;
  flex-direction: column;
  gap: 14px;
  align-items: center;
  justify-content: center;
  min-height: 320px;
  padding: 40px 24px;
  color: var(--muted);
  text-align: center;
  background: rgba(255, 255, 255, 0.025);
  border: 1px dashed rgba(255, 255, 255, 0.12);
  border-radius: 20px;
}

.orders-state p {
  max-width: 460px;
  margin: 0;
  font-size: 14px;
  line-height: 1.8;
}

.orders-state--error {
  border-color: rgba(232, 127, 114, 0.28);
}

.orders-spinner {
  width: 30px;
  height: 30px;
  border: 2px solid rgba(255, 255, 255, 0.14);
  border-top-color: var(--gold);
  border-radius: 50%;
  animation: orders-spin 0.8s linear infinite;
}

.order-list {
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.order-card {
  position: relative;
  overflow: hidden;
  background:
    radial-gradient(circle at 100% 0, rgba(240, 195, 106, 0.06), transparent 15rem),
    linear-gradient(160deg, rgba(24, 30, 43, 0.94), rgba(11, 15, 23, 0.97));
  border: 1px solid rgba(255, 255, 255, 0.09);
  border-radius: 20px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.24);
}

.order-card__head {
  display: flex;
  flex-wrap: wrap;
  gap: 10px 18px;
  align-items: center;
  justify-content: space-between;
  padding: 16px 22px;
  background: rgba(255, 255, 255, 0.02);
  border-bottom: 1px solid rgba(255, 255, 255, 0.07);
}

.order-card__no {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  row-gap: 4px;
  align-items: baseline;
  font-size: 12px;
  color: var(--faint);
}

.order-ticket-mark {
  padding: 3px 7px;
  font-size: 9px;
  font-weight: 700;
  line-height: 1;
  letter-spacing: 0.12em;
  color: #1a1307;
  background: linear-gradient(180deg, #f0c573, #d7a94f);
  border-radius: 999px;
}

.order-card__no strong {
  font-family: ui-monospace, SFMono-Regular, Menlo, Consolas, monospace;
  font-size: 13px;
  font-weight: 600;
  letter-spacing: 0.05em;
  color: #cdd6e2;
}

.order-card__body {
  display: grid;
  grid-template-columns: 86px minmax(0, 1fr) minmax(230px, 270px);
  gap: 20px;
  align-items: center;
  padding: 20px 22px;
}

.order-poster {
  width: 86px;
  height: 126px;
  overflow: hidden;
  background: #0b111a;
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 9px;
}

.order-info h2 {
  margin: 0 0 10px;
  overflow-wrap: anywhere;
  font-family: var(--font-serif);
  font-size: 24px;
  font-weight: 700;
  line-height: 1.35;
  color: #f5efe3;
}

.order-info__meta {
  margin: 5px 0;
  font-size: 13px;
  line-height: 1.7;
  color: var(--muted);
}

.order-info__seats {
  display: flex;
  gap: 12px;
  align-items: flex-start;
  margin-top: 14px;
  font-size: 12px;
  color: var(--faint);
}

.order-info__seats > span {
  flex: 0 0 auto;
  padding-top: 3px;
}

.order-info__seats > div {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}

.order-detail {
  display: flex;
  flex-direction: column;
  gap: 16px;
  padding-left: 20px;
  border-left: 1px dashed rgba(255, 255, 255, 0.12);
}

.order-amount,
.order-code {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.order-code {
  padding: 11px 13px;
  background: rgba(240, 195, 106, 0.06);
  border: 1px solid rgba(240, 195, 106, 0.18);
  border-radius: 12px;
}

.order-amount span,
.order-code span {
  font-size: 11px;
  letter-spacing: 0.04em;
  color: var(--faint);
}

.order-amount strong {
  font-family: Georgia, serif;
  font-size: 27px;
  font-weight: 600;
  line-height: 1.2;
  color: #ffd58a;
}

.order-code__value {
  font-family: ui-monospace, SFMono-Regular, Menlo, Consolas, monospace;
  font-size: 25px;
  font-weight: 700;
  line-height: 1.15;
  letter-spacing: 0.06em;
  color: #ffd58a;
  overflow-wrap: anywhere;
}

.order-code__value.is-invalid {
  color: #8e99aa;
  text-decoration: line-through;
}

.order-card__head .order-status {
  font-size: 12px;
}

.order-code small {
  font-size: 11px;
  color: var(--faint);
}

.order-code em {
  font-size: 13px;
  font-style: normal;
  color: var(--faint);
}

.order-card__foot {
  position: relative;
  display: flex;
  flex-wrap: wrap;
  gap: 14px 20px;
  align-items: center;
  justify-content: space-between;
  padding: 14px 22px 18px;
  background: rgba(255, 255, 255, 0.012);
  border-top: 1px dashed rgba(255, 255, 255, 0.14);
}

.order-times {
  display: flex;
  flex-wrap: wrap;
  gap: 6px 16px;
  font-size: 12px;
  color: var(--faint);
}

.order-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  align-items: center;
}

.order-actions .el-button + .el-button {
  margin-left: 0;
}

.orders-pagination {
  display: flex;
  justify-content: center;
  margin-top: 28px;
}

@keyframes orders-spin {
  to {
    transform: rotate(360deg);
  }
}

@media (max-width: 900px) {
  .order-card__body {
    grid-template-columns: 78px minmax(0, 1fr);
  }

  .order-poster {
    width: 78px;
    height: 114px;
  }

  .order-detail {
    grid-column: 1 / -1;
    flex-direction: row;
    flex-wrap: wrap;
    gap: 16px 40px;
    justify-content: space-between;
    padding: 16px 0 0;
    margin-top: 2px;
    border-top: 1px dashed rgba(255, 255, 255, 0.12);
    border-left: none;
  }
}

@media (max-width: 620px) {
  .orders-page {
    padding: 0 18px 48px;
  }

  .orders-hero {
    align-items: flex-start;
  }

  .orders-hero__side {
    width: 100%;
    justify-content: space-between;
  }

  .order-card__head {
    align-items: flex-start;
    padding: 14px 16px;
  }

  .order-card__body {
    grid-template-columns: 64px minmax(0, 1fr);
    gap: 14px;
    padding: 16px;
  }

  .order-poster {
    width: 64px;
    height: 96px;
  }

  .order-info h2 {
    font-size: 21px;
  }

  .order-card__foot {
    padding: 14px 16px 16px;
  }

  .order-actions {
    width: 100%;
  }

  .order-actions .el-button {
    flex: 1;
  }
}

@media (prefers-reduced-motion: reduce) {
  .orders-page *,
  .orders-page *::before,
  .orders-page *::after {
    animation-duration: 0.01ms !important;
    transition-duration: 0.01ms !important;
  }
}
</style>
