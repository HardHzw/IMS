<template>
  <div class="page-container" ref="containerRef">
    <div class="page-header">
      <h2>仓库管理</h2>
      <el-button type="primary" @click="handleCreate" v-ripple>
        <el-icon><Plus /></el-icon> 新增仓库
      </el-button>
    </div>

    <el-card>
      <el-table v-liquid-row :data="tableData" v-loading="loading" border stripe>
        <el-table-column prop="code" label="仓库编码" width="140" />
        <el-table-column prop="name" label="仓库名称" min-width="160" />
        <el-table-column prop="address" label="地址" min-width="200">
          <template #default="{ row }">
            {{ row.address || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="managerName" label="负责人" width="120">
          <template #default="{ row }">
            {{ row.managerName || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 'ACTIVE' ? 'success' : 'danger'" size="small">
              {{ row.status === 'ACTIVE' ? '启用' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button link type="primary" size="small" @click="$router.push(`/warehouses/${row.id}`)">详情</el-button>
            <el-button link type="danger" size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- Dialog -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="560px"
      :close-on-click-modal="false"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="仓库编码" prop="code">
              <el-input v-model="form.code" placeholder="请输入仓库编码" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="仓库名称" prop="name">
              <el-input v-model="form.name" placeholder="请输入仓库名称" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="地址" prop="address">
          <el-input v-model="form.address" placeholder="请输入仓库地址" />
        </el-form-item>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="负责人">
              <el-input v-model="form.managerName" placeholder="请输入负责人姓名" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="联系电话">
              <el-input v-model="form.phone" placeholder="请输入联系电话" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="状态" prop="status">
          <el-select v-model="form.status" placeholder="请选择状态" style="width: 100%">
            <el-option label="启用" value="ACTIVE" />
            <el-option label="停用" value="DISABLED" />
          </el-select>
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
import { warehouseApi, type Warehouse } from '@/api/warehouse'
import { showConfirm } from '@/components/common/ConfirmDialog'
import gsap from 'gsap'

const containerRef = ref<HTMLElement>()

const tableData = ref<Warehouse[]>([])
const loading = ref(false)
const dialogVisible = ref(false)
const dialogTitle = ref('新增仓库')
const submitting = ref(false)
const isEdit = ref(false)
const editId = ref<number | null>(null)
const formRef = ref<FormInstance>()

const defaultForm = (): Warehouse => ({
  code: '',
  name: '',
  address: '',
  managerName: '',
  phone: '',
  status: 'ACTIVE'
})

const form = reactive<Warehouse>(defaultForm())

const rules: FormRules = {
  code: [{ required: true, message: '请输入仓库编码', trigger: 'blur' }],
  name: [{ required: true, message: '请输入仓库名称', trigger: 'blur' }],
  address: [{ required: true, message: '请输入仓库地址', trigger: 'blur' }],
  status: [{ required: true, message: '请选择状态', trigger: 'change' }]
}

async function fetchData() {
  loading.value = true
  try {
    const res = await warehouseApi.list({})
    const innerData = res.data.data as { records?: Warehouse[] } | Warehouse[]
    tableData.value = (innerData as { records?: Warehouse[] })?.records ?? (innerData as Warehouse[]) ?? []
  } catch {
    // handled by interceptor
  } finally {
    loading.value = false
  }
}

function handleCreate() {
  isEdit.value = false
  editId.value = null
  dialogTitle.value = '新增仓库'
  Object.assign(form, defaultForm())
  formRef.value?.resetFields()
  dialogVisible.value = true
}

function handleEdit(row: Warehouse) {
  isEdit.value = true
  editId.value = row.id ?? null
  dialogTitle.value = '编辑仓库'
  formRef.value?.resetFields()
  Object.assign(form, {
    code: row.code,
    name: row.name,
    address: row.address,
    managerName: row.managerName ?? '',
    phone: row.phone ?? '',
    status: row.status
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
      await warehouseApi.update(editId.value, { ...form })
      ElMessage.success('更新成功')
    } else {
      await warehouseApi.create({ ...form })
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

async function handleDelete(row: Warehouse) {
  try {
    await showConfirm(`确定要删除仓库 "${row.name}" 吗？`, '删除确认')
  } catch {
    return
  }
  try {
    await warehouseApi.delete(row.id!)
    ElMessage.success('删除成功')
    fetchData()
  } catch {
    // handled by interceptor
  }
}

onMounted(() => {
  fetchData()

  if (containerRef.value) {
    const cards = containerRef.value.querySelectorAll('.el-card')
    gsap.fromTo(cards,
      { opacity: 0, y: 20 },
      { opacity: 1, y: 0, duration: 0.4, stagger: 0.1, ease: 'power2.out', delay: 0.25 },
    )
  }
})
</script>
