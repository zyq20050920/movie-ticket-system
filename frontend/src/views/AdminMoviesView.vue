<script setup>
import { nextTick, onMounted, reactive, ref } from 'vue'
import {
  ElDatePicker,
  ElDialog,
  ElForm,
  ElFormItem,
  ElInput,
  ElInputNumber,
  ElMessage,
  ElOption,
  ElPagination,
  ElSelect,
  ElTable,
  ElTableColumn,
} from 'element-plus'
import { Edit, Plus, Refresh, Search } from '@element-plus/icons-vue'

import '@/styles/admin.css'
import {
  createMovie,
  fetchAdminMovies,
  updateMovie,
  updateMovieStatus,
} from '@/api/admin'
import PosterImage from '@/components/PosterImage.vue'
import { resolveErrorMessage } from '@/utils/error'
import { formatDuration } from '@/utils/format'
import { unwrapData } from '@/utils/response'

const PAGE_SIZES = [8, 12, 20]
const STATUS_OPTIONS = ['热映', '即将上映', '已下架']

const items = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(8)
const keyword = ref('')
const statusFilter = ref('')
const loading = ref(false)

const statusUpdatingId = ref(null)
const dialogVisible = ref(false)
const editingId = ref(null)
const saving = ref(false)
const formRef = ref()

function createEmptyForm() {
  return {
    title: '',
    director: '',
    actors: '',
    genre: '',
    durationMinutes: 120,
    rating: 8.0,
    posterUrl: '',
    description: '',
    releaseDate: '',
    status: '即将上映',
  }
}

const form = reactive(createEmptyForm())

const rules = {
  title: [
    { required: true, message: '请输入片名', trigger: 'blur' },
    { max: 100, message: '片名不能超过 100 个字符', trigger: 'blur' },
  ],
  director: [
    { required: true, message: '请输入导演', trigger: 'blur' },
    { max: 100, message: '导演不能超过 100 个字符', trigger: 'blur' },
  ],
  actors: [
    { required: true, message: '请输入主演', trigger: 'blur' },
    { max: 500, message: '主演不能超过 500 个字符', trigger: 'blur' },
  ],
  genre: [
    { required: true, message: '请输入类型', trigger: 'blur' },
    { max: 100, message: '类型不能超过 100 个字符', trigger: 'blur' },
  ],
  durationMinutes: [{ required: true, message: '请输入时长', trigger: 'change' }],
  rating: [{ required: true, message: '请输入评分', trigger: 'change' }],
  releaseDate: [{ required: true, message: '请选择上映日期', trigger: 'change' }],
  posterUrl: [
    { required: true, message: '请输入海报地址', trigger: 'blur' },
    { max: 500, message: '海报地址不能超过 500 个字符', trigger: 'blur' },
  ],
  status: [{ required: true, message: '请选择上映状态', trigger: 'change' }],
  description: [
    { required: true, message: '请输入简介', trigger: 'blur' },
    { max: 5000, message: '简介不能超过 5000 个字符', trigger: 'blur' },
  ],
}

async function loadMovies() {
  loading.value = true
  try {
    const params = {
      page: page.value,
      pageSize: pageSize.value,
    }
    if (keyword.value.trim()) params.keyword = keyword.value.trim()
    if (statusFilter.value) params.status = statusFilter.value

    const data = unwrapData(await fetchAdminMovies(params), '电影列表加载失败')
    items.value = data.items || []
    total.value = data.total || 0
    if (data.totalPages > 0 && page.value > data.totalPages) {
      page.value = data.totalPages
      await loadMovies()
    }
  } catch (error) {
    items.value = []
    total.value = 0
    ElMessage.error(resolveErrorMessage(error, '电影列表加载失败'))
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  page.value = 1
  loadMovies()
}

function handleReset() {
  keyword.value = ''
  statusFilter.value = ''
  page.value = 1
  loadMovies()
}

function handlePageChange(nextPage) {
  page.value = nextPage
  loadMovies()
}

function handleSizeChange(nextSize) {
  pageSize.value = nextSize
  page.value = 1
  loadMovies()
}

async function handleStatusChange(row, nextStatus) {
  if (statusUpdatingId.value || nextStatus === row.status) {
    return
  }
  statusUpdatingId.value = row.id
  try {
    await updateMovieStatus(row.id, nextStatus)
    ElMessage.success('电影状态已更新')
    await loadMovies()
  } catch (error) {
    ElMessage.error(resolveErrorMessage(error, '状态更新失败'))
  } finally {
    statusUpdatingId.value = null
  }
}

async function openCreate() {
  editingId.value = null
  Object.assign(form, createEmptyForm())
  dialogVisible.value = true
  await nextTick()
  formRef.value?.clearValidate()
}

async function openEdit(row) {
  editingId.value = row.id
  Object.assign(form, {
    title: row.title,
    director: row.director,
    actors: row.actors,
    genre: row.genre,
    durationMinutes: Number(row.durationMinutes),
    rating: Number(row.rating),
    posterUrl: row.posterUrl,
    description: row.description,
    releaseDate: row.releaseDate,
    status: row.status,
  })
  dialogVisible.value = true
  await nextTick()
  formRef.value?.clearValidate()
}

async function submitMovie() {
  if (saving.value) {
    return
  }
  const valid = formRef.value ? await formRef.value.validate().catch(() => false) : false
  if (!valid) {
    return
  }

  saving.value = true
  const payload = {
    ...form,
    durationMinutes: Number(form.durationMinutes),
    rating: Number(form.rating),
  }
  try {
    if (editingId.value) {
      await updateMovie(editingId.value, payload)
      ElMessage.success('电影更新成功')
    } else {
      await createMovie(payload)
      ElMessage.success('电影新增成功')
    }
    dialogVisible.value = false
    await loadMovies()
  } catch (error) {
    ElMessage.error(resolveErrorMessage(error, '保存电影失败'))
  } finally {
    saving.value = false
  }
}

onMounted(loadMovies)
</script>

<template>
  <div class="admin-page">
    <div class="admin-content">
      <header class="admin-hero">
        <div>
          <p class="admin-eyebrow"><span></span> ADMIN · MOVIES</p>
          <h1 class="admin-title">电影管理</h1>
          <p class="admin-subtitle">
            维护电影资料、上映状态与展示信息；新电影会立即出现在电影广场。
          </p>
        </div>
        <el-button type="primary" :icon="Plus" @click="openCreate">新增电影</el-button>
      </header>

      <div class="admin-toolbar">
        <el-input
          v-model="keyword"
          class="admin-search"
          :prefix-icon="Search"
          placeholder="搜索片名"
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
          <el-option label="全部状态" value="" />
          <el-option v-for="item in STATUS_OPTIONS" :key="item" :label="item" :value="item" />
        </el-select>
        <div class="admin-toolbar__actions">
          <el-button type="primary" :icon="Search" @click="handleSearch">搜索</el-button>
          <el-button :icon="Refresh" @click="handleReset">重置</el-button>
        </div>
        <span class="admin-toolbar__count">共 {{ total }} 部电影</span>
      </div>

      <section class="admin-card" aria-label="电影列表">
        <el-table
          :data="items"
          row-key="id"
          :empty-text="loading ? '正在加载电影…' : '暂无电影数据'"
          style="width: 100%"
        >
          <el-table-column label="海报" width="78" align="center">
            <template #default="{ row }">
              <div class="admin-poster-thumb">
                <PosterImage :src="row.posterUrl" :alt="`${row.title} 海报`" :title="row.title" />
              </div>
            </template>
          </el-table-column>

          <el-table-column label="片名" min-width="180">
            <template #default="{ row }">
              <div class="admin-table-title">
                <strong>{{ row.title }}</strong>
                <small>{{ row.releaseDate }} 上映</small>
              </div>
            </template>
          </el-table-column>

          <el-table-column prop="genre" label="类型" min-width="140" show-overflow-tooltip />

          <el-table-column label="时长" width="112">
            <template #default="{ row }">{{ formatDuration(row.durationMinutes) }}</template>
          </el-table-column>

          <el-table-column label="评分" width="84">
            <template #default="{ row }">
              <span class="admin-rating">★ {{ Number(row.rating).toFixed(1) }}</span>
            </template>
          </el-table-column>

          <el-table-column label="上映状态" width="150">
            <template #default="{ row }">
              <el-select
                :model-value="row.status"
                class="admin-status-select"
                size="small"
                :disabled="statusUpdatingId === row.id"
                @change="(value) => handleStatusChange(row, value)"
              >
                <el-option
                  v-for="item in STATUS_OPTIONS"
                  :key="item"
                  :label="item"
                  :value="item"
                />
              </el-select>
            </template>
          </el-table-column>

          <el-table-column label="操作" width="94">
            <template #default="{ row }">
              <el-button link type="primary" :icon="Edit" @click="openEdit(row)">编辑</el-button>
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
      :title="editingId ? '编辑电影' : '新增电影'"
      width="820px"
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
          <el-form-item label="片名" prop="title">
            <el-input v-model="form.title" maxlength="100" placeholder="请输入片名" />
          </el-form-item>
          <el-form-item label="导演" prop="director">
            <el-input v-model="form.director" maxlength="100" placeholder="请输入导演" />
          </el-form-item>
          <el-form-item label="主演" prop="actors" class="span-2">
            <el-input
              v-model="form.actors"
              maxlength="500"
              placeholder="多位主演可用顿号分隔"
            />
          </el-form-item>
          <el-form-item label="类型" prop="genre">
            <el-input v-model="form.genre" maxlength="100" placeholder="如：科幻/冒险/灾难" />
          </el-form-item>
          <el-form-item label="时长（分钟）" prop="durationMinutes">
            <el-input-number
              v-model="form.durationMinutes"
              :min="1"
              :max="600"
              :precision="0"
              :step="1"
              controls-position="right"
            />
          </el-form-item>
          <el-form-item label="上映状态" prop="status">
            <el-select v-model="form.status" placeholder="请选择上映状态">
              <el-option
                v-for="item in STATUS_OPTIONS"
                :key="item"
                :label="item"
                :value="item"
              />
            </el-select>
          </el-form-item>
          <el-form-item label="评分" prop="rating">
            <el-input-number
              v-model="form.rating"
              :min="0"
              :max="10"
              :precision="1"
              :step="0.1"
              controls-position="right"
            />
          </el-form-item>
          <el-form-item label="上映日期" prop="releaseDate">
            <el-date-picker
              v-model="form.releaseDate"
              type="date"
              value-format="YYYY-MM-DD"
              format="YYYY-MM-DD"
              placeholder="选择上映日期"
            />
          </el-form-item>
          <el-form-item label="海报地址" prop="posterUrl">
            <el-input
              v-model="form.posterUrl"
              maxlength="500"
              placeholder="如 /posters/interstellar.svg"
            />
          </el-form-item>
          <el-form-item label="简介" prop="description" class="span-2">
            <el-input
              v-model="form.description"
              type="textarea"
              :rows="4"
              maxlength="5000"
              show-word-limit
              placeholder="请输入影片简介"
            />
          </el-form-item>
        </div>
      </el-form>

      <template #footer>
        <div class="admin-dialog__footer">
          <el-button :disabled="saving" @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" :loading="saving" @click="submitMovie">保存</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>
