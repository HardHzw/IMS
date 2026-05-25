<template>
  <div class="topbar">
    <div class="topbar-left">
      <el-icon class="collapse-btn" @click="appStore.toggleSidebar()">
        <Fold v-if="!appStore.sidebarCollapsed" />
        <Expand v-else />
      </el-icon>
      <el-breadcrumb separator="/">
        <el-breadcrumb-item
          v-for="(item, index) in appStore.breadcrumbs"
          :key="index"
          :to="item.path ? { path: item.path } : undefined"
        >
          {{ item.title }}
        </el-breadcrumb-item>
      </el-breadcrumb>
    </div>
    <div class="topbar-right">
      <el-tooltip
        :content="appStore.darkMode ? '切换亮色模式' : '切换暗色模式'"
        placement="bottom"
      >
        <el-button
          class="theme-toggle"
          :icon="appStore.darkMode ? Sunny : Moon"
          circle
          @click="appStore.toggleDarkMode()"
        />
      </el-tooltip>
      <el-dropdown trigger="click" @command="handleCommand">
        <span class="user-info">
          <el-icon><UserFilled /></el-icon>
          <span>{{ authStore.user?.username || '用户' }}</span>
          <el-icon><ArrowDown /></el-icon>
        </span>
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item command="profile">个人信息</el-dropdown-item>
            <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
    </div>
  </div>
</template>

<script setup lang="ts">
import { Moon, Sunny } from '@element-plus/icons-vue'
import { useAppStore } from '@/stores/app'
import { useAuthStore } from '@/stores/auth'
import { useRouter } from 'vue-router'

const appStore = useAppStore()
const authStore = useAuthStore()
const router = useRouter()

async function handleCommand(command: string): Promise<void> {
  if (command === 'logout') {
    await authStore.logout()
    router.push('/login')
  }
}
</script>

<style scoped lang="scss">
.topbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  width: 100%;

  .topbar-left {
    display: flex;
    align-items: center;
    gap: var(--space-3);

    .collapse-btn {
      font-size: 20px;
      cursor: pointer;
      color: var(--color-text-secondary);
      transition: color var(--transition-fast);

      &:hover {
        color: var(--color-accent);
      }
    }
  }

  .topbar-right {
    display: flex;
    align-items: center;
    gap: var(--space-4);

    .theme-toggle {
      color: var(--color-text-secondary);
      transition: color var(--transition-fast);

      &:hover {
        color: var(--color-accent);
      }
    }

    .user-info {
      display: flex;
      align-items: center;
      gap: 6px;
      cursor: pointer;
      color: var(--color-text-primary);
      font-size: var(--text-sm);
      padding: var(--space-1) var(--space-2);
      border-radius: var(--radius-md);
      transition: background var(--transition-fast);

      &:hover {
        background: var(--color-surface-hover);
      }
    }
  }
}
</style>
