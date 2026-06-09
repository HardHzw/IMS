<template>
  <el-tag :type="statusType(status)" :size="size" :effect="effect">
    {{ statusLabel(status) }}
  </el-tag>
</template>

<script setup lang="ts">
import { statusLabel, statusType } from '@/utils/status'

withDefaults(defineProps<{
  status: string
  size?: 'large' | 'default' | 'small'
  effect?: 'dark' | 'light' | 'plain'
}>(), {
  size: 'small',
  effect: 'light'
})
</script>
