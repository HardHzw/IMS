<template>
  <div class="page-container" v-animate-card>
    <div class="page-header">
      <el-button @click="$router.back()">
        <el-icon><ArrowLeft /></el-icon> 返回
      </el-button>
      <h2>仓库详情</h2>
    </div>

    <!-- Warehouse Info -->
    <el-card>
      <template #header>
        <span>基本信息</span>
      </template>
      <el-descriptions :column="3" border v-if="warehouse.id">
        <el-descriptions-item label="仓库编码">{{ warehouse.code }}</el-descriptions-item>
        <el-descriptions-item label="仓库名称">{{ warehouse.name }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="warehouse.status === 'ENABLED' ? 'success' : 'danger'" size="small">
            {{ warehouse.status === 'ENABLED' ? '启用' : '停用' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="地址" :span="2">{{ warehouse.address || '-' }}</el-descriptions-item>
        <el-descriptions-item label="负责人">{{ warehouse.managerName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="联系电话">{{ warehouse.phone || '-' }}</el-descriptions-item>
      </el-descriptions>
      <div v-else v-loading="loading" style="min-height: 120px"></div>
    </el-card>

    <!-- Stock in this warehouse -->
    <el-card class="page-card">
      <template #header>
        <div class="card-header">
          <span>库存列表</span>
          <div style="display: flex; gap: 8px">
            <el-input
              v-model="stockSearchKeyword"
              placeholder="按商品名称搜索"
              style="width: 200px"
              size="small"
              clearable
              @keyup.enter="fetchStock"
            />
            <el-button type="primary" size="small" @click="fetchStock">搜索</el-button>
          </div>
        </div>
      </template>
      <el-table :data="stocks" v-loading="stockLoading" border stripe size="small">
        <el-table-column prop="productCode" label="商品编码" width="140" />
        <el-table-column prop="productName" label="商品名称" min-width="160" />
        <el-table-column prop="quantity" label="数量" width="100" />
        <el-table-column prop="location" label="库位" min-width="120">
          <template #default="{ row }">
            {{ row.location || '-' }}
          </template>
        </el-table-column>
      </el-table>
      <el-pagination
        v-model:current-page="stockPagination.page"
        v-model:page-size="stockPagination.pageSize"
        :total="stockPagination.total"
        layout="total, sizes, prev, pager, next, jumper"
        @change="fetchStock"
        class="table-pagination"
      />
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ArrowLeft } from '@element-plus/icons-vue'
import { warehouseApi, type Warehouse } from '@/api/warehouse'
import { stockApi, type StockItem } from '@/api/stock'

const route = useRoute()
const warehouseId = Number(route.params.id)

const loading = ref(false)
const warehouse = ref<Warehouse>({} as Warehouse)

// Stock
const stocks = ref<StockItem[]>([])
const stockLoading = ref(false)
const stockSearchKeyword = ref('')

const stockPagination = reactive({
  page: 1,
  pageSize: 10,
  total: 0
})

async function fetchWarehouse() {
  loading.value = true
  try {
    const res = await warehouseApi.getById(warehouseId)
    warehouse.value = (res.data.data as Warehouse) ?? ({} as Warehouse)
  } catch {
    // handled by interceptor
  } finally {
    loading.value = false
  }
}

async function fetchStock() {
  stockLoading.value = true
  try {
    const res = await stockApi.byWarehouse(warehouseId, {
      page: stockPagination.page,
      pageSize: stockPagination.pageSize,
      keyword: stockSearchKeyword.value || undefined
    })
    const innerData = res.data.data as { records?: StockItem[]; total?: number }
    if (innerData) {
      stocks.value = innerData.records ?? (innerData as unknown as StockItem[])
      stockPagination.total = innerData.total ?? 0
    }
  } catch {
    // handled by interceptor
  } finally {
    stockLoading.value = false
  }
}

onMounted(() => {
  fetchWarehouse()
  fetchStock()
})
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
