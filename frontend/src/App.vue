<template>
  <router-view v-slot="{ Component, route }">
    <transition :name="transitionName" mode="out-in">
      <component :is="Component" :key="route.path" />
    </transition>
  </router-view>
</template>

<script setup lang="ts">
import { ref, watch } from 'vue'
import { useRouter } from 'vue-router'

const router = useRouter()
const transitionName = ref('page-slide')

watch(() => router.currentRoute.value, (to, from) => {
  const toDepth = to.path.split('/').length
  const fromDepth = from.path.split('/').length
  transitionName.value = toDepth >= fromDepth ? 'page-slide' : 'page-slide-back'
})
</script>

<style>
.page-slide-enter-active,
.page-slide-leave-active {
  transition: all 0.2s ease-out;
}
.page-slide-enter-from {
  opacity: 0;
  transform: translateX(16px);
}
.page-slide-leave-to {
  opacity: 0;
  transform: translateX(-16px);
}

.page-slide-back-enter-active,
.page-slide-back-leave-active {
  transition: all 0.2s ease-out;
}
.page-slide-back-enter-from {
  opacity: 0;
  transform: translateX(-16px);
}
.page-slide-back-leave-to {
  opacity: 0;
  transform: translateX(16px);
}
</style>
