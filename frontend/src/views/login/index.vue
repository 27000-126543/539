<template>
  <div class="login-container">
    <div class="login-form-wrapper">
      <div class="login-form">
        <div class="title-container">
          <h1 class="title">全渠道CRM系统</h1>
          <p class="subtitle">Omnichannel Customer Relationship Management</p>
        </div>
        <el-form
          ref="loginFormRef"
          :model="loginForm"
          :rules="loginRules"
          class="form-container"
          @keyup.enter="handleLogin"
        >
          <el-form-item prop="username">
            <el-input
              v-model="loginForm.username"
              placeholder="请输入用户名"
              :prefix-icon="User"
              size="large"
            />
          </el-form-item>
          <el-form-item prop="password">
            <el-input
              v-model="loginForm.password"
              type="password"
              placeholder="请输入密码"
              :prefix-icon="Lock"
              size="large"
              show-password
            />
          </el-form-item>
          <el-form-item prop="captcha">
            <div class="captcha-container">
              <el-input
                v-model="loginForm.captcha"
                placeholder="验证码"
                :prefix-icon="Key"
                size="large"
              />
              <div class="captcha-image" @click="refreshCaptcha">
                <svg width="120" height="40" viewBox="0 0 120 40">
                  <rect width="120" height="40" fill="#eef2ff" rx="4" />
                  <text
                    v-for="(char, i) in captchaCode.split('')"
                    :key="i"
                    :x="20 + i * 22"
                    y="28"
                    :fill="captchaColors[i]"
                    :font-size="captchaSizes[i]"
                    :font-weight="captchaWeights[i]"
                    :transform="`rotate(${captchaRotations[i]}, ${20 + i * 22}, 20)`"
                  >
                    {{ char }}
                  </text>
                </svg>
                <el-icon class="refresh-icon" @click.stop="refreshCaptcha">
                  <Refresh />
                </el-icon>
              </div>
            </div>
          </el-form-item>
          <div class="options-container">
            <el-checkbox v-model="loginForm.rememberMe">记住我</el-checkbox>
          </div>
          <el-button
            class="login-button"
            type="primary"
            size="large"
            :loading="loading"
            @click="handleLogin"
          >
            登 录
          </el-button>
        </el-form>
        <div class="tips-container">
          <p>默认账号：admin / 密码：123456</p>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock, Key, Refresh } from '@element-plus/icons-vue'
import { useUserStore } from '@/store'

const router = useRouter()
const userStore = useUserStore()
const loginFormRef = ref()
const loading = ref(false)

const captchaCode = ref('')
const captchaColors = ref([])
const captchaSizes = ref([])
const captchaWeights = ref([])
const captchaRotations = ref([])

const loginForm = reactive({
  username: 'admin',
  password: '123456',
  captcha: '',
  rememberMe: false
})

const loginRules = reactive({
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '长度在 3 到 20 个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '长度在 6 到 20 个字符', trigger: 'blur' }
  ],
  captcha: [
    { required: true, message: '请输入验证码', trigger: 'blur' }
  ]
})

const chars = 'ABCDEFGHJKLMNPQRSTUVWXYZ23456789'
const colors = ['#6366f1', '#8b5cf6', '#ec4899', '#06b6d4', '#10b981', '#f59e0b', '#ef4444']

const generateCaptcha = () => {
  captchaCode.value = ''
  captchaColors.value = []
  captchaSizes.value = []
  captchaWeights.value = []
  captchaRotations.value = []

  for (let i = 0; i < 4; i++) {
    captchaCode.value += chars.charAt(Math.floor(Math.random() * chars.length))
    captchaColors.value.push(colors[Math.floor(Math.random() * colors.length)])
    captchaSizes.value.push(18 + Math.floor(Math.random() * 8))
    captchaWeights.value.push(500 + Math.floor(Math.random() * 400))
    captchaRotations.value.push(-20 + Math.floor(Math.random() * 40))
  }
}

const refreshCaptcha = () => {
  generateCaptcha()
}

const handleLogin = async () => {
  if (!loginFormRef.value) return

  await loginFormRef.value.validate(async (valid) => {
    if (valid) {
      if (loginForm.captcha.toLowerCase() !== captchaCode.value.toLowerCase()) {
        ElMessage.error('验证码错误')
        refreshCaptcha()
        return
      }

      loading.value = true
      try {
        userStore.login()
        ElMessage.success('登录成功')
        router.push('/dashboard')
      } catch (error) {
        ElMessage.error('登录失败，请重试')
      } finally {
        loading.value = false
      }
    }
  })
}

onMounted(() => {
  generateCaptcha()
})
</script>

<style lang="scss" scoped>
.login-container {
  width: 100%;
  height: 100%;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;

  &::before {
    content: '';
    position: absolute;
    width: 600px;
    height: 600px;
    background: radial-gradient(circle, rgba(255,255,255,0.1) 0%, transparent 70%);
    top: -200px;
    left: -200px;
    border-radius: 50%;
  }

  &::after {
    content: '';
    position: absolute;
    width: 500px;
    height: 500px;
    background: radial-gradient(circle, rgba(255,255,255,0.08) 0%, transparent 70%);
    bottom: -150px;
    right: -150px;
    border-radius: 50%;
  }
}

.login-form-wrapper {
  position: relative;
  z-index: 10;
}

.login-form {
  width: 440px;
  padding: 48px 40px;
  background: rgba(255, 255, 255, 0.98);
  border-radius: 16px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.15);
  backdrop-filter: blur(10px);

  .title-container {
    text-align: center;
    margin-bottom: 40px;

    .title {
      font-size: 28px;
      font-weight: 700;
      color: #1f2937;
      margin: 0 0 8px 0;
      letter-spacing: 1px;
    }

    .subtitle {
      font-size: 13px;
      color: #9ca3af;
      margin: 0;
      letter-spacing: 0.5px;
    }
  }

  .form-container {
    width: 100%;

    .captcha-container {
      display: flex;
      width: 100%;
      gap: 12px;

      :deep(.el-input) {
        flex: 1;
      }

      .captcha-image {
        position: relative;
        width: 120px;
        height: 40px;
        cursor: pointer;
        border-radius: 6px;
        overflow: hidden;
        flex-shrink: 0;
        border: 1px solid #e5e7eb;
        transition: border-color 0.3s;

        &:hover {
          border-color: #4f46e5;

          .refresh-icon {
            opacity: 1;
          }
        }

        svg {
          display: block;
        }

        .refresh-icon {
          position: absolute;
          top: 50%;
          left: 50%;
          transform: translate(-50%, -50%);
          font-size: 18px;
          color: #6366f1;
          opacity: 0;
          transition: opacity 0.3s;
          background: rgba(255,255,255,0.9);
          border-radius: 50%;
          padding: 4px;
        }
      }
    }

    .options-container {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 24px;
    }

    .login-button {
      width: 100%;
      height: 48px;
      font-size: 16px;
      font-weight: 600;
      letter-spacing: 2px;
      border-radius: 8px;
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      border: none;

      &:hover {
        opacity: 0.9;
      }
    }
  }

  .tips-container {
    margin-top: 24px;
    text-align: center;

    p {
      font-size: 13px;
      color: #9ca3af;
      margin: 0;
    }
  }
}
</style>
