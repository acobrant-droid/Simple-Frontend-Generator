<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { message } from '@/utils/cyberMessage'
import { useLoginUserStore } from '@/stores/loginUser'
import { addApp, listMyAppVoByPage, listGoodAppVoByPage } from '@/api/appController'
import { getDeployUrl } from '@/config/env'
import AppCard from '@/components/AppCard.vue'
import HologramGuardian from '@/components/HologramGuardian.vue'

const router = useRouter()
const loginUserStore = useLoginUserStore()

// 用户提示词
const userPrompt = ref('')
const creating = ref(false)

// 我的应用数据
const myApps = ref<API.AppVO[]>([])
const myAppsPage = reactive({
  current: 1,
  pageSize: 6,
  total: 0,
})

// 精选应用数据
const featuredApps = ref<API.AppVO[]>([])
const featuredAppsPage = reactive({
  current: 1,
  pageSize: 6,
  total: 0,
})

// 设置提示词
const setPrompt = (prompt: string) => {
  userPrompt.value = prompt
}

// 创建应用
const createApp = async () => {
  if (!userPrompt.value.trim()) {
    message.warning('请输入应用描述')
    return
  }

  if (!loginUserStore.loginUser.id) {
    message.warning('请先登录')
    await router.push('/user/login')
    return
  }

  creating.value = true
  try {
    const res = await addApp({
      initPrompt: userPrompt.value.trim(),
    })

    if (res.data.code === 0 && res.data.data) {
      message.success('应用创建成功')
      const appId = String(res.data.data)
      await router.push(`/app/chat/${appId}`)
    } else {
      message.error('创建失败：' + res.data.message)
    }
  } catch (error) {
    console.error('创建应用失败：', error)
    message.error('创建失败，请重试')
  } finally {
    creating.value = false
  }
}

// 加载我的应用
const loadMyApps = async () => {
  if (!loginUserStore.loginUser.id) {
    return
  }

  try {
    const res = await listMyAppVoByPage({
      pageNum: myAppsPage.current,
      pageSize: myAppsPage.pageSize,
      sortField: 'createTime',
      sortOrder: 'desc',
    })

    if (res.data.code === 0 && res.data.data) {
      myApps.value = res.data.data.records || []
      myAppsPage.total = res.data.data.totalRow || 0
    }
  } catch (error) {
    console.error('加载我的应用失败：', error)
  }
}

// 加载精选应用
const loadFeaturedApps = async () => {
  try {
    const res = await listGoodAppVoByPage({
      pageNum: featuredAppsPage.current,
      pageSize: featuredAppsPage.pageSize,
      sortField: 'createTime',
      sortOrder: 'desc',
    })

    if (res.data.code === 0 && res.data.data) {
      featuredApps.value = res.data.data.records || []
      featuredAppsPage.total = res.data.data.totalRow || 0
    }
  } catch (error) {
    console.error('加载精选应用失败：', error)
  }
}

// 查看对话
const viewChat = (appId: string | number | undefined) => {
  if (appId) {
    router.push(`/app/chat/${appId}?view=1`)
  }
}

// 查看作品
const viewWork = (app: API.AppVO) => {
  if (app.deployKey) {
    const url = getDeployUrl(app.deployKey)
    window.open(url, '_blank')
  }
}

onMounted(() => {
  loadMyApps()
  loadFeaturedApps()

  const handleMouseMove = (e: MouseEvent) => {
    const { clientX, clientY } = e
    const { innerWidth, innerHeight } = window
    const x = (clientX / innerWidth) * 100
    const y = (clientY / innerHeight) * 100

    document.documentElement.style.setProperty('--mouse-x', `${x}%`)
    document.documentElement.style.setProperty('--mouse-y', `${y}%`)
  }

  document.addEventListener('mousemove', handleMouseMove)

  return () => {
    document.removeEventListener('mousemove', handleMouseMove)
  }
})
</script>

<template>
  <div id="homePage">
    <div class="container">
      <!-- Hero Section -->
      <div class="hero-section">
        <div class="hero-badge glass-panel">
          <span class="hero-badge-dot"></span>
          DIRO AI STUDIO v2.0
        </div>
        <h1 class="hero-title">
          <span class="cyber-glitch" data-text="DIRO">DIRO</span>
          <span class="hero-title-sub"> CODE GENERATION PLATFORM</span>
        </h1>
        <p class="hero-description">Describe your app. Generate instantly. Deploy globally.</p>
      </div>

      <!-- Prompt Input Section -->
      <div class="input-section glass-panel tech-corners">
        <textarea
          v-model="userPrompt"
          placeholder="// Describe your application..."
          rows="6"
          maxlength="1000"
          class="prompt-input"
        ></textarea>
        <div class="input-actions">
          <a-button v-vision-focus type="primary" size="large" @click="createApp" :loading="creating" class="btn-generate btn-cyber">
            <template #icon>
              <span class="generate-icon">▼</span>
            </template>
            GENERATE
          </a-button>
        </div>
      </div>

      <!-- Quick Actions -->
      <div class="quick-actions">
        <button
          class="chip-btn"
          @click="
            setPrompt(
              '创建一个现代化的个人博客网站，包含文章列表、详情页、分类标签、搜索功能、评论系统和个人简介页面。采用简洁的设计风格，支持响应式布局，文章支持Markdown格式，首页展示最新文章和热门推荐。',
            )
          "
        >个人博客网站</button>
        <button
          class="chip-btn"
          @click="
            setPrompt(
              '设计一个专业的企业官网，包含公司介绍、产品服务展示、新闻资讯、联系我们等页面。采用商务风格的设计，包含轮播图、产品展示卡片、团队介绍、客户案例展示，支持多语言切换和在线客服功能。',
            )
          "
        >企业官网</button>
        <button
          class="chip-btn"
          @click="
            setPrompt(
              '构建一个功能完整的在线商城，包含商品展示、购物车、用户注册登录、订单管理、支付结算等功能。设计现代化的商品卡片布局，支持商品搜索筛选、用户评价、优惠券系统和会员积分功能。',
            )
          "
        >在线商城</button>
        <button
          class="chip-btn"
          @click="
            setPrompt(
              '制作一个精美的作品展示网站，适合设计师、摄影师、艺术家等创作者。包含作品画廊、项目详情页、个人简历、联系方式等模块。采用瀑布流或网格布局展示作品，支持图片放大预览和作品分类筛选。',
            )
          "
        >作品展示网站</button>
      </div>

      <!-- My Apps Section -->
      <div class="section">
        <div class="section-header">
          <h2 class="section-title">
            <span class="title-decor">▸</span> MY APPS
          </h2>
          <span class="section-count">{{ myAppsPage.total }} nodes</span>
        </div>
        <div class="app-grid">
          <AppCard
            v-for="app in myApps"
            :key="app.id"
            :app="app"
            @view-chat="viewChat"
            @view-work="viewWork"
          />
        </div>
        <div class="pagination-wrapper">
          <a-pagination
            v-model:current="myAppsPage.current"
            v-model:page-size="myAppsPage.pageSize"
            :total="myAppsPage.total"
            :show-size-changer="false"
            :show-total="(total: number) => `共 ${total} 个应用`"
            @change="loadMyApps"
          />
        </div>
      </div>

      <!-- Featured Apps Section -->
      <div class="section">
        <div class="section-header">
          <h2 class="section-title">
            <span class="title-decor">▸</span> FEATURED
          </h2>
          <span class="section-count">{{ featuredAppsPage.total }} showcases</span>
        </div>
        <div class="app-grid">
          <AppCard
            v-for="app in featuredApps"
            :key="app.id"
            :app="app"
            :featured="true"
            @view-chat="viewChat"
            @view-work="viewWork"
          />
        </div>
        <div class="pagination-wrapper">
          <a-pagination
            v-model:current="featuredAppsPage.current"
            v-model:page-size="featuredAppsPage.pageSize"
            :total="featuredAppsPage.total"
            :show-size-changer="false"
            :show-total="(total: number) => `共 ${total} 个案例`"
            @change="loadFeaturedApps"
          />
        </div>
      </div>
    </div>
  </div>
  <HologramGuardian side="left" />
  <HologramGuardian side="right" />
</template>

<style scoped>
#homePage {
  width: 100%;
  margin: 0;
  padding: 0;
  min-height: 100vh;
  position: relative;
  overflow: hidden;
}

.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px 24px;
  position: relative;
  z-index: 2;
  box-sizing: border-box;
}

/* ===== Hero Section ===== */
.hero-section {
  text-align: center;
  padding: 60px 0 40px;
  margin-bottom: 32px;
  position: relative;
}

.hero-badge {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 6px 16px;
  margin-bottom: 24px;
  font-family: var(--diroy-font-mono);
  font-size: 11px;
  letter-spacing: 0.12em;
  color: var(--diroy-cyan);
}

.hero-badge-dot {
  width: 6px;
  height: 6px;
  background: var(--diroy-green);
  border-radius: 50%;
  box-shadow: 0 0 6px rgba(0, 255, 136, 0.6);
}

.hero-title {
  font-size: 52px;
  font-weight: 900;
  margin: 0 0 16px;
  line-height: 1.1;
  letter-spacing: 0.04em;
}

.hero-title-sub {
  font-family: var(--diroy-font-display);
  font-size: 22px;
  font-weight: 400;
  color: var(--diroy-text-dim);
  display: block;
  margin-top: 4px;
  letter-spacing: 0.25em;
}

.hero-description {
  font-size: 15px;
  color: var(--diroy-text-dim);
  font-family: var(--diroy-font-mono);
  letter-spacing: 0.06em;
}

/* ===== Input Section ===== */
.input-section {
  margin: 0 auto 32px;
  max-width: 800px;
  position: relative;
}

:deep(.prompt-input) {
  width: 100% !important;
  background: transparent !important;
  border: none !important;
  color: var(--diroy-text) !important;
  font-family: var(--diroy-font-mono) !important;
  font-size: 14px !important;
  border-radius: 0 !important;
  resize: none !important;
  outline: none !important;
  padding: 24px 24px 24px 24px !important;
  box-sizing: border-box !important;
}

:deep(.prompt-input:focus) {
  border: none !important;
  box-shadow: none !important;
  background: transparent !important;
}

:deep(.prompt-input::placeholder) {
  color: rgba(0, 229, 255, 0.15) !important;
  font-family: var(--diroy-font-mono) !important;
  font-size: 13px !important;
}

.input-actions {
  position: absolute;
  bottom: 12px;
  right: 16px;
  display: flex;
  gap: 10px;
  align-items: center;
}

.btn-generate {
  height: 40px !important;
  padding: 0 24px !important;
  font-family: var(--diroy-font-display) !important;
  font-size: 12px !important;
  font-weight: 700 !important;
  letter-spacing: 0.15em !important;
  background: linear-gradient(135deg, rgba(0, 229, 255, 0.2), rgba(179, 102, 255, 0.15)) !important;
  border: 1px solid rgba(0, 229, 255, 0.35) !important;
  color: var(--diroy-cyan) !important;
  transition: all 0.25s ease !important;
}

.btn-generate:hover {
  background: linear-gradient(135deg, rgba(0, 229, 255, 0.3), rgba(179, 102, 255, 0.25)) !important;
  border-color: rgba(0, 229, 255, 0.6) !important;
  box-shadow: 0 0 20px rgba(0, 229, 255, 0.3) !important;
  color: #fff !important;
}

.generate-icon {
  font-size: 14px;
}

/* ===== Quick Actions ===== */
.quick-actions {
  display: flex;
  gap: 10px;
  justify-content: center;
  margin-bottom: 60px;
  flex-wrap: wrap;
}

.chip-btn {
  padding: 8px 20px;
  background: rgba(10, 20, 40, 0.6);
  border: 1px solid rgba(0, 229, 255, 0.12);
  color: var(--diroy-text-dim);
  font-family: var(--diroy-font-mono);
  font-size: 12px;
  letter-spacing: 0.04em;
  cursor: pointer;
  clip-path: polygon(6px 0, 100% 0, 100% calc(100% - 6px), calc(100% - 6px) 100%, 0 100%, 0 6px);
  transition: all 0.25s ease;
  position: relative;
  overflow: hidden;
}

.chip-btn::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(0, 229, 255, 0.08), transparent);
  transition: left 0.4s ease;
}

.chip-btn:hover {
  border-color: rgba(0, 229, 255, 0.35);
  color: var(--diroy-cyan);
  background: rgba(0, 229, 255, 0.06);
}

.chip-btn:hover::before {
  left: 100%;
}

/* ===== Section ===== */
.section {
  margin-bottom: 56px;
}

.section-header {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  margin-bottom: 28px;
  padding-bottom: 12px;
  border-bottom: 1px solid var(--diroy-border);
  position: relative;
}

.section-header::after {
  content: '';
  position: absolute;
  bottom: -1px;
  left: 0;
  width: 60px;
  height: 2px;
  background: var(--diroy-cyan);
  box-shadow: 0 0 8px rgba(0, 229, 255, 0.5);
}

.section-title {
  font-family: var(--diroy-font-display);
  font-size: 18px;
  font-weight: 600;
  color: var(--diroy-cyan);
  letter-spacing: 0.15em;
  margin: 0;
  display: flex;
  align-items: center;
  gap: 8px;
}

.title-decor {
  color: var(--diroy-green);
  font-size: 14px;
}

.section-count {
  font-family: var(--diroy-font-mono);
  font-size: 11px;
  color: var(--diroy-text-dim);
  letter-spacing: 0.06em;
}

/* ===== App Grid ===== */
.app-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 20px;
  margin-bottom: 32px;
}

/* ===== Pagination ===== */
.pagination-wrapper {
  display: flex;
  justify-content: center;
  margin-top: 32px;
}

:deep(.ant-pagination-item),
:deep(.ant-pagination-prev),
:deep(.ant-pagination-next) {
  background: rgba(10, 20, 40, 0.5) !important;
  border: 1px solid var(--diroy-border) !important;
  border-radius: 2px !important;
}

:deep(.ant-pagination-item a) {
  color: var(--diroy-text-dim) !important;
  font-family: var(--diroy-font-mono) !important;
  font-size: 12px !important;
}

:deep(.ant-pagination-item-active) {
  border-color: rgba(0, 229, 255, 0.4) !important;
  background: rgba(0, 229, 255, 0.1) !important;
}

:deep(.ant-pagination-item-active a) {
  color: var(--diroy-cyan) !important;
}

:deep(.ant-pagination-total-text) {
  color: var(--diroy-text-dim) !important;
  font-size: 12px !important;
}

/* ===== Responsive ===== */
@media (max-width: 768px) {
  .hero-title {
    font-size: 32px;
  }

  .hero-title-sub {
    font-size: 14px;
  }

  .hero-description {
    font-size: 13px;
  }

  .app-grid {
    grid-template-columns: 1fr;
  }

  .quick-actions {
    justify-content: center;
  }
}
</style>
