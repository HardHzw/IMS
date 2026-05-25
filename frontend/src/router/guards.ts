import router from './index'
import { useAuthStore } from '@/stores/auth'

export function setupRouterGuards(): void {
  let isRefreshing = false

  router.beforeEach(async (to, _from, next) => {
    const authStore = useAuthStore()

    if (to.meta.requiresAuth === false) {
      if (to.path === '/login' && authStore.isLoggedIn) {
        next('/dashboard')
      } else {
        next()
      }
      return
    }

    if (authStore.isLoggedIn) {
      next()
      return
    }

    if (isRefreshing) {
      next('/login')
      return
    }

    isRefreshing = true
    try {
      await authStore.checkAuth()
      if (authStore.isLoggedIn) {
        next()
      } else {
        next('/login')
      }
    } catch {
      next('/login')
    } finally {
      isRefreshing = false
    }
  })
}
