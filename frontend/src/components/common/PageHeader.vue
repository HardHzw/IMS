<template>
  <div class="page-header">
    <div class="page-header-left">
      <el-button v-if="showBack" @click="$router.back()" :icon="ArrowLeft" text>
        返回
      </el-button>
      <h2>{{ title }}</h2>
    </div>
    <div class="page-header-right">
      <slot name="actions" />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ArrowLeft } from '@element-plus/icons-vue'

defineProps<{
  title: string
  showBack?: boolean
}>()
</script>

<style scoped>
.page-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: var(--space-5);
  padding: var(--space-4) 0;
  border-bottom: 1px solid var(--color-border);
}

.page-header-left {
  display: flex;
  align-items: center;
  gap: var(--space-3);
}

.page-header-left h2 {
  font-size: var(--text-xl);
  font-weight: var(--font-semibold);
  color: var(--color-text-primary);
  margin: 0;
}

.page-header-right {
  display: flex;
  align-items: center;
  gap: var(--space-3);
}
</style>
