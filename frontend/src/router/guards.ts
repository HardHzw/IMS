import router from './index'
import { useAuthStore } from '@/stores/auth'

export function setupRouterGuards(): void {
  router.beforeEach(async (to, _from, next) => {
    const authStore = useAuthStore()

    // Public routes
    if (to.meta.requiresAuth === false) {
      if (to.path === '/login' && authStore.isLoggedIn) {
        next('/dashboard')
      } else {
        next()
      }
      return
    }

    // Protected routes
    if (!authStore.isLoggedIn) {
      try {
        await authStore.checkAuth()
      } catch {
        next('/login')
        return
      }
    }

    if (!authStore.isLoggedIn) {
      next('/login')
      return
    }

    next()
  })
}
