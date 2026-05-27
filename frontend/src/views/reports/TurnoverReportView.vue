<template>
  <div class="report-page">
    <PageHeader title="周转率报表">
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
        <el-form-item>
          <el-button type="primary" @click="fetchData" v-ripple>查询</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <div class="charts-row">
      <ChartCard
        title="商品周转率 Top10"
        subtitle="周转率排行榜"
        :options="turnoverChartOptions"
        height="360px"
      />
      <ChartCard
        title="出入库汇总"
        subtitle="各商品入库/出库量"
        :options="summaryChartOptions"
        height="360px"
      />
    </div>

    <el-card class="table-card">
      <el-table v-liquid-row :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="productCode" label="商品编码" width="140" />
        <el-table-column prop="productName" label="商品名称" min-width="160" />
        <el-table-column prop="warehouseName" label="仓库" width="140" />
        <el-table-column prop="totalIn" label="总入库" width="100" />
        <el-table-column prop="totalOut" label="总出库" width="100" />
        <el-table-column prop="avgStock" label="平均库存" width="100" />
        <el-table-column prop="turnoverRate" label="周转率" width="100" />
        <el-table-column prop="turnoverDays" label="周转天数" width="100" />
      </el-table>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { Download } from '@element-plus/icons-vue'
import PageHeader from '@/components/common/PageHeader.vue'
import ChartCard from '@/components/common/ChartCard.vue'
import { reportApi } from '@/api/report'
import { exportToExcel } from '@/utils/excel'
import type { EChartsOption } from 'echarts'

const tableData = ref<Record<string, unknown>[]>([])
const loading = ref(false)

const searchForm = reactive({
  dateRange: null as [string, string] | null
})

const turnoverChartOptions = computed<EChartsOption>(() => {
  const top = [...tableData.value]
    .filter(r => (r.turnoverRate as number) > 0)
    .sort((a, b) => (b.turnoverRate as number) - (a.turnoverRate as number))
    .slice(0, 10)

  return {
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    grid: { left: 8, right: 24, top: 8, bottom: 24, containLabel: true },
    xAxis: { type: 'value', axisLabel: { fontSize: 11 } },
    yAxis: {
      type: 'category',
      data: top.map(r => (r.productName as string) || '').reverse(),
      axisLabel: { fontSize: 11 }
    },
    series: [{
      type: 'bar',
      data: top.map(r => (r.turnoverRate as number) || 0).reverse(),
      itemStyle: {
        color: '#059669',
        borderRadius: [0, 6, 6, 0]
      },
      barMaxWidth: 24
    }]
  }
})

const summaryChartOptions = computed<EChartsOption>(() => {
  const names = tableData.value.map(r => (r.productName as string) || '')
  const inData = tableData.value.map(r => (r.totalIn as number) || 0)
  const outData = tableData.value.map(r => (r.totalOut as number) || 0)

  return {
    tooltip: { trigger: 'axis' },
    legend: { data: ['入库', '出库'], bottom: 0 },
    grid: { left: 8, right: 8, top: 8, bottom: 36, containLabel: true },
    xAxis: { type: 'category', data: names, axisLabel: { fontSize: 10, rotate: 30 } },
    yAxis: { type: 'value', axisLabel: { fontSize: 11 } },
    series: [
      {
        name: '入库',
        type: 'bar',
        data: inData,
        itemStyle: { color: '#059669', borderRadius: [6, 6, 0, 0] },
        barMaxWidth: 32
      },
      {
        name: '出库',
        type: 'bar',
        data: outData,
        itemStyle: { color: '#F59E0B', borderRadius: [6, 6, 0, 0] },
        barMaxWidth: 32
      }
    ]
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
    const res = await reportApi.turnoverReport(params)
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

function handleExport() {
  const columns = [
    { prop: 'productCode', label: '商品编码' },
    { prop: 'productName', label: '商品名称' },
    { prop: 'warehouseName', label: '仓库' },
    { prop: 'totalIn', label: '总入库' },
    { prop: 'totalOut', label: '总出库' },
    { prop: 'avgStock', label: '平均库存' },
    { prop: 'turnoverRate', label: '周转率' },
    { prop: 'turnoverDays', label: '周转天数' }
  ]
  exportToExcel(tableData.value, '周转率报表', columns)
}

onMounted(() => {
  fetchData()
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
