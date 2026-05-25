<template>
  <div class="sidebar">
    <div class="sidebar-logo">
      <img v-if="!collapsed" src="@/assets/logo.svg" class="logo-img" />
      <span v-if="!collapsed" class="logo-text">库存管理系统</span>
      <span v-else class="logo-text-mini">IMS</span>
    </div>
    <el-menu
      :default-active="activeMenu"
      :collapse="collapsed"
      :collapse-transition="false"
      background-color="var(--sidebar-bg)"
      text-color="var(--sidebar-text)"
      active-text-color="var(--sidebar-text-active)"
      router
    >
      <el-menu-item index="/dashboard">
        <el-icon><Odometer /></el-icon>
        <template #title>仪表盘</template>
      </el-menu-item>

      <el-sub-menu index="products">
        <template #title>
          <el-icon><Goods /></el-icon>
          <span>商品管理</span>
        </template>
        <el-menu-item index="/products/list">商品列表</el-menu-item>
        <el-menu-item index="/products/categories">分类管理</el-menu-item>
        <el-menu-item index="/products/brands">品牌管理</el-menu-item>
      </el-sub-menu>

      <el-menu-item index="/warehouses/list">
        <el-icon><OfficeBuilding /></el-icon>
        <template #title>仓库管理</template>
      </el-menu-item>

      <el-sub-menu index="stock">
        <template #title>
          <el-icon><DataAnalysis /></el-icon>
          <span>库存管理</span>
        </template>
        <el-menu-item index="/stock/overview">库存总览</el-menu-item>
        <el-menu-item index="/stock/in">入库管理</el-menu-item>
        <el-menu-item index="/stock/out">出库管理</el-menu-item>
        <el-menu-item index="/stock/transfers">调拨管理</el-menu-item>
      </el-sub-menu>

      <el-menu-item index="/purchase/orders">
        <el-icon><Tickets /></el-icon>
        <template #title>采购管理</template>
      </el-menu-item>

      <el-menu-item index="/suppliers/list">
        <el-icon><UserFilled /></el-icon>
        <template #title>供应商管理</template>
      </el-menu-item>

      <el-sub-menu index="check">
        <template #title>
          <el-icon><Checked /></el-icon>
          <span>盘点管理</span>
        </template>
        <el-menu-item index="/check/list">盘点列表</el-menu-item>
      </el-sub-menu>

      <el-sub-menu index="approvals">
        <template #title>
          <el-icon><Clock /></el-icon>
          <span>审批管理</span>
        </template>
        <el-menu-item index="/approvals/pending">待审批</el-menu-item>
        <el-menu-item index="/approvals/done">已处理</el-menu-item>
      </el-sub-menu>

      <el-sub-menu index="reports">
        <template #title>
          <el-icon><PieChart /></el-icon>
          <span>统计报表</span>
        </template>
        <el-menu-item index="/reports/stock">库存报表</el-menu-item>
        <el-menu-item index="/reports/in-out">出入库报表</el-menu-item>
        <el-menu-item index="/reports/turnover">周转率报表</el-menu-item>
      </el-sub-menu>

      <el-menu-item index="/alerts/list">
        <el-icon><Warning /></el-icon>
        <template #title>库存预警</template>
      </el-menu-item>

      <el-menu-item index="/logs/list">
        <el-icon><Document /></el-icon>
        <template #title>操作日志</template>
      </el-menu-item>

      <el-sub-menu index="system">
        <template #title>
          <el-icon><Setting /></el-icon>
          <span>系统设置</span>
        </template>
        <el-menu-item index="/system/users">用户管理</el-menu-item>
        <el-menu-item index="/system/roles">角色管理</el-menu-item>
      </el-sub-menu>
    </el-menu>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { useAppStore } from '@/stores/app'

const route = useRoute()
const appStore = useAppStore()
const collapsed = computed(() => appStore.sidebarCollapsed)
const activeMenu = computed(() => route.path)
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
    background: var(--sidebar-logo-bg);

    .logo-img {
      width: 32px;
      height: 32px;
      margin-right: 8px;
    }

    .logo-text {
      color: var(--sidebar-text-active);
      font-size: 16px;
      font-weight: var(--font-semibold);
      white-space: nowrap;
    }
    .logo-text-mini {
      color: var(--sidebar-text-active);
      font-size: 18px;
      font-weight: var(--font-bold);
    }
  }

  .el-menu {
    border-right: none;
  }
}
</style>
