<template>
  <el-container style="min-height: 100vh">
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
        <el-menu-item index="/merchant/evaluation-manage">
          <el-icon><Star /></el-icon>
          <template #title>评价管理</template>
        </el-menu-item>
        <el-menu-item index="/merchant/complaint-manage">
          <el-icon><Warning /></el-icon>
          <template #title>投诉管理</template>
        </el-menu-item>
        <el-menu-item index="/merchant/chat">
          <el-icon><Message /></el-icon>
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
          <el-dropdown trigger="click">
            <div class="message-icon">
              <el-badge :value="unreadCount" :hidden="unreadCount === 0">
                <el-icon class="message-icon-inner"><Message /></el-icon>
              </el-badge>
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
      <el-main class="main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup lang="ts">
import { ref, onMounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import {
  House,
  User,
  Goods,
  Ticket,
  Star,
  Warning,
  Message,
  Money,
  Setting,
  Present
} from '@element-plus/icons-vue'
import { messageApi } from '../../api/message'
import { ElMessage } from 'element-plus'

const router = useRouter()
const route = useRoute()

const isCollapse = ref(false)
const activeMenu = ref('/merchant/home')
const breadcrumb = ref([{ title: '仪表盘', path: '/merchant/home' }])
const username = ref('商家')
const userAvatar = ref('https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=merchant%20avatar%20icon&image_size=square')

// 消息相关
const messages = ref<any[]>([])
const unreadCount = ref(0)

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

// 消息相关方法
const loadMessages = async () => {
  // 从localStorage获取用户ID
  const userId = localStorage.getItem('userId')
  if (!userId) {
    return
  }
  
  try {
    // 获取消息列表
    const response = await messageApi.getMessagesByReceiverId(userId) as any
    const messageList = response.data?.data || response.data || response
    if (Array.isArray(messageList)) {
      // 转换消息格式
      messages.value = messageList.map((msg: any) => ({
        id: msg.id,
        title: getMessageTitle(msg.type),
        content: msg.content,
        time: formatDateTime(msg.createTime),
        read: msg.status === 1
      }))
      // 更新未读消息数
      unreadCount.value = messages.value.filter(m => !m.read).length
    }
  } catch (err) {
    console.error('获取消息列表失败:', err)
  }
}

const viewMessage = async (id: number) => {
  try {
    // 标记消息为已读
    await messageApi.markAsRead(id.toString())
    // 更新本地消息状态
    const message = messages.value.find(m => m.id === id)
    if (message) {
      message.read = true
      // 更新未读消息数
      unreadCount.value = messages.value.filter(m => !m.read).length
    }
    console.log('查看消息:', id)
  } catch (err) {
    console.error('标记消息已读失败:', err)
    ElMessage.error('标记消息已读失败')
  }
}

const markAllAsRead = async () => {
  try {
    // 从localStorage获取用户ID
    const userId = localStorage.getItem('userId')
    if (!userId) {
      return
    }
    
    // 标记所有消息为已读
    await messageApi.markAllAsRead(userId)
    // 更新本地消息状态
    messages.value.forEach(message => {
      message.read = true
    })
    // 更新未读消息数
    unreadCount.value = 0
    console.log('全部标记为已读')
  } catch (err) {
    console.error('标记所有消息已读失败:', err)
    ElMessage.error('标记所有消息已读失败')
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
  loadMessages()
})
</script>

<style scoped>
.aside {
  background-color: #fff;
  transition: width 0.3s;
  overflow-y: auto;
  overflow-x: hidden;
  border-right: 1px solid #e8e8e8;
}

.aside.is-collapse {
  width: 64px !important;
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
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.breadcrumb {
  font-size: 14px;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

.message-icon {
  position: relative;
  cursor: pointer;
}

.message-icon-inner {
  font-size: 20px;
  color: #666;
  transition: color 0.3s;
}

.message-icon:hover .message-icon-inner {
  color: #1890ff;
}

.message-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 16px;
  border-bottom: 1px solid #e8e8e8;
}

.message-list {
  max-height: 300px;
  overflow-y: auto;
}

.message-item {
  padding: 0;
  margin: 0;
  border-bottom: 1px solid #f0f0f0;
}

.message-item:last-child {
  border-bottom: none;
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

.message-title {
  font-weight: 600;
  margin-bottom: 4px;
  color: #333;
}

.message-text {
  font-size: 14px;
  color: #666;
  margin-bottom: 4px;
  line-height: 1.4;
}

.message-time {
  font-size: 12px;
  color: #999;
}

.message-empty {
  padding: 20px;
  text-align: center;
  color: #999;
}

.user {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
}

.main {
  padding: 24px;
  background-color: #f0f2f5;
  min-height: calc(100vh - 64px);
}

/* 响应式设计 */
@media (max-width: 768px) {
  .aside {
    position: fixed;
    left: 0;
    top: 0;
    z-index: 1000;
    height: 100vh;
  }
  
  .header {
    padding: 0 16px;
  }
  
  .breadcrumb {
    display: none;
  }
  
  .main {
    padding: 16px;
  }
}
</style>