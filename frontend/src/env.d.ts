declare module '*.vue' {
  const component: any
  export default component
}

declare module 'axios' {
  export type InternalAxiosRequestConfig = any
  export type AxiosResponse<T = any> = { data: T; [key: string]: any }
  const axios: any
  export default axios
}

declare module 'element-plus' {
  export const ElMessage: any
  export const ElMessageBox: any
}
declare module 'vue-router'

/* keep Vue types from node_modules; do not override */
declare module 'vue'

declare module 'vue-router' {
  export const createRouter: any
  export const createWebHistory: any
  export type NavigationGuardNext = any
  export type RouteLocationNormalized = any
}

declare module '@element-plus/icons-vue' {
  const icons: Record<string, any>
  export default icons
}

declare module 'element-plus/es/locale/lang/zh-cn' {
  const zhCn: any
  export default zhCn
}

declare module 'pinia' {
  export const createPinia: any
}

declare module '@/utils/request' {
  const service: any
  export default service
}
declare module '@/api/trace' {
  const traceApi: any
  export default traceApi
}
declare module '@/api/medicine' {
  const medicineApi: any
  export default medicineApi
}
declare module '@/api/auth' {
  export function login(data: any): any
}

interface ImportMetaEnv {
  readonly [key: string]: string
}
interface ImportMeta {
  readonly env: ImportMetaEnv
}
