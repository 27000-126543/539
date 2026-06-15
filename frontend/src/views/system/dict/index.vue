<template>
  <div class="app-container">
    <el-tabs v-model="activeTab">
      <el-tab-pane label="字典类型" name="type">
        <el-form :model="queryParamsType" ref="queryFormTypeRef" :inline="true" label-width="80px">
          <el-form-item label="字典名称" prop="dictName">
            <el-input v-model="queryParamsType.dictName" placeholder="请输入字典名称" clearable style="width: 200px" @keyup.enter="handleTypeQuery" />
          </el-form-item>
          <el-form-item label="字典类型" prop="dictType">
            <el-input v-model="queryParamsType.dictType" placeholder="请输入字典类型" clearable style="width: 200px" @keyup.enter="handleTypeQuery" />
          </el-form-item>
          <el-form-item label="状态" prop="status">
            <el-select v-model="queryParamsType.status" placeholder="状态" clearable style="width: 200px">
              <el-option label="正常" :value="1" />
              <el-option label="停用" :value="0" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" icon="Search" @click="handleTypeQuery">搜索</el-button>
            <el-button icon="Refresh" @click="resetTypeQuery">重置</el-button>
          </el-form-item>
        </el-form>

        <el-row :gutter="10" class="mb8">
          <el-col :span="1.5">
            <el-button type="primary" plain icon="Plus" @click="handleTypeAdd">新增</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="success" plain icon="Refresh" @click="handleRefreshCache">刷新缓存</el-button>
          </el-col>
        </el-row>

        <el-table v-loading="typeLoading" :data="typeList" @selection-change="handleTypeSelectionChange">
          <el-table-column type="selection" width="55" align="center" />
          <el-table-column label="字典编号" align="center" prop="id" width="80" />
          <el-table-column label="字典名称" align="center" prop="dictName" :show-overflow-tooltip="true" />
          <el-table-column label="字典类型" align="center" prop="dictType" :show-overflow-tooltip="true" @click="goDictData" />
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
          <el-table-column label="操作" align="center" width="180">
            <template #default="scope">
              <el-button link type="primary" icon="Edit" @click="handleTypeUpdate(scope.row)">修改</el-button>
              <el-button link type="primary" icon="Delete" @click="handleTypeDelete(scope.row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>

        <Pagination
          v-show="typeTotal > 0"
          v-model:total="typeTotal"
          v-model:page="queryParamsType.pageNum"
          v-model:limit="queryParamsType.pageSize"
          @pagination="getTypeList"
        />
      </el-tab-pane>

      <el-tab-pane label="字典数据" name="data" :disabled="!currentDictType">
        <div v-if="currentDictType" style="margin-bottom: 10px">
          <el-tag type="info">当前字典类型：{{ currentDictType.dictName }} ({{ currentDictType.dictType }})</el-tag>
        </div>
        <el-form :model="queryParamsData" ref="queryFormDataRef" :inline="true" label-width="80px">
          <el-form-item label="字典标签" prop="dictLabel">
            <el-input v-model="queryParamsData.dictLabel" placeholder="请输入字典标签" clearable style="width: 200px" @keyup.enter="handleDataQuery" />
          </el-form-item>
          <el-form-item label="状态" prop="status">
            <el-select v-model="queryParamsData.status" placeholder="状态" clearable style="width: 200px">
              <el-option label="正常" :value="1" />
              <el-option label="停用" :value="0" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" icon="Search" @click="handleDataQuery">搜索</el-button>
            <el-button icon="Refresh" @click="resetDataQuery">重置</el-button>
          </el-form-item>
        </el-form>

        <el-row :gutter="10" class="mb8">
          <el-col :span="1.5">
            <el-button type="primary" plain icon="Plus" @click="handleDataAdd">新增</el-button>
          </el-col>
        </el-row>

        <el-table v-loading="dataLoading" :data="dataList">
          <el-table-column label="字典编码" align="center" prop="id" width="80" />
          <el-table-column label="字典标签" align="center" prop="dictLabel" :show-overflow-tooltip="true" />
          <el-table-column label="字典键值" align="center" prop="dictValue" :show-overflow-tooltip="true" />
          <el-table-column label="显示排序" align="center" prop="dictSort" width="80" />
          <el-table-column label="样式属性" align="center" prop="cssClass" width="120" />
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
          <el-table-column label="操作" align="center" width="180">
            <template #default="scope">
              <el-button link type="primary" icon="Edit" @click="handleDataUpdate(scope.row)">修改</el-button>
              <el-button link type="primary" icon="Delete" @click="handleDataDelete(scope.row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>

        <Pagination
          v-show="dataTotal > 0"
          v-model:total="dataTotal"
          v-model:page="queryParamsData.pageNum"
          v-model:limit="queryParamsData.pageSize"
          @pagination="getDataList"
        />
      </el-tab-pane>
    </el-tabs>

    <el-dialog :title="typeTitle" v-model="typeOpen" width="600px" append-to-body>
      <el-form ref="typeRef" :model="typeForm" :rules="typeRules" label-width="100px">
        <el-row>
          <el-col :span="12">
            <el-form-item label="字典名称" prop="dictName">
              <el-input v-model="typeForm.dictName" placeholder="请输入字典名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="字典类型" prop="dictType">
              <el-input v-model="typeForm.dictType" placeholder="请输入字典类型" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="12">
            <el-form-item label="状态">
              <el-radio-group v-model="typeForm.status">
                <el-radio :label="1">正常</el-radio>
                <el-radio :label="0">停用</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="24">
            <el-form-item label="备注">
              <el-input v-model="typeForm.remark" type="textarea" placeholder="请输入内容" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="submitTypeForm">确 定</el-button>
          <el-button @click="typeOpen = false">取 消</el-button>
        </div>
      </template>
    </el-dialog>

    <el-dialog :title="dataTitle" v-model="dataOpen" width="600px" append-to-body>
      <el-form ref="dataRef" :model="dataForm" :rules="dataRules" label-width="100px">
        <el-row>
          <el-col :span="12">
            <el-form-item label="字典标签" prop="dictLabel">
              <el-input v-model="dataForm.dictLabel" placeholder="请输入字典标签" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="字典键值" prop="dictValue">
              <el-input v-model="dataForm.dictValue" placeholder="请输入字典键值" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="12">
            <el-form-item label="显示排序" prop="dictSort">
              <el-input-number v-model="dataForm.dictSort" controls-position="right" :min="0" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="状态">
              <el-radio-group v-model="dataForm.status">
                <el-radio :label="1">正常</el-radio>
                <el-radio :label="0">停用</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="12">
            <el-form-item label="样式属性">
              <el-input v-model="dataForm.cssClass" placeholder="请输入样式属性" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="表格回显样式">
              <el-input v-model="dataForm.listClass" placeholder="请输入回显样式" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="24">
            <el-form-item label="备注">
              <el-input v-model="dataForm.remark" type="textarea" placeholder="请输入内容" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="submitDataForm">确 定</el-button>
          <el-button @click="dataOpen = false">取 消</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="Dict">
import { ref, reactive, onMounted } from 'vue'
import {
  listDictType, getDictType, addDictType, updateDictType, delDictType, refreshCache,
  listDictData, getDictData, addDictData, updateDictData, delDictData
} from '@/api/system/dict'
import { parseTime, addDateRange } from '@/utils/index'
import { useModal } from '@/plugins/modal'

const { msgSuccess, confirm } = useModal()

const activeTab = ref('type')
const currentDictType = ref(null)

const queryFormTypeRef = ref()
const typeRef = ref()
const queryFormDataRef = ref()
const dataRef = ref()

const typeLoading = ref(true)
const typeList = ref([])
const typeTotal = ref(0)
const typeOpen = ref(false)
const typeTitle = ref('')
const typeIds = ref([])

const dataLoading = ref(true)
const dataList = ref([])
const dataTotal = ref(0)
const dataOpen = ref(false)
const dataTitle = ref('')

const queryParamsType = reactive({
  pageNum: 1,
  pageSize: 10,
  dictName: null,
  dictType: null,
  status: null
})

const queryParamsData = reactive({
  pageNum: 1,
  pageSize: 10,
  dictLabel: null,
  dictType: null,
  status: null
})

const typeForm = reactive({
  id: null,
  dictName: null,
  dictType: null,
  status: 1,
  remark: null
})

const dataForm = reactive({
  id: null,
  dictSort: 0,
  dictLabel: null,
  dictValue: null,
  dictType: null,
  cssClass: null,
  listClass: null,
  status: 1,
  remark: null
})

const typeRules = {
  dictName: [{ required: true, message: '字典名称不能为空', trigger: 'blur' }],
  dictType: [{ required: true, message: '字典类型不能为空', trigger: 'blur' }]
}

const dataRules = {
  dictLabel: [{ required: true, message: '字典标签不能为空', trigger: 'blur' }],
  dictValue: [{ required: true, message: '字典键值不能为空', trigger: 'blur' }],
  dictSort: [{ required: true, message: '显示顺序不能为空', trigger: 'blur' }]
}

const getTypeList = () => {
  typeLoading.value = true
  listDictType(queryParamsType).then(response => {
    typeList.value = response.data?.records || []
    typeTotal.value = response.data?.total || 0
    typeLoading.value = false
  }).catch(() => {
    typeLoading.value = false
  })
}

const getDataList = () => {
  if (!currentDictType.value) return
  dataLoading.value = true
  queryParamsData.dictType = currentDictType.value.dictType
  listDictData(queryParamsData).then(response => {
    dataList.value = response.data?.records || []
    dataTotal.value = response.data?.total || 0
    dataLoading.value = false
  }).catch(() => {
    dataLoading.value = false
  })
}

const goDictData = (row) => {
  currentDictType.value = row
  activeTab.value = 'data'
  getDataList()
}

const handleTypeQuery = () => {
  queryParamsType.pageNum = 1
  getTypeList()
}

const resetTypeQuery = () => {
  queryParamsType.dictName = null
  queryParamsType.dictType = null
  queryParamsType.status = null
  queryFormTypeRef.value?.resetFields?.()
  handleTypeQuery()
}

const handleDataQuery = () => {
  queryParamsData.pageNum = 1
  getDataList()
}

const resetDataQuery = () => {
  queryParamsData.dictLabel = null
  queryParamsData.status = null
  queryFormDataRef.value?.resetFields?.()
  handleDataQuery()
}

const handleTypeSelectionChange = (selection) => {
  typeIds.value = selection.map(item => item.id)
}

const resetTypeForm = () => {
  typeForm.id = null
  typeForm.dictName = null
  typeForm.dictType = null
  typeForm.status = 1
  typeForm.remark = null
  typeRef.value?.resetFields?.()
}

const resetDataForm = () => {
  dataForm.id = null
  dataForm.dictSort = 0
  dataForm.dictLabel = null
  dataForm.dictValue = null
  dataForm.dictType = currentDictType.value?.dictType || null
  dataForm.cssClass = null
  dataForm.listClass = null
  dataForm.status = 1
  dataForm.remark = null
  dataRef.value?.resetFields?.()
}

const handleTypeAdd = () => {
  resetTypeForm()
  typeOpen.value = true
  typeTitle.value = '新增字典类型'
}

const handleTypeUpdate = (row) => {
  resetTypeForm()
  getDictType(row.id).then(response => {
    Object.assign(typeForm, response.data || {})
    typeOpen.value = true
    typeTitle.value = '修改字典类型'
  })
}

const submitTypeForm = () => {
  typeRef.value?.validate(valid => {
    if (valid) {
      if (typeForm.id != null) {
        updateDictType(typeForm).then(() => {
          msgSuccess('修改成功')
          typeOpen.value = false
          getTypeList()
        })
      } else {
        addDictType(typeForm).then(() => {
          msgSuccess('新增成功')
          typeOpen.value = false
          getTypeList()
        })
      }
    }
  })
}

const handleTypeDelete = (row) => {
  const ids = row.id || typeIds.value.join(',')
  confirm('是否确认删除字典类型编号为"' + ids + '"的数据项？').then(() => {
    return delDictType(ids)
  }).then(() => {
    getTypeList()
    msgSuccess('删除成功')
  }).catch(() => {})
}

const handleRefreshCache = () => {
  refreshCache().then(() => {
    msgSuccess('刷新成功')
  })
}

const handleDataAdd = () => {
  resetDataForm()
  dataOpen.value = true
  dataTitle.value = '新增字典数据'
}

const handleDataUpdate = (row) => {
  resetDataForm()
  getDictData(row.id).then(response => {
    Object.assign(dataForm, response.data || {})
    dataOpen.value = true
    dataTitle.value = '修改字典数据'
  })
}

const submitDataForm = () => {
  dataRef.value?.validate(valid => {
    if (valid) {
      if (dataForm.id != null) {
        updateDictData(dataForm).then(() => {
          msgSuccess('修改成功')
          dataOpen.value = false
          getDataList()
        })
      } else {
        addDictData(dataForm).then(() => {
          msgSuccess('新增成功')
          dataOpen.value = false
          getDataList()
        })
      }
    }
  })
}

const handleDataDelete = (row) => {
  confirm('是否确认删除字典数据编号为"' + row.id + '"的数据项？').then(() => {
    return delDictData(row.id)
  }).then(() => {
    getDataList()
    msgSuccess('删除成功')
  }).catch(() => {})
}

onMounted(() => {
  getTypeList()
})
</script>

<style lang="scss" scoped>
.mb8 { margin-bottom: 8px; }
.app-container { padding: 20px; }
</style>
