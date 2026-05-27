<template>
  <div class="page-container" v-animate-card>
    <PageHeader title="待审批" />

    <el-card>
      <el-table v-liquid-row :data="tableData" v-loading="loading" border stripe>
        <el-table-column prop="id" label="审批ID" width="80" />
        <el-table-column label="业务类型" width="120">
          <template #default="{ row }">
            <el-tag size="small">{{ bizTypeLabel(row.bizType as string) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="bizNo" label="业务编号" min-width="160" />
        <el-table-column prop="submitterName" label="提交人" width="120" />
        <el-table-column prop="title" label="标题" min-width="180" />
        <el-table-column prop="createdAt" label="提交时间" min-width="160" />
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <el-button link type="success" size="small" @click="handleApprove(row)">同意</el-button>
            <el-button link type="danger" size="small" @click="handleReject(row)">拒绝</el-button>
            <el-button
              v-if="row.bizType === 'PURCHASE_ORDER'"
              link
              type="primary"
              size="small"
              @click="$router.push(`/purchase/orders/${row.bizId}`)"
            >
              查看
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

    <el-dialog
      v-model="rejectVisible"
      title="拒绝原因"
      width="460px"
      :close-on-click-modal="false"
    >
      <el-form ref="rejectFormRef" :model="rejectForm" :rules="rejectRules">
        <el-form-item prop="comment">
          <el-input
            v-model="rejectForm.comment"
            type="textarea"
            :rows="4"
            placeholder="请输入拒绝原因（必填）"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="rejectVisible = false">取消</el-button>
        <el-button type="danger" @click="confirmReject" :loading="rejecting">确认拒绝</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import PageHeader from '@/components/common/PageHeader.vue'
import { approvalApi } from '@/api/approval'
import { showConfirm } from '@/components/common/ConfirmDialog'

const tableData = ref<Record<string, unknown>[]>([])
const loading = ref(false)
const rejectVisible = ref(false)
const rejectFormRef = ref<FormInstance>()
const rejecting = ref(false)
const currentRejectId = ref<number | null>(null)

const pagination = reactive({
  page: 1,
  pageSize: 10,
  total: 0
})

const rejectForm = reactive({
  comment: ''
})

const rejectRules: FormRules = {
  comment: [{ required: true, message: '请输入拒绝原因', trigger: 'blur' }]
}

function bizTypeLabel(type: string): string {
  const map: Record<string, string> = {
    PURCHASE_ORDER: '采购订单',
    STOCK_IN: '入库单',
    STOCK_OUT: '出库单',
    TRANSFER: '调拨单'
  }
  return map[type] ?? type
}

async function fetchData() {
  loading.value = true
  try {
    const res = await approvalApi.pending({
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

async function handleApprove(row: Record<string, unknown>) {
  try {
    await showConfirm(`确定同意审批 "${row.title}" 吗？`, '同意审批')
  } catch {
    return
  }
  try {
    await approvalApi.approve(row.id as number)
    ElMessage.success('已同意')
    fetchData()
  } catch {
    // handled by interceptor
  }
}

function handleReject(row: Record<string, unknown>) {
  currentRejectId.value = row.id as number
  rejectForm.comment = ''
  rejectFormRef.value?.resetFields()
  rejectVisible.value = true
}

async function confirmReject() {
  if (!rejectFormRef.value) return
  const valid = await rejectFormRef.value.validate().catch(() => false)
  if (!valid) return

  rejecting.value = true
  try {
    await approvalApi.reject(currentRejectId.value!, rejectForm.comment)
    ElMessage.success('已拒绝')
    rejectVisible.value = false
    fetchData()
  } catch {
    // handled by interceptor
  } finally {
    rejecting.value = false
  }
}

onMounted(() => {
  fetchData()
})
</script>
