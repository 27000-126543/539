<template>
  <div class="right-toolbar">
    <el-tooltip content="刷新" placement="top">
      <el-button icon="Refresh" circle @click="handleRefresh" />
    </el-tooltip>
  </div>
</template>

<script setup>
import { defineEmits } from 'vue'

const emit = defineEmits(['queryTable'])

const handleRefresh = () => {
  emit('queryTable')
}
</script>

<style scoped>
.right-toolbar {
  display: flex;
  gap: 8px;
  float: right;
}
</style>
