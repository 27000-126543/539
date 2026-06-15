<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryFormRef" :inline="true" label-width="80px">
      <el-form-item label="用户名" prop="username">
        <el-input v-model="queryParams.username" placeholder="请输入用户名" clearable style="width: 200px" @keyup.enter="handleQuery" />
      </el-form-item>
      <el-form-item label="手机号" prop="mobile">
        <el-input v-model="queryParams.mobile" placeholder="请输入手机号" clearable style="width: 200px" @keyup.enter="handleQuery" />
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-select v-model="queryParams.status" placeholder="用户状态" clearable style="width: 200px">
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
      <el-col :span="1.5">
        <el-button type="warning" plain icon="Download" @click="handleExport">导出</el-button>
      </el-col>
    </el-row>

    <el-table v-loading="loading" :data="userList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="用户ID" align="center" prop="id" width="80" />
      <el-table-column label="用户名" align="center" prop="userName" :show-overflow-tooltip="true" />
      <el-table-column label="姓名" align="center" prop="nickName" :show-overflow-tooltip="true" />
      <el-table-column label="部门" align="center" prop="deptName" :show-overflow-tooltip="true" />
      <el-table-column label="手机号" align="center" prop="phonenumber" width="120" />
      <el-table-column label="邮箱" align="center" prop="email" :show-overflow-tooltip="true" />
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
      <el-table-column label="操作" align="center" width="260" class-name="small-padding fixed-width">
        <template #default="scope">
          <el-button link type="primary" icon="Edit" @click="handleUpdate(scope.row)">修改</el-button>
          <el-button link type="primary" icon="Delete" @click="handleDelete(scope.row)">删除</el-button>
          <el-button link type="primary" icon="Key" @click="handleResetPwd(scope.row)">重置密码</el-button>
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
      <el-form ref="userRef" :model="form" :rules="rules" label-width="80px">
        <el-row>
          <el-col :span="12">
            <el-form-item label="用户名称" prop="userName">
              <el-input v-model="form.userName" placeholder="请输入用户名称" :disabled="form.id != null" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="用户昵称" prop="nickName">
              <el-input v-model="form.nickName" placeholder="请输入用户昵称" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row v-if="form.id == null">
          <el-col :span="12">
            <el-form-item label="用户密码" prop="password">
              <el-input v-model="form.password" type="password" placeholder="请输入用户密码" show-password />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="确认密码" prop="confirmPassword">
              <el-input v-model="form.confirmPassword" type="password" placeholder="请再次输入用户密码" show-password />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="12">
            <el-form-item label="归属部门" prop="deptId">
              <el-tree-select
                v-model="form.deptId"
                :data="deptOptions"
                :props="{ label: 'deptName', value: 'id', children: 'children' }"
                default-expand-all
                check-strictly
                placeholder="请选择归属部门"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="手机号码" prop="phonenumber">
              <el-input v-model="form.phonenumber" placeholder="请输入手机号码" maxlength="11" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="12">
            <el-form-item label="邮箱" prop="email">
              <el-input v-model="form.email" placeholder="请输入邮箱" />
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
          <el-col :span="12">
            <el-form-item label="岗位">
              <el-select v-model="form.postIds" multiple placeholder="请选择岗位">
                <el-option v-for="item in postOptions" :key="item.id" :label="item.postName" :value="item.id" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="角色">
              <el-select v-model="form.roleIds" multiple placeholder="请选择角色">
                <el-option v-for="item in roleOptions" :key="item.id" :label="item.roleName" :value="item.id" />
              </el-select>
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

    <el-dialog title="重置密码" v-model="resetPwdOpen" width="400px" append-to-body>
      <el-form ref="resetPwdRef" :model="resetPwdForm" :rules="resetPwdRules" label-width="80px">
        <el-form-item label="用户名称">
          <el-input v-model="resetPwdForm.userName" disabled />
        </el-form-item>
        <el-form-item label="新密码" prop="password">
          <el-input v-model="resetPwdForm.password" type="password" placeholder="请输入新密码" show-password />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="submitResetPwd">确 定</el-button>
          <el-button @click="resetPwdOpen = false">取 消</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="User">
import { ref, reactive, onMounted } from 'vue'
import {
  listUser,
  getUser,
  addUser,
  updateUser,
  delUser,
  resetUserPwd,
  changeUserStatus,
  exportUser,
  listAllDept,
  listAllPost,
  listAllRole
} from '@/api/system/user'
import { parseTime, addDateRange, downloadExcel } from '@/utils/index'
import { useModal } from '@/plugins/modal'

const { msgSuccess, msgError, confirm } = useModal()

const queryFormRef = ref()
const userRef = ref()
const resetPwdRef = ref()

const loading = ref(true)
const userList = ref([])
const total = ref(0)
const open = ref(false)
const resetPwdOpen = ref(false)
const title = ref('')
const dateRange = ref([])
const ids = ref([])

const deptOptions = ref([])
const postOptions = ref([])
const roleOptions = ref([])

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  userName: null,
  phonenumber: null,
  status: null,
  beginTime: null,
  endTime: null
})

const form = reactive({
  id: null,
  userName: null,
  nickName: null,
  password: null,
  confirmPassword: null,
  deptId: null,
  phonenumber: null,
  email: null,
  status: 1,
  postIds: [],
  roleIds: [],
  remark: null
})

const resetPwdForm = reactive({
  id: null,
  userName: '',
  password: ''
})

const rules = {
  userName: [{ required: true, message: '用户名不能为空', trigger: 'blur' }],
  password: [{ required: true, message: '用户密码不能为空', trigger: 'blur' }],
  nickName: [{ required: true, message: '用户昵称不能为空', trigger: 'blur' }],
  phonenumber: [{ pattern: /^1[3|4|5|6|7|8|9][0-9]\d{8}$/, message: '请输入正确的手机号码', trigger: 'blur' }],
  confirmPassword: [
    {
      validator: (rule, value, callback) => {
        if (value !== form.password) {
          callback(new Error('两次输入密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

const resetPwdRules = {
  password: [{ required: true, message: '新密码不能为空', trigger: 'blur' }]
}

const getList = () => {
  loading.value = true
  const params = addDateRange({ ...queryParams }, dateRange.value)
  listUser(params).then(response => {
    userList.value = response.data?.records || []
    total.value = response.data?.total || 0
    loading.value = false
  }).catch(() => {
    loading.value = false
  })
}

const getDeptTree = () => {
  listAllDept().then(response => {
    deptOptions.value = response.data || []
  })
}

const getPostList = () => {
  listAllPost().then(response => {
    postOptions.value = response.data?.records || response.data || []
  })
}

const getRoleList = () => {
  listAllRole().then(response => {
    roleOptions.value = response.data?.records || response.data || []
  })
}

const reset = () => {
  form.id = null
  form.userName = null
  form.nickName = null
  form.password = null
  form.confirmPassword = null
  form.deptId = null
  form.phonenumber = null
  form.email = null
  form.status = 1
  form.postIds = []
  form.roleIds = []
  form.remark = null
  userRef.value?.resetFields?.()
}

const handleQuery = () => {
  queryParams.pageNum = 1
  getList()
}

const resetQuery = () => {
  dateRange.value = []
  queryParams.userName = null
  queryParams.phonenumber = null
  queryParams.status = null
  queryParams.beginTime = null
  queryParams.endTime = null
  queryFormRef.value?.resetFields?.()
  handleQuery()
}

const handleSelectionChange = (selection) => {
  ids.value = selection.map(item => item.id)
}

const handleAdd = () => {
  reset()
  open.value = true
  title.value = '添加用户'
}

const handleUpdate = (row) => {
  reset()
  getUser(row.id).then(response => {
    Object.assign(form, response.data || {})
    form.postIds = response.data?.postIds || []
    form.roleIds = response.data?.roleIds || []
    open.value = true
    title.value = '修改用户'
  })
}

const submitForm = () => {
  userRef.value?.validate(valid => {
    if (valid) {
      const submitData = { ...form }
      if (form.id != null) {
        updateUser(submitData).then(() => {
          msgSuccess('修改成功')
          open.value = false
          getList()
        })
      } else {
        addUser(submitData).then(() => {
          msgSuccess('新增成功')
          open.value = false
          getList()
        })
      }
    }
  })
}

const handleDelete = (row) => {
  const userIds = row.id || ids.value.join(',')
  confirm('是否确认删除用户编号为"' + userIds + '"的数据项？').then(() => {
    return delUser(userIds)
  }).then(() => {
    getList()
    msgSuccess('删除成功')
  }).catch(() => {})
}

const handleResetPwd = (row) => {
  resetPwdForm.id = row.id
  resetPwdForm.userName = row.userName || row.userName
  resetPwdForm.password = ''
  resetPwdOpen.value = true
}

const submitResetPwd = () => {
  resetPwdRef.value?.validate(valid => {
    if (valid) {
      resetUserPwd({ id: resetPwdForm.id, password: resetPwdForm.password }).then(() => {
        msgSuccess('修改成功')
        resetPwdOpen.value = false
      })
    }
  })
}

const handleExport = () => {
  const params = addDateRange({ ...queryParams }, dateRange.value)
  exportUser(params).then(res => {
    downloadExcel(res, '用户数据')
  })
}

onMounted(() => {
  getList()
  getDeptTree()
  getPostList()
  getRoleList()
})
</script>

<style lang="scss" scoped>
.mb8 {
  margin-bottom: 8px;
}
.app-container {
  padding: 20px;
}
</style>
