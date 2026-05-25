<template>
  <el-input
    ref="inputRef"
    v-model="barcode"
    placeholder="扫描或输入条码"
    @keyup.enter="handleScan"
    @change="handleChange"
    clearable
  >
    <template #prefix>
      <el-icon><Search /></el-icon>
    </template>
  </el-input>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { Search } from '@element-plus/icons-vue'

const emit = defineEmits<{
  (e: 'scan', barcode: string): void
}>()

const inputRef = ref()
const barcode = ref('')

function handleScan() {
  if (barcode.value.trim()) {
    emit('scan', barcode.value.trim())
    barcode.value = ''
  }
}

function handleChange() {
  // Barcode scanners act as HID keyboards, typing characters rapidly then Enter.
  // Detection is handled by @keyup.enter above.
}

onMounted(() => {
  inputRef.value?.focus()
})

defineExpose({
  focus: () => inputRef.value?.focus(),
  clear: () => {
    barcode.value = ''
  }
})
</script>
