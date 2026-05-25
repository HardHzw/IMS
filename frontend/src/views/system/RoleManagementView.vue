<template>
  <div class="page-container">
    <PageHeader title="角色管理" />

    <el-card>
      <el-table :data="tableData" v-loading="loading" border stripe>
        <el-table-column prop="name" label="角色名称" width="160" />
        <el-table-column prop="description" label="描述" min-width="300" />
      </el-table>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import PageHeader from '@/components/common/PageHeader.vue'
import request from '@/api/request'

const tableData = ref<Record<string, unknown>[]>([])
const loading = ref(false)

async function fetchData() {
  loading.value = true
  try {
    const res = await request.get('/roles')
    const data = res.data.data
    if (Array.isArray(data)) {
      tableData.value = data as Record<string, unknown>[]
    } else if (data && typeof data === 'object') {
      const inner = data as { records?: Record<string, unknown>[] }
      tableData.value = inner.records ?? (data as unknown as Record<string, unknown>[])
    }
  } catch {
    // handled by interceptor
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchData()
})
</script>
