<template>
  <div class="login-container">
    <div class="login-wrapper">
      <!-- 左侧：品牌展示区 -->
      <div class="left-panel">
        <div class="left-content">
          <div class="brand-logo">
            <div class="logo-circle">
              <span class="logo-text">S</span>
            </div>
          </div>
          
          <div class="left-text">
            <h1 class="brand-title">Skillon</h1>
            <p class="brand-subtitle">技能交换，价值共享</p>
            <p class="brand-desc">
              连接有技能的你和需要技能的人<br />
              让每一份技能都发挥最大价值
            </p>
          </div>
          
          <div class="feature-list">
            <div class="feature-item">
              <div class="feature-icon">
                <el-icon><Connection /></el-icon>
              </div>
              <span>技能交换</span>
            </div>
            <div class="feature-item">
              <div class="feature-icon">
                <el-icon><Shop /></el-icon>
              </div>
              <span>服务交易</span>
            </div>
            <div class="feature-item">
              <div class="feature-icon">
                <el-icon><User /></el-icon>
              </div>
              <span>社区互动</span>
            </div>
          </div>
        </div>
      </div>
      
      <!-- 右侧：登录表单区 -->
      <div class="right-panel">
        <div class="login-card">
          <div class="login-header">
            <h2>欢迎回来</h2>
            <p>请登录您的账户</p>
          </div>
          
          <el-form :model="loginForm" :rules="loginRules" ref="loginFormRef" class="login-form">
            <el-form-item prop="username">
              <el-input
                v-model="loginForm.username"
                placeholder="用户名或邮箱"
                size="large"
              >
                <template #prefix>
                  <el-icon><User /></el-icon>
                </template>
              </el-input>
            </el-form-item>

            <el-form-item prop="password">
              <el-input
                v-model="loginForm.password"
                type="password"
                placeholder="请输入密码"
                size="large"
                show-password
              >
                <template #prefix>
                  <el-icon><Lock /></el-icon>
                </template>
              </el-input>
            </el-form-item>

            <el-form-item class="form-options">
              <el-checkbox v-model="loginForm.remember">记住我</el-checkbox>
              <el-link type="primary">忘记密码？</el-link>
            </el-form-item>
            
            <el-form-item>
              <el-button
                type="primary"
                class="login-button"
                size="large"
                @click="handleLogin"
                :loading="loading"
                :disabled="loading"
              >
                登录
              </el-button>
            </el-form-item>
          </el-form>
          
          <div class="login-footer">
            <span>还没有账户？</span>
            <el-link type="primary" @click="navigateToRegister">立即注册</el-link>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Connection, Shop, User, Lock } from '@element-plus/icons-vue'
import { useUserStore } from '../stores/user'

const router = useRouter()

const loginFormRef = ref()
const loading = ref(false)

const loginForm = reactive({
  username: '',
  password: '',
  remember: false
})

const loginRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' }
  ]
}

const userStore = useUserStore()

const handleLogin = async () => {
  if (!loginFormRef.value) return
  
  await loginFormRef.value.validate(async (valid: boolean) => {
    if (valid) {
      loading.value = true
      try {
        const response = await userStore.login(loginForm.username, loginForm.password)
        
        loading.value = false
        
        const role = (response.data as any)?.user?.role?.toString() || '0'
        let redirectPath = '/user/home'
        
        if (role === '1') {
          redirectPath = '/admin/home'
        } else if (role === '2') {
          redirectPath = '/merchant-entry'
        }
        
        ElMessage.success('登录成功')
        router.push(redirectPath)
      } catch (error) {
        loading.value = false

        // 请求拦截器已经处理了接口、网络和 HTTP 错误，这里只处理本地响应结构异常。
        const requestError = error as any
        const handledByRequest = requestError?.response
          || requestError?.request
          || typeof requestError?.code === 'number'

        if (!handledByRequest) {
          ElMessage.error(requestError?.message || '登录失败，请稍后重试')
        }
      }
    }
  })
}

const navigateToRegister = () => {
  router.push('/register')
}
</script>

<style scoped>
.login-container {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;
  position: relative;
  isolation: isolate;
  background: url('/images/auth-bg.webp') center / cover no-repeat;
}

.login-container::before {
  content: '';
  position: absolute;
  inset: 0;
  z-index: -1;
  background: rgba(250, 246, 238, 0.72);
}

.login-wrapper {
  display: flex;
  width: 100%;
  max-width: 1000px;
  min-height: 600px;
  background: rgba(235, 229, 223, 0.82);
  border-radius: 24px;
  box-shadow: 
    20px 20px 60px #c4bdb5,
    -20px -20px 60px #ffffff;
  overflow: hidden;
}

/* 左侧面板 */
.left-panel {
  flex: 1;
  background: rgba(235, 229, 223, 0.58);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px;
  position: relative;
}

.left-content {
  text-align: center;
  color: #4A4238;
  z-index: 1;
}

.brand-logo {
  margin-bottom: 30px;
}

.logo-circle {
  width: 100px;
  height: 100px;
  border-radius: 50%;
  background: rgba(235, 229, 223, 0.58);
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto;
  box-shadow: 
    10px 10px 20px #cdc7c0,
    -10px -10px 20px #ffffff;
}

.logo-text {
  font-size: 48px;
  font-weight: bold;
  color: #D4A373;
  font-family: 'Quicksand', sans-serif;
}

.brand-title {
  font-size: 42px;
  font-weight: bold;
  margin-bottom: 12px;
  letter-spacing: 2px;
  color: #4A4238;
}

.brand-subtitle {
  font-size: 20px;
  margin-bottom: 16px;
  color: #D4A373;
  font-weight: 500;
}

.brand-desc {
  font-size: 14px;
  line-height: 1.8;
  color: #857F79;
  margin-bottom: 40px;
}

.feature-list {
  display: flex;
  justify-content: center;
  gap: 30px;
}

.feature-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
}

.feature-icon {
  width: 56px;
  height: 56px;
  border-radius: 16px;
  background: rgba(235, 229, 223, 0.9);
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 
    6px 6px 12px #cdc7c0,
    -6px -6px 12px #ffffff;
  color: #D4A373;
  font-size: 24px;
}

.feature-item span {
  font-size: 12px;
  color: #857F79;
}

/* 右侧面板 */
.right-panel {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 60px;
  background: #EBE5DF;
}

.login-card {
  width: 100%;
  max-width: 400px;
  background: #EBE5DF;
  border-radius: 20px;
  padding: 40px;
  box-shadow: 
    12px 12px 24px #cdc7c0,
    -12px -12px 24px #ffffff;
}

.login-header {
  text-align: left;
  margin-bottom: 32px;
}

.login-header h2 {
  font-size: 28px;
  font-weight: 600;
  color: #4A4238;
  margin-bottom: 8px;
}

.login-header p {
  font-size: 14px;
  color: #857F79;
}

.login-form {
  margin-bottom: 24px;
}

/* 新拟态输入框 */
.login-form :deep(.el-input__wrapper) {
  background: #EBE5DF !important;
  box-shadow:
    inset 4px 4px 8px #cdc7c0,
    inset -4px -4px 8px #ffffff !important;
  border: none !important;
  border-radius: 12px !important;
  padding: 4px 16px 4px 12px !important;
}

.login-form :deep(.el-input__inner) {
  background: transparent !important;
  color: #4A4238 !important;
  height: 48px !important;
}

.login-form :deep(.el-input__inner::placeholder) {
  color: #a69b8d !important;
}

.login-form :deep(.el-input__prefix) {
  color: #D4A373 !important;
  display: flex;
  align-items: center;
  margin-right: 8px;
}

.login-form :deep(.el-input__prefix-inner) {
  display: flex;
  align-items: center;
}

.form-options {
  display: flex;
  justify-content: flex-start;
  align-items: center;
  gap: 80px;
  margin-bottom: 0;
}

.form-options :deep(.el-checkbox__label) {
  color: #857F79 !important;
}

.form-options :deep(.el-checkbox__input.is-checked .el-checkbox__inner) {
  background-color: #D4A373 !important;
  border-color: #D4A373 !important;
}

.form-options :deep(.el-link--primary) {
  color: #D4A373 !important;
}

.login-button {
  width: 100%;
  height: 48px;
  font-size: 16px;
  border-radius: 12px;
  background: linear-gradient(145deg, #D4A373, #c49363) !important;
  border: none !important;
  box-shadow: 
    6px 6px 12px #c49363,
    -6px -6px 12px #e6b585 !important;
  transition: all 0.3s ease;
}

.login-button:hover {
  box-shadow: 
    8px 8px 16px #c49363,
    -8px -8px 16px #e6b585 !important;
  transform: translateY(-2px);
}

.login-button:active {
  box-shadow: 
    inset 4px 4px 8px #b8895e,
    inset -4px -4px 8px #e0b080 !important;
  transform: translateY(0);
}

.login-footer {
  text-align: center;
  font-size: 14px;
  color: #857F79;
}

.login-footer span {
  margin-right: 5px;
}

.login-footer :deep(.el-link--primary) {
  color: #D4A373 !important;
  font-weight: 500;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .login-wrapper {
    flex-direction: column;
    max-width: 100%;
  }
  
  .left-panel {
    min-height: 280px;
    padding: 30px;
  }
  
  .logo-circle {
    width: 80px;
    height: 80px;
  }
  
  .logo-text {
    font-size: 36px;
  }
  
  .brand-title {
    font-size: 32px;
  }
  
  .brand-subtitle {
    font-size: 16px;
  }
  
  .brand-desc {
    font-size: 13px;
  }
  
  .feature-list {
    gap: 20px;
  }
  
  .feature-icon {
    width: 48px;
    height: 48px;
    font-size: 20px;
  }
  
  .right-panel {
    padding: 30px;
  }
  
  .login-card {
    padding: 30px 24px;
    box-shadow: none;
  }
}

@media (max-width: 480px) {
  .login-container {
    padding: 10px;
    background-position: center;
  }
  
  .login-wrapper {
    border-radius: 16px;
    box-shadow: 
      10px 10px 30px #c4bdb5,
      -10px -10px 30px #ffffff;
  }
  
  .left-panel {
    padding: 20px;
    min-height: 240px;
  }
  
  .logo-circle {
    width: 64px;
    height: 64px;
  }
  
  .logo-text {
    font-size: 28px;
  }
  
  .brand-title {
    font-size: 24px;
  }
  
  .right-panel {
    padding: 24px 20px;
  }
  
  .login-card {
    padding: 0;
    box-shadow: none;
    background: transparent;
  }
}
</style>
