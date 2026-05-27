<template>
  <div class="dashboard" ref="dashboardRef">
    <div class="page-header slide-in" ref="pageHeader">
      <div>
        <h2>仪表盘</h2>
        <span class="page-subtitle">库存管理概览</span>
      </div>
    </div>

    <div class="stat-grid" ref="statGrid">
      <div v-for="(card, idx) in statCards" :key="card.key" class="stat-card" :class="card.cssClass" :ref="el => setStatRef(idx, el)">
        <div class="stat-card__glow"></div>
        <div class="stat-card__content">
          <div class="stat-card__icon">
            <el-icon :size="22"><component :is="card.icon" /></el-icon>
          </div>
          <div class="stat-card__body">
            <span class="stat-card__label">{{ card.label }}</span>
            <span class="stat-card__value">
              <template v-if="statsLoaded">{{ animated[card.key] }}</template>
              <span v-else class="skeleton-value">&mdash;</span>
            </span>
            <span class="stat-card__trend" :class="card.trendClass">
              <span class="trend-arrow" v-if="card.trendClass === 'up'">&#8593;</span>
              <span class="trend-arrow" v-else-if="card.trendClass === 'down'">&#8595;</span>
              {{ card.trend }}
            </span>
          </div>
        </div>
      </div>
    </div>

    <div class="dashboard-grid" ref="gridRef">
      <div class="dashboard-main" ref="mainRef">
        <el-card class="section-card" ref="quickActionsCard">
          <template #header>
            <div class="card-header">
              <span class="card-header__title">快捷操作</span>
            </div>
          </template>
          <div class="quick-actions">
            <button class="quick-action" @click="$router.push('/stock/in/create')" v-ripple>
              <span class="quick-action__icon qa--in"><el-icon :size="20"><Download /></el-icon></span>
              <span class="quick-action__text">新建入库</span>
            </button>
            <button class="quick-action" @click="$router.push('/stock/out/create')" v-ripple>
              <span class="quick-action__icon qa--out"><el-icon :size="20"><Upload /></el-icon></span>
              <span class="quick-action__text">新建出库</span>
            </button>
            <button class="quick-action" @click="$router.push('/purchase/orders/create')" v-ripple>
              <span class="quick-action__icon qa--purchase"><el-icon :size="20"><Tickets /></el-icon></span>
              <span class="quick-action__text">新建采购</span>
            </button>
          </div>
        </el-card>

        <el-card class="section-card" ref="stockInCard">
          <template #header>
            <div class="card-header">
              <span class="card-header__title">最近入库</span>
              <el-button text size="small" @click="$router.push('/stock/in')">全部</el-button>
            </div>
          </template>
          <SkeletonCard v-if="loadingStockIn" variant="table" :rows="5" :cols="4" />
          <el-table v-else :data="recentStockIns" size="small">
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

        <el-card class="section-card" ref="stockOutCard">
          <template #header>
            <div class="card-header">
              <span class="card-header__title">最近出库</span>
              <el-button text size="small" @click="$router.push('/stock/out')">全部</el-button>
            </div>
          </template>
          <SkeletonCard v-if="loadingStockOut" variant="table" :rows="5" :cols="4" />
          <el-table v-else :data="recentStockOuts" size="small">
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

      <div class="dashboard-side" ref="sideRef">
        <div ref="chartDist">
          <ChartCard
            title="库存分布"
            subtitle="按仓库统计库存占比"
            :options="stockDistOptions"
            height="280px"
          />
        </div>

        <div ref="chartTrend">
          <ChartCard
            title="近期趋势"
            subtitle="近7天出入库趋势"
            :options="trendOptions"
            height="280px"
          />
        </div>

        <el-card class="section-card" ref="alertCard">
          <template #header>
            <div class="card-header">
              <span class="card-header__title">低库存预警</span>
              <el-button text size="small" @click="$router.push('/alerts/list')">全部</el-button>
            </div>
          </template>
          <div class="empty-state" v-if="stats.activeAlerts === 0">
            <el-icon :size="28"><SuccessFilled /></el-icon>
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
import { reactive, ref, onMounted, computed, watch, nextTick } from 'vue'
import {
  Box, Clock, WarningFilled, DataAnalysis, Download, Upload, Tickets, SuccessFilled,
} from '@element-plus/icons-vue'
import { stockApi, stockInApi, stockOutApi } from '@/api/stock'
import request from '@/api/request'
import SkeletonCard from '@/components/common/SkeletonCard.vue'
import ChartCard from '@/components/common/ChartCard.vue'
import gsap from 'gsap'

interface Stats {
  totalProducts: number
  pendingApprovals: number
  activeAlerts: number
  todayTransactions: number
}

const dashboardRef = ref<HTMLElement>()
const pageHeader = ref<HTMLElement>()
const statGrid = ref<HTMLElement>()
const gridRef = ref<HTMLElement>()
const mainRef = ref<HTMLElement>()
const sideRef = ref<HTMLElement>()
const quickActionsCard = ref<HTMLElement>()
const stockInCard = ref<HTMLElement>()
const stockOutCard = ref<HTMLElement>()
const alertCard = ref<HTMLElement>()
const chartDist = ref<HTMLElement>()
const chartTrend = ref<HTMLElement>()

const statRefs: Record<number, HTMLElement | null> = {}
function setStatRef(idx: number, el: unknown) {
  statRefs[idx] = el as HTMLElement | null
}

const stats = reactive<Stats>({
  totalProducts: 0, pendingApprovals: 0, activeAlerts: 0, todayTransactions: 0,
})
const statsLoaded = ref(false)

const animated = reactive({
  totalProducts: '0', pendingApprovals: '0', activeAlerts: '0', todayTransactions: '0',
})

function animateValue(key: string, target: number) {
  const obj = { val: 0 }
  gsap.to(obj, {
    val: target,
    duration: 1.0,
    ease: 'back.out(1.5)',
    onUpdate: () => {
      const k = key as keyof typeof animated
      animated[k] = String(Math.round(obj.val))
    },
  })
}

watch(() => stats.totalProducts, (v) => { if (v > 0) animateValue('totalProducts', v) })
watch(() => stats.pendingApprovals, (v) => { if (v > 0) animateValue('pendingApprovals', v) })
watch(() => stats.activeAlerts, (v) => { if (v > 0) animateValue('activeAlerts', v) })
watch(() => stats.todayTransactions, (v) => { if (v > 0) animateValue('todayTransactions', v) })

type StatKey = keyof typeof animated

const statCards: { key: StatKey; label: string; trend: string; trendClass: string; icon: typeof Box; cssClass: string }[] = [
  { key: 'totalProducts', label: '库存商品数', trend: '较上月 +12%', trendClass: 'up', icon: Box, cssClass: 'stat-card--products' },
  { key: 'pendingApprovals', label: '待审批单据', trend: '需及时处理', trendClass: 'warn', icon: Clock, cssClass: 'stat-card--pending' },
  { key: 'activeAlerts', label: '库存预警', trend: '超出安全库存', trendClass: 'down', icon: WarningFilled, cssClass: 'stat-card--alert' },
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
    radius: ['55%', '80%'],
    center: ['50%', '48%'],
    itemStyle: { borderRadius: 6, borderColor: '#FFFFFF', borderWidth: 3 },
    label: { show: false },
    emphasis: { label: { show: true, fontWeight: 'bold' } },
    data: [
      { value: 1, name: '仓库 1', itemStyle: { color: '#6366F1' } },
    ],
  }],
}))

const trendOptions = computed(() => ({
  tooltip: { trigger: 'axis' },
  grid: { left: 0, right: 8, top: 8, bottom: 20, containLabel: true },
  xAxis: { type: 'category', data: ['1d', '2d', '3d', '4d', '5d', '6d', '7d'], axisLabel: { fontSize: 11, color: '#A1A1AA' } },
  yAxis: { type: 'value', axisLabel: { fontSize: 11, color: '#A1A1AA' }, splitLine: { lineStyle: { color: '#F4F4F5' } } },
  series: [
    { name: '', type: 'line', data: [0, 0, 0, 0, 1, 0, 0], smooth: true, symbol: 'none',
      lineStyle: { color: '#6366F1', width: 2.5 },
      areaStyle: { color: { type: 'linear', x: 0, y: 0, x2: 0, y2: 1,
      colorStops: [{ offset: 0, color: 'rgba(99,102,241,0.10)' }, { offset: 1, color: 'rgba(99,102,241,0)' }] } } },
  ],
}))

async function fetchOverview() {
  try {
    const res = await request.get('/stock/stats')
    const data = res.data.data as Record<string, number> | undefined
    if (data) {
      stats.totalProducts = data.totalProducts ?? 0
      stats.pendingApprovals = data.pendingApprovals ?? 0
      stats.activeAlerts = data.activeAlerts ?? 0
      stats.todayTransactions = data.todayTransactions ?? 0
    }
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
  // L1 Editorial sequence — timed reveal
  const timeline = gsap.timeline({ defaults: { ease: 'expo.out' } })

  // Step 1: Page header + accent bar
  if (pageHeader.value) {
    timeline.fromTo(pageHeader.value,
      { opacity: 0, y: -20, clipPath: 'inset(0 0 100% 0)' },
      { opacity: 1, y: 0, clipPath: 'inset(0 0 0 0)', duration: 0.7 },
      0,
    )
  }

  // Step 2: Stat cards — liquid wave
  const statEls = Object.values(statRefs).filter(Boolean) as HTMLElement[]
  if (statEls.length > 0) {
    timeline.fromTo(statEls,
      { opacity: 0, y: 32, scale: 0.9, filter: 'blur(4px)' },
      {
        opacity: 1, y: 0, scale: 1, filter: 'blur(0)',
        duration: 0.65,
        stagger: 0.08,
        ease: 'cubic-bezier(0.76, 0, 0.24, 1)',
      },
      0.15,
    )
  }

  // Step 3: Quick actions card
  const qaEl = quickActionsCard.value?.$el ?? quickActionsCard.value
  if (qaEl) {
    timeline.fromTo(qaEl,
      { opacity: 0, y: 24 },
      { opacity: 1, y: 0, duration: 0.5, ease: 'cubic-bezier(0.76, 0, 0.24, 1)' },
      0.55,
    )
  }

  // Step 4: Table cards — staggered
  const tableCards = [
    stockInCard.value?.$el ?? stockInCard.value,
    stockOutCard.value?.$el ?? stockOutCard.value,
  ].filter(Boolean) as HTMLElement[]

  tableCards.forEach((card, i) => {
    if (!card) return
    timeline.fromTo(card,
      { opacity: 0, y: 28 },
      { opacity: 1, y: 0, duration: 0.5, ease: 'cubic-bezier(0.76, 0, 0.24, 1)' },
      0.7 + i * 0.1,
    )
  })

  // Step 5: Chart cards
  const chartCards = [chartDist.value, chartTrend.value].filter(Boolean) as HTMLElement[]
  chartCards.forEach((card, i) => {
    if (!card) return
    timeline.fromTo(card,
      { opacity: 0, y: 28, scale: 0.96 },
      { opacity: 1, y: 0, scale: 1, duration: 0.55, ease: 'cubic-bezier(0.76, 0, 0.24, 1)' },
      0.85 + i * 0.12,
    )
  })

  // Step 6: Alert card
  const alEl = alertCard.value?.$el ?? alertCard.value
  if (alEl) {
    timeline.fromTo(alEl,
      { opacity: 0, y: 24 },
      { opacity: 1, y: 0, duration: 0.4, ease: 'expo.out' },
      1.05,
    )
  }

  await Promise.all([
    fetchOverview(), fetchRecentStockIns(), fetchRecentStockOuts(),
  ])
  statsLoaded.value = true
})
</script>

<style scoped>
.dashboard {
  max-width: 1400px;
  position: relative;
  z-index: 1;
}

/* Page header */
.page-header {
  margin-bottom: var(--space-6);
  padding-bottom: 0;
}

.page-header h2 {
  font-size: var(--text-3xl);
  font-weight: 700;
  color: var(--color-text-primary);
  margin: 0 0 2px;
  letter-spacing: -0.01em;
}

.page-subtitle {
  font-size: var(--text-sm);
  color: var(--color-text-muted);
}

/* Stat grid */
.stat-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: var(--space-5);
  margin-bottom: var(--space-6);
}

/* Stat card — frosted glass premium */
.stat-card {
  background: var(--glass-bg);
  backdrop-filter: blur(var(--glass-blur)) saturate(var(--glass-saturate));
  -webkit-backdrop-filter: blur(var(--glass-blur)) saturate(var(--glass-saturate));
  border: 1px solid var(--glass-border);
  border-radius: var(--radius-xl);
  padding: 0;
  cursor: default;
  position: relative;
  overflow: hidden;
  transition: all var(--transition-normal);
  box-shadow: var(--shadow-card);
}

/* Subtle gradient top bar */
.stat-card::before {
  content: '';
  position: absolute;
  top: 0; left: 0; right: 0;
  height: 3px;
  border-radius: 3px 3px 0 0;
  z-index: 2;
  transition: opacity var(--transition-normal);
}

.stat-card--products::before { background: var(--gradient-primary); }
.stat-card--pending::before { background: var(--gradient-accent); }
.stat-card--alert::before { background: linear-gradient(135deg, #DC2626, #EF4444); }
.stat-card--transactions::before { background: linear-gradient(135deg, #059669, #10B981); }

.stat-card:hover {
  border-color: var(--glass-border-hover);
  box-shadow: var(--shadow-card-hover);
  transform: translateY(-2px);
}

/* Corner glow on hover */
.stat-card__glow {
  position: absolute;
  top: -50%; right: -30%;
  width: 100px; height: 100px;
  border-radius: 50%;
  opacity: 0;
  transition: opacity var(--transition-normal);
  pointer-events: none;
  z-index: 0;
}

.stat-card--products .stat-card__glow { background: rgba(99, 102, 241, 0.12); filter: blur(40px); }
.stat-card--pending .stat-card__glow { background: rgba(245, 158, 11, 0.12); filter: blur(40px); }
.stat-card--alert .stat-card__glow { background: rgba(239, 68, 68, 0.10); filter: blur(40px); }
.stat-card--transactions .stat-card__glow { background: rgba(16, 185, 129, 0.10); filter: blur(40px); }

.stat-card:hover .stat-card__glow {
  opacity: 1;
}

.stat-card__content {
  display: flex;
  align-items: center;
  gap: var(--space-4);
  padding: var(--space-5);
  position: relative;
  z-index: 1;
}

.stat-card__icon {
  width: 52px; height: 52px;
  border-radius: var(--radius-lg);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  transition: transform var(--transition-normal);
}

.stat-card:hover .stat-card__icon {
  transform: scale(1.05);
}

.stat-card--products .stat-card__icon { background: var(--color-primary-subtle); color: var(--color-primary); }
.stat-card--pending .stat-card__icon { background: var(--color-warning-subtle); color: #D97706; }
.stat-card--alert .stat-card__icon { background: var(--color-danger-subtle); color: #DC2626; }
.stat-card--transactions .stat-card__icon { background: var(--color-success-subtle); color: #059669; }

.stat-card__body {
  display: flex;
  flex-direction: column;
  gap: 2px;
  min-width: 0;
}

.stat-card__label {
  font-size: var(--text-xs);
  color: var(--color-text-muted);
  font-weight: var(--font-medium);
  letter-spacing: 0.02em;
}

.stat-card__value {
  font-size: 28px;
  font-weight: 800;
  color: var(--color-text-primary);
  line-height: 1.15;
  font-variant-numeric: tabular-nums;
  letter-spacing: -0.02em;
}

.skeleton-value {
  color: var(--color-text-muted);
  font-weight: var(--font-normal);
}

.stat-card__trend {
  font-size: var(--text-xs);
  color: var(--color-text-muted);
  display: flex;
  align-items: center;
  gap: 2px;
}

.trend-arrow {
  font-size: 11px;
}

.stat-card__trend.up { color: #059669; }
.stat-card__trend.down { color: #DC2626; }
.stat-card__trend.warn { color: #D97706; }

/* Dashboard grid layout */
.dashboard-grid {
  display: grid;
  grid-template-columns: 1fr 380px;
  gap: var(--space-5);
}

.dashboard-main {
  display: flex;
  flex-direction: column;
  gap: var(--space-5);
  min-width: 0;
}

.dashboard-side {
  display: flex;
  flex-direction: column;
  gap: var(--space-5);
}

/* Section card */
.section-card {
  border-radius: var(--radius-xl);
}

/* Card header */
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-header__title {
  font-size: var(--text-base);
  font-weight: 600;
  color: var(--color-text-primary);
  letter-spacing: -0.01em;
}

/* Quick actions */
.quick-actions {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: var(--space-3);
}

.quick-action {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: var(--space-3);
  padding: var(--space-5) var(--space-4);
  border: 1px solid var(--glass-border);
  border-radius: var(--radius-lg);
  background: var(--color-surface-hover);
  cursor: pointer;
  transition: all var(--transition-normal);
  font-family: inherit;
  font-size: var(--text-sm);
  color: var(--color-text-primary);
}

.quick-action:hover {
  border-color: var(--glass-border-hover);
  background: white;
  box-shadow: var(--shadow-md);
  transform: translateY(-2px);
}

.quick-action:active {
  transform: scale(0.97);
}

.quick-action__icon {
  width: 44px; height: 44px;
  border-radius: var(--radius-md);
  display: flex;
  align-items: center;
  justify-content: center;
  transition: transform var(--transition-fast);
}

.quick-action:hover .quick-action__icon {
  transform: scale(1.08);
}

.qa--in { background: var(--color-primary-subtle); color: var(--color-primary); }
.qa--out { background: var(--color-warning-subtle); color: #D97706; }
.qa--purchase { background: rgba(139, 92, 246, 0.1); color: #7C3AED; }

/* Empty state */
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: var(--space-4);
  padding: var(--space-10) var(--space-4);
  color: #059669;
  font-size: var(--text-sm);
}

/* Alert list */
.alert-list {
  display: flex;
  flex-direction: column;
  gap: var(--space-2);
}

.alert-item {
  display: flex;
  align-items: center;
  gap: var(--space-3);
  padding: var(--space-3) var(--space-4);
  background: var(--color-danger-subtle);
  border: 1px solid rgba(239, 68, 68, 0.12);
  border-radius: var(--radius-md);
  font-size: var(--text-sm);
  color: var(--color-text-primary);
  transition: all var(--transition-fast);
}

.alert-item:hover {
  background: #FEE2E2;
  border-color: rgba(239, 68, 68, 0.25);
}

.alert-item__dot {
  width: 7px; height: 7px;
  border-radius: 50%;
  background: #EF4444;
  flex-shrink: 0;
  box-shadow: 0 0 0 3px rgba(239, 68, 68, 0.15);
}

/* Entrance animation */
.slide-in {
  animation: fadeUpIn 0.5s cubic-bezier(0.22, 1, 0.36, 1);
}

@keyframes fadeUpIn {
  from { opacity: 0; transform: translateY(12px); }
  to { opacity: 1; transform: translateY(0); }
}

/* Responsive */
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
