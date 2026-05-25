<template>
  <div class="page-container">
    <PageHeader title="新建出库单" show-back />

    <el-card>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="120px">
        <el-row :gutter="16">
          <el-col :span="8">
            <el-form-item label="仓库" prop="warehouseId">
              <el-select v-model="form.warehouseId" placeholder="请选择仓库" style="width: 100%">
                <el-option
                  v-for="w in warehouseOptions"
                  :key="w.id"
                  :label="w.name"
                  :value="w.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="出库类型" prop="outType">
              <el-select v-model="form.outType" placeholder="请选择出库类型" style="width: 100%">
                <el-option label="销售出库" value="SALE" />
                <el-option label="领料出库" value="REQUISITION" />
                <el-option label="报废出库" value="SCRAP" />
                <el-option label="退货出库" value="RETURN_OUT" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8" />
        </el-row>
        <el-form-item label="备注">
          <el-input v-model="form.notes" type="textarea" :rows="2" placeholder="可选备注" />
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="page-card">
      <template #header>
        <div class="card-header">
          <span>出库商品明细</span>
          <span>合计金额：<strong class="text-accent">¥{{ totalAmount.toFixed(2) }}</strong></span>
        </div>
      </template>

      <div class="barcode-area">
        <BarcodeInput @scan="onBarcodeScan" style="width: 300px" />
      </div>

      <el-table :data="form.items" border stripe class="form-actions-inline">
        <el-table-column label="商品" min-width="200">
          <template #default="{ row, $index }">
            <el-select
              v-model="row.productId"
              placeholder="搜索选择商品"
              filterable
              remote
              :remote-method="(q: string) => searchProducts(q)"
              style="width: 100%"
              @change="(val: number) => onProductSelect(val, $index)"
            >
              <el-option
                v-for="p in productSearchOptions"
                :key="p.id"
                :label="`${p.productCode} - ${p.name}`"
                :value="p.id"
              />
            </el-select>
          </template>
        </el-table-column>
        <el-table-column label="可用库存" width="100">
          <template #default="{ row }">
            <span :style="{ color: (row.quantity > (row.availableStock ?? 0)) ? '#f56c6c' : '#67c23a' }">
              {{ row.availableStock ?? '-' }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="数量" width="140">
          <template #default="{ row }">
            <el-input-number v-model="row.quantity" :min="1" :max="row.availableStock ?? 999999" style="width: 100%" />
          </template>
        </el-table-column>
        <el-table-column label="单价" width="140">
          <template #default="{ row }">
            <el-input-number v-model="row.unitPrice" :min="0" :precision="2" style="width: 100%" />
          </template>
        </el-table-column>
        <el-table-column label="小计" width="120">
          <template #default="{ row }">
            ¥{{ (row.quantity * row.unitPrice).toFixed(2) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="80" fixed="right">
          <template #default="{ $index }">
            <el-button link type="danger" size="small" @click="removeItem($index)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-button type="primary" class="form-actions-inline" @click="addItem">
        <el-icon><Plus /></el-icon> 添加商品
      </el-button>
    </el-card>

    <div class="form-actions">
      <el-button @click="$router.back()">取消</el-button>
      <el-button type="primary" @click="submitForm" :loading="submitting">提交出库单</el-button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { useRouter } from 'vue-router'
import PageHeader from '@/components/common/PageHeader.vue'
import BarcodeInput from '@/components/common/BarcodeInput.vue'
import { stockOutApi } from '@/api/stock'
import { warehouseApi, type Warehouse } from '@/api/warehouse'
import { productApi, type Product } from '@/api/products'
import request from '@/api/request'

const router = useRouter()

interface ItemRow {
  productId: number | null
  productCode: string
  productName: string
  quantity: number
  unitPrice: number
  availableStock: number
}

const formRef = ref<FormInstance>()
const submitting = ref(false)
const warehouseOptions = ref<Warehouse[]>([])
const productSearchOptions = ref<Product[]>([])

const form = reactive({
  warehouseId: null as number | null,
  outType: '' as string,
  notes: '',
  items: [] as ItemRow[]
})

const rules: FormRules = {
  warehouseId: [{ required: true, message: '请选择仓库', trigger: 'change' }],
  outType: [{ required: true, message: '请选择出库类型', trigger: 'change' }]
}

const totalAmount = computed(() =>
  form.items.reduce((sum, item) => sum + item.quantity * item.unitPrice, 0)
)

function createEmptyItem(): ItemRow {
  return {
    productId: null,
    productCode: '',
    productName: '',
    quantity: 1,
    unitPrice: 0,
    availableStock: 0
  }
}

function addItem() {
  form.items.push(createEmptyItem())
}

function removeItem(index: number) {
  form.items.splice(index, 1)
}

async function searchProducts(query: string) {
  if (!query || query.length < 1) {
    productSearchOptions.value = []
    return
  }
  try {
    const res = await productApi.list({ keyword: query, page: 1, pageSize: 20 })
    const innerData = res.data.data as { records?: Product[] } | Product[]
    productSearchOptions.value = (innerData as { records?: Product[] })?.records ?? (innerData as Product[]) ?? []
  } catch {
    // handled by interceptor
  }
}

async function onProductSelect(productId: number, index: number) {
  const product = productSearchOptions.value.find((p) => p.id === productId)
  if (product) {
    form.items[index].productCode = product.productCode
    form.items[index].productName = product.name
  }
  if (form.warehouseId) {
    try {
      const res = await request.get('/stock/overview', {
        params: { productId, warehouseId: form.warehouseId, page: 1, pageSize: 1 }
      })
      const innerData = res.data.data as { records?: Record<string, unknown>[] } | Record<string, unknown>[]
      const records = (innerData as { records?: Record<string, unknown>[] })?.records ?? (innerData as Record<string, unknown>[])
      if (records.length > 0) {
        form.items[index].availableStock = Number(records[0].quantity ?? 0)
      }
    } catch {
      // ignore
    }
  }
}

async function onBarcodeScan(barcode: string) {
  try {
    const res = await request.get('/products/search', { params: { barcode } })
    const products = (res.data.data as { records?: Product[] } | Product[])
    const list = (products as { records?: Product[] })?.records ?? (products as Product[]) ?? []
    if (list.length === 0) {
      ElMessage.warning('未找到对应商品')
      return
    }
    const product = list[0]
    form.items.push({
      ...createEmptyItem(),
      productId: product.id ?? null,
      productCode: product.productCode,
      productName: product.name
    })
  } catch {
    ElMessage.error('条码查询失败')
  }
}

async function fetchOptions() {
  try {
    const res = await warehouseApi.list({ page: 1, pageSize: 100 })
    const data = res.data.data as { records?: Warehouse[] } | Warehouse[]
    warehouseOptions.value = (data as { records?: Warehouse[] })?.records ?? (data as Warehouse[]) ?? []
  } catch {
    // handled by interceptor
  }
}

async function submitForm() {
  if (!formRef.value) return
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  if (form.items.length === 0) {
    ElMessage.warning('请至少添加一个商品')
    return
  }

  for (const item of form.items) {
    if (!item.productId) {
      ElMessage.warning('请为所有行选择商品')
      return
    }
    if (item.quantity > item.availableStock) {
      ElMessage.warning(`商品 "${item.productName}" 数量超出可用库存`)
      return
    }
  }

  submitting.value = true
  try {
    const payload: Record<string, unknown> = {
      warehouseId: form.warehouseId,
      outType: form.outType,
      notes: form.notes || undefined,
      totalAmount: totalAmount.value,
      items: form.items.map((item) => ({
        productId: item.productId,
        quantity: item.quantity,
        unitPrice: item.unitPrice
      }))
    }
    await stockOutApi.create(payload as unknown as import('@/api/stock').StockOut)
    ElMessage.success('出库单创建成功')
    router.push('/stock/out')
  } catch {
    // handled by interceptor
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  fetchOptions()
})
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.barcode-area {
  padding-bottom: 8px;
}
</style>
