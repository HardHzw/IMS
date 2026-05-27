<template>
  <div class="page-container" v-animate-card>
    <PageHeader title="入库单详情" show-back>
      <template #actions>
        <el-button
          v-if="detail.status === 'DRAFT'"
          type="success"
          @click="handleConfirm"
          :loading="confirming"
        >
          确认入库
        </el-button>
      </template>
    </PageHeader>

    <el-card>
      <el-descriptions :column="3" border>
        <el-descriptions-item label="入库单号">{{ detail.stockInNo }}</el-descriptions-item>
        <el-descriptions-item label="仓库">{{ detail.warehouseName }}</el-descriptions-item>
        <el-descriptions-item label="供应商">{{ detail.supplierName }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag
            :type="detail.status === 'CONFIRMED' ? 'success' : detail.status === 'CANCELLED' ? 'danger' : 'info'"
            size="small"
          >
            {{ detail.status === 'CONFIRMED' ? '已确认' : detail.status === 'CANCELLED' ? '已取消' : '草稿' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="总金额">¥{{ Number(detail.totalAmount ?? 0).toFixed(2) }}</el-descriptions-item>
        <el-descriptions-item label="创建人">{{ detail.createdBy }}</el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">{{ detail.notes }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ detail.createdAt }}</el-descriptions-item>
      </el-descriptions>
    </el-card>

    <el-card class="page-card">
      <template #header><span>商品明细</span></template>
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
        <el-table-column prop="batchNo" label="批号" width="140" />
        <el-table-column prop="productionDate" label="生产日期" width="120" />
        <el-table-column prop="expiryDate" label="有效期" width="120" />
      </el-table>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import PageHeader from '@/components/common/PageHeader.vue'
import { stockInApi } from '@/api/stock'
import { showConfirm } from '@/components/common/ConfirmDialog'

const route = useRoute()
const detail = ref<Record<string, unknown>>({})
const confirming = ref(false)

async function fetchDetail() {
  try {
    const id = Number(route.params.id)
    const res = await stockInApi.getById(id)
    detail.value = (res.data.data as Record<string, unknown>) ?? {}
  } catch {
    // handled by interceptor
  }
}

async function handleConfirm() {
  try {
    await showConfirm('确认入库后库存将更新，是否继续？', '确认入库')
  } catch {
    return
  }
  confirming.value = true
  try {
    const id = Number(route.params.id)
    await stockInApi.confirm(id)
    ElMessage.success('入库单已确认')
    fetchDetail()
  } catch {
    // handled by interceptor
  } finally {
    confirming.value = false
  }
}

onMounted(() => {
  fetchDetail()
})
</script>
