<template>
  <div class="page-container">
    <PageHeader title="采购订单">
      <template #actions>
        <el-button type="primary" @click="$router.push('/purchase/orders/create')">
          <el-icon><Plus /></el-icon> 新建采购单
        </el-button>
      </template>
    </PageHeader>

    <el-card>
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="订单编号">
          <el-input v-model="searchForm.orderNo" placeholder="订单编号" clearable />
        </el-form-item>
        <el-form-item label="供应商">
          <el-select v-model="searchForm.supplierId" placeholder="全部" clearable style="width: 180px">
            <el-option
              v-for="s in supplierOptions"
              :key="s.id"
              :label="s.name"
              :value="s.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="全部" clearable style="width: 150px">
            <el-option label="草稿" value="DRAFT" />
            <el-option label="已提交" value="SUBMITTED" />
            <el-option label="已审批" value="APPROVED" />
            <el-option label="已收货" value="RECEIVED" />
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
        <el-table-column prop="orderNo" label="订单编号" min-width="160" />
        <el-table-column prop="supplierName" label="供应商" width="140" />
        <el-table-column prop="warehouseName" label="仓库" width="140" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)" size="small">
              {{ statusLabel(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="totalAmount" label="金额" width="120" />
        <el-table-column prop="expectedDate" label="预计到货" width="120" />
        <el-table-column prop="createdAt" label="创建时间" min-width="160" />
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="$router.push(`/purchase/orders/${row.id}`)">查看</el-button>
            <el-button
              v-if="row.status === 'DRAFT'"
              link
              type="warning"
              size="small"
              @click="handleChangeStatus(row, 'SUBMITTED')"
            >
              提交
            </el-button>
            <el-button
              v-if="row.status === 'APPROVED'"
              link
              type="success"
              size="small"
              @click="handleReceive(row)"
            >
              收货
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
import { Plus } from '@element-plus/icons-vue'
import PageHeader from '@/components/common/PageHeader.vue'
import { purchaseOrderApi } from '@/api/purchase'
import { supplierApi, type Supplier } from '@/api/supplier'
import { showConfirm } from '@/components/common/ConfirmDialog'

const tableData = ref<Record<string, unknown>[]>([])
const loading = ref(false)
const supplierOptions = ref<Supplier[]>([])

const searchForm = reactive({
  orderNo: '',
  supplierId: null as number | null,
  status: ''
})

const pagination = reactive({
  page: 1,
  pageSize: 10,
  total: 0
})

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

async function fetchData() {
  loading.value = true
  try {
    const res = await purchaseOrderApi.list({
      page: pagination.page,
      pageSize: pagination.pageSize,
      orderNo: searchForm.orderNo || undefined,
      supplierId: searchForm.supplierId ?? undefined,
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
  searchForm.orderNo = ''
  searchForm.supplierId = null
  searchForm.status = ''
  pagination.page = 1
  fetchData()
}

async function handleChangeStatus(row: Record<string, unknown>, status: string) {
  const label = statusLabel(status)
  try {
    await showConfirm(`确定要${label}订单 "${row.orderNo}" 吗？`, `${label}订单`)
  } catch {
    return
  }
  try {
    await purchaseOrderApi.changeStatus(row.id as number, status)
    ElMessage.success(`订单已${label}`)
    fetchData()
  } catch {
    // handled by interceptor
  }
}

async function handleReceive(row: Record<string, unknown>) {
  try {
    await showConfirm(`确定要收货订单 "${row.orderNo}" 吗？收货后将自动生成入库单。`, '确认收货')
  } catch {
    return
  }
  try {
    await purchaseOrderApi.receive(row.id as number)
    ElMessage.success('已收货，入库单已生成')
    fetchData()
  } catch {
    // handled by interceptor
  }
}

async function fetchSuppliers() {
  try {
    const res = await supplierApi.list({ page: 1, pageSize: 100 })
    const data = res.data.data as { records?: Supplier[] } | Supplier[]
    supplierOptions.value = (data as { records?: Supplier[] })?.records ?? (data as Supplier[]) ?? []
  } catch {
    // handled by interceptor
  }
}

onMounted(() => {
  fetchData()
  fetchSuppliers()
})
</script>
