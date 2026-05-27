<template>
  <div class="report-page">
    <PageHeader title="出入库报表">
      <template #actions>
        <el-button type="primary" @click="handleExport" v-ripple>
          <el-icon><Download /></el-icon> 导出
        </el-button>
      </template>
    </PageHeader>

    <el-card class="filter-card">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="日期范围">
          <el-date-picker
            v-model="searchForm.dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
          />
        </el-form-item>
        <el-form-item label="仓库">
          <el-select v-model="searchForm.warehouseId" placeholder="全部" clearable style="width: 200px">
            <el-option
              v-for="w in warehouseOptions"
              :key="w.id"
              :label="w.name"
              :value="w.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="fetchData" v-ripple>查询</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <div class="charts-row">
      <ChartCard
        title="每日出入库趋势"
        subtitle="按日期统计入库/出库数量"
        :options="trendChartOptions"
        height="300px"
      />
      <ChartCard
        title="出入库占比"
        subtitle="入库 vs 出库总量"
        :options="ratioChartOptions"
        height="300px"
      />
    </div>

    <el-card class="table-card">
      <SkeletonCard v-if="loading" variant="table" :rows="5" :cols="5" />
      <el-table v-liquid-row v-else :data="tableData" stripe>
        <el-table-column prop="date" label="日期" width="180" />
        <el-table-column prop="productCode" label="商品编码" width="140" />
        <el-table-column prop="productName" label="商品名称" min-width="160" />
        <el-table-column prop="warehouseName" label="仓库" width="140" />
        <el-table-column prop="type" label="类型" width="100">
          <template #default="{ row }">
            <el-tag :type="row.type === 'IN' ? 'success' : 'danger'" size="small">
              {{ row.type === 'IN' ? '入库' : '出库' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="quantity" label="数量" width="100" />
        <el-table-column prop="recordNo" label="单据编号" min-width="160" />
      </el-table>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { Download } from '@element-plus/icons-vue'
import PageHeader from '@/components/common/PageHeader.vue'
import ChartCard from '@/components/common/ChartCard.vue'
import SkeletonCard from '@/components/common/SkeletonCard.vue'
import { reportApi } from '@/api/report'
import { warehouseApi, type Warehouse } from '@/api/warehouse'
import { exportToExcel } from '@/utils/excel'
import type { EChartsOption } from 'echarts'

const tableData = ref<Record<string, unknown>[]>([])
const loading = ref(false)
const warehouseOptions = ref<Warehouse[]>([])

const searchForm = reactive({
  dateRange: null as [string, string] | null,
  warehouseId: null as number | null
})

const trendChartOptions = computed<EChartsOption>(() => {
  const dateMap = new Map<string, { inQty: number; outQty: number }>()
  for (const r of tableData.value) {
    const date = (r.date as string) || ''
    if (!dateMap.has(date)) dateMap.set(date, { inQty: 0, outQty: 0 })
    const entry = dateMap.get(date)!
    if ((r.type as string) === 'IN') {
      entry.inQty += (r.quantity as number) || 0
    } else {
      entry.outQty += (r.quantity as number) || 0
    }
  }
  const sorted = [...dateMap.entries()].sort((a, b) => a[0].localeCompare(b[0]))

  return {
    tooltip: { trigger: 'axis' },
    legend: { data: ['入库', '出库'], bottom: 0 },
    grid: { left: 8, right: 8, top: 8, bottom: 36, containLabel: true },
    xAxis: { type: 'category', data: sorted.map(e => e[0]), axisLabel: { fontSize: 11 } },
    yAxis: { type: 'value', axisLabel: { fontSize: 11 } },
    series: [
      {
        name: '入库',
        type: 'bar',
        data: sorted.map(e => e[1].inQty),
        itemStyle: { color: '#059669', borderRadius: [6, 6, 0, 0] },
        barMaxWidth: 36
      },
      {
        name: '出库',
        type: 'bar',
        data: sorted.map(e => e[1].outQty),
        itemStyle: { color: '#DC2626', borderRadius: [6, 6, 0, 0] },
        barMaxWidth: 36
      }
    ]
  }
})

const ratioChartOptions = computed<EChartsOption>(() => {
  let totalIn = 0
  let totalOut = 0
  for (const r of tableData.value) {
    if ((r.type as string) === 'IN') {
      totalIn += (r.quantity as number) || 0
    } else {
      totalOut += (r.quantity as number) || 0
    }
  }

  return {
    tooltip: { trigger: 'item' },
    legend: { bottom: 0 },
    series: [{
      type: 'pie',
      radius: ['55%', '78%'],
      center: ['50%', '45%'],
      avoidLabelOverlap: false,
      itemStyle: { borderRadius: 4, borderColor: 'var(--color-surface)', borderWidth: 3 },
      label: { show: false },
      emphasis: { label: { show: true, fontWeight: 'bold' } },
      data: [
        { value: totalIn, name: '入库', itemStyle: { color: '#059669' } },
        { value: totalOut, name: '出库', itemStyle: { color: '#DC2626' } }
      ]
    }]
  }
})

async function fetchData() {
  loading.value = true
  try {
    const params: Record<string, unknown> = {}
    if (searchForm.dateRange) {
      params.startDate = searchForm.dateRange[0]
      params.endDate = searchForm.dateRange[1]
    }
    if (searchForm.warehouseId) {
      params.warehouseId = searchForm.warehouseId
    }
    const res = await reportApi.inOutReport(params)
    const data = res.data.data
    if (Array.isArray(data)) {
      tableData.value = data as Record<string, unknown>[]
    } else if (data && typeof data === 'object') {
      const inner = data as { records?: Record<string, unknown>[] }
      tableData.value = inner.records ?? (data as unknown as Record<string, unknown>[])
    }
  } catch { /* handled by interceptor */ }
  finally { loading.value = false }
}

async function fetchWarehouses() {
  try {
    const res = await warehouseApi.list({ page: 1, pageSize: 100 })
    const data = res.data.data as { records?: Warehouse[] } | Warehouse[]
    warehouseOptions.value = (data as { records?: Warehouse[] })?.records ?? (data as Warehouse[]) ?? []
  } catch { /* handled by interceptor */ }
}

function handleExport() {
  const columns = [
    { prop: 'date', label: '日期' },
    { prop: 'productCode', label: '商品编码' },
    { prop: 'productName', label: '商品名称' },
    { prop: 'warehouseName', label: '仓库' },
    { prop: 'type', label: '类型' },
    { prop: 'quantity', label: '数量' },
    { prop: 'recordNo', label: '单据编号' }
  ]
  exportToExcel(tableData.value, '出入库报表', columns)
}

onMounted(() => {
  fetchData()
  fetchWarehouses()
})
</script>

<style scoped>
.report-page {
  max-width: 1400px;
}

.filter-card {
  border: 1px solid var(--color-border);
  border-radius: var(--radius-lg);
  margin-bottom: var(--space-5);
}

.charts-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: var(--space-5);
  margin-bottom: var(--space-5);
}

.table-card {
  border: 1px solid var(--color-border);
  border-radius: var(--radius-lg);
}

@media (max-width: 1024px) {
  .charts-row {
    grid-template-columns: 1fr;
  }
}
</style>
