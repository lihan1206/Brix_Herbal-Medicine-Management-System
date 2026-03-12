import axios, { InternalAxiosRequestConfig, AxiosResponse } from 'axios'
import { ElMessage } from 'element-plus'
import router from '../router'

// 创建axios实例
const service = axios.create({
  baseURL: '/api',
  timeout: 5000
})

// 请求拦截器
service.interceptors.request.use(
  (config: InternalAxiosRequestConfig) => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers.set('Authorization', 'Bearer ' + token)
    }
    return config
  },
  (error: any) => {
    console.log(error)
    return Promise.reject(error)
  }
)

// 响应拦截器
service.interceptors.response.use(
  (response: AxiosResponse) => {
    const res = response.data

    if (res.code !== 200) {
      // 401: 未登录或token过期
      if (res.code === 401) {
        const url = response.config?.url || ''
        const isLoginApi = url.includes('/auth/login')
        if (isLoginApi) {
          ElMessage({
            message: res.msg || '用户名或密码错误',
            type: 'error',
            duration: 5 * 1000
          })
          return Promise.reject(new Error(res.msg || '用户名或密码错误'))
        } else {
          ElMessage({
              message: '登录过期，请重新登录',
              type: 'error',
              duration: 5 * 1000
          })
          localStorage.removeItem('token')
          if (router.currentRoute.value.path !== '/login') {
            router.push('/login')
          }
          return Promise.reject(new Error('未授权'))
        }
      }
      // 403: 无权限
      if (res.code === 403) {
        ElMessage({
          message: res.msg || '权限不足',
          type: 'error',
          duration: 5 * 1000
        })
        return Promise.reject(new Error('权限不足'))
      }

      ElMessage({
        message: res.msg || '请求失败',
        type: 'error',
        duration: 5 * 1000
      })
      
      return Promise.reject(new Error(res.msg || '请求失败'))
    } else {
      return res
    }
  },
  (error: any) => {
    console.log('err' + error)
    if (error.response && error.response.status === 401) {
        localStorage.removeItem('token')
        router.push('/login')
    }
    if (error.response && error.response.status === 403) {
      ElMessage({
        message: '权限不足',
        type: 'error',
        duration: 5 * 1000
      })
    }
    const msg = (error.response && error.response.data && error.response.data.msg)
      || (error.message === 'Network Error' ? '网络错误' : '请求失败')
    ElMessage({ message: msg, type: 'error', duration: 5 * 1000 })
    return Promise.reject(error)
  }
)

export default service
