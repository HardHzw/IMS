<template>
  <div class="page-container">
    <div class="page-header">
      <h2>分类管理</h2>
      <el-button type="primary" @click="handleCreate">
        <el-icon><Plus /></el-icon> 新增分类
      </el-button>
    </div>

    <el-card>
      <el-table
        :data="tableData"
        v-loading="loading"
        row-key="id"
        :tree-props="{ children: 'children', hasChildren: 'hasChildren' }"
        border
        stripe
      >
        <el-table-column prop="name" label="名称" min-width="200" />
        <el-table-column prop="sortOrder" label="排序" width="100" />
        <el-table-column label="操作" width="200">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="handleCreateChild(row)">添加子分类</el-button>
            <el-button link type="primary" size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button link type="danger" size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- Dialog -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="500px"
      :close-on-click-modal="false"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="父分类">
          <el-input :value="parentCategoryName" disabled />
        </el-form-item>
        <el-form-item label="名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入分类名称" />
        </el-form-item>
        <el-form-item label="排序" prop="sortOrder">
          <el-input-number v-model="form.sortOrder" :min="0" style="width: 100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm" :loading="submitting">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { categoryApi, type Category } from '@/api/products'
import { showConfirm } from '@/components/common/ConfirmDialog'

const tableData = ref<Category[]>([])
const loading = ref(false)
const dialogVisible = ref(false)
const dialogTitle = ref('新增分类')
const submitting = ref(false)
const isEdit = ref(false)
const editId = ref<number | null>(null)
const formRef = ref<FormInstance>()

const parentCategoryName = ref('顶级分类')
const parentCategoryId = ref<number | null>(null)

const defaultForm = (): Category => ({
  name: '',
  parentId: null,
  sortOrder: 0
})

const form = reactive<Category>(defaultForm())

const rules: FormRules = {
  name: [{ required: true, message: '请输入分类名称', trigger: 'blur' }]
}

let allCategories: Category[] = []

async function fetchData() {
  loading.value = true
  try {
    const res = await categoryApi.tree()
    tableData.value = (res.data.data as Category[]) ?? []
    allCategories = tableData.value
  } catch {
    // handled by interceptor
  } finally {
    loading.value = false
  }
}

function findCategoryName(id: number | null): string {
  if (id === null || id === 0) return '顶级分类'
  function search(list: Category[]): string | null {
    for (const item of list) {
      if (item.id === id) return item.name
      if (item.children && item.children.length > 0) {
        const found = search(item.children)
        if (found) return found
      }
    }
    return null
  }
  return search(allCategories) ?? '未知分类'
}

function handleCreate() {
  isEdit.value = false
  editId.value = null
  dialogTitle.value = '新增分类'
  parentCategoryId.value = null
  parentCategoryName.value = '顶级分类'
  Object.assign(form, defaultForm())
  formRef.value?.resetFields()
  dialogVisible.value = true
}

function handleCreateChild(row: Category) {
  isEdit.value = false
  editId.value = null
  dialogTitle.value = '添加子分类'
  parentCategoryId.value = row.id ?? null
  parentCategoryName.value = row.name
  Object.assign(form, defaultForm())
  form.parentId = row.id ?? null
  formRef.value?.resetFields()
  dialogVisible.value = true
}

function handleEdit(row: Category) {
  isEdit.value = true
  editId.value = row.id ?? null
  dialogTitle.value = '编辑分类'
  parentCategoryId.value = row.parentId
  parentCategoryName.value = findCategoryName(row.parentId)
  Object.assign(form, {
    name: row.name,
    parentId: row.parentId,
    sortOrder: row.sortOrder
  })
  dialogVisible.value = true
}

async function submitForm() {
  if (!formRef.value) return
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  submitting.value = true
  try {
    const data = {
      name: form.name,
      parentId: form.parentId,
      sortOrder: form.sortOrder
    }
    if (isEdit.value && editId.value) {
      await categoryApi.update(editId.value, data)
      ElMessage.success('更新成功')
    } else {
      data.parentId = parentCategoryId.value
      await categoryApi.create(data)
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    fetchData()
  } catch {
    // handled by interceptor
  } finally {
    submitting.value = false
  }
}

async function handleDelete(row: Category) {
  try {
    await showConfirm(`确定要删除分类 "${row.name}" 吗？`, '删除确认')
  } catch {
    return
  }
  try {
    await categoryApi.delete(row.id!)
    ElMessage.success('删除成功')
    fetchData()
  } catch {
    // handled by interceptor
  }
}

onMounted(() => {
  fetchData()
})
</script>
