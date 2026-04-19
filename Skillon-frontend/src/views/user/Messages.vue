<template>
  <div class="messages-page">
    <div class="page-header">
      <h2>消息中心</h2>
    </div>

    <!-- 筛选栏 -->
    <div class="filter-bar">
      <el-radio-group v-model="messageType" @change="handleTypeChange">
        <el-radio-button :label="0">全部消息</el-radio-button>
        <el-radio-button :label="1">系统通知</el-radio-button>
        <el-radio-button :label="2">订单消息</el-radio-button>
        <el-radio-button :label="3">技能交换</el-radio-button>
      </el-radio-group>
      <el-button type="primary" link @click="markAllAsRead" :disabled="unreadCount === 0">
        全部标为已读
      </el-button>
    </div>

    <!-- 消息列表 -->
    <div class="message-list" v-loading="loading">
      <div v-if="messages.length === 0 && !loading" class="empty-state">
        <el-empty description="暂无消息" />
      </div>

      <div
        v-for="message in messages"
        :key="message.id"
        class="message-card"
        :class="{ unread: message.status === 0 }"
      >
        <div class="message-card-header">
          <div class="message-info">
            <el-tag :type="getMessageTagType(message.type)" size="small">
              {{ message.typeName }}
            </el-tag>
            <span class="message-time">{{ formatTime(message.createTime) }}</span>
          </div>
          <div class="message-actions">
            <el-button
              v-if="message.status === 0"
              type="primary"
              link
              size="small"
              @click.stop="handleMarkAsRead(message)"
            >
              标记已读
            </el-button>
            <el-button
              type="danger"
              link
              size="small"
              @click.stop="handleDelete(message)"
            >
              删除
            </el-button>
          </div>
        </div>

        <div class="message-card-body" @click="handleMessageClick(message)">
          <div class="message-sender" v-if="message.senderName">
            <el-avatar :size="32" :src="message.senderAvatar" />
            <span class="sender-name">{{ message.senderName }}</span>
          </div>
          <div class="message-content">{{ message.content }}</div>
        </div>
      </div>
    </div>

    <!-- 分页 -->
    <div class="pagination-container" v-if="total > 0">
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :total="total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
    </div>

    <!-- 消息详情对话框 -->
    <el-dialog v-model="detailDialogVisible" title="消息详情" width="500px">
      <div class="message-detail" v-if="currentMessage">
        <div class="detail-header">
          <el-tag :type="getMessageTagType(currentMessage.type)" size="small">
            {{ currentMessage.typeName }}
          </el-tag>
          <span class="detail-time">{{ currentMessage.createTime }}</span>
        </div>
        <div class="detail-sender" v-if="currentMessage.senderName">
          <el-avatar :size="40" :src="currentMessage.senderAvatar" />
          <span>{{ currentMessage.senderName }}</span>
        </div>
        <div class="detail-content">{{ currentMessage.content }}</div>
      </div>
      <template #footer>
        <el-button @click="detailDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useUserStore } from '../../stores/user'
import { messageApi, type Message } from '../../api/message'
import { ElMessage, ElMessageBox } from 'element-plus'

const userStore = useUserStore()

const loading = ref(false)
const messages = ref<Message[]>([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const messageType = ref(0)
const unreadCount = ref(0)
const detailDialogVisible = ref(false)
const currentMessage = ref<Message | null>(null)

const fetchMessages = async () => {
  if (!userStore.user?.id) return

  loading.value = true
  try {
    const res = await messageApi.getMessagesByReceiverId(
      Number(userStore.user.id),
      currentPage.value,
      pageSize.value,
      messageType.value || undefined
    )
    if (res.code === 200 && res.data) {
      messages.value = res.data.records
      total.value = res.data.total
    }
  } catch (err) {
    console.error('获取消息列表失败:', err)
  } finally {
    loading.value = false
  }
}

const fetchUnreadCount = async () => {
  if (!userStore.user?.id) return

  try {
    const res = await messageApi.getUnreadCount(Number(userStore.user.id))
    if (res.code === 200 && res.data) {
      unreadCount.value = res.data
    }
  } catch (err) {
    console.error('获取未读消息数量失败:', err)
  }
}

const handleTypeChange = () => {
  currentPage.value = 1
  fetchMessages()
}

const handleSizeChange = () => {
  currentPage.value = 1
  fetchMessages()
}

const handleCurrentChange = () => {
  fetchMessages()
}

const handleMarkAsRead = async (message: Message) => {
  try {
    const res = await messageApi.markAsRead(message.id)
    if (res.code === 200) {
      message.status = 1
      unreadCount.value = Math.max(0, unreadCount.value - 1)
      ElMessage.success('已标记为已读')
    }
  } catch (err) {
    console.error('标记已读失败:', err)
  }
}

const handleDelete = async (message: Message) => {
  try {
    await ElMessageBox.confirm('确定要删除这条消息吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    const res = await messageApi.deleteMessage(message.id, Number(userStore.user?.id))
    if (res.code === 200) {
      ElMessage.success('删除成功')
      if (message.status === 0) {
        unreadCount.value = Math.max(0, unreadCount.value - 1)
      }
      fetchMessages()
    }
  } catch (err) {
    if (err !== 'cancel') {
      console.error('删除消息失败:', err)
    }
  }
}

const handleMessageClick = async (message: Message) => {
  currentMessage.value = message

  if (message.status === 0) {
    try {
      await messageApi.markAsRead(message.id)
      message.status = 1
      unreadCount.value = Math.max(0, unreadCount.value - 1)
    } catch (err) {
      console.error('标记已读失败:', err)
    }
  }

  detailDialogVisible.value = true
}

const markAllAsRead = async () => {
  try {
    await ElMessageBox.confirm('确定要将所有消息标为已读吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    const res = await messageApi.markAllAsRead(Number(userStore.user?.id))
    if (res.code === 200) {
      ElMessage.success('已全部标为已读')
      unreadCount.value = 0
      fetchMessages()
    }
  } catch (err) {
    if (err !== 'cancel') {
      console.error('标记全部已读失败:', err)
    }
  }
}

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

const formatTime = (time: string) => {
  if (!time) return ''
  const date = new Date(time)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

onMounted(() => {
  fetchMessages()
  fetchUnreadCount()
})
</script>

<style scoped>
.messages-page {
  max-width: 800px;
  margin: 0 auto;
  padding: 24px;
  background: #fff;
  border-radius: 8px;
}

.page-header {
  margin-bottom: 24px;
}

.page-header h2 {
  margin: 0;
  font-size: 24px;
  font-weight: 600;
  color: #303133;
}

.filter-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 0;
  border-bottom: 1px solid #eee;
  margin-bottom: 16px;
}

.message-list {
  min-height: 400px;
}

.empty-state {
  padding: 80px 0;
}

.message-card {
  background: #fff;
  border: 1px solid #e8e8e8;
  border-radius: 8px;
  margin-bottom: 16px;
  transition: all 0.3s;
}

.message-card:hover {
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.message-card.unread {
  border-left: 4px solid #409EFF;
  background: #f4f9ff;
}

.message-card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  border-bottom: 1px solid #f0f0f0;
}

.message-info {
  display: flex;
  align-items: center;
  gap: 12px;
}

.message-time {
  color: #909399;
  font-size: 12px;
}

.message-actions {
  display: flex;
  gap: 8px;
}

.message-card-body {
  padding: 16px;
  cursor: pointer;
}

.message-sender {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 8px;
}

.sender-name {
  font-weight: 500;
  color: #303133;
}

.message-content {
  color: #606266;
  font-size: 14px;
  line-height: 1.6;
}

.pagination-container {
  margin-top: 24px;
  display: flex;
  justify-content: center;
}

.message-detail {
  padding: 16px 0;
}

.detail-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
}

.detail-time {
  color: #909399;
  font-size: 14px;
}

.detail-sender {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
  font-weight: 500;
}

.detail-content {
  color: #303133;
  font-size: 14px;
  line-height: 1.8;
  padding: 16px;
  background: #f5f7fa;
  border-radius: 8px;
}
</style>
