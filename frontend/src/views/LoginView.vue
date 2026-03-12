<template>
  <div class="login-container">
    <el-card class="login-card">
      <template #header>
        <div class="login-header">
          <div class="logo-slot">
            <svg class="logo-icon" viewBox="0 0 64 64" xmlns="http://www.w3.org/2000/svg" aria-hidden="true">
              <defs>
                <linearGradient id="g1" x1="0" y1="0" x2="1" y2="1">
                  <stop offset="0" stop-color="#2C5AA0"/>
                  <stop offset="1" stop-color="#1A417D"/>
                </linearGradient>
              </defs>
              <rect x="18" y="10" width="28" height="36" rx="8" fill="url(#g1)"/>
              <path d="M32 24c8 0 12 6 12 12-8 0-12-6-12-12Z" fill="#5D9CEC"/>
              <circle cx="32" cy="45" r="6" fill="#4CAF50"/>
            </svg>
          </div>
          <h2 class="title">药材管理系统</h2>
          <p class="subtitle">欢迎登录：严选中药材质量管理平台</p>
        </div>
      </template>
      <el-form
        ref="loginFormRef"
        :model="loginForm"
        :rules="loginRules"
        label-position="top"
        @keyup.enter="handleLogin"
      >
        <el-form-item prop="username" label="用户名：">
          <el-input
            v-model="loginForm.username"
            placeholder="请输入用户名："
            prefix-icon="User"
          />
        </el-form-item>
        <el-form-item prop="password" label="密码：">
          <el-input
            v-model="loginForm.password"
            type="password"
            placeholder="请输入密码："
            prefix-icon="Lock"
            show-password
          />
        </el-form-item>
        <el-form-item>
          <el-checkbox v-model="loginForm.rememberMe">记住密码</el-checkbox>
        </el-form-item>
        <div class="helper-row">
          <el-link class="text-link" :underline="true" @click="handleForgot">忘记密码</el-link>
          <el-link class="text-link" :underline="true" @click="handleHelp">帮助中心</el-link>
        </div>
        <el-form-item>
          <el-button
            type="primary"
            class="login-button"
            :loading="loading"
            @click="handleLogin"
          >
            登录
          </el-button>
        </el-form-item>
      </el-form>
      <div class="login-footer">
        <span class="text-muted">建议使用最新版 Chrome 或 Safari 浏览器访问，保障系统安全与性能。</span>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { login } from '../api/auth'

const router = useRouter()
const loginFormRef = ref()
const loading = ref(false)

const loginForm = reactive({
  username: 'admin',
  password: '',
  rememberMe: false
})

const loginRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const handleLogin = () => {
  loginFormRef.value.validate(async (valid: boolean) => {
    if (valid) {
      loading.value = true
      try {
        const res = await login(loginForm)
        if (res.code === 200) {
            localStorage.setItem('token', res.data.token)
            localStorage.setItem('username', res.data.username)
            localStorage.setItem('role', res.data.role)
            if (res.data.merchantId) {
              localStorage.setItem('merchantId', res.data.merchantId)
            } else {
              localStorage.removeItem('merchantId')
            }
            if (res.data.merchantStatus !== undefined) {
              localStorage.setItem('merchantStatus', res.data.merchantStatus)
            } else {
              localStorage.removeItem('merchantStatus')
            }
            ElMessage.success('登录成功')
            router.push('/')
        } else {
            ElMessage.error(res.msg || '登录失败')
        }
      } catch (error) {
        // error handled in request.ts
      } finally {
        loading.value = false
      }
    }
  })
}

const handleForgot = () => {
  ElMessage.info('请联系系统管理员重置密码')
}
const handleHelp = () => {
  ElMessage.info('请查看 README.md 联调排查指南或联系技术支持')
}
</script>

<style scoped>
.login-container {
  height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  background: var(--el-bg-color);
  position: relative;
}
.login-container::before {
  content: '';
  position: absolute;
  inset: 0;
  pointer-events: none;
  background-image:
    radial-gradient(circle at 20% 20%, rgba(0,0,0,0.03) 0, rgba(0,0,0,0.03) 2px, transparent 2px),
    radial-gradient(circle at 80% 30%, rgba(0,0,0,0.02) 0, rgba(0,0,0,0.02) 2px, transparent 2px);
  background-size: 32px 32px, 48px 48px;
}

.login-card {
  width: 480px;
  min-height: 420px;
  border: 1px solid #E0E0E0;
  border-radius: 12px;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.06);
  animation: floatIn .3s ease-out;
  :deep(.el-card__header) {
    border-bottom: none;
    padding: 24px 24px 0;
  }
  :deep(.el-card__body) {
    padding: 40px 32px;
  }
}

.login-header {
  display: flex;
  align-items: center;
  justify-content: center;
  flex-direction: column;
  height: 60px;
}

.logo-slot {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 60px;
  margin-bottom: 8px;
}

.logo-icon {
  width: 48px;
  height: 48px;
}

.title {
  margin: 0;
  font-size: 24px;
  line-height: 32px;
  font-weight: 700;
  color: #2C5AA0;
}
.subtitle {
  margin-top: 6px;
  font-size: 12px;
  line-height: 18px;
  color: #777777;
}

.login-button {
  width: 100%;
}

/* 表单标签与占位符颜色 */
:deep(.el-form-item__label) {
  color: #333333;
  font-size: 14px;
  line-height: 20px;
  font-weight: 500;
}
.login-card input::placeholder {
  color: #666666;
}
.helper-row {
  display: flex;
  justify-content: space-between;
  margin: -8px 0 8px;
}
.text-link {
  color: #5D9CEC;
  text-decoration: underline;
}
.text-link:hover {
  color: #1A417D;
}
.login-footer {
  margin-top: 8px;
  text-align: center;
}
@keyframes floatIn {
  from { opacity: 0; transform: translateY(12px); }
  to { opacity: 1; transform: translateY(0); }
}
</style>
