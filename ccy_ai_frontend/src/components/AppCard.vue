<template>
  <div class="app-card glass-panel" :class="{ 'app-card--featured': featured }">
    <div class="app-preview">
      <img v-if="app.cover" :src="app.cover" :alt="app.appName" />
      <div v-else class="app-placeholder">
        <svg viewBox="0 0 48 48" width="48" height="48" fill="none">
          <rect x="4" y="4" width="40" height="40" rx="4" stroke="currentColor" stroke-width="1.5" opacity="0.3"/>
          <path d="M16 32V16l8 4-8 4v8" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" opacity="0.6"/>
          <line x1="24" y1="24" x2="36" y2="24" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" opacity="0.4"/>
          <line x1="24" y1="30" x2="32" y2="30" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" opacity="0.3"/>
        </svg>
      </div>
      <div class="app-overlay">
        <a-space>
          <a-button type="primary" class="btn-cyber" @click="handleViewChat">查看对话</a-button>
          <a-button v-if="app.deployKey" type="default" @click="handleViewWork">查看作品</a-button>
        </a-space>
      </div>
      <div v-if="featured" class="featured-badge">
        <span>FEATURED</span>
      </div>
    </div>
    <div class="app-info">
      <div class="app-info-left">
        <a-avatar :src="app.user?.userAvatar" :size="36">
          {{ app.user?.userName?.charAt(0) || 'U' }}
        </a-avatar>
      </div>
      <div class="app-info-right">
        <h3 class="app-title">{{ app.appName || '未命名应用' }}</h3>
        <p class="app-author">
          {{ app.user?.userName || (featured ? '官方' : '未知用户') }}
        </p>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
interface Props {
  app: API.AppVO
  featured?: boolean
}

interface Emits {
  (e: 'view-chat', appId: string | number | undefined): void
  (e: 'view-work', app: API.AppVO): void
}

const props = withDefaults(defineProps<Props>(), {
  featured: false,
})

const emit = defineEmits<Emits>()

const handleViewChat = () => {
  emit('view-chat', props.app.id)
}

const handleViewWork = () => {
  emit('view-work', props.app)
}
</script>

<style scoped>
.app-card {
  overflow: hidden;
  border: 1px solid var(--diroy-border);
  transition: all 0.3s cubic-bezier(0.22, 0.61, 0.36, 1);
  cursor: pointer;
  position: relative;
}

.app-card::before {
  content: '';
  position: absolute;
  inset: -1px;
  border: 1px solid transparent;
  transition: all 0.3s ease;
  pointer-events: none;
  z-index: 2;
}

.app-card:hover {
  transform: translateY(-4px);
  border-color: rgba(0, 229, 255, 0.3);
  box-shadow: 0 8px 32px rgba(0, 229, 255, 0.1);
}

.app-card:hover::before {
  border-color: rgba(0, 229, 255, 0.25);
}

.app-card--featured {
  border-color: rgba(179, 102, 255, 0.15);
}

.app-card--featured:hover {
  border-color: rgba(179, 102, 255, 0.4);
  box-shadow: 0 8px 32px rgba(179, 102, 255, 0.1);
}

.app-preview {
  height: 180px;
  background: rgba(0, 0, 0, 0.3);
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  position: relative;
}

.app-preview img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.app-placeholder {
  color: rgba(0, 229, 255, 0.15);
  display: flex;
  align-items: center;
  justify-content: center;
}

.app-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(6, 11, 20, 0.85);
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity 0.3s ease;
  backdrop-filter: blur(4px);
  -webkit-backdrop-filter: blur(4px);
}

.app-card:hover .app-overlay {
  opacity: 1;
}

.app-overlay :deep(.ant-btn) {
  font-family: var(--diroy-font-display);
  font-size: 11px;
  letter-spacing: 0.08em;
}

.app-overlay :deep(.ant-btn-primary) {
  background: linear-gradient(135deg, rgba(0, 229, 255, 0.25), rgba(179, 102, 255, 0.15));
  border: 1px solid rgba(0, 229, 255, 0.4);
  color: var(--diroy-cyan);
}

.app-overlay :deep(.ant-btn-default) {
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.1);
  color: rgba(255, 255, 255, 0.7);
}

.featured-badge {
  position: absolute;
  top: 10px;
  right: 10px;
  background: rgba(179, 102, 255, 0.2);
  border: 1px solid rgba(179, 102, 255, 0.3);
  padding: 3px 10px;
  font-family: var(--diroy-font-mono);
  font-size: 9px;
  letter-spacing: 0.12em;
  color: var(--diroy-purple);
}

.app-info {
  padding: 14px;
  display: flex;
  align-items: center;
  gap: 12px;
  border-top: 1px solid rgba(0, 229, 255, 0.06);
}

.app-info-left {
  flex-shrink: 0;
}

.app-info-right {
  flex: 1;
  min-width: 0;
}

.app-title {
  font-size: 14px;
  font-weight: 500;
  margin: 0 0 2px;
  color: var(--diroy-text);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.app-author {
  font-size: 12px;
  color: var(--diroy-text-dim);
  margin: 0;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
</style>
