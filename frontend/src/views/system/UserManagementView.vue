<template>
  <div class="page-container" v-animate-card>
    <PageHeader title="用户管理">
      <template #actions>
        <el-button type="primary" @click="handleCreate" v-ripple>
          <el-icon><Plus /></el-icon> 新增用户
        </el-button>
      </template>
    </PageHeader>

    <el-card>
      <el-table v-liquid-row :data="tableData" v-loading="loading" border stripe>
        <el-table-column prop="username" label="用户名" width="140" />
        <el-table-column prop="realName" label="姓名" width="120" />
        <el-table-column prop="email" label="邮箱" min-width="180" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 'ENABLED' ? 'success' : 'danger'" size="small">
              {{ row.status === 'ENABLED' ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="280" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button link type="warning" size="small" @click="handleResetPwd(row)">重置密码</el-button>
            <el-button link :type="row.status === 'ENABLED' ? 'danger' : 'success'" size="small" @click="handleToggleStatus(row)">
              {{ row.status === 'ENABLED' ? '禁用' : '启用' }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.pageSize"
        :total="pagination.total"
        layout="total, sizes, prev, pager, next, jumper"
        @change="fetchData"
        class="table-pagination"
      />
    </el-card>

    <!-- Create/Edit Dialog -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="500px"
      :close-on-click-modal="false"
    >
      <el-form ref="formRef" :model="form" :rules="formRules" label-width="100px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" placeholder="请输入用户名" :disabled="isEdit" />
        </el-form-item>
        <el-form-item label="密码" prop="password" v-if="!isEdit">
          <el-input v-model="form.password" type="password" placeholder="请输入密码" show-password />
        </el-form-item>
        <el-form-item label="姓名" prop="realName">
          <el-input v-model="form.realName" placeholder="请输入姓名" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="form.email" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item label="电话">
          <el-input v-model="form.phone" placeholder="请输入电话" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm" :loading="submitting" v-ripple>保存</el-button>
      </template>
    </el-dialog>

    <!-- Reset Password Dialog -->
    <el-dialog
      v-model="resetPwdVisible"
      title="重置密码"
      width="400px"
      :close-on-click-modal="false"
    >
      <el-form ref="resetPwdFormRef" :model="resetPwdForm" :rules="resetPwdRules">
        <el-form-item prop="password">
          <el-input v-model="resetPwdForm.password" type="password" placeholder="请输入新密码" show-password />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="resetPwdVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmResetPwd" :loading="resetting" v-ripple>确认</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import PageHeader from '@/components/common/PageHeader.vue'
import { userApi } from '@/api/user'
import { showConfirm } from '@/components/common/ConfirmDialog'

const tableData = ref<Record<string, unknown>[]>([])
const loading = ref(false)
const dialogVisible = ref(false)
const dialogTitle = ref('新增用户')
const isEdit = ref(false)
const editId = ref<number | null>(null)
const submitting = ref(false)
const formRef = ref<FormInstance>()

const resetPwdVisible = ref(false)
const resetPwdFormRef = ref<FormInstance>()
const resetting = ref(false)
const resetPwdUserId = ref<number | null>(null)

const pagination = reactive({
  page: 1,
  pageSize: 10,
  total: 0
})

const defaultForm = () => ({
  username: '',
  password: '',
  realName: '',
  email: '',
  phone: ''
})

const form = reactive(defaultForm())

const formRules: FormRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur', min: 6, max: 64 }],
  realName: [{ required: true, message: '请输入姓名', trigger: 'blur' }]
}

const resetPwdForm = reactive({
  password: ''
})

const resetPwdRules: FormRules = {
  password: [{ required: true, message: '请输入新密码', trigger: 'blur', min: 6, max: 64 }]
}

async function fetchData() {
  loading.value = true
  try {
    const res = await userApi.list({
      page: pagination.page,
      pageSize: pagination.pageSize
    })
    const innerData = res.data.data as { records?: Record<string, unknown>[]; total?: number }
    if (innerData) {
      tableData.value = innerData.records ?? (innerData as unknown as Record<string, unknown>[])
      pagination.total = innerData.total ?? 0
    }
  } catch {
    // handled by interceptor
  } finally {
    loading.value = false
  }
}

function handleCreate() {
  isEdit.value = false
  editId.value = null
  dialogTitle.value = '新增用户'
  Object.assign(form, defaultForm())
  formRef.value?.resetFields()
  dialogVisible.value = true
}

function handleEdit(row: Record<string, unknown>) {
  isEdit.value = true
  editId.value = row.id as number
  dialogTitle.value = '编辑用户'
  Object.assign(form, {
    username: row.username ?? '',
    password: '',
    realName: row.realName ?? '',
    email: row.email ?? '',
    phone: row.phone ?? ''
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
      await userApi.update(editId.value, {
        realName: form.realName,
        email: form.email || undefined,
        phone: form.phone || undefined
      })
      ElMessage.success('更新成功')
    } else {
      await userApi.create({ ...form })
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

function handleResetPwd(row: Record<string, unknown>) {
  resetPwdUserId.value = row.id as number
  resetPwdForm.password = ''
  resetPwdFormRef.value?.resetFields()
  resetPwdVisible.value = true
}

async function confirmResetPwd() {
  if (!resetPwdFormRef.value) return
  const valid = await resetPwdFormRef.value.validate().catch(() => false)
  if (!valid) return

  resetting.value = true
  try {
    await userApi.resetPassword(resetPwdUserId.value!, resetPwdForm.password)
    ElMessage.success('密码已重置')
    resetPwdVisible.value = false
  } catch {
    // handled by interceptor
  } finally {
    resetting.value = false
  }
}

async function handleToggleStatus(row: Record<string, unknown>) {
  const action = row.status === 'ENABLED' ? '禁用' : '启用'
  try {
    await showConfirm(`确定要${action}用户 "${row.username}" 吗？`, `${action}用户`)
  } catch {
    return
  }
  try {
    await userApi.toggleStatus(row.id as number)
    ElMessage.success(`用户已${action}`)
    fetchData()
  } catch {
    // handled by interceptor
  }
}

onMounted(() => {
  fetchData()
})
</script>
