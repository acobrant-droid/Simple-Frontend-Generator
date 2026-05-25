<template>
  <a-layout-header class="header">
    <a-row :wrap="false" align="middle">
      <!-- 左侧：DIRO Logo -->
      <a-col flex="220px">
        <RouterLink to="/" class="logo-link">
          <div class="logo-wrapper">
            <div class="diroy-logo" data-text="DIRO">DIRO</div>
            <span class="logo-divider">|</span>
            <span class="logo-sub">AI STUDIO</span>
          </div>
        </RouterLink>
      </a-col>
      <!-- 中间：导航菜单 -->
      <a-col flex="auto">
        <a-menu
          v-model:selectedKeys="selectedKeys"
          mode="horizontal"
          :items="menuItems"
          @click="handleMenuClick"
          class="cyber-menu"
        />
      </a-col>
      <!-- 右侧：用户操作 -->
      <a-col>
        <div class="user-login-status">
          <div v-if="loginUserStore.loginUser.id">
            <a-dropdown>
              <a-space class="user-trigger">
                <a-avatar :src="loginUserStore.loginUser.userAvatar" size="small" />
                <span class="user-name">{{ loginUserStore.loginUser.userName ?? '无名' }}</span>
                <span class="user-arrow">▼</span>
              </a-space>
              <template #overlay>
                <a-menu>
                  <a-menu-item @click="doLogout">
                    <LogoutOutlined />
                    退出登录
                  </a-menu-item>
                </a-menu>
              </template>
            </a-dropdown>
          </div>
          <div v-else>
            <a-button v-vision-focus type="primary" href="/user/login" class="btn-login">登录</a-button>
          </div>
        </div>
      </a-col>
    </a-row>
  </a-layout-header>
</template>

<script setup lang="ts">
import { computed, h, ref } from 'vue'
import { useRouter } from 'vue-router'
import { type MenuProps } from 'ant-design-vue'
import { message } from '@/utils/cyberMessage'
import { useLoginUserStore } from '@/stores/loginUser.ts'
import { userLogout } from '@/api/userController.ts'
import { LogoutOutlined, HomeOutlined } from '@ant-design/icons-vue'

const loginUserStore = useLoginUserStore()
const router = useRouter()

const selectedKeys = ref<string[]>(['/'])
router.afterEach((to, from, next) => {
  selectedKeys.value = [to.path]
})

const originItems = [
  {
    key: '/',
    icon: () => h(HomeOutlined),
    label: '主页',
    title: '主页',
  },
  {
    key: '/admin/userManage',
    label: '用户管理',
    title: '用户管理',
  },
  {
    key: '/admin/appManage',
    label: '应用管理',
    title: '应用管理',
  },
]

const filterMenus = (menus = [] as MenuProps['items']) => {
  return menus?.filter((menu) => {
    const menuKey = menu?.key as string
    if (menuKey?.startsWith('/admin')) {
      const loginUser = loginUserStore.loginUser
      if (!loginUser || loginUser.userRole !== 'admin') {
        return false
      }
    }
    return true
  })
}

const menuItems = computed<MenuProps['items']>(() => filterMenus(originItems))

const handleMenuClick: MenuProps['onClick'] = (e) => {
  const key = e.key as string
  selectedKeys.value = [key]
  if (key.startsWith('/')) {
    router.push(key)
  }
}

const doLogout = async () => {
  const res = await userLogout()
  if (res.data.code === 0) {
    loginUserStore.setLoginUser({
      userName: '未登录',
    })
    message.success('退出登录成功')
    await router.push('/user/login')
  } else {
    message.error('退出登录失败，' + res.data.message)
  }
}
</script>

<style scoped>
.header {
  background: linear-gradient(180deg, rgba(10, 20, 40, 0.95) 0%, rgba(6, 11, 20, 0.9) 100%);
  padding: 0 32px;
  border-bottom: 1px solid var(--diroy-border);
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);
  height: 56px;
  line-height: 56px;
  position: sticky;
  top: 0;
  z-index: 100;
}

.header::after {
  content: '';
  position: absolute;
  bottom: -1px;
  left: 0;
  right: 0;
  height: 1px;
  background: linear-gradient(90deg, transparent, rgba(0, 229, 255, 0.5), rgba(179, 102, 255, 0.3), transparent);
}

.logo-link {
  text-decoration: none;
}

.logo-wrapper {
  display: flex;
  align-items: center;
  gap: 8px;
}

.diroy-logo {
  font-family: var(--diroy-font-display);
  font-size: 24px;
  font-weight: 900;
  color: var(--diroy-cyan);
  letter-spacing: 0.12em;
  text-shadow: var(--diroy-glow-cyan);
  position: relative;
  cursor: pointer;
  animation: glitchFlash 4s ease-in-out infinite;
}

.diroy-logo::before,
.diroy-logo::after {
  content: attr(data-text);
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  opacity: 0;
}

.diroy-logo:hover::before {
  animation: glitchTop 0.3s ease forwards;
  color: var(--diroy-cyan);
}

.diroy-logo:hover::after {
  animation: glitchBottom 0.3s ease forwards;
  color: var(--diroy-pink);
}

.logo-divider {
  color: rgba(0, 229, 255, 0.3);
  font-size: 18px;
  font-weight: 300;
}

.logo-sub {
  font-family: var(--diroy-font-display);
  font-size: 11px;
  font-weight: 500;
  color: var(--diroy-text-dim);
  letter-spacing: 0.2em;
}

/* Menu */
.cyber-menu {
  background: transparent !important;
  border-bottom: none !important;
  line-height: 55px;
}

.cyber-menu :deep(.ant-menu-item) {
  color: rgba(224, 230, 240, 0.65) !important;
  font-size: 13px;
  letter-spacing: 0.04em;
  padding: 0 20px !important;
  transition: all 0.2s ease;
}

.cyber-menu :deep(.ant-menu-item:hover) {
  color: var(--diroy-cyan) !important;
  background: rgba(0, 229, 255, 0.06) !important;
}

.cyber-menu :deep(.ant-menu-item-selected) {
  color: var(--diroy-cyan) !important;
  background: rgba(0, 229, 255, 0.08) !important;
}

.cyber-menu :deep(.ant-menu-item-selected::after) {
  border-bottom-color: var(--diroy-cyan) !important;
  box-shadow: 0 0 8px rgba(0, 229, 255, 0.5);
}

/* User area */
.user-login-status {
  display: flex;
  align-items: center;
}

.user-trigger {
  cursor: pointer;
  padding: 4px 12px;
  border-radius: 2px;
  border: 1px solid rgba(0, 229, 255, 0.1);
  transition: all 0.2s ease;
}

.user-trigger:hover {
  border-color: rgba(0, 229, 255, 0.3);
  background: rgba(0, 229, 255, 0.05);
}

.user-name {
  font-size: 13px;
  color: var(--diroy-text);
}

.user-arrow {
  font-size: 8px;
  color: rgba(0, 229, 255, 0.4);
}

.btn-login {
  clip-path: polygon(6px 0, 100% 0, 100% calc(100% - 6px), calc(100% - 6px) 100%, 0 100%, 0 6px);
  font-family: var(--diroy-font-display);
  font-size: 12px;
  letter-spacing: 0.1em;
  height: 32px;
  padding: 0 20px;
  border: none;
  background: linear-gradient(135deg, var(--diroy-cyan), var(--diroy-purple));
  box-shadow: var(--diroy-glow-cyan);
  transition: all 0.25s ease;
}

.btn-login:hover {
  filter: brightness(1.2);
  box-shadow: 0 0 20px rgba(0, 229, 255, 0.5), 0 0 40px rgba(0, 229, 255, 0.2) !important;
}
</style>
