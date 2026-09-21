<template>
  <div>
    <div
      class="ai-chat-container"
      :style="containerStyle"
      @mousedown="startDrag"
    >
      <div
        class="ai-chat-button"
        @click="handleClick"
      >
        <img src="../assets/芽芽.png" class="ai-chat-icon" />
        <span class="ai-chat-label">安之</span>
      </div>
    </div>

    <el-drawer
      :model-value="isChatOpen"
      title="AI客服"
      direction="rtl"
      size="420px"
      @close="isChatOpen = false"
    >
      <div class="chat-content">
        <div
          ref="chatMessagesRef"
          class="chat-messages"
        >
          <div
            v-for="(msg, index) in messages"
            :key="index"
            :class="['message', msg.role]"
          >
            <div class="message-avatar">
              <img v-if="msg.role === 'assistant'" src="/images/ai-avatar.png" alt="AI客服头像" class="message-avatar-image" />
              <img v-else-if="currentUserAvatar" :src="getImageUrl(currentUserAvatar)" alt="我的头像" class="message-avatar-image" />
              <el-icon :size="24" v-else><User /></el-icon>
            </div>
            <div class="message-bubble">
              <p>{{ msg.content }}</p>
            </div>
          </div>
          <div v-if="isLoading" class="message assistant">
            <div class="message-avatar">
              <img src="/images/ai-avatar.png" alt="AI客服头像" class="message-avatar-image" />
            </div>
            <div class="message-bubble">
              <p class="typing-dots">
                <span></span>
                <span></span>
                <span></span>
              </p>
            </div>
          </div>
        </div>

        <div class="quick-questions">
          <el-tag
            type="info"
            v-for="q in quickQuestions"
            :key="q"
            @click="sendQuickQuestion(q)"
          >
            {{ q }}
          </el-tag>
        </div>

        <div class="chat-input-area">
          <el-input
            v-model="messageInput"
            type="textarea"
            :rows="2"
            placeholder="请输入你的问题..."
            @keyup.enter.ctrl="handleSend"
          />
          <el-button
            type="primary"
            @click="handleSend"
            :loading="isLoading"
          >
            发送
          </el-button>
        </div>
      </div>
    </el-drawer>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted, nextTick, computed, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { User } from '@element-plus/icons-vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import { userApi } from '../api/user'
import { aiApi, type AIChatMessageVO } from '../api/ai'
import { getImageUrl } from '../utils/url'

const userStore = useUserStore()
const router = useRouter()
const route = useRoute()

const isChatOpen = ref(false)
const isLoading = ref(false)
const sessionId = ref<string | null>(null)
const userId = ref<string | number | null>(null)
const messageInput = ref('')
const messages = ref<AIChatMessageVO[]>([])
const chatMessagesRef = ref<HTMLElement | null>(null)
const currentUserAvatar = ref(localStorage.getItem('avatar') || '')

const loadCurrentUserAvatar = async () => {
  const currentUserId = userStore.user?.id || localStorage.getItem('userId')
  if (!currentUserId) return

  try {
    const response = await userApi.getUserById(String(currentUserId)) as any
    const userData = response.data?.data || response.data || response
    if (userData) {
      currentUserAvatar.value = userData.avatar || ''
      localStorage.setItem('avatar', currentUserAvatar.value)
    }
  } catch (_error) {
    // 资料读取失败时保留缓存头像或默认图标
  }
}

const handleUserProfileUpdated = (event: Event) => {
  const detail = (event as CustomEvent<{ avatar?: string }>).detail
  if (detail?.avatar !== undefined) {
    currentUserAvatar.value = detail.avatar
  }
}

// 拖拽相关
const position = ref({ x: window.innerWidth - 150, y: window.innerHeight - 280 })
const isDragging = ref(false)
const dragOffset = ref({ x: 0, y: 0 })
const hasDragged = ref(false)
const dragThreshold = 5 // 拖拽阈值，超过这个距离才算拖拽

const containerStyle = computed(() => ({
  left: `${position.value.x}px`,
  top: `${position.value.y}px`,
  transform: 'translate(0, 0)'
}))



const startDrag = (e: MouseEvent) => {
  e.preventDefault()
  isDragging.value = true
  hasDragged.value = false
  dragOffset.value = {
    x: e.clientX - position.value.x,
    y: e.clientY - position.value.y
  }
  document.addEventListener('mousemove', onDrag, { passive: true })
  document.addEventListener('mouseup', stopDrag, { once: true })
}

const onDrag = (e: MouseEvent) => {
  if (!isDragging.value) return
  
  const newX = e.clientX - dragOffset.value.x
  const newY = e.clientY - dragOffset.value.y
  
  // 检查是否超过拖拽阈值
  const deltaX = Math.abs(newX - position.value.x)
  const deltaY = Math.abs(newY - position.value.y)
  if (deltaX > dragThreshold || deltaY > dragThreshold) {
    hasDragged.value = true
  }
  
  // 限制在窗口内
  position.value = {
    x: Math.max(0, Math.min(window.innerWidth - 120, newX)),
    y: Math.max(0, Math.min(window.innerHeight - 150, newY))
  }
}

const stopDrag = () => {
  if (isDragging.value) {
    isDragging.value = false
    document.removeEventListener('mousemove', onDrag)
    document.removeEventListener('mouseup', stopDrag)
  }
}

const handleClick = () => {
  if (!hasDragged.value) {
    toggleChat()
  }
}

const quickQuestions = [
  '如何发布技能？',
  '如何申请技能交换？',
  '如何修改个人信息？',
  'AI智能匹配功能是什么？'
]

const STORAGE_KEY = 'ai_chat_session_id'
const isAuthenticated = computed(() => Boolean(userStore.isLoggedIn || localStorage.getItem('token')))
const currentUserId = computed(() => userId.value ?? userStore.user?.id ?? localStorage.getItem('userId'))
const sessionStorageKey = computed(() => {
  return currentUserId.value ? `${STORAGE_KEY}_${String(currentUserId.value)}` : ''
})

const promptLogin = async () => {
  try {
    await ElMessageBox.confirm(
      '该功能需要登录后使用，登录后即可继续使用 AI 客服。',
      '请先登录',
      {
        confirmButtonText: '去登录',
        cancelButtonText: '暂不登录',
        type: 'info',
        customClass: 'skillon-login-dialog'
      }
    )
    await router.push({
      path: '/login',
      query: { redirect: route.fullPath }
    })
  } catch {
    // 用户取消登录时不再弹出额外错误提示
  }
}

const scrollToBottom = () => {
  nextTick(() => {
    if (chatMessagesRef.value) {
      chatMessagesRef.value.scrollTop = chatMessagesRef.value.scrollHeight
    }
  })
}

onMounted(() => {
  if (userStore.user) {
    userId.value = userStore.user.id
  }
  void loadCurrentUserAvatar()
  window.addEventListener('user-profile-updated', handleUserProfileUpdated)
})

onUnmounted(() => {
  document.removeEventListener('mousemove', onDrag)
  document.removeEventListener('mouseup', stopDrag)
  window.removeEventListener('user-profile-updated', handleUserProfileUpdated)
})

watch(() => userStore.user?.avatar, (avatar) => {
  if (avatar !== undefined) currentUserAvatar.value = avatar || ''
})

const loadSession = async () => {
  if (!isAuthenticated.value) {
    return
  }

  isLoading.value = true
  try {
    if (currentUserId.value) {
      userId.value = currentUserId.value
    }

    if (!sessionStorageKey.value) {
      await promptLogin()
      return
    }

    const savedSessionId = localStorage.getItem(sessionStorageKey.value)
    const currentSessionId = savedSessionId || undefined

    const response: any = await aiApi.createOrGetSession({
      sessionId: currentSessionId,
      userId: userId.value ?? undefined
    })

    if (response.code === 200 && response.data) {
      sessionId.value = response.data.sessionId
      messages.value = response.data.messages
      localStorage.setItem(sessionStorageKey.value, response.data.sessionId.toString())
    }
  } catch (error) {
    console.error('Failed to load session:', error)
    messages.value = []
    ElMessage.warning('AI 客服暂时无法连接，请稍后重试')
  } finally {
    isLoading.value = false
  }
}

const toggleChat = () => {
  if (!isAuthenticated.value) {
    void promptLogin()
    return
  }

  isChatOpen.value = !isChatOpen.value
  if (isChatOpen.value && messages.value.length === 0) {
    loadSession()
  }
}

const handleSend = async () => {
  if (!isAuthenticated.value) {
    await promptLogin()
    return
  }

  if (!messageInput.value.trim()) {
    return
  }
  if (!sessionId.value) {
    ElMessage.error('会话未初始化，请稍后重试')
    return
  }

  const content = messageInput.value
  messageInput.value = ''

  await sendMessage(content)
}

const sendQuickQuestion = async (question: string) => {
  if (!isAuthenticated.value) {
    await promptLogin()
    return
  }

  if (!sessionId.value) {
    ElMessage.error('会话未初始化，请稍后重试')
    return
  }
  await sendMessage(question)
}

const sendMessage = async (content: string) => {
  isLoading.value = true
  try {
    const response: any = await aiApi.sendMessage({
      sessionId: sessionId.value!,
      userId: userId.value ?? undefined,
      message: content
    })

    if (response.code === 200 && response.data) {
      sessionId.value = response.data.sessionId
      messages.value = response.data.messages
      if (sessionId.value) {
        if (sessionStorageKey.value) {
          localStorage.setItem(sessionStorageKey.value, sessionId.value.toString())
        }
      }
      scrollToBottom()
    } else {
      ElMessage.error(response.message || '发送失败')
    }
  } catch (error) {
    console.error('Failed to send message:', error)
    ElMessage.warning('消息暂时发送失败，请稍后重试')
  } finally {
    isLoading.value = false
  }
}
</script>

<style scoped>
.ai-chat-container {
  position: fixed;
  z-index: 2000;
  user-select: none;
}

.ai-chat-button {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.3s ease;
  gap: 4px;
}

.ai-chat-button:hover {
  transform: scale(1.05);
}

.ai-chat-label {
  font-size: 20px;
  color: #D4A373;
  font-weight: 400;
  font-family: 'STXingkai', 'Xingkai SC', 'KaiTi', 'STKaiti', cursive;
}

.ai-chat-icon {
  width: 125px;
  height: auto;
  object-fit: contain;
  filter: drop-shadow(0 4px 12px rgba(0, 0, 0, 0.15));
}

.chat-content {
  height: 100%;
  display: flex;
  flex-direction: column;
}

.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 16px;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.message {
  display: flex;
  gap: 12px;
  max-width: 80%;
}

.message.user {
  flex-direction: row-reverse;
  margin-left: auto;
}

.message-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: #f0f2f5;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #909399;
  flex-shrink: 0;
  border: 2px solid #ffffff;
  box-sizing: border-box;
}

.message-avatar-image {
  width: 100%;
  height: 100%;
  border-radius: 50%;
  object-fit: cover;
}

.message.user .message-avatar {
  background: #409eff;
  color: white;
}

.message.user .message-avatar:has(.message-avatar-image) {
  background: #ffffff;
}

.message-bubble {
  padding: 12px 16px;
  border-radius: 12px;
  background: #f5f7fa;
  line-height: 1.6;
}

.message.user .message-bubble {
  background: #409eff;
  color: white;
}

.message-bubble p {
  margin: 0;
}

.typing-dots {
  display: flex;
  gap: 4px;
  padding: 8px 0;
}

.typing-dots span {
  width: 8px;
  height: 8px;
  background: #909399;
  border-radius: 50%;
  animation: typing 1.4s infinite ease-in-out both;
}

.typing-dots span:nth-child(1) {
  animation-delay: -0.32s;
}

.typing-dots span:nth-child(2) {
  animation-delay: -0.16s;
}

@keyframes typing {
  0%, 80%, 100% {
    transform: scale(0.8);
    opacity: 0.5;
  }
  40% {
    transform: scale(1);
    opacity: 1;
  }
}

.quick-questions {
  padding: 0 16px 12px;
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.quick-questions .el-tag {
  cursor: pointer;
  transition: all 0.2s;
}

.quick-questions .el-tag:hover {
  background: #409eff;
  border-color: #409eff;
  color: white;
}

.chat-input-area {
  padding: 16px;
  border-top: 1px solid #ebeef5;
  display: flex;
  gap: 12px;
}

.chat-input-area .el-textarea {
  flex: 1;
}

.chat-input-area :deep(.el-textarea__inner) {
  background: #EBE5DF !important;
  box-shadow: inset 3px 3px 6px #d1ccc5, inset -2px -2px 4px #ffffff !important;
  border: none !important;
  border-radius: 12px !important;
  color: #4A4238 !important;
  padding: 12px 16px !important;
}

.chat-input-area :deep(.el-textarea__inner::placeholder) {
  color: #a69b8d !important;
}

.chat-input-area :deep(.el-textarea__inner:focus) {
  box-shadow: inset 3px 3px 6px #d1ccc5, inset -2px -2px 4px #ffffff !important;
}

:deep(.el-drawer__body) {
  padding: 0;
  height: 100%;
}
</style>
