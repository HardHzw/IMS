<template>
  <div class="report-page">
    <PageHeader title="库存报表">
      <template #actions>
        <el-button type="primary" @click="handleExport" v-ripple>
          <el-icon><Download /></el-icon> 导出
        </el-button>
      </template>
    </PageHeader>

    <el-card class="filter-card">
      <el-form :inline="true" :model="searchForm">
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
        title="库存状态分布"
        subtitle="按库存状态统计"
        :options="statusChartOptions"
        height="280px"
      />
      <ChartCard
        title="仓库库存量"
        subtitle="各仓库库存数量对比"
        :options="warehouseChartOptions"
        height="280px"
      />
    </div>

    <el-card class="table-card">
      <el-table v-liquid-row :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="productCode" label="商品编码" width="140" />
        <el-table-column prop="productName" label="商品名称" min-width="160" />
        <el-table-column prop="warehouseName" label="仓库" width="140" />
        <el-table-column prop="quantity" label="当前库存" width="100" />
        <el-table-column prop="minStock" label="库存下限" width="100" />
        <el-table-column prop="maxStock" label="库存上限" width="100" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag
              :type="(row.quantity as number) <= 0 ? 'danger' : (row.quantity as number) < (row.minStock as number) ? 'warning' : 'success'"
              size="small"
            >
              {{ (row.quantity as number) <= 0 ? '缺货' : (row.quantity as number) < (row.minStock as number) ? '偏低' : '正常' }}
            </el-tag>
          </template>
        </el-table-column>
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
import { warehouseApi, type Warehouse } from '@/api/warehouse'
import { exportToExcel } from '@/utils/excel'
import type { EChartsOption } from 'echarts'

const tableData = ref<Record<string, unknown>[]>([])
const loading = ref(false)
const warehouseOptions = ref<Warehouse[]>([])

const searchForm = reactive({
  warehouseId: null as number | null
})

const statusChartOptions = computed<EChartsOption>(() => {
  const normal = tableData.value.filter(r => (r.quantity as number) > 0 && (r.quantity as number) >= ((r.minStock as number) ?? 0)).length
  const low = tableData.value.filter(r => (r.quantity as number) > 0 && (r.quantity as number) < ((r.minStock as number) ?? 0)).length
  const out = tableData.value.filter(r => (r.quantity as number) <= 0).length

  return {
    tooltip: { trigger: 'item' },
    legend: { bottom: 0 },
    series: [{
      type: 'pie',
      radius: ['50%', '75%'],
      center: ['50%', '45%'],
      avoidLabelOverlap: false,
      itemStyle: { borderRadius: 4, borderColor: 'var(--color-surface)', borderWidth: 3 },
      label: { show: false },
      emphasis: { label: { show: true, fontWeight: 'bold' } },
      data: [
        { value: normal, name: '正常', itemStyle: { color: '#059669' } },
        { value: low, name: '库存偏低', itemStyle: { color: '#D97706' } },
        { value: out, name: '缺货', itemStyle: { color: '#DC2626' } }
      ]
    }]
  }
})

const warehouseChartOptions = computed<EChartsOption>(() => {
  const map = new Map<string, number>()
  for (const r of tableData.value) {
    const name = (r.warehouseName as string) || '未知'
    map.set(name, (map.get(name) || 0) + ((r.quantity as number) || 0))
  }
  const names = [...map.keys()]
  const values = [...map.values()]

  return {
    tooltip: { trigger: 'axis' },
    grid: { left: 8, right: 8, top: 8, bottom: 24, containLabel: true },
    xAxis: { type: 'category', data: names, axisLabel: { fontSize: 11 } },
    yAxis: { type: 'value', axisLabel: { fontSize: 11 } },
    series: [{
      type: 'bar',
      data: values,
      itemStyle: {
        color: '#059669',
        borderRadius: [6, 6, 0, 0]
      },
      barMaxWidth: 48
    }]
  }
})

async function fetchData() {
  loading.value = true
  try {
    const res = await reportApi.stockReport(searchForm.warehouseId ?? undefined)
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
    { prop: 'productCode', label: '商品编码' },
    { prop: 'productName', label: '商品名称' },
    { prop: 'warehouseName', label: '仓库' },
    { prop: 'quantity', label: '当前库存' },
    { prop: 'minStock', label: '库存下限' },
    { prop: 'maxStock', label: '库存上限' }
  ]
  exportToExcel(tableData.value, '库存报表', columns)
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
