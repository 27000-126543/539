<template>
  <el-breadcrumb class="breadcrumb-container" separator="/">
    <transition-group name="breadcrumb">
      <el-breadcrumb-item
        v-for="(item, index) in breadcrumbs"
        :key="item.path"
      >
        <template v-if="index === breadcrumbs.length - 1">
          <span class="no-redirect">{{ item.meta.title }}</span>
        </template>
        <a v-else @click.prevent="handleLink(item)">
          {{ item.meta.title }}
        </a>
      </el-breadcrumb-item>
    </transition-group>
  </el-breadcrumb>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'

const route = useRoute()
const router = useRouter()

const breadcrumbs = computed(() => {
  let matched = route.matched.filter((item) => item.meta && item.meta.title)

  const first = matched[0]

  if (!isDashboard(first)) {
    matched = [
      {
        path: '/dashboard',
        meta: { title: '首页', icon: 'HomeFilled' }
      }
    ].concat(matched)
  }

  return matched
})

const isDashboard = (routeItem) => {
  const name = routeItem && routeItem.name
  return name === 'Dashboard' || name === 'DashboardIndex'
}

const handleLink = (item) => {
  if (item.redirect) {
    router.push(item.redirect)
    return
  }
  router.push(item.path)
}
</script>

<style lang="scss" scoped>
.breadcrumb-container {
  display: inline-block;
  font-size: 14px;
  line-height: $navbarHeight;

  .no-redirect {
    color: #97a8be;
    cursor: text;
  }

  :deep(.el-breadcrumb__inner) {
    font-weight: 400;
    color: #5a5e66;

    a {
      color: #5a5e66;
      transition: color 0.3s;

      &:hover {
        color: #1890ff;
      }
    }
  }

  :deep(.el-breadcrumb__separator) {
    margin: 0 8px;
    color: #c0c4cc;
  }
}

.breadcrumb-enter-active,
.breadcrumb-leave-active {
  transition: all 0.5s;
}

.breadcrumb-enter-from,
.breadcrumb-leave-to {
  opacity: 0;
  transform: translateX(20px);
}

.breadcrumb-leave-active {
  position: absolute;
}
</style>
