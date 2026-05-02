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
          <a href="/user/activities" class="nav-item" :class="{ active: activeNav === 'activities' }">活动</a>
          <a href="/user/skill-exchange" class="nav-item" :class="{ active: activeNav === 'skill-exchange' }">技能交换</a>
          <a href="/user/orders" class="nav-item" :class="{ active: activeNav === 'orders' }">订单</a>
          <a href="/user/profile" class="nav-item" :class="{ active: activeNav === 'profile' }">个人中心</a>
        </nav>

        <div class="navbar-right">
          <!-- 聊天图标 -->
          <div class="chat-icon" v-if="isLoggedIn" @click="handleChat">
            <el-badge :value="chatUnreadCount" :hidden="chatUnreadCount === 0" type="danger" :max="99">
              <el-icon size="20"><ChatDotRound /></el-icon>
            </el-badge>
          </div>
          
          <!-- 消息图标 -->
          <div class="message-icon" v-if="isLoggedIn" @click="toggleMessageDrawer">
            <el-badge :value="unreadCount" :hidden="unreadCount === 0" type="danger" :max="99">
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

    <!-- AI客服 -->
    <AIChat />
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, onUnmounted, ref, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '../../stores/user'
import { BellFilled, ChatDotRound } from '@element-plus/icons-vue'
import { systemApi } from '../../api/system'
import { messageApi, type Message } from '../../api/message'
import { chatApi } from '../../api/chat'
import { ElMessage } from 'element-plus'
import AIChat from '../../components/AIChat.vue'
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
  return getImageUrl(user?.avatar || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png')
})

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
    const res = await messageApi.getUnreadCount(Number(userStore.user.id))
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
    const res = await chatApi.getTotalUnreadCount(Number(userStore.user.id))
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
      Number(userStore.user.id),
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
    const res = await messageApi.markAllAsRead(Number(userStore.user.id))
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
  if (path.includes('/profile')) return 'profile'
  return 'home'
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
  localStorage.removeItem('token')
  localStorage.removeItem('role')
  router.push('/login')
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

<style scoped>
.user-layout {
  display: flex;
  flex-direction: column;
  min-height: 100vh;
}

.navbar {
  background: transparent;
  backdrop-filter: none;
  -webkit-backdrop-filter: none;
  box-shadow: none;
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  z-index: 1000;
  transition: all 0.3s ease;
  border-bottom: 1px solid transparent;
}

.navbar .navbar-title {
  color: #2E7D32;
  font-weight: bold;
  transition: all 0.3s ease;
}

.navbar .nav-item,
.navbar .user {
  color: #303133;
  font-weight: 500;
  transition: all 0.3s ease;
}

.navbar.scrolled {
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.12);
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  border-bottom: 1px solid rgba(46, 125, 50, 0.1);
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
  transition: all 0.3s ease;
  padding: 10px 16px;
  position: relative;
  border-radius: 8px;
}

.nav-item:hover {
  color: #2E7D32;
  background-color: rgba(46, 125, 50, 0.08);
  transform: translateY(-1px);
}

.nav-item.active {
  color: #2E7D32;
  background-color: rgba(46, 125, 50, 0.12);
  font-weight: 600;
}

.nav-item.active::after {
  content: '';
  position: absolute;
  bottom: -1px;
  left: 50%;
  transform: translateX(-50%);
  width: 24px;
  height: 3px;
  background: linear-gradient(90deg, #2E7D32, #66BB6A);
  border-radius: 2px;
}

.navbar-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

.message-icon {
  cursor: pointer;
  padding: 10px;
  border-radius: 10px;
  transition: all 0.3s ease;
  color: #303133;
  display: flex;
  align-items: center;
  justify-content: center;
}

.message-icon:hover {
  background: linear-gradient(135deg, rgba(46, 125, 50, 0.1), rgba(102, 187, 106, 0.1));
  color: #2E7D32;
  transform: translateY(-2px);
}

.chat-icon {
  cursor: pointer;
  padding: 10px;
  border-radius: 10px;
  transition: all 0.3s ease;
  color: #303133;
  display: flex;
  align-items: center;
  justify-content: center;
}

.chat-icon:hover {
  background: linear-gradient(135deg, rgba(46, 125, 50, 0.1), rgba(102, 187, 106, 0.1));
  color: #2E7D32;
  transform: translateY(-2px);
}

.user {
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  padding: 6px 12px;
  border-radius: 12px;
  transition: all 0.3s ease;
  background: rgba(255, 255, 255, 0.5);
}

.user:hover {
  background: linear-gradient(135deg, rgba(46, 125, 50, 0.1), rgba(102, 187, 106, 0.1));
  transform: translateY(-1px);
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

/* 消息抽屉样式 */
.message-drawer-content {
  height: 100%;
  display: flex;
  flex-direction: column;
}

.message-tabs {
  padding: 0 0 16px 0;
  border-bottom: 1px solid #eee;
}

.message-list {
  flex: 1;
  overflow-y: auto;
  padding: 16px 0;
}

.message-empty {
  padding: 40px 0;
}

.message-item {
  padding: 12px;
  border-radius: 8px;
  cursor: pointer;
  transition: background-color 0.3s;
  margin-bottom: 8px;
}

.message-item:hover {
  background-color: #f5f7fa;
}

.message-item.unread {
  background-color: #ecf5ff;
}

.message-item.unread:hover {
  background-color: #d9ecff;
}

.message-item-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.message-time {
  color: #909399;
  font-size: 12px;
}

.message-content {
  color: #606266;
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
  border-top: 1px solid #eee;
}

.message-footer {
  padding: 16px 0;
  border-top: 1px solid #eee;
  display: flex;
  justify-content: space-between;
  align-items: center;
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
