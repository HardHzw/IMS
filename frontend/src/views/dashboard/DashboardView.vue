<template>
  <div class="dashboard">
    <div class="page-header slide-in">
      <h2>仪表盘</h2>
      <span class="page-subtitle">库存管理概览</span>
    </div>

    <div class="stat-grid">
      <div v-for="card in statCards" :key="card.label" class="stat-card" :class="card.cssClass">
        <div class="stat-card__icon">
          <el-icon :size="28"><component :is="card.icon" /></el-icon>
        </div>
        <div class="stat-card__body">
          <span class="stat-card__label">{{ card.label }}</span>
          <span class="stat-card__value" ref="countRefs">
            <template v-if="statsLoaded">{{ animated[card.key] }}</template>
            <span v-else class="skeleton-value">&mdash;</span>
          </span>
        </div>
        <div class="stat-card__trend" :class="card.trendClass">{{ card.trend }}</div>
      </div>
    </div>

    <div class="dashboard-grid">
      <div class="dashboard-main">
        <el-card class="section-card">
          <template #header>
            <div class="card-header">
              <span class="card-header__title">快捷操作</span>
            </div>
          </template>
          <div class="quick-actions">
            <button class="quick-action" @click="$router.push('/stock/in/create')">
              <span class="quick-action__icon qa--in"><el-icon :size="22"><Download /></el-icon></span>
              <span class="quick-action__text">新建入库</span>
            </button>
            <button class="quick-action" @click="$router.push('/stock/out/create')">
              <span class="quick-action__icon qa--out"><el-icon :size="22"><Upload /></el-icon></span>
              <span class="quick-action__text">新建出库</span>
            </button>
            <button class="quick-action" @click="$router.push('/purchase/orders/create')">
              <span class="quick-action__icon qa--purchase"><el-icon :size="22"><Tickets /></el-icon></span>
              <span class="quick-action__text">新建采购</span>
            </button>
            <button class="quick-action" @click="$router.push('/check/create')">
              <span class="quick-action__icon qa--check"><el-icon :size="22"><Checked /></el-icon></span>
              <span class="quick-action__text">库存盘点</span>
            </button>
          </div>
        </el-card>

        <el-card class="section-card">
          <template #header>
            <div class="card-header">
              <span class="card-header__title">最近入库</span>
              <el-button text size="small" @click="$router.push('/stock/in')">全部</el-button>
            </div>
          </template>
          <SkeletonCard v-if="loadingStockIn" variant="table" :rows="5" :cols="4" />
          <el-table v-else :data="recentStockIns" stripe size="small">
            <el-table-column prop="recordCode" label="单据编号" min-width="160" />
            <el-table-column prop="warehouseName" label="仓库" min-width="120" />
            <el-table-column prop="type" label="类型" width="100">
              <template #default>
                <el-tag size="small" type="primary">采购入库</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag size="small" :type="row.status === 'CONFIRMED' ? 'success' : 'warning'">
                  {{ row.status === 'CONFIRMED' ? '已完成' : row.status }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createdAt" label="时间" min-width="160" />
          </el-table>
        </el-card>

        <el-card class="section-card">
          <template #header>
            <div class="card-header">
              <span class="card-header__title">最近出库</span>
              <el-button text size="small" @click="$router.push('/stock/out')">全部</el-button>
            </div>
          </template>
          <SkeletonCard v-if="loadingStockOut" variant="table" :rows="5" :cols="4" />
          <el-table v-else :data="recentStockOuts" stripe size="small">
            <el-table-column prop="recordCode" label="单据编号" min-width="160" />
            <el-table-column prop="warehouseName" label="仓库" min-width="120" />
            <el-table-column prop="type" label="类型" width="100">
              <template #default>
                <el-tag size="small" type="warning">销售出库</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag size="small" :type="row.status === 'CONFIRMED' ? 'success' : 'warning'">
                  {{ row.status === 'CONFIRMED' ? '已完成' : row.status }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createdAt" label="时间" min-width="160" />
          </el-table>
        </el-card>
      </div>

      <div class="dashboard-side">
        <ChartCard
          title="库存分布"
          subtitle="按仓库统计库存占比"
          :options="stockDistOptions"
          height="280px"
        />

        <ChartCard
          title="近期趋势"
          subtitle="近7天出入库趋势"
          :options="trendOptions"
          height="280px"
        />

        <el-card class="section-card">
          <template #header>
            <div class="card-header">
              <span class="card-header__title">低库存预警</span>
              <el-button text size="small" @click="$router.push('/alerts/list')">全部</el-button>
            </div>
          </template>
          <div class="empty-state" v-if="stats.activeAlerts === 0">
            <el-icon :size="32"><SuccessFilled /></el-icon>
            <span>暂无库存预警</span>
          </div>
          <div v-else class="alert-list">
            <div class="alert-item" v-for="i in Math.min(stats.activeAlerts, 5)" :key="i">
              <span class="alert-item__dot" />
              <span class="alert-item__text">商品库存不足预警</span>
            </div>
          </div>
        </el-card>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref, onMounted, nextTick, computed, watch } from 'vue'
import {
  Box, Clock, WarningFilled, DataAnalysis, Download, Upload, Tickets, Checked, SuccessFilled,
} from '@element-plus/icons-vue'
import { stockApi, stockInApi, stockOutApi } from '@/api/stock'
import request from '@/api/request'
import SkeletonCard from '@/components/common/SkeletonCard.vue'
import ChartCard from '@/components/common/ChartCard.vue'

interface Stats {
  totalProducts: number
  pendingApprovals: number
  activeAlerts: number
  todayTransactions: number
}

const stats = reactive<Stats>({
  totalProducts: 0, pendingApprovals: 0, activeAlerts: 0, todayTransactions: 0,
})
const statsLoaded = ref(false)

const animated = reactive({
  totalProducts: '0', pendingApprovals: '0', activeAlerts: '0', todayTransactions: '0',
})

function animateValue(key: string, target: number) {
  const duration = 800
  const start = performance.now()
  const from = 0
  function tick(now: number) {
    const elapsed = now - start
    const progress = Math.min(elapsed / duration, 1)
    const eased = 1 - Math.pow(1 - progress, 3)
    animated[key as keyof typeof animated] = String(Math.round(from + (target - from) * eased))
    if (progress < 1) requestAnimationFrame(tick)
  }
  requestAnimationFrame(tick)
}

watch(() => stats.totalProducts, (v) => { if (v > 0) animateValue('totalProducts', v) })
watch(() => stats.pendingApprovals, (v) => { if (v > 0) animateValue('pendingApprovals', v) })
watch(() => stats.activeAlerts, (v) => { if (v > 0) animateValue('activeAlerts', v) })
watch(() => stats.todayTransactions, (v) => { if (v > 0) animateValue('todayTransactions', v) })

const statCards = [
  { key: 'totalProducts', label: '库存商品数', trend: '较上月 +12%', trendClass: 'up', icon: Box, cssClass: 'stat-card--products' },
  { key: 'pendingApprovals', label: '待审批单据', trend: '需及时处理', trendClass: 'down', icon: Clock, cssClass: 'stat-card--pending' },
  { key: 'activeAlerts', label: '库存预警', trend: '超出安全库存', trendClass: 'warn', icon: WarningFilled, cssClass: 'stat-card--alert' },
  { key: 'todayTransactions', label: '今日操作', trend: '出入库笔数', trendClass: 'up', icon: DataAnalysis, cssClass: 'stat-card--transactions' },
]

const recentStockIns = ref<Record<string, unknown>[]>([])
const recentStockOuts = ref<Record<string, unknown>[]>([])
const loadingStockIn = ref(true)
const loadingStockOut = ref(true)

const stockDistOptions = computed(() => ({
  tooltip: { trigger: 'item' },
  series: [{
    type: 'pie',
    radius: ['55%', '78%'],
    center: ['50%', '48%'],
    itemStyle: { borderRadius: 4, borderColor: 'var(--color-surface)', borderWidth: 3 },
    label: { show: false },
    emphasis: { label: { show: true, fontWeight: 'bold' } },
    data: [
      { value: 1, name: 'Warehouse 1', itemStyle: { color: '#059669' } },
    ],
  }],
}))

const trendOptions = computed(() => ({
  tooltip: { trigger: 'axis' },
  grid: { left: 8, right: 16, top: 8, bottom: 20, containLabel: true },
  xAxis: { type: 'category', data: ['1d', '2d', '3d', '4d', '5d', '6d', '7d'], axisLabel: { fontSize: 11 }, show: false },
  yAxis: { type: 'value', axisLabel: { fontSize: 11 }, splitLine: { lineStyle: { color: 'var(--color-border-light)' } } },
  series: [
    { name: '', type: 'line', data: [0, 0, 0, 0, 1, 0, 0], smooth: true, symbol: 'none',
      lineStyle: { color: '#059669', width: 2 }, areaStyle: { color: { type: 'linear', x: 0, y: 0, x2: 0, y2: 1,
      colorStops: [{ offset: 0, color: 'rgba(5,150,105,0.15)' }, { offset: 1, color: 'rgba(5,150,105,0)' }] } } },
  ],
}))

async function fetchOverview() {
  try {
    const res = await stockApi.overview({ page: 1, pageSize: 1 })
    const data = res.data.data as Record<string, number> | undefined
    if (data) {
      stats.totalProducts = data.totalProducts ?? data.total ?? 0
    }
  } catch { /* use defaults */ }
}

async function fetchPendingApprovals() {
  try {
    const res = await request.get('/approvals/pending')
    const data = res.data.data
    stats.pendingApprovals = Array.isArray(data) ? data.length : (data as { total?: number })?.total ?? 0
  } catch { /* use defaults */ }
}

async function fetchActiveAlerts() {
  try {
    const res = await request.get('/alerts', { params: { page: 1, pageSize: 5 } })
    const innerData = res.data.data as { total?: number } | undefined
    stats.activeAlerts = innerData?.total ?? 0
  } catch { /* use defaults */ }
}

async function fetchRecentStockIns() {
  loadingStockIn.value = true
  try {
    const res = await stockInApi.list({ page: 1, pageSize: 10 })
    const innerData = res.data.data as { records?: Record<string, unknown>[] } | Record<string, unknown>[]
    recentStockIns.value = (innerData as { records?: Record<string, unknown>[] })?.records ?? (innerData as Record<string, unknown>[]) ?? []
  } catch { /* empty */ }
  finally { loadingStockIn.value = false }
}

async function fetchRecentStockOuts() {
  loadingStockOut.value = true
  try {
    const res = await stockOutApi.list({ page: 1, pageSize: 10 })
    const innerData = res.data.data as { records?: Record<string, unknown>[] } | Record<string, unknown>[]
    recentStockOuts.value = (innerData as { records?: Record<string, unknown>[] })?.records ?? (innerData as Record<string, unknown>[]) ?? []
  } catch { /* empty */ }
  finally { loadingStockOut.value = false }
}

onMounted(async () => {
  await Promise.all([
    fetchOverview(), fetchPendingApprovals(), fetchActiveAlerts(), fetchRecentStockIns(), fetchRecentStockOuts(),
  ])
  statsLoaded.value = true
})
</script>

<style scoped>
.dashboard { max-width: 1400px; }

.page-header { margin-bottom: var(--space-6); }
.page-header h2 {
  font-size: var(--text-2xl); font-weight: var(--font-bold);
  color: var(--color-text-primary); margin: 0 0 4px;
}
.page-subtitle { font-size: var(--text-sm); color: var(--color-text-secondary); }

.stat-grid {
  display: grid; grid-template-columns: repeat(4, 1fr);
  gap: var(--space-5); margin-bottom: var(--space-6);
}

.stat-card {
  background: var(--color-surface); border: 1px solid var(--color-border);
  border-radius: var(--radius-xl); padding: var(--space-5);
  display: flex; flex-direction: column; gap: var(--space-3);
  transition: box-shadow var(--transition-normal), transform var(--transition-normal);
  cursor: default;
}
.stat-card:hover { box-shadow: var(--shadow-md); transform: translateY(-2px); }

.stat-card__icon {
  width: 52px; height: 52px; border-radius: var(--radius-lg);
  display: flex; align-items: center; justify-content: center;
}
.stat-card--products .stat-card__icon { background: rgba(5,150,105,0.1); color: var(--color-success); }
.stat-card--pending .stat-card__icon { background: rgba(217,119,6,0.1); color: var(--color-warning); }
.stat-card--alert .stat-card__icon { background: rgba(220,38,38,0.1); color: var(--color-danger); }
.stat-card--transactions .stat-card__icon { background: rgba(59,130,246,0.1); color: var(--color-info); }

.stat-card__body { display: flex; flex-direction: column; gap: 2px; }
.stat-card__label { font-size: var(--text-sm); color: var(--color-text-secondary); }
.stat-card__value {
  font-size: 28px; font-weight: var(--font-bold);
  color: var(--color-text-primary); line-height: 1.2; font-variant-numeric: tabular-nums;
}
.skeleton-value { color: var(--color-text-muted); }

.stat-card__trend { font-size: var(--text-xs); padding-top: var(--space-1); border-top: 1px solid var(--color-border-light); }
.stat-card__trend.up { color: var(--color-success); }
.stat-card__trend.down { color: var(--color-danger); }
.stat-card__trend.warn { color: var(--color-warning); }

.dashboard-grid { display: grid; grid-template-columns: 1fr 360px; gap: var(--space-5); }
.dashboard-main { display: flex; flex-direction: column; gap: var(--space-5); min-width: 0; }
.dashboard-side { display: flex; flex-direction: column; gap: var(--space-5); }

.section-card { border: 1px solid var(--color-border); border-radius: var(--radius-lg); box-shadow: var(--shadow-sm); }

.card-header { display: flex; justify-content: space-between; align-items: center; }
.card-header__title { font-size: var(--text-base); font-weight: var(--font-semibold); color: var(--color-text-primary); }

.quick-actions { display: grid; grid-template-columns: repeat(4, 1fr); gap: var(--space-3); }
.quick-action {
  display: flex; flex-direction: column; align-items: center; gap: var(--space-2);
  padding: var(--space-5) var(--space-4); border: 1px solid var(--color-border);
  border-radius: var(--radius-lg); background: var(--color-surface);
  cursor: pointer; transition: all var(--transition-fast);
  font-family: inherit; font-size: var(--text-sm); color: var(--color-text-primary);
}
.quick-action:hover { border-color: var(--color-accent); background: rgba(5,150,105,0.05); transform: translateY(-1px); }
.quick-action:active { transform: scale(0.97); }
.quick-action__icon { width: 44px; height: 44px; border-radius: var(--radius-md); display: flex; align-items: center; justify-content: center; }
.qa--in { background: rgba(59,130,246,0.1); color: var(--color-info); }
.qa--out { background: rgba(217,119,6,0.1); color: var(--color-warning); }
.qa--purchase { background: rgba(124,58,237,0.1); color: #7C3AED; }
.qa--check { background: rgba(5,150,105,0.1); color: var(--color-success); }

.empty-state { display: flex; flex-direction: column; align-items: center; gap: var(--space-3); padding: var(--space-8) var(--space-4); color: var(--color-success); font-size: var(--text-sm); }
.alert-list { display: flex; flex-direction: column; gap: var(--space-3); }
.alert-item { display: flex; align-items: center; gap: var(--space-3); padding: var(--space-3) var(--space-4); background: rgba(220,38,38,0.08); border-radius: var(--radius-md); font-size: var(--text-sm); color: var(--color-danger); }
.alert-item__dot { width: 8px; height: 8px; border-radius: 50%; background: var(--color-danger); flex-shrink: 0; }

/* entrance */
.slide-in { animation: slideIn 0.4s ease-out; }
@keyframes slideIn { from { opacity: 0; transform: translateY(12px); } to { opacity: 1; transform: translateY(0); } }

@media (max-width: 1200px) {
  .stat-grid { grid-template-columns: repeat(2, 1fr); }
  .dashboard-grid { grid-template-columns: 1fr; }
  .quick-actions { grid-template-columns: repeat(2, 1fr); }
}
@media (max-width: 640px) {
  .stat-grid { grid-template-columns: 1fr; }
  .quick-actions { grid-template-columns: 1fr 1fr; }
}
</style>
