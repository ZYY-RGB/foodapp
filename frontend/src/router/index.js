import Vue from 'vue'
import VueRouter from 'vue-router'
import store from '@/store'

Vue.use(VueRouter)

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { requiresAuth: false }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/Register.vue'),
    meta: { requiresAuth: false }
  },
  {
    path: '/',
    name: 'Home',
    component: () => import('@/views/Home.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/food',
    name: 'FoodList',
    component: () => import('@/views/FoodList.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/community',
    name: 'Community',
    component: () => import('@/views/Community.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/discover',
    name: 'Discover',
    component: () => import('@/views/Discover.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/ai-assistant',
    name: 'AIAssistant',
    component: () => import('@/views/AIAssistant.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/recipe/:id',
    name: 'RecipeDetail',
    component: () => import('@/views/RecipeDetail.vue'),
    meta: { requiresAuth: false }
  },
  {
    path: '/user/profile/:id',
    name: 'UserProfile',
    component: () => import('@/views/user/UserProfile.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/user/favorites/:id',
    name: 'UserFavorites',
    component: () => import('@/views/user/UserFavorites.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/recipe',
    redirect: '/food'
  },
  {
    path: '/recipes',
    redirect: '/food'
  },
  {
    path: '/admin',
    name: 'Admin',
    component: () => import('@/views/admin/AdminHome.vue'),
    meta: { requiresAuth: true, requiresAdmin: true },
    children: [
      {
        path: 'food',
        name: 'FoodManagement',
        component: () => import('@/views/admin/FoodManagement.vue'),
        meta: { requiresAuth: true, requiresAdmin: true }
      },
      {
        path: 'food/add',
        name: 'FoodAdd',
        component: () => import('@/views/admin/FoodAdd.vue'),
        meta: { requiresAuth: true, requiresAdmin: true }
      },
      {
        path: 'food/category',
        name: 'CategoryManagement',
        component: () => import('@/views/admin/CategoryManagement.vue'),
        meta: { requiresAuth: true, requiresAdmin: true }
      },
      {
        path: 'user',
        name: 'UserManagement',
        component: () => import('@/views/admin/UserManagement.vue'),
        meta: { requiresAuth: true, requiresAdmin: true }
      },
      {
        path: 'recipe',
        name: 'RecipeManagement',
        component: () => import('@/views/admin/RecipeManagement.vue'),
        meta: { requiresAuth: true, requiresAdmin: true }
      },
      {
        path: 'community/posts',
        name: 'PostsManagement',
        component: () => import('@/views/admin/community/PostsManagement.vue'),
        meta: { requiresAuth: true, requiresAdmin: true }
      },
      {
        path: 'community/comments',
        name: 'CommentsManagement',
        component: () => import('@/views/admin/community/CommentsManagement.vue'),
        meta: { requiresAuth: true, requiresAdmin: true }
      },
      {
        path: 'community/tags',
        name: 'TagsManagement',
        component: () => import('@/views/admin/community/TagsManagement.vue'),
        meta: { requiresAuth: true, requiresAdmin: true }
      },
      {
        path: 'settings',
        name: 'SystemSettings',
        component: () => import('@/views/admin/SystemSettings.vue'),
        meta: { requiresAuth: true, requiresAdmin: true }
      }
    ]
  },
  {
    path: '*',
    redirect: '/'
  }
]

const router = new VueRouter({
  mode: 'history',
  base: process.env.BASE_URL,
  routes
})

// Navigation guard
router.beforeEach((to, from, next) => {
  const isLoggedIn = !!store.getters.token
  const isAdmin = store.getters.userInfo.administrator
  
  // 检查是否需要管理员权限
  if (to.matched.some(record => record.meta.requiresAdmin)) {
    if (!isLoggedIn) {
      next({
        path: '/login',
        query: { redirect: to.fullPath }
      })
    } else if (!isAdmin) {
      next({ path: '/' })
    } else {
      next()
    }
  }
  // 检查是否需要普通登录权限
  else if (to.matched.some(record => record.meta.requiresAuth)) {
    if (!isLoggedIn) {
      next({
        path: '/login',
        query: { redirect: to.fullPath }
      })
    } else {
      next()
    }
  } else {
    // 处理登录和注册页面的重定向 - 避免循环
    if (isLoggedIn && (to.path === '/login' || to.path === '/register')) {
      if (from.path === '/login' && to.path === '/') {
        next()
      } else {
        next({ path: isAdmin ? '/admin' : '/' })
      }
    } else {
      next()
    }
  }
})

export default router 