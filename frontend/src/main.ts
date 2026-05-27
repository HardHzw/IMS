import { createApp } from 'vue'
import { createPinia } from 'pinia'
import ElementPlus from 'element-plus'
import zhCn from 'element-plus/es/locale/lang/zh-cn'
import 'element-plus/dist/index.css'

import * as ElementPlusIconsVue from '@element-plus/icons-vue'
import App from './App.vue'
import router from './router'
import { setupRouterGuards } from './router/guards'
import { useAppStore } from './stores/app'
import { gsapDirectives } from './plugins/gsapDirectives'
import './styles/variables.scss'
import './styles/global.scss'
import './styles/element-overrides.scss'
import './styles/utilities.scss'
import './styles/transitions.scss'
import './styles/background-effects.scss'
import './styles/micro-interactions.scss'

const app = createApp(App)

for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(key, component)
}

const pinia = createPinia()
app.use(pinia)
app.use(router)
app.use(ElementPlus, { locale: zhCn })
app.use(gsapDirectives)

setupRouterGuards()

app.mount('#app')

const appStore = useAppStore()
appStore.initTheme()
