<template>
  <div class="orders">
    <div class="orders-wrapper">
    <!-- 标题和筛选栏合并 -->
    <div class="header-bar">
      <div class="header-container">
        <h1 class="page-title">我的订单</h1>
        <div class="tab-container">
          <div 
            v-for="tab in tabs" 
            :key="tab.name"
            :class="['tab-item', { active: activeTab === tab.name }]"
            @click="handleTabClick(tab)"
          >
            {{ tab.label }}
          </div>
        </div>
      </div>
    </div>

    <el-alert v-if="pendingPayments.length" type="warning" :closable="false" show-icon>
      <template #title>有 {{ pendingPayments.length }} 笔支付宝订单待核对，请勿重复支付</template>
      <el-button link type="primary" @click="router.push(paymentResultLocation(pendingPayments[0]))">查询支付结果</el-button>
    </el-alert>
    
    <!-- 订单列表 -->
    <div class="order-list">
      <el-card class="order-card" v-for="order in orderList" :key="order.id">
        <div class="order-header">
          <div class="order-info">
            <span class="order-no">订单号: {{ order.orderNo }}</span>
            <span class="order-time">下单时间: {{ formatTime(order.createTime) }}</span>
          </div>
          <el-tag :type="getStatusType(order.status)">{{ getStatusText(order.status) }}</el-tag>
        </div>
        <div class="order-content">
          <div class="order-service">
            <el-image :src="getImageUrl(order.serviceImage)" fit="cover" class="service-image" />
            <div class="service-info">
              <h3 class="service-title">{{ order.serviceTitle }}</h3>
              <div class="service-price">¥{{ order.price.toFixed(2) }}</div>
            </div>
          </div>
          <div class="order-amount">
            <div class="amount-label">合计</div>
            <div class="amount-value">¥{{ order.price.toFixed(2) }}</div>
          </div>
        </div>
        <div class="status-description">
          <el-icon><InfoFilled /></el-icon>
          <span>{{ getStatusDescription(order.status, order.isEvaluated) }}</span>
          <span v-if="order.status === ORDER_STATUS.WAITING_CONFIRMATION && order.applyCompleteTime" class="countdown">
            ({{ getRemainingTime(order.applyCompleteTime) }})
          </span>
          <span v-if="order.status === 0" class="countdown" :class="{ 'countdown-warning': getOrderCountdown(order) < 600, 'countdown-danger': getOrderCountdown(order) < 300 }">
            ({{ getCountdownText(order) }})
          </span>
          <span v-if="order.status === 2" class="countdown" :class="{ 'countdown-warning': getOrderCountdown(order) < 3600, 'countdown-danger': getOrderCountdown(order) < 1800 }">
            ({{ getCountdownText(order) }})
          </span>
        </div>
        <div class="order-footer">
          <div class="order-actions">
            <el-button type="primary" size="small" v-if="order.status === 0" @click="handlePay(order.id)">
              立即支付
            </el-button>
            <el-button size="small" v-if="order.status === 0" @click="handleCancel(order.id)">
              取消订单
            </el-button>
            <el-button size="small" v-if="order.status === 0" @click="router.push(paymentResultLocation(String(order.id)))">
              查询支付宝支付结果
            </el-button>
            <el-button type="success" size="small" v-if="order.status === ORDER_STATUS.WAITING_CONFIRMATION" @click="handleConfirmComplete(order.id)">
              确认完成
            </el-button>
            <el-button type="primary" size="small" v-if="canEvaluateOrder(order)" @click="handleEvaluate(order.id)">
              评价
            </el-button>
            <el-button size="small" @click="handleContact(order.id)">
              联系商家
            </el-button>
            <el-button size="small" @click="handleView(order.id)">
              查看详情
            </el-button>
          </div>
        </div>
      </el-card>
    </div>
    
    <!-- 分页 -->
    <div class="pagination">
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        :total="total"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"/>
    </div>

    <!-- 评价模态框 -->
    <el-dialog v-model="evaluateDialogVisible" title="评价服务" width="500px">
      <div v-if="currentEvaluateOrder" class="evaluate-form">
        <div class="evaluate-service-info">
          <el-image :src="getImageUrl(currentEvaluateOrder.serviceImage)" fit="cover" class="evaluate-service-image" />
          <div class="evaluate-service-detail">
            <h3>{{ currentEvaluateOrder.serviceTitle }}</h3>
            <div class="evaluate-price">¥{{ currentEvaluateOrder.price.toFixed(2) }}</div>
          </div>
        </div>
        
        <div class="evaluate-rating">
          <span class="rating-label">评分：</span>
          <el-rate
            v-model="evaluateRating"
            show-score
            text-color="#F7BA2A"
          />
        </div>
        
        <div class="evaluate-content">
          <span class="content-label">评价内容：</span>
          <el-input
            v-model="evaluateContent"
            type="textarea"
            :rows="4"
            placeholder="请输入您的评价内容..."
            maxlength="500"
            show-word-limit
          />
        </div>
        
        <div class="evaluate-images">
          <span class="content-label">评价图片：</span>
          <el-upload
            class="evaluate-image-uploader"
            :show-file-list="true"
            :file-list="evaluateImages"
            :on-success="handleEvaluateImageSuccess"
            :before-upload="beforeEvaluateImageUpload"
            :on-remove="handleEvaluateImageRemove"
            action="/api/files/upload"
            list-type="picture-card"
            :limit="3"
          >
            <el-icon><Plus /></el-icon>
          </el-upload>
          <div class="evaluate-image-tip">最多上传3张图片，单张不超过2MB</div>
        </div>
      </div>
      
      <template #footer>
        <el-button @click="evaluateDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitEvaluate">提交评价</el-button>
      </template>
    </el-dialog>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { InfoFilled, Plus } from '@element-plus/icons-vue'
import { orderApi } from '../../api/order'
import { canEvaluateOrder, ORDER_STATUS, ORDER_STATUS_TEXT, ORDER_STATUS_TYPE } from '../../constants/orderStatus'
import { evaluationApi } from '../../api/evaluation'
import { serviceApi } from '../../api/service'
import { useUserStore } from '../../stores/user'
import { getImageUrl } from '../../utils/url'
import { getPendingPayments, paymentResultLocation } from '../../utils/pendingPayment'

// 倒计时定时器
const countdownTimer = ref<number | null>(null)

const router = useRouter()
const route = useRoute()
const pendingPayments = ref(getPendingPayments())
const userStore = useUserStore()

// 活跃标签
const activeTab = ref('all')

// 标签列表
const tabs = [
  { name: 'all', label: '全部' },
  { name: String(ORDER_STATUS.UNPAID), label: ORDER_STATUS_TEXT[ORDER_STATUS.UNPAID] },
  { name: String(ORDER_STATUS.PAID), label: ORDER_STATUS_TEXT[ORDER_STATUS.PAID] },
  { name: String(ORDER_STATUS.WAITING_ACCEPTANCE), label: ORDER_STATUS_TEXT[ORDER_STATUS.WAITING_ACCEPTANCE] },
  { name: String(ORDER_STATUS.WAITING_SERVICE), label: ORDER_STATUS_TEXT[ORDER_STATUS.WAITING_SERVICE] },
  { name: String(ORDER_STATUS.IN_SERVICE), label: ORDER_STATUS_TEXT[ORDER_STATUS.IN_SERVICE] },
  { name: String(ORDER_STATUS.WAITING_CONFIRMATION), label: ORDER_STATUS_TEXT[ORDER_STATUS.WAITING_CONFIRMATION] },
  { name: String(ORDER_STATUS.COMPLETED), label: ORDER_STATUS_TEXT[ORDER_STATUS.COMPLETED] },
  { name: String(ORDER_STATUS.AFTER_SALE), label: ORDER_STATUS_TEXT[ORDER_STATUS.AFTER_SALE] },
  { name: String(ORDER_STATUS.REFUNDED), label: ORDER_STATUS_TEXT[ORDER_STATUS.REFUNDED] },
  { name: String(ORDER_STATUS.CANCELLED), label: ORDER_STATUS_TEXT[ORDER_STATUS.CANCELLED] }
]

// 订单列表
const orderList = ref<any[]>([])
// 加载状态
const loading = ref(false)
// 错误信息
const error = ref('')

// 分页
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 评价相关
const evaluateDialogVisible = ref(false)
const currentEvaluateOrder = ref<any>(null)
const evaluateRating = ref(5)
const evaluateContent = ref('')
const evaluateImages = ref<any[]>([])
const evaluateImageUrls = ref<string[]>([])

// 加载订单列表
const loadOrders = async () => {
  // 从Pinia store获取用户ID
  const userId = userStore.userId
  if (!userId) {
    // 尝试从localStorage恢复状态
    userStore.restoreState()
    
    // 再次检查用户ID
    if (!userStore.userId) {
      // 用户未登录，显示默认数据
      ElMessage.info('请先登录以查看订单列表')
      return
    }
  }
  
  loading.value = true
  try {
    const status = activeTab.value === 'all' ? undefined : Number(activeTab.value)
    const response = await orderApi.getOrders({
      userId: userStore.userId,
      status,
      page: currentPage.value,
      size: pageSize.value
    }) as any
    
    // 统一提取订单数据和总数
    let listData: any[] = []
    let totalCount: number = 0

    const rawData: any = response?.data ?? response

    if (Array.isArray(rawData)) {
      listData = rawData
      totalCount = rawData.length
    } else if (rawData && Array.isArray(rawData.records)) {
      listData = rawData.records
      totalCount = Number(rawData.total || rawData.records.length || 0)
    } else if (rawData && rawData.data && Array.isArray(rawData.data.records)) {
      listData = rawData.data.records
      totalCount = Number(rawData.data.total || rawData.data.records.length || 0)
    } else if (rawData && rawData.data && Array.isArray(rawData.data)) {
      listData = rawData.data
      totalCount = rawData.data.length
    }
    
    // 先处理订单基本信息
    orderList.value = listData.map((order: any) => ({
      ...order,
      serviceTitle: order.serviceName || order.service?.title || order.serviceTitle || '未知服务',
      serviceImage: order.serviceImage || order.service?.image || '',
      price: order.price || order.amount || 0,
      createTime: order.createTime || order.createdAt,
      isEvaluated: order.isEvaluated || 0
    }))
    
    // 为每个订单获取服务详情，获取真实图片
    for (let i = 0; i < orderList.value.length; i++) {
      const order = orderList.value[i]
      if (order.serviceId) {
        try {
          const serviceData = await serviceApi.getServiceDetail(order.serviceId.toString()) as any
          if (serviceData && serviceData.data) {
            const serviceInfo = serviceData.data.data || serviceData.data
            if (serviceInfo && serviceInfo.coverImage) {
              order.serviceImage = serviceInfo.coverImage
            }
          }
        } catch (error) {
        }
      }
    }
    
    total.value = totalCount
  } catch (err) {
    error.value = '数据加载失败，请稍后重试'
  } finally {
    loading.value = false
  }
}

// 获取订单状态文本
const getStatusText = (status: number) => {
  return ORDER_STATUS_TEXT[status] || '未知状态'
}

// 获取订单状态类型
const getStatusType = (status: number) => {
  return ORDER_STATUS_TYPE[status] || 'info'
}

// 获取状态说明
const getStatusDescription = (status: number, isEvaluated?: number) => {
    if (status === 6 && isEvaluated === 1) {
      return '您已评价，感谢您的反馈！'
    }
    const descMap: Record<number, string> = {
      0: '请尽快完成支付，超时订单将自动取消',
      1: '订单已支付，等待商家处理',
      2: '等待商家接单，请耐心等待',
      3: '商家已接单，准备开始服务',
      4: '商家正在为您提供服务中',
      5: '商家已申请完成服务，请您验收',
      6: '订单已完成，感谢您的购买！',
      7: '售后处理中，请等待平台审核',
      8: '退款已完成，请注意查收',
      9: '订单已取消，期待下次合作'
    }
    return descMap[status] || ''
  }

// 计算待验收剩余时间
const getRemainingTime = (applyCompleteTime: string) => {
  if (!applyCompleteTime) return ''
  
  const applyTime = new Date(applyCompleteTime)
  const now = new Date()
  const threeDays = 3 * 24 * 60 * 60 * 1000 // 3天的毫秒数
  const deadline = new Date(applyTime.getTime() + threeDays)
  const diff = deadline.getTime() - now.getTime()
  
  if (diff <= 0) {
    return '即将自动完成'
  }
  
  const days = Math.floor(diff / (24 * 60 * 60 * 1000))
  const hours = Math.floor((diff % (24 * 60 * 60 * 1000)) / (60 * 60 * 1000))
  const minutes = Math.floor((diff % (60 * 60 * 1000)) / (60 * 1000))
  
  if (days > 0) {
    return `剩余 ${days} 天 ${hours} 小时`
  } else if (hours > 0) {
    return `剩余 ${hours} 小时 ${minutes} 分钟`
  } else {
    return `剩余 ${minutes} 分钟`
  }
}

// 格式化时间
const formatTime = (time: string) => {
  if (!time) return ''
  return time.replace('T', ' ')
}

// 计算订单倒计时（秒）
const getOrderCountdown = (order: any): number => {
  if (order.status === 0) {
    // 待支付订单：30分钟倒计时
    if (order.createTime) {
      const createTime = new Date(order.createTime).getTime()
      const now = Date.now()
      const elapsed = Math.floor((now - createTime) / 1000)
      const totalSeconds = 30 * 60 - elapsed
      return totalSeconds > 0 ? totalSeconds : 0
    }
  } else if (order.status === 2) {
    // 待接单订单：24小时倒计时
    if (order.paymentTime || order.payTime) {
      const payTime = new Date(order.paymentTime || order.payTime).getTime()
      const now = Date.now()
      const elapsed = Math.floor((now - payTime) / 1000)
      const totalSeconds = 24 * 60 * 60 - elapsed
      return totalSeconds > 0 ? totalSeconds : 0
    }
  }
  return 0
}

// 获取倒计时文本
const getCountdownText = (order: any): string => {
  const remaining = getOrderCountdown(order)
  if (remaining <= 0) {
    return '已超时'
  }
  const hours = Math.floor(remaining / 3600)
  const minutes = Math.floor((remaining % 3600) / 60)
  const seconds = remaining % 60
  return `${hours.toString().padStart(2, '0')}:${minutes.toString().padStart(2, '0')}:${seconds.toString().padStart(2, '0')}`
}

// 实时更新倒计时
const updateCountdowns = () => {
  // 强制更新计算属性
  orderList.value = [...orderList.value]
}

// 标签点击
const handleTabClick = (tab: any) => {
  activeTab.value = tab.name
  currentPage.value = 1
  loadOrders()
}

// 支付
const handlePay = (orderId: string) => {
  // 跳转到支付页面
  router.push(`/user/payment?orderId=${orderId}`)
}

// 取消订单
const handleCancel = async (orderId: string) => {
  ElMessageBox.confirm('确定要取消这个订单吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await orderApi.cancelOrder(orderId)
      ElMessage.success('取消成功')
      loadOrders()
    } catch (err) {
      ElMessage.error('取消失败，请稍后重试')
    }
  }).catch(() => {
    // 取消操作
  })
}

// 评价
const handleEvaluate = (orderId: string) => {
  const order = orderList.value.find(o => o.id === orderId)
  if (!order) return
  if (!canEvaluateOrder(order)) {
    ElMessage.warning('仅已完成且未评价的订单可以评价')
    return
  }
  currentEvaluateOrder.value = order
  resetEvaluateForm()
  evaluateDialogVisible.value = true
}

// 提交评价
const handleSubmitEvaluate = async () => {
  if (!canEvaluateOrder(currentEvaluateOrder.value)) {
    ElMessage.warning('仅已完成且未评价的订单可以评价')
    return
  }
  if (!evaluateContent.value.trim()) {
    ElMessage.warning('请输入评价内容')
    return
  }
  
  if (!currentEvaluateOrder.value) {
    return
  }
  
  try {
    if (!userStore.userId) {
      ElMessage.error('请先登录')
      return
    }
    await evaluationApi.createEvaluation({
      orderId: currentEvaluateOrder.value.id,
      userId: userStore.userId.toString(),
      serviceId: currentEvaluateOrder.value.serviceId,
      rating: evaluateRating.value,
      content: evaluateContent.value,
      images: evaluateImageUrls.value.join(',')
    })
    
    ElMessage.success('评价成功！')
    evaluateDialogVisible.value = false
    loadOrders()
  } catch (err) {
    ElMessage.error('评价失败，请稍后重试')
  }
}

// 评价图片上传前检查
const beforeEvaluateImageUpload = (file: File) => {
  const isJPG = file.type === 'image/jpeg' || file.type === 'image/jpg'
  const isPNG = file.type === 'image/png'
  const isLt2M = file.size / 1024 / 1024 < 2

  if (!isJPG && !isPNG) {
    ElMessage.error('上传图片只能是 JPG/PNG 格式!')
    return false
  }
  if (!isLt2M) {
    ElMessage.error('上传图片大小不能超过 2MB!')
    return false
  }
  return true
}

// 评价图片上传成功
const handleEvaluateImageSuccess = (response: any, _uploadFile: any) => {
  if (response.code === 200) {
    evaluateImageUrls.value.push(response.data)
    ElMessage.success('图片上传成功')
  } else {
    ElMessage.error(response.message || '图片上传失败')
  }
}

// 移除评价图片
const handleEvaluateImageRemove = (file: any) => {
  const index = evaluateImageUrls.value.findIndex(url => url === file.url || url === file.response?.data)
  if (index > -1) {
    evaluateImageUrls.value.splice(index, 1)
  }
}

// 重置评价表单
const resetEvaluateForm = () => {
  evaluateRating.value = 5
  evaluateContent.value = ''
  evaluateImages.value = []
  evaluateImageUrls.value = []
}

// 确认完成订单
const handleConfirmComplete = async (orderId: string) => {
  try {
    // 先找到这个订单，显示它的当前状态
    await ElMessageBox.confirm('确定要确认完成这个订单吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'success'
    })
    
    const response = await orderApi.completeOrder(orderId)
    
    if (response.data === true) {
      ElMessage.success('订单已完成！')
      await loadOrders()
    } else {
      ElMessage.error('订单状态不满足完成条件，请联系商家或管理员')
    }
  } catch (err: any) {
    if (err !== 'cancel') {
      ElMessage.error(err.message || '操作失败，请稍后重试')
    }
  }
}

// 联系商家
const handleContact = (orderId: string) => {
  // 跳转到聊天页面
  router.push(`/user/chat?orderId=${orderId}`)
}

// 查看详情
const handleView = (orderId: string) => {
  // 跳转到订单详情页面
  router.push(`/user/order/${orderId}`)
}

// 分页
const handleSizeChange = (size: number) => {
  pageSize.value = size
  currentPage.value = 1
  loadOrders()
}

const handleCurrentChange = (current: number) => {
  currentPage.value = current
  loadOrders()
}

const refreshAfterPayment = () => {
  pendingPayments.value = getPendingPayments()
  void loadOrders()
}

onMounted(() => {
  const returningOrderId = route.query.alipayOrderId
  if (typeof returningOrderId === 'string' && /^\d+$/.test(returningOrderId)) {
    void router.replace(paymentResultLocation(returningOrderId))
    return
  }
  // 从localStorage恢复用户状态
  userStore.restoreState()
  // 加载订单数据
  loadOrders()
  // 启动倒计时更新
  countdownTimer.value = window.setInterval(updateCountdowns, 1000)
  window.addEventListener('focus', refreshAfterPayment)
  window.addEventListener('pageshow', refreshAfterPayment)
})

onUnmounted(() => {
  window.removeEventListener('focus', refreshAfterPayment)
  window.removeEventListener('pageshow', refreshAfterPayment)
  // 清理倒计时定时器
  if (countdownTimer.value) {
    clearInterval(countdownTimer.value)
    countdownTimer.value = null
  }
})

// 监听用户状态变化
watch(
  () => userStore.isLoggedIn,
  (newValue) => {
    if (newValue) {
      // 用户登录后，重新加载订单数据
      loadOrders()
    }
  }
)
</script>

<style scoped>
.orders {
  padding: 24px;
  min-height: 100vh;
  background: #EBE5DF;
}

.orders-wrapper {
  max-width: 1200px;
  margin: 0 auto;
}

.header-bar {
  background: linear-gradient(145deg, #F8F6F2, #F0EDE7);
  border-radius: 40px;
  padding: 18px 28px;
  box-shadow: 
    15px 15px 40px rgba(0, 0, 0, 0.15),
    -10px -10px 30px rgba(255, 255, 255, 0.85);
  margin-bottom: 24px;
}

.header-container {
  display: flex;
  flex-direction: column;
  max-width: 1200px;
  margin: 0 auto;
  gap: 12px;
}

.page-title {
  font-size: 20px;
  font-weight: bold;
  color: #303133;
  margin: 0;
  text-align: left;
}

.tab-container {
  display: flex;
  align-items: center;
}

.tab-item {
  text-align: center;
  padding: 12px 20px;
  border-radius: 24px;
  cursor: pointer;
  font-size: 14px;
  color: #857F79;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  margin: 0 6px;
  background: linear-gradient(145deg, #E0DAD2, #EBE5DF);
  box-shadow: 
    inset 5px 5px 10px rgba(180, 174, 168, 0.6),
    inset -3px -3px 6px rgba(255, 255, 255, 0.7);
  border: 1px solid rgba(255, 255, 255, 0.3);
}

.tab-item:hover {
  color: #666;
  box-shadow: 
    inset 3px 3px 6px rgba(180, 174, 168, 0.4),
    inset -2px -2px 4px rgba(255, 255, 255, 0.5);
  background: linear-gradient(145deg, #E8E3DB, #F0EBE5);
}

.tab-item.active {
  background: linear-gradient(145deg, #FDFBF7, #F5F1EB);
  color: #D4A373;
  font-weight: 600;
  box-shadow: 
    8px 8px 16px rgba(180, 174, 168, 0.4),
    -6px -6px 12px rgba(255, 255, 255, 0.9),
    inset 2px 2px 4px rgba(255, 255, 255, 0.9),
    inset -1px -1px 2px rgba(212, 163, 115, 0.1);
  transform: translateY(-2px);
  border: 1px solid rgba(255, 255, 255, 0.6);
}

.order-list {
  margin-bottom: 24px;
}

.order-card {
  margin-bottom: 24px;
  border-radius: 24px;
  overflow: hidden;
  box-shadow: 
    10px 10px 25px rgba(0, 0, 0, 0.12),
    -8px -8px 20px rgba(255, 255, 255, 0.85);
  border: none;
}

.order-card :deep(.el-card__body) {
  background: linear-gradient(145deg, #F8F6F2, #F0EDE7);
  padding: 20px;
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 0;
  border-bottom: 1px solid #D4CFC7;
  margin-bottom: 16px;
}

.order-info {
  display: flex;
  gap: 24px;
  font-size: 14px;
  color: #8B8276;
}

.order-header :deep(.el-tag) {
  border: none !important;
  border-radius: 16px;
  padding: 4px 14px;
  box-shadow: 3px 3px 8px rgba(0, 0, 0, 0.08), -2px -2px 6px rgba(255, 255, 255, 0.8);
}

.order-header :deep(.el-tag--success) {
  background: linear-gradient(145deg, #D4E8D4, #A8D4A8) !important;
  color: #3A7A3A !important;
}

.order-header :deep(.el-tag--warning) {
  background: linear-gradient(145deg, #F5E4C4, #E8C49C) !important;
  color: #8B5A2B !important;
}

.order-header :deep(.el-tag--danger) {
  background: linear-gradient(145deg, #E8D4D4, #D4B8B8) !important;
  color: #8B3A3A !important;
}

.order-header :deep(.el-tag--info) {
  background: linear-gradient(145deg, #E8E8EC, #D4D4DC) !important;
  color: #5A5A6E !important;
}

.order-header :deep(.el-tag--primary) {
  background: linear-gradient(145deg, #D4DCE8, #A8B4D4) !important;
  color: #3A5A8B !important;
}

.order-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.order-service {
  display: flex;
  gap: 16px;
  flex: 1;
}

.service-image {
  width: 80px;
  height: 80px;
  border-radius: 12px;
  box-shadow: 4px 4px 10px rgba(0, 0, 0, 0.1), -2px -2px 6px rgba(255, 255, 255, 0.7);
}

.service-info {
  flex: 1;
}

.service-title {
  font-size: 16px;
  font-weight: 500;
  margin-bottom: 8px;
  color: #303133;
}

.service-price {
  font-size: 14px;
  color: #D4A373;
  font-weight: 500;
}

.order-amount {
  text-align: right;
}

.amount-label {
  font-size: 14px;
  color: #8B8276;
  margin-bottom: 4px;
}

.amount-value {
  font-size: 18px;
  font-weight: bold;
  color: #D4A373;
}

.status-description {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 14px 18px;
  background: linear-gradient(145deg, #EDE8E0, #E5DFD7);
  border-radius: 16px;
  margin-bottom: 16px;
  color: #8B8276;
  font-size: 14px;
  box-shadow: inset 2px 2px 5px rgba(0, 0, 0, 0.05), inset -2px -2px 5px rgba(255, 255, 255, 0.5);
}

.status-description .el-icon {
  color: #D4A373;
  font-size: 16px;
}

.countdown {
  color: #D4A373;
  font-weight: 500;
  margin-left: 8px;
}

.countdown-warning {
  color: #D4A373 !important;
  font-weight: bold !important;
}

.countdown-danger {
  color: #B85C5C !important;
  font-weight: bold !important;
}

.order-footer {
  border-top: 1px solid #D4CFC7;
  padding-top: 16px;
  display: flex;
  justify-content: flex-end;
}

.order-actions {
  display: flex;
  gap: 12px;
}

.order-actions :deep(.el-button) {
  border-radius: 20px;
  padding: 10px 20px;
  background: linear-gradient(145deg, #F8F6F2, #EDE8E0);
  color: #8B8276;
  border: none;
  box-shadow: 4px 4px 10px rgba(0, 0, 0, 0.08), -3px -3px 8px rgba(255, 255, 255, 0.9);
  transition: all 0.3s ease;
}

.order-actions :deep(.el-button:hover) {
  color: #D4A373;
  box-shadow: 2px 2px 6px rgba(0, 0, 0, 0.1), -2px -2px 6px rgba(255, 255, 255, 0.8);
}

.order-actions :deep(.el-button--primary) {
  background: linear-gradient(145deg, #E8C49C, #D4A373);
  color: #fff;
  box-shadow: 5px 5px 12px rgba(212, 163, 115, 0.3), -3px -3px 8px rgba(255, 255, 255, 0.8);
}

.order-actions :deep(.el-button--primary:hover) {
  background: linear-gradient(145deg, #D4A373, #C09060);
  color: #fff;
}

.pagination {
  display: flex;
  justify-content: center;
  margin-top: 30px;
}

.pagination :deep(.el-pagination) {
  --el-pagination-bg-color: transparent;
  --el-pagination-button-bg-color: transparent;
  --el-pagination-hover-color: #D4A373;
  display: flex;
  align-items: center;
  gap: 12px;
}

.pagination :deep(.el-pagination .el-pagination__total) {
  color: #857F79;
  font-size: 13px;
}

.pagination :deep(.el-pagination .el-pagination__sizes) {
  margin: 0;
}

.pagination :deep(.el-pagination .el-select__wrapper) {
  background: #EBE5DF;
  border-radius: 20px;
  box-shadow:
    4px 4px 8px rgba(0, 0, 0, 0.08),
    -4px -4px 8px rgba(255, 255, 255, 0.8);
  border: none;
  padding: 6px 12px;
}

.pagination :deep(.el-pagination .el-pager) {
  background: #EBE5DF;
  border-radius: 24px;
  padding: 6px 12px;
  box-shadow:
    4px 4px 8px rgba(0, 0, 0, 0.08),
    -4px -4px 8px rgba(255, 255, 255, 0.8);
  display: flex;
  gap: 4px;
}

.pagination :deep(.el-pagination .btn-prev),
.pagination :deep(.el-pagination .btn-next) {
  background: transparent;
  border: none;
  color: #857F79;
  font-size: 14px;
  padding: 0 4px;
}

.pagination :deep(.el-pagination .number) {
  background: transparent;
  border-radius: 50%;
  min-width: 32px;
  height: 32px;
  line-height: 32px;
  color: #666;
  font-size: 14px;
  transition: all 0.2s ease;
}

.pagination :deep(.el-pagination .number:hover) {
  color: #D4A373;
}

.pagination :deep(.el-pagination .number.is-active) {
  background: #D4A373;
  color: #fff;
  box-shadow:
    2px 2px 4px rgba(212, 163, 115, 0.3),
    -2px -2px 4px rgba(255, 255, 255, 0.5);
}

.pagination :deep(.el-pagination .el-pagination__jump) {
  color: #857F79;
  font-size: 13px;
  margin: 0;
}

.pagination :deep(.el-pagination .el-pagination__jump .el-input__wrapper) {
  background: #EBE5DF;
  border-radius: 20px;
  box-shadow:
    4px 4px 8px rgba(0, 0, 0, 0.08),
    -4px -4px 8px rgba(255, 255, 255, 0.8);
  border: none;
  padding: 4px 12px;
}

.pagination :deep(.el-pagination .el-input__inner) {
  background: transparent;
  color: #666;
  text-align: center;
}

/* 评价模态框样式 */
.evaluate-form {
  padding: 10px 0;
}

.evaluate-service-info {
  display: flex;
  gap: 16px;
  padding: 16px;
  background-color: #f5f7fa;
  border-radius: 8px;
  margin-bottom: 24px;
}

.evaluate-service-image {
  width: 80px;
  height: 80px;
  border-radius: 4px;
  flex-shrink: 0;
}

.evaluate-service-detail {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.evaluate-service-detail h3 {
  font-size: 16px;
  font-weight: 500;
  color: #303133;
  margin: 0 0 8px 0;
}

.evaluate-price {
  font-size: 18px;
  font-weight: bold;
  color: #f56c6c;
}

.evaluate-rating {
  display: flex;
  align-items: center;
  margin-bottom: 24px;
}

.rating-label {
  font-size: 14px;
  color: #606266;
  margin-right: 12px;
  flex-shrink: 0;
}

.evaluate-content {
  margin-bottom: 10px;
}

.content-label {
  display: block;
  font-size: 14px;
  color: #606266;
  margin-bottom: 8px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .page-title {
    font-size: 20px;
  }
  
  .order-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 8px;
  }
  
  .order-content {
    flex-direction: column;
    align-items: flex-start;
    gap: 16px;
  }
  
  .order-amount {
    align-self: flex-end;
  }
  
  .order-actions {
    flex-wrap: wrap;
  }
  
  .pagination {
    margin-top: 16px;
  }
}
</style>
