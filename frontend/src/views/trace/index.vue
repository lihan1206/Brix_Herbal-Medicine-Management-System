<template>
  <div class="app-container">
    <el-card class="module-gap">
      <el-space size="12" wrap>
        <el-select
        v-model="queryParams.medicineId"
        placeholder="请选择药材查看追溯信息"
        filterable
        style="width: 300px;"
        @change="handleQuery"
      >
        <el-option
          v-for="item in medicineList"
          :key="item.id"
          :label="item.name"
          :value="item.id"
        />
      </el-select>
      
      <el-button 
        type="success" 
        icon="Plus" 
        @click="handleCreate" 
        :disabled="!queryParams.medicineId"
      >
        新增记录
      </el-button>
      </el-space>
    </el-card>

    <el-empty v-if="!queryParams.medicineId" description="请选择药材查看追溯信息" />

    <div v-else class="trace-content" v-loading="loading">
      <el-timeline>
        <el-timeline-item
          v-for="(activity, index) in list"
          :key="index"
          :timestamp="formatDate(activity.operateTime)"
          placement="top"
          type="primary"
        >
          <el-card class="module-gap">
            <h4>{{ activity.node }}</h4>
            <p>追溯编号: {{ activity.traceNo }}</p>
            <p>操作人: {{ activity.operator }}</p>
            <p>操作时间: {{ formatDate(activity.operateTime) }}</p>
            <p>录入时间: {{ formatDate(activity.createTime) }}</p>
          </el-card>
        </el-timeline-item>
      </el-timeline>
      <el-empty v-if="list.length === 0 && !loading" description="暂无追溯记录" />
    </div>

    <!-- 新增追溯记录对话框 -->
    <el-dialog title="新增追溯记录：" v-model="dialogFormVisible" width="560px" :show-close="false" :close-on-click-modal="true" :close-on-press-escape="true">
      <el-form
        ref="dataForm"
        :model="temp"
        :rules="rules"
        label-position="left"
        label-width="100px"
        class="form-vertical"
      >
        <el-form-item label="药材">
          <el-input :model-value="getMedicineName(queryParams.medicineId)" disabled />
        </el-form-item>
        <el-form-item label="追溯编号" prop="traceNo">
          <el-input v-model="temp.traceNo" placeholder="请输入/生成追溯编号" />
        </el-form-item>
        <el-form-item label="追溯节点" prop="node">
          <el-select v-model="temp.node" placeholder="请选择节点" allow-create filterable>
            <el-option label="种植" value="种植" />
            <el-option label="采收" value="采收" />
            <el-option label="加工" value="加工" />
            <el-option label="检测" value="检测" />
            <el-option label="包装" value="包装" />
            <el-option label="入库" value="入库" />
            <el-option label="销售" value="销售" />
          </el-select>
        </el-form-item>
        <el-form-item label="操作人" prop="operator">
          <el-input v-model="temp.operator" />
        </el-form-item>
        <el-form-item label="操作时间" prop="operateTime">
          <el-date-picker
            v-model="temp.operateTime"
            type="datetime"
            placeholder="选择日期时间"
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
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import traceApi from '@/api/trace'
import medicineApi from '@/api/medicine'

type MedicineItem = { id: number; name: string }
type TraceItem = { node: string; traceNo: string; operator: string; operateTime: string; createTime: string }

const list = ref([] as TraceItem[])
const loading = ref(false)
const dialogFormVisible = ref(false)
const createLoading = ref(false)
const medicineList = ref([] as MedicineItem[])

const queryParams = reactive({
  medicineId: undefined
})

const temp = reactive({
  medicineId: undefined as number | undefined,
  traceNo: '',
  node: '',
  operator: '',
  operateTime: ''
})

const rules = {
  traceNo: [{ required: true, message: '请输入追溯编号', trigger: 'blur' }],
  node: [{ required: true, message: '请选择追溯节点', trigger: 'change' }],
  operator: [{ required: true, message: '请输入操作人', trigger: 'blur' }],
  operateTime: [{ required: true, message: '请选择操作时间', trigger: 'change' }]
}

const dataForm = ref()

onMounted(() => {
  getMedicineList()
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

const getList = () => {
  if (!queryParams.medicineId) return
  loading.value = true
  traceApi.getList(queryParams.medicineId).then((response: { data: TraceItem[] }) => {
    list.value = response.data
    loading.value = false
  }).catch(() => {
    loading.value = false
  })
}

const handleQuery = () => {
  getList()
}

const handleCreate = () => {
  if (!queryParams.medicineId) {
    ElMessage.warning('请先选择药材')
    return
  }
  resetTemp()
  temp.medicineId = queryParams.medicineId
  dialogFormVisible.value = true
}

const createData = () => {
  dataForm.value.validate((valid: boolean) => {
    if (valid) {
      createLoading.value = true
      traceApi.add({
        medicineId: temp.medicineId,
        traceNo: temp.traceNo,
        node: temp.node,
        operator: temp.operator,
        operateTime: temp.operateTime
      }).then(() => {
        dialogFormVisible.value = false
        ElMessage.success('记录添加成功')
        getList()
      }).finally(() => {
        createLoading.value = false
      })
    }
  })
}

const resetTemp = () => {
  temp.traceNo = generateTraceNo()
  temp.node = ''
  temp.operator = localStorage.getItem('username') || ''
  temp.operateTime = new Date().toISOString().slice(0, 19).replace('T', ' ')
}

const generateTraceNo = () => {
  const ts = Date.now()
  const mid = queryParams.medicineId || 0
  return `TR-${mid}-${ts}`
}
const getMedicineName = (id: number | undefined) => {
  if (!id) return ''
  const item = medicineList.value.find((i: MedicineItem) => i.id === id)
  return item ? item.name : id
}

const formatDate = (dateStr: string) => {
  if (!dateStr) return ''
  return dateStr.replace('T', ' ').substring(0, 19)
}
</script>

<style scoped>
.trace-content {
  padding: 0 24px;
}
</style>
