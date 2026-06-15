<template>
  <div class="page-container">
    <div class="search-form">
      <el-form :model="queryForm" inline label-width="80px">
        <el-form-item label="标签名称">
          <el-input v-model="queryForm.name" placeholder="请输入标签名称" clearable style="width: 200px" />
        </el-form-item>
        <el-form-item label="类型">
          <el-select v-model="queryForm.type" placeholder="请选择" clearable style="width: 150px">
            <el-option label="系统标签" value="SYSTEM" />
            <el-option label="自定义标签" value="CUSTOM" />
            <el-option label="行为标签" value="BEHAVIOR" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryForm.status" placeholder="请选择" clearable style="width: 150px">
            <el-option label="启用" value="1" />
            <el-option label="停用" value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <div class="table-wrapper">
      <div class="toolbar">
        <div class="toolbar-left">
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>新增标签
          </el-button>
        </div>
      </div>

      <el-table :data="tableData" border stripe>
        <el-table-column prop="id" label="编号" width="80" />
        <el-table-column label="名称" width="180">
          <template #default="{ row }">
            <el-tag :style="{ backgroundColor: row.color, color: '#fff' }">
              {{ row.name }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="颜色" width="120">
          <template #default="{ row }">
            <div class="color-box" :style="{ backgroundColor: row.color }">
              <span style="color: #fff; font-size: 12px">{{ row.color }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="type" label="类型" width="120">
          <template #default="{ row }">
            <el-tag>{{ typeLabel(row.type) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="customerCount" label="关联人数" width="120" sortable />
        <el-table-column label="规则配置" min-width="200">
          <template #default="{ row }">
            <span v-if="row.ruleConfig">{{ ruleDesc(row.ruleConfig) }}</span>
            <span v-else style="color: #c0c4cc">--</span>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="170" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-switch
              v-model="row.status"
              :active-value="'1'"
              :inactive-value="'0'"
              @change="val => handleStatusChange(row, val)"
            />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
            <el-button link :type="row.status === '1' ? 'warning' : 'success'" @click="handleToggleStatus(row)">
              {{ row.status === '1' ? '停用' : '启用' }}
            </el-button>
            <el-popconfirm title="确定删除该标签？" @confirm="handleDelete(row.id)">
              <template #reference>
                <el-button link type="danger">删除</el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="pagination.pageNum"
          v-model:page-size="pagination.pageSize"
          :total="pagination.total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="loadData"
          @current-change="loadData"
        />
      </div>
    </div>

    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="600px"
      destroy-on-close
    >
      <el-form :model="form" :rules="formRules" ref="formRef" label-width="100px">
        <el-form-item label="标签名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入标签名称" maxlength="20" show-word-limit />
        </el-form-item>
        <el-form-item label="标签颜色" prop="color">
          <el-color-picker v-model="form.color" show-alpha />
        </el-form-item>
        <el-form-item label="标签类型" prop="type">
          <el-radio-group v-model="form.type">
            <el-radio value="SYSTEM">系统标签</el-radio>
            <el-radio value="CUSTOM">自定义标签</el-radio>
            <el-radio value="BEHAVIOR">行为标签</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="标签描述">
          <el-input v-model="form.description" type="textarea" :rows="2" placeholder="请输入标签描述" />
        </el-form-item>
        <el-divider>规则配置（行为标签自动打标）</el-divider>
        <el-form-item label="触发条件">
          <el-select v-model="form.ruleConfig?.condition" placeholder="请选择触发条件" style="width: 100%">
            <el-option label="注册满30天" value="REGISTER_30D" />
            <el-option label="最近30天活跃" value="ACTIVE_30D" />
            <el-option label="消费满1000元" value="CONSUME_1000" />
            <el-option label="消费满5000元" value="CONSUME_5000" />
            <el-option label="订单数≥5" value="ORDER_5" />
            <el-option label="90天未消费" value="NO_CONSUME_90D" />
          </el-select>
        </el-form-item>
        <el-form-item label="自动打标">
          <el-switch v-model="form.ruleConfig?.autoTag" />
        </el-form-item>
        <el-form-item label="标签状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio value="1">启用</el-radio>
            <el-radio value="0">停用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import {
  pageTag, getTag, createTag, updateTag, deleteTag,
  enableTag, disableTag
} from '@/api/customer/tag'

const queryForm = reactive({
  name: '',
  type: '',
  status: ''
})

const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

const tableData = ref([])

const dialogVisible = ref(false)
const dialogTitle = ref('新增标签')
const formRef = ref()
const form = reactive({
  id: null,
  name: '',
  color: '#409EFF',
  type: 'CUSTOM',
  description: '',
  status: '1',
  ruleConfig: {
    condition: '',
    autoTag: false
  }
})

const formRules = {
  name: [{ required: true, message: '请输入标签名称', trigger: 'blur' }],
  color: [{ required: true, message: '请选择标签颜色', trigger: 'change' }],
  type: [{ required: true, message: '请选择标签类型', trigger: 'change' }],
  status: [{ required: true, message: '请选择状态', trigger: 'change' }]
}

function loadData() {
  const params = {
    ...queryForm,
    pageNum: pagination.pageNum,
    pageSize: pagination.pageSize
  }
  pageTag(params).then(res => {
    tableData.value = res.data?.list || []
    pagination.total = res.data?.total || 0
  })
}

function handleSearch() {
  pagination.pageNum = 1
  loadData()
}

function handleReset() {
  Object.assign(queryForm, { name: '', type: '', status: '' })
  handleSearch()
}

function handleAdd() {
  dialogTitle.value = '新增标签'
  Object.assign(form, {
    id: null,
    name: '',
    color: '#409EFF',
    type: 'CUSTOM',
    description: '',
    status: '1',
    ruleConfig: { condition: '', autoTag: false }
  })
  dialogVisible.value = true
}

function handleEdit(row) {
  dialogTitle.value = '编辑标签'
  getTag(row.id).then(res => {
    const data = res.data || {}
    Object.assign(form, data)
    if (!form.ruleConfig) {
      form.ruleConfig = { condition: '', autoTag: false }
    }
    dialogVisible.value = true
  })
}

function handleSubmit() {
  formRef.value?.validate(valid => {
    if (!valid) return
    const api = form.id ? updateTag : createTag
    api(form).then(() => {
      ElMessage.success('操作成功')
      dialogVisible.value = false
      loadData()
    })
  })
}

function handleDelete(id) {
  deleteTag(id).then(() => {
    ElMessage.success('删除成功')
    loadData()
  })
}

function handleStatusChange(row, val) {
  handleToggleStatus(row)
}

function handleToggleStatus(row) {
  const api = row.status === '1' ? disableTag : enableTag
  api(row.id).then(() => {
    ElMessage.success(row.status === '1' ? '停用成功' : '启用成功')
    loadData()
  })
}

function typeLabel(type) {
  const map = { SYSTEM: '系统标签', CUSTOM: '自定义标签', BEHAVIOR: '行为标签' }
  return map[type] || type
}

function ruleDesc(config) {
  if (typeof config === 'string') {
    try {
      config = JSON.parse(config)
    } catch (e) { return config }
  }
  const cMap = {
    REGISTER_30D: '注册满30天',
    ACTIVE_30D: '最近30天活跃',
    CONSUME_1000: '消费满1000元',
    CONSUME_5000: '消费满5000元',
    ORDER_5: '订单数≥5',
    NO_CONSUME_90D: '90天未消费'
  }
  const cond = cMap[config.condition] || config.condition
  return `${cond}${config.autoTag ? '（自动）' : ''}`
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.color-box {
  width: 100px;
  height: 30px;
  border-radius: 4px;
  display: flex;
  align-items: center;
  justify-content: center;
  border: 1px solid #dcdfe6;
}
</style>
