<template>
  <div class="page-container">
    <PageHeader title="盘点详情" show-back>
      <template #actions>
        <el-button
          v-if="detail.status === 'IN_PROGRESS'"
          type="success"
          @click="handleComplete"
          :loading="completing"
        >
          完成盘点
        </el-button>
      </template>
    </PageHeader>

    <el-card>
      <el-descriptions :column="3" border>
        <el-descriptions-item label="盘点编号">{{ detail.checkNo }}</el-descriptions-item>
        <el-descriptions-item label="仓库">{{ detail.warehouseName }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag
            :type="detail.status === 'COMPLETED' ? 'success' : detail.status === 'CANCELLED' ? 'danger' : 'warning'"
            size="small"
          >
            {{ detail.status === 'COMPLETED' ? '已完成' : detail.status === 'CANCELLED' ? '已取消' : '盘点中' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="创建人">{{ detail.createdBy }}</el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">{{ detail.notes }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ detail.createdAt }}</el-descriptions-item>
      </el-descriptions>
    </el-card>

    <el-card class="page-card">
      <template #header>
        <span>盘点明细（盘点数请与实物核对后填写）</span>
      </template>
      <el-table :data="items" border stripe>
        <el-table-column prop="productCode" label="商品编码" width="140" />
        <el-table-column prop="productName" label="商品名称" min-width="160" />
        <el-table-column label="账面数量" width="120">
          <template #default="{ row }">
            {{ row.expectedQuantity ?? 0 }}
          </template>
        </el-table-column>
        <el-table-column label="盘点数量" width="160">
          <template #default="{ row }">
            <el-input-number
              v-if="detail.status === 'IN_PROGRESS'"
              v-model="row._actualQuantity"
              :min="0"
              style="width: 130px"
              @change="(val: number | undefined) => onQuantityChange(row, val ?? 0)"
            />
            <span v-else>{{ row.actualQuantity ?? '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="差异" width="100">
          <template #default="{ row }">
            <span
              :style="{
                color: row.variance === 0 ? '#303133' : row.variance > 0 ? '#67c23a' : '#f56c6c',
                fontWeight: '600'
              }"
            >
              {{ row.variance ?? '-' }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="备注" min-width="160">
          <template #default="{ row }">
            <el-input
              v-if="detail.status === 'IN_PROGRESS'"
              v-model="row._notes"
              placeholder="差异说明"
            />
            <span v-else>{{ row.notes }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100" fixed="right" v-if="detail.status === 'IN_PROGRESS'">
          <template #default="{ row }">
            <el-button
              link
              type="primary"
              size="small"
              :loading="row._submitting"
              @click="submitItem(row)"
            >
              提交
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import PageHeader from '@/components/common/PageHeader.vue'
import { checkApi } from '@/api/check'
import { showConfirm } from '@/components/common/ConfirmDialog'

interface CheckItem extends Record<string, unknown> {
  id: number
  expectedQuantity: number
  actualQuantity: number | null
  variance: number | null
  _actualQuantity: number
  _notes: string
  _submitting: boolean
}

const route = useRoute()
const detail = ref<Record<string, unknown>>({})
const items = ref<CheckItem[]>([])
const completing = ref(false)

async function fetchDetail() {
  try {
    const id = Number(route.params.id)
    const res = await checkApi.getById(id)
    detail.value = (res.data.data as Record<string, unknown>) ?? {}
    const rawItems = (detail.value.items as Record<string, unknown>[]) ?? []
    items.value = rawItems.map((item: Record<string, unknown>) => ({
      ...item,
      _actualQuantity: Number((item.actualQuantity ?? item.expectedQuantity) ?? 0),
      _notes: (item.notes as string) ?? '',
      _submitting: false
    })) as CheckItem[]
  } catch {
    // handled by interceptor
  }
}

function onQuantityChange(row: CheckItem, val: number) {
  row.variance = val - row.expectedQuantity
}

async function submitItem(row: CheckItem) {
  row._submitting = true
  try {
    const checkId = Number(route.params.id)
    await checkApi.submitItem(checkId, row.id, {
      actualQuantity: row._actualQuantity,
      notes: row._notes || undefined
    })
    ElMessage.success('盘点项已提交')
    row.actualQuantity = row._actualQuantity
    row.variance = row._actualQuantity - row.expectedQuantity
  } catch {
    // handled by interceptor
  } finally {
    row._submitting = false
  }
}

async function handleComplete() {
  try {
    await showConfirm('完成盘点后将无法修改，是否继续？', '完成盘点')
  } catch {
    return
  }
  completing.value = true
  try {
    const id = Number(route.params.id)
    await checkApi.complete(id)
    ElMessage.success('盘点已完成')
    fetchDetail()
  } catch {
    // handled by interceptor
  } finally {
    completing.value = false
  }
}

onMounted(() => {
  fetchDetail()
})
</script>
