<template>
  <div class="app-container">
    <el-card class="module-gap">
      <el-space size="12" wrap>
        <el-input
          v-model="queryParams.name"
          placeholder="商户名称"
          style="width: 200px;"
          @keyup.enter="handleQuery"
        />
        <el-select
          v-model="queryParams.status"
          placeholder="状态"
          clearable
          style="width: 120px;"
        >
          <el-option label="待审核" :value="0" />
          <el-option label="已通过" :value="1" />
          <el-option label="已拒绝" :value="2" />
        </el-select>
        <el-button type="primary" icon="Search" @click="handleQuery">
          <span v-if="!searchLoading">搜索</span>
          <span v-else>搜索中...</span>
        </el-button>
        <el-button type="success" icon="Plus" @click="handleCreate">
          新增商户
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
      <el-table-column label="名称" prop="name" width="180" sortable />
      <el-table-column label="登录用户名" prop="username" width="180" />
      <el-table-column label="联系人" prop="contact" width="120" />
      <el-table-column label="联系电话" prop="phone" class-name="col-right" width="140" />
      <el-table-column label="地址" prop="address" />
      <el-table-column label="状态" width="100" sortable>
        <template #default="{ row }">
          <el-tag :type="statusMap[row.status].type" class="status-tag">
            <el-icon v-if="row.status === 0"><Warning /></el-icon>
            <el-icon v-else-if="row.status === 1"><Check /></el-icon>
            <el-icon v-else><Delete /></el-icon>
            {{ statusMap[row.status].label }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" width="260" fixed="right">
        <template #default="{ row }">
          <div class="op-cell">
            <el-button
              size="small"
              type="primary"
              icon="Edit"
              @click="handleUpdate(row)"
            >
              编辑
            </el-button>
            <el-button
              v-if="row.status === 0"
              size="small"
              type="warning"
              icon="Check"
              @click="handleAudit(row)"
            >
              审核
            </el-button>
            <el-button
              size="small"
              type="danger"
              icon="Delete"
              :loading="deleteLoadingId === row.id"
              @click="handleDelete(row)"
            >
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

    <!-- 新增商户对话框 -->
    <el-dialog :title="textMap[dialogStatus]" v-model="dialogFormVisible" width="560px" :show-close="false" :close-on-click-modal="true" :close-on-press-escape="true">
      <el-form
        ref="dataForm"
        :rules="rules"
        :model="temp"
        label-position="left"
        label-width="100px"
        class="form-vertical"
      >
        <el-form-item label="商户名称" prop="name">
          <el-input v-model="temp.name" />
        </el-form-item>
        <el-form-item label="联系人" prop="contact">
          <el-input v-model="temp.contact" />
        </el-form-item>
        <el-form-item label="联系电话" prop="phone">
          <el-input v-model="temp.phone" />
        </el-form-item>
        <el-form-item label="地址" prop="address">
          <el-input v-model="temp.address" />
        </el-form-item>
        <el-form-item label="登录用户名" prop="username" v-if="dialogStatus === 'create'">
          <el-input v-model="temp.username" placeholder="用于商户登录系统" />
        </el-form-item>
        <el-form-item label="登录密码" prop="password" v-if="dialogStatus === 'create'">
          <el-input v-model="temp.password" type="password" placeholder="默认: 123456" show-password />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" :loading="dialogConfirmLoading" @click="dialogStatus === 'create' ? createData() : updateData()">确定</el-button>
          <el-button @click="dialogFormVisible = false">取消</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 审核对话框 -->
    <el-dialog title="商户审核：" v-model="auditDialogVisible" width="560px" :show-close="false" :close-on-click-modal="true" :close-on-press-escape="true">
      <el-form :model="auditTemp" label-width="80px">
        <el-form-item label="审核结果">
          <el-radio-group v-model="auditTemp.status">
            <el-radio :label="1">通过</el-radio>
            <el-radio :label="2">拒绝</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注">
          <el-input type="textarea" v-model="auditTemp.remark" />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" :loading="auditConfirmLoading" @click="confirmAudit">确定</el-button>
          <el-button @click="auditDialogVisible = false">取消</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import merchantApi from '@/api/merchant'

const list = ref([] as any[])
const loading = ref(true)
const searchLoading = ref(false)
const dialogFormVisible = ref(false)
const auditDialogVisible = ref(false)
const dialogStatus = ref('create')
const dialogConfirmLoading = ref(false)
const auditConfirmLoading = ref(false)
const deleteLoadingId = ref(null as number | null)
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)

const queryParams = reactive({
  name: '',
  status: undefined
})

const temp = reactive({
  id: undefined,
  name: '',
  contact: '',
  phone: '',
  address: '',
  username: '',
  password: ''
})

const auditTemp = reactive({
  id: 0,
  status: 1,
  remark: ''
})

const statusMap: any = {
  0: { label: '待审核', type: 'warning' },
  1: { label: '已通过', type: 'success' },
  2: { label: '已拒绝', type: 'danger' }
}

const textMap: any = {
  create: '新增商户：',
  update: '修改商户信息：'
}

const rules = {
  name: [{ required: true, message: '请输入商户名称', trigger: 'blur' }],
  contact: [{ required: true, message: '请输入联系人', trigger: 'blur' }],
  phone: [
    { required: true, message: '请输入联系电话', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }
  ],
  username: [{ required: true, message: '请输入登录用户名', trigger: 'blur' }]
}

const dataForm = ref()

onMounted(() => {
  getList()
})

const getList = () => {
  loading.value = true
  searchLoading.value = true
  merchantApi.getList({ ...queryParams, pageNum: pageNum.value, pageSize: pageSize.value }).then((response: any) => {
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
  temp.name = row.name
  temp.contact = row.contact
  temp.phone = row.phone
  temp.address = row.address
  temp.username = row.username
  dialogStatus.value = 'update'
  dialogFormVisible.value = true
}

const handleDelete = (row: any) => {
  ElMessageBox.confirm('确认删除该商户及其关联账号?', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    deleteLoadingId.value = row.id
    merchantApi.delete(row.id).then(() => {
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
      merchantApi.add(temp).then(() => {
        ElMessage.success('新增成功')
        dialogFormVisible.value = false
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
      const tempData = Object.assign({}, temp)
      dialogConfirmLoading.value = true
      merchantApi.update(tempData.id, tempData).then(() => {
        ElMessage.success('修改成功')
        dialogFormVisible.value = false
        getList()
      }).finally(() => {
        dialogConfirmLoading.value = false
      })
    }
  })
}

const handleAudit = (row: any) => {
  auditTemp.id = row.id
  auditTemp.status = 1
  auditTemp.remark = ''
  auditDialogVisible.value = true
}

const confirmAudit = () => {
  auditConfirmLoading.value = true
  merchantApi.audit(auditTemp.id, {
    status: auditTemp.status,
    remark: auditTemp.remark
  }).then(() => {
    auditDialogVisible.value = false
    ElMessage.success('审核完成')
    getList()
  }).finally(() => {
    auditConfirmLoading.value = false
  })
}

const resetTemp = () => {
  temp.id = undefined
  temp.name = ''
  temp.contact = ''
  temp.phone = ''
  temp.address = ''
  temp.username = ''
  temp.password = ''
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
