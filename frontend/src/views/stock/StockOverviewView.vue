<template>
  <div class="stock-overview">
    <PageHeader title="库存总览">
      <template #actions>
        <el-button type="primary" @click="handleExport" v-ripple>
          <el-icon><Download /></el-icon> 导出
        </el-button>
      </template>
    </PageHeader>

    <el-card class="filter-card">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="关键字">
          <el-input v-model="searchForm.keyword" placeholder="商品编码/名称" clearable />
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
        <el-form-item label="分类">
          <el-select v-model="searchForm.categoryId" placeholder="全部" clearable style="width: 180px">
            <el-option
              v-for="c in categoryOptions"
              :key="c.id"
              :label="c.name"
              :value="c.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="fetchData" v-ripple>搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="table-card">
      <el-table v-liquid-row :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="productCode" label="商品编码" width="140" />
        <el-table-column prop="productName" label="商品名称" min-width="160" />
        <el-table-column prop="warehouseName" label="仓库" width="140" />
        <el-table-column label="库存数量" width="120">
          <template #default="{ row }">
            <span :class="stockClass(row)">
              {{ row.quantity ?? 0 }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="location" label="库位" width="120" />
        <el-table-column prop="batchNo" label="批号" width="140" />
        <el-table-column prop="productionDate" label="生产日期" width="120" />
        <el-table-column prop="expiryDate" label="有效期" width="120" />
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
import { Download } from '@element-plus/icons-vue'
import PageHeader from '@/components/common/PageHeader.vue'
import { stockApi } from '@/api/stock'
import { warehouseApi, type Warehouse } from '@/api/warehouse'
import { categoryApi, type Category } from '@/api/products'
import { exportToExcel } from '@/utils/excel'

const tableData = ref<Record<string, unknown>[]>([])
const loading = ref(false)
const warehouseOptions = ref<Warehouse[]>([])
const categoryOptions = ref<Category[]>([])

const searchForm = reactive({
  keyword: '',
  warehouseId: null as number | null,
  categoryId: null as number | null
})

const pagination = reactive({
  page: 1,
  pageSize: 10,
  total: 0
})

function stockClass(row: Record<string, unknown>): string {
  const qty = (row.quantity as number) ?? 0
  const minStock = (row.minStock as number) ?? 0
  if (qty <= 0) return 'stock-critical'
  if (qty < minStock) return 'stock-warning'
  return 'stock-normal'
}

async function fetchData() {
  loading.value = true
  try {
    const res = await stockApi.overview({
      page: pagination.page,
      pageSize: pagination.pageSize,
      keyword: searchForm.keyword || undefined,
      warehouseId: searchForm.warehouseId ?? undefined,
      categoryId: searchForm.categoryId ?? undefined
    })
    const innerData = res.data.data as { records?: Record<string, unknown>[]; total?: number }
    if (innerData) {
      tableData.value = innerData.records ?? (innerData as unknown as Record<string, unknown>[])
      pagination.total = innerData.total ?? 0
    }
  } catch { /* handled by interceptor */ }
  finally { loading.value = false }
}

function resetSearch() {
  searchForm.keyword = ''
  searchForm.warehouseId = null
  searchForm.categoryId = null
  pagination.page = 1
  fetchData()
}

async function fetchOptions() {
  try {
    const [whRes, catRes] = await Promise.all([
      warehouseApi.list({ page: 1, pageSize: 100 }),
      categoryApi.list()
    ])
    const whData = whRes.data.data as { records?: Warehouse[] } | Warehouse[]
    warehouseOptions.value = (whData as { records?: Warehouse[] })?.records ?? (whData as Warehouse[]) ?? []
    const catInner = catRes.data.data as { records?: Category[] } | Category[]
    categoryOptions.value = (catInner as { records?: Category[] })?.records ?? (catInner as Category[]) ?? []
  } catch { /* handled by interceptor */ }
}

function handleExport() {
  const columns = [
    { prop: 'productCode', label: '商品编码' },
    { prop: 'productName', label: '商品名称' },
    { prop: 'warehouseName', label: '仓库' },
    { prop: 'quantity', label: '库存数量' },
    { prop: 'location', label: '库位' },
    { prop: 'batchNo', label: '批号' },
    { prop: 'productionDate', label: '生产日期' },
    { prop: 'expiryDate', label: '有效期' }
  ]
  exportToExcel(tableData.value, '库存总览', columns)
}

onMounted(() => {
  fetchData()
  fetchOptions()
})
</script>

<style scoped>
.stock-overview {
  max-width: 1400px;
}

.filter-card {
  border: 1px solid var(--color-border);
  border-radius: var(--radius-lg);
  margin-bottom: var(--space-4);
}

.table-card {
  border: 1px solid var(--color-border);
  border-radius: var(--radius-lg);
}

.table-pagination {
  margin-top: var(--space-4);
  justify-content: flex-end;
}

.stock-normal {
  color: #059669;
  font-weight: var(--font-semibold);
}

.stock-warning {
  color: #D97706;
  font-weight: var(--font-semibold);
}

.stock-critical {
  color: #DC2626;
  font-weight: var(--font-semibold);
}
</style>
