<template>
  <div class="payment">
    <h1 class="page-title">订单支付</h1>
    
    <el-card class="order-card">
      <template #header>
        <div class="card-header">
          <span>订单信息</span>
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
      <div class="payment-methods">
        <el-radio-group v-model="paymentMethod">
          <el-radio label="1">
            <div class="payment-option">
              <el-icon class="payment-icon"><CreditCard /></el-icon>
              <span>银行卡支付</span>
            </div>
          </el-radio>
          <el-radio label="2">
            <div class="payment-option">
              <el-icon class="payment-icon"><Wallet /></el-icon>
              <span>微信支付</span>
            </div>
          </el-radio>
          <el-radio label="3">
            <div class="payment-option">
              <el-icon class="payment-icon"><Shop /></el-icon>
              <span>支付宝</span>
            </div>
          </el-radio>
        </el-radio-group>
      </div>
    </el-card>
    
    <div class="action-buttons">
      <el-button size="large" @click="handleCancel">取消支付</el-button>
      <el-button type="primary" size="large" @click="handlePay" :loading="loading">立即支付</el-button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { CreditCard, Wallet, Shop } from '@element-plus/icons-vue'
import { orderApi } from '../../api/order'

const router = useRouter()
const route = useRoute()

// 订单信息
const order = ref({
  id: '',
  orderNo: '',
  serviceName: '',
  price: 0,
  createTime: ''
})

// 支付方式
const paymentMethod = ref('1')

// 加载状态
const loading = ref(false)

// 加载订单详情
const loadOrderDetail = async () => {
  try {
    const orderId = route.query.orderId as string
    if (!orderId) {
      ElMessage.error('订单ID不存在')
      router.push('/user/orders')
      return
    }
    
    const orderData = await orderApi.getOrderDetail(orderId) as any
    console.log('订单详情响应:', orderData)
    
    if (!orderData || !orderData.data) {
      ElMessage.error('订单不存在或已被删除')
      router.push('/user/orders')
      return
    }
    
    let actualOrderData = orderData.data
    if (actualOrderData?.data) {
      actualOrderData = actualOrderData.data
    }
    
    order.value = {
      id: actualOrderData.id?.toString() || '',
      orderNo: actualOrderData.orderNo || '',
      serviceName: actualOrderData.serviceName || '',
      price: actualOrderData.price || 0,
      createTime: actualOrderData.createTime || actualOrderData.createdAt || ''
    }
  } catch (error) {
    console.error('加载订单详情失败:', error)
    ElMessage.error('加载订单详情失败')
  }
}

// 立即支付
const handlePay = async () => {
  loading.value = true
  try {
    const orderId = route.query.orderId as string
    if (!orderId) {
      ElMessage.error('订单ID不存在')
      router.push('/user/orders')
      return
    }
    
    // 调用支付API
    const response = await orderApi.payOrder(orderId, parseInt(paymentMethod.value)) as any
    console.log('支付响应:', response)
    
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
      // 跳转到订单详情页面
      router.push(`/user/order/${orderId}`)
    } else {
      ElMessage.error('支付失败')
    }
  } catch (error) {
    console.error('支付失败:', error)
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
})
</script>

<style scoped>
.payment {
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

.price {
  font-size: 18px;
  font-weight: bold;
  color: #F56C6C;
}

.payment-card {
  margin-bottom: 24px;
}

.payment-methods {
  padding: 16px 0;
}

.payment-option {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  border: 1px solid #e8e8e8;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.3s;
}

.payment-option:hover {
  border-color: #409EFF;
}

.payment-icon {
  font-size: 24px;
  color: #409EFF;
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
  
  .action-buttons {
    flex-direction: column;
  }
}
</style>