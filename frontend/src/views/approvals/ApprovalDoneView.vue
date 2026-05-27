<template>
  <div class="page-container" v-animate-card>
    <PageHeader title="已处理" />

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
        <el-table-column label="处理结果" width="100">
          <template #default="{ row }">
            <el-tag :type="row.result === 'APPROVED' ? 'success' : 'danger'" size="small">
              {{ row.result === 'APPROVED' ? '已同意' : '已拒绝' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="processorName" label="处理人" width="120" />
        <el-table-column prop="comment" label="处理意见" min-width="160" />
        <el-table-column prop="processedAt" label="处理时间" min-width="160" />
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
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import PageHeader from '@/components/common/PageHeader.vue'
import { approvalApi } from '@/api/approval'

const tableData = ref<Record<string, unknown>[]>([])
const loading = ref(false)

const pagination = reactive({
  page: 1,
  pageSize: 10,
  total: 0
})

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
    const res = await approvalApi.processed({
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

onMounted(() => {
  fetchData()
})
</script>
