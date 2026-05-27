<template>
  <div class="page-container" v-animate-card>
    <div class="page-header">
      <h2>品牌管理</h2>
      <el-button type="primary" @click="handleCreate" v-ripple>
        <el-icon><Plus /></el-icon> 新增品牌
      </el-button>
    </div>

    <el-card>
      <el-table v-liquid-row :data="tableData" v-loading="loading" border stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="品牌名称" min-width="200" />
        <el-table-column prop="description" label="描述" min-width="300">
          <template #default="{ row }">
            {{ row.description || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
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
        <el-form-item label="品牌名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入品牌名称" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入描述" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm" :loading="submitting" v-ripple>保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { brandApi, type Brand } from '@/api/products'
import { showConfirm } from '@/components/common/ConfirmDialog'

const tableData = ref<Brand[]>([])
const loading = ref(false)
const dialogVisible = ref(false)
const dialogTitle = ref('新增品牌')
const submitting = ref(false)
const isEdit = ref(false)
const editId = ref<number | null>(null)
const formRef = ref<FormInstance>()

const defaultForm = (): Brand => ({
  name: '',
  description: ''
})

const form = reactive<Brand>(defaultForm())

const rules: FormRules = {
  name: [{ required: true, message: '请输入品牌名称', trigger: 'blur' }]
}

async function fetchData() {
  loading.value = true
  try {
    const res = await brandApi.list({})
    const innerData = res.data.data as { records?: Brand[] } | Brand[]
    tableData.value = (innerData as { records?: Brand[] })?.records ?? (innerData as Brand[]) ?? []
  } catch {
    // handled by interceptor
  } finally {
    loading.value = false
  }
}

function handleCreate() {
  isEdit.value = false
  editId.value = null
  dialogTitle.value = '新增品牌'
  Object.assign(form, defaultForm())
  formRef.value?.resetFields()
  dialogVisible.value = true
}

function handleEdit(row: Brand) {
  isEdit.value = true
  editId.value = row.id ?? null
  dialogTitle.value = '编辑品牌'
  formRef.value?.resetFields()
  Object.assign(form, {
    name: row.name,
    description: row.description ?? ''
  })
  dialogVisible.value = true
}

async function submitForm() {
  if (!formRef.value) return
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  submitting.value = true
  try {
    if (isEdit.value && editId.value) {
      await brandApi.update(editId.value, { ...form })
      ElMessage.success('更新成功')
    } else {
      await brandApi.create({ ...form })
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

async function handleDelete(row: Brand) {
  try {
    await showConfirm(`确定要删除品牌 "${row.name}" 吗？`, '删除确认')
  } catch {
    return
  }
  try {
    await brandApi.delete(row.id!)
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
