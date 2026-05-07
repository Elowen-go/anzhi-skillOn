<template>
  <div class="register-container" :style="{ backgroundImage: `url(${bgImage})`, backgroundSize: 'cover', backgroundPosition: 'center', backgroundAttachment: 'fixed' }">
    <div class="register-wrapper">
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
            <circle cx="350" cy="50" r="30" fill="rgba(255,255,255,0.3)" />
            <circle cx="50" cy="350" r="40" fill="rgba(255,255,255,0.3)" />
            <circle cx="200" cy="380" r="20" fill="rgba(255,255,255,0.3)" />
            <circle cx="380" cy="200" r="25" fill="rgba(255,255,255,0.2)" />
            <circle cx="20" cy="200" r="35" fill="rgba(255,255,255,0.25)" />
            
            <!-- 中心节点 -->
            <circle cx="200" cy="200" r="40" fill="url(#grad1)" />
            <circle cx="200" cy="200" r="15" fill="#fff" />
            
            <!-- 周围节点 -->
            <circle cx="100" cy="120" r="25" fill="url(#grad1)" />
            <circle cx="300" cy="120" r="25" fill="url(#grad1)" />
            <circle cx="100" cy="280" r="25" fill="url(#grad1)" />
            <circle cx="300" cy="280" r="25" fill="url(#grad1)" />
            <circle cx="200" cy="80" r="20" fill="url(#grad1)" />
            <circle cx="200" cy="320" r="20" fill="url(#grad1)" />
            
            <!-- 连接线 -->
            <line x1="180" y1="190" x2="115" y2="135" stroke="rgba(255,255,255,0.6)" stroke-width="3" />
            <line x1="220" y1="190" x2="285" y2="135" stroke="rgba(255,255,255,0.6)" stroke-width="3" />
            <line x1="180" y1="210" x2="115" y2="265" stroke="rgba(255,255,255,0.6)" stroke-width="3" />
            <line x1="220" y1="210" x2="285" y2="265" stroke="rgba(255,255,255,0.6)" stroke-width="3" />
            <line x1="200" y1="160" x2="200" y2="100" stroke="rgba(255,255,255,0.6)" stroke-width="3" />
            <line x1="200" y1="240" x2="200" y2="300" stroke="rgba(255,255,255,0.6)" stroke-width="3" />
            
            <!-- 小装饰点 -->
            <circle cx="100" cy="120" r="8" fill="#fff" />
            <circle cx="300" cy="120" r="8" fill="#fff" />
            <circle cx="100" cy="280" r="8" fill="#fff" />
            <circle cx="300" cy="280" r="8" fill="#fff" />
            <circle cx="200" cy="80" r="6" fill="#fff" />
            <circle cx="200" cy="320" r="6" fill="#fff" />
          </svg>
          </div>
          
          <h1 class="brand-title">Skillon</h1>
          <p class="brand-subtitle">技能交换，价值共享</p>
          <p class="brand-desc">连接有技能的你和需要技能的人<br />让每一份技能都发挥最大价值</p>
          
          <div class="dots">
            <span class="dot active"></span>
            <span class="dot"></span>
            <span class="dot"></span>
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
                prefix-icon="User"
                size="large"
              />
            </el-form-item>
            
            <el-form-item prop="email">
              <el-input
                v-model="registerForm.email"
                placeholder="请输入邮箱"
                prefix-icon="Message"
                size="large"
              />
            </el-form-item>
            
            <el-form-item prop="phone">
              <el-input
                v-model="registerForm.phone"
                placeholder="请输入手机号码"
                prefix-icon="Phone"
                size="large"
              />
            </el-form-item>
            
            <el-form-item prop="password">
              <el-input
                v-model="registerForm.password"
                type="password"
                placeholder="请输入密码"
                prefix-icon="Lock"
                size="large"
                show-password
              />
            </el-form-item>
            
            <el-form-item prop="confirmPassword">
              <el-input
                v-model="registerForm.confirmPassword"
                type="password"
                placeholder="请确认密码"
                prefix-icon="Lock"
                size="large"
                show-password
              />
            </el-form-item>
            
            <!-- 角色选择 -->
            <div class="role-selector">
              <div 
                v-for="role in roleOptions" 
                :key="role.value"
                class="role-tab"
                :class="{ active: registerForm.role === role.value }"
                @click="registerForm.role = role.value"
              >
                <span class="role-icon">{{ role.icon }}</span>
                <span class="role-label">{{ role.label }}</span>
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
import { authApi } from '../api/auth'
import bgImage from '../assets/bg.jpg'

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
        const response = await authApi.register({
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
}

.register-wrapper {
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
  position: relative;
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

.dots {
  display: flex;
  justify-content: center;
  gap: 10px;
  margin-top: 40px;
}

.dot {
  width: 10px;
  height: 10px;
  border-radius: 50%;
  background: rgba(255,255,255,0.4);
  cursor: pointer;
  transition: all 0.3s;
}

.dot.active {
  background: rgba(255,255,255,0.9);
  width: 30px;
  border-radius: 5px;
}

.dot:hover {
  background: rgba(255,255,255,0.7);
}

/* 右侧面板 */
.right-panel {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px;
}

.form-wrapper {
  width: 100%;
  max-width: 360px;
}

.form-title {
  font-size: 28px;
  font-weight: bold;
  color: #333;
  margin-bottom: 8px;
}

.form-subtitle {
  font-size: 14px;
  color: #666;
  margin-bottom: 30px;
}

.register-form {
  margin-bottom: 20px;
}

/* 角色选择器 */
.role-selector {
  display: flex;
  gap: 12px;
  background: rgba(0, 0, 0, 0.03);
  border-radius: 10px;
  padding: 8px;
  margin-bottom: 24px;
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
  color: #666;
  position: relative;
  white-space: nowrap;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
}

.role-icon {
  font-size: 24px;
}

.role-label {
  font-size: 12px;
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

.register-button {
  width: 100%;
  height: 48px;
  font-size: 16px;
  border-radius: 10px;
  background: linear-gradient(135deg, #a8edea 0%, #fed6e3 100%);
  border: none;
  color: #333;
}

.register-button:hover {
  opacity: 0.9;
  transform: translateY(-2px);
  box-shadow: 0 5px 15px rgba(168, 237, 234, 0.3);
}

.register-footer {
  text-align: center;
  margin-top: 20px;
  font-size: 14px;
  color: #666;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .register-wrapper {
    flex-direction: column;
    min-height: auto;
  }
  
  .left-panel {
    padding: 30px 20px;
  }
  
  .brand-title {
    font-size: 32px;
  }
  
  .brand-subtitle {
    font-size: 16px;
  }
  
  .illustration-svg {
    width: 200px;
    height: 200px;
  }
  
  .right-panel {
    padding: 30px 20px;
  }
}
</style>