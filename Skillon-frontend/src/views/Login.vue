<template>
  <div class="login-container">
    <div class="login-wrapper">
      <!-- 左侧：图片展示区 -->
      <div class="left-panel">
        <div class="left-content">
          <div class="illustration">
            <svg viewBox="0 0 400 400" class="illustration-svg">
              <defs>
                <linearGradient id="grad1" x1="0%" y1="0%" x2="100%" y2="100%">
                  <stop offset="0%" style="stop-color:#667eea;stop-opacity:1" />
                  <stop offset="100%" style="stop-color:#764ba2;stop-opacity:1" />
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
            
            <el-form-item prop="role">
              <el-select v-model="loginForm.role" placeholder="请选择登录角色" size="large">
                <el-option label="普通用户" value="0" />
                <el-option label="管理员" value="1" />
                <el-option label="商家" value="2" />
              </el-select>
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
          
          <div class="divider">
            <span>或者</span>
          </div>
          
          <div class="social-login">
            <button class="social-btn wechat">
              <svg viewBox="0 0 24 24" width="20" height="20">
                <path fill="#07c160" d="M8.691 2.188C3.891 2.188 0 5.476 0 9.53c0 2.212 1.17 4.203 3.002 5.55a.59.59 0 0 1 .213.665l-.39 1.48c-.019.07-.048.141-.048.213 0 .163.13.295.29.295a.326.326 0 0 0 .167-.054l1.903-1.114a.864.864 0 0 1 .717-.098 10.16 10.16 0 0 0 2.837.403c.276 0 .543-.027.811-.05-.857-2.578.157-4.972 1.932-6.446 1.703-1.415 3.882-1.98 5.853-1.838-.576-3.583-4.196-6.348-8.596-6.348zM5.785 5.991c.642 0 1.162.529 1.162 1.18a1.17 1.17 0 0 1-1.162 1.178A1.17 1.17 0 0 1 4.623 7.17c0-.651.52-1.18 1.162-1.18zm5.813 0c.642 0 1.162.529 1.162 1.18a1.17 1.17 0 0 1-1.162 1.178 1.17 1.17 0 0 1-1.162-1.178c0-.651.52-1.18 1.162-1.18zm5.34 2.867c-1.797-.052-3.746.512-5.28 1.786-1.72 1.428-2.687 3.72-1.78 6.22.942 2.453 3.666 4.229 6.884 4.229.826 0 1.622-.12 2.361-.336a.722.722 0 0 1 .598.082l1.584.926a.272.272 0 0 0 .14.047c.134 0 .24-.112.24-.247 0-.06-.024-.12-.04-.178l-.327-1.233a.582.582 0 0 1-.023-.156.49.49 0 0 1 .201-.398C23.024 18.48 24 16.82 24 14.98c0-3.21-2.931-5.837-7.062-6.122zm-2.036 3.354c.535 0 .969.44.969.982a.976.976 0 0 1-.969.983.976.976 0 0 1-.969-.983c0-.542.434-.982.97-.982zm4.844 0c.535 0 .969.44.969.982a.976.976 0 0 1-.969.983.976.976 0 0 1-.969-.983c0-.542.434-.982.97-.982z"/>
              </svg>
            </button>
            <button class="social-btn qq">
              <svg viewBox="0 0 24 24" width="20" height="20">
                <path fill="#12b7f5" d="M12.003 2c-2.265 0-6.29 1.364-6.29 7.325v1.195S3.55 14.96 3.55 17.474c0 .665.17 1.025.28 1.025.113 0 .678-.36 1.245-1.702 0 0-.282-2.842 2.815-2.842.852 0 1.693.227 2.442.68 0 0-3.682 1.218-3.682 4.77 0 2.27 1.93 3.096 4.353 3.096 2.422 0 4.354-.826 4.354-3.096 0-3.552-3.682-4.77-3.682-4.77.748-.453 1.589-.68 2.442-.68 3.096 0 2.816 2.842 2.816 2.842.567 1.342 1.132 1.702 1.245 1.702.11 0 .28-.36.28-1.025 0-2.514-2.164-6.954-2.164-6.954V9.325C18.293 3.364 14.268 2 12.003 2z"/>
              </svg>
            </button>
            <button class="social-btn github">
              <svg viewBox="0 0 24 24" width="20" height="20">
                <path fill="#333" d="M12 0C5.374 0 0 5.373 0 12c0 5.302 3.438 9.8 8.207 11.387.599.111.793-.261.793-.577v-2.234c-3.338.726-4.033-1.416-4.033-1.416-.546-1.387-1.333-1.756-1.333-1.756-1.089-.745.083-.729.083-.729 1.205.084 1.839 1.237 1.839 1.237 1.07 1.834 2.807 1.304 3.492.997.107-.775.418-1.305.762-1.604-2.665-.305-5.467-1.334-5.467-5.931 0-1.311.469-2.381 1.236-3.221-.124-.303-.535-1.524.117-3.176 0 0 1.008-.322 3.301 1.23A11.509 11.509 0 0112 5.803c1.02.005 2.047.138 3.006.404 2.291-1.552 3.297-1.23 3.297-1.23.653 1.653.242 2.874.118 3.176.77.84 1.235 1.911 1.235 3.221 0 4.609-2.807 5.624-5.479 5.921.43.372.823 1.102.823 2.222v3.293c0 .319.192.694.801.576C20.566 21.797 24 17.3 24 12c0-6.627-5.373-12-12-12z"/>
              </svg>
            </button>
          </div>
          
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
  background: #f5f5f5;
  padding: 20px;
}

.login-wrapper {
  display: flex;
  width: 100%;
  max-width: 1000px;
  min-height: 600px;
  background: #fff;
  border-radius: 20px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.1);
  overflow: hidden;
}

/* 左侧面板 */
.left-panel {
  flex: 1;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px;
  position: relative;
  overflow: hidden;
}

.left-content {
  text-align: center;
  color: #fff;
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
  background: #fff;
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
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
}

.login-button:hover {
  opacity: 0.9;
  transform: translateY(-2px);
  box-shadow: 0 5px 15px rgba(102, 126, 234, 0.4);
}

.divider {
  display: flex;
  align-items: center;
  margin: 25px 0;
  color: #909399;
  font-size: 14px;
}

.divider::before,
.divider::after {
  content: '';
  flex: 1;
  height: 1px;
  background: #e5e5e5;
}

.divider span {
  padding: 0 15px;
}

.social-login {
  display: flex;
  justify-content: center;
  gap: 20px;
  margin-bottom: 30px;
}

.social-btn {
  width: 48px;
  height: 48px;
  border: 1px solid #e5e5e5;
  border-radius: 12px;
  background: #fff;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s;
}

.social-btn:hover {
  border-color: #667eea;
  transform: translateY(-3px);
  box-shadow: 0 5px 15px rgba(0, 0, 0, 0.1);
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
}
</style>