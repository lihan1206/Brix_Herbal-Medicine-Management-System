<template>
  <div class="app-container">
    <el-card class="module-gap">
      <el-space size="12" wrap>
        <el-input
          v-model="queryParams.name"
          placeholder="药材名称"
          style="width: 200px;"
          @keyup.enter="handleQuery"
        />
        <el-select
          v-model="queryParams.status"
          placeholder="状态"
          clearable
          style="width: 120px;"
        >
          <el-option label="停用" :value="0" />
          <el-option label="启用" :value="1" />
        </el-select>
        <el-button type="primary" icon="Search" @click="handleQuery" :loading="searchLoading">
          <span v-if="!searchLoading">搜索</span>
          <span v-else>搜索中...</span>
        </el-button>
        <el-button type="success" icon="Plus" @click="handleCreate" :disabled="isUnapprovedMerchant">
          新增药材
        </el-button>
      </el-space>
    </el-card>

    <el-card class="module-gap">
      <el-table
        v-loading="loading"
        :data="list"
        border
        :fit="false"
        highlight-current-row
        class="table-comfy"
        style="width: 100%;"
      >
      <el-table-column label="编号" prop="id" class-name="col-right" width="60" sortable />
      <el-table-column label="编码" prop="code" width="120" />
      <el-table-column label="名称" prop="name" width="180" sortable />
      <el-table-column label="规格" prop="spec" width="120" />
      <el-table-column label="产地" prop="origin" width="140" sortable />
      <el-table-column label="单位" prop="unit" width="100" />
      <el-table-column label="参考价格" prop="price" class-name="col-right" width="120" sortable>
        <template #default="{ row }">
          ¥{{ row.price }}
        </template>
      </el-table-column>
      <el-table-column label="状态" width="100" sortable>
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'danger'" class="status-tag">
            <el-icon v-if="row.status === 1"><Check /></el-icon>
            <el-icon v-else><Delete /></el-icon>
            {{ row.status === 1 ? '启用' : '停用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" width="200" fixed="right">
        <template #default="{ row }">
          <div class="op-cell">
            <el-button size="small" type="primary" icon="Edit" @click="handleUpdate(row)">
              编辑
            </el-button>
            <el-button size="small" type="danger" icon="Delete" @click="handleDelete(row)" :loading="deleteLoadingId === row.id">
              删除
            </el-button>
          </div>
        </template>
      </el-table-column>
      </el-table>
    </el-card>

    <el-card>
      <div style="display:flex; justify-content:space-between; align-items:center;">
        <span class="text-muted">共 {{ total }} 条</span>
        <el-pagination
          background
          layout="total, sizes, prev, pager, next"
          :total="total"
          :page-sizes="[10, 20, 50]"
          :page-size="pageSize"
          :current-page="pageNum"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <!-- 新增/修改药材对话框 -->
    <el-dialog :title="textMap[dialogStatus]" v-model="dialogFormVisible" width="560px" :show-close="false" :close-on-click-modal="true" :close-on-press-escape="true">
      <el-form
        ref="dataForm"
        :rules="rules"
        :model="temp"
        label-position="left"
        label-width="100px"
        class="form-vertical"
      >
        <el-form-item label="药材编码" prop="code">
          <el-input v-model="temp.code" :disabled="dialogStatus === 'update'" />
        </el-form-item>
        <el-form-item label="药材名称" prop="name">
          <el-input v-model="temp.name" />
        </el-form-item>
        <el-form-item label="规格" prop="spec">
          <el-input v-model="temp.spec" />
        </el-form-item>
        <el-form-item label="产地" prop="origin">
          <el-input v-model="temp.origin" />
        </el-form-item>
        <el-form-item label="参考价格" prop="price">
          <el-input-number v-model="temp.price" :precision="2" :step="0.1" :min="0" />
        </el-form-item>
        <el-form-item label="单位" prop="unit">
          <el-input v-model="temp.unit" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="temp.status">
            <el-radio :label="1">启用</el-radio>
            <el-radio :label="0">停用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" :loading="dialogConfirmLoading" @click="dialogStatus === 'create' ? createData() : updateData()">确定</el-button>
          <el-button @click="dialogFormVisible = false">取消</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import medicineApi from '@/api/medicine'

const list = ref([])
const loading = ref(true)
const dialogFormVisible = ref(false)
const dialogStatus = ref('create')
const dialogConfirmLoading = ref(false)
const searchLoading = ref(false)
const deleteLoadingId = ref(null as number | null)
const isUnapprovedMerchant = ref(false)
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)

const queryParams = reactive({
  name: '',
  status: undefined
})

const temp = reactive({
  id: undefined,
  code: '',
  name: '',
  spec: '',
  origin: '',
  price: 0,
  unit: 'kg',
  status: 1
})

const textMap: any = {
  create: '新增药材：',
  update: '修改药材信息：'
}

const rules = {
  code: [{ required: true, message: '请输入药材编码', trigger: 'blur' }],
  name: [{ required: true, message: '请输入药材名称', trigger: 'blur' }],
  spec: [{ required: true, message: '请输入规格', trigger: 'blur' }],
  origin: [{ required: true, message: '请输入产地', trigger: 'blur' }],
  price: [{ required: true, message: '请输入参考价格', trigger: 'blur' }]
  ,unit: [{ required: true, message: '请输入单位', trigger: 'blur' }]
}

const dataForm = ref()

onMounted(() => {
  const role = localStorage.getItem('role')
  const status = localStorage.getItem('merchantStatus')
  if (role === 'MERCHANT' && status != '1') {
    isUnapprovedMerchant.value = true
  }
  getList()
})

const getList = () => {
  loading.value = true
  searchLoading.value = true
  medicineApi.getList({ ...queryParams, pageNum: pageNum.value, pageSize: pageSize.value }).then((response: any) => {
    const data = response.data
    if (data && Array.isArray(data.records)) {
      list.value = data.records
      total.value = Number(data.total || 0)
    } else {
      list.value = data || []
      total.value = Array.isArray(data) ? data.length : 0
    }
    loading.value = false
    searchLoading.value = false
  }).catch(() => {
    loading.value = false
    searchLoading.value = false
  })
}

const handleQuery = () => {
  pageNum.value = 1
  getList()
}

const handleSizeChange = (val: number) => {
  pageSize.value = val
  pageNum.value = 1
  getList()
}

const handleCurrentChange = (val: number) => {
  pageNum.value = val
  getList()
}

const handleCreate = () => {
  resetTemp()
  dialogStatus.value = 'create'
  dialogFormVisible.value = true
}

const handleUpdate = (row: any) => {
  temp.id = row.id
  temp.code = row.code
  temp.name = row.name
  temp.category = row.category
  temp.origin = row.origin
  temp.price = row.price
  temp.status = row.status
  dialogStatus.value = 'update'
  dialogFormVisible.value = true
}

const handleDelete = (row: any) => {
  ElMessageBox.confirm('确认删除该药材?', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    deleteLoadingId.value = row.id
    medicineApi.delete(row.id).then(() => {
      ElMessage.success('删除成功')
      getList()
    }).finally(() => {
      deleteLoadingId.value = null
    })
  })
}

const createData = () => {
  dataForm.value.validate((valid: boolean) => {
    if (valid) {
      dialogConfirmLoading.value = true
      medicineApi.add(temp).then(() => {
        dialogFormVisible.value = false
        ElMessage.success('创建成功')
        getList()
      }).finally(() => {
        dialogConfirmLoading.value = false
      })
    }
  })
}

const updateData = () => {
  dataForm.value.validate((valid: boolean) => {
    if (valid) {
      dialogConfirmLoading.value = true
      medicineApi.update(temp.id!, temp).then(() => {
        dialogFormVisible.value = false
        ElMessage.success('更新成功')
        getList()
      }).finally(() => {
        dialogConfirmLoading.value = false
      })
    }
  })
}

const resetTemp = () => {
  temp.id = undefined
  temp.code = ''
  temp.name = ''
  temp.spec = ''
  temp.origin = ''
  temp.price = 0
  temp.unit = 'kg'
  temp.status = 1
}
</script>

<style scoped>
.app-container {
  padding: 20px;
}
.filter-container {
  padding-bottom: 10px;
}
</style>
