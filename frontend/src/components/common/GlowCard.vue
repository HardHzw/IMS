<template>
  <div
    ref="cardRef"
    class="glow-card"
    :class="[
      `glow-card--${glowColor}`,
      { 'glow-card--clickable': clickable, 'glow-card--hover-glow': hoverGlow }
    ]"
    @click="clickable && $emit('click')"
    @mousemove="onMouseMove"
    @mouseenter="onMouseEnter"
    @mouseleave="onMouseLeave"
  >
    <div ref="glowRef" class="glow-card__glow"></div>
    <div v-if="$slots.header || title" class="glow-card__header">
      <slot name="header">
        <span class="glow-card__title">{{ title }}</span>
        <span v-if="subtitle" class="glow-card__subtitle">{{ subtitle }}</span>
      </slot>
    </div>
    <div class="glow-card__body">
      <slot />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useEnhancedTilt } from '@/composables/useGsap'

withDefaults(defineProps<{
  title?: string
  subtitle?: string
  glowColor?: 'primary' | 'success' | 'warning' | 'purple' | 'danger'
  clickable?: boolean
  hoverGlow?: boolean
}>(), {
  glowColor: 'primary',
  clickable: false,
  hoverGlow: false,
})

defineEmits<{
  (e: 'click'): void
}>()

const cardRef = ref<HTMLElement>()
const glowRef = ref<HTMLElement>()

const { onMouseMove, onMouseEnter, onMouseLeave } = useEnhancedTilt(cardRef, glowRef)
</script>

<style scoped>
.glow-card {
  background: var(--color-surface);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-xl);
  overflow: hidden;
  transition: all 0.35s var(--ease-spring-soft);
  position: relative;
  box-shadow: var(--shadow-card);
  transform-style: preserve-3d;
}

.glow-card__glow {
  position: absolute;
  width: 180px;
  height: 180px;
  border-radius: 50%;
  pointer-events: none;
  z-index: 0;
  top: 50%;
  left: 50%;
  margin-left: -90px;
  margin-top: -90px;
  opacity: 0;
  transition: opacity 0.3s ease;
}

.glow-card--primary .glow-card__glow { background: radial-gradient(circle, rgba(99, 102, 241, 0.15), transparent 70%); }
.glow-card--success .glow-card__glow { background: radial-gradient(circle, rgba(16, 185, 129, 0.12), transparent 70%); }
.glow-card--warning .glow-card__glow { background: radial-gradient(circle, rgba(245, 158, 11, 0.12), transparent 70%); }
.glow-card--purple .glow-card__glow { background: radial-gradient(circle, rgba(139, 92, 246, 0.12), transparent 70%); }
.glow-card--danger .glow-card__glow { background: radial-gradient(circle, rgba(239, 68, 68, 0.10), transparent 70%); }

.glow-card--clickable {
  cursor: pointer;
}

.glow-card--clickable:active {
  transform: scale(0.97);
  transition: transform 0.1s var(--ease-snap);
}

.glow-card__header {
  display: flex;
  align-items: baseline;
  gap: var(--space-2);
  padding: var(--space-4) var(--space-5);
  border-bottom: 1px solid var(--color-border-light);
  position: relative;
  z-index: 1;
}

.glow-card__title {
  font-size: var(--text-base);
  font-weight: var(--font-semibold);
  color: var(--color-text-primary);
}

.glow-card__subtitle {
  font-size: var(--text-xs);
  color: var(--color-text-muted);
}

.glow-card__body {
  padding: var(--space-5);
  position: relative;
  z-index: 1;
}
</style>
