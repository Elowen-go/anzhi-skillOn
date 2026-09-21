<template>
  <div class="user-layout">
    <!-- 顶部导航栏 -->
    <header class="navbar">
      <div class="navbar-container">
        <!-- Logo -->
        <div class="navbar-brand">
          <div class="logo-box">
            <span class="logo-icon">S</span>
          </div>
          <span class="logo-text hidden-sm">Skillon</span>
        </div>

        <!-- Nav Items (Desktop) -->
        <nav class="navbar-nav">
          <a href="/user/home" class="nav-item" :class="{ active: activeNav === 'home' }" @click.prevent="handleNav('/user/home')">首页</a>
          <a href="/user/services" class="nav-item" :class="{ active: activeNav === 'services' }" @click.prevent="handleNav('/user/services')">服务</a>
          <a href="/user/activities" class="nav-item" :class="{ active: activeNav === 'activities' }" @click.prevent="handleNav('/user/activities')">活动</a>
          <a href="/user/skill-exchange" class="nav-item" :class="{ active: activeNav === 'skill-exchange' }" @click.prevent="handleNav('/user/skill-exchange')">技能交换</a>
          <a href="/user/orders" class="nav-item" :class="{ active: activeNav === 'orders' }" @click.prevent="handleNav('/user/orders', true)">订单</a>
        </nav>

        <!-- Actions -->
        <div class="navbar-right">
          <!-- 移动端菜单按钮 -->
          <button class="menu-btn" v-if="!isLoggedIn">
            <i class="fa-solid fa-bars"></i>
          </button>
          
          <!-- 聊天图标 -->
          <div class="icon-btn" v-if="isLoggedIn" @click="handleChat">
            <el-badge :value="chatUnreadCount" v-if="chatUnreadCount > 0" type="danger" :max="99">
              <el-icon size="18"><ChatDotRound /></el-icon>
            </el-badge>
            <el-icon size="18" v-else><ChatDotRound /></el-icon>
          </div>
          
          <!-- 消息图标 -->
          <div class="icon-btn" v-if="isLoggedIn" @click="toggleMessageDrawer">
            <el-badge :value="unreadCount" v-if="unreadCount > 0" type="danger" :max="99">
              <el-icon size="18"><BellFilled /></el-icon>
            </el-badge>
            <el-icon size="18" v-else><BellFilled /></el-icon>
          </div>

          <!-- 登录状态 -->
          <template v-if="isLoggedIn">
            <el-dropdown popper-class="user-dropdown-menu">
              <span class="user-avatar">
                <img :src="userAvatar" class="avatar-img" :alt="username" />
              </span>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item @click="handleProfile">
                    <el-icon><User /></el-icon>
                    <span>个人中心</span>
                  </el-dropdown-item>
                  <el-dropdown-item divided @click="handleLogout">
                    <el-icon><SwitchButton /></el-icon>
                    <span>退出登录</span>
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
          <template v-else>
            <button class="btn-login" @click="handleGoToLogin">登录</button>
            <button class="btn-register" @click="handleGoToRegister">注册</button>
          </template>
        </div>
      </div>
    </header>

    <!-- 主内容区 -->
    <main class="main">
      <router-view />
    </main>

    <!-- 消息抽屉 -->
    <el-drawer v-model="messageDrawerVisible" title="消息中心" size="400px" direction="rtl">
      <div class="message-drawer-content">
        <!-- 消息类型筛选 -->
        <div class="message-tabs">
          <el-radio-group v-model="messageType" size="small" @change="handleMessageTypeChange">
            <el-radio-button :label="0">全部</el-radio-button>
            <el-radio-button :label="1">系统通知</el-radio-button>
            <el-radio-button :label="2">订单消息</el-radio-button>
            <el-radio-button :label="3">技能交换</el-radio-button>
          </el-radio-group>
        </div>

        <!-- 消息列表 -->
        <div class="message-list" v-loading="messageLoading">
          <div v-if="messages.length === 0 && !messageLoading" class="message-empty">
            <el-empty description="暂无消息" />
          </div>
          <div
            v-for="message in messages"
            :key="message.id"
            class="message-item"
            :class="{ unread: message.status === 0 }"
            @click="handleMessageClick(message)"
          >
            <div class="message-item-header">
              <el-tag :type="getMessageTagType(message.type)" size="small">
                {{ message.typeName }}
              </el-tag>
              <span class="message-time">{{ formatTime(message.createTime) }}</span>
            </div>
            <div class="message-content">{{ message.content }}</div>
          </div>
        </div>

        <!-- 加载更多 -->
        <div class="message-load-more" v-if="messages.length < messageTotal">
          <el-button @click="loadMoreMessages" :loading="messageLoading">加载更多</el-button>
        </div>

        <!-- 底部操作 -->
        <div class="message-footer">
          <el-button type="primary" link @click="goToMessageCenter">查看全部消息</el-button>
          <el-button link @click="markAllAsRead" :disabled="unreadCount === 0">全部标为已读</el-button>
        </div>
      </div>
    </el-drawer>

    <!-- 页脚 - 聊天页面不显示 -->
    <footer v-if="!isChatPage && !isProfilePage" class="footer">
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

    <!-- AI客服 -->
    <AIChat />
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, onUnmounted, ref, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '../../stores/user'
import { BellFilled, ChatDotRound, User, SwitchButton } from '@element-plus/icons-vue'
import { systemApi } from '../../api/system'
import { messageApi, type Message } from '../../api/message'
import { chatApi } from '../../api/chat'
import { ElMessage } from 'element-plus'
import AIChat from '../../components/AIChat.vue'
import { promptLogin } from '../../utils/loginPrompt'
import { getImageUrl } from '../../utils/url'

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
  }
}

// 动态设置浏览器标题
const updateDocumentTitle = () => {
  const systemName = basicConfig.value.systemName || 'Skillon'
  const pageTitles: Record<string, string> = {
    '/user/home': '首页',
    '/user/services': '服务',
    '/user/activities': '活动中心',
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
  return getImageUrl(user?.avatar || '/images/placeholder.svg')
})

const handleNav = (path: string, requiresLogin = false) => {
  if (requiresLogin && !userStore.isLoggedIn) {
    promptLogin(path)
    return
  }

  router.push(path)
}

// 消息相关状态
const unreadCount = ref(0)
const messageDrawerVisible = ref(false)
const messageType = ref(0)
const messages = ref<Message[]>([])
const messageLoading = ref(false)
const messagePage = ref(1)
const messageSize = ref(10)
const messageTotal = ref(0)
let messagePollingTimer: number | null = null

// 聊天未读消息数量
const chatUnreadCount = ref(0)

// 获取未读消息数量
const fetchUnreadCount = async () => {
  if (!userStore.isLoggedIn || !userStore.user?.id) return

  try {
    const res = await messageApi.getUnreadCount(userStore.user.id)
    if (res.code === 200 && res.data) {
      unreadCount.value = res.data
    }
  } catch (err) {
  }
}

// 获取聊天未读消息数量
const fetchChatUnreadCount = async () => {
  if (!userStore.isLoggedIn || !userStore.user?.id) return

  try {
    const res = await chatApi.getTotalUnreadCount(userStore.user.id)
    if (res.code === 200 && res.data) {
      chatUnreadCount.value = res.data
    }
  } catch (err) {
  }
}

// 加载消息列表
const fetchMessages = async (page = 1, append = false) => {
  if (!userStore.isLoggedIn || !userStore.user?.id) return

  messageLoading.value = true
  try {
    const res = await messageApi.getMessagesByReceiverId(
      userStore.user.id,
      page,
      messageSize.value,
      messageType.value || undefined
    )
    if (res.code === 200 && res.data) {
      const data = res.data
      if (append) {
        messages.value = [...messages.value, ...data.records]
      } else {
        messages.value = data.records
      }
      messageTotal.value = data.total
      messagePage.value = page
    }
  } catch (err) {
  } finally {
    messageLoading.value = false
  }
}

// 切换消息抽屉
const toggleMessageDrawer = () => {
  messageDrawerVisible.value = !messageDrawerVisible.value
  if (messageDrawerVisible.value) {
    messagePage.value = 1
    fetchMessages(1, false)
  }
}

// 切换消息类型
const handleMessageTypeChange = () => {
  messagePage.value = 1
  fetchMessages(1, false)
}

// 加载更多消息
const loadMoreMessages = () => {
  const nextPage = messagePage.value + 1
  fetchMessages(nextPage, true)
}

// 标记全部已读
const markAllAsRead = async () => {
  if (!userStore.user?.id) return

  try {
    const res = await messageApi.markAllAsRead(userStore.user.id)
    if (res.code === 200) {
      ElMessage.success('已全部标为已读')
      unreadCount.value = 0
      fetchMessages(1, false)
    }
  } catch (err) {
    ElMessage.error('标记全部已读失败，请稍后重试')
    return
  }
}

// 点击消息
const handleMessageClick = async (message: Message) => {
  // 如果是未读消息，标记为已读
  if (message.status === 0) {
    try {
      await messageApi.markAsRead(message.id)
      message.status = 1
      unreadCount.value = Math.max(0, unreadCount.value - 1)
    } catch (err) {
      ElMessage.error('标记为已读失败，请稍后重试')
      return
    }
  }

  // 根据消息类型跳转到对应页面
  switch (message.type) {
    case 1: // 系统通知
      ElMessage.info(message.content)
      break
    case 2: // 订单消息
      router.push('/user/orders')
      break
    case 3: // 技能交换
      router.push('/user/skill-exchange')
      break
    default:
      ElMessage.info(message.content)
  }
}

// 获取消息标签类型
const getMessageTagType = (type: number) => {
  switch (type) {
    case 1:
      return 'warning'
    case 2:
      return 'success'
    case 3:
      return 'primary'
    default:
      return 'info'
  }
}

// 格式化时间
const formatTime = (time: string) => {
  if (!time) return ''
  const date = new Date(time)
  const now = new Date()
  const diff = now.getTime() - date.getTime()
  const oneDay = 24 * 60 * 60 * 1000

  if (diff < oneDay) {
    return date.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
  } else if (diff < 7 * oneDay) {
    return `${Math.floor(diff / oneDay)}天前`
  } else {
    return date.toLocaleDateString('zh-CN', { month: '2-digit', day: '2-digit' })
  }
}

// 跳转到消息中心
const goToMessageCenter = () => {
  messageDrawerVisible.value = false
  router.push('/user/messages')
}

// 计算当前激活的导航项
const activeNav = computed(() => {
  const path = route.path
  if (path.includes('/home')) return 'home'
  if (path.includes('/services')) return 'services'
  if (path.includes('/activities')) return 'activities'
  if (path.includes('/skill-exchange')) return 'skill-exchange'
  if (path.includes('/orders')) return 'orders'
  return ''
})

// 判断是否在聊天页面
const isChatPage = computed(() => {
  return route.path.includes('/chat')
})

// 判断是否在个人中心页面
const isProfilePage = computed(() => {
  return route.path.includes('/profile') || 
         route.path.includes('/my-coupons') || 
         route.path.includes('/payment') ||
         route.path.includes('/order-detail') ||
         route.path.includes('/order-create') ||
         route.path.includes('/transactions')
})

// 处理个人中心
const handleProfile = () => {
  router.push('/user/profile')
}

// 处理聊天
const handleChat = () => {
  router.push('/user/chat')
}

// 处理退出登录
const handleLogout = () => {
  userStore.logout()
  router.push('/login')
}

// 跳转到登录页
const handleGoToLogin = () => {
  router.push('/login')
}

// 跳转到注册页
const handleGoToRegister = () => {
  router.push('/register')
}

// 启动消息轮询
const startMessagePolling = () => {
  if (messagePollingTimer) {
    clearInterval(messagePollingTimer)
  }
  messagePollingTimer = window.setInterval(() => {
    fetchUnreadCount()
    fetchChatUnreadCount()
  }, 30000) // 每30秒检查一次
}

// 停止消息轮询
const stopMessagePolling = () => {
  if (messagePollingTimer) {
    clearInterval(messagePollingTimer)
    messagePollingTimer = null
  }
}

onMounted(() => {
  // 从localStorage恢复用户状态
  userStore.restoreState()

  // 加载系统配置
  loadSystemConfig()

  // 获取未读消息数量
  if (userStore.isLoggedIn) {
    fetchUnreadCount()
    fetchChatUnreadCount()
    startMessagePolling()
  }

  // 模拟数据加载

  // 监听滚动事件，实现导航栏滚动变色效果
  window.addEventListener('scroll', () => {
    const navbar = document.querySelector('.navbar')
    if (navbar) {
      navbar.classList.toggle('scrolled', window.scrollY > 50)
    }
  })
})

// 监听用户登录状态变化
watch(
  () => userStore.isLoggedIn,
  (isLoggedIn) => {
    if (isLoggedIn) {
      fetchUnreadCount()
      fetchChatUnreadCount()
      startMessagePolling()
    } else {
      stopMessagePolling()
      unreadCount.value = 0
      chatUnreadCount.value = 0
    }
  }
)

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

// 组件卸载时停止轮询
onUnmounted(() => {
  stopMessagePolling()
})
</script>

<style>
/* 全局样式 - 用户下拉菜单新拟态风格 */
.user-dropdown-menu {
  background: #EBE5DF !important;
  border: 1px solid rgba(255, 255, 255, 0.3) !important;
  border-radius: 16px !important;
  box-shadow: 8px 8px 16px #cdc7c0, -8px -8px 16px #ffffff !important;
  padding: 8px !important;
  min-width: 140px !important;
}

.user-dropdown-menu .el-dropdown-menu {
  background: transparent !important;
  border: none !important;
  box-shadow: none !important;
  padding: 0 !important;
}

.user-dropdown-menu .el-dropdown-menu__item {
  color: #4A4238 !important;
  font-size: 14px !important;
  padding: 12px 16px !important;
  border-radius: 12px !important;
  margin-bottom: 4px !important;
  display: flex !important;
  align-items: center !important;
  gap: 10px !important;
  transition: all 0.3s ease !important;
}

.user-dropdown-menu .el-dropdown-menu__item:last-child {
  margin-bottom: 0 !important;
}

.user-dropdown-menu .el-dropdown-menu__item:hover {
  background: #EBE5DF !important;
  box-shadow: inset 4px 4px 8px #cdc7c0, inset -4px -4px 8px #ffffff !important;
  color: #D4A373 !important;
}

.user-dropdown-menu .el-dropdown-menu__item .el-icon {
  font-size: 16px !important;
  color: #857F79 !important;
  transition: color 0.3s ease !important;
}

.user-dropdown-menu .el-dropdown-menu__item:hover .el-icon {
  color: #D4A373 !important;
}

.user-dropdown-menu .el-dropdown-menu__item.divided {
  border-top: 1px solid rgba(205, 199, 192, 0.3) !important;
  margin-top: 4px !important;
  padding-top: 12px !important;
}

.user-dropdown-menu .el-dropdown-menu__item.divided::before {
  display: none !important;
}

.user-dropdown-menu .el-popper__arrow::before {
  background: #EBE5DF !important;
  border: 1px solid rgba(255, 255, 255, 0.3) !important;
}

.user-dropdown-menu.el-popper[data-popper-placement^="bottom"] .el-popper__arrow::before {
  box-shadow: -4px -4px 8px #cdc7c0, 4px 4px 8px #ffffff !important;
}

/* 全局样式 - 抽屉新拟态风格 */
.el-drawer {
  background: #EBE5DF !important;
  border-radius: 24px 0 0 24px !important;
  box-shadow: -8px 0 16px #cdc7c0, 8px 0 16px #ffffff !important;
  border-left: 1px solid rgba(255, 255, 255, 0.3) !important;
}

.el-drawer__header {
  padding: 20px 24px 16px !important;
  margin-bottom: 0 !important;
  border-bottom: 1px solid rgba(205, 199, 192, 0.3) !important;
}

.el-drawer__title {
  color: #4A4238 !important;
  font-size: 18px !important;
  font-weight: 600 !important;
}

.el-drawer__close-btn {
  color: #857F79 !important;
  width: 36px !important;
  height: 36px !important;
  border-radius: 50% !important;
  background: #EBE5DF !important;
  box-shadow: 3px 3px 6px #cdc7c0, -3px -3px 6px #ffffff !important;
  transition: all 0.3s ease !important;
  display: flex !important;
  align-items: center !important;
  justify-content: center !important;
}

.el-drawer__close-btn:hover {
  color: #D4A373 !important;
  box-shadow: inset 3px 3px 6px #cdc7c0, inset -3px -3px 6px #ffffff !important;
}

.el-drawer__body {
  padding: 20px 24px !important;
}

.el-overlay {
  background-color: rgba(205, 199, 192, 0.4) !important;
}

</style>

<style scoped>
.user-layout {
  display: flex;
  flex-direction: column;
  min-height: 100vh;
  background-color: #EBE5DF;
}

:deep(.el-badge__content.is-fixed) {
  transform: translate(50%, -50%);
  top: 2px;
  right: 2px;
}

.navbar {
  position: fixed;
  top: 16px;
  left: 50%;
  transform: translateX(-50%);
  width: calc(100% - 32px);
  max-width: 1200px;
  z-index: 1000;
  transition: all 0.3s ease;
}

.navbar-container {
  background: #EBE5DF;
  border-radius: 24px;
  padding: 8px 24px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  box-shadow: 9px 9px 18px #cdc7c0, -9px -9px 18px #ffffff;
  border: 1px solid rgba(255, 255, 255, 0.2);
}

.navbar-brand {
  display: flex;
  align-items: center;
  gap: 8px;
}

.logo-box {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: #D4A373;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 4px 4px 8px #c4a078, -4px -4px 8px #e8c49a;
}

.logo-icon {
  color: #fff;
  font-size: 16px;
  font-weight: bold;
  font-family: 'Quicksand', sans-serif;
}

.logo-text {
  font-size: 18px;
  font-weight: bold;
  color: #4A4238;
  font-family: 'Quicksand', sans-serif;
}

.navbar-nav {
  display: flex;
  align-items: center;
  gap: 4px;
  background: #EBE5DF;
  padding: 4px;
  border-radius: 20px;
  box-shadow: inset 6px 6px 12px #cdc7c0, inset -6px -6px 12px #ffffff;
}

.nav-item {
  color: #857F79;
  text-decoration: none;
  font-size: 13px;
  font-weight: 500;
  padding: 8px 22px;
  border-radius: 16px;
  transition: all 0.3s ease;
}

.nav-item:hover {
  color: #D4A373;
}

.nav-item.active {
  color: #D4A373;
  background: #EBE5DF;
  box-shadow: 4px 4px 8px #cdc7c0, -4px -4px 8px #ffffff;
}

.navbar-right {
  display: flex;
  align-items: center;
  gap: 8px;
}

.menu-btn {
  display: none;
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: #EBE5DF;
  border: none;
  color: #857F79;
  cursor: pointer;
  box-shadow: 4px 4px 8px #cdc7c0, -4px -4px 8px #ffffff;
  transition: all 0.3s ease;
}

.menu-btn:hover {
  color: #D4A373;
}

.icon-btn {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: #EBE5DF;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  position: relative;
  color: #857F79;
  box-shadow: 4px 4px 8px #cdc7c0, -4px -4px 8px #ffffff;
  transition: all 0.3s ease;
}

.icon-btn:hover {
  color: #D4A373;
  transform: translateY(-2px);
}

.user-avatar {
  cursor: pointer;
}

.avatar-img {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  object-fit: cover;
  box-shadow: 4px 4px 8px #cdc7c0, -4px -4px 8px #ffffff;
  border: 2px solid #EBE5DF;
  transition: all 0.3s ease;
}

.avatar-img:hover {
  transform: translateY(-2px);
}

.btn-login {
  padding: 8px 16px;
  border-radius: 20px;
  background: #EBE5DF;
  border: none;
  color: #D4A373;
  font-size: 13px;
  font-weight: 600;
  cursor: pointer;
  box-shadow: 4px 4px 8px #cdc7c0, -4px -4px 8px #ffffff;
  transition: all 0.3s ease;
}

.btn-login:hover {
  transform: translateY(-2px);
  color: #b58658;
}

.btn-login:active {
  transform: translateY(0);
  box-shadow: inset 4px 4px 8px #cdc7c0, inset -4px -4px 8px #ffffff;
}

.btn-register {
  padding: 8px 16px;
  border-radius: 20px;
  background: #D4A373;
  border: none;
  color: #fff;
  font-size: 13px;
  font-weight: 600;
  cursor: pointer;
  box-shadow: 6px 6px 12px #bba693, -6px -6px 12px #ffffff;
  transition: all 0.3s ease;
}

.btn-register:hover {
  background: #b58658;
  transform: translateY(-2px);
}

.btn-register:active {
  transform: translateY(0);
  box-shadow: inset 4px 4px 8px #a89380, inset -4px -4px 8px #dab394;
}

.main {
  flex: 1;
  width: 100%;
  padding: 100px 24px 24px;
  background-color: #EBE5DF;
}

.footer {
  background-color: #EBE5DF;
  border-top: 1px solid rgba(205, 199, 192, 0.3);
  padding: 32px 0;
  margin-top: 40px;
}

.footer-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 24px;
  text-align: center;
}

.footer-links {
  display: flex;
  justify-content: center;
  gap: 32px;
  margin-bottom: 16px;
}

.footer-link {
  color: #857F79;
  text-decoration: none;
  font-size: 14px;
  transition: color 0.3s;
}

.footer-link:hover {
  color: #D4A373;
}

.footer-copyright {
  color: #A6A09A;
  font-size: 12px;
}

/* 消息抽屉样式 */
.message-drawer-content {
  height: 100%;
  display: flex;
  flex-direction: column;
  background-color: #EBE5DF;
}

.message-tabs {
  padding: 0 0 16px 0;
  border-bottom: 1px solid rgba(205, 199, 192, 0.3);
}

.message-tabs :deep(.el-radio-group) {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.message-tabs :deep(.el-radio-button__inner) {
  background: #EBE5DF !important;
  border: none !important;
  border-radius: 10px !important;
  box-shadow: 2px 2px 4px #cdc7c0, -2px -2px 4px #ffffff !important;
  color: #857F79 !important;
  font-size: 13px !important;
  padding: 8px 16px !important;
}

.message-tabs :deep(.el-radio-button.is-active .el-radio-button__inner) {
  background: #D4A373 !important;
  color: #fff !important;
  box-shadow: inset 2px 2px 4px #b58658, inset -2px -2px 4px #e8c49a !important;
}

.message-list {
  flex: 1;
  overflow-y: auto;
  padding: 16px 4px;
  margin: 0 -4px;
}

.message-empty {
  padding: 40px 0;
}

.message-item {
  padding: 16px;
  border-radius: 16px;
  cursor: pointer;
  transition: all 0.3s;
  margin-bottom: 16px;
  background: #EBE5DF;
  box-shadow: 4px 4px 8px #cdc7c0, -4px -4px 8px #ffffff;
}

.message-item:hover {
  transform: translateY(-2px);
}

.message-item.unread {
  background: #E29578;
  background: rgba(226, 149, 120, 0.1);
}

.message-item.unread:hover {
  background: rgba(226, 149, 120, 0.15);
}

.message-item-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.message-time {
  color: #A6A09A;
  font-size: 12px;
}

.message-content {
  color: #4A4238;
  font-size: 14px;
  line-height: 1.5;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.message-load-more {
  padding: 16px 0;
  text-align: center;
  border-top: 1px solid rgba(205, 199, 192, 0.3);
}

.message-footer {
  padding: 16px 0;
  border-top: 1px dashed rgba(205, 199, 192, 0.5);
  display: flex;
  justify-content: space-between;
  align-items: center;
}

/* 查看全部消息 - 保持 link 样式 */
.message-footer :deep(.el-button--primary.is-link) {
  background: transparent !important;
  border: none !important;
  box-shadow: none !important;
  color: #D4A373 !important;
}

/* 全部标为已读 - 新拟态立体感 */
.message-footer :deep(.el-button:not(.el-button--primary)) {
  background: #EBE5DF !important;
  border: none !important;
  border-radius: 10px !important;
  color: #A69B8D !important;
  box-shadow: 2px 2px 4px #cdc7c0, -2px -2px 4px #ffffff !important;
  padding: 8px 16px !important;
  transition: all 0.3s ease !important;
}

.message-footer :deep(.el-button:not(.el-button--primary):hover) {
  color: #D4A373 !important;
  box-shadow: 3px 3px 6px #cdc7c0, -3px -3px 6px #ffffff !important;
}

/* 响应式设计 */
@media (max-width: 900px) {
  .navbar-nav {
    display: none;
  }
  
  .btn-login,
  .btn-register {
    font-size: 12px;
    padding: 6px 12px;
  }
  
  .menu-btn {
    display: flex;
    align-items: center;
    justify-content: center;
  }
}

@media (max-width: 576px) {
  .navbar {
    top: 8px;
    width: calc(100% - 16px);
  }
  
  .navbar-container {
    padding: 8px 16px;
  }
  
  .navbar-right {
    gap: 4px;
  }
  
  .logo-text {
    display: none;
  }
  
  .btn-login,
  .btn-register {
    font-size: 11px;
    padding: 5px 10px;
  }
  
  .main {
    padding: 90px 16px 24px;
  }
  
  .footer-links {
    flex-wrap: wrap;
    gap: 16px;
  }
}

.hidden-sm {
  @media (max-width: 576px) {
    display: none;
  }
}
</style>
