<template>
  <Transition name="terminal-fade">
    <div v-if="loadingStore.isLoading" class="terminal-loader">
      <div class="tl-left">
        <span class="tl-prefix">[DIRO]</span>
        <span class="tl-log">{{ currentLog }}</span>
      </div>
      <div class="tl-right">
        <span class="tl-cursor">_</span>
      </div>
    </div>
  </Transition>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue'
import { useLoadingStore } from '@/stores/loadingStore'

const loadingStore = useLoadingStore()

const LOGS = [
  '[SYS] Initializing node cluster...',
  '[NET] Establishing encrypted channel...',
  '[DATA] Parsing context tokens...',
  '[COMP] Compiling DAG dependencies...',
  '[AI] Loading model inference graph...',
  '[CACHE] Prefetching knowledge base...',
]

const currentLog = ref(LOGS[0])
let logIndex = 0
let timer: ReturnType<typeof setInterval> | null = null

onMounted(() => {
  timer = setInterval(() => {
    logIndex = (logIndex + 1) % LOGS.length
    currentLog.value = LOGS[logIndex]
  }, 300)
})

onUnmounted(() => {
  if (timer) clearInterval(timer)
})
</script>

<style scoped>
.terminal-loader {
  position: fixed;
  top: 56px;
  left: 0;
  right: 0;
  z-index: 200;
  height: 28px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  background: rgba(0, 0, 0, 0.85);
  border-bottom: 1px solid rgba(0, 229, 255, 0.15);
  backdrop-filter: blur(8px);
  -webkit-backdrop-filter: blur(8px);
  font-family: 'Fira Code', monospace;
  font-size: 11px;
  letter-spacing: 0.04em;
}

.tl-left {
  display: flex;
  align-items: center;
  gap: 10px;
}

.tl-prefix {
  color: var(--diroy-cyan);
  font-weight: 600;
}

.tl-log {
  color: rgba(0, 229, 255, 0.5);
}

.tl-right {
  color: var(--diroy-green);
}

.tl-cursor {
  animation: blink 0.6s step-end infinite;
}

@keyframes blink {
  0%, 100% { opacity: 1; }
  50% { opacity: 0; }
}

.terminal-fade-enter-active {
  transition: opacity 0.2s ease, transform 0.2s ease;
}

.terminal-fade-leave-active {
  transition: opacity 0.15s ease, transform 0.15s ease;
}

.terminal-fade-enter-from {
  opacity: 0;
  transform: translateY(-100%);
}

.terminal-fade-leave-to {
  opacity: 0;
  transform: translateY(-100%);
}
</style>
