<template>
  <div class="page-container" ref="containerRef">
    <PageHeader title="调拨管理">
      <template #actions>
        <el-button type="primary" @click="$router.push('/stock/transfers/create')" v-ripple>
          <el-icon><Plus /></el-icon> 新建调拨单
        </el-button>
      </template>
    </PageHeader>

    <el-card>
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="调拨单号">
          <el-input v-model="searchForm.transferNo" placeholder="调拨单号" clearable />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="全部" clearable style="width: 150px">
            <el-option label="草稿" value="DRAFT" />
            <el-option label="已确认" value="CONFIRMED" />
            <el-option label="已取消" value="CANCELLED" />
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
        <el-table-column prop="transferNo" label="调拨单号" min-width="160" />
        <el-table-column prop="sourceWarehouseName" label="调出仓库" width="140" />
        <el-table-column prop="targetWarehouseName" label="调入仓库" width="140" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag
              :type="row.status === 'CONFIRMED' ? 'success' : row.status === 'CANCELLED' ? 'danger' : 'info'"
              size="small"
            >
              {{ row.status === 'CONFIRMED' ? '已确认' : row.status === 'CANCELLED' ? '已取消' : '草稿' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="itemCount" label="商品数" width="80" />
        <el-table-column prop="createdAt" label="创建时间" min-width="160" />
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="$router.push(`/stock/transfers/${row.id}`)">查看</el-button>
            <el-button
              v-if="row.status === 'DRAFT'"
              link
              type="success"
              size="small"
              @click="handleConfirm(row)"
            >
              确认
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
import { transferApi } from '@/api/transfer'
import { showConfirm } from '@/components/common/ConfirmDialog'
import gsap from 'gsap'

const containerRef = ref<HTMLElement>()

const tableData = ref<Record<string, unknown>[]>([])
const loading = ref(false)

const searchForm = reactive({
  transferNo: '',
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
    const res = await transferApi.list({
      page: pagination.page,
      pageSize: pagination.pageSize,
      transferNo: searchForm.transferNo || undefined,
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
  searchForm.transferNo = ''
  searchForm.status = ''
  pagination.page = 1
  fetchData()
}

async function handleConfirm(row: Record<string, unknown>) {
  try {
    await showConfirm(`确认调拨单 "${row.transferNo}" 吗？将从调出仓库扣减并增加调入仓库库存。`, '确认调拨')
  } catch {
    return
  }
  try {
    await transferApi.confirm(row.id as number)
    ElMessage.success('调拨单已确认')
    fetchData()
  } catch {
    // handled by interceptor
  }
}

onMounted(() => {
  fetchData()

  if (containerRef.value) {
    const cards = containerRef.value.querySelectorAll('.el-card')
    gsap.fromTo(cards,
      { opacity: 0, y: 20 },
      { opacity: 1, y: 0, duration: 0.4, stagger: 0.1, ease: 'power2.out', delay: 0.25 },
    )
  }
})
</script>
