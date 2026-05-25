import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { authApi } from '@/api/auth'
import type { UserInfo } from '@/api/auth'

export const useAuthStore = defineStore('auth', () => {
  const user = ref<UserInfo | null>(null)
  const isLoggedIn = computed(() => user.value !== null && user.value.id > 0)
  const checkingAuth = ref(false)

  async function login(username: string, password: string): Promise<void> {
    await authApi.login({ username, password })
    await fetchUserInfo()
  }

  async function logout(): Promise<void> {
    try {
      await authApi.logout()
    } finally {
      user.value = null
    }
  }

  async function checkAuth(): Promise<void> {
    if (checkingAuth.value) return
    checkingAuth.value = true
    try {
      await authApi.refresh()
      await fetchUserInfo()
      if (!isLoggedIn.value) {
        user.value = null
        throw new Error('获取用户信息失败')
      }
    } catch {
      user.value = null
      throw new Error('认证失败')
    } finally {
      checkingAuth.value = false
    }
  }

  async function fetchUserInfo(): Promise<void> {
    const response = await authApi.me()
    const data = response.data?.data as UserInfo | undefined
    if (data && data.id > 0) {
      user.value = data
    }
  }

  return { user, isLoggedIn, checkingAuth, login, logout, checkAuth }
})
