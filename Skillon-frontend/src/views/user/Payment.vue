<template>
  <div class="payment">
    <h1 class="page-title">订单支付</h1>
    
    <el-card class="order-card">
      <template #header>
        <div class="card-header">
          <span>订单信息</span>
          <span v-if="!isExpired && countdown > 0" class="countdown">
            <span class="countdown-label">支付剩余时间：</span>
            <span class="countdown-time">{{ formatCountdown(countdown) }}</span>
          </span>
          <span v-else-if="isExpired" class="countdown expired">
            订单已过期
          </span>
        </div>
      </template>
      <div class="order-info">
        <div class="order-item">
          <span class="order-label">订单编号</span>
          <span class="order-value">{{ order.orderNo }}</span>
        </div>
        <div class="order-item">
          <span class="order-label">服务名称</span>
          <span class="order-value">{{ order.serviceName }}</span>
        </div>
        <div class="order-item">
          <span class="order-label">订单金额</span>
          <span class="order-value price">¥{{ order.price.toFixed(2) }}</span>
        </div>
        <div class="order-item">
          <span class="order-label">下单时间</span>
          <span class="order-value">{{ order.createTime }}</span>
        </div>
      </div>
    </el-card>
    
    <el-card class="payment-card">
      <template #header>
        <div class="card-header">
          <span>支付方式</span>
        </div>
      </template>
      <div class="payment-methods" v-loading="loadingPaymentMethods">
        <el-radio-group v-model="paymentMethod">
          <el-radio 
            v-for="method in paymentMethods" 
            :key="method.id" 
            :label="method.type?.toString() || '1'"
          >
            <div class="payment-option">
              <el-icon class="payment-icon">
                <CreditCard v-if="method.type === 3" />
                <Wallet v-else-if="method.type === 1" />
                <Shop v-else-if="method.type === 2" />
              </el-icon>
              <div class="payment-info">
                <span class="payment-name">{{ method.name }}</span>
                <div class="payment-type-row">
                  <span class="payment-type">{{ getPaymentTypeText(method.type) }}</span>
                  <span class="bank-name" v-if="method.bankName">{{ method.bankName }}</span>
                </div>
              </div>
            </div>
          </el-radio>
          <el-radio v-if="paymentMethods.length === 0" label="1">
            <div class="payment-option">
              <el-icon class="payment-icon"><Wallet /></el-icon>
              <span>微信支付</span>
            </div>
          </el-radio>
        </el-radio-group>
      </div>
    </el-card>
    
    <div class="action-buttons">
      <el-button size="large" @click="handleCancel">取消支付</el-button>
      <el-button 
        type="primary" 
        size="large" 
        @click="handlePay" 
        :loading="loading"
        :disabled="isExpired"
      >
        {{ isExpired ? '订单已过期' : '立即支付' }}
      </el-button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { CreditCard, Wallet, Shop } from '@element-plus/icons-vue'
import { orderApi } from '../../api/order'
import { paymentMethodApi } from '../../api/payment'
import { alipayApi } from '../../api/alipay'
import { getPendingPayments, rememberPendingPayment, rememberPaymentWindow, paymentResultLocation } from '../../utils/pendingPayment'

const router = useRouter()
const route = useRoute()

// 订单信息
const order = ref({
  id: '',
  orderNo: '',
  serviceName: '',
  price: 0,
  createTime: '',
  merchantId: ''
})

// 支付方式
const paymentMethod = ref('1')
const paymentMethods = ref<any[]>([])
const loadingPaymentMethods = ref(false)

// 加载状态
const loading = ref(false)

// 倒计时相关
const countdown = ref(1800) // 30分钟 = 1800秒
const isExpired = ref(false)
let timer: number | null = null

// 格式化倒计时
const formatCountdown = (seconds: number): string => {
  const hours = Math.floor(seconds / 3600)
  const minutes = Math.floor((seconds % 3600) / 60)
  const secs = seconds % 60
  
  if (hours > 0) {
    return `${hours.toString().padStart(2, '0')}:${minutes.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}`
  }
  return `${minutes.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}`
}

// 启动倒计时
const startCountdown = () => {
  timer = window.setInterval(() => {
    if (countdown.value > 0) {
      countdown.value--
    } else {
      isExpired.value = true
      if (timer) {
        clearInterval(timer)
        timer = null
      }
      ElMessage.warning('订单已过期，请重新下单')
    }
  }, 1000)
}

// 停止倒计时
const stopCountdown = () => {
  if (timer) {
    clearInterval(timer)
    timer = null
  }
}

// 计算剩余时间
const calculateRemainingTime = () => {
  if (!order.value.createTime) {
    countdown.value = 1800 // 默认30分钟
    return
  }
  
  const createTime = new Date(order.value.createTime).getTime()
  const now = Date.now()
  const elapsedSeconds = Math.floor((now - createTime) / 1000)
  const totalSeconds = 1800 // 30分钟
  const remaining = totalSeconds - elapsedSeconds
  
  if (remaining <= 0) {
    countdown.value = 0
    isExpired.value = true
  } else {
    countdown.value = remaining
    isExpired.value = false
  }
}

// 加载订单详情
const loadOrderDetail = async () => {
  try {
    const orderId = route.query.orderId as string
    if (!orderId) {
      ElMessage.error('订单ID不存在')
      router.push('/user/orders')
      return
    }

    if (getPendingPayments().includes(orderId)) {
      await router.replace(paymentResultLocation(orderId))
      return
    }
    
    const orderData = await orderApi.getOrderDetail(orderId) as any
    
    if (!orderData || !orderData.data) {
      ElMessage.error('订单不存在或已被删除')
      router.push('/user/orders')
      return
    }
    
    let actualOrderData = orderData.data
    if (actualOrderData?.data) {
      actualOrderData = actualOrderData.data
    }

    if (actualOrderData.status !== 0) {
      await router.replace(`/user/order/${orderId}`)
      return
    }
    
    order.value = {
      id: actualOrderData.id?.toString() || '',
      orderNo: actualOrderData.orderNo || '',
      serviceName: actualOrderData.serviceName || '',
      price: actualOrderData.price || 0,
      createTime: actualOrderData.createTime || actualOrderData.createdAt || '',
      merchantId: actualOrderData.merchantId ? String(actualOrderData.merchantId) : ''
    }
    
    // 计算剩余时间
    calculateRemainingTime()
    
    // 加载商家支付方式
    if (order.value.merchantId) {
      await loadMerchantPaymentMethods()
    }
  } catch (error) {
    ElMessage.error('加载订单详情失败')
  }
}

// 加载商家支付方式
const loadMerchantPaymentMethods = async () => {
  if (!order.value.merchantId) {
    return
  }
  
  loadingPaymentMethods.value = true
  try {
    const response = await paymentMethodApi.getPaymentMethods(order.value.merchantId) as any
    
    if (response?.data) {
      let actualData = response.data.data || response.data
      
      if (Array.isArray(actualData)) {
        // 只筛选启用的支付方式
        paymentMethods.value = actualData.filter((method: any) => method.status === 1)
        
        // 默认选择第一个支付方式
        if (paymentMethods.value.length > 0) {
          paymentMethod.value = paymentMethods.value[0].type?.toString() || '1'
        }
      }
    }
  } catch (error) {
  } finally {
    loadingPaymentMethods.value = false
  }
}

// 获取支付类型文本
const getPaymentTypeText = (type: number) => {
  switch (type) {
    case 1:
      return '微信支付'
    case 2:
      return '支付宝'
    case 3:
      return '银行卡'
    default:
      return '其他'
  }
}

// 立即支付
const handlePay = async () => {
  // 检查订单是否过期
  if (isExpired.value) {
    ElMessage.error('订单已过期，请重新下单')
    router.push('/user/orders')
    return
  }
  
  loading.value = true
  let cashier: Window | null = null
  try {
    const orderId = route.query.orderId as string
    if (!orderId) {
      ElMessage.error('订单ID不存在')
      router.push('/user/orders')
      return
    }
    
    // 如果是支付宝支付，调用支付宝接口
    if (paymentMethod.value === '2') {
      if (getPendingPayments().includes(orderId)) {
        await router.replace(paymentResultLocation(orderId))
        return
      }
      // Open synchronously during the click so popup blockers can allow the cashier.
      const target = `skillon-alipay-${orderId}-${Date.now()}`
      cashier = window.open('', target)
      const { data } = await alipayApi.createPayment(orderId)
      const container = document.createElement('div')
      container.innerHTML = data
      const form = container.querySelector('form')
      if (!form) throw new Error('支付表单解析失败')
      rememberPendingPayment(orderId)
      form.target = cashier && !cashier.closed ? target : '_self'
      document.body.appendChild(container)
      form.submit()
      container.remove()
      if (cashier && !cashier.closed) {
        rememberPaymentWindow(orderId, cashier)
        await router.replace(paymentResultLocation(orderId))
      }
    } else {
      // 其他支付方式，调用普通支付API
      const response = await orderApi.payOrder(orderId, parseInt(paymentMethod.value)) as any
      
      let result = false
      if (response && response.data) {
        if (response.data.data) {
          result = !!response.data.data
        } else {
          result = !!response.data
        }
      }
      
      if (result) {
        ElMessage.success('支付成功')
        router.push(`/user/order/${orderId}`)
      } else {
        ElMessage.error('支付失败')
      }
    }
  } catch (error) {
    cashier?.close()
    ElMessage.error('支付失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

// 取消支付
const handleCancel = () => {
  router.push('/user/orders')
}

onMounted(() => {
  loadOrderDetail()
  startCountdown()
  window.addEventListener('pageshow', recoverPayment)
  window.addEventListener('focus', recoverPayment)
})

const recoverPayment = () => {
  const orderId = route.query.orderId as string
  if (orderId && getPendingPayments().includes(orderId)) {
    void router.replace(paymentResultLocation(orderId))
  }
}

onUnmounted(() => {
  stopCountdown()
  window.removeEventListener('pageshow', recoverPayment)
  window.removeEventListener('focus', recoverPayment)
})
</script>

<style scoped>
.payment {
  padding: 20px;
  background: #EBE5DF;
  min-height: 100vh;
  max-width: 1200px;
  margin: 0 auto;
}

.page-title {
  font-size: 24px;
  font-weight: 600;
  margin-bottom: 24px;
  color: #4A4238;
}

.order-card,
.payment-card {
  margin-bottom: 24px;
  background: #EBE5DF !important;
  border-radius: 20px !important;
  box-shadow: 6px 6px 12px #cdc7c0, -6px -6px 12px #ffffff !important;
  border: 1px solid rgba(255, 255, 255, 0.3) !important;
}

.order-card :deep(.el-card__header),
.payment-card :deep(.el-card__header) {
  background: #EBE5DF !important;
  padding: 20px 24px !important;
  border-bottom: 2px dashed rgba(205, 199, 192, 0.5) !important;
}

.order-card :deep(.el-card__body),
.payment-card :deep(.el-card__body) {
  background: #EBE5DF !important;
  padding: 24px !important;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-header span {
  color: #4A4238;
  font-weight: 600;
  font-size: 16px;
}

.countdown {
  font-size: 14px;
  color: #E6A23C !important;
}

.countdown-label {
  margin-right: 4px;
  color: #E6A23C !important;
}

.countdown-time {
  font-weight: bold;
  color: #F56C6C !important;
  font-size: 18px !important;
}

.countdown.expired {
  color: #F56C6C;
  font-weight: bold;
}

.order-info {
  padding: 0;
}

.order-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 0;
  border-bottom: 1px dashed rgba(205, 199, 192, 0.5);
}

.order-item:last-child {
  border-bottom: none;
}

.order-label {
  font-size: 14px;
  color: #857F79;
}

.order-value {
  font-size: 14px;
  color: #4A4238;
  font-weight: 500;
}

.price {
  font-size: 20px;
  font-weight: bold;
  color: #D4A373;
}

.payment-methods {
  padding: 0;
}

.payment-option {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 14px 16px;
  background: #EBE5DF;
  border: 1px solid rgba(255, 255, 255, 0.3);
  border-radius: 16px;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 3px 3px 6px #cdc7c0, -3px -3px 6px #ffffff;
  min-width: 200px;
}

.payment-option:hover {
  box-shadow: 4px 4px 8px #cdc7c0, -4px -4px 8px #ffffff;
}

:deep(.el-radio-group) {
  display: flex;
  flex-direction: row;
  width: 100%;
  gap: 16px;
  flex-wrap: wrap;
}

:deep(.el-radio) {
  width: auto;
  display: flex !important;
  align-items: center !important;
  height: auto !important;
  margin-right: 0 !important;
}

:deep(.el-radio__label) {
  color: #4A4238 !important;
  padding-left: 8px;
  flex: 1;
  display: flex;
  align-items: center;
}

:deep(.el-radio.is-checked .payment-option) {
  box-shadow: inset 2px 2px 4px #cdc7c0, inset -2px -2px 4px #ffffff;
  border-color: #D4A373;
}

:deep(.el-radio__input.is-checked .el-radio__inner) {
  background: #D4A373 !important;
  border-color: #D4A373 !important;
}

:deep(.el-radio__inner) {
  background: #EBE5DF !important;
  border-color: #cdc7c0 !important;
  box-shadow: inset 1px 1px 2px #cdc7c0, inset -1px -1px 2px #ffffff;
}

.payment-icon {
  font-size: 24px;
  color: #D4A373;
  flex-shrink: 0;
}

.payment-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.payment-name {
  font-size: 14px;
  font-weight: 500;
  color: #4A4238;
}

.payment-type-row {
  display: flex;
  gap: 8px;
  align-items: center;
}

.payment-type {
  font-size: 12px;
  color: #857F79;
}

.bank-name {
  font-size: 12px;
  color: #857F79;
}

.action-buttons {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  margin-top: 24px;
}

.action-buttons .el-button {
  background: #EBE5DF !important;
  border: none !important;
  border-radius: 12px !important;
  color: #4A4238 !important;
  box-shadow: 3px 3px 6px #cdc7c0, -3px -3px 6px #ffffff !important;
  transition: all 0.3s ease !important;
  padding: 12px 28px !important;
  font-size: 15px !important;
}

.action-buttons .el-button:hover {
  color: #D4A373 !important;
  box-shadow: 4px 4px 8px #cdc7c0, -4px -4px 8px #ffffff !important;
}

.action-buttons .el-button:active {
  box-shadow: inset 2px 2px 4px #cdc7c0, inset -2px -2px 4px #ffffff !important;
}

.action-buttons .el-button--primary {
  background: #D4A373 !important;
  color: #fff !important;
  box-shadow: 4px 4px 8px #c4a078, -4px -4px 8px #e8c49a !important;
}

.action-buttons .el-button--primary:hover {
  background: #b58658 !important;
  box-shadow: 6px 6px 12px #bba693, -6px -6px 12px #f5dbb5 !important;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .page-title {
    font-size: 20px;
  }
  
  .action-buttons {
    flex-direction: column;
  }
}
</style>
