<template>
  <div class="chart-card">
    <div v-if="title" class="chart-card__header">
      <span class="chart-card__title">{{ title }}</span>
      <span v-if="subtitle" class="chart-card__subtitle">{{ subtitle }}</span>
    </div>
    <div v-if="loading" class="chart-card__loading">
      <div class="chart-skeleton">
        <div class="chart-skeleton__bar" v-for="i in 6" :key="i"
          :style="{ width: (60 + Math.random() * 35) + '%', animationDelay: (i * 0.1) + 's' }" />
      </div>
    </div>
    <div class="chart-card__body" ref="chartRef" v-if="!loading"></div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onBeforeUnmount, watch, nextTick } from 'vue'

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
let resizeObserver: ResizeObserver | null = null
let initAttempts = 0

async function initChart() {
  loading.value = false
  await nextTick()
  await nextTick() // double tick for v-if DOM render
  if (!chartRef.value) return
  try {
    const echarts = await import('echarts')
    if (!chartRef.value) return
    chart = echarts.init(chartRef.value)
    chart.setOption(props.options)
    resizeObserver = new ResizeObserver(() => { chart?.resize() })
    resizeObserver.observe(chartRef.value)
  } catch (e) {
    // retry once on init failure
    if (initAttempts++ < 1) {
      setTimeout(() => initChart(), 300)
    }
  }
}

onMounted(() => {
  initChart()
})

onBeforeUnmount(() => {
  resizeObserver?.disconnect()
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
  transition: box-shadow var(--transition-normal);
}
.chart-card:hover {
  box-shadow: var(--shadow-md);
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
  align-items: flex-end;
  justify-content: center;
  height: v-bind(height);
  padding: var(--space-5);
  gap: var(--space-2);
}

.chart-skeleton {
  display: flex;
  align-items: flex-end;
  justify-content: space-around;
  width: 100%;
  height: 80%;
  gap: var(--space-3);
  padding: 0 var(--space-4);
}

.chart-skeleton__bar {
  flex: 1;
  background: linear-gradient(180deg, var(--color-border) 0%, var(--color-border-light) 100%);
  border-radius: var(--radius-sm) var(--radius-sm) 0 0;
  min-height: 20%;
  animation: chartPulse 1.5s ease-in-out infinite;
}

@keyframes chartPulse {
  0%, 100% { opacity: 0.4; }
  50% { opacity: 0.8; }
}

.chart-card__body {
  width: 100%;
  height: v-bind(height);
}
</style>
