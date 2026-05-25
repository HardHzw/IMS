import { defineStore } from 'pinia'
import { ref, watch } from 'vue'

interface BreadcrumbItem {
  title: string
  path?: string
}

export const useAppStore = defineStore('app', () => {
  const sidebarCollapsed = ref(false)
  const breadcrumbs = ref<BreadcrumbItem[]>([])
  const darkMode = ref(false)

  function toggleSidebar(): void {
    sidebarCollapsed.value = !sidebarCollapsed.value
  }

  function setBreadcrumbs(items: BreadcrumbItem[]): void {
    breadcrumbs.value = items
  }

  function toggleDarkMode(): void {
    darkMode.value = !darkMode.value
  }

  function initTheme(): void {
    const saved = localStorage.getItem('theme')
    if (saved === 'dark') {
      darkMode.value = true
    } else if (saved === 'light') {
      darkMode.value = false
    } else {
      darkMode.value = window.matchMedia('(prefers-color-scheme: dark)').matches
    }
  }

  watch(darkMode, (val) => {
    if (val) {
      document.documentElement.classList.add('dark')
      localStorage.setItem('theme', 'dark')
    } else {
      document.documentElement.classList.remove('dark')
      localStorage.setItem('theme', 'light')
    }
  }, { immediate: true })

  return {
    sidebarCollapsed,
    breadcrumbs,
    darkMode,
    toggleSidebar,
    setBreadcrumbs,
    toggleDarkMode,
    initTheme,
  }
})
