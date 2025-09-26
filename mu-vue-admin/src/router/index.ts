import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '../stores/user'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: '/login',
      name: 'Login',
      component: () => import('../views/Login.vue'),
      meta: { requiresAuth: false }
    },
    {
      path: '/register',
      name: 'Register',
      component: () => import('../views/Register.vue'),
      meta: { requiresAuth: false }
    },
    {
      path: '/',
      name: 'Layout',
      component: () => import('../layout/Layout.vue'),
      meta: { requiresAuth: true },
      redirect: '/dashboard',
      children: [
        {
          path: '/dashboard',
          name: 'Dashboard',
          component: () => import('../views/Dashboard.vue'),
          meta: { title: '仪表盘' }
        },
        {
          path: '/user',
          name: 'UserManagement',
          component: () => import('../views/UserManagement.vue'),
          meta: { title: '用户管理' }
        },
        {
          path: '/product',
          name: 'ProductManagement',
          component: () => import('../views/ProductManagement.vue'),
          meta: { title: '商品管理' }
        },
        {
          path: '/inventory',
          name: 'InventoryManagement',
          component: () => import('../views/InventoryManagement.vue'),
          meta: { title: '库存管理' }
        },
        {
          path: '/system/role',
          name: 'RoleManagement',
          component: () => import('../views/RoleManagement.vue'),
          meta: { title: '角色管理', permission: 'role:view' }
        },
        {
          path: '/system/permission',
          name: 'PermissionManagement',
          component: () => import('../views/PermissionManagement.vue'),
          meta: { title: '权限管理', permission: 'permission:view' }
        }
      ]
    }
  ]
})

// 路由守卫
router.beforeEach((to, from, next) => {
  const userStore = useUserStore()
  
  if (to.meta.requiresAuth && !userStore.isLoggedIn) {
    next('/login')
  } else if ((to.path === '/login' || to.path === '/register') && userStore.isLoggedIn) {
    next('/')
  } else {
    next()
  }
})

export default router
