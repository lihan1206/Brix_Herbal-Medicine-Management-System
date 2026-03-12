<template>
  <div class="layout-container">
    <el-container class="h-full">
      <el-aside :width="isCollapse ? '64px' : '220px'" class="aside">
        <div class="logo-container" :class="{ 'collapsed': isCollapse }">
          <span v-if="!isCollapse" class="logo-text">药材管理系统</span>
          <span v-else class="logo-text">M</span>
        </div>
        <el-menu
          :default-active="activeMenu"
          class="el-menu-vertical"
          :collapse="isCollapse"
          background-color="#001529"
          text-color="#ffffff"
          active-text-color="#1890ff"
          router
        >
          <el-menu-item index="/merchant" v-if="isAdmin">
            <el-icon><Shop /></el-icon>
            <template #title>商户管理</template>
          </el-menu-item>
          <el-menu-item index="/medicine" v-if="role !== 'AUDITOR'">
            <el-icon><FirstAidKit /></el-icon>
            <template #title>药材管理</template>
          </el-menu-item>
          <el-menu-item index="/inventory" v-if="role !== 'AUDITOR'">
            <el-icon><Box /></el-icon>
            <template #title>库存管理</template>
          </el-menu-item>
          <el-menu-item index="/trace" v-if="role !== 'AUDITOR'">
            <el-icon><DataLine /></el-icon>
            <template #title>质量追溯</template>
          </el-menu-item>
        </el-menu>
      </el-aside>
      
      <el-container>
        <el-header class="header">
          <div class="header-left">
            <el-icon class="trigger" @click="toggleCollapse">
              <Fold v-if="!isCollapse" />
              <Expand v-else />
            </el-icon>
            <el-breadcrumb separator="/">
              <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
              <el-breadcrumb-item>{{ currentRouteName }}</el-breadcrumb-item>
            </el-breadcrumb>
          </div>
          <div class="header-right">
            <el-dropdown @command="handleCommand">
              <span class="el-dropdown-link">
                <el-avatar size="small" icon="UserFilled" />
                <span class="username">{{ username }}</span>
                <el-icon class="el-icon--right"><arrow-down /></el-icon>
              </span>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="logout">退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </el-header>
        
        <el-main class="main-content page-main">
          <router-view v-slot="{ Component }">
            <transition name="fade-transform" mode="out-in">
              <component :is="Component" />
            </transition>
          </router-view>
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'

const route = useRoute()
const router = useRouter()
const isCollapse = ref(false)
const username = ref('用户')
const role = ref(localStorage.getItem('role') || '')
const isAdmin = computed(() => role.value === 'ADMIN')

onMounted(() => {
  username.value = localStorage.getItem('nickname') || localStorage.getItem('username') || '用户'
  role.value = localStorage.getItem('role') || ''
})

const activeMenu = computed(() => {
  return route.path
})

const currentRouteName = computed(() => {
  const nameMap: Record<string, string> = {
    'merchant': '商户管理',
    'medicine': '药材管理',
    'inventory': '库存管理',
    'trace': '质量追溯'
  }
  return nameMap[route.name as string] || ''
})

const toggleCollapse = () => {
  isCollapse.value = !isCollapse.value
}

const handleCommand = (command: string) => {
  if (command === 'logout') {
    localStorage.clear()
    router.push('/login')
  }
}
</script>

<style scoped>
.layout-container {
  height: 100vh;
}

.h-full {
  height: 100%;
}

.aside {
  background-color: #001529;
  transition: width 0.3s;
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

.logo-container {
  height: 60px;
  line-height: 60px;
  background: #002140;
  text-align: center;
  overflow: hidden;
}

.logo-text {
  color: #fff;
  font-weight: 600;
  font-size: 20px;
  white-space: nowrap;
}

.el-menu-vertical {
  border-right: none;
}

:deep(.el-menu-item) {
  color: #ffffff !important;
}

:deep(.el-menu-item.is-active) {
  color: #1890ff !important;
  background-color: #000c17 !important;
}

.header {
  background: #fff;
  box-shadow: 0 1px 4px rgba(0,21,41,.08);
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 20px;
  height: 60px;
}

.header-left {
  display: flex;
  align-items: center;
}

.trigger {
  font-size: 20px;
  cursor: pointer;
  margin-right: 20px;
}

.header-right {
  display: flex;
  align-items: center;
}

.username {
  margin-left: 8px;
  cursor: pointer;
}

.main-content {
  background-color: var(--el-bg-color);
}

/* Transitions */
.fade-transform-leave-active,
.fade-transform-enter-active {
  transition: all 0.5s;
}

.fade-transform-enter-from {
  opacity: 0;
  transform: translateX(-30px);
}

.fade-transform-leave-to {
  opacity: 0;
  transform: translateX(30px);
}
</style>
