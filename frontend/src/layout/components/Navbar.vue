<template>
  <div class="navbar-container">
    <div class="left-menu">
      <el-icon class="hamburger" @click="toggleSidebar">
        <Fold v-if="!appStore.sidebar.collapsed" />
        <Expand v-else />
      </el-icon>
      <Breadcrumb />
    </div>
    <div class="right-menu">
      <el-tooltip content="搜索" placement="bottom">
        <el-icon class="right-menu-item">
          <Search />
        </el-icon>
      </el-tooltip>
      <el-tooltip content="全屏" placement="bottom">
        <el-icon class="right-menu-item" @click="toggleFullscreen">
          <FullScreen v-if="!isFullscreen" />
          <Aim v-else />
        </el-icon>
      </el-tooltip>
      <el-dropdown trigger="click" @command="handleCommand">
        <div class="avatar-wrapper right-menu-item">
          <el-avatar :src="userStore.userInfo.avatar" :size="32" />
          <span class="user-name">{{ userStore.userInfo.nickname }}</span>
          <el-icon class="el-icon--right">
            <CaretBottom />
          </el-icon>
        </div>
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item command="profile">
              <el-icon><User /></el-icon>
              个人中心
            </el-dropdown-item>
            <el-dropdown-item command="password">
              <el-icon><Lock /></el-icon>
              修改密码
            </el-dropdown-item>
            <el-dropdown-item command="logout" divided>
              <el-icon><SwitchButton /></el-icon>
              退出登录
            </el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useAppStore, useUserStore } from '@/store'
import { ElMessageBox, ElMessage } from 'element-plus'
import Breadcrumb from './Breadcrumb.vue'

const router = useRouter()
const appStore = useAppStore()
const userStore = useUserStore()
const isFullscreen = ref(false)

const toggleSidebar = () => {
  appStore.toggleSidebar()
}

const toggleFullscreen = () => {
  if (!document.fullscreenElement) {
    document.documentElement.requestFullscreen()
    isFullscreen.value = true
  } else {
    document.exitFullscreen()
    isFullscreen.value = false
  }
}

const handleCommand = async (command) => {
  switch (command) {
    case 'profile':
      ElMessage.info('跳转到个人中心')
      break
    case 'password':
      ElMessage.info('跳转到修改密码')
      break
    case 'logout':
      try {
        await ElMessageBox.confirm('确定要退出登录吗?', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        userStore.logout()
        router.push('/login')
        ElMessage.success('退出成功')
      } catch (error) {
        // 用户取消
      }
      break
  }
}
</script>

<style lang="scss" scoped>
.navbar-container {
  height: $navbarHeight;
  line-height: $navbarHeight;
  background: #fff;
  box-shadow: 0 1px 4px rgba(0, 21, 41, 0.08);
  position: relative;
  display: flex;
  justify-content: space-between;
  padding: 0 20px;

  .left-menu {
    display: flex;
    align-items: center;
    flex: 1;

    .hamburger {
      font-size: 20px;
      cursor: pointer;
      margin-right: 20px;
      color: #5a5e66;
      transition: color 0.3s;

      &:hover {
        color: #1890ff;
      }
    }
  }

  .right-menu {
    display: flex;
    align-items: center;

    .right-menu-item {
      display: inline-flex;
      align-items: center;
      padding: 0 12px;
      cursor: pointer;
      color: #5a5e66;
      font-size: 18px;
      transition: color 0.3s;

      &:hover {
        color: #1890ff;
      }

      .avatar-wrapper {
        display: flex;
        align-items: center;

        .user-name {
          margin-left: 8px;
          font-size: 14px;
        }
      }
    }
  }
}
</style>
