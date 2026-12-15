<script setup>
import { nextTick, onMounted, reactive, ref } from 'vue'
import {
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
import { Edit, Plus } from '@element-plus/icons-vue'

import '@/styles/admin.css'
import { createHall, fetchAdminHalls, updateHall } from '@/api/admin'
import { resolveErrorMessage } from '@/utils/error'
import { hallTypeTagType } from '@/utils/format'
import { unwrapData } from '@/utils/response'

const PAGE_SIZES = [10, 20, 50]
const HALL_TYPES = ['普通', 'IMAX', '杜比']

const items = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)
const loading = ref(false)

const dialogVisible = ref(false)
const editingId = ref(null)
const saving = ref(false)
const formRef = ref()

function createEmptyForm() {
  return {
    name: '',
    type: '普通',
    rowCount: 6,
    columnCount: 8,
  }
}

const form = reactive(createEmptyForm())

const rules = {
  name: [
    { required: true, message: '请输入影厅名', trigger: 'blur' },
    { max: 50, message: '影厅名不能超过 50 个字符', trigger: 'blur' },
  ],
  type: [{ required: true, message: '请选择影厅类型', trigger: 'change' }],
  rowCount: [{ required: true, message: '请输入座位行数', trigger: 'change' }],
  columnCount: [{ required: true, message: '请输入座位列数', trigger: 'change' }],
}

async function loadHalls() {
  loading.value = true
  try {
    const data = unwrapData(
      await fetchAdminHalls({ page: page.value, pageSize: pageSize.value }),
      '影厅列表加载失败',
    )
    items.value = data.items || []
    total.value = data.total || 0
    if (data.totalPages > 0 && page.value > data.totalPages) {
      page.value = data.totalPages
      await loadHalls()
    }
  } catch (error) {
    items.value = []
    total.value = 0
    ElMessage.error(resolveErrorMessage(error, '影厅列表加载失败'))
  } finally {
    loading.value = false
  }
}

function handlePageChange(nextPage) {
  page.value = nextPage
  loadHalls()
}

function handleSizeChange(nextSize) {
  pageSize.value = nextSize
  page.value = 1
  loadHalls()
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
    name: row.name,
    type: row.type,
    rowCount: Number(row.rowCount),
    columnCount: Number(row.columnCount),
  })
  dialogVisible.value = true
  await nextTick()
  formRef.value?.clearValidate()
}

async function submitHall() {
  if (saving.value) {
    return
  }
  const valid = formRef.value ? await formRef.value.validate().catch(() => false) : false
  if (!valid) {
    return
  }

  saving.value = true
  const payload = {
    name: form.name.trim(),
    type: form.type,
    rowCount: Number(form.rowCount),
    columnCount: Number(form.columnCount),
  }
  try {
    if (editingId.value) {
      await updateHall(editingId.value, payload)
      ElMessage.success('影厅更新成功')
    } else {
      await createHall(payload)
      ElMessage.success('影厅新增成功')
    }
    dialogVisible.value = false
    await loadHalls()
  } catch (error) {
    ElMessage.error(resolveErrorMessage(error, '保存影厅失败'))
  } finally {
    saving.value = false
  }
}

onMounted(loadHalls)
</script>

<template>
  <div class="admin-page">
    <div class="admin-content">
      <header class="admin-hero">
        <div>
          <p class="admin-eyebrow"><span></span> ADMIN · HALLS</p>
          <h1 class="admin-title">影厅管理</h1>
          <p class="admin-subtitle">
            维护影厅名称、放映类型与座位布局；座椅行列决定后续选座页面的座位数量。
          </p>
        </div>
        <el-button type="primary" :icon="Plus" @click="openCreate">新增影厅</el-button>
      </header>

      <section class="admin-card" aria-label="影厅列表">
        <el-table
          :data="items"
          row-key="id"
          :empty-text="loading ? '正在加载影厅…' : '暂无影厅数据'"
          style="width: 100%"
        >
          <el-table-column prop="id" label="ID" width="72" />

          <el-table-column label="影厅名" min-width="200">
            <template #default="{ row }">
              <div class="admin-table-title">
                <strong>{{ row.name }}</strong>
                <small>共 {{ row.rowCount * row.columnCount }} 个座位</small>
              </div>
            </template>
          </el-table-column>

          <el-table-column label="类型" width="110">
            <template #default="{ row }">
              <el-tag :type="hallTypeTagType(row.type)" effect="dark" round>
                {{ row.type }}
              </el-tag>
            </template>
          </el-table-column>

          <el-table-column label="座位布局" width="150">
            <template #default="{ row }">{{ row.rowCount }} 行 × {{ row.columnCount }} 列</template>
          </el-table-column>

          <el-table-column label="座位数" width="110">
            <template #default="{ row }">{{ row.rowCount * row.columnCount }} 个</template>
          </el-table-column>

          <el-table-column label="操作" width="100">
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
      :title="editingId ? '编辑影厅' : '新增影厅'"
      width="580px"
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
          <el-form-item label="影厅名" prop="name">
            <el-input
              v-model="form.name"
              maxlength="50"
              placeholder="如：4号杜比厅"
            />
          </el-form-item>
          <el-form-item label="影厅类型" prop="type">
            <el-select v-model="form.type" placeholder="请选择影厅类型">
              <el-option
                v-for="item in HALL_TYPES"
                :key="item"
                :label="item"
                :value="item"
              />
            </el-select>
          </el-form-item>
          <el-form-item label="座位行数" prop="rowCount">
            <el-input-number
              v-model="form.rowCount"
              :min="1"
              :max="50"
              :precision="0"
              :step="1"
              controls-position="right"
            />
          </el-form-item>
          <el-form-item label="座位列数" prop="columnCount">
            <el-input-number
              v-model="form.columnCount"
              :min="1"
              :max="50"
              :precision="0"
              :step="1"
              controls-position="right"
            />
          </el-form-item>
        </div>
      </el-form>

      <template #footer>
        <div class="admin-dialog__footer">
          <el-button :disabled="saving" @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" :loading="saving" @click="submitHall">保存</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>
