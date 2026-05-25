<template>
  <div id="appChatPage">
    <!-- 顶部栏 -->
    <div class="header-bar">
      <div class="header-left">
        <h1 class="app-name">{{ appInfo?.appName || '网站生成器' }}</h1>
        <a-tag v-if="appInfo?.codeGenType" color="blue" class="code-gen-type-tag">
          {{ formatCodeGenType(appInfo.codeGenType) }}
        </a-tag>
      </div>
      <div class="header-right">
        <a-button type="default" @click="showAppDetail">
          <template #icon>
            <InfoCircleOutlined />
          </template>
          应用详情
        </a-button>
        <a-button
          v-if="isOwner || isAdmin"
          type="default"
          @click="handleDownload"
          :loading="downloading"
        >
          <template #icon>
            <DownloadOutlined />
          </template>
          下载代码
        </a-button>
        <a-button
          v-if="isOwner || isAdmin"
          type="primary"
          @click="handleDeploy"
          :loading="deploying"
        >
          <template #icon>
            <CloudUploadOutlined />
          </template>
          部署
        </a-button>
      </div>
    </div>

    <!-- 主要内容区域 -->
    <div class="main-content">
      <!-- 左侧对话区域 -->
      <div class="chat-section">
        <!-- 消息区域 -->
        <div class="messages-container" ref="messagesContainer">
          <!-- 加载更多历史消息 -->
          <div v-if="hasMoreHistory" class="load-more-container">
            <a-button type="link" :loading="isLoadingHistory" @click="loadMoreHistory">
              {{ isLoadingHistory ? '加载中...' : '加载更多历史消息' }}
            </a-button>
          </div>

          <div v-for="(message, index) in messages" :key="index" class="message-item">
            <div v-if="message.type === 'user'" class="user-message">
              <div class="message-content">{{ message.content }}</div>
              <div class="message-avatar">
                <a-avatar :src="loginUserStore.loginUser.userAvatar" />
              </div>
            </div>
            <div v-else class="ai-message">
              <div class="message-avatar">
                <a-avatar :src="aiAvatar" />
              </div>
              <div class="message-content">
                <MarkdownRenderer v-if="message.content" :content="message.content" />
                <div v-if="message.loading" class="loading-indicator">
                  <span class="spin-term">_</span>
                  <span>AI 正在思考...</span>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 选中元素信息展示 -->
        <a-alert
            v-if="selectedElementInfo"
            class="selected-element-alert"
            type="info"
            closable
            @close="clearSelectedElement"
        >
          <template #message>
            <div class="selected-element-info">
              <div class="element-header">
                <span class="element-tag">
                  选中元素：{{ selectedElementInfo.tagName.toLowerCase() }}
                </span>
                <span v-if="selectedElementInfo.id" class="element-id">
                  #{{ selectedElementInfo.id }}
                </span>
                <span v-if="selectedElementInfo.className" class="element-class">
                  .{{ selectedElementInfo.className.split(' ').join('.') }}
                </span>
              </div>
              <div class="element-details">
                <div v-if="selectedElementInfo.textContent" class="element-item">
                  内容: {{ selectedElementInfo.textContent.substring(0, 50) }}
                  {{ selectedElementInfo.textContent.length > 50 ? '...' : '' }}
                </div>
                <div v-if="selectedElementInfo.pagePath" class="element-item">
                  页面路径: {{ selectedElementInfo.pagePath }}
                </div>
                <div class="element-item">
                  选择器:
                  <code class="element-selector-code">{{ selectedElementInfo.selector }}</code>
                </div>
              </div>
            </div>
          </template>
        </a-alert>

        <!-- 编辑确认提示 -->
        <a-alert
          v-if="editedElementData"
          class="selected-element-alert"
          type="warning"
          closable
          @close="clearEditedElement"
        >
          <template #message>
            <div class="selected-element-info">
              <div class="element-header">
                <span class="element-tag">已编辑文本</span>
              </div>
              <div class="element-details">
                <div class="element-item">
                  原内容: <strong>{{ editedElementData.oldText }}</strong>
                </div>
                <div class="element-item">
                  新内容: <strong style="color: #fa8c16;">{{ editedElementData.newText }}</strong>
                </div>
                <div class="element-item">
                  选择器:
                  <code class="element-selector-code">{{ editedElementData.elementInfo.selector }}</code>
                </div>
              </div>
              <div style="margin-top: 8px; display: flex; gap: 8px;">
                <a-button size="small" type="primary" @click="confirmEditSend">提交修改</a-button>
                <a-button size="small" @click="clearEditedElement">取消</a-button>
              </div>
            </div>
          </template>
        </a-alert>

        <!-- 用户消息输入框 -->
        <div class="input-container">
          <div class="input-wrapper">
            <!-- 图片预览 -->
            <div v-if="uploadedImageUrl" class="image-preview">
              <img :src="uploadedImageUrl" alt="上传图片预览" />
              <a-button type="link" danger size="small" class="remove-image-btn" @click="removeImage">
                <template #icon><CloseOutlined /></template>
              </a-button>
            </div>
            <a-tooltip v-if="!isOwner" title="无法在别人的作品下对话哦~" placement="top">
              <a-textarea
                  v-model:value="userInput"
                  :placeholder="getInputPlaceholder()"
                  :rows="4"
                  :maxlength="1000"
                  @keydown.enter.prevent="sendMessage"
                  :disabled="isGenerating || !isOwner"
              />
            </a-tooltip>
            <a-textarea
                v-else
                v-model:value="userInput"
                :placeholder="getInputPlaceholder()"
                :rows="4"
                :maxlength="1000"
                @keydown.enter.prevent="sendMessage"
                :disabled="isGenerating"
            />
            <div class="input-actions">
              <input
                  ref="imageInput"
                  type="file"
                  accept="image/*"
                  style="display: none"
                  @change="handleImageUpload"
              />
              <a-button
                  type="text"
                  @click="triggerImageUpload"
                  :disabled="isGenerating || !isOwner"
                  :loading="uploadingImage"
              >
                <template #icon><CameraOutlined /></template>
              </a-button>
              <a-button
                  type="primary"
                  @click="sendMessage"
                  :loading="isGenerating"
                  :disabled="!isOwner"
              >
                <template #icon>
                  <SendOutlined />
                </template>
              </a-button>
            </div>
          </div>
        </div>
      </div>
      <!-- 右侧网页展示区域 -->
      <div class="preview-section">
        <div class="preview-header">
          <h3>生成后的网页展示</h3>
          <div class="preview-actions">
            <a-button
                v-if="isOwner && previewUrl"
                type="link"
                :danger="isEditMode"
                @click="toggleEditMode"
                :class="{ 'edit-mode-active': isEditMode }"
                style="padding: 0; height: auto; margin-right: 12px"
            >
              <template #icon>
                <EditOutlined />
              </template>
              {{ isEditMode ? '退出编辑' : '编辑模式' }}
            </a-button>
            <a-button v-if="previewUrl" type="link" @click="openInNewTab">
              <template #icon>
                <ExportOutlined />
              </template>
              新窗口打开
            </a-button>
          </div>
        </div>
        <div class="preview-content">
          <div v-if="!previewUrl && !isGenerating" class="preview-placeholder">
            <svg class="placeholder-svg" viewBox="0 0 48 48" width="48" height="48" fill="none">
              <circle cx="24" cy="24" r="20" stroke="currentColor" stroke-width="1.5" opacity="0.2"/>
              <path d="M24 4a42 42 0 0 1 8 20 42 42 0 0 1-8 20 42 42 0 0 1-8-20A42 42 0 0 1 24 4z" stroke="currentColor" stroke-width="1.2" opacity="0.3"/>
              <line x1="4" y1="24" x2="44" y2="24" stroke="currentColor" stroke-width="1" opacity="0.2"/>
              <line x1="24" y1="4" x2="24" y2="10" stroke="currentColor" stroke-width="1" opacity="0.25"/>
              <line x1="24" y1="38" x2="24" y2="44" stroke="currentColor" stroke-width="1" opacity="0.25"/>
            </svg>
            <p>等待生成完成后在此展示</p>
          </div>
          <div v-else-if="isGenerating" class="preview-loading">
            <span class="spin-term spin-term-lg">_</span>
            <p>正在生成网站...</p>
          </div>
          <iframe
              v-else
              :key="previewUrl"
              :src="previewUrl"
              class="preview-iframe"
              frameborder="0"
              @load="onIframeLoad"
          ></iframe>
        </div>
      </div>
    </div>

    <!-- 应用详情弹窗 -->
    <AppDetailModal
        v-model:open="appDetailVisible"
        :app="appInfo"
        :show-actions="isOwner || isAdmin"
        @edit="editApp"
        @delete="deleteApp"
    />

    <!-- 部署成功弹窗 -->
    <a-modal
      v-model:open="deployVisible"
      title="部署成功"
      :footer="null"
      @cancel="deployVisible = false"
    >
      <div style="text-align: center; padding: 16px 0">
        <p style="font-size: 16px; margin-bottom: 12px">您的应用已成功部署</p>
        <a-input
          :value="deployedUrl"
          readonly
          size="large"
          style="margin-bottom: 12px"
        />
        <div style="text-align: center; margin-top: 12px">
          <a-button type="primary" @click="handleOpenDeployUrl">在新窗口打开</a-button>
        </div>
      </div>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, nextTick, onUnmounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { message } from '@/utils/cyberMessage'
import { useLoginUserStore } from '@/stores/loginUser'
import {
  getAppVoById,
  deleteApp as deleteAppApi,
  deployApp,
  rebuildApp,
} from '@/api/appController'
import { listLatestChatHistory, listChatHistoryBefore } from '@/api/chatHistoryController'
import { CodeGenTypeEnum, formatCodeGenType } from '@/utils/codeGenTypes'
import request from '@/request'

import MarkdownRenderer from '@/components/MarkdownRenderer.vue'
import AppDetailModal from '@/components/AppDetailModal.vue'
import aiAvatar from '@/assets/aiAvatar.png'
import { API_BASE_URL, getStaticPreviewUrl } from '@/config/env'
import { VisualEditor, type ElementInfo } from '@/utils/visualEditor'

import {
  SendOutlined,
  ExportOutlined,
  InfoCircleOutlined,
  EditOutlined,
  CloudUploadOutlined,
  DownloadOutlined,
  CameraOutlined,
  CloseOutlined,
} from '@ant-design/icons-vue'

const route = useRoute()
const router = useRouter()
const loginUserStore = useLoginUserStore()

// 应用信息
const appInfo = ref<API.AppVO>()
const appId = ref<any>()

// 对话相关
interface Message {
  type: 'user' | 'ai'
  content: string
  loading?: boolean
  createTime?: string
}

const messages = ref<Message[]>([])
const userInput = ref('')
const isGenerating = ref(false)
const messagesContainer = ref<HTMLElement>()

// 历史消息加载相关
const lastCursorId = ref<number | null>(null)
const hasMoreHistory = ref(false)
const isLoadingHistory = ref(false)
const HISTORY_PAGE_SIZE = 10

// 预览相关
const previewUrl = ref('')
const previewReady = ref(false)

// 可视化编辑相关
const isEditMode = ref(false)
const selectedElementInfo = ref<ElementInfo | null>(null)
const isEditRequest = ref(false)
const editedElementData = ref<{ oldText: string; newText: string; elementInfo: ElementInfo } | null>(null)
const visualEditor = new VisualEditor({
  onElementSelected: (elementInfo: ElementInfo) => {
    selectedElementInfo.value = elementInfo
  },
  onElementEdited: (data) => {
    editedElementData.value = data
  },
})

// 图片上传相关
const uploadedImageUrl = ref('')
const uploadingImage = ref(false)
const imageInput = ref<HTMLInputElement | null>(null)

// 权限相关
const isOwner = computed(() => {
  return appInfo.value?.userId === loginUserStore.loginUser.id
})

const isAdmin = computed(() => {
  return loginUserStore.loginUser.userRole === 'admin'
})

// 应用详情相关
const appDetailVisible = ref(false)

const showAppDetail = () => {
  appDetailVisible.value = true
}

// 部署应用
const deploying = ref(false)
const deployVisible = ref(false)
const deployedUrl = ref('')

const handleDeploy = async () => {
  if (!appId.value) return
  deploying.value = true
  try {
    const res = await deployApp({ appId: appId.value })
    if (res.data.code === 0 && res.data.data) {
      deployedUrl.value = res.data.data
      deployVisible.value = true
      message.success('部署成功')
    } else {
      message.error('部署失败：' + res.data.message)
    }
  } catch (error) {
    console.error('部署失败：', error)
    message.error('部署失败，请重试')
  } finally {
    deploying.value = false
  }
}

const handleOpenDeployUrl = () => {
  window.open(deployedUrl.value, '_blank')
  deployVisible.value = false
}

// 下载代码
const downloading = ref(false)

const handleDownload = async () => {
  if (!appId.value) {
    message.error('应用ID不存在')
    return
  }
  downloading.value = true
  try {
    const url = `${API_BASE_URL}/app/download/${appId.value}`
    const response = await fetch(url, {
      method: 'GET',
      credentials: 'include',
    })
    if (!response.ok) {
      throw new Error(`下载失败: ${response.status}`)
    }
    // 获取文件名
    const contentDisposition = response.headers.get('Content-Disposition')
    const fileName = contentDisposition?.match(/filename="(.+)"/)?.[1] || `app-${appId.value}.zip`
    // 下载文件
    const blob = await response.blob()
    const downloadUrl = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = downloadUrl
    link.download = fileName
    link.click()
    // 清理
    window.URL.revokeObjectURL(downloadUrl)
    message.success('代码下载成功')
  } catch (error) {
    console.error('下载失败：', error)
    message.error('下载失败，请重试')
  } finally {
    downloading.value = false
  }
}

// 获取应用信息
const fetchAppInfo = async () => {
  const id = route.params.id as string
  if (!id) {
    message.error('应用ID不存在')
    router.push('/')
    return
  }

  appId.value = id

  try {
    const res = await getAppVoById({ id: id as unknown as number })
    if (res.data.code === 0 && res.data.data) {
      appInfo.value = res.data.data
      updatePreview()
    } else {
      message.error('获取应用信息失败')
      router.push('/')
    }
  } catch (error) {
    console.error('获取应用信息失败：', error)
    message.error('获取应用信息失败')
    router.push('/')
  }
}

// 加载对话历史
const loadChatHistory = async () => {
  try {
    const res = await listLatestChatHistory({
      appId: appId.value,
      limit: HISTORY_PAGE_SIZE,
    })
    if (res.data.code === 0 && res.data.data) {
      const historyList = res.data.data
      if (historyList.length > 0) {
        const sorted = [...historyList].reverse()
        messages.value = sorted.map((item: API.ChatHistory) => ({
          type: item.messageType === 'user' ? 'user' : 'ai',
          content: item.message || '',
          createTime: item.createTime,
        }))
        lastCursorId.value = historyList[historyList.length - 1].id ?? null
        hasMoreHistory.value = historyList.length >= HISTORY_PAGE_SIZE

        // 有历史消息时展示预览
        if (sorted.length >= 2) {
          updatePreview()
        }
        await nextTick()
        scrollToBottom()
      } else {
        // 无历史消息：自己的 App 且有 initPrompt 才自动发送
        if (appInfo.value?.initPrompt && isOwner.value) {
          await sendInitialMessage(appInfo.value.initPrompt)
        }
      }
    }
  } catch (error) {
    console.error('加载对话历史失败：', error)
  }
}

// 加载更多历史消息（游标分页）
const loadMoreHistory = async () => {
  if (isLoadingHistory.value || !lastCursorId.value) return
  isLoadingHistory.value = true
  try {
    const res = await listChatHistoryBefore({
      appId: appId.value,
      cursorId: lastCursorId.value,
      limit: HISTORY_PAGE_SIZE,
    })
    if (res.data.code === 0 && res.data.data) {
      const list = res.data.data
      if (list.length > 0) {
        // 服务端返回倒序，翻转为正序后插入头部
        const sorted = [...list].reverse()
        messages.value = [
          ...sorted.map((item: API.ChatHistory) => ({
            type: item.messageType === 'user' ? 'user' : 'ai',
            content: item.message || '',
            createTime: item.createTime,
          })),
          ...messages.value,
        ]
        lastCursorId.value = list[list.length - 1].id ?? null
        hasMoreHistory.value = list.length >= HISTORY_PAGE_SIZE
      } else {
        hasMoreHistory.value = false
      }
    }
  } catch (error) {
    console.error('加载更多历史消息失败：', error)
  } finally {
    isLoadingHistory.value = false
  }
}

// 发送初始消息
const sendInitialMessage = async (prompt: string) => {
  messages.value.push({
    type: 'user',
    content: prompt,
  })

  const aiMessageIndex = messages.value.length
  messages.value.push({
    type: 'ai',
    content: '',
    loading: true,
  })

  await nextTick()
  scrollToBottom()

  isGenerating.value = true
  await generateCode(prompt, aiMessageIndex)
}

// 图片上传相关
const triggerImageUpload = () => {
  imageInput.value?.click()
}

const handleImageUpload = async (event: Event) => {
  const target = event.target as HTMLInputElement
  const file = target.files?.[0]
  if (!file) return
  uploadingImage.value = true
  try {
    const formData = new FormData()
    formData.append('file', file)
    const res = await fetch(`${API_BASE_URL}/file/upload`, {
      method: 'POST',
      body: formData,
      credentials: 'include',
    })
    const data = await res.json()
    if (data.code === 0 && data.data) {
      uploadedImageUrl.value = data.data
      message.success('图片上传成功')
    } else {
      message.error('图片上传失败: ' + data.message)
    }
  } catch (error) {
    console.error('图片上传失败：', error)
    message.error('图片上传失败')
  } finally {
    uploadingImage.value = false
    target.value = ''
  }
}

const removeImage = () => {
  uploadedImageUrl.value = ''
}

// 发送消息
const sendMessage = async () => {
  if (!userInput.value.trim() || isGenerating.value) {
    return
  }

  let message = userInput.value.trim()
  // 如果有上传的图片，将图片URL添加到消息中
  if (uploadedImageUrl.value) {
    message = `[图片]${uploadedImageUrl.value}\n${message}`
    uploadedImageUrl.value = ''
  }
  // 如果有选中的元素，将元素信息添加到提示词中
  if (selectedElementInfo.value) {
    isEditRequest.value = true
    let elementContext = `\n\n选中元素信息：`
    if (selectedElementInfo.value.pagePath) {
      elementContext += `\n- 页面路径: ${selectedElementInfo.value.pagePath}`
    }
    elementContext += `\n- 标签: ${selectedElementInfo.value.tagName.toLowerCase()}\n- 选择器: ${selectedElementInfo.value.selector}`
    if (selectedElementInfo.value.textContent) {
      elementContext += `\n- 当前内容: ${selectedElementInfo.value.textContent.substring(0, 100)}`
    }
    message += elementContext
  }
  userInput.value = ''
  messages.value.push({
    type: 'user',
    content: message,
  })

  if (selectedElementInfo.value) {
    clearSelectedElement()
    if (isEditMode.value) {
      toggleEditMode()
    }
  }

  const aiMessageIndex = messages.value.length
  messages.value.push({
    type: 'ai',
    content: '',
    loading: true,
  })

  await nextTick()
  scrollToBottom()

  isGenerating.value = true
  await generateCode(message, aiMessageIndex)
}

// 生成代码 - 使用 EventSource 处理流式响应
const generateCode = async (userMessage: string, aiMessageIndex: number) => {
  let eventSource: EventSource | null = null
  let streamCompleted = false

  try {
    const baseURL = request.defaults.baseURL || API_BASE_URL

    const params = new URLSearchParams({
      appId: appId.value || '',
      message: userMessage,
    })

    const url = `${baseURL}/app/chat/gen/code?${params}`

    eventSource = new EventSource(url, {
      withCredentials: true,
    })

    let fullContent = ''

    eventSource.onmessage = function (event) {
      if (streamCompleted) return

      try {
        const parsed = JSON.parse(event.data)
        const content = parsed.d

        if (content !== undefined && content !== null) {
          fullContent += content
          messages.value[aiMessageIndex].content = fullContent
          messages.value[aiMessageIndex].loading = false
          scrollToBottom()
        }
      } catch (error) {
        console.error('解析消息失败:', error)
        handleError(error, aiMessageIndex)
      }
    }

    eventSource.addEventListener('done', function () {
      if (streamCompleted) return

      streamCompleted = true
      isGenerating.value = false
      eventSource?.close()

      handleAfterGenerate()
    })

    eventSource.onerror = function () {
      if (streamCompleted || !isGenerating.value) return
      if (eventSource?.readyState === EventSource.CONNECTING) {
        streamCompleted = true
        eventSource?.close()

        handleAfterGenerate()
      } else {
        handleError(new Error('SSE连接错误'), aiMessageIndex)
      }
    }
  } catch (error) {
    console.error('创建 EventSource 失败：', error)
    handleError(error, aiMessageIndex)
  }
}

// 生成完成后的统一处理（普通刷新 or Vue 重建）
const handleAfterGenerate = async () => {
  const codeGenType = appInfo.value?.codeGenType || CodeGenTypeEnum.HTML
  if (isEditRequest.value && codeGenType === CodeGenTypeEnum.VUE_PROJECT) {
    message.loading('正在重新构建预览，请稍候...', 0)
    try {
      await rebuildApp({ appId: appId.value })
      message.destroy()
      message.success('预览已更新')
    } catch (error) {
      message.destroy()
      console.error('重新构建失败：', error)
      message.warning('预览构建失败，请尝试部署查看最新效果')
    }
  }
  isEditRequest.value = false
  pollPreview()
}

const pollPreview = async () => {
  const codeGenType = appInfo.value?.codeGenType || CodeGenTypeEnum.HTML
  const baseUrl = getStaticPreviewUrl(codeGenType, appId.value)
  const maxRetries = 10
  for (let i = 0; i < maxRetries; i++) {
    try {
      const res = await fetch(baseUrl, { method: 'HEAD', cache: 'no-cache' })
      if (res.ok) {
        previewUrl.value = baseUrl + '?t=' + Date.now()
        previewReady.value = true
        isGenerating.value = false
        return
      }
    } catch {}
    await new Promise((r) => setTimeout(r, 100))
  }
  previewUrl.value = baseUrl + '?t=' + Date.now()
  previewReady.value = true
  isGenerating.value = false
}

// 错误处理函数
const handleError = (error: unknown, aiMessageIndex: number) => {
  console.error('生成代码失败：', error)
  messages.value[aiMessageIndex].content = '抱歉，生成过程中出现了错误，请重试。'
  messages.value[aiMessageIndex].loading = false
  message.error('生成失败，请重试')
  isGenerating.value = false
}

// 更新预览
const updatePreview = () => {
  if (appId.value) {
    const codeGenType = appInfo.value?.codeGenType || CodeGenTypeEnum.HTML
    const ts = Date.now()
    const newPreviewUrl = getStaticPreviewUrl(codeGenType, appId.value) + '?t=' + ts
    previewUrl.value = newPreviewUrl
    previewReady.value = true
  }
}

// 滚动到底部
const scrollToBottom = () => {
  if (messagesContainer.value) {
    messagesContainer.value.scrollTop = messagesContainer.value.scrollHeight
  }
}

// 在新窗口打开预览
const openInNewTab = () => {
  if (previewUrl.value) {
    window.open(previewUrl.value, '_blank')
  }
}

// iframe加载完成
const onIframeLoad = () => {
  previewReady.value = true
  const iframe = document.querySelector('.preview-iframe') as HTMLIFrameElement
  if (iframe) {
    visualEditor.init(iframe)
    visualEditor.onIframeLoad()
  }
}

// 编辑应用
const editApp = () => {
  if (appInfo.value?.id) {
    router.push(`/app/edit/${appInfo.value.id}`)
  }
}

// 删除应用
const deleteApp = async () => {
  if (!appInfo.value?.id) return

  try {
    const res = await deleteAppApi({ id: appInfo.value.id })
    if (res.data.code === 0) {
      message.success('删除成功')
      appDetailVisible.value = false
      router.push('/')
    } else {
      message.error('删除失败：' + res.data.message)
    }
  } catch (error) {
    console.error('删除失败：', error)
    message.error('删除失败')
  }
}

// 可视化编辑相关函数
const toggleEditMode = () => {
  const iframe = document.querySelector('.preview-iframe') as HTMLIFrameElement
  if (!iframe) {
    message.warning('请等待页面加载完成')
    return
  }
  if (!previewReady.value) {
    message.warning('请等待页面加载完成')
    return
  }
  const newEditMode = visualEditor.toggleEditMode()
  isEditMode.value = newEditMode
}

const clearSelectedElement = () => {
  selectedElementInfo.value = null
  editedElementData.value = null
  visualEditor.clearSelection()
}

const clearEditedElement = () => {
  editedElementData.value = null
}

const confirmEditSend = () => {
  if (!editedElementData.value) return
  const { oldText, newText, elementInfo } = editedElementData.value
  userInput.value = `将该元素从'${oldText}'修改为'${newText}'`
  // 用旧文本覆盖 elementInfo，确保 AI 看到的是修改前的"当前内容"
  elementInfo.textContent = oldText
  selectedElementInfo.value = elementInfo
  editedElementData.value = null
  sendMessage()
}

const getInputPlaceholder = () => {
  if (selectedElementInfo.value) {
    return `正在编辑 ${selectedElementInfo.value.tagName.toLowerCase()} 元素，描述您想要的修改...`
  }
  return '请描述你想生成的网站，越详细效果越好哦'
}

// 页面加载时获取应用信息
onMounted(async () => {
  await fetchAppInfo()
  if (appId.value) {
    await loadChatHistory()
  }

  window.addEventListener('message', (event) => {
    visualEditor.handleIframeMessage(event)
  })
})

// 清理资源
onUnmounted(() => {
})
</script>

<style scoped>
#appChatPage {
  height: 100vh;
  display: flex;
  flex-direction: column;
  padding: 16px;
}

.header-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 12px 16px;
  border-bottom: 1px solid var(--diroy-border);
  margin-bottom: 12px;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.app-name {
  margin: 0;
  font-size: 17px;
  font-weight: 600;
  color: var(--diroy-cyan);
  font-family: var(--diroy-font-display);
  letter-spacing: 0.04em;
}

.header-right {
  display: flex;
  gap: 8px;
}

.main-content {
  flex: 1;
  display: flex;
  gap: 12px;
  padding: 0;
  overflow: hidden;
}

.chat-section {
  flex: 2;
  display: flex;
  flex-direction: column;
  background: var(--diroy-bg-panel);
  border: 1px solid var(--diroy-border);
  overflow: hidden;
}

.messages-container {
  flex: 0.9;
  padding: 16px;
  overflow-y: auto;
  scroll-behavior: smooth;
}

.load-more-container {
  text-align: center;
  padding: 8px 0 12px;
}

.message-item {
  margin-bottom: 12px;
}

.user-message {
  display: flex;
  justify-content: flex-end;
  align-items: flex-start;
  gap: 8px;
}

.ai-message {
  display: flex;
  justify-content: flex-start;
  align-items: flex-start;
  gap: 8px;
}

.message-content {
  max-width: 70%;
  padding: 12px 14px;
  line-height: 1.5;
  word-wrap: break-word;
  font-size: 13px;
}

.user-message .message-content {
  background: linear-gradient(135deg, rgba(0, 229, 255, 0.2), rgba(0, 229, 255, 0.1));
  color: var(--diroy-text);
  border: 1px solid rgba(0, 229, 255, 0.15);
}

.ai-message .message-content {
  background: rgba(30, 40, 60, 0.6);
  color: var(--diroy-text);
  border: 1px solid rgba(179, 102, 255, 0.1);
  padding: 8px 12px;
}

.message-avatar {
  flex-shrink: 0;
}

.loading-indicator {
  display: flex;
  align-items: center;
  gap: 8px;
  color: var(--diroy-text-dim);
}

.input-container {
  padding: 12px 14px;
  background: rgba(0, 0, 0, 0.2);
  border-top: 1px solid var(--diroy-border);
}

.input-wrapper {
  position: relative;
}

.image-preview {
  position: relative;
  display: inline-block;
  margin-bottom: 8px;
}

.image-preview img {
  max-height: 80px;
  max-width: 200px;
  border: 1px solid var(--diroy-border);
}

.remove-image-btn {
  position: absolute;
  top: -4px;
  right: -4px;
}

.input-actions {
  position: absolute;
  bottom: 6px;
  right: 6px;
  display: flex;
  align-items: center;
  gap: 4px;
}

:deep(.ant-textarea) {
  background: rgba(0, 0, 0, 0.4) !important;
  border: 1px solid var(--diroy-border) !important;
  color: var(--diroy-text) !important;
  font-size: 13px !important;
}

:deep(.ant-textarea:focus) {
  border-color: rgba(0, 229, 255, 0.4) !important;
  box-shadow: 0 0 0 1px rgba(0, 229, 255, 0.15), 0 0 12px rgba(0, 229, 255, 0.08) !important;
}

.preview-section {
  flex: 3;
  display: flex;
  flex-direction: column;
  background: var(--diroy-bg-panel);
  border: 1px solid var(--diroy-border);
  overflow: hidden;
}

.preview-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 14px;
  border-bottom: 1px solid var(--diroy-border);
}

.preview-header h3 {
  margin: 0;
  font-size: 14px;
  font-weight: 500;
  color: var(--diroy-text);
  font-family: var(--diroy-font-mono);
  letter-spacing: 0.04em;
}

.preview-actions {
  display: flex;
  gap: 8px;
}

.preview-content {
  flex: 1;
  position: relative;
  overflow: hidden;
}

.preview-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100%;
  color: rgba(0, 229, 255, 0.15);
  gap: 16px;
}

.placeholder-svg {
  color: rgba(0, 229, 255, 0.15);
}

.preview-placeholder p {
  color: var(--diroy-text-dim);
  font-family: var(--diroy-font-mono);
  font-size: 12px;
  letter-spacing: 0.04em;
}

.preview-loading {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100%;
  color: var(--diroy-text-dim);
}

.preview-loading p {
  margin-top: 16px;
  font-size: 13px;
}

.preview-iframe {
  width: 100%;
  height: 100%;
  border: none;
}

.selected-element-alert {
  margin: 0 14px;
}

.selected-element-info {
  line-height: 1.5;
}

.element-header {
  margin-bottom: 6px;
}

.element-details {
  margin-top: 6px;
}

.element-item {
  margin-bottom: 3px;
  font-size: 12px;
  color: var(--diroy-text);
}

.element-tag {
  font-family: var(--diroy-font-mono);
  font-size: 13px;
  font-weight: 600;
  color: var(--diroy-cyan);
}

.element-id {
  color: var(--diroy-green);
  margin-left: 4px;
  font-family: var(--diroy-font-mono);
}

.element-class {
  color: var(--diroy-gold);
  margin-left: 4px;
  font-family: var(--diroy-font-mono);
}

.element-selector-code {
  font-family: var(--diroy-font-mono);
  background: rgba(0, 229, 255, 0.08);
  padding: 2px 5px;
  font-size: 11px;
  color: var(--diroy-cyan);
  border: 1px solid rgba(0, 229, 255, 0.15);
}

.edit-mode-active {
  background: rgba(0, 255, 136, 0.15) !important;
  border-color: rgba(0, 255, 136, 0.4) !important;
  color: var(--diroy-green) !important;
}

.edit-mode-active:hover {
  background: rgba(0, 255, 136, 0.25) !important;
  border-color: rgba(0, 255, 136, 0.6) !important;
}

@media (max-width: 1024px) {
  .main-content {
    flex-direction: column;
  }

  .chat-section,
  .preview-section {
    flex: none;
    height: 50vh;
  }
}

@media (max-width: 768px) {
  .app-name {
    font-size: 15px;
  }

  .main-content {
    padding: 0;
    gap: 8px;
  }

  .message-content {
    max-width: 85%;
  }
}
</style>
