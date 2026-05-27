<template>
  <div class="page-container" v-animate-card>
    <PageHeader title="新建调拨单" show-back />

    <el-card>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="120px">
        <el-row :gutter="16">
          <el-col :span="8">
            <el-form-item label="调出仓库" prop="sourceWarehouseId">
              <el-select v-model="form.sourceWarehouseId" placeholder="请选择" style="width: 100%" @change="onSourceChange">
                <el-option
                  v-for="w in warehouseOptions"
                  :key="w.id"
                  :label="w.name"
                  :value="w.id"
                  :disabled="w.id === form.targetWarehouseId"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="调入仓库" prop="targetWarehouseId">
              <el-select v-model="form.targetWarehouseId" placeholder="请选择" style="width: 100%">
                <el-option
                  v-for="w in warehouseOptions"
                  :key="w.id"
                  :label="w.name"
                  :value="w.id"
                  :disabled="w.id === form.sourceWarehouseId"
                />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="备注">
          <el-input v-model="form.notes" type="textarea" :rows="2" placeholder="可选备注" />
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="page-card">
      <template #header>
        <span>调拨商品明细</span>
      </template>

      <el-table :data="form.items" border stripe>
        <el-table-column label="商品" min-width="220">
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
            <span :style="{ color: row.availableStock === 0 ? '#f56c6c' : '#303133' }">
              {{ row.availableStock }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="调拨数量" width="140">
          <template #default="{ row }">
            <el-input-number v-model="row.quantity" :min="1" :max="row.availableStock || 999999" style="width: 100%" />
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
      <el-button type="primary" @click="submitForm" :loading="submitting">提交调拨单</el-button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { useRouter } from 'vue-router'
import PageHeader from '@/components/common/PageHeader.vue'
import { transferApi } from '@/api/transfer'
import { warehouseApi, type Warehouse } from '@/api/warehouse'
import { productApi, type Product } from '@/api/products'
import request from '@/api/request'

const router = useRouter()

interface ItemRow {
  productId: number | null
  productCode: string
  productName: string
  quantity: number
  availableStock: number
}

const formRef = ref<FormInstance>()
const submitting = ref(false)
const warehouseOptions = ref<Warehouse[]>([])
const productSearchOptions = ref<Product[]>([])

const form = reactive({
  sourceWarehouseId: null as number | null,
  targetWarehouseId: null as number | null,
  notes: '',
  items: [] as ItemRow[]
})

const rules: FormRules = {
  sourceWarehouseId: [{ required: true, message: '请选择调出仓库', trigger: 'change' }],
  targetWarehouseId: [
    { required: true, message: '请选择调入仓库', trigger: 'change' },
    {
      validator: (_rule, value, callback) => {
        if (form.sourceWarehouseId && value === form.sourceWarehouseId) {
          callback(new Error('调入仓库不能与调出仓库相同'))
        } else {
          callback()
        }
      },
      trigger: 'change'
    }
  ]
}

function createEmptyItem(): ItemRow {
  return {
    productId: null,
    productCode: '',
    productName: '',
    quantity: 1,
    availableStock: 0
  }
}

function addItem() {
  form.items.push(createEmptyItem())
}

function removeItem(index: number) {
  form.items.splice(index, 1)
}

function onSourceChange() {
  form.items.forEach((item) => {
    item.availableStock = 0
  })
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
  if (form.sourceWarehouseId) {
    try {
      const res = await request.get('/stock/overview', {
        params: { productId, warehouseId: form.sourceWarehouseId, page: 1, pageSize: 1 }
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
  }

  submitting.value = true
  try {
    await transferApi.create({
      sourceWarehouseId: form.sourceWarehouseId,
      targetWarehouseId: form.targetWarehouseId,
      notes: form.notes || undefined,
      items: form.items.map((item) => ({
        productId: item.productId,
        quantity: item.quantity
      }))
    })
    ElMessage.success('调拨单创建成功')
    router.push('/stock/transfers')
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
