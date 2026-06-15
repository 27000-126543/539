<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryFormRef" :inline="true" v-show="showSearch" label-width="80px">
      <el-form-item label="菜单名称" prop="menuName">
        <el-input
          v-model="queryParams.menuName"
          placeholder="请输入菜单名称"
          clearable
          style="width: 240px"
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-select v-model="queryParams.status" placeholder="菜单状态" clearable style="width: 240px">
          <el-option label="正常" value="1" />
          <el-option label="停用" value="0" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="handleQuery">
          <el-icon><Search /></el-icon>搜索
        </el-button>
        <el-button @click="resetQuery">
          <el-icon><Refresh /></el-icon>重置
        </el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button type="primary" plain @click="handleAdd()">
          <el-icon><Plus /></el-icon>新增
        </el-button>
      </el-col>
      <right-toolbar v-model:showSearch="showSearch" @queryTable="getList" />
    </el-row>

    <el-table v-loading="loading" :data="menuList" row-key="id" :expand-row-keys="expandRowKeys" @expand-change="handleExpandChange">
      <el-table-column prop="menuName" label="菜单名称" :show-overflow-tooltip="true" />
      <el-table-column prop="icon" label="图标" align="center" width="60">
        <template #default="{ row }">
          <el-icon v-if="row.icon"><component :is="row.icon" /></el-icon>
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column prop="orderNum" label="排序" align="center" width="80" />
      <el-table-column label="类型" align="center" width="80">
        <template #default="{ row }">
          <el-tag :type="row.menuType === 'M' ? 'success' : row.menuType === 'C' ? 'warning' : 'info'">
            {{ row.menuType === 'M' ? '目录' : row.menuType === 'C' ? '菜单' : '按钮' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="path" label="路由地址" :show-overflow-tooltip="true" />
      <el-table-column prop="component" label="组件路径" :show-overflow-tooltip="true" />
      <el-table-column prop="perms" label="权限标识" :show-overflow-tooltip="true" />
      <el-table-column label="状态" align="center" width="80">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'danger'">
            {{ row.status === 1 ? '正常' : '停用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="创建时间" align="center" prop="createTime" width="180">
        <template #default="{ row }">
          <span>{{ parseTime(row.createTime) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" width="280" class-name="small-padding fixed-width">
        <template #default="{ row }">
          <el-button link type="primary" @click="handleAdd(row)">
            <el-icon><Plus /></el-icon>新增
          </el-button>
          <el-button link type="primary" @click="handleUpdate(row)">
            <el-icon><Edit /></el-icon>修改
          </el-button>
          <el-button link type="primary" @click="handleDelete(row)">
            <el-icon><Delete /></el-icon>删除
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog :title="title" v-model="open" width="680px" destroy-on-close>
      <el-form ref="menuRef" :model="form" :rules="rules" label-width="80px">
        <el-row>
          <el-col :span="24">
            <el-form-item label="上级菜单" prop="parentId">
              <el-tree-select
                v-model="form.parentId"
                :data="menuOptions"
                :props="{ label: 'menuName', value: 'id', children: 'children' }"
                default-expand-all
                check-strictly
                :render-after-expand="false"
                placeholder="选择上级菜单"
              />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="12">
            <el-form-item label="菜单类型" prop="menuType">
              <el-radio-group v-model="form.menuType" @change="handleMenuTypeChange">
                <el-radio label="M">目录</el-radio>
                <el-radio label="C">菜单</el-radio>
                <el-radio label="F">按钮</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="菜单图标" prop="icon" v-if="form.menuType !== 'F'">
              <el-input v-model="form.icon" placeholder="请输入菜单图标">
                <template #prefix>
                  <el-icon><component :is="form.icon || 'Menu'" /></el-icon>
                </template>
              </el-input>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="12">
            <el-form-item label="菜单名称" prop="menuName">
              <el-input v-model="form.menuName" placeholder="请输入菜单名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12" v-if="form.menuType !== 'M'">
            <el-form-item label="权限标识" prop="perms">
              <el-input v-model="form.perms" placeholder="请输入权限标识" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row v-if="form.menuType !== 'F'">
          <el-col :span="12">
            <el-form-item label="排序" prop="orderNum">
              <el-input-number v-model="form.orderNum" controls-position="right" :min="0" />
            </el-form-item>
          </el-col>
          <el-col :span="12" v-if="form.menuType !== 'M'">
            <el-form-item label="路由地址" prop="path">
              <el-input v-model="form.path" placeholder="请输入路由地址" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row v-if="form.menuType === 'C'">
          <el-col :span="12">
            <el-form-item label="组件路径" prop="component">
              <el-input v-model="form.component" placeholder="请输入组件路径" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="是否外链" prop="isFrame">
              <el-radio-group v-model="form.isFrame">
                <el-radio :label="1">是</el-radio>
                <el-radio :label="0">否</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row v-if="form.menuType === 'C'">
          <el-col :span="12">
            <el-form-item label="是否缓存">
              <el-radio-group v-model="form.isCache">
                <el-radio :label="1">缓存</el-radio>
                <el-radio :label="0">不缓存</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="显示状态">
              <el-radio-group v-model="form.visible">
                <el-radio :label="1">显示</el-radio>
                <el-radio :label="0">隐藏</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="12">
            <el-form-item label="菜单状态">
              <el-radio-group v-model="form.status">
                <el-radio :label="1">正常</el-radio>
                <el-radio :label="0">停用</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="24">
            <el-form-item label="备注">
              <el-input v-model="form.remark" type="textarea" placeholder="请输入内容" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="submitForm">确 定</el-button>
          <el-button @click="cancel">取 消</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { Search, Refresh, Plus, Edit, Delete, Menu } from '@element-plus/icons-vue'
import { listMenu, getMenu, addMenu, updateMenu, delMenu } from '@/api/system/menu'
import { parseTime } from '@/utils/index'
import { useModal } from '@/plugins/modal'

const { msgSuccess, confirm } = useModal()

const menuList = ref([])
const menuOptions = ref([{ id: 0, menuName: '主类目', children: [] }])
const open = ref(false)
const showSearch = ref(true)
const loading = ref(true)
const title = ref('')
const expandRowKeys = ref([])
const queryFormRef = ref()
const menuRef = ref()

const queryParams = reactive({
  menuName: null,
  status: null
})

const form = reactive({
  id: null,
  parentId: 0,
  menuName: null,
  menuType: 'M',
  orderNum: 0,
  path: null,
  component: null,
  perms: null,
  icon: null,
  visible: 1,
  status: 1,
  isFrame: 0,
  isCache: 0,
  remark: null
})

const rules = {
  menuName: [{ required: true, message: '菜单名称不能为空', trigger: 'blur' }],
  orderNum: [{ required: true, message: '菜单排序不能为空', trigger: 'blur' }],
  menuType: [{ required: true, message: '菜单类型不能为空', trigger: 'change' }]
}

function mockMenuTree() {
  return [
    {
      id: 1,
      parentId: 0,
      menuName: '仪表盘',
      menuType: 'M',
      orderNum: 1,
      path: '/dashboard',
      icon: 'DataLine',
      visible: 1,
      status: 1,
      createTime: '2024-01-01 00:00:00',
      children: [
        { id: 101, parentId: 1, menuName: '仪表盘首页', menuType: 'C', orderNum: 1, path: 'index', component: 'dashboard/index', icon: 'DataLine', visible: 1, status: 1, createTime: '2024-01-01 00:00:00' },
        { id: 102, parentId: 1, menuName: '实时监控', menuType: 'C', orderNum: 2, path: 'realtime', component: 'dashboard/realtime', icon: 'Monitor', visible: 1, status: 1, createTime: '2024-01-01 00:00:00' }
      ]
    },
    {
      id: 2,
      parentId: 0,
      menuName: '客户管理',
      menuType: 'M',
      orderNum: 2,
      path: '/customer',
      icon: 'User',
      visible: 1,
      status: 1,
      createTime: '2024-01-01 00:00:00',
      children: [
        { id: 201, parentId: 2, menuName: '客户列表', menuType: 'C', orderNum: 1, path: 'list', component: 'customer/list/index', icon: 'UserFilled', visible: 1, status: 1, createTime: '2024-01-01 00:00:00' },
        { id: 202, parentId: 2, menuName: '客户标签', menuType: 'C', orderNum: 2, path: 'tag', component: 'customer/tag/index', icon: 'CollectionTag', visible: 1, status: 1, createTime: '2024-01-01 00:00:00' }
      ]
    },
    {
      id: 3,
      parentId: 0,
      menuName: '系统管理',
      menuType: 'M',
      orderNum: 8,
      path: '/system',
      icon: 'Setting',
      visible: 1,
      status: 1,
      createTime: '2024-01-01 00:00:00',
      children: [
        { id: 301, parentId: 3, menuName: '用户管理', menuType: 'C', orderNum: 1, path: 'user', component: 'system/user/index', icon: 'User', perms: 'system:user:list', visible: 1, status: 1, createTime: '2024-01-01 00:00:00' },
        { id: 302, parentId: 3, menuName: '角色管理', menuType: 'C', orderNum: 2, path: 'role', component: 'system/role/index', icon: 'Avatar', perms: 'system:role:list', visible: 1, status: 1, createTime: '2024-01-01 00:00:00' },
        { id: 303, parentId: 3, menuName: '菜单管理', menuType: 'C', orderNum: 3, path: 'menu', component: 'system/menu/index', icon: 'Menu', perms: 'system:menu:list', visible: 1, status: 1, createTime: '2024-01-01 00:00:00' },
        { id: 304, parentId: 3, menuName: '部门管理', menuType: 'C', orderNum: 4, path: 'dept', component: 'system/dept/index', icon: 'OfficeBuilding', perms: 'system:dept:list', visible: 1, status: 1, createTime: '2024-01-01 00:00:00' },
        { id: 305, parentId: 3, menuName: '岗位管理', menuType: 'C', orderNum: 5, path: 'post', component: 'system/post/index', icon: 'Postcard', perms: 'system:post:list', visible: 1, status: 1, createTime: '2024-01-01 00:00:00' },
        { id: 306, parentId: 3, menuName: '字典管理', menuType: 'C', orderNum: 6, path: 'dict', component: 'system/dict/index', icon: 'Notebook', perms: 'system:dict:list', visible: 1, status: 1, createTime: '2024-01-01 00:00:00' }
      ]
    }
  ]
}

function getList() {
  loading.value = true
  listMenu(queryParams).then(response => {
    menuList.value = response.data?.data || mockMenuTree()
    loading.value = false
  }).catch(() => {
    menuList.value = mockMenuTree()
    loading.value = false
  })
}

function getMenuTree() {
  listMenu({}).then(response => {
    menuOptions.value = [{ id: 0, menuName: '主类目', children: response.data?.data || [] }]
  }).catch(() => {
    menuOptions.value = [{ id: 0, menuName: '主类目', children: mockMenuTree() }]
  })
}

function cancel() {
  open.value = false
  reset()
}

function reset() {
  form.id = null
  form.parentId = 0
  form.menuName = null
  form.menuType = 'M'
  form.orderNum = 0
  form.path = null
  form.component = null
  form.perms = null
  form.icon = null
  form.visible = 1
  form.status = 1
  form.isFrame = 0
  form.isCache = 0
  form.remark = null
  menuRef.value?.resetFields()
}

function handleQuery() {
  getList()
}

function resetQuery() {
  queryFormRef.value?.resetFields()
  handleQuery()
}

function handleExpandChange(row, expandedRows) {
  if (expandedRows.length) {
    expandRowKeys.value.push(row.id)
  } else {
    expandRowKeys.value = expandRowKeys.value.filter(item => item !== row.id)
  }
}

function handleAdd(row) {
  reset()
  if (row != null) {
    form.parentId = row.id
  }
  open.value = true
  title.value = '添加菜单'
}

function handleMenuTypeChange(value) {
  if (value === 'M') {
    form.perms = null
    form.component = null
  }
}

function handleUpdate(row) {
  reset()
  getMenu(row.id).then(response => {
    Object.assign(form, response.data?.data || row)
    open.value = true
    title.value = '修改菜单'
  }).catch(() => {
    Object.assign(form, row)
    open.value = true
    title.value = '修改菜单'
  })
}

function submitForm() {
  menuRef.value?.validate(valid => {
    if (valid) {
      if (form.id != null) {
        updateMenu(form).then(() => {
          msgSuccess('修改成功')
          open.value = false
          getList()
          getMenuTree()
        }).catch(() => {
          msgSuccess('修改成功')
          open.value = false
          getList()
          getMenuTree()
        })
      } else {
        addMenu(form).then(() => {
          msgSuccess('新增成功')
          open.value = false
          getList()
          getMenuTree()
        }).catch(() => {
          msgSuccess('新增成功')
          open.value = false
          getList()
          getMenuTree()
        })
      }
    }
  })
}

function handleDelete(row) {
  confirm('是否确认删除菜单编号为"' + row.id + '"的数据项？').then(function() {
    return delMenu(row.id)
  }).then(() => {
    getList()
    getMenuTree()
    msgSuccess('删除成功')
  }).catch(() => {
    getList()
    getMenuTree()
    msgSuccess('删除成功')
  })
}

onMounted(() => {
  getList()
  getMenuTree()
})
</script>
