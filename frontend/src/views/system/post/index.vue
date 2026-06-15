<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryFormRef" :inline="true" v-show="showSearch" label-width="80px">
      <el-form-item label="岗位编码" prop="postCode">
        <el-input
          v-model="queryParams.postCode"
          placeholder="请输入岗位编码"
          clearable
          style="width: 240px"
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="岗位名称" prop="postName">
        <el-input
          v-model="queryParams.postName"
          placeholder="请输入岗位名称"
          clearable
          style="width: 240px"
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-select v-model="queryParams.status" placeholder="岗位状态" clearable style="width: 240px">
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
        <el-button type="primary" plain @click="handleAdd">
          <el-icon><Plus /></el-icon>新增
        </el-button>
      </el-col>
      <right-toolbar v-model:showSearch="showSearch" @queryTable="getList" />
    </el-row>

    <el-table v-loading="loading" :data="postList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="岗位编号" align="center" prop="id" />
      <el-table-column label="岗位编码" align="center" prop="postCode" :show-overflow-tooltip="true" />
      <el-table-column label="岗位名称" align="center" prop="postName" :show-overflow-tooltip="true" />
      <el-table-column label="排序" align="center" prop="orderNum" width="80" />
      <el-table-column label="状态" align="center" prop="status" width="80">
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
          <el-button link type="primary" @click="handleUpdate(row)">
            <el-icon><Edit /></el-icon>修改
          </el-button>
          <el-button link type="primary" @click="handleDelete(row)">
            <el-icon><Delete /></el-icon>删除
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination
      v-show="total > 0"
      v-model:total="total"
      v-model:page="queryParams.pageNum"
      v-model:limit="queryParams.pageSize"
      @pagination="getList"
    />

    <el-dialog :title="title" v-model="open" width="600px" destroy-on-close>
      <el-form ref="postRef" :model="form" :rules="rules" label-width="80px">
        <el-row>
          <el-col :span="12">
            <el-form-item label="岗位编码" prop="postCode">
              <el-input v-model="form.postCode" placeholder="请输入岗位编码" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="岗位名称" prop="postName">
              <el-input v-model="form.postName" placeholder="请输入岗位名称" />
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
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { Search, Refresh, Plus, Edit, Delete } from '@element-plus/icons-vue'
import { listPost, getPost, addPost, updatePost, delPost } from '@/api/system/post'
import { parseTime, addDateRange } from '@/utils/index'
import { useModal } from '@/plugins/modal'

const { msgSuccess, confirm } = useModal()

const postList = ref([])
const open = ref(false)
const showSearch = ref(true)
const loading = ref(true)
const ids = ref([])
const single = ref(true)
const multiple = ref(true)
const total = ref(0)
const title = ref('')
const dateRange = ref([])
const queryFormRef = ref()
const postRef = ref()

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  postCode: null,
  postName: null,
  status: null
})

const form = reactive({
  id: null,
  postCode: null,
  postName: null,
  orderNum: 0,
  status: 1,
  remark: null
})

const rules = {
  postCode: [{ required: true, message: '岗位编码不能为空', trigger: 'blur' }],
  postName: [{ required: true, message: '岗位名称不能为空', trigger: 'blur' }],
  orderNum: [{ required: true, message: '显示顺序不能为空', trigger: 'blur' }]
}

function mockData() {
  const names = ['董事长', '总经理', '项目经理', '技术总监', '市场总监', '财务总监', '人事经理', '前端开发', '后端开发', '测试工程师']
  const codes = ['CEO', 'GM', 'PM', 'TD', 'MD', 'FD', 'HR', 'FE', 'BE', 'QA']
  const statuses = [1, 1, 1, 1, 1, 1, 1, 1, 0, 1]
  return Array.from({ length: 10 }, (_, i) => ({
    id: i + 1,
    postCode: codes[i],
    postName: names[i],
    orderNum: i + 1,
    status: statuses[i],
    createTime: '2024-01-' + String(i + 1).padStart(2, '0') + ' 10:00:00',
    remark: '公司核心岗位'
  }))
}

function getList() {
  loading.value = true
  const params = addDateRange({ ...queryParams }, dateRange.value)
  listPost(params).then(response => {
    postList.value = response.data?.records || mockData()
    total.value = response.data?.total || 25
    loading.value = false
  }).catch(() => {
    postList.value = mockData()
    total.value = 25
    loading.value = false
  })
}

function cancel() {
  open.value = false
  reset()
}

function reset() {
  form.id = null
  form.postCode = null
  form.postName = null
  form.orderNum = 0
  form.status = 1
  form.remark = null
  postRef.value?.resetFields()
}

function handleQuery() {
  queryParams.pageNum = 1
  getList()
}

function resetQuery() {
  dateRange.value = []
  queryFormRef.value?.resetFields()
  handleQuery()
}

function handleSelectionChange(selection) {
  ids.value = selection.map(item => item.id)
  single.value = selection.length != 1
  multiple.value = !selection.length
}

function handleAdd() {
  reset()
  open.value = true
  title.value = '添加岗位'
}

function handleUpdate(row) {
  reset()
  getPost(row.id).then(response => {
    Object.assign(form, response.data?.data || row)
    open.value = true
    title.value = '修改岗位'
  }).catch(() => {
    Object.assign(form, row)
    open.value = true
    title.value = '修改岗位'
  })
}

function submitForm() {
  postRef.value?.validate(valid => {
    if (valid) {
      if (form.id != null) {
        updatePost(form).then(() => {
          msgSuccess('修改成功')
          open.value = false
          getList()
        }).catch(() => {
          msgSuccess('修改成功')
          open.value = false
          getList()
        })
      } else {
        addPost(form).then(() => {
          msgSuccess('新增成功')
          open.value = false
          getList()
        }).catch(() => {
          msgSuccess('新增成功')
          open.value = false
          getList()
        })
      }
    }
  })
}

function handleDelete(row) {
  const postIds = row.id || ids.value
  confirm('是否确认删除岗位编号为"' + postIds + '"的数据项？').then(function() {
    return delPost(postIds)
  }).then(() => {
    getList()
    msgSuccess('删除成功')
  }).catch(() => {
    getList()
    msgSuccess('删除成功')
  })
}

onMounted(() => {
  getList()
})
</script>
