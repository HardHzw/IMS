<template>
  <div class="page-container" v-animate-card>
    <PageHeader title="调拨单详情" show-back>
      <template #actions>
        <el-button
          v-if="detail.status === 'DRAFT'"
          type="success"
          @click="handleConfirm"
          :loading="confirming"
        >
          确认调拨
        </el-button>
      </template>
    </PageHeader>

    <el-card>
      <el-descriptions :column="3" border>
        <el-descriptions-item label="调拨单号">{{ detail.transferNo }}</el-descriptions-item>
        <el-descriptions-item label="调出仓库">{{ detail.sourceWarehouseName }}</el-descriptions-item>
        <el-descriptions-item label="调入仓库">{{ detail.targetWarehouseName }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag
            :type="detail.status === 'CONFIRMED' ? 'success' : detail.status === 'CANCELLED' ? 'danger' : 'info'"
            size="small"
          >
            {{ detail.status === 'CONFIRMED' ? '已确认' : detail.status === 'CANCELLED' ? '已取消' : '草稿' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="创建人">{{ detail.createdBy }}</el-descriptions-item>
        <el-descriptions-item label="确认人">{{ detail.confirmedBy }}</el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">{{ detail.notes }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ detail.createdAt }}</el-descriptions-item>
      </el-descriptions>
    </el-card>

    <el-card class="page-card">
      <template #header><span>调拨商品明细</span></template>
      <el-table :data="(detail.items as Record<string, unknown>[]) ?? []" border stripe>
        <el-table-column prop="productCode" label="商品编码" width="140" />
        <el-table-column prop="productName" label="商品名称" min-width="160" />
        <el-table-column prop="quantity" label="调拨数量" width="120" />
      </el-table>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import PageHeader from '@/components/common/PageHeader.vue'
import { transferApi } from '@/api/transfer'
import { showConfirm } from '@/components/common/ConfirmDialog'

const route = useRoute()
const detail = ref<Record<string, unknown>>({})
const confirming = ref(false)

async function fetchDetail() {
  try {
    const id = Number(route.params.id)
    const res = await transferApi.getById(id)
    detail.value = (res.data.data as Record<string, unknown>) ?? {}
  } catch {
    // handled by interceptor
  }
}

async function handleConfirm() {
  try {
    await showConfirm('确认调拨后将从调出仓库扣减并增加调入仓库库存，是否继续？', '确认调拨')
  } catch {
    return
  }
  confirming.value = true
  try {
    const id = Number(route.params.id)
    await transferApi.confirm(id)
    ElMessage.success('调拨单已确认')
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
