import { createRouter, createWebHistory } from 'vue-router'

const Layout = () => import('@/layout/index.vue')

export const constantRoutes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { title: '登录', hidden: true }
  },
  {
    path: '/404',
    name: 'NotFound',
    component: () => import('@/views/404/index.vue'),
    meta: { title: '404', hidden: true }
  },
  {
    path: '/',
    component: Layout,
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/index.vue'),
        meta: { title: '首页', icon: 'HomeFilled', affix: true }
      }
    ]
  },
  {
    path: '/dashboard',
    component: Layout,
    meta: { title: '仪表盘', icon: 'Odometer' },
    children: [
      {
        path: 'realtime',
        name: 'Realtime',
        component: () => import('@/views/dashboard/realtime.vue'),
        meta: { title: '实时监控', icon: 'Monitor' }
      }
    ]
  },
  {
    path: '/customer',
    component: Layout,
    meta: { title: '客户管理', icon: 'User' },
    children: [
      {
        path: 'list',
        name: 'CustomerList',
        component: () => import('@/views/customer/list/index.vue'),
        meta: { title: '客户列表', icon: 'UserFilled' }
      },
      {
        path: 'tag',
        name: 'CustomerTag',
        component: () => import('@/views/customer/tag/index.vue'),
        meta: { title: '客户标签', icon: 'CollectionTag' }
      }
    ]
  },
  {
    path: '/workorder',
    component: Layout,
    meta: { title: '工单中心', icon: 'Tickets' },
    children: [
      {
        path: 'list',
        name: 'WorkOrderList',
        component: () => import('@/views/workorder/list/index.vue'),
        meta: { title: '工单列表', icon: 'Document' }
      },
      {
        path: 'pending',
        name: 'WorkOrderPending',
        component: () => import('@/views/workorder/pending/index.vue'),
        meta: { title: '待办工单', icon: 'Clock' }
      }
    ]
  },
  {
    path: '/channel',
    component: Layout,
    meta: { title: '全渠道客服', icon: 'Connection' },
    children: [
      {
        path: 'session',
        name: 'ChannelSession',
        component: () => import('@/views/channel/session/index.vue'),
        meta: { title: '会话工作台', icon: 'ChatLineRound' }
      }
    ]
  },
  {
    path: '/marketing',
    component: Layout,
    meta: { title: '营销自动化', icon: 'Promotion' },
    children: [
      {
        path: 'campaign',
        name: 'MarketingCampaign',
        component: () => import('@/views/marketing/campaign/index.vue'),
        meta: { title: '营销活动', icon: 'Flag' }
      },
      {
        path: 'coupon',
        name: 'MarketingCoupon',
        component: () => import('@/views/marketing/coupon/index.vue'),
        meta: { title: '优惠券管理', icon: 'Discount' }
      }
    ]
  },
  {
    path: '/report',
    component: Layout,
    meta: { title: '报表分析', icon: 'DataLine' },
    children: [
      {
        path: 'agent',
        name: 'ReportAgent',
        component: () => import('@/views/report/agent.vue'),
        meta: { title: '座席报表', icon: 'User' }
      },
      {
        path: 'customer',
        name: 'ReportCustomer',
        component: () => import('@/views/report/customer.vue'),
        meta: { title: '客户报表', icon: 'TrendCharts' }
      }
    ]
  },
  {
    path: '/system',
    component: Layout,
    meta: { title: '系统管理', icon: 'Tools' },
    children: [
      {
        path: 'user',
        name: 'SysUser',
        component: () => import('@/views/system/user/index.vue'),
        meta: { title: '用户管理', icon: 'Avatar' }
      },
      {
        path: 'role',
        name: 'SysRole',
        component: () => import('@/views/system/role/index.vue'),
        meta: { title: '角色管理', icon: 'UserCircle' }
      },
      {
        path: 'menu',
        name: 'SysMenu',
        component: () => import('@/views/system/menu/index.vue'),
        meta: { title: '菜单管理', icon: 'Menu' }
      },
      {
        path: 'dept',
        name: 'SysDept',
        component: () => import('@/views/system/dept/index.vue'),
        meta: { title: '部门管理', icon: 'OfficeBuilding' }
      },
      {
        path: 'post',
        name: 'SysPost',
        component: () => import('@/views/system/post/index.vue'),
        meta: { title: '岗位管理', icon: 'Postcard' }
      },
      {
        path: 'dict',
        name: 'SysDict',
        component: () => import('@/views/system/dict/index.vue'),
        meta: { title: '字典管理', icon: 'Notebook' }
      },
      {
        path: 'operlog',
        name: 'SysOperlog',
        component: () => import('@/views/system/monitor/operlog.vue'),
        meta: { title: '操作日志', icon: 'DocumentCopy' }
      },
      {
        path: 'loginlog',
        name: 'SysLoginlog',
        component: () => import('@/views/system/monitor/loginlog.vue'),
        meta: { title: '登录日志', icon: 'Key' }
      }
    ]
  },
  {
    path: '/:pathMatch(.*)*',
    redirect: '/404',
    meta: { hidden: true }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes: constantRoutes,
  scrollBehavior: () => ({ top: 0 })
})

export function resetRouter() {
  const newRouter = createRouter({
    history: createWebHistory(),
    routes: constantRoutes,
    scrollBehavior: () => ({ top: 0 })
  })
  router.matcher = newRouter.matcher
}

export default router
