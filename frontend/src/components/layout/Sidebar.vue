<template>
  <div class="sidebar" ref="sidebarRef">
    <div class="sidebar-logo" ref="logoRef">
      <img v-if="!collapsed" src="@/assets/logo.svg" class="logo-img" ref="logoImg" />
      <span v-if="!collapsed" class="logo-text" ref="logoText">库存管理系统</span>
      <span v-else class="logo-text-mini" ref="logoMini">IMS</span>
    </div>
    <el-menu
      :default-active="activeMenu"
      :collapse="collapsed"
      :collapse-transition="false"
      background-color="var(--sidebar-bg)"
      text-color="var(--sidebar-text)"
      active-text-color="var(--sidebar-text-active)"
      router
      ref="menuRef"
    >
      <el-menu-item index="/dashboard" class="menu-item-anim">
        <el-icon><Odometer /></el-icon>
        <template #title>仪表盘</template>
      </el-menu-item>

      <el-sub-menu index="products" class="menu-item-anim">
        <template #title>
          <el-icon><Goods /></el-icon>
          <span>商品管理</span>
        </template>
        <el-menu-item index="/products/list">商品列表</el-menu-item>
        <el-menu-item index="/products/categories">分类管理</el-menu-item>
        <el-menu-item index="/products/brands">品牌管理</el-menu-item>
      </el-sub-menu>

      <el-menu-item index="/warehouses/list" class="menu-item-anim">
        <el-icon><OfficeBuilding /></el-icon>
        <template #title>仓库管理</template>
      </el-menu-item>

      <el-sub-menu index="stock" class="menu-item-anim">
        <template #title>
          <el-icon><DataAnalysis /></el-icon>
          <span>库存管理</span>
        </template>
        <el-menu-item index="/stock/overview">库存总览</el-menu-item>
        <el-menu-item index="/stock/in">入库管理</el-menu-item>
        <el-menu-item index="/stock/out">出库管理</el-menu-item>
        <el-menu-item index="/stock/transfers">调拨管理</el-menu-item>
      </el-sub-menu>

      <el-menu-item index="/purchase/orders" class="menu-item-anim">
        <el-icon><Tickets /></el-icon>
        <template #title>采购管理</template>
      </el-menu-item>

      <el-menu-item index="/suppliers/list" class="menu-item-anim">
        <el-icon><UserFilled /></el-icon>
        <template #title>供应商管理</template>
      </el-menu-item>

      <el-sub-menu index="approvals" class="menu-item-anim">
        <template #title>
          <el-icon><Clock /></el-icon>
          <span>审批管理</span>
        </template>
        <el-menu-item index="/approvals/pending">待审批</el-menu-item>
        <el-menu-item index="/approvals/done">已处理</el-menu-item>
      </el-sub-menu>

      <el-sub-menu index="reports" class="menu-item-anim">
        <template #title>
          <el-icon><PieChart /></el-icon>
          <span>统计报表</span>
        </template>
        <el-menu-item index="/reports/stock">库存报表</el-menu-item>
        <el-menu-item index="/reports/in-out">出入库报表</el-menu-item>
        <el-menu-item index="/reports/turnover">周转率报表</el-menu-item>
      </el-sub-menu>

      <el-menu-item index="/alerts/list" class="menu-item-anim">
        <el-icon><Warning /></el-icon>
        <template #title>库存预警</template>
      </el-menu-item>

      <el-sub-menu index="system" class="menu-item-anim">
        <template #title>
          <el-icon><Setting /></el-icon>
          <span>系统设置</span>
        </template>
        <el-menu-item index="/system/users">用户管理</el-menu-item>
      </el-sub-menu>
    </el-menu>
  </div>
</template>

<script setup lang="ts">
import { computed, ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { useAppStore } from '@/stores/app'
import gsap from 'gsap'

const route = useRoute()
const appStore = useAppStore()
const collapsed = computed(() => appStore.sidebarCollapsed)
const activeMenu = computed(() => route.path)

const sidebarRef = ref<HTMLElement>()
const logoRef = ref<HTMLElement>()
const logoImg = ref<HTMLElement>()
const logoText = ref<HTMLElement>()
const logoMini = ref<HTMLElement>()
const menuRef = ref<HTMLElement>()

onMounted(() => {
  // Logo — spring entrance with rotation
  if (logoRef.value) {
    gsap.fromTo(logoRef.value,
      { opacity: 0, scale: 0.85, rotateX: -10 },
      { opacity: 1, scale: 1, rotateX: 0, duration: 0.7, ease: 'elastic.out(1, 0.6)' },
    )
  }

  // Menu items — liquid staggered entrance
  const items = document.querySelectorAll('.menu-item-anim')
  gsap.fromTo(items,
    { opacity: 0, x: -24, filter: 'blur(3px)' },
    {
      opacity: 1, x: 0, filter: 'blur(0)',
      duration: 0.45,
      stagger: 0.05,
      ease: 'cubic-bezier(0.76, 0, 0.24, 1)',
      delay: 0.3,
    },
  )
})
</script>

<style scoped lang="scss">
.sidebar {
  height: 100%;
  display: flex;
  flex-direction: column;

  .sidebar-logo {
    height: 60px;
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 10px;
    background: var(--sidebar-logo-bg);
    border-bottom: 1px solid var(--sidebar-border);
    position: relative;
    overflow: hidden;

    &::after {
      content: '';
      position: absolute;
      top: 0;
      left: -100%;
      width: 60%;
      height: 100%;
      background: linear-gradient(
        90deg,
        transparent,
        rgba(99, 102, 241, 0.06),
        transparent
      );
      animation: logoShine 4s ease-in-out infinite;
    }

    .logo-img {
      width: 30px;
      height: 30px;
      flex-shrink: 0;
      position: relative;
      z-index: 1;
    }

    .logo-text {
      color: var(--sidebar-text-active);
      font-size: 14px;
      font-weight: var(--font-bold);
      white-space: nowrap;
      letter-spacing: 0.06em;
      position: relative;
      z-index: 1;
    }

    .logo-text-mini {
      color: var(--sidebar-text-active);
      font-size: 16px;
      font-weight: var(--font-bold);
      letter-spacing: 0.06em;
      position: relative;
      z-index: 1;
    }
  }

  @keyframes logoShine {
    0%, 100% { left: -100%; }
    40%, 60% { left: 120%; }
  }
}
</style>
