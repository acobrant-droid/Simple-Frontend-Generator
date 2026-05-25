<template>
  <a-modal v-model:open="visible" title="部署成功" :footer="null" width="600px" class="cyber-modal">
    <div class="deploy-success">
      <div class="success-icon">
        <svg viewBox="0 0 48 48" width="48" height="48" fill="none">
          <circle cx="24" cy="24" r="22" stroke="#00ff88" stroke-width="1.5"/>
          <path d="M14 24l7 7 13-13" stroke="#00ff88" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round"/>
        </svg>
      </div>
      <h3>部署成功</h3>
      <p>你的节点已上线，可通过以下链路访问：</p>
      <div class="deploy-url">
        <a-input :value="deployUrl" readonly>
          <template #suffix>
            <a-button type="text" @click="handleCopyUrl">
              <CopyOutlined />
            </a-button>
          </template>
        </a-input>
      </div>
      <div class="deploy-actions">
        <a-button type="primary" class="btn-cyber" @click="handleOpenSite">访问网站</a-button>
        <a-button @click="handleClose">关闭</a-button>
      </div>
    </div>
  </a-modal>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { message } from '@/utils/cyberMessage'
import { CopyOutlined } from '@ant-design/icons-vue'

interface Props {
  open: boolean
  deployUrl: string
}

interface Emits {
  (e: 'update:open', value: boolean): void
  (e: 'open-site'): void
}

const props = defineProps<Props>()
const emit = defineEmits<Emits>()

const visible = computed({
  get: () => props.open,
  set: (value) => emit('update:open', value),
})

const handleCopyUrl = async () => {
  try {
    await navigator.clipboard.writeText(props.deployUrl)
    message.success('链接已复制到剪贴板')
  } catch (error) {
    console.error('复制失败：', error)
    message.error('复制失败')
  }
}

const handleOpenSite = () => {
  emit('open-site')
}

const handleClose = () => {
  visible.value = false
}
</script>

<style scoped>
.deploy-success {
  text-align: center;
  padding: 24px;
}

.success-icon {
  margin-bottom: 16px;
}

.deploy-success h3 {
  margin: 0 0 12px;
  font-family: var(--diroy-font-display);
  font-size: 18px;
  font-weight: 600;
  color: var(--diroy-green);
  letter-spacing: 0.08em;
}

.deploy-success p {
  margin: 0 0 24px;
  color: var(--diroy-text-dim);
  font-size: 13px;
}

.deploy-url {
  margin-bottom: 24px;
}

.deploy-actions {
  display: flex;
  gap: 12px;
  justify-content: center;
}

:deep(.ant-btn-primary.btn-cyber) {
  background: linear-gradient(135deg, rgba(0, 255, 136, 0.2), rgba(0, 229, 255, 0.1)) !important;
  border: 1px solid rgba(0, 255, 136, 0.35) !important;
  color: var(--diroy-green) !important;
  font-family: var(--diroy-font-display) !important;
  font-size: 12px !important;
  letter-spacing: 0.1em !important;
}
</style>
