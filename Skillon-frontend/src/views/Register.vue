<template>
  <div class="register-container">
    <div class="register-wrapper">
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
      
      <!-- 右侧：表单区 -->
      <div class="right-panel">
        <div class="form-wrapper">
          <h2 class="form-title">欢迎注册</h2>
          <p class="form-subtitle">加入Skillon，开启技能之旅</p>
          
          <el-form :model="registerForm" :rules="registerRules" ref="registerFormRef" class="register-form">
            <el-form-item prop="username">
              <el-input
                v-model="registerForm.username"
                placeholder="请输入用户名"
                size="large"
              >
                <template #prefix>
                  <el-icon><User /></el-icon>
                </template>
              </el-input>
            </el-form-item>

            <el-form-item prop="email">
              <el-input
                v-model="registerForm.email"
                placeholder="请输入邮箱"
                size="large"
              >
                <template #prefix>
                  <el-icon><Message /></el-icon>
                </template>
              </el-input>
            </el-form-item>

            <el-form-item prop="phone">
              <el-input
                v-model="registerForm.phone"
                placeholder="请输入手机号码"
                size="large"
              >
                <template #prefix>
                  <el-icon><Phone /></el-icon>
                </template>
              </el-input>
            </el-form-item>

            <el-form-item prop="password">
              <el-input
                v-model="registerForm.password"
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

            <el-form-item prop="confirmPassword">
              <el-input
                v-model="registerForm.confirmPassword"
                type="password"
                placeholder="请确认密码"
                size="large"
                show-password
              >
                <template #prefix>
                  <el-icon><Lock /></el-icon>
                </template>
              </el-input>
            </el-form-item>
            
            <!-- 角色选择器 -->
            <div class="role-selector">
              <div
                v-for="role in roleOptions"
                :key="role.value"
                class="role-tab"
                :class="{ active: registerForm.role === role.value }"
                @click="registerForm.role = role.value"
              >
                {{ role.label }}
              </div>
            </div>
            
            <el-form-item>
              <el-button
                type="primary"
                class="register-button"
                size="large"
                @click="handleRegister"
                :loading="loading"
                :disabled="loading"
              >
                立即注册
              </el-button>
            </el-form-item>
          </el-form>
          
          <div class="register-footer">
            <p>已有账号？<el-link type="primary" @click="navigateToLogin">立即登录</el-link></p>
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
import { Connection, Shop, User, Message, Phone, Lock } from '@element-plus/icons-vue'
import { authApi } from '../api/auth'

const router = useRouter()

const registerFormRef = ref()
const loading = ref(false)

const registerForm = reactive({
  username: '',
  email: '',
  phone: '',
  password: '',
  confirmPassword: '',
  role: '1' // 默认普通用户
})

const roleOptions = [
  { label: '普通用户', value: '1', icon: '👤' },
  { label: '商家', value: '2', icon: '👨‍💼' }
]

const registerRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ],
  phone: [
    { required: true, message: '请输入手机号码', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号码', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度至少6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    {
      validator: (_rule: any, value: string, callback: any) => {
        if (value !== registerForm.password) {
          callback(new Error('两次输入密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ],
  role: [
    { required: true, message: '请选择角色', trigger: 'change' }
  ]
}

const handleRegister = async () => {
  if (!registerFormRef.value) return
  
  await registerFormRef.value.validate(async (valid: boolean) => {
    if (valid) {
      loading.value = true
      try {
        await authApi.register({
          username: registerForm.username,
          password: registerForm.password,
          email: registerForm.email,
          phone: registerForm.phone,
          role: parseInt(registerForm.role)
        })
        
        loading.value = false
        ElMessage.success('注册成功，请登录')
        router.push('/login')
      } catch (error) {
        loading.value = false
        ElMessage.error('注册失败，请稍后重试')
      }
    }
  })
}

const navigateToLogin = () => {
  router.push('/login')
}
</script>

<style scoped>
.register-container {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 100vh;
  padding: 20px;
  position: relative;
  isolation: isolate;
  background: url('/images/auth-bg.webp') center / cover no-repeat;
}

.register-container::before {
  content: '';
  position: absolute;
  inset: 0;
  z-index: -1;
  background: rgba(250, 246, 238, 0.72);
}

.register-wrapper {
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
  position: relative;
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
  padding: 40px;
  background: #EBE5DF;
}

.form-wrapper {
  width: 100%;
  max-width: 400px;
  background: #EBE5DF;
  border-radius: 20px;
  padding: 40px;
  box-shadow: 
    12px 12px 24px #cdc7c0,
    -12px -12px 24px #ffffff;
}

.form-title {
  font-size: 28px;
  font-weight: 600;
  color: #4A4238;
  margin-bottom: 8px;
}

.form-subtitle {
  font-size: 14px;
  color: #857F79;
  margin-bottom: 30px;
}

.register-form {
  margin-bottom: 20px;
}

/* 新拟态输入框 */
.register-form :deep(.el-input__wrapper) {
  background: #EBE5DF !important;
  box-shadow:
    inset 4px 4px 8px #cdc7c0,
    inset -4px -4px 8px #ffffff !important;
  border: none !important;
  border-radius: 12px !important;
  padding: 4px 16px 4px 12px !important;
}

.register-form :deep(.el-input__inner) {
  background: transparent !important;
  color: #4A4238 !important;
  height: 48px !important;
}

.register-form :deep(.el-input__inner::placeholder) {
  color: #a69b8d !important;
}

.register-form :deep(.el-input__prefix) {
  color: #D4A373 !important;
  display: flex;
  align-items: center;
  margin-right: 8px;
}

.register-form :deep(.el-input__prefix-inner) {
  display: flex;
  align-items: center;
}

/* 角色选择器 */
.role-selector {
  display: flex;
  gap: 12px;
  background: #EBE5DF;
  border-radius: 12px;
  padding: 4px;
  margin-bottom: 24px;
  box-shadow: 
    inset 3px 3px 6px #cdc7c0,
    inset -3px -3px 6px #ffffff;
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
  color: #857F79;
  position: relative;
  white-space: nowrap;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
}

.role-tab:hover {
  color: #D4A373;
}

.role-tab.active {
  background: linear-gradient(145deg, #D4A373, #c49363);
  color: #fff;
  box-shadow: 
    4px 4px 8px #c49363,
    -4px -4px 8px #e6b585;
}

.register-button {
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

.register-button:hover {
  box-shadow: 
    8px 8px 16px #c49363,
    -8px -8px 16px #e6b585 !important;
  transform: translateY(-2px);
}

.register-button:active {
  box-shadow: 
    inset 4px 4px 8px #b8895e,
    inset -4px -4px 8px #e0b080 !important;
  transform: translateY(0);
}

.register-footer {
  text-align: center;
  margin-top: 20px;
  font-size: 14px;
  color: #857F79;
}

.register-footer :deep(.el-link--primary) {
  color: #D4A373 !important;
  font-weight: 500;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .register-wrapper {
    flex-direction: column;
    min-height: auto;
  }
  
  .left-panel {
    padding: 30px 20px;
    min-height: 280px;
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
  
  .feature-icon {
    width: 48px;
    height: 48px;
    font-size: 20px;
  }
  
  .right-panel {
    padding: 30px;
  }
  
  .form-wrapper {
    padding: 30px 24px;
    box-shadow: none;
  }
}

@media (max-width: 480px) {
  .register-container {
    padding: 10px;
    background-position: center;
  }
  
  .register-wrapper {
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
  
  .form-wrapper {
    padding: 0;
    box-shadow: none;
    background: transparent;
  }
  
  .role-selector {
    padding: 3px;
    border-radius: 10px;
  }
  
  .role-tab {
    padding: 8px 10px;
    font-size: 12px;
    border-radius: 6px;
  }
}
</style>
