<template>
  <span ref="numRef" class="animated-number" :class="{ 'animated-number--pulse': isPulsing }">
    {{ displayValue }}
  </span>
</template>

<script setup lang="ts">
import { ref, watch } from 'vue'
import gsap from 'gsap'

const props = withDefaults(defineProps<{
  value: number
  duration?: number
}>(), {
  duration: 800,
})

const numRef = ref<HTMLElement>()
const displayValue = ref('0')
const isPulsing = ref(false)

let obj = { val: 0 }

function animateValue(target: number) {
  gsap.killTweensOf(obj)
  obj.val = parseInt(displayValue.value) || 0
  gsap.to(obj, {
    val: target,
    duration: props.duration / 1000,
    ease: 'back.out(1.5)',
    onUpdate: () => {
      displayValue.value = String(Math.round(obj.val))
    },
    onComplete: () => {
      isPulsing.value = true
      setTimeout(() => { isPulsing.value = false }, 400)
    },
  })
}

watch(() => props.value, (newVal, oldVal) => {
  if (newVal !== oldVal) {
    animateValue(newVal)
  }
}, { immediate: true })
</script>

<style scoped>
.animated-number {
  font-family: "Fira Code", "Cascadia Code", "Consolas", monospace;
  font-size: inherit;
  font-weight: inherit;
  font-variant-numeric: tabular-nums;
}

.animated-number--pulse {
  animation: numberPulse 0.4s cubic-bezier(0.22, 1, 0.36, 1);
}

@keyframes numberPulse {
  0%   { transform: scale(1); }
  40%  { transform: scale(1.06); color: var(--color-primary); }
  100% { transform: scale(1); }
}
</style>
