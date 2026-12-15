import { createPinia } from 'pinia'
import { createApp } from 'vue'
import { ElButton, ElForm, ElFormItem, ElIcon, ElInput, ElTag } from 'element-plus'
import 'element-plus/dist/index.css'
import 'element-plus/theme-chalk/dark/css-vars.css'

import App from './App.vue'
import router from './router'
import { useAuthStore } from './stores/auth'
import './styles/main.css'
import { registerUnauthorizedHandler } from './utils/authBridge'

const app = createApp(App)
const pinia = createPinia()

app.use(pinia)
app.use(router)
app.use(ElButton)
app.use(ElForm)
app.use(ElFormItem)
app.use(ElIcon)
app.use(ElInput)
app.use(ElTag)

const authStore = useAuthStore(pinia)
registerUnauthorizedHandler(() => {
  authStore.clearSession()
  const currentRoute = router.currentRoute.value
  if (currentRoute.name !== 'login') {
    router
      .replace({
        name: 'login',
        query: currentRoute.fullPath && currentRoute.fullPath !== '/'
          ? { redirect: currentRoute.fullPath }
          : {},
      })
      .catch(() => {})
  }
})

app.mount('#app')
