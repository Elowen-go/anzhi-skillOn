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
      </div>
    </el-card>
    
    <el-card class="service-card">
      <template #header>
        <div class="card-header">
          <span>服务信息</span>
        </div>
      </template>
      <div class="service-info">
        <el-image :src="order.serviceImage" fit="cover" class="service-image" />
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
      <el-button type="primary" size="large" v-if="order.status === 2" @click="handleEvaluate">评价</el-button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { orderApi } from '../../api/order'
import { serviceApi } from '../../api/service'
import { useUserStore } from '../../stores/user'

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
  createTime: '',
  payTime: '',
  serviceTime: '',
  contactName: '',
  contactPhone: '',
  serviceAddress: '',
  remark: '',
  paymentMethod: 0
})

// 加载状态


// 加载订单详情
const loadOrderDetail = async () => {
  try {
    // 检查用户是否登录
    if (!userStore.userId) {
      // 尝试从localStorage恢复状态
      userStore.restoreState()
      
      // 再次检查用户ID
      if (!userStore.userId) {
        // 用户未登录，显示默认数据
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
    
    const orderInfo = orderData.data.data || orderData.data
    if (!orderInfo) {
      ElMessage.error('订单不存在或已被删除')
      router.push('/user/orders')
      return
    }
    
    order.value = {
      id: orderInfo.id?.toString() || '',
      orderNo: orderInfo.orderNo || '',
      serviceName: orderInfo.serviceName || '',
      serviceImage: '', // 后端暂时没有这个字段
      price: orderInfo.price || 0,
      status: orderInfo.status || 0,
      createTime: orderInfo.createTime || orderInfo.createdAt || '',
      payTime: orderInfo.paymentTime || '',
      serviceTime: orderInfo.serviceTime || '',
      contactName: orderInfo.contactName || '',
      contactPhone: orderInfo.contactPhone || '',
      serviceAddress: orderInfo.serviceAddress || '',
      remark: orderInfo.remark || '',
      paymentMethod: orderInfo.paymentMethod || 0
    }
    
    // 获取服务图片
    if (orderInfo.serviceId) {
      try {
        const serviceData = await serviceApi.getServiceDetail(orderInfo.serviceId.toString()) as any
        if (serviceData && serviceData.data) {
          const serviceInfo = serviceData.data.data || serviceData.data
          if (serviceInfo) {
            order.value.serviceImage = serviceInfo.coverImage || ''
          }
        }
      } catch (error) {
        console.error('加载服务详情失败:', error)
      }
    }
  } catch (error) {
    console.error('加载订单详情失败:', error)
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
    0: 'danger',  // 待支付
    1: 'success', // 已支付
    2: 'warning', // 待接单
    3: 'warning', // 待服务
    4: 'success', // 服务中
    5: 'warning', // 待验收
    6: 'success', // 已完成
    7: 'danger',  // 售后中
    8: 'danger',  // 已退款
    9: 'danger'   // 已取消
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
const handleEvaluate = () => {
  router.push(`/user/order/${order.value.id}/evaluate`)
}

// 返回
const handleBack = () => {
  router.push('/user/orders')
}

onMounted(() => {
  // 从localStorage恢复用户状态
  userStore.restoreState()
  // 加载订单详情
  loadOrderDetail()
})

// 监听用户状态变化
watch(
  () => userStore.isLoggedIn,
  (newValue) => {
    if (newValue) {
      // 用户登录后，重新加载订单详情
      loadOrderDetail()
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

/* 响应式设计 */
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