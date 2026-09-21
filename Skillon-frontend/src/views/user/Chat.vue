<template>
  <div class="chat-container" ref="chatContainerRef">
    <!-- 左侧会话列表 -->
    <div class="chat-sidebar">
      <div class="sidebar-header">
        <h3>消息</h3>
        <div class="search-box">
          <svg width="16" height="16" viewBox="0 0 1024 1024" fill="#857F79">
            <path d="M909.6 854.5L649.9 594.8C690.2 542.7 714 477.5 714 408c0-172.3-139.7-312-312-312S90 235.7 90 408s139.7 312 312 312c69.5 0 134.7-23.8 186.8-64.1l259.7 259.7c6.6 6.6 15.3 10 24 10s17.4-3.4 24-10c13.3-13.3 13.3-34.7 0-48zM402 660c-139.2 0-252-112.8-252-252s112.8-252 252-252 252 112.8 252 252-112.8 252-252 252z"></path>
          </svg>
          <input type="text" placeholder="搜索会话..." class="search-input" />
        </div>
      </div>
      <div class="conversation-list">
        <div 
          v-for="conversation in conversations" 
          :key="conversation.id" 
          class="conversation-item" 
          :class="{ 'active': conversation.id === conversationId }"
          @click="selectConversation(conversation)"
        >
          <div class="conversation-avatar">
            <img v-if="conversation.avatar" :src="getImageUrl(conversation.avatar)" alt="头像" />
            <span v-else class="avatar-placeholder" :style="{ background: getAvatarColor(conversation.name) }">{{ getAvatarInitial(conversation.name) }}</span>
            <span v-if="conversation.unreadCount > 0" class="unread-badge">{{ conversation.unreadCount }}</span>
            <span v-if="conversation.online" class="online-dot"></span>
          </div>
          <div class="conversation-info">
            <div class="conversation-name">{{ conversation.name }}</div>
            <div class="conversation-preview">{{ conversation.lastMessage }}</div>
          </div>
          <div class="conversation-time">{{ conversation.lastTime }}</div>
        </div>
      </div>
    </div>
    
    <!-- 右侧聊天区 -->
    <div class="chat-main" v-if="conversationId">
      <div class="chat-header">
        <div class="chat-user-info">
          <img v-if="chatUser.avatar" :src="getImageUrl(chatUser.avatar)" alt="用户头像" class="user-avatar" />
          <span v-else class="avatar-placeholder lg" :style="{ background: getAvatarColor(chatUser.username) }">{{ getAvatarInitial(chatUser.username) }}</span>
          <div class="user-info">
            <h3 class="user-name">{{ chatUser.username }}</h3>
            <p class="user-status" :class="{ 'online': onlineStatus }">{{ onlineStatus ? '在线' : '离线' }}</p>
          </div>
        </div>
      </div>
      
      <div class="chat-messages" ref="chatMessages">
        <div class="date-divider" v-if="messages.length > 0">
          <span>今天</span>
        </div>
        <div v-for="(message, index) in messages" :key="index" class="message-item" :class="{ 'self-message': message.isSelf }">
          <!-- 对方消息：头像在左，消息+时间包裹在右 -->
          <template v-if="!message.isSelf">
            <div class="message-avatar-column">
              <img v-if="chatUser.avatar" :src="getImageUrl(chatUser.avatar)" class="message-avatar" />
              <span v-else class="avatar-placeholder sm" :style="{ background: getAvatarColor(chatUser.username) }">{{ getAvatarInitial(chatUser.username) }}</span>
            </div>
            <div class="other-message-body">
              <p v-if="message.type === 'text'" class="message-text">{{ message.content }}</p>
              <div v-else-if="message.type === 'image'" class="message-image">
                <el-image
                  :src="getImageUrl(message.content)"
                  :preview-src-list="[getImageUrl(message.content)]"
                  fit="cover"
                  class="message-img"
                />
              </div>
              <span class="message-time other-time">{{ message.time }}</span>
            </div>
          </template>
          
          <!-- 我的消息：消息内容+时间+已读 包裹在一起，和头像在一行 -->
          <template v-else>
            <div class="self-message-body">
              <div class="message-bubble-wrapper">
                <p v-if="message.type === 'text'" class="message-text self-text">{{ message.content }}</p>
                <div v-else-if="message.type === 'image'" class="message-image">
                  <el-image
                    :src="getImageUrl(message.content)"
                    :preview-src-list="[getImageUrl(message.content)]"
                    fit="cover"
                    class="message-img"
                  />
                </div>
                <div class="message-meta-row">
                  <span class="message-time">{{ message.time }}</span>
                  <span class="message-status" :class="{ 'read': message.read }">
                    {{ message.read ? '已读' : '未读' }}
                  </span>
                </div>
              </div>
              <div class="message-avatar-column">
                <img v-if="currentUserAvatar" :src="getImageUrl(currentUserAvatar)" class="message-avatar" />
                <span v-else class="avatar-placeholder sm" :style="{ background: getAvatarColor(currentUsername) }">{{ getAvatarInitial(currentUsername) }}</span>
              </div>
            </div>
          </template>
        </div>
      </div>
      
      <div class="chat-input">
        <div class="input-tools">
          <input
            type="file"
            ref="imageInput"
            accept="image/*"
            style="display: none"
            @change="onImageSelect"
          />
          <button class="tool-btn" title="图片" @click="triggerImageUpload">
            <svg width="20" height="20" viewBox="0 0 1024 1024" fill="#857F79">
              <path d="M928 128H96c-17.7 0-32 14.3-32 32v704c0 17.7 14.3 32 32 32h832c17.7 0 32-14.3 32-32V160c0-17.7-14.3-32-32-32zm-32 664c0 4.4-3.6 8-8 8H136c-4.4 0-8-3.6-8-8v-80c0-4.4 3.6-8 8-8h120v-64c0-17.7 14.3-32 32-32h160c17.7 0 32 14.3 32 32v64h120v-64c0-17.7 14.3-32 32-32h160c17.7 0 32 14.3 32 32v64h120c4.4 0 8 3.6 8 8v80zM480 400c0 44.2-35.8 80-80 80s-80-35.8-80-80 35.8-80 80-80 80 35.8 80 80zm0 128c-70.7 0-128-57.3-128-128s57.3-128 128-128 128 57.3 128 128-57.3 128-128 128zm416-288H256c-4.4 0-8-3.6-8-8v-64c0-4.4 3.6-8 8-8h640c4.4 0 8 3.6 8 8v64c0 4.4-3.6 8-8 8z"></path>
            </svg>
          </button>
          <button class="tool-btn" title="表情" @click="toggleEmojiPicker">
            <svg width="20" height="20" viewBox="0 0 1024 1024" fill="#857F79">
              <path d="M512 64C264.6 64 64 264.6 64 512s200.6 448 448 448 448-200.6 448-448S759.4 64 512 64zm0 820c-205.4 0-372-166.6-372-372s166.6-372 372-372 372 166.6 372 372-166.6 372-372 372z"></path>
              <path d="M352 384c-44.2 0-80 35.8-80 80s35.8 80 80 80 80-35.8 80-80-35.8-80-80-80zm160 128c0-44.2-35.8-80-80-80s-80 35.8-80 80 35.8 80 80 80 80-35.8 80-80zm160-128c-44.2 0-80 35.8-80 80s35.8 80 80 80 80-35.8 80-80-35.8-80-80-80z"></path>
            </svg>
          </button>
          <!-- 表情选择面板 -->
          <div v-if="showEmojiPicker" class="emoji-picker">
            <div class="emoji-picker-header">
              <span class="emoji-picker-title">表情</span>
              <button class="emoji-close-btn" @click="showEmojiPicker = false">
                <svg width="14" height="14" viewBox="0 0 1024 1024" fill="#9B958F">
                  <path d="M563.8 512l262.5-312.9c4.4-5.2.7-13.1-6.1-13.1h-79.8c-4.7 0-9.2 2.1-12.3 5.7L511.6 449.8 295.1 191.7c-3-3.6-7.5-5.7-12.3-5.7H203c-6.8 0-10.5 7.9-6.1 13.1L459.4 512 196.9 824.9c-4.4 5.2-.7 13.1 6.1 13.1h79.8c4.7 0 9.2-2.1 12.3-5.7l216.5-258.1 216.5 258.1c3 3.6 7.5 5.7 12.3 5.7h79.8c6.8 0 10.5-7.9 6.1-13.1L563.8 512z"></path>
                </svg>
              </button>
            </div>
            <div class="emoji-grid">
              <span
                v-for="(emoji, idx) in emojis"
                :key="idx"
                class="emoji-item"
                @click="insertEmoji(emoji)"
              >{{ emoji }}</span>
            </div>
          </div>
        </div>
        <div class="input-wrapper">
          <input
            v-model="inputMessage"
            type="text"
            placeholder="输入消息..."
            class="message-input"
            @keyup.enter.exact="sendMessage"
          />
        </div>
        <button class="send-btn" @click="sendMessage">
          <svg width="20" height="20" viewBox="0 0 1024 1024" fill="white">
            <path d="M0 512l320-128 192-320 192 320 320 128-320 128-192 320-192-320z" transform="rotate(90 512 512)"></path>
          </svg>
        </button>
      </div>
    </div>
    
    <!-- 空状态 -->
    <div class="chat-empty" v-else>
      <el-empty description="选择一个会话开始聊天" />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { userApi } from '../../api/user'
import { merchantApi } from '../../api/merchant'
import { chatApi } from '../../api/chat'
import { orderApi } from '../../api/order'
import { getImageUrl } from '../../utils/url'

const route = useRoute()
const router = useRouter()
const chatMessages = ref<HTMLElement | null>(null)
const imageInput = ref<HTMLInputElement | null>(null)
const chatContainerRef = ref<HTMLElement | null>(null)
const showEmojiPicker = ref(false)

// 常用表情列表
const emojis = [
  '😊', '😂', '🤣', '❤️', '😍', '🥰', '😘', '😗', '😙', '😚',
  '😋', '😛', '😜', '🤪', '😝', '🤑', '🤗', '🤭', '🤔', '🤐',
  '😀', '😁', '😃', '😄', '😅', '😆', '🤩', '😏', '😒', '😞',
  '😔', '😟', '😕', '🙃', '😣', '😥', '😮', '🤨', '😐', '😑',
  '😶', '😏', '😬', '🙄', '😯', '😪', '😫', '😴', '😌', '😛',
  '😜', '😝', '😒', '😓', '😔', '😕', '🙃', '🤑', '😲', '😷',
  '🤒', '🤕', '🤢', '🤮', '🤧', '😇', '🥳', '🥺', '🤠', '😎',
  '👍', '👎', '👊', '✊', '🤛', '🤜', '👏', '🙌', '👐', '🤝',
  '💪', '🤳', '✌️', '🤟', '🤘', '👌', '✋', '🤚', '🖐️', '🖖',
  '💖', '💗', '💓', '💞', '💕', '💘', '💝', '💜', '💙', '💚',
  '💛', '🧡', '🖤', '🤍', '🤎', '💔', '❣️', '💟', '✨', '⭐',
  '🌟', '💫', '🔥', '💯', '🎉', '🎊', '🎈', '🎁', '🎀', '🌸'
]

// 切换表情面板
const toggleEmojiPicker = () => {
  showEmojiPicker.value = !showEmojiPicker.value
}

// 插入表情
const insertEmoji = (emoji: string) => {
  inputMessage.value += emoji
}

// 点击外部关闭表情面板
const handleClickOutside = (event: MouseEvent) => {
  const target = event.target as HTMLElement
  if (chatContainerRef.value && !chatContainerRef.value.contains(target)) {
    showEmojiPicker.value = false
  }
}

// 聊天用户信息
const chatUser = ref({
  id: '',
  username: '未知用户',
  avatar: '',
  online: false
})

// 在线状态
const onlineStatus = ref(true)

// 消息列表
const messages = ref<any[]>([])

// 输入消息
const inputMessage = ref('')

// 会话ID
const conversationId = ref('')

// 会话列表
const conversations = ref<any[]>([])

const getChatAvatar = async (userId: string, userData: any) => {
  // 商家头像来自 merchant.logo，普通用户头像仍使用 user.avatar
  try {
    const merchantResponse = await merchantApi.getMerchantByUserId(String(userId)) as any
    const merchant = merchantResponse.data?.data || merchantResponse.data || merchantResponse
    if (merchant?.logo) return merchant.logo
  } catch (_error) {
    // 对方不是商家或商家资料暂时不可用时使用用户头像
  }
  return userData?.avatar || ''
}

// 当前用户头像
const currentUserAvatar = ref(localStorage.getItem('avatar') || '')
const currentUsername = ref(localStorage.getItem('username') || localStorage.getItem('nickname') || '我')

// 初始化聊天
const initChat = async () => {
  // 获取当前用户ID
  const currentUserId = localStorage.getItem('userId')
  if (!currentUserId) {
    ElMessage.error('请先登录')
    router.push('/login')
    return
  }
  
  // 获取会话列表
  await getConversations(currentUserId)
  
  // 检查是否有指定的用户ID
  const userId = route.query.userId as string
  if (userId) {
    // 创建或获取会话
    await createOrGetConversation(currentUserId, userId)
  }
  
  // 检查是否有指定的订单ID
  const orderId = route.query.orderId as string
  if (orderId) {
    try {
      // 获取订单信息，包括商家ID
      const orderResponse = await orderApi.getOrderDetail(orderId) as any
      const orderData = orderResponse.data
      
      if (orderData && orderData.merchantId) {
        // 获取商家信息，包括用户ID
        const merchantResponse = await orderApi.getMerchantById(orderData.merchantId.toString()) as any
        const merchantData = merchantResponse.data
        
        if (merchantData && merchantData.userId) {
          // 创建或获取与商家的会话
          await createOrGetConversation(currentUserId, merchantData.userId.toString())
        }
      }
    } catch (err) {
      ElMessage.error('获取订单信息失败')
    }
  }
  
  // 检查是否有指定的商家ID（从服务详情页跳转）
  const merchantId = route.query.merchantId as string
  if (merchantId) {
    try {
      // 获取商家信息，包括用户ID
      const merchantResponse = await orderApi.getMerchantById(merchantId) as any
      const merchantData = merchantResponse.data
      
      if (merchantData && merchantData.userId) {
        // 创建或获取与商家的会话
        await createOrGetConversation(currentUserId, merchantData.userId.toString())
      }
    } catch (err) {
      ElMessage.error('获取商家信息失败')
    }
  }
}

// 获取会话列表
const getConversations = async (userId: string) => {
  try {
    const response = await chatApi.getConversations(userId) as any
    const conversationList = response.data
    
    if (conversationList && Array.isArray(conversationList)) {
      // 转换会话格式
      conversations.value = await Promise.all(conversationList.map(async (conv: any) => {
        // 获取对方用户信息
        const otherUserId = conv.userId1 === userId ? conv.userId2 : conv.userId1
        const userResponse = await userApi.getUserById(otherUserId) as any
        const userData = userResponse.data
        const avatar = await getChatAvatar(String(otherUserId), userData)
        
        // 获取未读消息数量
        const unreadResponse = await chatApi.getUnreadCount(conv.id, userId) as any
        const unreadCount = unreadResponse.data
        
        // 获取最新消息
        const messagesResponse = await chatApi.getMessages(conv.id) as any
        const messageList = messagesResponse.data
        const lastMessage = messageList.length > 0 ? messageList[messageList.length - 1] : null
        
        // 处理最新消息显示
        let lastMessageContent = '暂无消息'
        if (lastMessage) {
          if (lastMessage.type === 2) {
            lastMessageContent = '[图片]'
          } else {
            lastMessageContent = lastMessage.content || '暂无消息'
          }
        }
        
        return {
          id: conv.id,
          userId: otherUserId,
          name: userData?.username || '未知用户',
          avatar,
          lastMessage: lastMessageContent,
          lastTime: lastMessage ? new Date(lastMessage.createTime).toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' }) : '',
          unreadCount: unreadCount
        }
      }))
    }
  } catch (err) {
    ElMessage.error('获取会话列表失败')
  }
}

// 创建或获取会话
const createOrGetConversation = async (currentUserId: string, targetUserId: string) => {
  try {
    // 创建会话
    const response = await chatApi.createConversation(currentUserId, targetUserId) as any
    const conversation = response.data
    
    if (conversation) {
      conversationId.value = conversation.id
      // 获取用户信息
      const userResponse = await userApi.getUserById(targetUserId) as any
      const userData = userResponse.data

      if (userData) {
        const avatar = await getChatAvatar(String(targetUserId), userData)
        chatUser.value = {
          id: userData.id,
          username: userData.username || '未知用户',
          avatar,
          online: true
        }
      }
      
      // 获取消息列表
      await getMessages(conversation.id)
      // 重新获取会话列表
      await getConversations(currentUserId)
    }
  } catch (err) {
    ElMessage.error('创建会话失败')
  }
}

// 选择会话
const selectConversation = async (conversation: any) => {
  conversationId.value = conversation.id
  chatUser.value = {
    id: conversation.userId,
    username: conversation.name,
    avatar: conversation.avatar,
    online: true
  }
  
  // 获取消息列表
  await getMessages(conversation.id)
  
  // 标记消息为已读
  const currentUserId = localStorage.getItem('userId')
  if (currentUserId) {
    try {
      // 遍历消息列表，标记未读消息为已读
      for (const msg of messages.value) {
        if (!msg.isSelf && !msg.read) {
          await chatApi.markAsRead(msg.id)
        }
      }
      // 重新获取会话列表，更新未读消息数
      await getConversations(currentUserId)
    } catch (err) {
      ElMessage.error('标记消息为已读失败')
      return
    }
  }
}

// 获取消息列表
const getMessages = async (id: string) => {
  try {
    const response = await chatApi.getMessages(id) as any
    const messageList = response.data
    
    if (messageList && Array.isArray(messageList)) {
      // 转换消息格式
      const currentUserId = localStorage.getItem('userId')
      messages.value = messageList.map((msg: any) => {
        return {
          id: msg.id,
          type: msg.type === 2 ? 'image' : 'text', // 1=文本，2=图片
          content: msg.content,
          time: new Date(msg.createTime).toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' }),
          isSelf: msg.senderId === currentUserId,
          read: msg.status === 1 // 1 表示已读
        }
      })
      scrollToBottom()
    }
  } catch (err) {
    ElMessage.error('获取消息失败')
  }
}

// 发送消息
const sendMessage = async () => {
  if (!inputMessage.value.trim() || !conversationId.value) {
    return
  }
  
  try {
    const currentUserId = localStorage.getItem('userId')
    if (!currentUserId) {
      ElMessage.error('请先登录')
      return
    }
    
    // 构建消息对象
    const message = {
      conversationId: conversationId.value,
      senderId: currentUserId,
      receiverId: chatUser.value.id,
      content: inputMessage.value,
      type: 1, // 1=文本，2=图片
      status: 0 // 发送中
    }
    
    // 发送消息
    const response = await chatApi.sendMessage(message) as any
    const result = response.data
    
    if (result) {
      // 添加消息到列表
      messages.value.push({
        id: Date.now(),
        type: 'text',
        content: inputMessage.value,
        time: new Date().toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' }),
        isSelf: true,
        read: false
      })
      
      // 清空输入框
      inputMessage.value = ''
      
      // 滚动到底部
      scrollToBottom()
      
      // 更新会话列表
      await getConversations(currentUserId)
    }
  } catch (err) {
    ElMessage.error('发送消息失败')
  }
}

// 处理图片上传
const handleImageUpload = async (file: any) => {
  if (!conversationId.value) {
    ElMessage.error('请先选择一个会话')
    return
  }
  
  try {
    // 上传图片
    const uploadResponse = await chatApi.uploadImage(file.raw) as any
    const imageUrl = uploadResponse.data
    
    if (!imageUrl) {
      ElMessage.error('图片上传失败')
      return
    }
    
    const currentUserId = localStorage.getItem('userId')
    if (!currentUserId) {
      ElMessage.error('请先登录')
      return
    }
    
    // 构建消息对象
    const message = {
      conversationId: conversationId.value,
      senderId: currentUserId,
      receiverId: chatUser.value.id,
      content: imageUrl,
      type: 2, // 1=文本，2=图片
      status: 0 // 发送中
    }
    
    // 发送消息
    const response = await chatApi.sendMessage(message) as any
    const result = response.data
    
    if (result) {
      // 添加消息到列表
      messages.value.push({
        id: Date.now(),
        type: 'image',
        content: imageUrl,
        time: new Date().toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' }),
        isSelf: true,
        read: false
      })
      
      // 滚动到底部
      scrollToBottom()
      
      // 更新会话列表
      await getConversations(currentUserId)
    }
  } catch (err) {
    ElMessage.error('发送图片失败')
  }
}

// 触发图片上传
const triggerImageUpload = () => {
  imageInput.value?.click()
}

// 选择图片后上传
const onImageSelect = async (event: Event) => {
  const target = event.target as HTMLInputElement
  const file = target.files?.[0]
  if (file) {
    await handleImageUpload({ raw: file })
    // 清空 input 以便可以再次选择同一文件
    target.value = ''
  }
}

// 滚动到底部
const scrollToBottom = () => {
  setTimeout(() => {
    if (chatMessages.value) {
      chatMessages.value.scrollTop = chatMessages.value.scrollHeight
    }
  }, 100)
}

// 返回
// 获取头像首字母
const getAvatarInitial = (name: string) => {
  return (name || '?').charAt(0).toUpperCase()
}

// 根据名字生成头像背景色
const getAvatarColor = (name: string) => {
  const colors = ['#D4A373', '#E29578', '#83C5BE', '#6C9BCF', '#A8A3D9', '#F2B5D4', '#B8B08D', '#C4A882']
  let hash = 0
  const str = name || '?'
  for (let i = 0; i < str.length; i++) {
    hash = str.charCodeAt(i) + ((hash << 5) - hash)
  }
  return colors[Math.abs(hash) % colors.length]
}

// 初始化
onMounted(() => {
  initChat()
  scrollToBottom()
  document.addEventListener('mousedown', handleClickOutside)
})

onUnmounted(() => {
  document.removeEventListener('mousedown', handleClickOutside)
})
</script>

<style scoped>
.chat-container {
  display: flex;
  height: calc(100vh - 80px);
  max-width: 1200px;
  margin: 70px auto 10px;
  background: linear-gradient(145deg, #F5F1EB, #EBE5DF);
  border-radius: 24px;
  box-shadow: 12px 12px 24px rgba(180, 174, 168, 0.3), -8px -8px 16px rgba(255, 255, 255, 0.8);
  overflow: hidden;
}

/* 左侧会话列表 */
.chat-sidebar {
  width: 320px;
  border-right: 1px solid #D4CFC9;
  background: linear-gradient(180deg, #F5F1EB 0%, #EBE5DF 100%);
  display: flex;
  flex-direction: column;
}

.sidebar-header {
  padding: 20px 16px;
}

.sidebar-header h3 {
  display: none;
}

.search-box {
  display: flex;
  align-items: center;
  background: #EBE5DF;
  border-radius: 24px;
  padding: 12px 16px;
  box-shadow: inset 3px 3px 6px rgba(205, 199, 192, 0.6), inset -2px -2px 4px rgba(255, 255, 255, 0.9);
}

.search-input {
  flex: 1;
  border: none;
  background: transparent;
  outline: none;
  font-size: 14px;
  color: #666;
  margin-left: 8px;
}

.search-input::placeholder {
  color: #9B958F;
}

.conversation-list {
  flex: 1;
  overflow-y: auto;
}

.conversation-item {
  padding: 14px 16px;
  display: flex;
  align-items: center;
  gap: 12px;
  cursor: pointer;
  transition: all 0.2s ease;
}

.conversation-item:hover {
  background: rgba(255, 255, 255, 0.6);
}

.conversation-item.active {
  background: #fff;
  border-left: 3px solid #D4A373;
}

.conversation-avatar {
  position: relative;
}

.conversation-avatar img {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  object-fit: cover;
}

/* 头像占位符 */
.avatar-placeholder {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 48px;
  height: 48px;
  border-radius: 50%;
  color: #fff;
  font-weight: 600;
  font-size: 18px;
  user-select: none;
  flex-shrink: 0;
}

.avatar-placeholder.lg {
  width: 52px;
  height: 52px;
  font-size: 20px;
}

.avatar-placeholder.sm {
  width: 40px;
  height: 40px;
  font-size: 15px;
}

.online-dot {
  position: absolute;
  bottom: 2px;
  right: 2px;
  width: 12px;
  height: 12px;
  border-radius: 50%;
  background: #67C23A;
  border: 2px solid #fff;
}

.unread-badge {
  position: absolute;
  top: -4px;
  right: -4px;
  background-color: #E57373;
  color: #ffffff;
  font-size: 11px;
  font-weight: 600;
  width: 20px;
  height: 20px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.conversation-info {
  flex: 1;
  min-width: 0;
}

.conversation-name {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 4px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.conversation-preview {
  font-size: 12px;
  color: #9B958F;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.conversation-time {
  font-size: 11px;
  color: #B8B2AC;
}

/* 右侧聊天区 */
.chat-main {
  flex: 1;
  display: flex;
  flex-direction: column;
  background-color: #F5F1EB;
}

.chat-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 24px;
  background: #F5F1EB;
  border-bottom: 1px solid #E0DAD2;
}

.chat-user-info {
  display: flex;
  align-items: center;
  gap: 14px;
}

.user-avatar {
  width: 52px;
  height: 52px;
  border-radius: 50%;
  object-fit: cover;
}

.user-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.user-name {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin: 0;
}

.user-status {
  font-size: 12px;
  color: #67C23A;
  margin: 0;
}

.user-status.online {
  color: #67C23A;
}


/* 聊天消息区域 */
.chat-messages {
  flex: 1;
  padding: 24px;
  overflow-y: auto;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.date-divider {
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 12px 0;
}

.date-divider span {
  padding: 8px 20px;
  background: #E6E0DA;
  border-radius: 24px;
  font-size: 12px;
  color: #9B958F;
}

.message-item {
  display: flex;
  gap: 12px;
  background: transparent;
  border: none;
}

.message-avatar-column {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
  flex-shrink: 0;
}

.message-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  object-fit: cover;
}

.message-content {
  display: contents;
}

.message-text {
  margin: 0;
  padding: 14px 20px;
  background: #EBE5DF;
  border-radius: 24px;
  font-size: 14px;
  color: #3D3D3D;
  line-height: 1.6;
  border: none;
  box-shadow: none;
}

.self-content .message-text {
  background: linear-gradient(145deg, #DDAC7D, #D4A373);
  color: #FFFFFF;
  border-radius: 24px;
}

.message-image {
  max-width: 220px;
  border-radius: 16px;
  overflow: hidden;
  margin-top: 8px;
}

.message-img {
  width: 100%;
  height: auto;
}

.message-footer {
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 0 8px;
}

.message-time {
  font-size: 12px;
  color: #B8B2AC;
}

.message-status {
  font-size: 11px;
  color: #B8B2AC;
}

.message-status.read {
  color: #67C23A;
}

/* 输入区域 */
.chat-input {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 24px;
  background: #F5F1EB;
  border-top: 1px solid #E0DAD2;
  position: relative;
}

.input-tools {
  display: flex;
  gap: 8px;
  position: relative;
}

.tool-btn {
  width: 40px;
  height: 40px;
  border: none;
  border-radius: 50%;
  background: #EBE5DF;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.2s ease;
  box-shadow: inset 2px 2px 4px rgba(205, 199, 192, 0.5), inset -1px -1px 2px rgba(255, 255, 255, 0.8);
}

.tool-btn:hover {
  background: #E0DAD2;
}

/* 表情选择面板 */
.emoji-picker {
  position: absolute;
  bottom: 80px;
  left: 12px;
  width: 320px;
  background: linear-gradient(145deg, #F5F1EB, #EBE5DF);
  border-radius: 16px;
  box-shadow: 8px 8px 16px rgba(180, 174, 168, 0.4), -4px -4px 8px rgba(255, 255, 255, 0.8);
  border: 1px solid #E0DAD2;
  z-index: 100;
  overflow: hidden;
}

.emoji-picker-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  border-bottom: 1px solid #E0DAD2;
}

.emoji-picker-title {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
}

.emoji-close-btn {
  width: 24px;
  height: 24px;
  border: none;
  border-radius: 50%;
  background: transparent;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.2s ease;
}

.emoji-close-btn:hover {
  background: rgba(0, 0, 0, 0.05);
}

.emoji-grid {
  display: grid;
  grid-template-columns: repeat(8, 1fr);
  gap: 2px;
  padding: 12px;
  max-height: 200px;
  overflow-y: auto;
}

.emoji-item {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 36px;
  height: 36px;
  font-size: 22px;
  cursor: pointer;
  border-radius: 8px;
  transition: all 0.15s ease;
}

.emoji-item:hover {
  background: rgba(212, 163, 115, 0.2);
  transform: scale(1.15);
}

.input-wrapper {
  flex: 1;
  background: #EBE5DF;
  border-radius: 24px;
  padding: 0 24px;
  box-shadow: inset 2px 2px 6px rgba(205, 199, 192, 0.5), inset -2px -2px 4px rgba(255, 255, 255, 0.8);
}

.message-input {
  width: 100%;
  height: 44px;
  border: none;
  background: transparent;
  outline: none;
  font-size: 14px;
  color: #303133;
}

.message-input::placeholder {
  color: #9B958F;
}

.send-btn {
  width: 44px;
  height: 44px;
  border: none;
  border-radius: 50%;
  background: linear-gradient(145deg, #D4A373, #C9956A);
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.2s ease;
  box-shadow: 4px 4px 8px rgba(212, 163, 115, 0.3), -2px -2px 4px rgba(255, 255, 255, 0.5);
}

.send-btn:hover {
  transform: translateY(-1px);
  box-shadow: 5px 5px 10px rgba(212, 163, 115, 0.4), -3px -3px 6px rgba(255, 255, 255, 0.6);
}

.send-btn:active {
  transform: translateY(1px);
  box-shadow: 2px 2px 4px rgba(212, 163, 115, 0.2);
}

/* 空状态 */
.chat-empty {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #F5F1EB;
}

.user-status {
  font-size: 12px;
  color: #606266;
  margin: 0;
}

.chat-messages {
  flex: 1;
  padding: 20px;
  overflow-y: auto;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.message-item {
  display: flex;
  max-width: 70%;
  animation: messageSlide 0.3s ease-out;
}

@keyframes messageSlide {
  from {
    opacity: 0;
    transform: translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.message-item.self-message {
  align-self: flex-end;
}

.other-message-body {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 4px;
}

.other-message-body .other-time {
  font-size: 11px;
  color: #B8B2AC;
  margin-left: 4px;
}

.self-message-body {
  display: flex;
  flex-direction: row;
  align-items: flex-start;
  gap: 8px;
}

.message-bubble-wrapper {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
}

.message-bubble-wrapper .self-text {
  background: linear-gradient(145deg, #DDAC7D, #D4A373);
  color: #FFFFFF;
}

.message-meta-row {
  display: flex;
  flex-direction: row;
  align-items: center;
  gap: 6px;
  margin-top: 4px;
}

.message-meta-row .message-time {
  font-size: 11px;
  color: #B8B2AC;
}

.message-meta-row .message-status {
  font-size: 11px;
  color: #B8B2AC;
}

.message-meta-row .message-status.read {
  color: #67C23A;
}

.message-content {
  display: contents;
}

.self-content {
  /* 背景色由 .message-text 控制 */
}

.message-text {
  margin: 0;
  font-size: 14px;
  line-height: 1.4;
}

.self-content .message-text {
  color: #ffffff;
}

.message-image {
  max-width: 200px;
}

.message-img {
  width: 100%;
  height: auto;
  border-radius: 8px;
  cursor: pointer;
}

.message-footer {
  display: flex;
  align-items: center;
  gap: 8px;
  justify-content: flex-end;
}

.message-time {
  margin: 0;
  font-size: 11px;
  color: #909399;
}

.self-content .message-time {
  color: rgba(255, 255, 255, 0.7);
}

.message-status {
  font-size: 11px;
  color: #909399;
}

.self-content .message-status {
  color: rgba(255, 255, 255, 0.7);
}

.message-status.read {
  color: #67c23a;
}

.self-content .message-status.read {
  color: #b3e68c;
}

.chat-input {
  padding: 16px;
  background-color: #ffffff;
  border-top: 1px solid #e4e7ed;
  display: flex;
  gap: 12px;
  align-items: flex-end;
}

.chat-input .el-upload {
  align-self: flex-end;
}

.chat-input .el-input {
  flex: 1;
}

.chat-input .el-button {
  align-self: flex-end;
}

/* 空状态 */
.chat-empty {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #f5f7fa;
}
</style>
