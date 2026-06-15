<template>
  <div
    class="sidebar-container"
    :class="{ collapsed: appStore.sidebar.collapsed }"
  >
    <div class="logo-container">
      <img
        v-if="!appStore.sidebar.collapsed"
        src="https://element-plus.org/images/element-plus-logo-small.svg"
        alt="logo"
        class="logo"
      />
      <h1 v-if="!appStore.sidebar.collapsed" class="title">全渠道CRM</h1>
    </div>
    <el-scrollbar wrap-class="scrollbar-wrapper">
      <el-menu
        :default-active="activeMenu"
        :collapse="appStore.sidebar.collapsed"
        :collapse-transition="false"
        background-color="#304156"
        text-color="#bfcbd9"
        active-text-color="#409EFF"
        mode="vertical"
        unique-opened
      >
        <SidebarItem
          v-for="route in menuRoutes"
          :key="route.path"
          :item="route"
          :base-path="route.path"
        />
      </el-menu>
    </el-scrollbar>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { useAppStore, usePermissionStore } from '@/store'
import SidebarItem from './SidebarItem.vue'

const route = useRoute()
const appStore = useAppStore()
const permissionStore = usePermissionStore()

const menuRoutes = computed(() => permissionStore.menuRoutes)

const activeMenu = computed(() => {
  return route.path
})
</script>

<style lang="scss" scoped>
.sidebar-container {
  width: $sidebarWidth;
  height: 100%;
  background-color: $menuBg;
  transition: width 0.28s;
  overflow: hidden;

  &.collapsed {
    width: $sidebarCollapsedWidth;
  }

  .logo-container {
    height: 50px;
    line-height: 50px;
    text-align: center;
    background: #2b2f3a;
    overflow: hidden;

    .logo {
      width: 32px;
      height: 32px;
      vertical-align: middle;
      margin-right: 10px;
    }

    .title {
      display: inline-block;
      font-size: 16px;
      color: #fff;
      font-weight: 700;
      vertical-align: middle;
      letter-spacing: 2px;
    }
  }

  .scrollbar-wrapper {
    overflow-x: hidden !important;
  }

  :deep(.el-menu) {
    border-right: none;

    .el-menu-item,
    .el-sub-menu__title {
      &:hover {
        background-color: $subMenuBg !important;
      }
    }
  }
}
</style>
