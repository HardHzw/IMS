import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { authApi } from '@/api/auth'
import type { UserInfo } from '@/api/auth'

export const useAuthStore = defineStore('auth', () => {
  const user = ref<UserInfo | null>(null)
  const isLoggedIn = computed(() => user.value !== null && user.value.id > 0)
  const authChecked = ref(false)
  let authPromise: Promise<void> | null = null

  async function login(username: string, password: string): Promise<void> {
    await authApi.login({ username, password })
    await fetchUserInfo()
    authChecked.value = true
  }

  async function logout(): Promise<void> {
    try {
      await authApi.logout()
    } finally {
      user.value = null
      authChecked.value = false
    }
  }

  async function checkAuth(): Promise<void> {
    if (authChecked.value && isLoggedIn.value) return
    if (authPromise) {
      await authPromise
      return
    }
    authPromise = (async () => {
      try {
        await authApi.refresh()
        await fetchUserInfo()
        if (!isLoggedIn.value) {
          user.value = null
          throw new Error('获取用户信息失败')
        }
        authChecked.value = true
      } catch {
        user.value = null
        authChecked.value = false
        throw new Error('认证失败')
      } finally {
        authPromise = null
      }
    })()
    await authPromise
  }

  async function fetchUserInfo(): Promise<void> {
    const response = await authApi.me()
    const data = response.data?.data as UserInfo | undefined
    if (data && data.id > 0) {
      user.value = data
    }
  }

  return { user, isLoggedIn, authChecked, login, logout, checkAuth }
})
