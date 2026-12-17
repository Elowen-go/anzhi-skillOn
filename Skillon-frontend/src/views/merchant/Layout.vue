<template>
  <el-container class="merchant-layout">
    <el-aside :width="isCollapse ? '64px' : '200px'" class="aside" :class="{ 'is-collapse': isCollapse }">
      <div class="logo">
        <h3 class="logo-text">Skillon</h3>
      </div>
      <el-menu
        :default-active="activeMenu"
        class="menu"
        :collapse="isCollapse"
        :collapse-transition="false"
        router
      >
        <el-menu-item index="/merchant/home">
          <el-icon><House /></el-icon>
          <template #title>仪表盘</template>
        </el-menu-item>
        <el-menu-item index="/merchant/service-manage">
          <el-icon><Goods /></el-icon>
          <template #title>服务管理</template>
        </el-menu-item>
        <el-menu-item index="/merchant/order-manage">
          <el-icon><Ticket /></el-icon>
          <template #title>订单管理</template>
        </el-menu-item>
        <el-menu-item index="/merchant/refund-manage">
          <el-icon><Warning /></el-icon>
          <template #title>售后管理</template>
        </el-menu-item>
        <el-menu-item index="/merchant/evaluation-manage">
          <el-icon><Star /></el-icon>
          <template #title>评价管理</template>
        </el-menu-item>
        <el-menu-item index="/merchant/complaint-manage">
          <el-icon><Warning /></el-icon>
          <template #title>投诉管理</template>
        </el-menu-item>
        <el-menu-item index="/merchant/chat">
          <el-icon><MessageIcon /></el-icon>
          <template #title>消息</template>
        </el-menu-item>
        <el-menu-item index="/merchant/finance-manage">
          <el-icon><Money /></el-icon>
          <template #title>财务管理</template>
        </el-menu-item>
        <el-menu-item index="/merchant/shop-setting">
          <el-icon><Setting /></el-icon>
          <template #title>店铺设置</template>
        </el-menu-item>
        <el-menu-item index="/merchant/marketing-tool">
          <el-icon><Present /></el-icon>
          <template #title>营销工具</template>
        </el-menu-item>
        <el-menu-item index="/merchant/profile">
          <el-icon><User /></el-icon>
          <template #title>安全中心</template>
        </el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="header">
        <div class="header-left">
          <el-button
            type="text"
            icon="Menu"
            @click="toggleCollapse"
            class="menu-toggle"
          />
          <el-breadcrumb separator="/" class="breadcrumb">
            <el-breadcrumb-item
              v-for="(item, index) in breadcrumb"
              :key="index"
              :to="item.path"
            >
              {{ item.title }}
            </el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="header-right">
          <!-- 聊天图标 -->
          <div class="chat-icon" @click="handleChat">
            <el-badge :value="chatUnreadCount" v-if="chatUnreadCount > 0" type="danger" :max="99">
              <el-icon size="18"><ChatDotRound /></el-icon>
            </el-badge>
            <el-icon size="18" v-else><ChatDotRound /></el-icon>
          </div>
          
          <!-- 消息图标 -->
          <el-dropdown trigger="click" class="message-dropdown">
            <div class="message-icon">
              <el-badge :value="unreadCount" v-if="unreadCount > 0" type="danger" :max="99">
                <el-icon size="18" class="message-icon-inner"><BellFilled /></el-icon>
              </el-badge>
              <el-icon size="18" class="message-icon-inner" v-else><BellFilled /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <div class="message-header">
                  <span>消息通知</span>
                  <el-button type="text" size="small" @click="markAllAsRead" v-if="unreadCount > 0">
                    全部标为已读
                  </el-button>
                </div>
                <div class="message-list">
                  <el-dropdown-item v-for="message in messages" :key="message.id" class="message-item" @click="viewMessage(message.id)">
                    <div class="message-content" :class="{ 'unread': !message.read }">
                      <div class="message-title">{{ message.title }}</div>
                      <div class="message-text">{{ message.content }}</div>
                      <div class="message-time">{{ message.time }}</div>
                    </div>
                  </el-dropdown-item>
                  <div v-if="messages.length === 0" class="message-empty">
                    暂无消息
                  </div>
                </div>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
          
          <el-dropdown>
            <span class="user">
              <el-avatar :size="32" :src="userAvatar"></el-avatar>
              <span>{{ username }}</span>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="handleProfile">安全中心</el-dropdown-item>
                <el-dropdown-item @click="handleLogout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>
      <el-main class="main" :class="{ 'main-chat': route.path === '/merchant/chat' }">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import {
  House,
  User,
  Goods,
  Ticket,
  Star,
  Warning,
  Message as MessageIcon,
  Money,
  Setting,
  Present,
  ChatDotRound,
  BellFilled
} from '@element-plus/icons-vue'
import { messageApi, type Message } from '../../api/message'
import { chatApi } from '../../api/chat'
import { merchantApi } from '../../api/merchant'
import { getImageUrl } from '../../utils/url'
import { ElMessage } from 'element-plus'

// 本地消息类型，用于显示
interface LocalMessage extends Message {
  title?: string
  time?: string
  read?: boolean
}

const router = useRouter()
const route = useRoute()

const isCollapse = ref(false)
const activeMenu = ref('/merchant/home')
const breadcrumb = ref([{ title: '仪表盘', path: '/merchant/home' }])
const username = ref('商家')
const merchantLogo = ref('')
const userAvatar = computed(() => getImageUrl(merchantLogo.value) || '/images/placeholder.svg')

const loadMerchantProfile = async () => {
  const userId = localStorage.getItem('userId')
  if (!userId) return

  try {
    const response = await merchantApi.getMerchantByUserId(userId) as any
    const merchant = response.data?.data || response.data || response
    if (merchant) {
      username.value = merchant.merchantName || merchant.merchant_name || localStorage.getItem('nickname') || localStorage.getItem('username') || '商家'
      merchantLogo.value = merchant.logo || ''
    }
  } catch (_error) {
    // 商家资料加载失败时保留默认头像和名称，不影响布局使用
  }
}

const handleMerchantProfileUpdated = (event: Event) => {
  const detail = (event as CustomEvent<{ logo?: string; merchantName?: string }>).detail
  if (!detail) return
  if (detail.logo !== undefined) merchantLogo.value = detail.logo
  if (detail.merchantName) username.value = detail.merchantName
}

// 消息相关
const messages = ref<LocalMessage[]>([])
const unreadCount = ref(0)

// 聊天未读消息数量
const chatUnreadCount = ref(0)

// 轮询定时器
let messagePollingTimer: number | null = null

const toggleCollapse = () => {
  isCollapse.value = !isCollapse.value
}

const handleProfile = () => {
  router.push('/merchant/profile')
}

const handleLogout = () => {
  localStorage.removeItem('token')
  localStorage.removeItem('role')
  router.push('/login')
}

const handleChat = () => {
  router.push('/merchant/chat')
}

// 获取未读消息数量
const fetchUnreadCount = async () => {
  const userId = localStorage.getItem('userId')
  if (!userId) return

  try {
    const res = await messageApi.getUnreadCount(userId)
    if (res.code === 200 && res.data) {
      unreadCount.value = res.data
    }
  } catch (err) {
    ElMessage.error('获取未读消息数量失败，请稍后重试')
  }
}

// 获取聊天未读消息数量
const fetchChatUnreadCount = async () => {
  const userId = localStorage.getItem('userId')
  if (!userId) return

  try {
    const res = await chatApi.getTotalUnreadCount(userId)
    if (res.code === 200 && res.data) {
      chatUnreadCount.value = res.data
    }
  } catch (err) {
    ElMessage.error('获取聊天未读消息数量失败，请稍后重试')
  }
}

// 消息相关方法
const loadMessages = async () => {
  const userId = localStorage.getItem('userId')
  if (!userId) {
    return
  }
  
  try {
    const res = await messageApi.getMessagesByReceiverId(userId, 1, 10)
    if (res.code === 200 && res.data) {
      const messageList = res.data.records || []
      messages.value = messageList.map((msg: any) => ({
        id: msg.id,
        title: getMessageTitle(msg.type),
        content: msg.content,
        time: formatDateTime(msg.createTime),
        read: msg.status === 1
      }))
      unreadCount.value = messages.value.filter(m => !m.read).length
    }
  } catch (err) {
    ElMessage.error('获取消息列表失败，请稍后重试')
  }
}

const viewMessage = async (id: string | number) => {
  try {
    await messageApi.markAsRead(id)
    const message = messages.value.find(m => m.id === id)
    if (message) {
      message.read = true
      unreadCount.value = messages.value.filter(m => !m.read).length
    }
  } catch (err) {
    ElMessage.error('标记消息已读失败，请稍后重试')
  }
}

const markAllAsRead = async () => {
  try {
    const userId = localStorage.getItem('userId')
    if (!userId) {
      return
    }
    
    await messageApi.markAllAsRead(userId)
    messages.value.forEach(message => {
      message.read = true
    })
    unreadCount.value = 0
  } catch (err) {
    ElMessage.error('标记所有消息已读失败，请稍后重试')
  }
}

// 根据消息类型获取标题
const getMessageTitle = (type: number) => {
  switch (type) {
    case 1: return '系统通知'
    case 2: return '订单消息'
    case 3: return '技能交换消息'
    default: return '消息'
  }
}

// 格式化日期时间
const formatDateTime = (dateTime: string) => {
  const date = new Date(dateTime)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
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

interface BreadcrumbItem {
  title: string
  path: string
}

const updateBreadcrumb = () => {
  const path = route.path
  const breadcrumbArr: BreadcrumbItem[] = [{ title: '首页', path: '/merchant/home' }]
  
  if (path.includes('/service-manage')) {
    breadcrumbArr.push({ title: '服务管理', path: '/merchant/service-manage' })
  } else if (path.includes('/order-manage')) {
    breadcrumbArr.push({ title: '订单管理', path: '/merchant/order-manage' })
  } else if (path.includes('/refund-manage')) {
    breadcrumbArr.push({ title: '售后管理', path: '/merchant/refund-manage' })
  } else if (path.includes('/evaluation-manage')) {
    breadcrumbArr.push({ title: '评价管理', path: '/merchant/evaluation-manage' })
  } else if (path.includes('/complaint-manage')) {
    breadcrumbArr.push({ title: '投诉管理', path: '/merchant/complaint-manage' })
  } else if (path.includes('/chat')) {
    breadcrumbArr.push({ title: '消息', path: '/merchant/chat' })
  } else if (path.includes('/finance-manage')) {
    breadcrumbArr.push({ title: '财务管理', path: '/merchant/finance-manage' })
  } else if (path.includes('/shop-setting')) {
    breadcrumbArr.push({ title: '店铺设置', path: '/merchant/shop-setting' })
  } else if (path.includes('/marketing-tool')) {
    breadcrumbArr.push({ title: '营销工具', path: '/merchant/marketing-tool' })
  } else if (path.includes('/profile')) {
    breadcrumbArr.push({ title: '安全中心', path: '/merchant/profile' })
  }
  
  breadcrumb.value = breadcrumbArr
  activeMenu.value = path
}

watch(
  () => route.path,
  () => {
    updateBreadcrumb()
  }
)

onMounted(() => {
  updateBreadcrumb()
  loadMerchantProfile()
  loadMessages()
  fetchUnreadCount()
  fetchChatUnreadCount()
  startMessagePolling()
  window.addEventListener('merchant-profile-updated', handleMerchantProfileUpdated)
})

onUnmounted(() => {
  stopMessagePolling()
  window.removeEventListener('merchant-profile-updated', handleMerchantProfileUpdated)
})
</script>

<style scoped>
.aside {
  background-color: #fff;
  transition: width 0.3s;
  height: 100vh;
  flex: 0 0 auto;
  overflow: hidden;
  overflow-x: hidden;
  border-right: 1px solid #e8e8e8;
}

.merchant-layout {
  width: 100%;
  height: 100vh;
  min-height: 0;
  overflow: hidden;
}

.merchant-layout > :deep(.el-container) {
  min-width: 0;
  height: 100vh;
  min-height: 0;
  overflow: hidden;
}

.aside.is-collapse {
  width: 64px !important;
}

:deep(.el-badge__content.is-fixed) {
  top: 2px;
  right: 2px;
  transform: translate(50%, -50%);
}

.logo {
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0 20px;
  transition: all 0.3s;
  background-color: #fff;
}

.logo-text {
  font-size: 18px;
  font-weight: bold;
  color: #1890ff;
  margin: 0;
  text-align: center;
  writing-mode: horizontal-tb;
  text-orientation: mixed;
  letter-spacing: 2px;
  width: 100%;
  white-space: nowrap;
}

.is-collapse .logo-text {
  writing-mode: horizontal-tb;
  font-size: 24px;
  letter-spacing: 0;
  color: #1890ff;
  width: 100%;
  white-space: nowrap;
}

.menu {
  border-right: none;
  height: calc(100vh - 64px);
  background-color: #fff;
  overflow-y: auto;
  overflow-x: hidden;
}

.menu :deep(.el-menu-item) {
  color: #333;
}

.menu :deep(.el-menu-item.is-active) {
  color: #1890ff;
  background-color: #f0f9ff;
}

.menu :deep(.el-icon) {
  color: #666;
}

.menu :deep(.el-menu-item.is-active .el-icon) {
  color: #1890ff;
}

.header {
  background-color: #fff;
  border-bottom: 1px solid #e8e8e8;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  height: 64px;
  flex: 0 0 64px;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

.chat-icon {
  cursor: pointer;
  padding: 8px;
  border-radius: 4px;
  transition: background-color 0.3s;
  color: #606266;
}

.chat-icon:hover {
  background-color: #f5f7fa;
  color: #409eff;
}

.message-dropdown {
  z-index: 1000;
}

.message-icon {
  cursor: pointer;
  padding: 8px;
  border-radius: 4px;
  transition: background-color 0.3s;
  color: #606266;
}

.message-icon:hover {
  background-color: #f5f7fa;
  color: #409eff;
}

.message-icon-inner {
  font-size: 20px;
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

.message-header {
  padding: 12px 16px;
  border-bottom: 1px solid #e8e8e8;
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-weight: 500;
  color: #303133;
}

.message-list {
  max-height: 400px;
  overflow-y: auto;
}

.message-item {
  padding: 0 !important;
}

.message-content {
  padding: 12px 16px;
  cursor: pointer;
  transition: background-color 0.3s;
}

.message-content:hover {
  background-color: #f5f7fa;
}

.message-content.unread {
  background-color: #f0f9ff;
}

.message-content.unread:hover {
  background-color: #e6f7ff;
}

.message-title {
  font-size: 14px;
  font-weight: 500;
  color: #303133;
  margin-bottom: 4px;
}

.message-text {
  font-size: 12px;
  color: #606266;
  margin-bottom: 4px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.message-time {
  font-size: 12px;
  color: #909399;
}

.message-empty {
  padding: 32px;
  text-align: center;
  color: #909399;
  font-size: 14px;
}

.main {
  background-color: #f5f7fa;
  padding: 24px;
  min-height: 0;
  flex: 1 1 auto;
  overflow-y: auto;
  overflow-x: hidden;
}

.main-chat {
  padding: 0;
  overflow: hidden;
}
</style>
