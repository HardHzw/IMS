<template>
  <div
    class="slider-captcha"
    :class="{
      'slider-captcha--success': status === 'success',
      'slider-captcha--failure': status === 'failure',
      'slider-captcha--dragging': isDragging,
    }"
  >
    <div class="slider-track" ref="trackRef">
      <!-- Background label -->
      <span class="slider-label" :style="{ opacity: labelOpacity }">
        <span class="slider-label__icon">&#8594;</span>
        拖动滑块完成验证
      </span>

      <!-- Filled progress bar -->
      <div class="slider-fill" :style="{ width: fillWidth }"></div>

      <!-- Draggable thumb -->
      <div
        class="slider-thumb"
        :style="{ left: thumbLeft }"
        @mousedown="onDragStart"
        @touchstart.prevent="onDragStart"
      >
        <span class="slider-thumb__icon" v-if="status === 'idle'">
          <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round">
            <polyline points="9 18 15 12 9 6" v-if="!isDragging"></polyline>
            <polyline points="5 12 3 12" v-else></polyline>
            <line x1="9" y1="12" x2="21" y2="12" v-if="isDragging"></line>
            <polyline points="15 6 21 12 15 18"></polyline>
          </svg>
        </span>
        <span class="slider-thumb__icon slider-thumb__icon--check" v-else-if="status === 'success'">
          <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round">
            <polyline points="20 6 9 17 4 12"></polyline>
          </svg>
        </span>
        <span class="slider-thumb__icon slider-thumb__icon--retry" v-else>
          <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round">
            <polyline points="1 4 1 10 7 10"></polyline>
            <path d="M3.51 15a9 9 0 1 0 2.13-9.36L1 10"></path>
          </svg>
        </span>
      </div>
    </div>

    <p class="slider-hint" v-if="status === 'failure'">验证未通过，请重试</p>
    <p class="slider-hint slider-hint--success" v-else-if="status === 'success'">验证通过</p>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onBeforeUnmount } from 'vue'

const emit = defineEmits<{
  (e: 'success'): void
}>()

const TRACK_PADDING = 4
const THUMB_SIZE = 40

const status = ref<'idle' | 'success' | 'failure'>('idle')
const isDragging = ref(false)
const dragOffset = ref(0)
const trackRef = ref<HTMLElement>()
let trackWidth = 0
let maxOffset = 0
let startX = 0
let startOffset = 0

const thumbLeft = computed(() => `${dragOffset.value}px`)
const fillWidth = computed(() => `${dragOffset.value + THUMB_SIZE / 2}px`)
const labelOpacity = computed(() => {
  const progress = maxOffset > 0 ? dragOffset.value / maxOffset : 0
  return Math.max(0, 1 - progress * 2.5)
})

function calcBounds() {
  if (!trackRef.value) return
  trackWidth = trackRef.value.clientWidth
  maxOffset = trackWidth - THUMB_SIZE - TRACK_PADDING * 2
}

function onDragStart(e: MouseEvent | TouchEvent) {
  if (status.value === 'success') return
  if (status.value === 'failure') {
    reset()
    return
  }
  isDragging.value = true
  calcBounds()
  const clientX = 'touches' in e ? e.touches[0].clientX : e.clientX
  startX = clientX
  startOffset = dragOffset.value

  document.addEventListener('mousemove', onDragMove)
  document.addEventListener('mouseup', onDragEnd)
  document.addEventListener('touchmove', onDragMove, { passive: false })
  document.addEventListener('touchend', onDragEnd)
}

function onDragMove(e: MouseEvent | TouchEvent) {
  if (!isDragging.value) return
  e.preventDefault()
  const clientX = 'touches' in e ? e.touches[0].clientX : e.clientX
  const delta = clientX - startX
  const newOffset = Math.max(0, Math.min(maxOffset, startOffset + delta))
  dragOffset.value = newOffset

  if (newOffset >= maxOffset - 2) {
    onVerify()
  }
}

function onDragEnd() {
  if (!isDragging.value) return
  isDragging.value = false

  document.removeEventListener('mousemove', onDragMove)
  document.removeEventListener('mouseup', onDragEnd)
  document.removeEventListener('touchmove', onDragMove)
  document.removeEventListener('touchend', onDragEnd)

  if (status.value === 'idle' && dragOffset.value < maxOffset - 2) {
    // Spring back
    dragOffset.value = 0
  }
}

function onVerify() {
  isDragging.value = false
  document.removeEventListener('mousemove', onDragMove)
  document.removeEventListener('mouseup', onDragEnd)
  document.removeEventListener('touchmove', onDragMove)
  document.removeEventListener('touchend', onDragEnd)

  // Simulate verification (90% pass rate)
  const passed = Math.random() > 0.1
  if (passed) {
    status.value = 'success'
    setTimeout(() => {
      emit('success')
    }, 600)
  } else {
    status.value = 'failure'
    setTimeout(() => {
      reset()
    }, 1200)
  }
}

function reset() {
  status.value = 'idle'
  dragOffset.value = 0
}

onMounted(() => {
  calcBounds()
  window.addEventListener('resize', calcBounds)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', calcBounds)
  document.removeEventListener('mousemove', onDragMove)
  document.removeEventListener('mouseup', onDragEnd)
  document.removeEventListener('touchmove', onDragMove)
  document.removeEventListener('touchend', onDragEnd)
})

defineExpose({ reset })
</script>

<style scoped>
.slider-captcha {
  width: 100%;
  user-select: none;
  -webkit-user-select: none;
}

.slider-track {
  position: relative;
  height: 48px;
  background: var(--color-surface);
  border: 1px solid var(--color-border);
  border-radius: 24px;
  overflow: hidden;
  box-shadow: var(--shadow-xs);
  transition: border-color var(--transition-normal), box-shadow var(--transition-normal);
}

.slider-captcha--dragging .slider-track {
  border-color: var(--color-primary-light);
  box-shadow: var(--ring-primary);
}

.slider-captcha--success .slider-track {
  border-color: #10B981;
  box-shadow: 0 0 0 3px rgba(16, 185, 129, 0.12);
}

.slider-captcha--failure .slider-track {
  border-color: #EF4444;
  box-shadow: 0 0 0 3px rgba(239, 68, 68, 0.12);
  animation: shake 0.5s cubic-bezier(0.36, 0.07, 0.19, 0.97);
}

@keyframes shake {
  0%, 100% { transform: translateX(0); }
  10%, 50%, 90% { transform: translateX(-4px); }
  30%, 70% { transform: translateX(4px); }
}

.slider-label {
  position: absolute;
  inset: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  font-size: var(--text-sm);
  color: var(--color-text-muted);
  pointer-events: none;
  z-index: 1;
  transition: opacity 0.2s ease;
  letter-spacing: 0.02em;
}

.slider-label__icon {
  display: inline-flex;
  font-size: 14px;
}

/* Success/failure text override */
.slider-captcha--success .slider-label {
  color: #059669;
  opacity: 1 !important;
}
.slider-captcha--failure .slider-label {
  color: #DC2626;
  opacity: 1 !important;
}

.slider-fill {
  position: absolute;
  top: 4px;
  left: 4px;
  bottom: 4px;
  background: linear-gradient(90deg,
    rgba(99, 102, 241, 0.08) 0%,
    rgba(99, 102, 241, 0.18) 60%,
    rgba(99, 102, 241, 0.25) 100%
  );
  border-radius: 20px;
  transition: width 0.05s linear;
  z-index: 0;
}

.slider-captcha--success .slider-fill {
  background: linear-gradient(90deg,
    rgba(16, 185, 129, 0.08) 0%,
    rgba(16, 185, 129, 0.2) 60%,
    rgba(16, 185, 129, 0.3) 100%
  );
}

.slider-captcha--failure .slider-fill {
  background: linear-gradient(90deg,
    rgba(239, 68, 68, 0.08) 0%,
    rgba(239, 68, 68, 0.15) 60%,
    rgba(239, 68, 68, 0.2) 100%
  );
}

.slider-thumb {
  position: absolute;
  top: 4px;
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: var(--gradient-primary);
  box-shadow: var(--shadow-button);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  cursor: grab;
  z-index: 2;
  transition: left 0.25s cubic-bezier(0.34, 1.56, 0.64, 1), box-shadow var(--transition-normal);
}

.slider-captcha--dragging .slider-thumb {
  cursor: grabbing;
  box-shadow: var(--shadow-button-hover);
  transform: scale(1.05);
  transition: left 0.05s linear, box-shadow var(--transition-fast), transform var(--transition-fast);
}

.slider-captcha--success .slider-thumb {
  background: linear-gradient(135deg, #059669, #10B981);
  box-shadow: 0 2px 12px rgba(16, 185, 129, 0.3);
  left: auto !important;
  right: 4px;
  cursor: default;
}

.slider-captcha--failure .slider-thumb {
  background: linear-gradient(135deg, #DC2626, #EF4444);
  box-shadow: 0 2px 12px rgba(239, 68, 68, 0.3);
  left: auto !important;
  right: 4px;
  cursor: pointer;
}

.slider-thumb__icon {
  display: flex;
  align-items: center;
  justify-content: center;
  transition: transform var(--transition-fast);
}

.slider-captcha--dragging .slider-thumb__icon {
  transform: scale(0.9);
}

.slider-thumb__icon--check {
  animation: checkPop 0.4s cubic-bezier(0.34, 1.56, 0.64, 1);
}

@keyframes checkPop {
  0% { transform: scale(0); }
  100% { transform: scale(1); }
}

.slider-hint {
  margin: 8px 0 0 4px;
  font-size: var(--text-xs);
  color: #DC2626;
  min-height: 18px;
}

.slider-hint--success {
  color: #059669;
}
</style>
