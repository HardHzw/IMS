<template>
  <div class="skeleton-card" :class="{ 'skeleton-card--lines': variant === 'lines' }">
    <div v-if="variant === 'stat'" class="skeleton-stat">
      <div class="skeleton-line skeleton-line--icon" />
      <div class="skeleton-line skeleton-line--short" />
      <div class="skeleton-line skeleton-line--long" />
    </div>
    <template v-else-if="variant === 'table'">
      <div class="skeleton-table-header">
        <div v-for="i in cols" :key="'h' + i" class="skeleton-line"
          :style="{ width: (60 + Math.random() * 30) + '%' }" />
      </div>
      <div v-for="r in rows" :key="'r' + r" class="skeleton-table-row">
        <div v-for="i in cols" :key="'c' + i" class="skeleton-line"
          :style="{ width: (50 + Math.random() * 45) + '%' }" />
      </div>
    </template>
    <template v-else-if="variant === 'lines'">
      <div v-for="i in lines" :key="i" class="skeleton-line"
        :style="{ width: (30 + Math.random() * 65) + '%' }" />
    </template>
    <template v-else>
      <div class="skeleton-line skeleton-line--long" />
      <div class="skeleton-line skeleton-line--medium" />
      <div class="skeleton-line" />
      <div class="skeleton-line skeleton-line--short" />
    </template>
  </div>
</template>

<script setup lang="ts">
withDefaults(defineProps<{
  variant?: 'text' | 'table' | 'stat' | 'lines'
  rows?: number
  cols?: number
  lines?: number
}>(), {
  variant: 'text',
  rows: 3,
  cols: 4,
  lines: 3
})
</script>

<style scoped>
.skeleton-card {
  padding: var(--space-5);
  display: flex;
  flex-direction: column;
  gap: var(--space-3);
}

.skeleton-line {
  height: 14px;
  border-radius: var(--radius-sm);
  background: linear-gradient(
    90deg,
    var(--color-muted) 25%,
    #F1F5F9 50%,
    var(--color-muted) 75%
  );
  background-size: 200% 100%;
  animation: shimmer 1.5s ease-in-out infinite;
  width: 100%;
}

.skeleton-line--long { width: 85%; }
.skeleton-line--medium { width: 60%; }
.skeleton-line--short { width: 35%; }
.skeleton-line--icon {
  width: 48px;
  height: 48px;
  border-radius: var(--radius-md);
  background: linear-gradient(
    90deg,
    var(--color-muted) 25%,
    #F1F5F9 50%,
    var(--color-muted) 75%
  );
  background-size: 200% 100%;
  animation: shimmer 1.5s ease-in-out infinite;
}

.skeleton-stat {
  display: flex;
  flex-direction: column;
  gap: var(--space-2);
  align-items: flex-start;
}

.skeleton-table-header,
.skeleton-table-row {
  display: flex;
  gap: var(--space-4);
}

.skeleton-table-header {
  margin-bottom: var(--space-2);
}

.skeleton-table-row {
  padding: var(--space-2) 0;
  border-bottom: 1px solid var(--color-border-light);
}

@keyframes shimmer {
  0% { background-position: -200% 0; }
  100% { background-position: 200% 0; }
}
</style>
