<script setup>
import { nextTick, onMounted, reactive, ref } from 'vue'
import {
  ElDatePicker,
  ElDialog,
  ElForm,
  ElFormItem,
  ElInputNumber,
  ElMessage,
  ElMessageBox,
  ElOption,
  ElPagination,
  ElSelect,
  ElTable,
  ElTableColumn,
} from 'element-plus'
import { Delete, Edit, Plus } from '@element-plus/icons-vue'

import '@/styles/admin.css'
import {
  createShowtime,
  deleteShowtime,
  fetchAdminHalls,
  fetchAdminMovies,
  fetchAdminShowtimes,
  updateShowtime,
} from '@/api/admin'
import { resolveErrorMessage } from '@/utils/error'
import {
  formatDateTime,
  formatDuration,
  formatPrice,
  hallTypeTagType,
  showtimeStatusLabel,
  showtimeStatusTagType,
  toApiDateTimeValue,
  toDateTimeInputValue,
} from '@/utils/format'
import { unwrapData } from '@/utils/response'

const PAGE_SIZES = [10, 20, 50]

const items = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)
const loading = ref(false)

const movieOptions = ref([])
const hallOptions = ref([])
const optionsLoading = ref(false)

const dialogVisible = ref(false)
const editingId = ref(null)
const saving = ref(false)
const deletingId = ref(null)
const formRef = ref()

function createEmptyForm() {
  return {
    movieId: null,
    hallId: null,
    startTime: '',
    endTime: '',
    price: null,
  }
}

const form = reactive(createEmptyForm())

function validateStartTime(_rule, value, callback) {
  if (!value) {
    callback(new Error('请选择开始时间'))
    return
  }
  const start = new Date(String(value).replace(' ', 'T'))
  if (Number.isNaN(start.getTime()) || start.getTime() <= Date.now()) {
    callback(new Error('开始时间必须晚于当前时间'))
    return
  }
  callback()
}

function validateEndTime(_rule, value, callback) {
  if (!value) {
    callback(new Error('请选择结束时间'))
    return
  }
  const end = new Date(String(value).replace(' ', 'T'))
  if (Number.isNaN(end.getTime())) {
    callback(new Error('结束时间格式不正确'))
    return
  }
  if (form.startTime) {
    const start = new Date(String(form.startTime).replace(' ', 'T'))
    if (!Number.isNaN(start.getTime()) && end.getTime() <= start.getTime()) {
      callback(new Error('结束时间必须晚于开始时间'))
      return
    }
  }
  callback()
}

function validatePrice(_rule, value, callback) {
  if (value === null || value === undefined || value === '') {
    callback(new Error('请输入票价'))
    return
  }
  const price = Number(value)
  if (!Number.isFinite(price) || price <= 0) {
    callback(new Error('票价必须大于 0'))
    return
  }
  callback()
}

const rules = {
  movieId: [{ required: true, message: '请选择电影', trigger: 'change' }],
  hallId: [{ required: true, message: '请选择影厅', trigger: 'change' }],
  startTime: [{ required: true, validator: validateStartTime, trigger: 'change' }],
  endTime: [{ required: true, validator: validateEndTime, trigger: 'change' }],
  price: [{ required: true, validator: validatePrice, trigger: 'change' }],
}

function disablePastDate(date) {
  const today = new Date()
  today.setHours(0, 0, 0, 0)
  return date.getTime() < today.getTime()
}

function handleStartChange() {
  if (form.endTime) {
    formRef.value?.validateField('endTime').catch(() => {})
  }
}

async function loadOptions() {
  optionsLoading.value = true
  try {
    const [moviesResponse, hallsResponse] = await Promise.all([
      fetchAdminMovies({ page: 1, pageSize: 100 }),
      fetchAdminHalls({ page: 1, pageSize: 100 }),
    ])
    movieOptions.value = unwrapData(moviesResponse, '电影选项加载失败').items || []
    hallOptions.value = unwrapData(hallsResponse, '影厅选项加载失败').items || []
  } catch (error) {
    ElMessage.error(resolveErrorMessage(error, '电影或影厅选项加载失败'))
  } finally {
    optionsLoading.value = false
  }
}

async function ensureOptions() {
  if (!movieOptions.value.length || !hallOptions.value.length) {
    await loadOptions()
  }
}

async function loadShowtimes() {
  loading.value = true
  try {
    const data = unwrapData(
      await fetchAdminShowtimes({ page: page.value, pageSize: pageSize.value }),
      '场次列表加载失败',
    )
    items.value = data.items || []
    total.value = data.total || 0
    if (data.totalPages > 0 && page.value > data.totalPages) {
      page.value = data.totalPages
      await loadShowtimes()
    }
  } catch (error) {
    items.value = []
    total.value = 0
    ElMessage.error(resolveErrorMessage(error, '场次列表加载失败'))
  } finally {
    loading.value = false
  }
}

function handlePageChange(nextPage) {
  page.value = nextPage
  loadShowtimes()
}

function handleSizeChange(nextSize) {
  pageSize.value = nextSize
  page.value = 1
  loadShowtimes()
}

async function openCreate() {
  await ensureOptions()
  if (!movieOptions.value.length || !hallOptions.value.length) {
    ElMessage.warning('请先创建电影和影厅，再新增场次')
    return
  }
  editingId.value = null
  Object.assign(form, createEmptyForm())
  dialogVisible.value = true
  await nextTick()
  formRef.value?.clearValidate()
}

async function openEdit(row) {
  await ensureOptions()
  if (row.movieId && !movieOptions.value.some((movie) => movie.id === row.movieId)) {
    movieOptions.value = [
      ...movieOptions.value,
      { id: row.movieId, title: row.movieTitle, durationMinutes: null },
    ]
  }
  if (row.hallId && !hallOptions.value.some((hall) => hall.id === row.hallId)) {
    hallOptions.value = [
      ...hallOptions.value,
      {
        id: row.hallId,
        name: row.hallName,
        type: row.hallType,
        rowCount: 0,
        columnCount: 0,
      },
    ]
  }
  editingId.value = row.id
  Object.assign(form, {
    movieId: row.movieId,
    hallId: row.hallId,
    startTime: toDateTimeInputValue(row.startTime),
    endTime: toDateTimeInputValue(row.endTime),
    price: Number(row.price),
  })
  dialogVisible.value = true
  await nextTick()
  formRef.value?.clearValidate()
}

async function submitShowtime() {
  if (saving.value) {
    return
  }
  const valid = formRef.value ? await formRef.value.validate().catch(() => false) : false
  if (!valid) {
    return
  }

  saving.value = true
  const payload = {
    movieId: Number(form.movieId),
    hallId: Number(form.hallId),
    startTime: toApiDateTimeValue(form.startTime),
    endTime: toApiDateTimeValue(form.endTime),
    price: Number(form.price),
  }
  try {
    if (editingId.value) {
      await updateShowtime(editingId.value, payload)
      ElMessage.success('场次更新成功')
    } else {
      await createShowtime(payload)
      ElMessage.success('场次新增成功')
    }
    dialogVisible.value = false
    await loadShowtimes()
  } catch (error) {
    ElMessage.error(resolveErrorMessage(error, '保存场次失败'))
  } finally {
    saving.value = false
  }
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm(
      `确定删除《${row.movieTitle}》在 ${formatDateTime(row.startTime)} 的场次吗？删除后不可恢复。`,
      '删除场次',
      {
        confirmButtonText: '删除',
        cancelButtonText: '取消',
        type: 'warning',
      },
    )
  } catch {
    return
  }

  deletingId.value = row.id
  try {
    await deleteShowtime(row.id)
    ElMessage.success('场次删除成功')
    if (items.value.length === 1 && page.value > 1) {
      page.value -= 1
    }
    await loadShowtimes()
  } catch (error) {
    ElMessage.error(resolveErrorMessage(error, '删除场次失败'))
  } finally {
    deletingId.value = null
  }
}

onMounted(() => {
  loadOptions()
  loadShowtimes()
})
</script>

<template>
  <div class="admin-page">
    <div class="admin-content">
      <header class="admin-hero">
        <div>
          <p class="admin-eyebrow"><span></span> ADMIN · SHOWTIMES</p>
          <h1 class="admin-title">场次管理</h1>
          <p class="admin-subtitle">
            为电影安排影厅与放映时间；同一影厅的场次时间不能重叠，保存时会自动校验。
          </p>
        </div>
        <el-button type="primary" :icon="Plus" @click="openCreate">新增场次</el-button>
      </header>

      <section class="admin-card" aria-label="场次列表">
        <el-table
          :data="items"
          row-key="id"
          :empty-text="loading ? '正在加载场次…' : '暂无场次数据'"
          style="width: 100%"
        >
          <el-table-column label="电影" min-width="190">
            <template #default="{ row }">
              <div class="admin-table-title">
                <strong>{{ row.movieTitle }}</strong>
                <small>场次 #{{ row.id }}</small>
              </div>
            </template>
          </el-table-column>

          <el-table-column label="影厅" min-width="170">
            <template #default="{ row }">
              <div class="showtime-hall-cell">
                <span>{{ row.hallName }}</span>
                <el-tag :type="hallTypeTagType(row.hallType)" effect="dark" round size="small">
                  {{ row.hallType }}
                </el-tag>
              </div>
            </template>
          </el-table-column>

          <el-table-column label="开始时间" width="158">
            <template #default="{ row }">{{ formatDateTime(row.startTime) }}</template>
          </el-table-column>

          <el-table-column label="结束时间" width="158">
            <template #default="{ row }">{{ formatDateTime(row.endTime) }}</template>
          </el-table-column>

          <el-table-column label="票价" width="100">
            <template #default="{ row }">
              <span class="admin-price">{{ formatPrice(row.price) }}</span>
            </template>
          </el-table-column>

          <el-table-column label="状态" width="102">
            <template #default="{ row }">
              <el-tag :type="showtimeStatusTagType(row.status)" effect="dark" round size="small">
                {{ showtimeStatusLabel(row.status) }}
              </el-tag>
            </template>
          </el-table-column>

          <el-table-column label="操作" width="142">
            <template #default="{ row }">
              <el-button link type="primary" :icon="Edit" @click="openEdit(row)">编辑</el-button>
              <el-button
                link
                type="danger"
                :icon="Delete"
                :loading="deletingId === row.id"
                @click="handleDelete(row)"
              >
                删除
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

    <el-dialog
      v-model="dialogVisible"
      :title="editingId ? '编辑场次' : '新增场次'"
      width="680px"
      class="admin-dialog"
      :close-on-click-modal="false"
    >
      <el-form
        ref="formRef"
        class="admin-form"
        :model="form"
        :rules="rules"
        label-position="top"
      >
        <div class="admin-form-grid">
          <el-form-item label="电影" prop="movieId">
            <el-select
              v-model="form.movieId"
              placeholder="请选择电影"
              :loading="optionsLoading"
              filterable
            >
              <el-option
                v-for="movie in movieOptions"
                :key="movie.id"
                :label="movie.durationMinutes ? `${movie.title}（${formatDuration(movie.durationMinutes)}）` : movie.title"
                :value="movie.id"
              />
            </el-select>
          </el-form-item>
          <el-form-item label="影厅" prop="hallId">
            <el-select
              v-model="form.hallId"
              placeholder="请选择影厅"
              :loading="optionsLoading"
              filterable
            >
              <el-option
                v-for="hall in hallOptions"
                :key="hall.id"
                :label="`${hall.name}（${hall.type}）`"
                :value="hall.id"
              />
            </el-select>
          </el-form-item>
          <el-form-item label="开始时间" prop="startTime">
            <el-date-picker
              v-model="form.startTime"
              type="datetime"
              value-format="YYYY-MM-DD HH:mm:ss"
              format="YYYY-MM-DD HH:mm"
              placeholder="选择开始时间"
              :disabled-date="disablePastDate"
              @change="handleStartChange"
            />
          </el-form-item>
          <el-form-item label="结束时间" prop="endTime">
            <el-date-picker
              v-model="form.endTime"
              type="datetime"
              value-format="YYYY-MM-DD HH:mm:ss"
              format="YYYY-MM-DD HH:mm"
              placeholder="选择结束时间"
              :disabled-date="disablePastDate"
            />
          </el-form-item>
          <el-form-item label="票价（元）" prop="price">
            <el-input-number
              v-model="form.price"
              :min="0.01"
              :max="999999.99"
              :precision="2"
              :step="1"
              controls-position="right"
              placeholder="请输入票价"
            />
          </el-form-item>
          <p class="admin-form-hint">
            结束时间必须晚于开始时间；同一影厅在重叠时间段内不能安排其他场次。
          </p>
        </div>
      </el-form>

      <template #footer>
        <div class="admin-dialog__footer">
          <el-button :disabled="saving" @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" :loading="saving" @click="submitShowtime">保存</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.showtime-hall-cell {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  align-items: center;
}
</style>
