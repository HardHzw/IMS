<template>
  <div class="page-container">
    <PageHeader title="新建盘点" show-back />

    <el-card>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="120px">
        <el-row :gutter="16">
          <el-col :span="8">
            <el-form-item label="盘点仓库" prop="warehouseId">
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
        </el-row>
        <el-form-item label="备注">
          <el-input v-model="form.notes" type="textarea" :rows="2" placeholder="可选备注" />
        </el-form-item>
      </el-form>
    </el-card>

    <div class="form-actions">
      <el-button @click="$router.back()">取消</el-button>
      <el-button type="primary" @click="submitForm" :loading="submitting">创建盘点单</el-button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { useRouter } from 'vue-router'
import PageHeader from '@/components/common/PageHeader.vue'
import { checkApi } from '@/api/check'
import { warehouseApi, type Warehouse } from '@/api/warehouse'

const router = useRouter()
const formRef = ref<FormInstance>()
const submitting = ref(false)
const warehouseOptions = ref<Warehouse[]>([])

const form = reactive({
  warehouseId: null as number | null,
  notes: ''
})

const rules: FormRules = {
  warehouseId: [{ required: true, message: '请选择仓库', trigger: 'change' }]
}

async function fetchWarehouses() {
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

  submitting.value = true
  try {
    const res = await checkApi.create({
      warehouseId: form.warehouseId,
      notes: form.notes || undefined
    })
    const data = res.data.data as Record<string, unknown>
    ElMessage.success('盘点单创建成功，已生成盘点明细')
    router.push(`/check/${data.id}`)
  } catch {
    // handled by interceptor
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  fetchWarehouses()
})
</script>
