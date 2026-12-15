<script setup>
import { computed, onMounted, ref } from 'vue'
import {
  ElInput,
  ElMessage,
  ElMessageBox,
  ElOption,
  ElPagination,
  ElSelect,
  ElTable,
  ElTableColumn,
} from 'element-plus'
import { Refresh, Search } from '@element-plus/icons-vue'

import '@/styles/admin.css'
import { fetchAdminUsers, updateUserStatus } from '@/api/admin'
import { resolveErrorMessage } from '@/utils/error'
import { formatDateTime, userRoleLabel, userStatusLabel } from '@/utils/format'
import { unwrapData } from '@/utils/response'
import { useAuthStore } from '@/stores/auth'

const PAGE_SIZES = [10, 20, 50]
const ROLE_OPTIONS = [
  { value: '', label: '全部角色' },
  { value: 'USER', label: '普通用户' },
  { value: 'ADMIN', label: '管理员' },
]
const STATUS_OPTIONS = [
  { value: '', label: '全部状态' },
  { value: 'ACTIVE', label: '启用' },
  { value: 'DISABLED', label: '已禁用' },
]

const authStore = useAuthStore()

const items = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)
const keyword = ref('')
const roleFilter = ref('')
const statusFilter = ref('')
const loading = ref(false)
const errorMessage = ref('')
const actionUserId = ref(null)

let requestSequence = 0

const currentUsername = computed(() => authStore.user?.username || '')

function isCurrentUser(row) {
  return row.username === currentUsername.value
}

async function loadUsers() {
  const sequence = ++requestSequence
  loading.value = true
  errorMessage.value = ''
  try {
    const params = { page: page.value, pageSize: pageSize.value }
    if (keyword.value.trim()) {
      params.keyword = keyword.value.trim()
    }
    if (roleFilter.value) {
      params.role = roleFilter.value
    }
    if (statusFilter.value) {
      params.status = statusFilter.value
    }
    const data = unwrapData(await fetchAdminUsers(params), '用户列表加载失败')
    if (sequence !== requestSequence) {
      return
    }
    items.value = data.items || []
    total.value = data.total || 0
    if (data.totalPages > 0 && page.value > data.totalPages) {
      page.value = data.totalPages
      await loadUsers()
    }
  } catch (error) {
    if (sequence !== requestSequence) {
      return
    }
    items.value = []
    total.value = 0
    errorMessage.value = resolveErrorMessage(error, '用户列表加载失败')
    ElMessage.error(errorMessage.value)
  } finally {
    if (sequence === requestSequence) {
      loading.value = false
    }
  }
}

function handleSearch() {
  page.value = 1
  loadUsers()
}

function handleReset() {
  keyword.value = ''
  roleFilter.value = ''
  statusFilter.value = ''
  page.value = 1
  loadUsers()
}

function handlePageChange(nextPage) {
  if (actionUserId.value) {
    return
  }
  page.value = nextPage
  loadUsers()
}

function handleSizeChange(nextSize) {
  if (actionUserId.value) {
    return
  }
  pageSize.value = nextSize
  page.value = 1
  loadUsers()
}

async function handleStatusAction(row) {
  if (actionUserId.value || row.role === 'ADMIN') {
    return
  }
  const targetStatus = row.status === 'ACTIVE' ? 'DISABLED' : 'ACTIVE'
  const actionLabel = targetStatus === 'DISABLED' ? '禁用' : '启用'
  const message =
    targetStatus === 'DISABLED'
      ? `禁用后该账号将无法登录，已有会话也会失效。确定禁用账号「${row.username}」吗？`
      : `启用后该账号可以重新登录。确定启用账号「${row.username}」吗？`
  try {
    await ElMessageBox.confirm(message, `${actionLabel}用户`, {
      confirmButtonText: actionLabel,
      cancelButtonText: '取消',
      type: 'warning',
      closeOnClickModal: false,
    })
  } catch {
    return
  }

  actionUserId.value = row.id
  try {
    await updateUserStatus(row.id, targetStatus)
    ElMessage.success(
      targetStatus === 'DISABLED'
        ? `已禁用账号 ${row.username}`
        : `已启用账号 ${row.username}`,
    )
    await loadUsers()
  } catch (error) {
    ElMessage.error(resolveErrorMessage(error, `${actionLabel}用户失败`))
    if (error?.response?.status === 403) {
      await loadUsers()
    }
  } finally {
    actionUserId.value = null
  }
}

onMounted(loadUsers)
</script>

<template>
  <div class="admin-page">
    <div class="admin-content">
      <header class="admin-hero">
        <div>
          <p class="admin-eyebrow"><span></span> ADMIN · USERS</p>
          <h1 class="admin-title">用户管理</h1>
          <p class="admin-subtitle">
            管理普通用户的启用与禁用；当前登录账号与其他管理员账号受保护。
          </p>
        </div>
      </header>

      <div class="admin-toolbar">
        <el-input
          v-model="keyword"
          class="admin-search"
          :prefix-icon="Search"
          placeholder="搜索账号或昵称"
          clearable
          maxlength="50"
          @keyup.enter="handleSearch"
          @clear="handleSearch"
        />
        <el-select
          v-model="roleFilter"
          class="admin-filter-select"
          placeholder="全部角色"
          @change="handleSearch"
        >
          <el-option
            v-for="item in ROLE_OPTIONS"
            :key="item.value"
            :label="item.label"
            :value="item.value"
          />
        </el-select>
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
        <span class="admin-toolbar__count">共 {{ total }} 个用户</span>
      </div>

      <section v-if="errorMessage" class="admin-card admin-error-panel" role="alert">
        <p>{{ errorMessage }}</p>
        <el-button type="primary" @click="loadUsers">重新加载</el-button>
      </section>

      <section v-else class="admin-card" aria-label="用户列表">
        <el-table
          :data="items"
          row-key="id"
          :empty-text="loading ? '正在加载用户…' : '暂无用户数据'"
          style="width: 100%"
        >
          <el-table-column label="账号" min-width="170">
            <template #default="{ row }">
              <div class="admin-table-title">
                <strong>{{ row.username }}</strong>
                <small v-if="isCurrentUser(row)">当前登录账号</small>
                <small v-else>ID #{{ row.id }}</small>
              </div>
            </template>
          </el-table-column>

          <el-table-column label="昵称" min-width="170">
            <template #default="{ row }">
              <div class="admin-table-title">
                <strong>{{ row.nickname }}</strong>
              </div>
            </template>
          </el-table-column>

          <el-table-column label="角色" width="120">
            <template #default="{ row }">
              <el-tag
                :type="row.role === 'ADMIN' ? 'warning' : 'info'"
                effect="dark"
                round
                size="small"
              >
                {{ userRoleLabel(row.role) }}
              </el-tag>
            </template>
          </el-table-column>

          <el-table-column label="状态" width="120">
            <template #default="{ row }">
              <el-tag
                :type="row.status === 'ACTIVE' ? 'success' : 'danger'"
                effect="dark"
                round
                size="small"
              >
                {{ userStatusLabel(row.status) }}
              </el-tag>
            </template>
          </el-table-column>

          <el-table-column label="创建时间" width="170">
            <template #default="{ row }">{{ formatDateTime(row.createdAt) }}</template>
          </el-table-column>

          <el-table-column label="操作" width="150">
            <template #default="{ row }">
              <span v-if="row.role === 'ADMIN'" class="admin-protected">管理员账号</span>
              <el-button
                v-else-if="row.status === 'ACTIVE'"
                link
                type="danger"
                :loading="actionUserId === row.id"
                :disabled="actionUserId !== null && actionUserId !== row.id"
                @click="handleStatusAction(row)"
              >
                禁用
              </el-button>
              <el-button
                v-else
                link
                type="primary"
                :loading="actionUserId === row.id"
                :disabled="actionUserId !== null && actionUserId !== row.id"
                @click="handleStatusAction(row)"
              >
                启用
              </el-button>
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
.admin-protected {
  font-size: 12px;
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
