import { useAuthStore } from '@/stores/auth'

export function hasRole(roles: string[]): boolean {
  const authStore = useAuthStore()
  if (!authStore.user) return false
  return roles.some(r => authStore.user!.roles.includes(r))
}

export function hasAnyRole(roles: string[]): boolean {
  return hasRole(roles)
}
