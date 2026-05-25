<template>
  <el-container class="app-layout">
    <el-aside :width="sidebarWidth" class="app-aside">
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
import { computed } from 'vue'
import { useAppStore } from '@/stores/app'
import Sidebar from './Sidebar.vue'
import Topbar from './Topbar.vue'

const appStore = useAppStore()
const sidebarWidth = computed(() =>
  appStore.sidebarCollapsed ? 'var(--sidebar-collapsed-width)' : 'var(--sidebar-width)'
)
</script>

<style scoped lang="scss">
.app-layout {
  height: 100vh;
}

.app-aside {
  background-color: var(--sidebar-bg);
  transition: width var(--transition-slow);
  overflow-x: hidden;
}

.app-header {
  background: var(--color-surface);
  border-bottom: 1px solid var(--color-border);
  display: flex;
  align-items: center;
  padding: 0 var(--space-5);
}

.app-main {
  background: var(--color-background);
  min-height: 0;
  overflow-y: auto;
  padding: var(--space-5);
}
</style>
