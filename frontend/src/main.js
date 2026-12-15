import { createPinia } from 'pinia'
import { createApp } from 'vue'
import { ElButton, ElIcon, ElTag } from 'element-plus'
import 'element-plus/dist/index.css'

import App from './App.vue'
import router from './router'
import './styles/main.css'

const app = createApp(App)

app.use(createPinia())
app.use(router)
app.use(ElButton)
app.use(ElIcon)
app.use(ElTag)
app.mount('#app')
