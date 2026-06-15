<template>
  <div class="error-container">
    <div class="error-content">
      <div class="error-code">404</div>
      <div class="error-message">
        <h2>抱歉，您访问的页面不存在</h2>
        <p>请检查您输入的网址是否正确，或返回首页继续浏览</p>
      </div>
      <div class="error-actions">
        <el-button type="primary" size="large" @click="goHome">
          <el-icon><HomeFilled /></el-icon>
          返回首页
        </el-button>
        <el-button size="large" @click="goBack">
          <el-icon><Back /></el-icon>
          返回上页
        </el-button>
      </div>
      <div class="error-decorations">
        <div class="circle circle-1"></div>
        <div class="circle circle-2"></div>
        <div class="circle circle-3"></div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'

const router = useRouter()

const goHome = () => {
  router.push('/dashboard')
}

const goBack = () => {
  router.back()
}
</script>

<style lang="scss" scoped>
.error-container {
  width: 100%;
  height: 100%;
  background: linear-gradient(135deg, #f5f7fa 0%, #e4e8ec 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
}

.error-content {
  text-align: center;
  position: relative;
  z-index: 10;

  .error-code {
    font-size: 180px;
    font-weight: 900;
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    -webkit-background-clip: text;
    -webkit-text-fill-color: transparent;
    background-clip: text;
    line-height: 1;
    margin-bottom: 24px;
    letter-spacing: 8px;
  }

  .error-message {
    margin-bottom: 40px;

    h2 {
      font-size: 24px;
      color: #1f2937;
      margin: 0 0 12px 0;
      font-weight: 600;
    }

    p {
      font-size: 15px;
      color: #6b7280;
      margin: 0;
    }
  }

  .error-actions {
    display: flex;
    gap: 16px;
    justify-content: center;
  }
}

.error-decorations {
  position: absolute;
  top: 50%;
  left: 50%;
  width: 600px;
  height: 600px;
  transform: translate(-50%, -50%);
  z-index: 1;
  pointer-events: none;

  .circle {
    position: absolute;
    border-radius: 50%;
    filter: blur(60px);
    opacity: 0.5;
    animation: float 6s ease-in-out infinite;

    &.circle-1 {
      width: 200px;
      height: 200px;
      background: linear-gradient(135deg, #667eea, #8b5cf6);
      top: 50px;
      left: -100px;
      animation-delay: 0s;
    }

    &.circle-2 {
      width: 150px;
      height: 150px;
      background: linear-gradient(135deg, #ec4899, #f43f5e);
      bottom: 80px;
      right: -50px;
      animation-delay: 2s;
    }

    &.circle-3 {
      width: 180px;
      height: 180px;
      background: linear-gradient(135deg, #06b6d4, #0ea5e9);
      top: 50%;
      right: 100px;
      animation-delay: 4s;
    }
  }
}

@keyframes float {
  0%, 100% {
    transform: translateY(0);
  }
  50% {
    transform: translateY(-30px);
  }
}
</style>
