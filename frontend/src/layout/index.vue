<template>
  <el-container class="layout-container">
    <el-aside
      class="sidebar-aside"
      :class="{ collapsed: appStore.sidebar.collapsed }"
    >
      <Sidebar />
    </el-aside>
    <el-container class="main-container">
      <el-header class="navbar-header">
        <Navbar />
      </el-header>
      <el-main class="app-main">
        <router-view v-slot="{ Component, route }">
          <transition name="fade-transform" mode="out-in">
            <keep-alive>
              <component :is="Component" :key="route.fullPath" />
            </keep-alive>
          </transition>
        </router-view>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { useAppStore } from '@/store'
import Sidebar from './components/Sidebar/index.vue'
import Navbar from './components/Navbar.vue'

const appStore = useAppStore()
</script>

<style lang="scss" scoped>
.layout-container {
  height: 100vh;
  width: 100%;

  .sidebar-aside {
    width: $sidebarWidth !important;
    transition: width 0.28s;
    overflow: hidden;
    flex-shrink: 0;

    &.collapsed {
      width: $sidebarCollapsedWidth !important;
    }
  }

  .main-container {
    flex: 1;
    display: flex;
    flex-direction: column;
    overflow: hidden;

    .navbar-header {
      padding: 0;
      height: $navbarHeight !important;
      flex-shrink: 0;
    }

    .app-main {
      padding: 20px;
      background: #f0f2f5;
      flex: 1;
      overflow: auto;
    }
  }
}

.fade-transform-enter-active,
.fade-transform-leave-active {
  transition: all 0.3s;
}

.fade-transform-enter-from {
  opacity: 0;
  transform: translateX(-30px);
}

.fade-transform-leave-to {
  opacity: 0;
  transform: translateX(30px);
}
</style>
