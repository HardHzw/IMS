<template>
  <div class="topbar" ref="topbarRef">
    <div class="topbar-left">
      <el-icon class="collapse-btn" @click="appStore.toggleSidebar()" ref="collapseBtn" v-ripple>
        <Fold v-if="!appStore.sidebarCollapsed" />
        <Expand v-else />
      </el-icon>
      <el-breadcrumb separator="/" ref="breadcrumbRef">
        <el-breadcrumb-item
          v-for="(item, index) in appStore.breadcrumbs"
          :key="index"
          :to="item.path ? { path: item.path } : undefined"
        >
          {{ item.title }}
        </el-breadcrumb-item>
      </el-breadcrumb>
    </div>
    <div class="topbar-right" ref="topbarRight">
      <el-tooltip
        :content="appStore.darkMode ? '切换亮色模式' : '切换暗色模式'"
        placement="bottom"
      >
        <el-button
          class="theme-toggle"
          :icon="appStore.darkMode ? Sunny : Moon"
          circle
          @click="handleThemeToggle"
          ref="themeBtnRef"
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
import { ref, onMounted } from 'vue'
import { Moon, Sunny } from '@element-plus/icons-vue'
import { useAppStore } from '@/stores/app'
import { useAuthStore } from '@/stores/auth'
import { useRouter } from 'vue-router'
import gsap from 'gsap'

const appStore = useAppStore()
const authStore = useAuthStore()
const router = useRouter()

const topbarRef = ref<HTMLElement>()
const breadcrumbRef = ref<HTMLElement>()
const topbarRight = ref<HTMLElement>()
const collapseBtn = ref<HTMLElement>()
const themeBtnRef = ref<HTMLElement>()

function handleThemeToggle() {
  const btn = themeBtnRef.value
  if (btn) {
    gsap.to(btn, {
      rotate: 360,
      scale: 0.8,
      duration: 0.6,
      ease: 'elastic.out(1, 0.5)',
      onComplete: () => {
        appStore.toggleDarkMode()
      },
    })
  } else {
    appStore.toggleDarkMode()
  }
}

async function handleCommand(command: string): Promise<void> {
  if (command === 'logout') {
    await authStore.logout()
    router.push('/login')
  }
}

onMounted(() => {
  if (topbarRef.value) {
    gsap.fromTo(topbarRef.value,
      { opacity: 0, y: -24 },
      { opacity: 1, y: 0, duration: 0.6, ease: 'cubic-bezier(0.76, 0, 0.24, 1)' },
    )
  }

  if (topbarRight.value) {
    gsap.fromTo(topbarRight.value.children,
      { opacity: 0, y: -12, scale: 0.9 },
      {
        opacity: 1, y: 0, scale: 1,
        duration: 0.4,
        stagger: 0.1,
        ease: 'elastic.out(1, 0.5)',
        delay: 0.2,
      },
    )
  }
})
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
      transition: color var(--transition-fast), text-shadow var(--transition-fast);
      padding: var(--space-2);
      border-radius: var(--radius-md);

      &:hover {
        color: var(--color-primary);
        text-shadow: var(--glow-cyan);
        background: rgba(0, 229, 255, 0.06);
      }
    }
  }

  .topbar-right {
    display: flex;
    align-items: center;
    gap: var(--space-3);

    .theme-toggle {
      color: var(--color-text-secondary);
      border: 1px solid var(--glass-border);
      background: var(--glass-bg);
      backdrop-filter: blur(8px) saturate(var(--glass-saturate));
      transition: all var(--transition-fast);

      &:hover {
        color: var(--color-primary);
        border-color: var(--glass-border-hover);
        background: var(--color-primary-subtle);
      }
    }

    .user-info {
      display: flex;
      align-items: center;
      gap: 8px;
      cursor: pointer;
      color: var(--color-text-primary);
      font-size: var(--text-sm);
      padding: var(--space-2) var(--space-3);
      border-radius: var(--radius-lg);
      border: 1px solid var(--glass-border);
      background: var(--glass-bg);
      backdrop-filter: blur(8px) saturate(var(--glass-saturate));
      transition: all var(--transition-fast);

      &:hover {
        border-color: var(--glass-border-hover);
        background: var(--color-primary-subtle);
      }
    }
  }
}
</style>
