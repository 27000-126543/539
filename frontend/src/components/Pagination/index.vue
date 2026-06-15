<template>
  <div class="pagination-container">
    <el-pagination
      :current-page="page"
      :page-size="limit"
      :page-sizes="[10, 20, 50, 100]"
      :total="total"
      layout="total, sizes, prev, pager, next, jumper"
      @size-change="handleSizeChange"
      @current-change="handleCurrentChange"
    />
  </div>
</template>

<script setup>
import { defineEmits, defineProps } from 'vue'

const props = defineProps({
  total: {
    type: Number,
    default: 0
  },
  page: {
    type: Number,
    default: 1
  },
  limit: {
    type: Number,
    default: 10
  }
})

const emit = defineEmits(['update:page', 'update:limit', 'pagination'])

const handleSizeChange = (val) => {
  emit('update:limit', val)
  emit('pagination')
}

const handleCurrentChange = (val) => {
  emit('update:page', val)
  emit('pagination')
}
</script>

<style scoped>
.pagination-container {
  margin-top: 20px;
  text-align: right;
}
</style>
