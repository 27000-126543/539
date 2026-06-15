<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryFormRef" :inline="true" label-width="80px">
      <el-form-item label="角色名称" prop="roleName">
        <el-input v-model="queryParams.roleName" placeholder="请输入角色名称" clearable style="width: 200px" @keyup.enter="handleQuery" />
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-select v-model="queryParams.status" placeholder="角色状态" clearable style="width: 200px">
          <el-option label="正常" :value="1" />
          <el-option label="停用" :value="0" />
        </el-select>
      </el-form-item>
      <el-form-item label="创建时间" prop="dateRange">
        <el-date-picker
          v-model="dateRange"
          style="width: 240px"
          value-format="YYYY-MM-DD"
          type="daterange"
          range-separator="-"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
        />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="Search" @click="handleQuery">搜索</el-button>
        <el-button icon="Refresh" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button type="primary" plain icon="Plus" @click="handleAdd">新增</el-button>
      </el-col>
    </el-row>

    <el-table v-loading="loading" :data="roleList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="角色编号" align="center" prop="id" width="80" />
      <el-table-column label="角色名称" align="center" prop="roleName" :show-overflow-tooltip="true" />
      <el-table-column label="角色编码" align="center" prop="roleKey" :show-overflow-tooltip="true" />
      <el-table-column label="排序" align="center" prop="roleSort" width="80" />
      <el-table-column label="状态" align="center" prop="status" width="80">
        <template #default="scope">
          <el-tag :type="scope.row.status === 1 ? 'success' : 'danger'">
            {{ scope.row.status === 1 ? '正常' : '停用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="创建时间" align="center" prop="createTime" width="180">
        <template #default="scope">
          <span>{{ parseTime(scope.row.createTime) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" width="240" class-name="small-padding fixed-width">
        <template #default="scope">
          <el-button link type="primary" icon="Edit" @click="handleUpdate(scope.row)">修改</el-button>
          <el-button link type="primary" icon="Delete" @click="handleDelete(scope.row)">删除</el-button>
          <el-button link type="primary" icon="Menu" @click="handleAuthMenu(scope.row)">分配菜单</el-button>
        </template>
      </el-table-column>
    </el-table>

    <Pagination
      v-show="total > 0"
      v-model:total="total"
      v-model:page="queryParams.pageNum"
      v-model:limit="queryParams.pageSize"
      @pagination="getList"
    />

    <el-dialog :title="title" v-model="open" width="600px" append-to-body>
      <el-form ref="roleRef" :model="form" :rules="rules" label-width="80px">
        <el-row>
          <el-col :span="12">
            <el-form-item label="角色名称" prop="roleName">
              <el-input v-model="form.roleName" placeholder="请输入角色名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="角色编码" prop="roleKey">
              <el-input v-model="form.roleKey" placeholder="请输入角色编码" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="12">
            <el-form-item label="排序" prop="roleSort">
              <el-input-number v-model="form.roleSort" controls-position="right" :min="0" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="状态">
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

    <el-dialog title="分配菜单" v-model="menuOpen" width="600px" append-to-body>
      <el-form ref="menuFormRef" :model="form" label-width="80px">
        <el-form-item label="角色名称">
          <el-input v-model="form.roleName" disabled />
        </el-form-item>
        <el-form-item label="菜单权限">
          <el-tree
            ref="menuTreeRef"
            :data="menuOptions"
            show-checkbox
            node-key="id"
            :props="{ label: 'menuName', children: 'children' }"
            :default-checked-keys="checkedKeys"
            :expand-on-click-node="false"
            empty-text="暂无菜单数据"
            style="max-height: 400px; overflow: auto"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="submitAuthMenu">确 定</el-button>
          <el-button @click="menuOpen = false">取 消</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="Role">
import { ref, reactive, onMounted } from 'vue'
import { listRole, getRole, addRole, updateRole, delRole, assignMenu } from '@/api/system/role'
import { listMenu } from '@/api/system/menu'
import { parseTime, addDateRange } from '@/utils/index'
import { useModal } from '@/plugins/modal'

const { msgSuccess, confirm } = useModal()

const queryFormRef = ref()
const roleRef = ref()
const menuFormRef = ref()
const menuTreeRef = ref()

const loading = ref(true)
const roleList = ref([])
const total = ref(0)
const open = ref(false)
const menuOpen = ref(false)
const title = ref('')
const dateRange = ref([])
const ids = ref([])

const menuOptions = ref([])
const checkedKeys = ref([])

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  roleName: null,
  status: null,
  beginTime: null,
  endTime: null
})

const form = reactive({
  id: null,
  roleName: null,
  roleKey: null,
  roleSort: 0,
  status: 1,
  remark: null,
  menuIds: []
})

const rules = {
  roleName: [{ required: true, message: '角色名称不能为空', trigger: 'blur' }],
  roleKey: [{ required: true, message: '角色编码不能为空', trigger: 'blur' }],
  roleSort: [{ required: true, message: '显示顺序不能为空', trigger: 'blur' }]
}

const getList = () => {
  loading.value = true
  const params = addDateRange({ ...queryParams }, dateRange.value)
  listRole(params).then(response => {
    roleList.value = response.data?.records || []
    total.value = response.data?.total || 0
    loading.value = false
  }).catch(() => {
    loading.value = false
  })
}

const reset = () => {
  form.id = null
  form.roleName = null
  form.roleKey = null
  form.roleSort = 0
  form.status = 1
  form.remark = null
  form.menuIds = []
  roleRef.value?.resetFields?.()
}

const handleQuery = () => {
  queryParams.pageNum = 1
  getList()
}

const resetQuery = () => {
  dateRange.value = []
  queryParams.roleName = null
  queryParams.status = null
  queryFormRef.value?.resetFields?.()
  handleQuery()
}

const handleSelectionChange = (selection) => {
  ids.value = selection.map(item => item.id)
}

const handleAdd = () => {
  reset()
  open.value = true
  title.value = '添加角色'
}

const handleUpdate = (row) => {
  reset()
  getRole(row.id).then(response => {
    Object.assign(form, response.data || {})
    open.value = true
    title.value = '修改角色'
  })
}

const submitForm = () => {
  roleRef.value?.validate(valid => {
    if (valid) {
      if (form.id != null) {
        updateRole(form).then(() => {
          msgSuccess('修改成功')
          open.value = false
          getList()
        })
      } else {
        addRole(form).then(() => {
          msgSuccess('新增成功')
          open.value = false
          getList()
        })
      }
    }
  })
}

const handleDelete = (row) => {
  const roleIds = row.id || ids.value.join(',')
  confirm('是否确认删除角色编号为"' + roleIds + '"的数据项？').then(() => {
    return delRole(roleIds)
  }).then(() => {
    getList()
    msgSuccess('删除成功')
  }).catch(() => {})
}

const getMenuTree = () => {
  listMenu({}).then(response => {
    menuOptions.value = response.data || []
  })
}

const handleAuthMenu = (row) => {
  reset()
  getRole(row.id).then(response => {
    Object.assign(form, response.data || {})
    checkedKeys.value = response.data?.menuIds || []
    getMenuTree()
    menuOpen.value = true
  })
}

const submitAuthMenu = () => {
  const checkedNodes = menuTreeRef.value?.getCheckedNodes?.() || []
  const menuIds = checkedNodes.map(node => node.id)
  assignMenu({ id: form.id, menuIds }).then(() => {
    msgSuccess('分配成功')
    menuOpen.value = false
  })
}

const cancel = () => {
  open.value = false
  reset()
}

onMounted(() => {
  getList()
})
</script>

<style lang="scss" scoped>
.mb8 { margin-bottom: 8px; }
.app-container { padding: 20px; }
</style>
