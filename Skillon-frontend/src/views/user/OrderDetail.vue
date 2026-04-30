<template>
  <div class="order-detail">
    <h1 class="page-title">订单详情</h1>

    <el-card class="order-card">
      <template #header>
        <div class="card-header">
          <span>订单信息</span>
          <el-tag :type="getStatusType(order.status)">{{ getStatusText(order.status) }}</el-tag>
        </div>
      </template>
      <div class="order-info">
        <div class="order-item">
          <span class="order-label">订单编号</span>
          <span class="order-value">{{ order.orderNo }}</span>
        </div>
        <div class="order-item">
          <span class="order-label">下单时间</span>
          <span class="order-value">{{ formatTime(order.createTime) }}</span>
        </div>
        <div class="order-item">
          <span class="order-label">支付时间</span>
          <span class="order-value">{{ order.payTime ? formatTime(order.payTime) : '未支付' }}</span>
        </div>
        <div class="order-item">
          <span class="order-label">服务时间</span>
          <span class="order-value">{{ order.serviceTime ? formatTime(order.serviceTime) : '未设置' }}</span>
        </div>
        <div v-if="order.status === 0" class="order-item countdown-item">
          <span class="order-label">支付倒计时</span>
          <span class="countdown-value" :class="{ 'countdown-warning': remainingTime < 600, 'countdown-danger': remainingTime < 300 }">
            {{ countdownText }}
          </span>
        </div>
        <div v-if="order.status === 2" class="order-item countdown-item">
          <span class="order-label">接单倒计时</span>
          <span class="countdown-value" :class="{ 'countdown-warning': remainingTime < 3600, 'countdown-danger': remainingTime < 1800 }">
            {{ countdownText }}
          </span>
        </div>
        <div v-if="order.status === 5 && order.applyCompleteTime" class="order-item countdown-item">
          <span class="order-label">验收倒计时</span>
          <span class="countdown-value" :class="{ 'countdown-warning': getRemainingMinutes(order.applyCompleteTime as string) < 120, 'countdown-danger': getRemainingMinutes(order.applyCompleteTime as string) < 60 }">
            {{ getRemainingTimeText(order.applyCompleteTime as string) }}
          </span>
        </div>
      </div>
    </el-card>

    <el-card class="service-card">
      <template #header>
        <div class="card-header">
          <span>服务信息</span>
        </div>
      </template>
      <div class="service-info">
        <el-image :src="getImageUrl(order.serviceImage)" fit="cover" class="service-image" />
        <div class="service-details">
          <h3 class="service-title">{{ order.serviceName }}</h3>
          <div class="service-price">¥{{ order.price.toFixed(2) }}</div>
        </div>
      </div>
    </el-card>

    <el-card class="contact-card">
      <template #header>
        <div class="card-header">
          <span>联系信息</span>
        </div>
      </template>
      <div class="contact-info">
        <div class="contact-item">
          <span class="contact-label">联系人</span>
          <span class="contact-value">{{ order.contactName }}</span>
        </div>
        <div class="contact-item">
          <span class="contact-label">联系电话</span>
          <span class="contact-value">{{ order.contactPhone }}</span>
        </div>
        <div class="contact-item">
          <span class="contact-label">服务地址</span>
          <span class="contact-value">{{ order.serviceAddress }}</span>
        </div>
        <div class="contact-item">
          <span class="contact-label">备注</span>
          <span class="contact-value">{{ order.remark || '无' }}</span>
        </div>
      </div>
    </el-card>

    <el-card class="payment-card">
      <template #header>
        <div class="card-header">
          <span>支付信息</span>
        </div>
      </template>
      <div class="payment-info">
        <div class="payment-item">
          <span class="payment-label">服务金额</span>
          <span class="payment-value">¥{{ order.price.toFixed(2) }}</span>
        </div>
        <div class="payment-item">
          <span class="payment-label">优惠</span>
          <span class="payment-value">¥0.00</span>
        </div>
        <div class="payment-item total">
          <span class="payment-label">应付金额</span>
          <span class="payment-value total-value">¥{{ order.price.toFixed(2) }}</span>
        </div>
        <div class="payment-item">
          <span class="payment-label">支付方式</span>
          <span class="payment-value">{{ getPaymentMethodText(order.paymentMethod) }}</span>
        </div>
      </div>
    </el-card>

    <div class="action-buttons">
      <el-button size="large" @click="handleBack">返回</el-button>
      <el-button type="primary" size="large" v-if="order.status === 0" @click="handlePay">立即支付</el-button>
      <el-button type="primary" size="large" v-if="order.status === 6 && !order.isEvaluated" @click="handleEvaluate">评价</el-button>
      <el-button type="info" size="large" v-else-if="order.status === 6 && order.isEvaluated" disabled>已评价</el-button>
      <el-button type="warning" size="large" v-if="order.status === 5" @click="showRefundDialog">申请退款</el-button>
      <el-button type="danger" size="large" v-if="[1, 2, 3, 4, 5, 6].includes(order.status)" @click="showComplaintDialog">投诉</el-button>
    </div>

    <!-- 投诉对话框 -->
    <el-dialog v-model="complaintDialogVisible" title="提交投诉" width="500px">
      <el-form :model="complaintForm" label-width="100px">
        <el-form-item label="订单编号">
          <span>{{ order.orderNo }}</span>
        </el-form-item>
        <el-form-item label="服务名称">
          <span>{{ order.serviceName }}</span>
        </el-form-item>
        <el-form-item label="投诉原因" required>
          <el-input
            v-model="complaintForm.content"
            type="textarea"
            :rows="4"
            placeholder="请详细描述您投诉的原因..."
            maxlength="500"
            show-word-limit
          />
        </el-form-item>
        <el-form-item label="证据材料">
          <div class="evidence-upload">
            <el-upload
              v-model:file-list="complaintForm.fileList"
              action="#"
              :http-request="handleImageUpload"
              :before-upload="beforeImageUpload"
              list-type="picture-card"
              :limit="5"
              multiple
              accept="image/*"
            >
              <el-icon class="upload-icon"><Plus /></el-icon>
            </el-upload>
            <div class="upload-tip">最多上传5张图片，支持JPG、PNG格式</div>
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="complaintDialogVisible = false">取消</el-button>
        <el-button type="danger" @click="submitComplaint" :loading="submitting">提交投诉</el-button>
      </template>
    </el-dialog>

    <!-- 退款对话框 -->
    <el-dialog v-model="refundDialogVisible" title="申请退款" width="500px">
      <el-form :model="refundForm" label-width="100px">
        <el-form-item label="订单编号">
          <span>{{ order.orderNo }}</span>
        </el-form-item>
        <el-form-item label="服务名称">
          <span>{{ order.serviceName }}</span>
        </el-form-item>
        <el-form-item label="退款金额">
          <span class="refund-amount">¥{{ order.price.toFixed(2) }}</span>
        </el-form-item>
        <el-form-item label="退款原因" required>
          <el-input
            v-model="refundForm.reason"
            type="textarea"
            :rows="4"
            placeholder="请详细描述您申请退款的原因..."
            maxlength="500"
            show-word-limit
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="refundDialogVisible = false">取消</el-button>
        <el-button type="warning" @click="submitRefund" :loading="refundSubmitting">提交退款申请</el-button>
      </template>
    </el-dialog>

    <!-- 评价对话框 -->
    <el-dialog v-model="evaluateDialogVisible" title="评价服务" width="500px">
      <div class="evaluate-form">
        <div class="evaluate-service-info">
          <el-image 
            :src="getImageUrl(order.serviceImage)" 
            fit="cover" 
            class="evaluate-service-image" 
          />
          <div class="evaluate-service-detail">
            <h3>{{ order.serviceName }}</h3>
            <div class="evaluate-price">¥{{ order.price.toFixed(2) }}</div>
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
</template>

<script setup lang="ts">
import { ref, onMounted, watch, onUnmounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { orderApi } from '../../api/order'
import { serviceApi } from '../../api/service'
import { complaintApi } from '../../api/complaint'
import { refundApi } from '../../api/refund'
import { evaluationApi } from '../../api/evaluation'
import request from '../../api/request'
import { useUserStore } from '../../stores/user'
import { getImageUrl } from '../../utils/url'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

// 订单信息
const order = ref({
  id: '',
  orderNo: '',
  serviceName: '',
  serviceImage: '',
  price: 0,
  status: 0,
  isEvaluated: false,
  createTime: '',
  payTime: '',
  serviceTime: '',
  contactName: '',
  contactPhone: '',
  serviceAddress: '',
  remark: '',
  paymentMethod: 0,
  applyCompleteTime: ''
})

// 订单完整信息（包含merchantId等）
const orderInfo = ref<any>(null)

// 投诉相关
const complaintDialogVisible = ref(false)
const complaintForm = ref({
  content: '',
  fileList: [] as any[],
  evidenceUrls: [] as string[]
})
const submitting = ref(false)

// 退款相关
const refundDialogVisible = ref(false)
const refundForm = ref({
  reason: ''
})
const refundSubmitting = ref(false)

// 评价相关
const evaluateDialogVisible = ref(false)
const evaluateRating = ref(5)
const evaluateContent = ref('')
const evaluateImages = ref<any[]>([])
const evaluateImageUrls = ref<string[]>([])

// 倒计时相关
const countdownTimer = ref<number | null>(null)
const remainingTime = ref(30 * 60) // 30分钟
const countdownText = ref('00:00:00')

// 计算待验收剩余分钟数
const getRemainingMinutes = (applyCompleteTime: string): number => {
  if (!applyCompleteTime) return 0
  const applyTime = new Date(applyCompleteTime).getTime()
  const now = Date.now()
  const elapsed = Math.floor((now - applyTime) / 1000)
  const remaining = 3 * 24 * 60 * 60 - elapsed // 3天
  return Math.floor(remaining / 60)
}

// 获取待验收剩余时间文本
const getRemainingTimeText = (applyCompleteTime: string): string => {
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

// 计算倒计时文本
const updateCountdown = () => {
  if (order.value.status === 0) {
    // 待支付订单：30分钟倒计时
    if (order.value.createTime) {
      const createTime = new Date(order.value.createTime).getTime()
      const now = Date.now()
      const elapsed = Math.floor((now - createTime) / 1000)
      const totalSeconds = 30 * 60 - elapsed
      
      if (totalSeconds > 0) {
        remainingTime.value = totalSeconds
        const hours = Math.floor(totalSeconds / 3600)
        const minutes = Math.floor((totalSeconds % 3600) / 60)
        const seconds = totalSeconds % 60
        countdownText.value = `${hours.toString().padStart(2, '0')}:${minutes.toString().padStart(2, '0')}:${seconds.toString().padStart(2, '0')}`
      } else {
        remainingTime.value = 0
        countdownText.value = '已超时'
        clearInterval(countdownTimer.value!)
      }
    }
  } else if (order.value.status === 2) {
    // 待接单订单：24小时倒计时
    if (order.value.payTime) {
      const payTime = new Date(order.value.payTime).getTime()
      const now = Date.now()
      const elapsed = Math.floor((now - payTime) / 1000)
      const totalSeconds = 24 * 60 * 60 - elapsed
      
      if (totalSeconds > 0) {
        remainingTime.value = totalSeconds
        const hours = Math.floor(totalSeconds / 3600)
        const minutes = Math.floor((totalSeconds % 3600) / 60)
        const seconds = totalSeconds % 60
        countdownText.value = `${hours.toString().padStart(2, '0')}:${minutes.toString().padStart(2, '0')}:${seconds.toString().padStart(2, '0')}`
      } else {
        remainingTime.value = 0
        countdownText.value = '已超时'
        clearInterval(countdownTimer.value!)
      }
    }
  } else {
    clearInterval(countdownTimer.value!)
  }
}

// 加载订单详情
const loadOrderDetail = async () => {
  try {
    if (!userStore.userId) {
      userStore.restoreState()
      if (!userStore.userId) {
        ElMessage.info('请先登录以查看订单详情')
        return
      }
    }

    const orderId = route.params.id as string
    if (!orderId) {
      ElMessage.error('订单ID不存在')
      router.push('/user/orders')
      return
    }

    const orderData = await orderApi.getOrderDetail(orderId) as any
    if (!orderData || !orderData.data) {
      ElMessage.error('订单不存在或已被删除')
      router.push('/user/orders')
      return
    }

    const orderInfoData = orderData.data.data || orderData.data
    if (!orderInfoData) {
      ElMessage.error('订单不存在或已被删除')
      router.push('/user/orders')
      return
    }

    orderInfo.value = orderInfoData

    order.value = {
      id: orderInfoData.id?.toString() || '',
      orderNo: orderInfoData.orderNo || '',
      serviceName: orderInfoData.serviceName || '',
      serviceImage: '',
      price: orderInfoData.price || 0,
      status: orderInfoData.status || 0,
      isEvaluated: orderInfoData.isEvaluated || false,
      createTime: orderInfoData.createTime || orderInfoData.createdAt || '',
      payTime: orderInfoData.paymentTime || '',
      serviceTime: orderInfoData.serviceTime || '',
      contactName: orderInfoData.contactName || '',
      contactPhone: orderInfoData.contactPhone || '',
      serviceAddress: orderInfoData.serviceAddress || '',
      remark: orderInfoData.remark || '',
      paymentMethod: orderInfoData.paymentMethod || 0,
      applyCompleteTime: orderInfoData.applyCompleteTime || ''
    }

    if (orderInfoData.serviceId) {
      try {
        const serviceData = await serviceApi.getServiceDetail(orderInfoData.serviceId.toString()) as any
        if (serviceData && serviceData.data) {
          const serviceInfo = serviceData.data.data || serviceData.data
          if (serviceInfo) {
            order.value.serviceImage = serviceInfo.coverImage || ''
          }
        }
      } catch (error) {
      }
    }

    // 启动倒计时
    if (order.value.status === 0 || order.value.status === 2 || order.value.status === 5) {
      updateCountdown()
      countdownTimer.value = window.setInterval(() => {
        updateCountdown()
        // 强制更新视图以刷新待验收倒计时
        order.value = { ...order.value }
      }, 1000)
    }
  } catch (error) {
    ElMessage.error('加载订单详情失败')
  }
}

// 获取订单状态文本
const getStatusText = (status: number) => {
  const statusMap: Record<number, string> = {
    0: '待支付',
    1: '已支付',
    2: '待接单',
    3: '待服务',
    4: '服务中',
    5: '待验收',
    6: '已完成',
    7: '售后中',
    8: '已退款',
    9: '已取消'
  }
  return statusMap[status] || '未知'
}

// 获取订单状态类型
const getStatusType = (status: number) => {
  const typeMap: Record<number, string> = {
    0: 'danger',
    1: 'success',
    2: 'warning',
    3: 'warning',
    4: 'success',
    5: 'warning',
    6: 'success',
    7: 'danger',
    8: 'danger',
    9: 'danger'
  }
  return typeMap[status] || 'info'
}

// 获取支付方式文本
const getPaymentMethodText = (method: number) => {
  const methodMap: Record<number, string> = {
    0: '未支付',
    1: '银行卡支付',
    2: '微信支付',
    3: '支付宝'
  }
  return methodMap[method] || '未知'
}

// 格式化时间
const formatTime = (time: string) => {
  if (!time) return ''
  return time.replace('T', ' ')
}

// 立即支付
const handlePay = () => {
  router.push(`/user/payment?orderId=${order.value.id}`)
}

// 评价
// 重置评价表单
const resetEvaluateForm = () => {
  evaluateRating.value = 5
  evaluateContent.value = ''
  evaluateImages.value = []
  evaluateImageUrls.value = []
}

const handleEvaluate = () => {
  resetEvaluateForm()
  evaluateDialogVisible.value = true
}

// 提交评价
const handleSubmitEvaluate = async () => {
  if (!evaluateContent.value.trim()) {
    ElMessage.warning('请输入评价内容')
    return
  }
  
  try {
    if (!userStore.userId) {
      ElMessage.error('请先登录')
      return
    }
    await evaluationApi.createEvaluation({
      orderId: order.value.id,
      userId: userStore.userId.toString(),
      serviceId: orderInfo.value?.serviceId?.toString() || '',
      rating: evaluateRating.value,
      content: evaluateContent.value,
      images: evaluateImageUrls.value.join(',')
    })
    
    ElMessage.success('评价成功！')
    evaluateDialogVisible.value = false
    // 重新加载订单详情，更新 isEvaluated 状态
    await loadOrderDetail()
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
const handleEvaluateImageSuccess = (response: any, uploadFile: any) => {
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

// 返回
const handleBack = () => {
  router.push('/user/orders')
}

// 显示投诉对话框
const showComplaintDialog = () => {
  complaintForm.value.content = ''
  complaintForm.value.fileList = []
  complaintForm.value.evidenceUrls = []
  complaintDialogVisible.value = true
}

// 提交投诉
const submitComplaint = async () => {
  if (!complaintForm.value.content.trim()) {
    ElMessage.warning('请输入投诉原因')
    return
  }

  try {
    submitting.value = true

    const complaintData = {
      userId: userStore.userId,
      targetUserId: Number(orderInfo.value?.merchantId || orderInfo.value?.merchant_id || 0),
      orderId: order.value.id,
      content: complaintForm.value.content,
      evidence: complaintForm.value.evidenceUrls.join(','),
      status: 0
    }

    const response = await complaintApi.submitComplaint(complaintData) as any

    if (response.data?.code === 200 || response.data?.code === 0 || response.code === 200) {
      ElMessage.success('投诉提交成功，我们会尽快处理')
      complaintDialogVisible.value = false
    } else {
      ElMessage.error(response.data?.message || '投诉提交失败')
    }
  } catch (error) {
    ElMessage.error('投诉提交失败，请稍后重试')
  } finally {
    submitting.value = false
  }
}

// 显示退款对话框
const showRefundDialog = () => {
  refundForm.value.reason = ''
  refundDialogVisible.value = true
}

// 提交退款申请
const submitRefund = async () => {
  if (!refundForm.value.reason.trim()) {
    ElMessage.warning('请输入退款原因')
    return
  }

  try {
    refundSubmitting.value = true

    const refundData = {
      userId: userStore.userId,
      orderId: parseInt(order.value.id),
      reason: refundForm.value.reason
    }

    const response = await refundApi.applyForRefund(refundData) as any

    if (response.data?.code === 200 || response.data?.code === 0 || response.code === 200) {
      ElMessage.success('退款申请提交成功，我们会尽快处理')
      refundDialogVisible.value = false
      loadOrderDetail()
    } else {
      ElMessage.error(response.data?.message || '退款申请提交失败')
    }
  } catch (error) {
    ElMessage.error('退款申请提交失败，请稍后重试')
  } finally {
    refundSubmitting.value = false
  }
}

// 图片上传前的验证
const beforeImageUpload = (file: any) => {
  const isJPG = file.type === 'image/jpeg' || file.type === 'image/png' || file.type === 'image/jpg'
  const isLt5M = file.size / 1024 / 1024 < 5

  if (!isJPG) {
    ElMessage.error('只能上传JPG/PNG格式的图片!')
    return false
  }
  if (!isLt5M) {
    ElMessage.error('图片大小不能超过5MB!')
    return false
  }
  return true
}

// 处理图片上传
const handleImageUpload = async (options: any) => {
  const { file, onSuccess, onError } = options
  const formData = new FormData()
  formData.append('file', file)

  try {
    const response = await request.post('/api/files/upload', formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })

    const fileUrl = response.data?.data || response.data
    if (fileUrl) {
      complaintForm.value.evidenceUrls.push(fileUrl)
      onSuccess(response)
      ElMessage.success('图片上传成功')
    } else {
      onError(new Error('图片上传失败'))
      ElMessage.error('图片上传失败')
    }
  } catch (error) {
    onError(error)
    ElMessage.error('图片上传失败')
  }
}

onMounted(() => {
  userStore.restoreState()
  loadOrderDetail()
})

onUnmounted(() => {
  if (countdownTimer.value) {
    clearInterval(countdownTimer.value)
  }
})

watch(
  () => userStore.isLoggedIn,
  (newValue) => {
    if (newValue) {
      loadOrderDetail()
    }
  }
)

watch(
  () => order.value.status,
  (newStatus) => {
    if (newStatus === 0) {
      updateCountdown()
      if (!countdownTimer.value) {
        countdownTimer.value = window.setInterval(updateCountdown, 1000)
      }
    } else {
      if (countdownTimer.value) {
        clearInterval(countdownTimer.value)
        countdownTimer.value = null
      }
    }
  }
)
</script>

<style scoped>
.order-detail {
  padding: 0;
}

.page-title {
  font-size: 24px;
  font-weight: bold;
  margin-bottom: 24px;
  color: #303133;
}

.order-card {
  margin-bottom: 24px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.order-info {
  padding: 16px 0;
}

.order-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.order-label {
  font-size: 14px;
  color: #606266;
}

.order-value {
  font-size: 14px;
  color: #303133;
}

.countdown-item {
  margin-top: 8px;
  padding-top: 8px;
  border-top: 1px solid #f0f0f0;
}

.countdown-value {
  font-size: 16px;
  font-weight: 500;
  color: #E6A23C;
}

.countdown-warning {
  color: #E6A23C !important;
}

.countdown-danger {
  color: #F56C6C !important;
  font-weight: bold !important;
}

.service-info {
  display: flex;
  gap: 16px;
  align-items: center;
}

.service-image {
  width: 100px;
  height: 100px;
  border-radius: 4px;
}

.service-details {
  flex: 1;
}

.service-title {
  font-size: 16px;
  font-weight: 500;
  margin-bottom: 8px;
  color: #303133;
}

.service-price {
  font-size: 18px;
  font-weight: bold;
  color: #F56C6C;
}

.contact-info {
  padding: 16px 0;
}

.contact-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.contact-label {
  font-size: 14px;
  color: #606266;
}

.contact-value {
  font-size: 14px;
  color: #303133;
}

.payment-info {
  padding: 16px 0;
}

.payment-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.payment-label {
  font-size: 14px;
  color: #606266;
}

.payment-value {
  font-size: 14px;
  color: #303133;
}

.payment-item.total {
  margin-top: 16px;
  padding-top: 16px;
  border-top: 1px solid #e8e8e8;
}

.total-value {
  font-size: 18px;
  font-weight: bold;
  color: #F56C6C;
}

.action-buttons {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  margin-top: 24px;
}

.evidence-upload {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.upload-icon {
  font-size: 24px;
  color: #909399;
}

.upload-tip {
  font-size: 12px;
  color: #909399;
}

.refund-amount {
  font-size: 18px;
  font-weight: bold;
  color: #E6A23C;
}

/* 评价对话框样式 */
.evaluate-form {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.evaluate-service-info {
  display: flex;
  gap: 16px;
  padding: 16px;
  background: #f5f7fa;
  border-radius: 8px;
}

.evaluate-service-image {
  width: 100px;
  height: 100px;
  border-radius: 8px;
  background: #e8e8e8;
}

.evaluate-service-detail {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: center;
  gap: 8px;
}

.evaluate-service-detail h3 {
  margin: 0;
  font-size: 16px;
  color: #303133;
}

.evaluate-price {
  font-size: 18px;
  font-weight: bold;
  color: #F56C6C;
}

.evaluate-rating {
  display: flex;
  align-items: center;
  gap: 12px;
}

.rating-label {
  font-size: 14px;
  color: #606266;
}

.evaluate-content {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.content-label {
  font-size: 14px;
  color: #606266;
}

@media (max-width: 768px) {
  .page-title {
    font-size: 20px;
  }

  .service-info {
    flex-direction: column;
    align-items: flex-start;
  }

  .action-buttons {
    flex-direction: column;
  }
}
</style>
