<template>
  <div class="login-container">
    <div class="login-card">
      <div class="login-header">
        <h2>技能交易平台</h2>
        <p>用户登录</p>
      </div>
      
      <el-form :model="loginForm" :rules="loginRules" ref="loginFormRef" class="login-form">
        <el-form-item prop="username">
          <el-input
            v-model="loginForm.username"
            placeholder="请输入用户名"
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
        
        <el-form-item>
          <el-checkbox v-model="loginForm.remember">记住我</el-checkbox>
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
        <el-link type="primary">忘记密码？</el-link>
        <el-link type="primary" @click="navigateToRegister">立即注册</el-link>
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
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 20px;
}

.login-card {
  width: 100%;
  max-width: 400px;
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.1);
  padding: 40px;
  transition: all 0.3s;
}

.login-card:hover {
  box-shadow: 0 15px 35px rgba(0, 0, 0, 0.15);
}

.login-header {
  text-align: center;
  margin-bottom: 30px;
}

.login-header img {
  width: 80px;
  height: 80px;
  margin-bottom: 16px;
}

.login-header h2 {
  font-size: 24px;
  font-weight: bold;
  color: #303133;
  margin-bottom: 8px;
}

.login-header p {
  font-size: 14px;
  color: #909399;
}

.login-form {
  margin-bottom: 20px;
}

.login-button {
  width: 100%;
  height: 48px;
  font-size: 16px;
}

.login-footer {
  display: flex;
  justify-content: space-between;
  margin-top: 20px;
}

/* 响应式设计 */
@media (max-width: 480px) {
  .login-card {
    padding: 20px;
  }
  
  .login-header img {
    width: 60px;
    height: 60px;
  }
  
  .login-header h2 {
    font-size: 20px;
  }
}
</style>