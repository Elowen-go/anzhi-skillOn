<template>
  <div class="login-container" :style="{ backgroundImage: `url(${bgImage})`, backgroundSize: 'cover', backgroundPosition: 'center', backgroundAttachment: 'fixed' }">
    <div class="login-wrapper">
      <!-- 左侧：图片展示区 -->
      <div class="left-panel">
        <div class="left-content">
          <div class="illustration">
          <svg viewBox="0 0 400 400" class="illustration-svg">
            <defs>
              <linearGradient id="grad1" x1="0%" y1="0%" x2="100%" y2="100%">
                <stop offset="0%" style="stop-color:#a8edea;stop-opacity:1" />
                <stop offset="100%" style="stop-color:#fed6e3;stop-opacity:1" />
              </linearGradient>
            </defs>
              <!-- 背景装饰 -->
              <circle cx="350" cy="50" r="30" fill="#f0f0f0" opacity="0.3" />
              <circle cx="50" cy="350" r="40" fill="#f0f0f0" opacity="0.3" />
              <circle cx="200" cy="380" r="20" fill="#f0f0f0" opacity="0.3" />
              
              <!-- 连接网络节点 -->
              <circle cx="100" cy="150" r="25" fill="url(#grad1)" />
              <circle cx="300" cy="120" r="30" fill="url(#grad1)" />
              <circle cx="200" cy="280" r="35" fill="url(#grad1)" />
              <circle cx="320" cy="280" r="28" fill="url(#grad1)" />
              
              <!-- 连接线 -->
              <line x1="125" y1="150" x2="270" y2="140" stroke="#fff" stroke-width="2" opacity="0.4" />
              <line x1="100" y1="175" x2="180" y2="250" stroke="#fff" stroke-width="2" opacity="0.4" />
              <line x1="235" y1="280" x2="292" y2="280" stroke="#fff" stroke-width="2" opacity="0.4" />
              <line x1="300" y1="150" x2="310" y2="252" stroke="#fff" stroke-width="2" opacity="0.4" />
              
              <!-- 节点装饰 -->
              <circle cx="100" cy="150" r="10" fill="#fff" />
              <circle cx="300" cy="120" r="12" fill="#fff" />
              <circle cx="200" cy="280" r="14" fill="#fff" />
              <circle cx="320" cy="280" r="11" fill="#fff" />
            </svg>
          </div>
          
          <div class="left-text">
            <h1 class="brand-title">Skillon</h1>
            <p class="brand-subtitle">技能交换，价值共享</p>
            <p class="brand-desc">
              连接有技能的你和需要技能的人<br />
              让每一份技能都发挥最大价值
            </p>
          </div>
          
          <div class="decoration-dots">
            <span class="dot active"></span>
            <span class="dot"></span>
            <span class="dot"></span>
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
                prefix-icon="User"
                size="large"
              />
            </el-form-item>
            
            <el-form-item prop="password">
              <el-input
                v-model="loginForm.password"
                type="password"
                placeholder="请输入密码"
                prefix-icon="Lock"
                size="large"
                show-password
              />
            </el-form-item>
            
            <el-form-item prop="role" class="role-selector">
              <div class="role-tabs">
                <div 
                  class="role-tab"
                  :class="{ active: loginForm.role === '0' }"
                  @click="loginForm.role = '0'"
                >
                  用户
                </div>
                <div 
                  class="role-tab"
                  :class="{ active: loginForm.role === '1' }"
                  @click="loginForm.role = '1'"
                >
                  管理员
                </div>
                <div 
                  class="role-tab"
                  :class="{ active: loginForm.role === '2' }"
                  @click="loginForm.role = '2'"
                >
                  商家
                </div>
              </div>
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
import { useUserStore } from '../stores/user'
import bgImage from '../assets/bg.jpg'

const router = useRouter()

const loginFormRef = ref()
const loading = ref(false)

const loginForm = reactive({
  username: '',
  password: '',
  role: '0', // 默认普通用户
  remember: false
})

const loginRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' }
  ],
  role: [
    { required: true, message: '请选择登录角色', trigger: 'change' }
  ]
}

const userStore = useUserStore()

const handleLogin = async () => {
  if (!loginFormRef.value) return
  
  await loginFormRef.value.validate(async (valid: boolean) => {
    if (valid) {
      loading.value = true
      try {
        // 真实登录请求
        console.log('登录请求:', loginForm)
        
        const response = await userStore.login(loginForm.username, loginForm.password)
        
        loading.value = false
        
        // 打印登录响应，用于调试
        console.log('登录响应:', response)
        
        // 打印用户状态，用于调试
        console.log('登录后用户状态:', {
          isLoggedIn: userStore.isLoggedIn,
          userId: userStore.userId,
          username: userStore.username
        })
        
        // 使用后端返回的角色
        const role = (response.data as any)?.user?.role?.toString() || '0'
        let redirectPath = '/user/home'
        
        console.log('获取到的角色:', role)
        
        if (role === '1') {
          redirectPath = '/admin/home'
        } else if (role === '2') {
          redirectPath = '/merchant/home'
        }
        
        console.log('跳转路径:', redirectPath)
        
        ElMessage.success('登录成功')
        
        // 跳转到对应页面
        router.push(redirectPath)
      } catch (error) {
        loading.value = false
        ElMessage.error('登录失败，请检查用户名和密码')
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
}

.login-wrapper {
  display: flex;
  width: 100%;
  max-width: 1000px;
  min-height: 600px;
  background: rgba(255, 255, 255, 0.85);
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  border: 1px solid rgba(255, 255, 255, 0.3);
  border-radius: 20px;
  box-shadow: 0 25px 80px rgba(0, 0, 0, 0.15);
  overflow: hidden;
}

/* 左侧面板 */
.left-panel {
  flex: 1;
  background: linear-gradient(135deg, #a8edea 0%, #fed6e3 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px;
  position: relative;
  overflow: hidden;
}

.left-content {
  text-align: center;
  color: #555;
  z-index: 1;
}

.illustration {
  margin-bottom: 40px;
}

.illustration-svg {
  width: 300px;
  height: 300px;
}

.brand-title {
  font-size: 48px;
  font-weight: bold;
  margin-bottom: 10px;
  letter-spacing: 2px;
}

.brand-subtitle {
  font-size: 20px;
  margin-bottom: 20px;
  opacity: 0.9;
}

.brand-desc {
  font-size: 16px;
  line-height: 1.8;
  opacity: 0.8;
}

.decoration-dots {
  display: flex;
  justify-content: center;
  gap: 10px;
  margin-top: 40px;
}

.decoration-dots .dot {
  width: 10px;
  height: 10px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.4);
  cursor: pointer;
  transition: all 0.3s;
}

.decoration-dots .dot.active {
  background: #fff;
  transform: scale(1.3);
}

/* 右侧面板 */
.right-panel {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 60px;
  background: rgba(255, 255, 255, 0.6);
}

.login-card {
  width: 100%;
  max-width: 400px;
}

.login-header {
  text-align: left;
  margin-bottom: 40px;
}

.login-header h2 {
  font-size: 28px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 8px;
}

.login-header p {
  font-size: 14px;
  color: #909399;
}

.login-form {
  margin-bottom: 30px;
}

.role-selector {
  margin-bottom: 20px;
}

.role-tabs {
  display: flex;
  background: rgba(255, 255, 255, 0.6);
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
  border: 1px solid rgba(255, 255, 255, 0.3);
  border-radius: 12px;
  padding: 4px;
  gap: 4px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
}

.role-tab {
  flex: 1;
  padding: 12px 10px;
  border-radius: 8px;
  background: transparent;
  cursor: pointer;
  transition: all 0.3s;
  text-align: center;
  font-size: 13px;
  font-weight: 500;
  color: #606266;
  position: relative;
  white-space: nowrap;
}

.role-tab:hover {
  background: rgba(255, 255, 255, 0.7);
  color: #a8edea;
  transform: translateY(-1px);
}

.role-tab.active {
  background: linear-gradient(135deg, rgba(168, 237, 234, 0.9) 0%, rgba(254, 214, 227, 0.9) 100%);
  color: #fff;
  box-shadow: 0 4px 15px rgba(168, 237, 234, 0.35);
  transform: translateY(-1px);
}

.form-options {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 0;
}

.login-button {
  width: 100%;
  height: 48px;
  font-size: 16px;
  border-radius: 10px;
  background: linear-gradient(135deg, #a8edea 0%, #fed6e3 100%);
  border: none;
}

.login-button:hover {
  opacity: 0.9;
  transform: translateY(-2px);
  box-shadow: 0 5px 15px rgba(168, 237, 234, 0.3);
}

.login-footer {
  text-align: center;
  font-size: 14px;
  color: #606266;
}

.login-footer span {
  margin-right: 5px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .login-wrapper {
    flex-direction: column;
    max-width: 100%;
  }
  
  .left-panel {
    min-height: 300px;
    padding: 30px;
  }
  
  .illustration-svg {
    width: 200px;
    height: 200px;
  }
  
  .brand-title {
    font-size: 32px;
  }
  
  .brand-subtitle {
    font-size: 16px;
  }
  
  .brand-desc {
    font-size: 14px;
  }
  
  .right-panel {
    padding: 40px 30px;
  }
  
  .role-tab {
    padding: 10px 12px;
    font-size: 13px;
  }
}

@media (max-width: 480px) {
  .login-container {
    padding: 10px;
  }
  
  .login-wrapper {
    border-radius: 12px;
  }
  
  .left-panel {
    padding: 20px;
  }
  
  .illustration-svg {
    width: 150px;
    height: 150px;
  }
  
  .brand-title {
    font-size: 28px;
  }
  
  .right-panel {
    padding: 30px 20px;
  }
  
  .role-tabs {
    padding: 3px;
    border-radius: 8px;
  }
  
  .role-tab {
    padding: 8px 10px;
    font-size: 12px;
    border-radius: 6px;
  }
}
</style>