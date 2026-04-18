<template>
  <div class="user-layout">
    <!-- 顶部导航栏 -->
    <header class="navbar">
      <div class="navbar-container">
        <div class="navbar-brand">
          <h1 class="navbar-title">Skillon</h1>
        </div>
        
        <nav class="navbar-nav">
          <a href="/user/home" class="nav-item" :class="{ active: activeNav === 'home' }">首页</a>
          <a href="/user/services" class="nav-item" :class="{ active: activeNav === 'services' }">服务</a>
          <a href="/user/skill-exchange" class="nav-item" :class="{ active: activeNav === 'skill-exchange' }">技能交换</a>
          <a href="/user/orders" class="nav-item" :class="{ active: activeNav === 'orders' }">订单</a>
          <a href="/user/profile" class="nav-item" :class="{ active: activeNav === 'profile' }">个人中心</a>
        </nav>
        
        <div class="navbar-right">
          <!-- 消息图标 -->
          <div class="message-icon" v-if="isLoggedIn" @click="handleMessage">
            <el-badge :hidden="!hasUnreadMessage" type="danger">
              <el-icon size="20"><BellFilled /></el-icon>
            </el-badge>
          </div>
          
          <el-dropdown v-if="isLoggedIn">
            <span class="user">
              <el-avatar :size="32" :src="userAvatar"></el-avatar>
              <span>{{ username }}</span>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="handleProfile">个人中心</el-dropdown-item>
                <el-dropdown-item @click="handleLogout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
          <a href="/login" class="nav-item" v-else>登录</a>
        </div>
      </div>
    </header>
    
    <!-- 主内容区 -->
    <main class="main">
      <router-view />
    </main>
    
    <!-- 页脚 -->
    <footer class="footer">
      <div class="footer-container">
        <div class="footer-links">
          <router-link to="/about" class="footer-link">关于我们</router-link>
          <router-link to="/terms" class="footer-link">服务条款</router-link>
          <router-link to="/privacy" class="footer-link">隐私政策</router-link>
          <router-link to="/contact" class="footer-link">联系我们</router-link>
        </div>
        <div class="footer-copyright">
          {{ basicConfig.copyright || '© 2026 Skillon. All rights reserved.' }}
        </div>
      </div>
    </footer>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '../../stores/user'
import { BellFilled } from '@element-plus/icons-vue'
import { systemApi } from '../../api/system'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

// 基础配置
const basicConfig = ref({
  systemName: 'Skillon',
  copyright: '© 2026 Skillon. All rights reserved.'
})

// 加载系统配置
const loadSystemConfig = async () => {
  try {
    const res = await systemApi.getBasicConfig()
    if (res.data) {
      basicConfig.value = { ...basicConfig.value, ...res.data }
    }
  } catch (err) {
    console.error('加载系统配置失败:', err)
  }
}

// 动态设置浏览器标题
const updateDocumentTitle = () => {
  const systemName = basicConfig.value.systemName || 'Skillon'
  const pageTitles: Record<string, string> = {
    '/user/home': '首页',
    '/user/services': '服务',
    '/user/skill-exchange': '技能交换',
    '/user/orders': '我的订单',
    '/user/profile': '个人中心',
    '/about': '关于我们',
    '/terms': '服务条款',
    '/privacy': '隐私政策',
    '/contact': '联系我们'
  }
  const pageTitle = pageTitles[route.path] || ''
  document.title = pageTitle ? `${pageTitle} - ${systemName}` : systemName
}

const isLoggedIn = computed(() => userStore.isLoggedIn)
const username = computed(() => {
  const user = userStore.user
  return user?.nickname || user?.username || '未知用户'
})
const userAvatar = computed(() => {
  const user = userStore.user
  return user?.avatar || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'
})

// 是否有未读消息
const hasUnreadMessage = ref(true)

// 处理消息点击
const handleMessage = () => {
  // 跳转到聊天页面
  router.push('/user/chat')
  // 点击后重置未读消息状态
  hasUnreadMessage.value = false
}

// 计算当前激活的导航项
const activeNav = computed(() => {
  const path = route.path
  if (path.includes('/home')) return 'home'
  if (path.includes('/services')) return 'services'
  if (path.includes('/skill-exchange')) return 'skill-exchange'
  if (path.includes('/orders')) return 'orders'
  if (path.includes('/profile')) return 'profile'
  return 'home'
})

// 处理个人中心
const handleProfile = () => {
  router.push('/user/profile')
}

// 处理退出登录
const handleLogout = () => {
  // 模拟退出登录
  localStorage.removeItem('token')
  localStorage.removeItem('role')
  router.push('/login')
}

onMounted(() => {
  // 从localStorage恢复用户状态
  userStore.restoreState()
  
  // 加载系统配置
  loadSystemConfig()
  
  // 模拟有未读消息
  if (userStore.isLoggedIn) {
    // 这里可以调用API检查是否有未读消息
    // 暂时模拟为有未读消息
    hasUnreadMessage.value = true
  }
  
  // 模拟数据加载
  console.log('User Layout loaded')
  
  // 监听滚动事件，实现导航栏滚动变色效果
  window.addEventListener('scroll', () => {
    const navbar = document.querySelector('.navbar')
    if (navbar) {
      navbar.classList.toggle('scrolled', window.scrollY > 50)
    }
  })
})

// 监听路由变化，更新浏览器标题
watch(
  () => route.path,
  () => {
    updateDocumentTitle()
  },
  { immediate: true }
)

// 监听配置变化，更新浏览器标题
watch(
  () => basicConfig.value,
  () => {
    updateDocumentTitle()
  },
  { deep: true }
)
</script>

<style scoped>
.user-layout {
  display: flex;
  flex-direction: column;
  min-height: 100vh;
}

.navbar {
  background-color: transparent;
  box-shadow: none;
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  z-index: 1000;
  transition: all 0.3s ease;
}

.navbar .navbar-title {
  color: #409EFF;
  font-weight: bold;
  transition: color 0.3s ease;
}

.navbar .nav-item,
.navbar .user {
  color: #303133;
  font-weight: bold;
  transition: color 0.3s ease;
}

.navbar.scrolled {
  box-shadow: 0 2px 20px rgba(0, 0, 0, 0.08);
  background: rgba(255, 255, 255, 0.85);
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
}

.navbar-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 64px;
}

.navbar-brand {
  display: flex;
  align-items: center;
  gap: 12px;
}

.navbar-brand img {
  width: 40px;
  height: 40px;
}

.navbar-title {
  font-size: 20px;
  font-weight: bold;
  color: #409EFF;
  margin: 0;
}

.navbar-nav {
  display: flex;
  gap: 32px;
}

.nav-item {
  color: #303133;
  text-decoration: none;
  font-size: 14px;
  font-weight: 500;
  transition: color 0.3s;
  padding: 8px 0;
  position: relative;
}

.nav-item:hover {
  color: #409EFF;
}

.nav-item.active {
  color: #409EFF;
}

.nav-item.active::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 0;
  width: 100%;
  height: 2px;
  background-color: #409EFF;
}

.navbar-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

.message-icon {
  cursor: pointer;
  padding: 8px;
  border-radius: 4px;
  transition: background-color 0.3s;
  color: #303133;
}

.message-icon:hover {
  background-color: #f5f7fa;
  color: #409EFF;
}

.user {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 4px 8px;
  border-radius: 4px;
  transition: background-color 0.3s;
}

.user:hover {
  background-color: #f5f7fa;
}

.main {
  flex: 1;
  width: 100%;
  padding: 88px 20px 24px;
  background-color: #f5f7fa;
}

.footer {
  background-color: #fff;
  border-top: 1px solid #e8e8e8;
  padding: 32px 0;
  margin-top: 40px;
}

.footer-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
  text-align: center;
}

.footer-links {
  display: flex;
  justify-content: center;
  gap: 32px;
  margin-bottom: 16px;
}

.footer-link {
  color: #606266;
  text-decoration: none;
  font-size: 14px;
  transition: color 0.3s;
}

.footer-link:hover {
  color: #409EFF;
}

.footer-copyright {
  color: #909399;
  font-size: 12px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .navbar-container {
    padding: 0 16px;
  }
  
  .navbar-nav {
    gap: 16px;
  }
  
  .nav-item {
    font-size: 12px;
  }
  
  .main {
    padding: 16px 16px;
  }
  
  .footer-links {
    flex-wrap: wrap;
    gap: 16px;
  }
}
</style>