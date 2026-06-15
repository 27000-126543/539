<template>
  <template v-if="hasOneShowingChildren(item.children) && !alwaysShow">
    <el-menu-item :index="resolvePath(onlyOneShowingChildPath)">
      <el-icon v-if="onlyOneShowingChildIcon">
        <component :is="onlyOneShowingChildIcon" />
      </el-icon>
      <template #title>{{ onlyOneShowingChildTitle }}</template>
    </el-menu-item>
  </template>
  <el-sub-menu v-else :index="resolvePath(item.path)">
    <template #title>
      <el-icon v-if="item.meta && item.meta.icon">
        <component :is="item.meta.icon" />
      </el-icon>
      <span>{{ item.meta && item.meta.title }}</span>
    </template>
    <SidebarItem
      v-for="child in showingChildren"
      :key="child.path"
      :item="child"
      :base-path="resolvePath(child.path)"
    />
  </el-sub-menu>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  item: {
    type: Object,
    required: true
  },
  basePath: {
    type: String,
    required: true
  }
})

const alwaysShow = computed(() => props.item.meta?.alwaysShow)

const showingChildren = computed(() => {
  if (!props.item.children) return []
  return props.item.children.filter(child => !child.meta?.hidden)
})

const onlyOneShowingChild = computed(() => {
  const temp = showingChildren.value
  if (temp.length === 1) return temp[0]
  return null
})

const hasOneShowingChildren = (children) => {
  const showing = children?.filter(child => !child.meta?.hidden) ?? []
  return showing.length === 1
}

const onlyOneShowingChildTitle = computed(() => {
  return (props.item.meta?.title) || onlyOneShowingChild.value?.meta?.title || ''
})

const onlyOneShowingChildIcon = computed(() => {
  return onlyOneShowingChild.value?.meta?.icon || ''
})

const onlyOneShowingChildPath = computed(() => {
  return onlyOneShowingChild.value?.path || ''
})

const resolvePath = (relativePath) => {
  if (/^(https?:|mailto:|tel:)/.test(relativePath)) return relativePath
  if (relativePath.startsWith('/')) return relativePath
  return `${props.basePath}/${relativePath}`.replace(/\/+/g, '/')
}
</script>
