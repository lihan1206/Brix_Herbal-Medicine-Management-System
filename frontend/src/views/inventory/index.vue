<template>
  <div class="app-container">
    <el-card class="module-gap">
      <el-space size="12" wrap>
        <el-select
        v-model="queryParams.medicineId"
        placeholder="选择药材"
        clearable
        filterable
        style="width: 200px;"
        @change="handleQuery"
      >
        <el-option
          v-for="item in medicineList"
          :key="item.id"
          :label="item.name"
          :value="item.id"
        />
      </el-select>
      <el-select
        v-model="queryParams.merchantId"
        placeholder="选择商户"
        clearable
        filterable
        style="width: 200px; margin-left: 10px;"
        @change="handleQuery"
      >
        <el-option
          v-for="item in merchantList"
          :key="item.id"
          :label="item.name"
          :value="item.id"
        />
      </el-select>
      <el-button type="primary" icon="Search" @click="handleQuery" :loading="searchLoading">
        <span v-if="!searchLoading">搜索</span>
        <span v-else>搜索中...</span>
      </el-button>
      <el-button type="success" icon="Plus" @click="handleCreate">
        新增库存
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
      <el-table-column label="名称" width="180" sortable>
        <template #default="{ row }">
          {{ getMedicineName(row.medicineId) }}
        </template>
      </el-table-column>
      <el-table-column label="名称" v-if="!isMerchant" width="180">
        <template #default="{ row }">
          {{ getMerchantName(row.merchantId) }}
        </template>
      </el-table-column>
      <el-table-column label="批次号" prop="batchNo" width="120" />
      <el-table-column label="库存数量" prop="quantity" class-name="col-right" width="120" sortable>
        <template #default="{ row }">
          <span :class="{'text-danger': row.quantity < 50}">{{ row.quantity }}</span>
          <el-tag v-if="row.quantity < 50" type="danger" size="small" style="margin-left: 5px">库存不足</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="单位" prop="unit" width="100" />
      <el-table-column label="仓库位置" prop="warehouse" width="180" show-overflow-tooltip />
      <el-table-column label="更新时间" prop="updateTime" width="180" show-overflow-tooltip sortable />
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="{ row }">
          <div class="op-cell">
            <el-button size="small" type="primary" icon="Edit" @click="handleUpdate(row)">
              调整库存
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

    <!-- 新增库存对话框 -->
    <el-dialog title="新增库存：" v-model="dialogFormVisible" width="560px" :show-close="false" :close-on-click-modal="true" :close-on-press-escape="true">
      <el-form
        ref="dataForm"
        :rules="rules"
        :model="temp"
        label-position="left"
        label-width="100px"
        class="form-vertical"
      >
        <el-form-item label="药材" prop="medicineId">
          <el-select v-model="temp.medicineId" placeholder="请选择药材" filterable style="width: 100%">
            <el-option
              v-for="item in medicineList"
              :key="item.id"
              :label="item.name"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="商户" prop="merchantId" v-if="!isMerchant">
          <el-select v-model="temp.merchantId" placeholder="请选择商户" filterable style="width: 100%">
            <el-option
              v-for="item in merchantList"
              :key="item.id"
              :label="item.name"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="批次号" prop="batchNo">
          <el-input v-model="temp.batchNo" />
        </el-form-item>
        <el-form-item label="数量" prop="quantity">
          <el-input-number v-model="temp.quantity" :min="0" style="width: 100%" />
        </el-form-item>
        <el-form-item label="单位" prop="unit">
          <el-input v-model="temp.unit" />
        </el-form-item>
        <el-form-item label="仓库位置" prop="warehouse">
          <el-input v-model="temp.warehouse" />
        </el-form-item>
        <el-form-item label="入库时间" prop="createTime">
          <el-date-picker
            v-model="temp.createTime"
            type="datetime"
            placeholder="选择入库时间"
            style="width: 100%"
            value-format="YYYY-MM-DD HH:mm:ss"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" :loading="createLoading" @click="createData">确定</el-button>
          <el-button @click="dialogFormVisible = false">取消</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 修改库存对话框 -->
    <el-dialog title="调整库存：" v-model="updateDialogVisible" width="560px" :show-close="false" :close-on-click-modal="true" :close-on-press-escape="true">
      <el-form :model="updateTemp" label-width="80px">
        <el-form-item label="当前数量">
          <span>{{ updateTemp.currentQuantity }}</span>
        </el-form-item>
        <el-form-item label="新数量">
          <el-input-number v-model="updateTemp.quantity" :min="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" :loading="updateConfirmLoading" @click="confirmUpdate">确定</el-button>
          <el-button @click="updateDialogVisible = false">取消</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import inventoryApi from '@/api/inventory'
import medicineApi from '@/api/medicine'
import merchantApi from '@/api/merchant'

const list = ref([])
const loading = ref(true)
const dialogFormVisible = ref(false)
const updateDialogVisible = ref(false)
const searchLoading = ref(false)
const createLoading = ref(false)
const updateConfirmLoading = ref(false)
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)

const medicineList = ref([] as any[])
const merchantList = ref([] as any[])
const role = ref('')
const isMerchant = computed(() => role.value === 'MERCHANT')

const queryParams = reactive({
  medicineId: undefined,
  merchantId: undefined
})

const temp = reactive({
  medicineId: undefined,
  merchantId: undefined as number | undefined,
  batchNo: '',
  quantity: 0,
  unit: 'kg',
  warehouse: '',
  createTime: ''
})

const updateTemp = reactive({
  id: 0,
  currentQuantity: 0,
  quantity: 0
})

const rules = computed(() => {
  const baseRules = {
    medicineId: [{ required: true, message: '请选择药材', trigger: 'change' }],
    batchNo: [{ required: true, message: '请输入批次号', trigger: 'blur' }],
    quantity: [
      { required: true, message: '请输入数量', trigger: 'change' },
      { type: 'number', min: 0, message: '库存数量不可为负', trigger: 'change' }
    ],
    unit: [{ required: true, message: '请输入单位', trigger: 'blur' }],
    warehouse: [{ required: true, message: '请输入仓库位置', trigger: 'blur' }],
    createTime: [{ required: true, message: '请选择入库时间', trigger: 'change' }]
  }
  
  if (!isMerchant.value) {
    return {
      ...baseRules,
      merchantId: [{ required: true, message: '请选择商户', trigger: 'change' }]
    }
  }
  return baseRules
})

const dataForm = ref()

onMounted(() => {
  role.value = localStorage.getItem('role') || ''
  getMedicineList()
  if (!isMerchant.value) {
    getMerchantList()
  }
  getList()
})

const getMedicineList = () => {
  medicineApi.getList({ pageNum: 1, pageSize: 1000 }).then((res: any) => {
    const data = res.data
    if (data && Array.isArray(data.records)) {
      medicineList.value = data.records
    } else {
      medicineList.value = Array.isArray(data) ? data : []
    }
  })
}

const getMerchantList = () => {
  merchantApi.getList({ pageNum: 1, pageSize: 1000 }).then((res: any) => {
    const data = res.data
    if (data && Array.isArray(data.records)) {
      merchantList.value = data.records
    } else {
      merchantList.value = Array.isArray(data) ? data : []
    }
  })
}

const getList = () => {
  loading.value = true
  searchLoading.value = true
  inventoryApi.getList({ ...queryParams, pageNum: pageNum.value, pageSize: pageSize.value }).then((response: any) => {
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

const getMedicineName = (id: number) => {
  const item = medicineList.value.find((i: any) => i.id === id)
  return item ? item.name : id
}

const getMerchantName = (id: number) => {
  const item = merchantList.value.find((i: any) => i.id === id)
  return item ? item.name : id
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
  dialogFormVisible.value = true
}

const handleUpdate = (row: any) => {
  updateTemp.id = row.id
  updateTemp.currentQuantity = row.quantity
  updateTemp.quantity = row.quantity
  updateDialogVisible.value = true
}

const createData = () => {
  dataForm.value.validate((valid: boolean) => {
    if (valid) {
      createLoading.value = true
      inventoryApi.add(temp).then(() => {
        dialogFormVisible.value = false
        ElMessage.success('入库成功')
        getList()
      }).finally(() => {
        createLoading.value = false
      })
    }
  })
}

const confirmUpdate = () => {
  updateConfirmLoading.value = true
  inventoryApi.update(updateTemp.id, {
    quantity: updateTemp.quantity
  }).then(() => {
    updateDialogVisible.value = false
    ElMessage.success('库存调整成功')
    getList()
  }).finally(() => {
    updateConfirmLoading.value = false
  })
}

const resetTemp = () => {
  temp.medicineId = undefined
  temp.merchantId = isMerchant.value ? Number(localStorage.getItem('merchantId')) : undefined
  temp.batchNo = ''
  temp.quantity = 0
  temp.unit = 'kg'
  temp.warehouse = ''
  temp.createTime = new Date().toISOString().slice(0, 19).replace('T', ' ')
}
</script>

<style scoped>
.app-container {
  padding: 20px;
}
.filter-container {
  padding-bottom: 10px;
}
.text-danger {
  color: #F56C6C;
  font-weight: bold;
}
</style>
