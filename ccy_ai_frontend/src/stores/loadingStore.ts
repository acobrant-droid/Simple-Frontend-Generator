import { ref, computed } from 'vue'
import { defineStore } from 'pinia'

export const useLoadingStore = defineStore('loading', () => {
  const pendingCount = ref(0)

  const add = () => {
    pendingCount.value++
  }

  const done = () => {
    if (pendingCount.value > 0) {
      pendingCount.value--
    }
  }

  const isLoading = computed(() => pendingCount.value > 0)

  return { pendingCount, add, done, isLoading }
})
