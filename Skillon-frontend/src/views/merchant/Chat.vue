<template>
  <div class="chat-container" ref="chatContainerRef">
    <!-- 左侧会话列表 -->
    <div class="chat-sidebar">
      <div class="sidebar-header">
        <h3>消息</h3>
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
            <img :src="getImageUrl(conversation.avatar || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png')" alt="头像">
            <span v-if="conversation.unreadCount > 0" class="unread-badge">{{ conversation.unreadCount }}</span>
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
          <img :src="getImageUrl(chatUser.avatar || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png')" alt="用户头像" class="user-avatar">
          <div class="user-info">
            <h3 class="user-name">{{ chatUser.username }}</h3>
            <p class="user-status" v-if="onlineStatus">在线</p>
            <p class="user-status" v-else>离线</p>
          </div>
        </div>
        <el-button type="primary" size="small" @click="goBack">返回</el-button>
      </div>
      
      <div class="chat-messages" ref="chatMessages">
        <div v-for="(message, index) in messages" :key="index" class="message-item" :class="{ 'self-message': message.isSelf }">
          <div class="message-content" :class="{ 'self-content': message.isSelf }">
            <p v-if="message.type === 'text'" class="message-text">{{ message.content }}</p>
            <div v-else-if="message.type === 'image'" class="message-image">
              <el-image
                :src="getImageUrl(message.content)"
                :preview-src-list="[getImageUrl(message.content)]"
                fit="cover"
                class="message-img"
              />
            </div>
            <div class="message-footer">
              <span class="message-time">{{ message.time }}</span>
              <span v-if="message.isSelf" class="message-status" :class="{ 'read': message.read }">
                {{ message.read ? '已读' : '未读' }}
              </span>
            </div>
          </div>
        </div>
      </div>
      
      <div class="chat-input">
        <div class="input-tools">
          <el-upload
            class="avatar-uploader"
            :action="''"
            :auto-upload="false"
            :on-change="handleImageUpload"
            :show-file-list="false"
          >
            <el-button size="small" type="primary">
              <el-icon><Camera /></el-icon>
            </el-button>
          </el-upload>
          <button class="tool-btn" type="button" title="表情" @click="toggleEmojiPicker">
            <svg width="20" height="20" viewBox="0 0 1024 1024" fill="#606266" aria-hidden="true">
              <path d="M512 64C264.6 64 64 264.6 64 512s200.6 448 448 448 448-200.6 448-448S759.4 64 512 64zm0 820c-205.4 0-372-166.6-372-372s166.6-372 372-372 372 166.6 372 372-166.6 372-372 372z"></path>
              <path d="M352 384c-44.2 0-80 35.8-80 80s35.8 80 80 80 80-35.8 80-80-35.8-80-80-80zm160 128c0-44.2-35.8-80-80-80s-80 35.8-80 80 35.8 80 80 80 80-35.8 80-80zm160-128c-44.2 0-80 35.8-80 80s35.8 80 80 80 80-35.8 80-80-35.8-80-80-80z"></path>
            </svg>
          </button>
          <div v-if="showEmojiPicker" class="emoji-picker">
            <div class="emoji-picker-header">
              <span class="emoji-picker-title">表情</span>
              <button class="emoji-close-btn" type="button" title="关闭" @click="showEmojiPicker = false">
                <svg width="14" height="14" viewBox="0 0 1024 1024" fill="#909399" aria-hidden="true">
                  <path d="M563.8 512l262.5-312.9c4.4-5.2.7-13.1-6.1-13.1h-79.8c-4.7 0-9.2 2.1-12.3 5.7L511.6 449.8 295.1 191.7c-3-3.6-7.5-5.7-12.3-5.7H203c-6.8 0-10.5 7.9-6.1 13.1L459.4 512 196.9 824.9c-4.4 5.2-.7 13.1 6.1 13.1h79.8c4.7 0 9.2-2.1 12.3-5.7l216.5-258.1 216.5 258.1c3.1 3.6 7.5 5.7 12.3 5.7h79.8c6.8 0 10.5-7.9 6.1-13.1L563.8 512z"></path>
                </svg>
              </button>
            </div>
            <div class="emoji-grid">
              <button
                v-for="(emoji, idx) in emojis"
                :key="idx"
                class="emoji-item"
                type="button"
                @click="insertEmoji(emoji)"
              >{{ emoji }}</button>
            </div>
          </div>
        </div>
        <el-input
          v-model="inputMessage"
          type="textarea"
          placeholder="输入消息..."
          :rows="2"
          @keyup.enter.exact="sendMessage"
        ></el-input>
        <el-button type="primary" @click="sendMessage">发送</el-button>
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
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElIcon } from 'element-plus'
import { Camera } from '@element-plus/icons-vue'
import { userApi } from '../../api/user'
import { chatApi } from '../../api/chat'
import { getImageUrl } from '../../utils/url'

const route = useRoute()
const router = useRouter()
const chatMessages = ref<HTMLElement | null>(null)
const chatContainerRef = ref<HTMLElement | null>(null)
const showEmojiPicker = ref(false)

const emojis = [
  '😊', '😂', '🤣', '❤️', '😍', '🥰', '😘', '😗', '😙', '😚',
  '😋', '😛', '😜', '🤪', '😝', '🤑', '🤗', '🤭', '🤔', '🤐',
  '😀', '😁', '😃', '😄', '😅', '😆', '🤩', '😏', '😒', '😞',
  '😔', '😟', '😕', '🙃', '😣', '😥', '😮', '🤨', '😐', '😑',
  '😶', '😬', '🙄', '😯', '😪', '😫', '😴', '😌', '😲', '😷',
  '🤒', '🤕', '🤢', '🤮', '🤧', '😇', '🥳', '🥺', '🤠', '😎',
  '👍', '👎', '👊', '✊', '🤛', '🤜', '👏', '🙌', '👐', '🤝',
  '💪', '🤳', '✌️', '🤟', '🤘', '👌', '✋', '🤚', '🖐️', '🖖',
  '💖', '💗', '💓', '💞', '💕', '💘', '💝', '💜', '💙', '💚',
  '💛', '🧡', '🖤', '🤍', '🤎', '💔', '❣️', '💟', '✨', '⭐',
  '🌟', '💫', '🔥', '💯', '🎉', '🎊', '🎈', '🎁', '🎀', '🌸'
]

const toggleEmojiPicker = () => {
  showEmojiPicker.value = !showEmojiPicker.value
}

const insertEmoji = (emoji: string) => {
  inputMessage.value += emoji
}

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
}

// 获取会话列表
const getConversations = async (userId: string) => {
  try {
    const response = await chatApi.getConversations(userId) as any
    const conversationList = response.data
    
    if (Array.isArray(conversationList)) {
      // 转换会话格式
      conversations.value = await Promise.all(conversationList.map(async (conv: any) => {
        // 获取对方用户信息
        const otherUserId = conv.userId1 === userId ? conv.userId2 : conv.userId1
        const userResponse = await userApi.getUserById(otherUserId) as any
        const userData = userResponse.data
        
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
          avatar: userData?.avatar || '',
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
        chatUser.value = {
          id: userData.id,
          username: userData.username || '未知用户',
          avatar: userData.avatar || '',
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
      ElMessage.error('标记消息已读失败')
    }
  }
}

// 获取消息列表
const getMessages = async (id: string) => {
  try {
    const response = await chatApi.getMessages(id) as any
    const messageList = response.data
    
    if (Array.isArray(messageList)) {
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
    console.log('上传图片响应:', uploadResponse)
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

// 滚动到底部
const scrollToBottom = () => {
  setTimeout(() => {
    if (chatMessages.value) {
      chatMessages.value.scrollTop = chatMessages.value.scrollHeight
    }
  }, 100)
}

// 返回
const goBack = () => {
  router.push('/merchant/home')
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
  width: 100%;
  height: 100%;
  min-height: 0;
  background-color: #f5f7fa;
}

/* 左侧会话列表 */
.chat-sidebar {
  width: 300px;
  min-height: 0;
  border-right: 1px solid #e4e7ed;
  background-color: #ffffff;
  display: flex;
  flex-direction: column;
}

.sidebar-header {
  padding: 16px;
  border-bottom: 1px solid #e4e7ed;
}

.sidebar-header h3 {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  color: #303133;
}

.conversation-list {
  flex: 1;
  overflow-y: auto;
}

.conversation-item {
  padding: 16px;
  border-bottom: 1px solid #f0f2f5;
  display: flex;
  align-items: center;
  gap: 12px;
  cursor: pointer;
  transition: background-color 0.2s;
}

.conversation-item:hover {
  background-color: #f5f7fa;
}

.conversation-item.active {
  background-color: #ecf5ff;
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

.unread-badge {
  position: absolute;
  top: -4px;
  right: -4px;
  background-color: #f56c6c;
  color: #ffffff;
  font-size: 12px;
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
  color: #909399;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.conversation-time {
  font-size: 11px;
  color: #909399;
}

/* 右侧聊天区 */
.chat-main {
  flex: 1;
  min-width: 0;
  min-height: 0;
  display: flex;
  flex-direction: column;
  background-color: #f5f7fa;
}

.chat-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px;
  background-color: #ffffff;
  border-bottom: 1px solid #e4e7ed;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.chat-user-info {
  display: flex;
  align-items: center;
  gap: 12px;
}

.user-avatar {
  width: 48px;
  height: 48px;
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
  color: #606266;
  margin: 0;
}

.chat-messages {
  flex: 1;
  min-height: 0;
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

.self-message {
  align-self: flex-end;
  justify-content: flex-end;
}

.message-content {
  padding: 10px 14px;
  border-radius: 18px;
  background-color: #ffffff;
  box-shadow: 0 1px 2px rgba(0, 0, 0, 0.1);
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.self-content {
  background-color: #409eff;
  color: #ffffff;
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

.input-tools {
  display: flex;
  align-items: flex-end;
  gap: 8px;
  position: relative;
  flex-shrink: 0;
}

.avatar-uploader {
  display: flex;
  align-items: flex-end;
  width: 36px;
  height: 36px;
}

.avatar-uploader :deep(.el-button) {
  width: 36px;
  height: 36px;
  padding: 0;
  border-radius: 50%;
  display: inline-flex;
  align-items: center;
  justify-content: center;
}

.avatar-uploader :deep(.el-icon) {
  font-size: 18px;
}

.tool-btn {
  width: 36px;
  height: 36px;
  flex-shrink: 0;
  border: 1px solid #dcdfe6;
  border-radius: 50%;
  background: #ffffff;
  color: #606266;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.2s ease;
}

.tool-btn:hover {
  color: #409eff;
  border-color: #b3d8ff;
  background: #ecf5ff;
}

.emoji-picker {
  position: absolute;
  bottom: 52px;
  left: 0;
  width: 300px;
  background: #ffffff;
  border: 1px solid #e4e7ed;
  border-radius: 12px;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
  z-index: 100;
  overflow: hidden;
}

.emoji-picker-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 10px 14px;
  border-bottom: 1px solid #ebeef5;
}

.emoji-picker-title {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
}

.emoji-close-btn {
  width: 24px;
  height: 24px;
  padding: 0;
  border: none;
  border-radius: 50%;
  background: transparent;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
}

.emoji-close-btn:hover {
  background: #f5f7fa;
}

.emoji-grid {
  display: grid;
  grid-template-columns: repeat(8, 1fr);
  gap: 2px;
  padding: 10px;
  max-height: 190px;
  overflow-y: auto;
}

.emoji-item {
  width: 32px;
  height: 32px;
  padding: 0;
  border: none;
  border-radius: 6px;
  background: transparent;
  font-size: 20px;
  line-height: 1;
  cursor: pointer;
  transition: background-color 0.15s ease, transform 0.15s ease;
}

.emoji-item:hover {
  background: #ecf5ff;
  transform: scale(1.12);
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
