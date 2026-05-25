<template>
  <div class="page-container">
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

    <!-- Barcodes -->
    <el-card class="page-card">
      <template #header>
        <div class="card-header">
          <span>条码管理</span>
          <div style="display: flex; gap: 8px">
            <el-input
              v-model="newBarcode"
              placeholder="请输入条码"
              style="width: 200px"
              size="small"
              clearable
              @keyup.enter="handleAddBarcode"
            />
            <el-button type="primary" size="small" @click="handleAddBarcode">添加</el-button>
          </div>
        </div>
      </template>
      <el-table :data="barcodes" border stripe size="small">
        <el-table-column prop="barcode" label="条码" min-width="200" />
        <el-table-column label="操作" width="100">
          <template #default="{ row }">
            <el-button link type="danger" size="small" @click="handleDeleteBarcode(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div v-if="barcodes.length === 0" class="empty-state-text">
        暂无条码数据
      </div>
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
import { ElMessage } from 'element-plus'
import { ArrowLeft } from '@element-plus/icons-vue'
import { productApi, type Product } from '@/api/products'
import request from '@/api/request'
import { showConfirm } from '@/components/common/ConfirmDialog'

interface Barcode {
  id: number
  barcode: string
  productId: number
}

interface WarehouseStock {
  warehouseId: number
  warehouseName: string
  quantity: number
  location: string
}

const route = useRoute()
const loading = ref(false)
const product = ref<Product>({} as Product)
const barcodes = ref<Barcode[]>([])
const warehouseStocks = ref<WarehouseStock[]>([])
const newBarcode = ref('')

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

async function fetchBarcodes() {
  try {
    const id = Number(route.params.id)
    const res = await request.get(`/products/${id}/barcodes`)
    barcodes.value = (res.data.data as Barcode[]) ?? []
  } catch {
    // handled by interceptor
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

async function handleAddBarcode() {
  const val = newBarcode.value.trim()
  if (!val) {
    ElMessage.warning('请输入条码')
    return
  }
  try {
    const productId = Number(route.params.id)
    await request.post(`/products/${productId}/barcodes`, { barcode: val })
    ElMessage.success('添加成功')
    newBarcode.value = ''
    fetchBarcodes()
  } catch {
    // handled by interceptor
  }
}

async function handleDeleteBarcode(row: Barcode) {
  try {
    await showConfirm(`确定要删除条码 "${row.barcode}" 吗？`, '删除确认')
  } catch {
    return
  }
  try {
    const productId = Number(route.params.id)
    await request.delete(`/products/${productId}/barcodes/${row.id}`)
    ElMessage.success('删除成功')
    fetchBarcodes()
  } catch {
    // handled by interceptor
  }
}

onMounted(() => {
  fetchProduct()
  fetchBarcodes()
  fetchWarehouseStocks()
})
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
