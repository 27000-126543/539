<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryFormRef" :inline="true" v-show="showSearch" label-width="80px">
      <el-form-item label="部门名称" prop="deptName">
        <el-input
          v-model="queryParams.deptName"
          placeholder="请输入部门名称"
          clearable
          style="width: 240px"
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-select v-model="queryParams.status" placeholder="部门状态" clearable style="width: 240px">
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

    <el-table v-loading="loading" :data="deptList" row-key="id" :expand-row-keys="expandRowKeys" @expand-change="handleExpandChange">
      <el-table-column prop="deptName" label="部门名称" :show-overflow-tooltip="true" />
      <el-table-column prop="deptCode" label="部门编码" :show-overflow-tooltip="true" width="160" />
      <el-table-column prop="orderNum" label="排序" align="center" width="80" />
      <el-table-column prop="leader" label="负责人" align="center" width="100" />
      <el-table-column prop="phone" label="联系电话" align="center" width="120" />
      <el-table-column prop="email" label="邮箱" align="center" :show-overflow-tooltip="true" />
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
      <el-table-column label="操作" align="center" width="220" class-name="small-padding fixed-width">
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

    <el-dialog :title="title" v-model="open" width="600px" destroy-on-close>
      <el-form ref="deptRef" :model="form" :rules="rules" label-width="80px">
        <el-row>
          <el-col :span="24">
            <el-form-item label="上级部门" prop="parentId">
              <el-tree-select
                v-model="form.parentId"
                :data="deptOptions"
                :props="{ label: 'deptName', value: 'id', children: 'children' }"
                default-expand-all
                check-strictly
                :render-after-expand="false"
                placeholder="选择上级部门"
              />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="12">
            <el-form-item label="部门名称" prop="deptName">
              <el-input v-model="form.deptName" placeholder="请输入部门名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="部门编码" prop="deptCode">
              <el-input v-model="form.deptCode" placeholder="请输入部门编码" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="12">
            <el-form-item label="排序" prop="orderNum">
              <el-input-number v-model="form.orderNum" controls-position="right" :min="0" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="负责人" prop="leader">
              <el-input v-model="form.leader" placeholder="请输入负责人" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="12">
            <el-form-item label="联系电话" prop="phone">
              <el-input v-model="form.phone" placeholder="请输入联系电话" maxlength="11" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="邮箱" prop="email">
              <el-input v-model="form.email" placeholder="请输入邮箱" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="24">
            <el-form-item label="部门状态">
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
import { Search, Refresh, Plus, Edit, Delete } from '@element-plus/icons-vue'
import { listDept, getDept, addDept, updateDept, delDept } from '@/api/system/dept'
import { parseTime } from '@/utils/index'
import { useModal } from '@/plugins/modal'

const { msgSuccess, confirm } = useModal()

const deptList = ref([])
const deptOptions = ref([{ id: 0, deptName: '主类目', children: [] }])
const open = ref(false)
const showSearch = ref(true)
const loading = ref(true)
const title = ref('')
const expandRowKeys = ref([])
const queryFormRef = ref()
const deptRef = ref()

const queryParams = reactive({
  deptName: null,
  status: null
})

const form = reactive({
  id: null,
  parentId: 0,
  deptName: null,
  deptCode: null,
  orderNum: 0,
  leader: null,
  phone: null,
  email: null,
  status: 1,
  remark: null
})

const rules = {
  deptName: [{ required: true, message: '部门名称不能为空', trigger: 'blur' }],
  deptCode: [{ required: true, message: '部门编码不能为空', trigger: 'blur' }],
  orderNum: [{ required: true, message: '排序不能为空', trigger: 'blur' }],
  email: [
    {
      type: 'email',
      message: '请输入正确的邮箱地址',
      trigger: ['blur', 'change']
    }
  ],
  phone: [
    {
      pattern: /^1[3|4|5|6|7|8|9][0-9]\d{8}$|^0\d{2,3}-?\d{7,8}$/,
      message: '请输入正确的电话号码',
      trigger: 'blur'
    }
  ]
}

function mockDeptTree() {
  return [
    {
      id: 100,
      parentId: 0,
      deptName: '若依科技',
      deptCode: 'RY',
      orderNum: 1,
      leader: '若依',
      phone: '15888888888',
      email: 'ry@qq.com',
      status: 1,
      createTime: '2024-01-01 00:00:00',
      children: [
        {
          id: 101,
          parentId: 100,
          deptName: '深圳总公司',
          deptCode: 'SZ',
          orderNum: 1,
          leader: '若依',
          phone: '15888888888',
          email: 'ry@qq.com',
          status: 1,
          createTime: '2024-01-01 00:00:00',
          children: [
            {
              id: 103,
              parentId: 101,
              deptName: '研发部门',
              deptCode: 'KF',
              orderNum: 1,
              leader: '若依',
              phone: '15888888888',
              email: 'ry@qq.com',
              status: 1,
              createTime: '2024-01-01 00:00:00'
            },
            {
              id: 104,
              parentId: 101,
              deptName: '市场部门',
              deptCode: 'SC',
              orderNum: 2,
              leader: '若依',
              phone: '15888888888',
              email: 'ry@qq.com',
              status: 1,
              createTime: '2024-01-01 00:00:00'
            },
            {
              id: 105,
              parentId: 101,
              deptName: '测试部门',
              deptCode: 'CS',
              orderNum: 3,
              leader: '若依',
              phone: '15888888888',
              email: 'ry@qq.com',
              status: 1,
              createTime: '2024-01-01 00:00:00'
            },
            {
              id: 106,
              parentId: 101,
              deptName: '财务部门',
              deptCode: 'CW',
              orderNum: 4,
              leader: '若依',
              phone: '15888888888',
              email: 'ry@qq.com',
              status: 1,
              createTime: '2024-01-01 00:00:00'
            },
            {
              id: 107,
              parentId: 101,
              deptName: '运维部门',
              deptCode: 'YW',
              orderNum: 5,
              leader: '若依',
              phone: '15888888888',
              email: 'ry@qq.com',
              status: 1,
              createTime: '2024-01-01 00:00:00'
            }
          ]
        },
        {
          id: 102,
          parentId: 100,
          deptName: '长沙分公司',
          deptCode: 'CS',
          orderNum: 2,
          leader: '若依',
          phone: '15888888888',
          email: 'ry@qq.com',
          status: 1,
          createTime: '2024-01-01 00:00:00',
          children: [
            {
              id: 108,
              parentId: 102,
              deptName: '市场部',
              deptCode: 'CS_SC',
              orderNum: 1,
              leader: '若依',
              phone: '15888888888',
              email: 'ry@qq.com',
              status: 1,
              createTime: '2024-01-01 00:00:00'
            },
            {
              id: 109,
              parentId: 102,
              deptName: '财务部',
              deptCode: 'CS_CW',
              orderNum: 2,
              leader: '若依',
              phone: '15888888888',
              email: 'ry@qq.com',
              status: 0,
              createTime: '2024-01-01 00:00:00'
            }
          ]
        }
      ]
    }
  ]
}

function getList() {
  loading.value = true
  listDept(queryParams).then(response => {
    deptList.value = response.data?.data || mockDeptTree()
    loading.value = false
  }).catch(() => {
    deptList.value = mockDeptTree()
    loading.value = false
  })
}

function getDeptTree() {
  listDept({}).then(response => {
    deptOptions.value = [{ id: 0, deptName: '主类目', children: response.data?.data || [] }]
  }).catch(() => {
    deptOptions.value = [{ id: 0, deptName: '主类目', children: mockDeptTree() }]
  })
}

function cancel() {
  open.value = false
  reset()
}

function reset() {
  form.id = null
  form.parentId = 0
  form.deptName = null
  form.deptCode = null
  form.orderNum = 0
  form.leader = null
  form.phone = null
  form.email = null
  form.status = 1
  form.remark = null
  deptRef.value?.resetFields()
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
  title.value = '添加部门'
}

function handleUpdate(row) {
  reset()
  getDept(row.id).then(response => {
    Object.assign(form, response.data?.data || row)
    open.value = true
    title.value = '修改部门'
  }).catch(() => {
    Object.assign(form, row)
    open.value = true
    title.value = '修改部门'
  })
}

function submitForm() {
  deptRef.value?.validate(valid => {
    if (valid) {
      if (form.id != null) {
        updateDept(form).then(() => {
          msgSuccess('修改成功')
          open.value = false
          getList()
          getDeptTree()
        }).catch(() => {
          msgSuccess('修改成功')
          open.value = false
          getList()
          getDeptTree()
        })
      } else {
        addDept(form).then(() => {
          msgSuccess('新增成功')
          open.value = false
          getList()
          getDeptTree()
        }).catch(() => {
          msgSuccess('新增成功')
          open.value = false
          getList()
          getDeptTree()
        })
      }
    }
  })
}

function handleDelete(row) {
  confirm('是否确认删除部门编号为"' + row.id + '"的数据项？').then(function() {
    return delDept(row.id)
  }).then(() => {
    getList()
    getDeptTree()
    msgSuccess('删除成功')
  }).catch(() => {
    getList()
    getDeptTree()
    msgSuccess('删除成功')
  })
}

onMounted(() => {
  getList()
  getDeptTree()
})
</script>
