<template>
  <div class="page-container" v-animate-card>
    <div class="page-header">
      <el-button @click="$router.back()">
        <el-icon><ArrowLeft /></el-icon> 返回
      </el-button>
      <h2>商品详情</h2>
    </div>

    <!-- Product Info -->
    <el-card>
      <template #header>
        <span>基本信息</span>
      </template>
      <el-descriptions :column="3" border v-if="product.id">
        <el-descriptions-item label="商品编码">{{ product.productCode }}</el-descriptions-item>
        <el-descriptions-item label="商品名称">{{ product.name }}</el-descriptions-item>
        <el-descriptions-item label="单位">{{ product.unit }}</el-descriptions-item>
        <el-descriptions-item label="分类">{{ product.categoryName }}</el-descriptions-item>
        <el-descriptions-item label="品牌">{{ product.brandName }}</el-descriptions-item>
        <el-descriptions-item label="规格">{{ product.specs || '-' }}</el-descriptions-item>
        <el-descriptions-item label="库存下限">{{ product.minStock }}</el-descriptions-item>
        <el-descriptions-item label="库存上限">{{ product.maxStock }}</el-descriptions-item>
        <el-descriptions-item label="描述" :span="1">{{ product.description || '-' }}</el-descriptions-item>
      </el-descriptions>
      <div v-else v-loading="loading" style="min-height: 120px"></div>
    </el-card>

    <!-- Stock per Warehouse -->
    <el-card class="page-card">
      <template #header>
        <span>各仓库库存</span>
      </template>
      <el-table :data="warehouseStocks" border stripe size="small">
        <el-table-column prop="warehouseName" label="仓库名称" min-width="160" />
        <el-table-column prop="quantity" label="库存数量" width="120" />
        <el-table-column prop="location" label="库位" min-width="160">
          <template #default="{ row }">
            {{ row.location || '-' }}
          </template>
        </el-table-column>
      </el-table>
      <div v-if="warehouseStocks.length === 0" class="empty-state-text">
        暂无库存数据
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ArrowLeft } from '@element-plus/icons-vue'
import { productApi, type Product } from '@/api/products'
import request from '@/api/request'

interface WarehouseStock {
  warehouseId: number
  warehouseName: string
  quantity: number
  location: string
}

const route = useRoute()
const loading = ref(false)
const product = ref<Product>({} as Product)
const warehouseStocks = ref<WarehouseStock[]>([])

async function fetchProduct() {
  loading.value = true
  try {
    const id = Number(route.params.id)
    const res = await productApi.getById(id)
    product.value = (res.data.data as Product) ?? ({} as Product)
  } catch {
    // handled by interceptor
  } finally {
    loading.value = false
  }
}

async function fetchWarehouseStocks() {
  try {
    const id = Number(route.params.id)
    const res = await request.get(`/products/${id}/stock`)
    warehouseStocks.value = (res.data.data as WarehouseStock[]) ?? []
  } catch {
    // handled by interceptor
  }
}

onMounted(() => {
  fetchProduct()
  fetchWarehouseStocks()
})
</script>
