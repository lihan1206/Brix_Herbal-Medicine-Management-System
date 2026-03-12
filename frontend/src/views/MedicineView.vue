<script setup lang="ts">
import { ref } from 'vue'
import { Plus, Delete, Edit, Search } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'

const searchQuery = ref('')
const tableData = ref([
  { id: 1, code: 'Y001', name: '当归', category: '补血药', origin: '甘肃', price: 50.00 },
  { id: 2, code: 'Y002', name: '黄芪', category: '补气药', origin: '内蒙古', price: 45.00 },
])

const handleDelete = (row: any) => {
  ElMessageBox.confirm(
    '确定要删除该药材信息吗？',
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
        placeholder="搜索药材名称/编码"
        class="search-input"
        :prefix-icon="Search"
      />
      <el-button type="primary" :icon="Plus">新增药材</el-button>
    </div>

    <el-card class="box-card" shadow="hover">
      <el-table :data="tableData" style="width: 100%" :header-cell-style="{ background: '#f5f7fa' }">
        <el-table-column prop="code" label="药材编码" width="120" />
        <el-table-column prop="name" label="药材名称" width="150" />
        <el-table-column prop="category" label="分类" width="120" />
        <el-table-column prop="origin" label="产地" width="150" />
        <el-table-column prop="price" label="参考价格(元/kg)" width="150" />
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
