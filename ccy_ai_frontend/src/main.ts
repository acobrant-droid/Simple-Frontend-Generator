import { createApp } from 'vue'

import App from './App.vue'
import router from './router'

import Antd from 'ant-design-vue'
import 'ant-design-vue/dist/reset.css'

import '@/assets/styles/global.css'
import '@/access'

import { visionFocus } from '@/directives/visionFocus'
import { pinia } from '@/pinia'

const app = createApp(App)

app.use(pinia)
app.use(router)
app.use(Antd)

app.directive('vision-focus', visionFocus)

app.mount('#app')
