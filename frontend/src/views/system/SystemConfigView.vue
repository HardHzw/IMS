<template>
  <div class="page-container" v-animate-card>
    <PageHeader title="系统配置" />

    <el-card>
      <el-empty description="系统配置（预留）" :image-size="120" />
    </el-card>
  </div>
</template>

<script setup lang="ts">
import PageHeader from '@/components/common/PageHeader.vue'
</script>
