<template>
  <div class="ai-chat-container">
    <div
      class="ai-chat-button"
      @click="toggleChat"
    >
      <el-icon :size="30"><ChatDotRound /></el-icon>
      <span>AI客服</span>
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
              <el-icon :size="24" v-if="msg.role === 'assistant'"><Service /></el-icon>
              <el-icon :size="24" v-else><User /></el-icon>
            </div>
            <div class="message-bubble">
              <p>{{ msg.content }}</p>
            </div>
          </div>
          <div v-if="isLoading" class="message assistant">
            <div class="message-avatar">
              <el-icon :size="24"><Service /></el-icon>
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
import { ref, onMounted, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import { ChatDotRound, Service, User } from '@element-plus/icons-vue'
import { useUserStore } from '../stores/user'
import { aiApi, type AIChatMessageVO } from '../api/ai'

const userStore = useUserStore()

const isChatOpen = ref(false)
const isLoading = ref(false)
const sessionId = ref<number | null>(null)
const userId = ref<number | null>(null)
const messageInput = ref('')
const messages = ref<AIChatMessageVO[]>([])
const chatMessagesRef = ref<HTMLElement | null>(null)

const quickQuestions = [
  '如何发布技能？',
  '如何申请技能交换？',
  '如何修改个人信息？',
  'AI智能匹配功能是什么？'
]

const STORAGE_KEY = 'ai_chat_session_id'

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
})

const loadSession = async () => {
  isLoading.value = true
  try {
    if (userStore.user) {
      userId.value = userStore.user.id
    }
    
    const savedSessionId = localStorage.getItem(STORAGE_KEY)
    const currentSessionId = savedSessionId ? parseInt(savedSessionId) : undefined

    const response: any = await aiApi.createOrGetSession({
      sessionId: currentSessionId,
      userId: userId.value
    })

    if (response.code === 200 && response.data) {
      sessionId.value = response.data.sessionId
      messages.value = response.data.messages
      localStorage.setItem(STORAGE_KEY, response.data.sessionId.toString())
    }
  } catch (error) {
    console.error('Failed to load session:', error)
    ElMessage.error('加载会话失败')
  } finally {
    isLoading.value = false
  }
}

const toggleChat = () => {
  isChatOpen.value = !isChatOpen.value
  if (isChatOpen.value && messages.value.length === 0) {
    loadSession()
  }
}

const handleSend = async () => {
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
      userId: userId.value,
      message: content
    })

    if (response.code === 200 && response.data) {
      sessionId.value = response.data.sessionId
      messages.value = response.data.messages
      localStorage.setItem(STORAGE_KEY, sessionId.value.toString())
      scrollToBottom()
    } else {
      ElMessage.error(response.message || '发送失败')
    }
  } catch (error) {
    console.error('Failed to send message:', error)
    ElMessage.error('发送失败，请稍后重试')
  } finally {
    isLoading.value = false
  }
}
</script>

<style scoped>
.ai-chat-container {
  position: fixed;
  bottom: 80px;
  right: 30px;
  z-index: 2000;
}

.ai-chat-button {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
  background: linear-gradient(135deg, #409eff, #66b1ff);
  color: white;
  padding: 16px 20px;
  border-radius: 16px;
  cursor: pointer;
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.4);
  transition: all 0.3s ease;
}

.ai-chat-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 16px rgba(64, 158, 255, 0.5);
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
}

.message.user .message-avatar {
  background: #409eff;
  color: white;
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

:deep(.el-drawer__body) {
  padding: 0;
  height: 100%;
}
</style>
