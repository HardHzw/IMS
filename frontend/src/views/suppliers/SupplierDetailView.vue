<template>
  <div class="page-container" v-animate-card>
    <PageHeader title="供应商详情" show-back />

    <el-card>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="供应商编码">{{ detail.code }}</el-descriptions-item>
        <el-descriptions-item label="供应商名称">{{ detail.name }}</el-descriptions-item>
        <el-descriptions-item label="联系人">{{ detail.contactPerson }}</el-descriptions-item>
        <el-descriptions-item label="电话">{{ detail.phone }}</el-descriptions-item>
        <el-descriptions-item label="地址" :span="2">{{ detail.address }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="detail.status === 'ENABLED' ? 'success' : 'danger'" size="small">
            {{ detail.status === 'ENABLED' ? '启用' : '禁用' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ detail.createdAt }}</el-descriptions-item>
      </el-descriptions>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import PageHeader from '@/components/common/PageHeader.vue'
import { supplierApi } from '@/api/supplier'

const route = useRoute()
const detail = ref<Record<string, unknown>>({})

async function fetchDetail() {
  try {
    const id = Number(route.params.id)
    const res = await supplierApi.getById(id)
    detail.value = (res.data.data as Record<string, unknown>) ?? {}
  } catch {
    // handled by interceptor
  }
}

onMounted(() => {
  fetchDetail()
})
</script>
