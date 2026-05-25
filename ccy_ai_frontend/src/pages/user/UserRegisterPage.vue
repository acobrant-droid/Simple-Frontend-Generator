<template>
  <div id="userRegisterPage">
    <div class="register-panel glass-panel scanlines tech-corners">
      <div class="panel-header">
        <div class="status-bar">
          <span class="status-dot warning"></span>
          <span class="status-text">SYS.REGISTER::STANDING_BY</span>
        </div>
      </div>
      <h2 class="title">
        <span class="cyber-glitch" data-text="DIRO NODE INITIALIZE">DIRO NODE INITIALIZE</span>
      </h2>
      <p class="desc">Create a new user profile</p>
      <a-form :model="formState" name="basic" autocomplete="off" @finish="handleSubmit">
        <a-form-item name="userAccount" :rules="[{ required: true, message: '请输入账号' }]">
          <a-input
            v-model:value="formState.userAccount"
            v-vision-focus
            placeholder="CHOOSE_USER_ID"
            class="neon-input"
          />
        </a-form-item>
        <a-form-item
          name="userPassword"
          :rules="[
            { required: true, message: '请输入密码' },
            { min: 8, message: '密码不能小于 8 位' },
          ]"
        >
          <a-input-password
            v-model:value="formState.userPassword"
            v-vision-focus
            placeholder="SET_ACCESS_KEY"
            class="neon-input"
          />
        </a-form-item>
        <a-form-item
          name="checkPassword"
          :rules="[
            { required: true, message: '请确认密码' },
            { min: 8, message: '密码不能小于 8 位' },
            { validator: validateCheckPassword },
          ]"
        >
          <a-input-password
            v-model:value="formState.checkPassword"
            v-vision-focus
            placeholder="CONFIRM_ACCESS_KEY"
            class="neon-input"
          />
        </a-form-item>
        <div class="tips">
          ALREADY REGISTERED?
          <RouterLink to="/user/login" class="neon-link">AUTHENTICATE</RouterLink>
        </div>
        <a-form-item>
          <a-button v-vision-focus type="primary" html-type="submit" class="btn-submit btn-cyber">INITIALIZE NODE</a-button>
        </a-form-item>
      </a-form>
      <div class="panel-footer">
        <span class="footer-marker">NODE:DIRO-SRV-01</span>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'
import { userRegister } from '@/api/userController.ts'
import { message } from '@/utils/cyberMessage'
import { reactive } from 'vue'

const router = useRouter()

const formState = reactive<API.UserRegisterRequest>({
  userAccount: '',
  userPassword: '',
  checkPassword: '',
})

/**
 * 验证确认密码
 * @param rule
 * @param value
 * @param callback
 */
const validateCheckPassword = (rule: unknown, value: string, callback: (error?: Error) => void) => {
  if (value && value !== formState.userPassword) {
    callback(new Error('两次输入密码不一致'))
  } else {
    callback()
  }
}

/**
 * 提交表单
 * @param values
 */
const handleSubmit = async (values: API.UserRegisterRequest) => {
  const res = await userRegister(values)
  // 注册成功，跳转到登录页面
  if (res.data.code === 0) {
    message.success('注册成功')
    router.push({
      path: '/user/login',
      replace: true,
    })
  } else {
    message.error('注册失败，' + res.data.message)
  }
}
</script>

<style scoped>
#userRegisterPage {
  min-height: calc(100vh - 200px);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px 20px;
  position: relative;
}

.register-panel {
  width: 100%;
  max-width: 460px;
  padding: 0;
  position: relative;
  animation: hudReveal 0.7s cubic-bezier(0.22, 0.61, 0.36, 1) forwards;
}

@keyframes hudReveal {
  0% { transform: translateY(20px); opacity: 0; clip-path: inset(0 0 100% 0); }
  60% { opacity: 0.8; clip-path: inset(0 0 0 0); }
  100% { transform: translateY(0); opacity: 1; clip-path: inset(0 0 0 0); }
}

.panel-header {
  padding: 14px 24px 0;
}

.status-bar {
  display: flex;
  align-items: center;
  gap: 8px;
  font-family: var(--diroy-font-mono);
  font-size: 10px;
  color: var(--diroy-gold);
  text-transform: uppercase;
  letter-spacing: 0.15em;
  margin-bottom: 16px;
}

.status-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  box-shadow: 0 0 6px rgba(255, 204, 0, 0.6);
  animation: dotPulse 2s ease-in-out infinite;
}

.status-dot.warning {
  background: var(--diroy-gold);
}

@keyframes dotPulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.3; }
}

.title {
  text-align: center;
  margin: 0 0 8px;
  font-family: var(--diroy-font-display);
  font-size: 20px;
  font-weight: 700;
  color: var(--diroy-cyan);
  letter-spacing: 0.08em;
  padding: 0 24px;
}

.desc {
  text-align: center;
  color: var(--diroy-text-dim);
  font-size: 12px;
  font-family: var(--diroy-font-mono);
  letter-spacing: 0.1em;
  margin-bottom: 24px;
  padding: 0 24px;
}

:deep(.ant-form) {
  padding: 0 24px;
}

:deep(.ant-form-item) {
  margin-bottom: 18px;
}

:deep(.ant-input),
:deep(.ant-input-affix-wrapper) {
  background: rgba(0, 0, 0, 0.4) !important;
  border: 1px solid var(--diroy-border) !important;
  color: var(--diroy-text) !important;
  font-family: var(--diroy-font-mono) !important;
  font-size: 13px !important;
  letter-spacing: 0.06em !important;
  border-radius: 2px !important;
  transition: all 0.25s ease !important;
}

:deep(.ant-input::placeholder),
:deep(.ant-input-affix-wrapper input::placeholder) {
  color: rgba(0, 229, 255, 0.2) !important;
  font-family: var(--diroy-font-mono) !important;
  font-size: 12px !important;
  letter-spacing: 0.08em;
}

:deep(.ant-input:focus),
:deep(.ant-input-affix-wrapper:focus-within),
:deep(.ant-input-affix-wrapper-focused) {
  border-color: rgba(0, 229, 255, 0.5) !important;
  box-shadow: 0 0 0 1px rgba(0, 229, 255, 0.3), 0 0 16px rgba(0, 229, 255, 0.15) !important;
  background: rgba(0, 0, 0, 0.6) !important;
}

:deep(.ant-input-password-icon) {
  color: var(--diroy-text-dim) !important;
}

:deep(.ant-input-password-icon:hover) {
  color: var(--diroy-cyan) !important;
}

.tips {
  text-align: right;
  color: var(--diroy-text-dim);
  font-size: 11px;
  font-family: var(--diroy-font-mono);
  letter-spacing: 0.06em;
  margin-bottom: 20px;
  padding: 0 24px;
}

.neon-link {
  color: var(--diroy-cyan);
  text-decoration: none;
  transition: all 0.2s ease;
}

.neon-link:hover {
  text-shadow: var(--diroy-glow-cyan);
  color: #fff;
}

.btn-submit {
  width: 100%;
  height: 42px;
  font-family: var(--diroy-font-display) !important;
  font-size: 13px !important;
  font-weight: 600 !important;
  letter-spacing: 0.15em !important;
  background: linear-gradient(135deg, rgba(0, 229, 255, 0.15), rgba(179, 102, 255, 0.1)) !important;
  border: 1px solid rgba(0, 229, 255, 0.3) !important;
  color: var(--diroy-cyan) !important;
  transition: all 0.3s ease !important;
}

.btn-submit:hover {
  background: linear-gradient(135deg, rgba(0, 229, 255, 0.25), rgba(179, 102, 255, 0.2)) !important;
  border-color: rgba(0, 229, 255, 0.6) !important;
  box-shadow: 0 0 20px rgba(0, 229, 255, 0.25), 0 0 50px rgba(0, 229, 255, 0.1) !important;
  color: #fff !important;
}

.panel-footer {
  padding: 16px 24px;
  border-top: 1px solid var(--diroy-border);
  text-align: center;
}

.footer-marker {
  font-family: var(--diroy-font-mono);
  font-size: 10px;
  color: rgba(0, 229, 255, 0.2);
  letter-spacing: 0.12em;
}
</style>
