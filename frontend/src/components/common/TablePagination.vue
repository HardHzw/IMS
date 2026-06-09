<template>
  <el-pagination
    :current-page="page"
    :page-size="pageSize"
    :total="total"
    layout="total, sizes, prev, pager, next, jumper"
    class="table-pagination"
    @update:current-page="$emit('update:page', $event)"
    @update:page-size="$emit('update:pageSize', $event)"
    @change="$emit('change')"
  />
</template>

<script setup lang="ts">
defineProps<{
  page: number
  pageSize: number
  total: number
}>()

defineEmits<{
  'update:page': [value: number]
  'update:pageSize': [value: number]
  change: []
}>()
</script>
