<template>
  <div class="page-container">
    <div class="page-header">
      <el-button @click="$router.back()">
        <el-icon><ArrowLeft /></el-icon> 返回
      </el-button>
      <h2>仓库详情</h2>
    </div>

    <!-- Warehouse Info -->
    <el-card>
      <template #header>
        <span>基本信息</span>
      </template>
      <el-descriptions :column="3" border v-if="warehouse.id">
        <el-descriptions-item label="仓库编码">{{ warehouse.code }}</el-descriptions-item>
        <el-descriptions-item label="仓库名称">{{ warehouse.name }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="warehouse.status === 'ENABLED' ? 'success' : 'danger'" size="small">
            {{ warehouse.status === 'ENABLED' ? '启用' : '停用' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="地址" :span="2">{{ warehouse.address || '-' }}</el-descriptions-item>
        <el-descriptions-item label="负责人">{{ warehouse.managerName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="联系电话">{{ warehouse.phone || '-' }}</el-descriptions-item>
      </el-descriptions>
      <div v-else v-loading="loading" style="min-height: 120px"></div>
    </el-card>

    <!-- Zones -->
    <el-card class="page-card">
      <template #header>
        <div class="card-header">
          <span>库区列表</span>
          <el-button type="primary" size="small" @click="handleAddZone">
            <el-icon><Plus /></el-icon> 新增库区
          </el-button>
        </div>
      </template>
      <el-table :data="zones" border stripe size="small">
        <el-table-column prop="code" label="库区编码" width="140" />
        <el-table-column prop="name" label="库区名称" min-width="180" />
        <el-table-column prop="description" label="描述" min-width="200">
          <template #default="{ row }">
            {{ row.description || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="140">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="handleEditZone(row)">编辑</el-button>
            <el-button link type="danger" size="small" @click="handleDeleteZone(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div v-if="zones.length === 0" class="empty-state-text">
        暂无库区数据
      </div>
    </el-card>

    <!-- Stock in this warehouse -->
    <el-card class="page-card">
      <template #header>
        <div class="card-header">
          <span>库存列表</span>
          <div style="display: flex; gap: 8px">
            <el-input
              v-model="stockSearchKeyword"
              placeholder="按商品名称搜索"
              style="width: 200px"
              size="small"
              clearable
              @keyup.enter="fetchStock"
            />
            <el-button type="primary" size="small" @click="fetchStock">搜索</el-button>
          </div>
        </div>
      </template>
      <el-table :data="stocks" v-loading="stockLoading" border stripe size="small">
        <el-table-column prop="productCode" label="商品编码" width="140" />
        <el-table-column prop="productName" label="商品名称" min-width="160" />
        <el-table-column prop="quantity" label="数量" width="100" />
        <el-table-column prop="zoneName" label="库区" width="120">
          <template #default="{ row }">
            {{ row.zoneName || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="location" label="库位" min-width="120">
          <template #default="{ row }">
            {{ row.location || '-' }}
          </template>
        </el-table-column>
      </el-table>
      <el-pagination
        v-model:current-page="stockPagination.page"
        v-model:page-size="stockPagination.pageSize"
        :total="stockPagination.total"
        layout="total, sizes, prev, pager, next, jumper"
        @change="fetchStock"
        class="table-pagination"
      />
    </el-card>

    <!-- Zone Dialog -->
    <el-dialog
      v-model="zoneDialogVisible"
      :title="zoneDialogTitle"
      width="480px"
      :close-on-click-modal="false"
    >
      <el-form ref="zoneFormRef" :model="zoneForm" :rules="zoneRules" label-width="80px">
        <el-form-item label="库区编码" prop="code">
          <el-input v-model="zoneForm.code" placeholder="请输入库区编码" />
        </el-form-item>
        <el-form-item label="库区名称" prop="name">
          <el-input v-model="zoneForm.name" placeholder="请输入库区名称" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="zoneForm.description" type="textarea" :rows="2" placeholder="请输入描述" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="zoneDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitZoneForm" :loading="zoneSubmitting">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { ArrowLeft, Plus } from '@element-plus/icons-vue'
import { warehouseApi, warehouseZoneApi, type Warehouse, type WarehouseZone } from '@/api/warehouse'
import { stockApi, type StockItem } from '@/api/stock'
import { showConfirm } from '@/components/common/ConfirmDialog'

const route = useRoute()
const warehouseId = Number(route.params.id)

const loading = ref(false)
const warehouse = ref<Warehouse>({} as Warehouse)

// Zones
const zones = ref<WarehouseZone[]>([])
const zoneDialogVisible = ref(false)
const zoneDialogTitle = ref('新增库区')
const zoneSubmitting = ref(false)
const isZoneEdit = ref(false)
const editZoneId = ref<number | null>(null)
const zoneFormRef = ref<FormInstance>()

const defaultZoneForm = (): WarehouseZone => ({
  warehouseId,
  name: '',
  code: '',
  description: ''
})

const zoneForm = reactive<WarehouseZone>(defaultZoneForm())

const zoneRules: FormRules = {
  code: [{ required: true, message: '请输入库区编码', trigger: 'blur' }],
  name: [{ required: true, message: '请输入库区名称', trigger: 'blur' }]
}

// Stock
const stocks = ref<StockItem[]>([])
const stockLoading = ref(false)
const stockSearchKeyword = ref('')

const stockPagination = reactive({
  page: 1,
  pageSize: 10,
  total: 0
})

async function fetchWarehouse() {
  loading.value = true
  try {
    const res = await warehouseApi.getById(warehouseId)
    warehouse.value = (res.data.data as Warehouse) ?? ({} as Warehouse)
  } catch {
    // handled by interceptor
  } finally {
    loading.value = false
  }
}

async function fetchZones() {
  try {
    const res = await warehouseZoneApi.getByWarehouseId(warehouseId)
    zones.value = (res.data.data as WarehouseZone[]) ?? []
  } catch {
    // handled by interceptor
  }
}

async function fetchStock() {
  stockLoading.value = true
  try {
    const res = await stockApi.byWarehouse(warehouseId, {
      page: stockPagination.page,
      pageSize: stockPagination.pageSize,
      keyword: stockSearchKeyword.value || undefined
    })
    const innerData = res.data.data as { records?: StockItem[]; total?: number }
    if (innerData) {
      stocks.value = innerData.records ?? (innerData as unknown as StockItem[])
      stockPagination.total = innerData.total ?? 0
    }
  } catch {
    // handled by interceptor
  } finally {
    stockLoading.value = false
  }
}

function handleAddZone() {
  isZoneEdit.value = false
  editZoneId.value = null
  zoneDialogTitle.value = '新增库区'
  Object.assign(zoneForm, defaultZoneForm())
  zoneFormRef.value?.resetFields()
  zoneDialogVisible.value = true
}

function handleEditZone(row: WarehouseZone) {
  isZoneEdit.value = true
  editZoneId.value = row.id ?? null
  zoneDialogTitle.value = '编辑库区'
  Object.assign(zoneForm, {
    warehouseId,
    name: row.name,
    code: row.code,
    description: row.description ?? ''
  })
  zoneDialogVisible.value = true
}

async function submitZoneForm() {
  if (!zoneFormRef.value) return
  const valid = await zoneFormRef.value.validate().catch(() => false)
  if (!valid) return

  zoneSubmitting.value = true
  try {
    if (isZoneEdit.value && editZoneId.value) {
      await warehouseZoneApi.update(warehouseId, editZoneId.value, { ...zoneForm })
      ElMessage.success('更新成功')
    } else {
      await warehouseZoneApi.create(warehouseId, { ...zoneForm })
      ElMessage.success('创建成功')
    }
    zoneDialogVisible.value = false
    fetchZones()
  } catch {
    // handled by interceptor
  } finally {
    zoneSubmitting.value = false
  }
}

async function handleDeleteZone(row: WarehouseZone) {
  try {
    await showConfirm(`确定要删除库区 "${row.name}" 吗？`, '删除确认')
  } catch {
    return
  }
  try {
    await warehouseZoneApi.delete(warehouseId, row.id!)
    ElMessage.success('删除成功')
    fetchZones()
  } catch {
    // handled by interceptor
  }
}

onMounted(() => {
  fetchWarehouse()
  fetchZones()
  fetchStock()
})
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
