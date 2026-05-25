<template>
  <div class="dashboard">
    <div class="page-header">
      <h2>仪表盘</h2>
      <span class="page-subtitle">库存管理概览</span>
    </div>

    <div class="stat-grid">
      <div class="stat-card stat-card--products">
        <div class="stat-card__icon">
          <el-icon :size="28"><Box /></el-icon>
        </div>
        <div class="stat-card__body">
          <span class="stat-card__label">库存商品数</span>
          <span class="stat-card__value">{{ stats.totalProducts }}</span>
        </div>
        <div class="stat-card__trend up">较上月 +12%</div>
      </div>

      <div class="stat-card stat-card--pending">
        <div class="stat-card__icon">
          <el-icon :size="28"><Clock /></el-icon>
        </div>
        <div class="stat-card__body">
          <span class="stat-card__label">待审批单据</span>
          <span class="stat-card__value">{{ stats.pendingApprovals }}</span>
        </div>
        <div class="stat-card__trend down">需及时处理</div>
      </div>

      <div class="stat-card stat-card--alert">
        <div class="stat-card__icon">
          <el-icon :size="28"><WarningFilled /></el-icon>
        </div>
        <div class="stat-card__body">
          <span class="stat-card__label">库存预警</span>
          <span class="stat-card__value">{{ stats.activeAlerts }}</span>
        </div>
        <div class="stat-card__trend warn">超出安全库存</div>
      </div>

      <div class="stat-card stat-card--transactions">
        <div class="stat-card__icon">
          <el-icon :size="28"><DataAnalysis /></el-icon>
        </div>
        <div class="stat-card__body">
          <span class="stat-card__label">今日操作</span>
          <span class="stat-card__value">{{ stats.todayTransactions }}</span>
        </div>
        <div class="stat-card__trend up">出入库笔数</div>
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
              <span class="quick-action__icon qa--in">
                <el-icon :size="22"><Download /></el-icon>
              </span>
              <span class="quick-action__text">新建入库</span>
            </button>
            <button class="quick-action" @click="$router.push('/stock/out/create')">
              <span class="quick-action__icon qa--out">
                <el-icon :size="22"><Upload /></el-icon>
              </span>
              <span class="quick-action__text">新建出库</span>
            </button>
            <button class="quick-action" @click="$router.push('/purchase/orders/create')">
              <span class="quick-action__icon qa--purchase">
                <el-icon :size="22"><Tickets /></el-icon>
              </span>
              <span class="quick-action__text">新建采购</span>
            </button>
            <button class="quick-action" @click="$router.push('/check/create')">
              <span class="quick-action__icon qa--check">
                <el-icon :size="22"><Checked /></el-icon>
              </span>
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
          <el-table :data="recentStockIns" v-loading="loadingStockIn" stripe size="small">
            <el-table-column prop="stockInNo" label="单据编号" min-width="160" />
            <el-table-column prop="warehouseName" label="仓库" min-width="120" />
            <el-table-column prop="type" label="类型" width="100">
              <template #default="{ row }">
                <el-tag size="small" type="primary">{{ row.type || '采购入库' }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag size="small" :type="row.status === '已完成' ? 'success' : 'warning'">
                  {{ row.status || '待审核' }}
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
          <el-table :data="recentStockOuts" v-loading="loadingStockOut" stripe size="small">
            <el-table-column prop="stockOutNo" label="单据编号" min-width="160" />
            <el-table-column prop="warehouseName" label="仓库" min-width="120" />
            <el-table-column prop="type" label="类型" width="100">
              <template #default="{ row }">
                <el-tag size="small" type="warning">{{ row.type || '销售出库' }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag size="small" :type="row.status === '已完成' ? 'success' : 'warning'">
                  {{ row.status || '待审核' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createdAt" label="时间" min-width="160" />
          </el-table>
        </el-card>
      </div>

      <div class="dashboard-side">
        <el-card class="section-card">
          <template #header>
            <div class="card-header">
              <span class="card-header__title">库存分布</span>
            </div>
          </template>
          <div class="chart-placeholder">
            <div class="chart-placeholder__icon">
              <el-icon :size="40"><PieChart /></el-icon>
            </div>
            <span class="chart-placeholder__text">按仓库统计库存占比</span>
            <span class="chart-placeholder__hint">连接后端图表数据后启用</span>
          </div>
        </el-card>

        <el-card class="section-card">
          <template #header>
            <div class="card-header">
              <span class="card-header__title">近期趋势</span>
            </div>
          </template>
          <div class="chart-placeholder">
            <div class="chart-placeholder__icon">
              <el-icon :size="40"><TrendCharts /></el-icon>
            </div>
            <span class="chart-placeholder__text">近7天出入库趋势</span>
            <span class="chart-placeholder__hint">连接后端图表数据后启用</span>
          </div>
        </el-card>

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
            <div class="alert-item" v-for="i in 3" :key="i">
              <span class="alert-item__dot"></span>
              <span class="alert-item__text">商品库存不足预警示例</span>
            </div>
          </div>
        </el-card>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref, onMounted } from 'vue'
import {
  Box,
  Clock,
  WarningFilled,
  DataAnalysis,
  Download,
  Upload,
  Tickets,
  Checked,
  PieChart,
  TrendCharts,
  SuccessFilled
} from '@element-plus/icons-vue'
import { stockApi, stockInApi, stockOutApi } from '@/api/stock'
import request from '@/api/request'

interface Stats {
  totalProducts: number
  pendingApprovals: number
  activeAlerts: number
  todayTransactions: number
}

const stats = reactive<Stats>({
  totalProducts: 0,
  pendingApprovals: 0,
  activeAlerts: 0,
  todayTransactions: 0
})

const recentStockIns = ref<Record<string, unknown>[]>([])
const recentStockOuts = ref<Record<string, unknown>[]>([])
const loadingStockIn = ref(false)
const loadingStockOut = ref(false)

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
    const innerData = res.data.data as { total?: number; length?: number } | undefined
    stats.pendingApprovals = innerData?.total ?? innerData?.length ?? 0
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
  } catch { /* use empty */ }
  finally { loadingStockIn.value = false }
}

async function fetchRecentStockOuts() {
  loadingStockOut.value = true
  try {
    const res = await stockOutApi.list({ page: 1, pageSize: 10 })
    const innerData = res.data.data as { records?: Record<string, unknown>[] } | Record<string, unknown>[]
    recentStockOuts.value = (innerData as { records?: Record<string, unknown>[] })?.records ?? (innerData as Record<string, unknown>[]) ?? []
  } catch { /* use empty */ }
  finally { loadingStockOut.value = false }
}

onMounted(() => {
  fetchOverview()
  fetchPendingApprovals()
  fetchActiveAlerts()
  fetchRecentStockIns()
  fetchRecentStockOuts()
})
</script>

<style scoped>
.dashboard {
  max-width: 1400px;
}

.page-header {
  margin-bottom: var(--space-6);
}

.page-header h2 {
  font-size: var(--text-2xl);
  font-weight: var(--font-bold);
  color: var(--color-text-primary);
  margin: 0 0 4px;
}

.page-subtitle {
  font-size: var(--text-sm);
  color: var(--color-text-secondary);
}

/* === Stat Cards === */
.stat-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: var(--space-5);
  margin-bottom: var(--space-6);
}

.stat-card {
  background: var(--color-surface);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-xl);
  padding: var(--space-5);
  display: flex;
  flex-direction: column;
  gap: var(--space-3);
  transition: box-shadow var(--transition-normal), transform var(--transition-normal);
  cursor: default;
}

.stat-card:hover {
  box-shadow: var(--shadow-md);
  transform: translateY(-2px);
}

.stat-card__icon {
  width: 52px;
  height: 52px;
  border-radius: var(--radius-lg);
  display: flex;
  align-items: center;
  justify-content: center;
}

.stat-card--products .stat-card__icon {
  background: #ECFDF5;
  color: #059669;
}

.stat-card--pending .stat-card__icon {
  background: #FFFBEB;
  color: #D97706;
}

.stat-card--alert .stat-card__icon {
  background: #FEF2F2;
  color: #DC2626;
}

.stat-card--transactions .stat-card__icon {
  background: #EFF6FF;
  color: #3B82F6;
}

.stat-card__body {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.stat-card__label {
  font-size: var(--text-sm);
  color: var(--color-text-secondary);
}

.stat-card__value {
  font-size: 28px;
  font-weight: var(--font-bold);
  color: var(--color-text-primary);
  line-height: 1.2;
  font-variant-numeric: tabular-nums;
}

.stat-card__trend {
  font-size: var(--text-xs);
  padding-top: var(--space-1);
  border-top: 1px solid var(--color-border-light);
}

.stat-card__trend.up { color: #059669; }
.stat-card__trend.down { color: #DC2626; }
.stat-card__trend.warn { color: #D97706; }

/* === Dashboard Grid === */
.dashboard-grid {
  display: grid;
  grid-template-columns: 1fr 360px;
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

/* === Section Card === */
.section-card {
  border: 1px solid var(--color-border);
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-sm);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-header__title {
  font-size: var(--text-base);
  font-weight: var(--font-semibold);
  color: var(--color-text-primary);
}

/* === Quick Actions === */
.quick-actions {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: var(--space-3);
}

.quick-action {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: var(--space-2);
  padding: var(--space-5) var(--space-4);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-lg);
  background: var(--color-surface);
  cursor: pointer;
  transition: all var(--transition-fast);
  font-family: inherit;
  font-size: var(--text-sm);
  color: var(--color-text-primary);
}

.quick-action:hover {
  border-color: var(--color-accent);
  background: #ECFDF5;
  transform: translateY(-1px);
}

.quick-action__icon {
  width: 44px;
  height: 44px;
  border-radius: var(--radius-md);
  display: flex;
  align-items: center;
  justify-content: center;
}

.qa--in { background: #EFF6FF; color: #3B82F6; }
.qa--out { background: #FFFBEB; color: #D97706; }
.qa--purchase { background: #F5F3FF; color: #7C3AED; }
.qa--check { background: #ECFDF5; color: #059669; }

/* === Chart Placeholder === */
.chart-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: var(--space-10) var(--space-5);
  text-align: center;
  gap: var(--space-2);
}

.chart-placeholder__icon {
  color: var(--color-text-muted);
  margin-bottom: var(--space-2);
  opacity: 0.5;
}

.chart-placeholder__text {
  font-size: var(--text-sm);
  color: var(--color-text-secondary);
  font-weight: var(--font-medium);
}

.chart-placeholder__hint {
  font-size: var(--text-xs);
  color: var(--color-text-muted);
}

/* === Empty State === */
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: var(--space-3);
  padding: var(--space-8) var(--space-4);
  color: var(--color-success);
  font-size: var(--text-sm);
}

/* === Alert List === */
.alert-list {
  display: flex;
  flex-direction: column;
  gap: var(--space-3);
}

.alert-item {
  display: flex;
  align-items: center;
  gap: var(--space-3);
  padding: var(--space-3) var(--space-4);
  background: #FEF2F2;
  border-radius: var(--radius-md);
  font-size: var(--text-sm);
  color: #991B1B;
}

.alert-item__dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #DC2626;
  flex-shrink: 0;
}

/* === Responsive === */
@media (max-width: 1200px) {
  .stat-grid {
    grid-template-columns: repeat(2, 1fr);
  }

  .dashboard-grid {
    grid-template-columns: 1fr;
  }

  .quick-actions {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 640px) {
  .stat-grid {
    grid-template-columns: 1fr;
  }

  .quick-actions {
    grid-template-columns: 1fr 1fr;
  }
}
</style>
