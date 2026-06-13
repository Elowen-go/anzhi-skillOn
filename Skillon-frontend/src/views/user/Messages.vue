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
            <el-avatar :size="32" :src="getImageUrl(message.senderAvatar)" />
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
          <el-avatar :size="40" :src="getImageUrl(currentMessage.senderAvatar)" />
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
import { getImageUrl } from '../../utils/url'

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
  max-width: 1200px;
  margin: 0 auto;
  padding: 24px;
  background: #EBE5DF;
  min-height: 100vh;
}

.page-header {
  margin-bottom: 24px;
}

.page-header h2 {
  margin: 0;
  font-size: 24px;
  font-weight: 600;
  color: #4A4238;
}

.filter-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px;
  background: #EBE5DF;
  border-radius: 16px;
  box-shadow: 8px 8px 16px #d1ccc5, -6px -6px 12px #ffffff;
  margin-bottom: 20px;
}

/* 新拟态单选按钮组 */
.filter-bar :deep(.el-radio-button__inner) {
  background: #EBE5DF !important;
  border: none !important;
  box-shadow: 3px 3px 6px #d1ccc5, -2px -2px 4px #ffffff !important;
  color: #857F79 !important;
  border-radius: 10px !important;
  margin-right: 8px;
}

.filter-bar :deep(.el-radio-button.is-active .el-radio-button__inner) {
  background: #D4A373 !important;
  color: #fff !important;
  box-shadow: inset 2px 2px 4px #b8895e, inset -2px -2px 4px #e6b585 !important;
}

/* 按钮样式 */
.filter-bar :deep(.el-button--primary.is-link) {
  color: #D4A373 !important;
}

.message-list {
  min-height: 400px;
}

.empty-state {
  padding: 80px 0;
}

.message-card {
  background: #EBE5DF;
  border-radius: 16px;
  margin-bottom: 16px;
  transition: all 0.3s;
  box-shadow: 8px 8px 16px #d1ccc5, -6px -6px 12px #ffffff;
  border: 1px solid rgba(255, 255, 255, 0.3);
}

.message-card:hover {
  box-shadow: 10px 10px 20px #d1ccc5, -8px -8px 16px #ffffff;
  transform: translateY(-2px);
}

.message-card.unread {
  border-left: 4px solid #D4A373;
  background: linear-gradient(145deg, #EBE5DF 0%, #f5e6d8 100%);
}

.message-card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  border-bottom: 1px solid rgba(205, 199, 192, 0.3);
}

.message-info {
  display: flex;
  align-items: center;
  gap: 12px;
}

.message-time {
  color: #a69b8d;
  font-size: 12px;
}

.message-actions {
  display: flex;
  gap: 8px;
}

.message-actions :deep(.el-button) {
  color: #D4A373 !important;
}

.message-actions :deep(.el-button--danger) {
  color: #EF7676 !important;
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
  color: #4A4238;
}

.message-content {
  color: #5a5248;
  font-size: 14px;
  line-height: 1.6;
}

/* 标签样式 */
.message-card :deep(.el-tag) {
  border: none !important;
  border-radius: 8px !important;
}

.pagination-container {
  margin-top: 24px;
  display: flex;
  justify-content: center;
}

/* 分页新拟态 */
.pagination-container :deep(.el-pagination) {
  background: #EBE5DF;
  padding: 12px 24px;
  border-radius: 12px;
  box-shadow: 6px 6px 12px #d1ccc5, -4px -4px 8px #ffffff;
}

.pagination-container :deep(.el-pagination .btn-prev),
.pagination-container :deep(.el-pagination .btn-next) {
  background: #EBE5DF !important;
  box-shadow: 3px 3px 6px #d1ccc5, -2px -2px 4px #ffffff !important;
  border: none !important;
  border-radius: 8px !important;
}

.pagination-container :deep(.el-pagination .el-pager li) {
  background: #EBE5DF !important;
  box-shadow: 3px 3px 6px #d1ccc5, -2px -2px 4px #ffffff !important;
  border: none !important;
  border-radius: 8px !important;
  margin: 0 4px;
}

.pagination-container :deep(.el-pagination .el-pager li.is-active) {
  background: #D4A373 !important;
  box-shadow: inset 2px 2px 4px #b8895e, inset -2px -2px 4px #e6b585 !important;
  color: #fff !important;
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
  color: #a69b8d;
  font-size: 14px;
}

.detail-sender {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
  font-weight: 500;
  color: #4A4238;
}

.detail-content {
  color: #4A4238;
  font-size: 14px;
  line-height: 1.8;
  padding: 16px;
  background: #EBE5DF;
  border-radius: 12px;
  box-shadow: inset 3px 3px 6px #d1ccc5, inset -2px -2px 4px #ffffff;
}

/* 对话框新拟态 */
:deep(.el-dialog) {
  background: #EBE5DF !important;
  border-radius: 20px !important;
  box-shadow: 12px 12px 24px #d1ccc5, -8px -8px 16px #ffffff !important;
}

:deep(.el-dialog__header) {
  border-bottom: 1px solid rgba(205, 199, 192, 0.3) !important;
  margin-right: 0 !important;
}

:deep(.el-dialog__title) {
  color: #4A4238 !important;
  font-weight: 600 !important;
}

:deep(.el-dialog__body) {
  background: #EBE5DF !important;
}

:deep(.el-dialog__footer) {
  border-top: 1px solid rgba(205, 199, 192, 0.3) !important;
  background: #EBE5DF !important;
}

:deep(.el-dialog__footer .el-button) {
  background: #EBE5DF !important;
  border: none !important;
  border-radius: 12px !important;
  color: #4A4238 !important;
  box-shadow: 6px 6px 12px #d1ccc5, -4px -4px 8px #ffffff !important;
}

:deep(.el-dialog__footer .el-button:hover) {
  color: #D4A373 !important;
  box-shadow: 8px 8px 16px #d1ccc5, -6px -6px 12px #ffffff !important;
}
</style>
