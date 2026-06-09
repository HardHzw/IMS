<template>
  <el-container class="app-layout">
    <el-aside :style="{ width: sidebarWidth + 'px' }" class="app-aside" ref="asideRef">
      <Sidebar />
    </el-aside>
    <el-container>
      <el-header height="var(--topbar-height)" class="app-header">
        <Topbar />
      </el-header>
      <el-main class="app-main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import { useAppStore } from '@/stores/app'
import Sidebar from './Sidebar.vue'
import Topbar from './Topbar.vue'
import gsap from 'gsap'

const appStore = useAppStore()
const asideRef = ref<HTMLElement>()

const sidebarCollapsedWidth = 64
const sidebarExpandedWidth = 230
const sidebarWidth = ref(sidebarExpandedWidth)

watch(() => appStore.sidebarCollapsed, (collapsed) => {
  if (asideRef.value) {
    const target = collapsed ? sidebarCollapsedWidth : sidebarExpandedWidth
    gsap.to(asideRef.value, {
      '--anim-width': target,
      duration: 0.4,
      ease: 'power3.inOut',
      onUpdate: () => {
        sidebarWidth.value = target
      },
    })
  }
}, { immediate: true })
</script>

<style scoped lang="scss">
.app-layout {
  height: 100vh;
}

.app-aside {
  background-color: var(--sidebar-bg);
  overflow-x: hidden;
}

.app-header {
  background: var(--glass-bg);
  backdrop-filter: blur(var(--glass-blur)) saturate(var(--glass-saturate));
  -webkit-backdrop-filter: blur(var(--glass-blur)) saturate(var(--glass-saturate));
  border-bottom: 1px solid var(--glass-border);
  display: flex;
  align-items: center;
  padding: 0 var(--space-5);
}

.app-main {
  background: transparent;
  position: relative;
  z-index: 1;
  min-height: 0;
  overflow-y: auto;
  padding: var(--space-5);
}
</style>
