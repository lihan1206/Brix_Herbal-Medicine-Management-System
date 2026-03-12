<script setup lang="ts">
import { ref } from 'vue'
import { Plus, Delete, Edit, Search } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'

const searchQuery = ref('')
const tableData = ref([
  { id: 1, medicineName: '当归', batchNo: 'B20231001', quantity: 500, unit: 'kg', warehouse: '一号库' },
  { id: 2, medicineName: '黄芪', batchNo: 'B20231002', quantity: 300, unit: 'kg', warehouse: '二号库' },
])

const handleDelete = (row: any) => {
  ElMessageBox.confirm(
    '确定要删除该库存记录吗？',
    '警告',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    }
  )
    .then(() => {
      ElMessage({
        type: 'success',
        message: '删除成功',
      })
    })
    .catch(() => {
      ElMessage({
        type: 'info',
        message: '已取消删除',
      })
    })
}
</script>

<template>
  <div class="page-container">
    <div class="search-bar">
      <el-input
        v-model="searchQuery"
        placeholder="搜索药材/批次号"
        class="search-input"
        :prefix-icon="Search"
      />
      <el-button type="primary" :icon="Plus">入库登记</el-button>
    </div>

    <el-card class="box-card" shadow="hover">
      <el-table :data="tableData" style="width: 100%" :header-cell-style="{ background: '#f5f7fa' }">
        <el-table-column prop="medicineName" label="药材名称" width="150" />
        <el-table-column prop="batchNo" label="批次号" width="150" />
        <el-table-column prop="quantity" label="库存数量" width="120" />
        <el-table-column prop="unit" label="单位" width="80" />
        <el-table-column prop="warehouse" label="仓库位置" />
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="scope">
            <el-button link type="primary" :icon="Edit">盘点</el-button>
            <el-button link type="danger" :icon="Delete" @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="pagination-container">
        <el-pagination background layout="prev, pager, next" :total="100" />
      </div>
    </el-card>
  </div>
</template>

<style scoped>
.page-container {
  padding: 0;
}
.search-bar {
  display: flex;
  justify-content: space-between;
  margin-bottom: 20px;
}
.search-input {
  width: 300px;
}
.pagination-container {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
}
</style>
