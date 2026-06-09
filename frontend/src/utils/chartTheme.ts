export const lightTheme = {
  color: ['#6366F1', '#F59E0B', '#10B981', '#8B5CF6', '#EF4444', '#06B6D4', '#EC4899', '#84CC16'],
  backgroundColor: 'transparent',
  textStyle: {
    color: '#52525B',
    fontFamily: "'Inter', sans-serif",
  },
  title: {
    textStyle: {
      color: '#18181B',
      fontFamily: "'Inter', sans-serif",
      fontWeight: 600,
      fontSize: 14,
    },
  },
  legend: {
    textStyle: { color: '#71717A', fontSize: 12 },
    itemGap: 16,
  },
  tooltip: {
    backgroundColor: 'rgba(255, 255, 255, 0.95)',
    borderColor: 'rgba(0, 0, 0, 0.06)',
    textStyle: { color: '#18181B', fontSize: 13 },
    axisPointer: {
      lineStyle: { color: 'rgba(0, 0, 0, 0.08)' },
    },
    extraCssText: 'box-shadow: 0 4px 20px rgba(0,0,0,0.08); border-radius: 12px; backdrop-filter: blur(12px);',
  },
  categoryAxis: {
    axisLine: { lineStyle: { color: '#E4E4E7' } },
    axisTick: { lineStyle: { color: '#E4E4E7' }, show: false },
    axisLabel: { color: '#A1A1AA', fontSize: 11 },
    splitLine: { show: false },
  },
  valueAxis: {
    axisLine: { show: false },
    axisTick: { show: false },
    axisLabel: { color: '#A1A1AA', fontSize: 11 },
    splitLine: {
      lineStyle: { color: '#F4F4F5', type: 'dashed' },
    },
  },
  grid: {
    containLabel: true,
  },
  line: {
    smooth: true,
    symbol: 'circle',
    symbolSize: 6,
    lineStyle: { width: 2.5, cap: 'round' as const },
    itemStyle: {
      borderWidth: 2,
      borderColor: '#fff',
    },
  },
  bar: {
    itemStyle: {
      borderRadius: [4, 4, 0, 0],
      borderWidth: 0,
    },
  },
}

export const neonTheme = lightTheme
