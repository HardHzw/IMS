<template>
  <div class="page-header" ref="headerRef">
    <div class="page-header-left">
      <el-button v-if="showBack" @click="$router.back()" :icon="ArrowLeft" text>
        返回
      </el-button>
      <h2>{{ title }}</h2>
    </div>
    <div class="page-header-right" ref="actionsRef">
      <slot name="actions" />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ArrowLeft } from '@element-plus/icons-vue'
import gsap from 'gsap'

defineProps<{
  title: string
  showBack?: boolean
}>()

const headerRef = ref<HTMLElement>()
const actionsRef = ref<HTMLElement>()

onMounted(() => {
  if (headerRef.value) {
    gsap.fromTo(headerRef.value,
      { opacity: 0, y: -12 },
      { opacity: 1, y: 0, duration: 0.4, ease: 'power2.out' },
    )
    // Animate the accent line
    gsap.fromTo(headerRef.value.querySelector('::after'),
      { scaleX: 0 },
      { scaleX: 1, duration: 0.4, ease: 'power2.out', delay: 0.2 },
    )
    // Width-based reveal of accent bar
    const bar = headerRef.value.style
    gsap.fromTo(headerRef.value,
      { '--bar-width': '0px' },
      { '--bar-width': '80px', duration: 0.5, ease: 'power3.out', delay: 0.15 },
    )
  }

  if (actionsRef.value && actionsRef.value.children.length > 0) {
    gsap.fromTo(actionsRef.value.children,
      { opacity: 0, x: 12 },
      { opacity: 1, x: 0, duration: 0.35, stagger: 0.06, ease: 'power2.out', delay: 0.15 },
    )
  }
})
</script>

<style scoped>
.page-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: var(--space-5);
  padding: var(--space-4) 0;
  border-bottom: 1px solid var(--color-border);
  position: relative;
}

.page-header::after {
  content: '';
  position: absolute;
  bottom: -1px;
  left: 0;
  width: 80px;
  height: 3px;
  background: var(--color-primary);
  border-radius: 2px;
}

.page-header-left {
  display: flex;
  align-items: center;
  gap: var(--space-3);
}

.page-header-left h2 {
  font-size: var(--text-xl);
  font-weight: var(--font-bold);
  color: var(--color-text-primary);
  margin: 0;
}

.page-header-right {
  display: flex;
  align-items: center;
  gap: var(--space-3);
}
</style>
