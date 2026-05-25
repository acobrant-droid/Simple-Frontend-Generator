import axios from 'axios'
import { message } from '@/utils/cyberMessage'
import { API_BASE_URL } from '@/config/env'
import { useLoadingStore } from '@/stores/loadingStore'
import { pinia } from '@/pinia'

const myAxios = axios.create({
  baseURL: API_BASE_URL,
  timeout: 60000,
  withCredentials: true,
})

const loadingStore = useLoadingStore(pinia)

myAxios.interceptors.request.use(
  function (config) {
    loadingStore.add()
    return config
  },
  function (error) {
    loadingStore.done()
    return Promise.reject(error)
  },
)

myAxios.interceptors.response.use(
  function (response) {
    const { data } = response
    loadingStore.done()
    if (data.code === 40100) {
      if (
        !response.request.responseURL.includes('user/get/login') &&
        !window.location.pathname.includes('/user/login')
      ) {
        message.warning('请先登录')
        window.location.href = `/user/login?redirect=${window.location.href}`
      }
    }
    return response
  },
  function (error) {
    loadingStore.done()
    return Promise.reject(error)
  },
)

export default myAxios
