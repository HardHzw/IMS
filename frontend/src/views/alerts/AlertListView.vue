<template>
  <div class="page-container" v-animate-card>
    <PageHeader title="库存预警" />

    <el-card>
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="状态">
          <el-select v-model="searchForm.acknowledged" placeholder="全部" clearable style="width: 150px">
            <el-option label="未处理" :value="false" />
            <el-option label="已处理" :value="true" />
          </el-select>
        </el-form-item>
        <el-form-item label="仓库">
          <el-select v-model="searchForm.warehouseId" placeholder="全部" clearable style="width: 180px">
            <el-option
              v-for="w in warehouseOptions"
              :key="w.id"
              :label="w.name"
              :value="w.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="fetchData" v-ripple>搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="page-card">
      <el-table v-liquid-row :data="tableData" v-loading="loading" border stripe>
        <el-table-column prop="warehouseName" label="仓库" width="140" />
        <el-table-column prop="productName" label="商品" min-width="160" />
        <el-table-column label="预警类型" width="120">
          <template #default="{ row }">
            <el-tag :type="row.alertType === 'LOW_STOCK' ? 'danger' : 'warning'" size="small">
              {{ row.alertType === 'LOW_STOCK' ? '库存不足' : row.alertType === 'OVER_STOCK' ? '库存过剩' : row.alertType }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="threshold" label="阈值" width="80" />
        <el-table-column prop="currentStock" label="当前库存" width="100" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.acknowledged ? 'info' : 'danger'" size="small">
              {{ row.acknowledged ? '已处理' : '未处理' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="时间" min-width="160" />
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button
              v-if="!row.acknowledged"
              link
              type="primary"
              size="small"
              @click="handleAcknowledge(row)"
            >
              确认处理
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
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import PageHeader from '@/components/common/PageHeader.vue'
import { alertApi } from '@/api/alert'
import { warehouseApi, type Warehouse } from '@/api/warehouse'
import { showConfirm } from '@/components/common/ConfirmDialog'

const tableData = ref<Record<string, unknown>[]>([])
const loading = ref(false)
const warehouseOptions = ref<Warehouse[]>([])

const searchForm = reactive({
  acknowledged: null as boolean | null,
  warehouseId: null as number | null
})

const pagination = reactive({
  page: 1,
  pageSize: 10,
  total: 0
})

async function fetchData() {
  loading.value = true
  try {
    const params: Record<string, unknown> = {
      page: pagination.page,
      pageSize: pagination.pageSize
    }
    if (searchForm.acknowledged !== null) {
      params.acknowledged = searchForm.acknowledged
    }
    if (searchForm.warehouseId) {
      params.warehouseId = searchForm.warehouseId
    }
    const res = await alertApi.list(params)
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

function resetSearch() {
  searchForm.acknowledged = null
  searchForm.warehouseId = null
  pagination.page = 1
  fetchData()
}

async function handleAcknowledge(row: Record<string, unknown>) {
  try {
    await showConfirm('确认已处理该预警？', '处理预警')
  } catch {
    return
  }
  try {
    await alertApi.acknowledge(row.id as number)
    ElMessage.success('预警已处理')
    fetchData()
  } catch {
    // handled by interceptor
  }
}

async function fetchWarehouses() {
  try {
    const res = await warehouseApi.list({ page: 1, pageSize: 100 })
    const data = res.data.data as { records?: Warehouse[] } | Warehouse[]
    warehouseOptions.value = (data as { records?: Warehouse[] })?.records ?? (data as Warehouse[]) ?? []
  } catch {
    // handled by interceptor
  }
}

onMounted(() => {
  fetchData()
  fetchWarehouses()
})
</script>
