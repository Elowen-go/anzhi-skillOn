<template>
  <div class="order-detail">
    <div class="page-header">
      <h1 class="page-title">订单详情</h1>
      <button class="neumorphic-btn small" @click="handleBack">
        <i class="el-icon"><svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 1024 1024"><path fill="currentColor" d="M224 480h640a32 32 0 1 1 0 64H224a32 32 0 0 1 0-64z"/><path fill="currentColor" d="m237.248 512 265.408 265.344a32 32 0 0 1-45.312 45.312l-288-288a32 32 0 0 1 0-45.312l288-288a32 32 0 1 1 45.312 45.312z"/></svg></i>
        返回
      </button>
    </div>

    <div class="neumorphic-card order-card">
      <div class="card-header">
        <span class="card-title">订单信息</span>
        <el-tag :type="getStatusType(order.status)">{{ getStatusText(order.status) }}</el-tag>
      </div>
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
    </div>

    <div v-if="order.status === ORDER_STATUS.AFTER_SALE && refundRecord" class="neumorphic-card refund-progress-card">
      <div class="card-header">
        <span class="card-title">退款申请进度</span>
        <el-tag :type="refundProgressType">{{ refundProgressText }}</el-tag>
      </div>
      <div class="refund-progress-content">
        <div><strong>申请原因</strong><span>{{ refundRecord.reason || '未填写' }}</span></div>
        <div><strong>商家反馈</strong><span>{{ merchantFeedbackText }}</span></div>
        <div v-if="refundRecord.processingNotes"><strong>平台处理</strong><span>{{ refundRecord.processingNotes }}</span></div>
        <small>退款申请由平台审核。此流程更新的是平台订单状态，不会自动发起支付渠道退款。</small>
      </div>
    </div>

    <div class="neumorphic-card service-card">
      <div class="card-header">
        <span class="card-title">服务信息</span>
      </div>
      <div class="service-info">
        <div class="service-image-wrapper">
          <el-image :src="getImageUrl(order.serviceImage)" fit="cover" class="service-image" />
        </div>
        <div class="service-details">
          <h3 class="service-title">{{ order.serviceName }}</h3>
          <div class="service-price">¥{{ order.price.toFixed(2) }}</div>
        </div>
      </div>
    </div>

    <div class="neumorphic-card contact-card">
      <div class="card-header">
        <span class="card-title">联系信息</span>
      </div>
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
    </div>

    <div class="neumorphic-card payment-card">
      <div class="card-header">
        <span class="card-title">支付信息</span>
      </div>
      <div class="payment-info">
        <div class="payment-item">
          <span class="payment-label">服务金额</span>
          <span class="payment-value">¥{{ (order.originalPrice ?? order.price).toFixed(2) }}</span>
        </div>
        <div class="payment-item">
          <span class="payment-label">优惠</span>
          <span class="payment-value discount">-¥{{ (order.discountAmount ?? 0).toFixed(2) }}</span>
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
    </div>

    <div class="action-buttons">
      <button class="neumorphic-btn" @click="handleBack">返回</button>
      <button class="neumorphic-btn primary" v-if="order.status === 0" @click="handlePay">立即支付</button>
      <button class="neumorphic-btn" v-if="order.status === 0" @click="router.push(paymentResultLocation(String(order.id)))">查询支付宝支付结果</button>
      <button class="neumorphic-btn primary" v-if="canEvaluateOrder(order)" @click="handleEvaluate">评价</button>
      <button class="neumorphic-btn disabled" v-else-if="order.status === ORDER_STATUS.COMPLETED && order.isEvaluated" disabled>已评价</button>
      <button class="neumorphic-btn warning" v-if="order.status === ORDER_STATUS.COMPLETED" @click="showRefundDialog">申请退款</button>
      <button class="neumorphic-btn danger" v-if="[1, 2, 3, 4, 5, 6].includes(order.status)" @click="showComplaintDialog">投诉</button>
    </div>

    <!-- 投诉对话框 -->
    <el-dialog v-model="complaintDialogVisible" title="提交投诉" width="500px" class="neumorphic-dialog">
      <div class="dialog-content">
        <div class="dialog-form-item">
          <span class="dialog-label">订单编号</span>
          <span class="dialog-value">{{ order.orderNo }}</span>
        </div>
        <div class="dialog-form-item">
          <span class="dialog-label">服务名称</span>
          <span class="dialog-value">{{ order.serviceName }}</span>
        </div>
        <div class="dialog-form-item required">
          <span class="dialog-label">投诉原因</span>
          <el-input
            v-model="complaintForm.content"
            type="textarea"
            :rows="4"
            placeholder="请详细描述您投诉的原因..."
            maxlength="500"
            show-word-limit
            class="neumorphic-textarea"
          />
        </div>
        <div class="dialog-form-item">
          <span class="dialog-label">证据材料</span>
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
        </div>
      </div>
      <template #footer>
        <div class="dialog-footer">
          <button class="neumorphic-btn" @click="complaintDialogVisible = false">取消</button>
          <button class="neumorphic-btn danger" @click="submitComplaint" :disabled="submitting">提交投诉</button>
        </div>
      </template>
    </el-dialog>

    <!-- 退款对话框 -->
    <el-dialog v-model="refundDialogVisible" title="申请退款" width="500px" class="neumorphic-dialog">
      <div class="dialog-content">
        <div class="dialog-form-item">
          <span class="dialog-label">订单编号</span>
          <span class="dialog-value">{{ order.orderNo }}</span>
        </div>
        <div class="dialog-form-item">
          <span class="dialog-label">服务名称</span>
          <span class="dialog-value">{{ order.serviceName }}</span>
        </div>
        <div class="dialog-form-item">
          <span class="dialog-label">退款金额</span>
          <span class="refund-amount">¥{{ order.price.toFixed(2) }}</span>
        </div>
        <div class="dialog-form-item required">
          <span class="dialog-label">退款原因</span>
          <el-input
            v-model="refundForm.reason"
            type="textarea"
            :rows="4"
            placeholder="请详细描述您申请退款的原因..."
            maxlength="500"
            show-word-limit
            class="neumorphic-textarea"
          />
        </div>
      </div>
      <template #footer>
        <div class="dialog-footer">
          <button class="neumorphic-btn" @click="refundDialogVisible = false">取消</button>
          <button class="neumorphic-btn warning" @click="submitRefund" :disabled="refundSubmitting">提交退款申请</button>
        </div>
      </template>
    </el-dialog>

    <!-- 评价对话框 -->
    <el-dialog v-model="evaluateDialogVisible" title="评价服务" width="500px" class="neumorphic-dialog">
      <div class="dialog-content">
        <div class="evaluate-service-info">
          <div class="evaluate-image-wrapper">
            <el-image :src="getImageUrl(order.serviceImage)" fit="cover" class="evaluate-service-image" />
          </div>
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
            text-color="#D4A373"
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
            class="neumorphic-textarea"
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
        <div class="dialog-footer">
          <button class="neumorphic-btn" @click="evaluateDialogVisible = false">取消</button>
          <button class="neumorphic-btn primary" @click="handleSubmitEvaluate">提交评价</button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, watch, onUnmounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { orderApi } from '../../api/order'
import { canEvaluateOrder, ORDER_STATUS, ORDER_STATUS_TEXT, ORDER_STATUS_TYPE } from '../../constants/orderStatus'
import { serviceApi } from '../../api/service'
import { complaintApi } from '../../api/complaint'
import { refundApi } from '../../api/refund'
import { evaluationApi } from '../../api/evaluation'
import request from '../../api/request'
import { useUserStore } from '../../stores/user'
import { getImageUrl } from '../../utils/url'
import { paymentResultLocation } from '../../utils/pendingPayment'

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
  originalPrice: 0,
  discountAmount: 0,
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
const refundRecord = ref<any>(null)
const refundProgressText = computed(() => {
  if (!refundRecord.value) return '加载中'
  if (refundRecord.value.status === 1) return '平台已通过'
  if (refundRecord.value.status === 2) return '平台已驳回'
  if (refundRecord.value.merchantStatus === 1) return '商家已同意，待平台审核'
  if (refundRecord.value.merchantStatus === 2) return '商家有异议，待平台审核'
  return '待商家反馈'
})
const refundProgressType = computed(() => refundRecord.value?.status === 1 ? 'success' : refundRecord.value?.status === 2 ? 'info' : 'warning')
const merchantFeedbackText = computed(() => {
  if (!refundRecord.value || refundRecord.value.merchantStatus === 0) return '等待商家反馈'
  if (refundRecord.value.merchantStatus === 1) return '商家同意退款'
  if (refundRecord.value.merchantStatus === 2) return `商家提出异议：${refundRecord.value.merchantNotes || '未填写说明'}`
  return '暂无反馈'
})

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
      originalPrice: orderInfoData.originalPrice ?? orderInfoData.price ?? 0,
      discountAmount: orderInfoData.discountAmount ?? 0,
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

    refundRecord.value = null
    if (order.value.status === ORDER_STATUS.AFTER_SALE) {
      try {
        const refundResponse: any = await refundApi.getByOrderId(order.value.id)
        refundRecord.value = refundResponse.data?.data || refundResponse.data || null
      } catch {
        refundRecord.value = null
      }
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
  return ORDER_STATUS_TEXT[status] || '未知状态'
}

// 获取订单状态类型
const getStatusType = (status: number) => {
  return ORDER_STATUS_TYPE[status] || 'info'
}

// 获取支付方式文本
const getPaymentMethodText = (method: number) => {
  const methodMap: Record<number, string> = {
    0: '未支付',
    1: '微信支付',
    2: '支付宝支付',
    3: '银行卡支付'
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
  if (!canEvaluateOrder(order.value)) {
    ElMessage.warning('仅已完成且未评价的订单可以评价')
    return
  }
  resetEvaluateForm()
  evaluateDialogVisible.value = true
}

// 提交评价
const handleSubmitEvaluate = async () => {
  if (!canEvaluateOrder(order.value)) {
    ElMessage.warning('仅已完成且未评价的订单可以评价')
    return
  }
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
      targetUserId: orderInfo.value?.merchantId || orderInfo.value?.merchant_id || '',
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
      orderId: order.value.id,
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
  window.addEventListener('focus', loadOrderDetail)
  window.addEventListener('pageshow', loadOrderDetail)
})

onUnmounted(() => {
  window.removeEventListener('focus', loadOrderDetail)
  window.removeEventListener('pageshow', loadOrderDetail)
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
.refund-progress-content { display: grid; gap: 12px; color: #5d554b; }
.refund-progress-content > div { display: grid; grid-template-columns: 100px minmax(0, 1fr); gap: 12px; line-height: 1.6; }
.refund-progress-content strong { color: #8a735b; font-weight: 600; }
.refund-progress-content small { color: #8c8379; line-height: 1.6; }
@media (max-width: 600px) {
  .refund-progress-content > div { grid-template-columns: 1fr; gap: 3px; }
}
.order-detail {
  padding: 20px;
  background: #EBE5DF;
  min-height: 100vh;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.page-title {
  font-size: 28px;
  font-weight: 700;
  color: #4A4238;
  margin: 0;
  letter-spacing: 1px;
}

/* ===== 新拟态卡片 ===== */
.neumorphic-card {
  background: #EBE5DF;
  border-radius: 20px;
  box-shadow: 12px 12px 24px #d1ccc5, -8px -8px 16px #ffffff;
  padding: 24px;
  margin-bottom: 20px;
}

/* ===== 卡片头部 ===== */
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 16px;
  border-bottom: 2px dashed #d4cec7;
}

.card-title {
  font-size: 18px;
  font-weight: 600;
  color: #4A4238;
}

/* ===== 订单信息 ===== */
.order-info {
  padding: 8px 0;
}

.order-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 14px;
  padding: 8px 0;
  border-bottom: 1px dashed #d4cec7;
}

.order-item:last-child {
  border-bottom: none;
  margin-bottom: 0;
}

.order-label {
  font-size: 14px;
  color: #8b7f72;
  font-weight: 500;
}

.order-value {
  font-size: 14px;
  color: #4A4238;
  font-weight: 500;
}

.countdown-item {
  background: #f5f0eb;
  border-radius: 12px;
  padding: 12px 16px;
  margin-top: 8px;
}

.countdown-value {
  font-size: 16px;
  font-weight: 600;
  color: #E6A23C;
}

.countdown-warning {
  color: #E6A23C !important;
}

.countdown-danger {
  color: #F56C6C !important;
  font-weight: bold !important;
}

/* ===== 服务信息 ===== */
.service-info {
  display: flex;
  gap: 16px;
  align-items: center;
}

.service-image-wrapper {
  width: 100px;
  height: 100px;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: inset 2px 2px 4px #d1ccc5, inset -2px -2px 4px #ffffff;
  padding: 4px;
}

.service-image {
  width: 100%;
  height: 100%;
  border-radius: 12px;
  object-fit: cover;
}

.service-details {
  flex: 1;
}

.service-title {
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 8px;
  color: #4A4238;
}

.service-price {
  font-size: 20px;
  font-weight: 700;
  color: #D4A373;
}

/* ===== 联系信息 ===== */
.contact-info {
  padding: 8px 0;
}

.contact-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 14px;
  padding: 8px 0;
  border-bottom: 1px dashed #d4cec7;
}

.contact-item:last-child {
  border-bottom: none;
  margin-bottom: 0;
}

.contact-label {
  font-size: 14px;
  color: #8b7f72;
  font-weight: 500;
}

.contact-value {
  font-size: 14px;
  color: #4A4238;
  font-weight: 500;
}

/* ===== 支付信息 ===== */
.payment-info {
  padding: 8px 0;
}

.payment-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 14px;
  padding: 8px 0;
  border-bottom: 1px dashed #d4cec7;
}

.payment-item:last-child {
  border-bottom: none;
  margin-bottom: 0;
}

.payment-item.total {
  border-top: 2px dashed #d4cec7;
  border-bottom: none;
  padding-top: 16px;
  margin-top: 8px;
}

.payment-label {
  font-size: 14px;
  color: #8b7f72;
  font-weight: 500;
}

.payment-value {
  font-size: 14px;
  color: #4A4238;
  font-weight: 500;
}

.payment-value.discount {
  color: #67C23A;
}

.total-value {
  font-size: 20px;
  font-weight: 700;
  color: #D4A373;
}

/* ===== 新拟态按钮 ===== */
.neumorphic-btn {
  background: #EBE5DF;
  border: none;
  border-radius: 12px;
  padding: 12px 28px;
  font-size: 14px;
  font-weight: 600;
  color: #4A4238;
  cursor: pointer;
  box-shadow: 6px 6px 12px #d1ccc5, -4px -4px 8px #ffffff;
  transition: all 0.2s ease;
  display: inline-flex;
  align-items: center;
  gap: 6px;
}

.neumorphic-btn:hover {
  color: #D4A373;
  box-shadow: 8px 8px 16px #d1ccc5, -6px -6px 12px #ffffff;
}

.neumorphic-btn:active {
  box-shadow: inset 4px 4px 8px #d1ccc5, inset -2px -2px 4px #ffffff;
  color: #D4A373;
}

.neumorphic-btn.small {
  padding: 8px 16px;
  font-size: 13px;
  border-radius: 10px;
}

.neumorphic-btn.primary {
  background: linear-gradient(145deg, #D4A373, #c49363);
  color: #fff;
  box-shadow: 6px 6px 12px #c49363, -4px -4px 8px #e6b585;
}

.neumorphic-btn.primary:hover {
  box-shadow: 8px 8px 16px #c49363, -6px -6px 12px #e6b585;
}

.neumorphic-btn.primary:active {
  box-shadow: inset 4px 4px 8px #b8895e, inset -2px -2px 4px #e0b080;
}

.neumorphic-btn.warning {
  background: linear-gradient(145deg, #E6A23C, #d4912e);
  color: #fff;
  box-shadow: 6px 6px 12px #d4912e, -4px -4px 8px #f0b050;
}

.neumorphic-btn.warning:hover {
  box-shadow: 8px 8px 16px #d4912e, -6px -6px 12px #f0b050;
}

.neumorphic-btn.danger {
  background: linear-gradient(145deg, #F56C6C, #e05a5a);
  color: #fff;
  box-shadow: 6px 6px 12px #e05a5a, -4px -4px 8px #ff8080;
}

.neumorphic-btn.danger:hover {
  box-shadow: 8px 8px 16px #e05a5a, -6px -6px 12px #ff8080;
}

.neumorphic-btn.disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.neumorphic-btn .el-icon {
  font-size: 16px;
  display: inline-flex;
  align-items: center;
}

.neumorphic-btn .el-icon svg {
  width: 16px;
  height: 16px;
}

/* ===== 操作按钮 ===== */
.action-buttons {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  margin-top: 24px;
  padding-top: 20px;
  border-top: 2px dashed #d4cec7;
}

/* ===== 对话框 ===== */
:deep(.neumorphic-dialog) {
  background: #EBE5DF !important;
}

:deep(.neumorphic-dialog .el-overlay-dialog) {
  background: rgba(74, 66, 56, 0.5) !important;
}

:deep(.neumorphic-dialog .el-dialog) {
  background: #EBE5DF !important;
  border-radius: 20px;
  box-shadow: 12px 12px 24px #d1ccc5, -8px -8px 16px #ffffff;
}

:deep(.neumorphic-dialog .el-dialog__header) {
  border-bottom: 2px dashed #d4cec7;
  margin-right: 0;
  padding: 20px 24px;
  background: #EBE5DF !important;
}

:deep(.neumorphic-dialog .el-dialog__title) {
  color: #4A4238;
  font-weight: 600;
  font-size: 18px;
}

:deep(.neumorphic-dialog .el-dialog__body) {
  padding: 24px;
  background: #EBE5DF !important;
}

:deep(.neumorphic-dialog .el-dialog__footer) {
  border-top: 2px dashed #d4cec7;
  padding: 16px 24px;
  background: #EBE5DF !important;
}

.dialog-content {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.dialog-form-item {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.dialog-form-item.required .dialog-label::after {
  content: ' *';
  color: #F56C6C;
}

.dialog-label {
  font-size: 14px;
  color: #8b7f72;
  font-weight: 500;
}

.dialog-value {
  font-size: 14px;
  color: #4A4238;
  font-weight: 500;
}

.refund-amount {
  font-size: 18px;
  font-weight: 700;
  color: #D4A373;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

/* ===== 文本域 ===== */
.neumorphic-textarea :deep(.el-textarea__inner) {
  background: #EBE5DF;
  border: none;
  border-radius: 12px;
  box-shadow: inset 3px 3px 6px #d1ccc5, inset -2px -2px 4px #ffffff;
  color: #4A4238;
  padding: 12px;
}

.neumorphic-textarea :deep(.el-textarea__inner:focus) {
  box-shadow: inset 3px 3px 6px #d1ccc5, inset -2px -2px 4px #ffffff;
}

.neumorphic-textarea :deep(.el-input__count) {
  background: transparent !important;
  color: #a69b8d;
}

/* ===== 评价服务信息 ===== */
.evaluate-service-info {
  display: flex;
  gap: 16px;
  padding: 16px;
  background: #f5f0eb;
  border-radius: 16px;
  box-shadow: inset 2px 2px 4px #d1ccc5, inset -2px -2px 4px #ffffff;
}

.evaluate-image-wrapper {
  width: 80px;
  height: 80px;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 2px 2px 4px #d1ccc5, -2px -2px 4px #ffffff;
}

.evaluate-service-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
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
  color: #4A4238;
  font-weight: 600;
}

.evaluate-price {
  font-size: 18px;
  font-weight: 700;
  color: #D4A373;
}

.evaluate-rating {
  display: flex;
  align-items: center;
  gap: 12px;
}

.rating-label {
  font-size: 14px;
  color: #8b7f72;
  font-weight: 500;
}

.evaluate-content {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.content-label {
  font-size: 14px;
  color: #8b7f72;
  font-weight: 500;
}

.evaluate-images {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.evaluate-image-tip {
  font-size: 12px;
  color: #a69b8d;
}

/* ===== 上传 ===== */
.evidence-upload {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.upload-icon {
  font-size: 24px;
  color: #a69b8d;
}

.upload-tip {
  font-size: 12px;
  color: #a69b8d;
}

/* ===== 响应式 ===== */
@media (max-width: 768px) {
  .page-title {
    font-size: 22px;
  }

  .service-info {
    flex-direction: column;
    align-items: flex-start;
  }

  .action-buttons {
    flex-direction: column;
  }

  .action-buttons .neumorphic-btn {
    width: 100%;
    justify-content: center;
  }
}
</style>
