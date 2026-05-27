<template>
  <div class="page-container" v-animate-card>
    <PageHeader title="采购单详情" show-back>
      <template #actions>
        <el-button
          v-if="detail.status === 'DRAFT'"
          type="warning"
          @click="handleChangeStatus('SUBMITTED')"
          :loading="actionLoading"
        >
          提交审批
        </el-button>
        <el-button
          v-if="detail.status === 'APPROVED'"
          type="success"
          @click="handleReceive"
          :loading="actionLoading"
        >
          确认收货
        </el-button>
      </template>
    </PageHeader>

    <el-card>
      <el-descriptions :column="3" border>
        <el-descriptions-item label="订单编号">{{ detail.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="供应商">{{ detail.supplierName }}</el-descriptions-item>
        <el-descriptions-item label="仓库">{{ detail.warehouseName }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="statusType(detail.status as string)" size="small">
            {{ statusLabel(detail.status as string) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="总金额">¥{{ Number(detail.totalAmount ?? 0).toFixed(2) }}</el-descriptions-item>
        <el-descriptions-item label="预计到货">{{ detail.expectedDate }}</el-descriptions-item>
        <el-descriptions-item label="创建人">{{ detail.createdBy }}</el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">{{ detail.notes }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ detail.createdAt }}</el-descriptions-item>
      </el-descriptions>
    </el-card>

    <el-card class="page-card">
      <template #header><span>采购商品明细</span></template>
      <el-table :data="(detail.items as Record<string, unknown>[]) ?? []" border stripe>
        <el-table-column prop="productCode" label="商品编码" width="140" />
        <el-table-column prop="productName" label="商品名称" min-width="160" />
        <el-table-column prop="quantity" label="数量" width="100" />
        <el-table-column prop="unitPrice" label="单价" width="100" />
        <el-table-column label="小计" width="120">
          <template #default="{ row }">
            ¥{{ (Number(row.quantity ?? 0) * Number(row.unitPrice ?? 0)).toFixed(2) }}
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import PageHeader from '@/components/common/PageHeader.vue'
import { purchaseOrderApi } from '@/api/purchase'
import { showConfirm } from '@/components/common/ConfirmDialog'

const route = useRoute()
const detail = ref<Record<string, unknown>>({})
const actionLoading = ref(false)

function statusType(status: string): string {
  const map: Record<string, string> = {
    DRAFT: 'info',
    SUBMITTED: 'warning',
    APPROVED: 'primary',
    RECEIVED: 'success',
    CANCELLED: 'danger'
  }
  return map[status] ?? 'info'
}

function statusLabel(status: string): string {
  const map: Record<string, string> = {
    DRAFT: '草稿',
    SUBMITTED: '已提交',
    APPROVED: '已审批',
    RECEIVED: '已收货',
    CANCELLED: '已取消'
  }
  return map[status] ?? status
}

async function fetchDetail() {
  try {
    const id = Number(route.params.id)
    const res = await purchaseOrderApi.getById(id)
    detail.value = (res.data.data as Record<string, unknown>) ?? {}
  } catch {
    // handled by interceptor
  }
}

async function handleChangeStatus(status: string) {
  const label = statusLabel(status)
  try {
    await showConfirm(`确定要${label}订单吗？`, `${label}订单`)
  } catch {
    return
  }
  actionLoading.value = true
  try {
    const id = Number(route.params.id)
    await purchaseOrderApi.changeStatus(id, status)
    ElMessage.success(`订单已${label}`)
    fetchDetail()
  } catch {
    // handled by interceptor
  } finally {
    actionLoading.value = false
  }
}

async function handleReceive() {
  try {
    await showConfirm('确认收货后将自动生成入库单，是否继续？', '确认收货')
  } catch {
    return
  }
  actionLoading.value = true
  try {
    const id = Number(route.params.id)
    await purchaseOrderApi.receive(id)
    ElMessage.success('已收货，入库单已生成')
    fetchDetail()
  } catch {
    // handled by interceptor
  } finally {
    actionLoading.value = false
  }
}

onMounted(() => {
  fetchDetail()
})
</script>
