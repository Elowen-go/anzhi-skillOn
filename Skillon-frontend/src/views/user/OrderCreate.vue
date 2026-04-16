<template>
  <div class="order-create">
    <h1 class="page-title">创建订单</h1>
    
    <el-card class="order-card">
      <template #header>
        <div class="card-header">
          <span>服务信息</span>
        </div>
      </template>
      <div class="service-info">
        <el-image :src="service.image" fit="cover" class="service-image" />
        <div class="service-details">
          <h3 class="service-title">{{ service.title }}</h3>
          <div class="service-price">¥{{ service.price.toFixed(2) }}</div>
        </div>
      </div>
    </el-card>
    
    <el-card class="order-card">
      <template #header>
        <div class="card-header">
          <span>订单信息</span>
        </div>
      </template>
      <el-form :model="orderForm" label-width="120px">
        <el-form-item label="联系人">
          <el-input v-model="orderForm.contactName" placeholder="请输入联系人姓名" />
        </el-form-item>
        <el-form-item label="联系电话">
          <el-input v-model="orderForm.contactPhone" placeholder="请输入联系电话" />
        </el-form-item>
        <el-form-item label="服务地址">
          <el-input v-model="orderForm.serviceAddress" placeholder="请输入服务地址" />
        </el-form-item>
        <el-form-item label="服务时间">
          <el-date-picker
            v-model="orderForm.serviceTime"
            type="datetime"
            placeholder="请选择服务时间"
            format="YYYY-MM-DD HH:mm"
            value-format="YYYY-MM-DD HH:mm"
          />
        </el-form-item>
        <el-form-item label="备注">
          <el-input
            v-model="orderForm.remark"
            type="textarea"
            placeholder="请输入备注信息"
            rows="3"
          />
        </el-form-item>
      </el-form>
    </el-card>
    
    <el-card class="order-card">
      <template #header>
        <div class="card-header">
          <span>支付信息</span>
        </div>
      </template>
      <div class="payment-info">
        <div class="payment-item">
          <span class="payment-label">服务金额</span>
          <span class="payment-value">¥{{ service.price.toFixed(2) }}</span>
        </div>
        <div class="payment-item">
          <span class="payment-label">优惠</span>
          <span class="payment-value">¥0.00</span>
        </div>
        <div class="payment-item total">
          <span class="payment-label">应付金额</span>
          <span class="payment-value total-value">¥{{ service.price.toFixed(2) }}</span>
        </div>
      </div>
    </el-card>
    
    <div class="action-buttons">
      <el-button size="large" @click="handleCancel">取消</el-button>
      <el-button type="primary" size="large" @click="handleSubmit" :loading="loading">提交订单</el-button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { serviceApi } from '../../api/service'
import { orderApi } from '../../api/order'

const router = useRouter()
const route = useRoute()

// 服务信息
const service = ref({
  id: '',
  title: '',
  price: 0,
  image: '',
  merchantId: 1
})

// 订单表单
const orderForm = ref({
  contactName: '',
  contactPhone: '',
  serviceAddress: '',
  serviceTime: '',
  remark: ''
})

// 加载状态
const loading = ref(false)

// 从localStorage获取用户ID
const getUserId = () => {
  const userId = localStorage.getItem('userId')
  if (userId) {
    return parseInt(userId) || null
  }
  return null
}

// 加载服务详情
const loadServiceDetail = async () => {
  try {
    const serviceId = route.query.serviceId as string
    if (!serviceId) {
      ElMessage.error('服务ID不存在')
      router.push('/user/services')
      return
    }
    
    const serviceData = await serviceApi.getServiceDetail(serviceId) as any
    console.log('服务详情响应:', serviceData)
    
    if (!serviceData || !serviceData.data) {
      ElMessage.error('服务不存在或已被删除')
      router.push('/user/services')
      return
    }
    
    let actualServiceData = serviceData.data
    if (actualServiceData?.data) {
      actualServiceData = actualServiceData.data
    }
    service.value = {
      id: actualServiceData.id?.toString() || '',
      title: actualServiceData.title || '',
      price: actualServiceData.price || 0,
      image: actualServiceData.coverImage || '',
      merchantId: actualServiceData.merchantId || 1
    }
  } catch (error) {
    console.error('加载服务详情失败:', error)
    ElMessage.error('加载服务详情失败')
  }
}

// 提交订单
const handleSubmit = async () => {
  // 验证表单
  if (!orderForm.value.contactName) {
    ElMessage.error('请输入联系人姓名')
    return
  }
  if (!orderForm.value.contactPhone) {
    ElMessage.error('请输入联系电话')
    return
  }
  if (!orderForm.value.serviceAddress) {
    ElMessage.error('请输入服务地址')
    return
  }
  if (!orderForm.value.serviceTime) {
    ElMessage.error('请选择服务时间')
    return
  }
  
  const userId = getUserId()
  if (!userId) {
    ElMessage.error('请先登录')
    router.push('/login')
    return
  }
  
  loading.value = true
  try {
    // 创建订单
    // 转换serviceTime为后端需要的格式
    let serviceTime = orderForm.value.serviceTime
    if (serviceTime) {
      // 确保serviceTime是完整的日期时间格式，并且格式正确
      serviceTime = serviceTime.replace(' ', 'T') + ':00'
    }

    const orderData = {
      serviceId: Number(service.value.id),
      price: service.value.price,
      userId: userId,
      merchantId: service.value.merchantId || 1,
      contactName: orderForm.value.contactName,
      contactPhone: orderForm.value.contactPhone,
      serviceAddress: orderForm.value.serviceAddress,
      serviceTime: serviceTime,
      remark: orderForm.value.remark
    }
    
    const order = await orderApi.createOrder(orderData) as any
    console.log('订单创建响应:', order)
    
    let orderId = null
    if (order && order.data) {
      if (order.data.data && order.data.data.id) {
        orderId = order.data.data.id
      } else if (order.data.id) {
        orderId = order.data.id
      }
    }
    
    if (orderId) {
      ElMessage.success('订单创建成功')
      // 跳转到支付页面
      router.push(`/user/payment?orderId=${orderId}`)
    } else {
      ElMessage.error('订单创建失败')
    }
  } catch (error) {
    console.error('创建订单失败:', error)
    ElMessage.error('创建订单失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

// 取消
const handleCancel = () => {
  router.push('/user/services')
}

onMounted(() => {
  loadServiceDetail()
})
</script>

<style scoped>
.order-create {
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