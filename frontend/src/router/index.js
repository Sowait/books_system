import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    redirect: '/login'
  },
  {
    path: '/home',
    name: 'Home',
    component: () => import('@/views/Home.vue')
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue')
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/Register.vue')
  },
  {
    path: '/books',
    name: 'BookList',
    component: () => import('@/views/BookList.vue')
  },
  {
    path: '/books/:id',
    name: 'BookDetail',
    component: () => import('@/views/BookDetail.vue')
  },
  {
    path: '/personal',
    name: 'Personal',
    component: () => import('@/views/Personal.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/orders',
    name: 'OrderList',
    component: () => import('@/views/OrderList.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/favorites',
    name: 'Favorite',
    component: () => import('@/views/Favorite.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/parent',
    name: 'ParentManagement',
    component: () => import('@/views/ParentManagement.vue'),
    meta: { requiresAuth: true, roles: ['PARENT'] }
  },
  {
    path: '/child/favorites',
    name: 'ChildFavorite',
    component: () => import('@/views/ChildFavorite.vue'),
    meta: { requiresAuth: true, roles: ['PARENT'] }
  },
  {
    path: '/child/comments',
    name: 'ChildComments',
    component: () => import('@/views/ChildComments.vue'),
    meta: { requiresAuth: true, roles: ['PARENT'] }
  },
  {
    path: '/child/orders',
    name: 'ChildOrders',
    component: () => import('@/views/ChildOrders.vue'),
    meta: { requiresAuth: true, roles: ['PARENT'] }
  },
  {
    path: '/recommendation',
    name: 'RecommendationList',
    component: () => import('@/views/RecommendationList.vue')
  },
  {
    path: '/recommendation/:id',
    name: 'RecommendationDetail',
    component: () => import('@/views/RecommendationDetail.vue')
  },
  {
    path: '/recommendation/create',
    name: 'CreateRecommendation',
    component: () => import('@/views/CreateRecommendation.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/statistics',
    name: 'Statistics',
    component: () => import('@/views/Statistics.vue'),
    meta: { requiresAuth: true, roles: ['ADMIN'] }
  },
  {
    path: '/admin/recommendation-analytics',
    name: 'RecommendationAnalytics',
    component: () => import('@/views/Statistics.vue'),
    meta: { requiresAuth: true, roles: ['ADMIN'], analytics: 'recommendation' }
  },
  {
    path: '/admin/users',
    name: 'AdminUsers',
    component: () => import('@/views/admin/UserManagement.vue'),
    meta: { requiresAuth: true, roles: ['ADMIN'] }
  },
  {
    path: '/admin/books',
    name: 'AdminBooks',
    component: () => import('@/views/admin/BookManagement.vue'),
    meta: { requiresAuth: true, roles: ['ADMIN'] }
  },
  {
    path: '/admin/recommendations',
    name: 'AdminRecommendations',
    component: () => import('@/views/admin/RecommendationManagement.vue'),
    meta: { requiresAuth: true, roles: ['ADMIN'] }
  },
  {
    path: '/admin/comments',
    name: 'AdminComments',
    component: () => import('@/views/admin/CommentManagement.vue'),
    meta: { requiresAuth: true, roles: ['ADMIN'] }
  },
  {
    path: '/admin/orders',
    name: 'AdminOrders',
    component: () => import('@/views/admin/OrderManagement.vue'),
    meta: { requiresAuth: true, roles: ['ADMIN'] }
  },
  {
    path: '/admin/test',
    name: 'AdminTest',
    component: () => import('@/views/admin/TestPage.vue'),
    meta: { requiresAuth: true, roles: ['ADMIN'] }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  const userRole = localStorage.getItem('userRole')

  console.log('路由守卫检查:', {
    path: to.path,
    name: to.name,
    requiresAuth: to.meta.requiresAuth,
    requiredRoles: to.meta.roles,
    token: token ? 'exists' : 'missing',
    userRole: userRole || 'none'
  })

  if (to.meta.requiresAuth && !token) {
    console.log('需要登录，重定向到登录页')
    next('/login')
    return
  }

  if (to.meta.roles && !to.meta.roles.includes(userRole)) {
    console.warn('权限不足，需要角色:', to.meta.roles, '当前角色:', userRole)
    next('/home')
    return
  }

  console.log('路由检查通过，允许访问')
  next()
})

export default router
