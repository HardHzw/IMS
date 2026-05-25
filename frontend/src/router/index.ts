import { createRouter, createWebHistory, type RouteRecordRaw } from 'vue-router'

const routes: RouteRecordRaw[] = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/LoginView.vue'),
    meta: { requiresAuth: false }
  },
  {
    path: '/',
    component: () => import('@/components/layout/AppLayout.vue'),
    meta: { requiresAuth: true },
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/DashboardView.vue'),
        meta: { title: '仪表盘', icon: 'Odometer' }
      },
      // Products
      {
        path: 'products/list',
        name: 'ProductList',
        component: () => import('@/views/products/ProductListView.vue'),
        meta: { title: '商品列表', icon: 'Goods' }
      },
      {
        path: 'products/:id',
        name: 'ProductDetail',
        component: () => import('@/views/products/ProductDetailView.vue'),
        meta: { title: '商品详情', hidden: true }
      },
      {
        path: 'products/categories',
        name: 'CategoryList',
        component: () => import('@/views/products/CategoryListView.vue'),
        meta: { title: '分类管理', icon: 'Collection' }
      },
      {
        path: 'products/brands',
        name: 'BrandList',
        component: () => import('@/views/products/BrandListView.vue'),
        meta: { title: '品牌管理', icon: 'CollectionTag' }
      },
      // Warehouses
      {
        path: 'warehouses/list',
        name: 'WarehouseList',
        component: () => import('@/views/warehouse/WarehouseListView.vue'),
        meta: { title: '仓库管理', icon: 'OfficeBuilding' }
      },
      {
        path: 'warehouses/:id',
        name: 'WarehouseDetail',
        component: () => import('@/views/warehouse/WarehouseDetailView.vue'),
        meta: { title: '仓库详情', hidden: true }
      },
      // Stock
      {
        path: 'stock/overview',
        name: 'StockOverview',
        component: () => import('@/views/stock/StockOverviewView.vue'),
        meta: { title: '库存总览', icon: 'DataAnalysis' }
      },
      {
        path: 'stock/in',
        name: 'StockInList',
        component: () => import('@/views/stock/StockInListView.vue'),
        meta: { title: '入库管理', icon: 'Download' }
      },
      {
        path: 'stock/in/create',
        name: 'StockInCreate',
        component: () => import('@/views/stock/StockInCreateView.vue'),
        meta: { title: '新建入库单', hidden: true }
      },
      {
        path: 'stock/in/:id',
        name: 'StockInDetail',
        component: () => import('@/views/stock/StockInDetailView.vue'),
        meta: { title: '入库单详情', hidden: true }
      },
      {
        path: 'stock/out',
        name: 'StockOutList',
        component: () => import('@/views/stock/StockOutListView.vue'),
        meta: { title: '出库管理', icon: 'Upload' }
      },
      {
        path: 'stock/out/create',
        name: 'StockOutCreate',
        component: () => import('@/views/stock/StockOutCreateView.vue'),
        meta: { title: '新建出库单', hidden: true }
      },
      {
        path: 'stock/out/:id',
        name: 'StockOutDetail',
        component: () => import('@/views/stock/StockOutDetailView.vue'),
        meta: { title: '出库单详情', hidden: true }
      },
      {
        path: 'stock/transfers',
        name: 'TransferList',
        component: () => import('@/views/stock/TransferListView.vue'),
        meta: { title: '调拨管理', icon: 'Connection' }
      },
      {
        path: 'stock/transfers/create',
        name: 'TransferCreate',
        component: () => import('@/views/stock/TransferCreateView.vue'),
        meta: { title: '新建调拨单', hidden: true }
      },
      {
        path: 'stock/transfers/:id',
        name: 'TransferDetail',
        component: () => import('@/views/stock/TransferDetailView.vue'),
        meta: { title: '调拨单详情', hidden: true }
      },
      // Purchase
      {
        path: 'purchase/orders',
        name: 'PurchaseOrderList',
        component: () => import('@/views/purchase/PurchaseOrderListView.vue'),
        meta: { title: '采购订单', icon: 'Tickets' }
      },
      {
        path: 'purchase/orders/create',
        name: 'PurchaseOrderCreate',
        component: () => import('@/views/purchase/PurchaseOrderCreateView.vue'),
        meta: { title: '新建采购单', hidden: true }
      },
      {
        path: 'purchase/orders/:id',
        name: 'PurchaseOrderDetail',
        component: () => import('@/views/purchase/PurchaseOrderDetailView.vue'),
        meta: { title: '采购单详情', hidden: true }
      },
      // Suppliers
      {
        path: 'suppliers/list',
        name: 'SupplierList',
        component: () => import('@/views/suppliers/SupplierListView.vue'),
        meta: { title: '供应商管理', icon: 'UserFilled' }
      },
      {
        path: 'suppliers/:id',
        name: 'SupplierDetail',
        component: () => import('@/views/suppliers/SupplierDetailView.vue'),
        meta: { title: '供应商详情', hidden: true }
      },
      // Inventory Check
      {
        path: 'check/list',
        name: 'CheckList',
        component: () => import('@/views/check/CheckListView.vue'),
        meta: { title: '盘点管理', icon: 'Checked' }
      },
      {
        path: 'check/create',
        name: 'CheckCreate',
        component: () => import('@/views/check/CheckCreateView.vue'),
        meta: { title: '新建盘点', hidden: true }
      },
      {
        path: 'check/:id',
        name: 'CheckDetail',
        component: () => import('@/views/check/CheckDetailView.vue'),
        meta: { title: '盘点详情', hidden: true }
      },
      // Approvals
      {
        path: 'approvals/pending',
        name: 'ApprovalPending',
        component: () => import('@/views/approvals/ApprovalPendingView.vue'),
        meta: { title: '待审批', icon: 'Clock' }
      },
      {
        path: 'approvals/done',
        name: 'ApprovalDone',
        component: () => import('@/views/approvals/ApprovalDoneView.vue'),
        meta: { title: '已处理', icon: 'CircleCheck' }
      },
      // Reports
      {
        path: 'reports/stock',
        name: 'StockReport',
        component: () => import('@/views/reports/StockReportView.vue'),
        meta: { title: '库存报表', icon: 'PieChart' }
      },
      {
        path: 'reports/in-out',
        name: 'InOutReport',
        component: () => import('@/views/reports/InOutReportView.vue'),
        meta: { title: '出入库报表', icon: 'TrendCharts' }
      },
      {
        path: 'reports/turnover',
        name: 'TurnoverReport',
        component: () => import('@/views/reports/TurnoverReportView.vue'),
        meta: { title: '周转率报表', icon: 'DataLine' }
      },
      // Alerts
      {
        path: 'alerts/list',
        name: 'AlertList',
        component: () => import('@/views/alerts/AlertListView.vue'),
        meta: { title: '库存预警', icon: 'Warning' }
      },
      // Logs (ADMIN only)
      {
        path: 'logs/list',
        name: 'LogList',
        component: () => import('@/views/logs/LogListView.vue'),
        meta: { title: '操作日志', icon: 'Document', roles: ['ADMIN'] }
      },
      // System (ADMIN only)
      {
        path: 'system/users',
        name: 'UserManagement',
        component: () => import('@/views/system/UserManagementView.vue'),
        meta: { title: '用户管理', icon: 'User', roles: ['ADMIN'] }
      },
      {
        path: 'system/roles',
        name: 'RoleManagement',
        component: () => import('@/views/system/RoleManagementView.vue'),
        meta: { title: '角色管理', icon: 'Avatar', roles: ['ADMIN'] }
      },
      {
        path: 'system/config',
        name: 'SystemConfig',
        component: () => import('@/views/system/SystemConfigView.vue'),
        meta: { title: '系统配置', icon: 'Setting', roles: ['ADMIN'] }
      }
    ]
  },
  {
    path: '/:pathMatch(.*)*',
    redirect: '/dashboard'
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router
