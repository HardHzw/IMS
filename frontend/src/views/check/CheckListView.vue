<template>
  <div class="page-container">
    <PageHeader title="盘点管理">
      <template #actions>
        <el-button type="primary" @click="$router.push('/check/create')">
          <el-icon><Plus /></el-icon> 新建盘点
        </el-button>
      </template>
    </PageHeader>

    <el-card>
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="盘点编号">
          <el-input v-model="searchForm.checkNo" placeholder="盘点编号" clearable />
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
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="全部" clearable style="width: 150px">
            <el-option label="盘点中" value="IN_PROGRESS" />
            <el-option label="已完成" value="COMPLETED" />
            <el-option label="已取消" value="CANCELLED" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="fetchData">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="page-card">
      <el-table :data="tableData" v-loading="loading" border stripe>
        <el-table-column prop="checkNo" label="盘点编号" min-width="160" />
        <el-table-column prop="warehouseName" label="仓库" width="140" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag
              :type="row.status === 'COMPLETED' ? 'success' : row.status === 'CANCELLED' ? 'danger' : 'warning'"
              size="small"
            >
              {{ row.status === 'COMPLETED' ? '已完成' : row.status === 'CANCELLED' ? '已取消' : '盘点中' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="itemCount" label="盘点商品数" width="120" />
        <el-table-column prop="createdAt" label="创建时间" min-width="160" />
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="$router.push(`/check/${row.id}`)">查看</el-button>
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
import { Plus } from '@element-plus/icons-vue'
import PageHeader from '@/components/common/PageHeader.vue'
import { checkApi } from '@/api/check'
import { warehouseApi, type Warehouse } from '@/api/warehouse'

const tableData = ref<Record<string, unknown>[]>([])
const loading = ref(false)
const warehouseOptions = ref<Warehouse[]>([])

const searchForm = reactive({
  checkNo: '',
  warehouseId: null as number | null,
  status: ''
})

const pagination = reactive({
  page: 1,
  pageSize: 10,
  total: 0
})

async function fetchData() {
  loading.value = true
  try {
    const res = await checkApi.list({
      page: pagination.page,
      pageSize: pagination.pageSize,
      checkNo: searchForm.checkNo || undefined,
      warehouseId: searchForm.warehouseId ?? undefined,
      status: searchForm.status || undefined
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

function resetSearch() {
  searchForm.checkNo = ''
  searchForm.warehouseId = null
  searchForm.status = ''
  pagination.page = 1
  fetchData()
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
