<script setup lang="ts">
import { ref } from 'vue'
import { Plus, Delete, Edit, Search } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'

const searchQuery = ref('')
const tableData = ref([
  { id: 1, name: '同仁堂', contact: '张三', phone: '13800138000', address: '北京市东城区', status: '正常' },
  { id: 2, name: '云南白药', contact: '李四', phone: '13900139000', address: '云南省昆明市', status: '正常' },
])

const handleDelete = (row: any) => {
  ElMessageBox.confirm(
    '确定要删除该商户吗？删除后无法恢复。',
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
        placeholder="搜索商户名称"
        class="search-input"
        :prefix-icon="Search"
      />
      <el-button type="primary" :icon="Plus">新增商户</el-button>
    </div>

    <el-card class="box-card" shadow="hover">
      <el-table :data="tableData" style="width: 100%" :header-cell-style="{ background: '#f5f7fa' }">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="商户名称" width="180" />
        <el-table-column prop="contact" label="联系人" width="120" />
        <el-table-column prop="phone" label="电话" width="150" />
        <el-table-column prop="address" label="地址" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag type="success">{{ scope.row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="scope">
            <el-button link type="primary" :icon="Edit">编辑</el-button>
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
