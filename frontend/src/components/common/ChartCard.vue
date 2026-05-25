<template>
  <div class="chart-card">
    <div v-if="title" class="chart-card__header">
      <span class="chart-card__title">{{ title }}</span>
      <span v-if="subtitle" class="chart-card__subtitle">{{ subtitle }}</span>
    </div>
    <div v-if="loading" class="chart-card__loading">
      <span>加载图表...</span>
    </div>
    <div class="chart-card__body" ref="chartRef" v-show="!loading"></div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onBeforeUnmount, watch } from 'vue'

const props = withDefaults(defineProps<{
  title?: string
  subtitle?: string
  options: Record<string, unknown>
  height?: string
}>(), {
  height: '300px'
})

const chartRef = ref<HTMLElement>()
const loading = ref(true)
let chart: { setOption(o: Record<string, unknown>, notMerge?: boolean): void; resize(): void; dispose(): void } | null = null

async function initChart() {
  if (!chartRef.value) return
  try {
    const echarts = await import('echarts')
    chart = echarts.init(chartRef.value)
    chart.setOption(props.options)
  } finally {
    loading.value = false
  }
}

function resizeChart() {
  chart?.resize()
}

onMounted(() => {
  initChart()
  window.addEventListener('resize', resizeChart)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', resizeChart)
  chart?.dispose()
})

watch(() => props.options, (opts) => {
  chart?.setOption(opts, true)
}, { deep: true })
</script>

<style scoped>
.chart-card {
  border: 1px solid var(--color-border);
  border-radius: var(--radius-lg);
  background: var(--color-surface);
  overflow: hidden;
}

.chart-card__header {
  display: flex;
  align-items: baseline;
  gap: var(--space-2);
  padding: var(--space-4) var(--space-5) 0;
}

.chart-card__title {
  font-size: var(--text-base);
  font-weight: var(--font-semibold);
  color: var(--color-text-primary);
}

.chart-card__subtitle {
  font-size: var(--text-xs);
  color: var(--color-text-muted);
}

.chart-card__loading {
  display: flex;
  align-items: center;
  justify-content: center;
  height: v-bind(height);
  color: var(--color-text-muted);
  font-size: var(--text-sm);
}

.chart-card__body {
  width: 100%;
  height: v-bind(height);
}
</style>
