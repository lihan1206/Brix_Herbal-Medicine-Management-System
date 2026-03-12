import { createRouter, createWebHistory } from 'vue-router'
import type { NavigationGuardNext, RouteLocationNormalized } from 'vue-router'
import Layout from '../views/Layout.vue'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/',
      component: Layout,
      redirect: '/medicine',
      children: [
        {
          path: 'merchant',
          name: 'merchant',
          component: () => import('../views/merchant/index.vue')
        },
        {
          path: 'medicine',
          name: 'medicine',
          component: () => import('../views/medicine/index.vue')
        },
        {
          path: 'inventory',
          name: 'inventory',
          component: () => import('../views/inventory/index.vue')
        },
        {
          path: 'trace',
          name: 'trace',
          component: () => import('../views/trace/index.vue')
        }
      ]
    },
    {
      path: '/login',
      name: 'login',
      component: () => import('../views/LoginView.vue')
    }
  ]
})

router.beforeEach((to: RouteLocationNormalized, from: RouteLocationNormalized, next: NavigationGuardNext) => {
  const token = localStorage.getItem('token')
  const role = localStorage.getItem('role')
  if (!token && to.path !== '/login') {
    next('/login')
    return
  }
  if (to.path.startsWith('/merchant') && role !== 'ADMIN') {
    next('/medicine')
    return
  }
  next()
})

export default router
