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
          <span>选择优惠券</span>
          <el-button link type="primary" @click="showCouponDialog = true" v-if="availableCoupons.length > 0">
            {{ selectedCoupon ? '更换优惠券' : '选择优惠券' }}
          </el-button>
        </div>
      </template>
      <div class="coupon-selection">
        <div v-if="selectedCoupon" class="selected-coupon">
          <div class="coupon-info">
            <span class="coupon-name">{{ selectedCoupon.coupon?.name || '优惠券' }}</span>
            <span class="coupon-value">
              {{ selectedCoupon.coupon?.type === 1 ? '减¥' + selectedCoupon.coupon.value : (selectedCoupon.coupon?.value * 10).toFixed(1) + '折' }}
            </span>
          </div>
          <el-button type="danger" size="small" @click="removeCoupon">不使用</el-button>
        </div>
        <div v-else class="no-coupon">
          <span>暂未选择优惠券</span>
          <el-button link type="primary" @click="showCouponDialog = true" v-if="availableCoupons.length > 0">
            点击选择
          </el-button>
        </div>
      </div>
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
          <span class="payment-value discount">-¥{{ discountAmount.toFixed(2) }}</span>
        </div>
        <div class="payment-item total">
          <span class="payment-label">应付金额</span>
          <span class="payment-value total-value">¥{{ actualPrice.toFixed(2) }}</span>
        </div>
      </div>
    </el-card>
    
    <div class="action-buttons">
      <el-button size="large" @click="handleCancel">取消</el-button>
      <el-button type="primary" size="large" @click="handleSubmit" :loading="loading">提交订单</el-button>
    </div>
    
    <!-- 优惠券选择对话框 -->
    <el-dialog v-model="showCouponDialog" title="选择优惠券" width="600px">
      <div v-loading="loadingCoupons" class="coupon-dialog">
        <el-empty v-if="availableCoupons.length === 0" description="暂无可用优惠券"></el-empty>
        
        <div v-else class="coupon-list">
          <div 
            v-for="userCoupon in availableCoupons" 
            :key="userCoupon.id"
            class="coupon-item"
            :class="{ selected: selectedCouponId === userCoupon.id }"
            @click="selectCoupon(userCoupon)"
          >
            <div class="coupon-left">
              <div class="coupon-value">
                <span class="coupon-type">{{ userCoupon.coupon?.type === 1 ? '¥' : '' }}</span>
                <span class="coupon-amount">{{ userCoupon.coupon?.type === 1 ? userCoupon.coupon?.value : ((userCoupon.coupon?.value || 0) * 10).toFixed(1) }}</span>
                <span class="coupon-unit">{{ userCoupon.coupon?.type === 1 ? '满减券' : '折' }}</span>
              </div>
              <div class="coupon-condition">
                满{{ userCoupon.coupon?.minOrderAmount || 0 }}可用
              </div>
            </div>
            <div class="coupon-right">
              <div class="coupon-name">{{ userCoupon.coupon?.name || '优惠券' }}</div>
              <div class="coupon-merchant">
                来自: {{ userCoupon.coupon?.merchantName || '平台优惠券' }}
              </div>
            </div>
            <el-icon v-if="selectedCouponId === userCoupon.id" class="check-icon"><Check /></el-icon>
          </div>
        </div>
      </div>
      <template #footer>
        <el-button @click="showCouponDialog = false">取消</el-button>
        <el-button type="primary" @click="confirmCoupon">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Check } from '@element-plus/icons-vue'
import { serviceApi } from '../../api/service'
import { orderApi } from '../../api/order'
import { userCouponApi } from '../../api/userCoupon'
import { marketingApi } from '../../api/marketing'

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
const loadingCoupons = ref(false)

// 优惠券相关
const showCouponDialog = ref(false)
const availableCoupons = ref<any[]>([])
const selectedCouponId = ref<number | null>(null)
const selectedCoupon = ref<any>(null)
const allCoupons = ref<Map<number, any>>(new Map())

// 计算优惠金额
const discountAmount = computed(() => {
  if (!selectedCoupon.value || !selectedCoupon.value.coupon) {
    return 0
  }
  
  const coupon = selectedCoupon.value.coupon
  const price = service.value.price
  
  // 检查是否满足最低消费金额
  if (price < (coupon.minOrderAmount || 0)) {
    return 0
  }
  
  // 计算优惠金额
  if (coupon.type === 1) {
    // 满减券
    return Math.min(coupon.value || 0, price)
  } else {
    // 折扣券
    return price * (1 - (coupon.value || 1))
  }
})

// 计算实际应付金额
const actualPrice = computed(() => {
  return Math.max(0, service.value.price - discountAmount.value)
})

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

// 加载可用优惠券
const loadAvailableCoupons = async () => {
  const userId = getUserId()
  if (!userId) {
    return
  }
  
  loadingCoupons.value = true
  try {
    const response = await userCouponApi.getUserCoupons(userId) as any
    console.log('用户优惠券响应:', response)
    
    if (response?.data) {
      let actualData = response.data.data || response.data
      
      if (Array.isArray(actualData)) {
        // 只筛选未使用且满足条件的优惠券
        const unusedCoupons = actualData.filter((uc: any) => uc.status === 0)
        
        // 加载每个优惠券的详情
        for (const userCoupon of unusedCoupons) {
          await loadCouponDetail(userCoupon)
        }
        
        // 过滤出适用于当前商家/服务的优惠券
        availableCoupons.value = unusedCoupons.filter((uc: any) => {
          if (!uc.coupon) return false
          // 如果优惠券是当前商家的，或者没有商家限制，则可用
          return uc.coupon.merchantId === service.value.merchantId
        })
        
        console.log('可用优惠券:', availableCoupons.value)
      }
    }
  } catch (error) {
    console.error('加载优惠券失败:', error)
  } finally {
    loadingCoupons.value = false
  }
}

// 加载优惠券详情
const loadCouponDetail = async (userCoupon: any) => {
  try {
    // 尝试从缓存获取
    if (allCoupons.value.has(userCoupon.couponId)) {
      userCoupon.coupon = allCoupons.value.get(userCoupon.couponId)
      return
    }
    
    // 获取优惠券详情
    const response = await marketingApi.coupon.getCouponDetail(userCoupon.couponId) as any
    console.log('优惠券详情响应:', response)
    
    if (response?.data) {
      let couponData = response.data.data || response.data
      
      // 获取商家名称
      if (couponData.merchantId) {
        try {
          const merchantResponse = await marketingApi.merchant.getMerchantById(couponData.merchantId) as any
          if (merchantResponse?.data) {
            const merchantData = merchantResponse.data.data || merchantResponse.data
            couponData.merchantName = merchantData.merchantName || merchantData.name || '未知商家'
          }
        } catch (err) {
          console.error('获取商家信息失败:', err)
        }
      }
      
      // 存储到缓存
      allCoupons.value.set(userCoupon.couponId, couponData)
      userCoupon.coupon = couponData
    }
  } catch (error) {
    console.error('加载优惠券详情失败:', error)
  }
}

// 选择优惠券
const selectCoupon = (userCoupon: any) => {
  selectedCouponId.value = userCoupon.id
}

// 确认选择优惠券
const confirmCoupon = () => {
  if (selectedCouponId.value) {
    selectedCoupon.value = availableCoupons.value.find(uc => uc.id === selectedCouponId.value)
  }
  showCouponDialog.value = false
}

// 移除优惠券
const removeCoupon = () => {
  selectedCoupon.value = null
  selectedCouponId.value = null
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
      price: actualPrice.value, // 使用优惠后的价格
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
      // 如果使用了优惠券，标记优惠券已使用
      if (selectedCoupon.value) {
        try {
          await userCouponApi.useCoupon(selectedCoupon.value.id, orderId)
          console.log('优惠券使用成功')
        } catch (error) {
          console.error('优惠券使用失败:', error)
        }
      }
      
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
  loadServiceDetail().then(() => {
    loadAvailableCoupons()
  })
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

.service-info {
  display: flex;
  gap: 24px;
}

.service-image {
  width: 200px;
  height: 150px;
  border-radius: 8px;
}

.service-details {
  flex: 1;
}

.service-title {
  font-size: 20px;
  font-weight: 500;
  margin-bottom: 12px;
  color: #303133;
}

.service-price {
  font-size: 24px;
  font-weight: bold;
  color: #F56C6C;
}

.coupon-selection {
  padding: 16px;
  border: 1px dashed #d9d9d9;
  border-radius: 8px;
}

.selected-coupon {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.coupon-info {
  display: flex;
  gap: 16px;
  align-items: center;
}

.coupon-name {
  font-size: 14px;
  font-weight: 500;
  color: #303133;
}

.coupon-value {
  font-size: 16px;
  font-weight: bold;
  color: #67C23A;
}

.no-coupon {
  display: flex;
  justify-content: space-between;
  align-items: center;
  color: #909399;
}

.payment-info {
  padding: 16px;
}

.payment-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 0;
  border-bottom: 1px solid #f0f0f0;
}

.payment-item:last-child {
  border-bottom: none;
}

.payment-item.total {
  border-top: 2px solid #303133;
  margin-top: 12px;
  padding-top: 16px;
}

.payment-label {
  font-size: 14px;
  color: #606266;
}

.payment-value {
  font-size: 16px;
  font-weight: 500;
  color: #303133;
}

.payment-value.discount {
  color: #67C23A;
}

.payment-value.total-value {
  font-size: 20px;
  font-weight: bold;
  color: #F56C6C;
}

.action-buttons {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  margin-top: 24px;
}

.coupon-dialog {
  min-height: 300px;
}

.coupon-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.coupon-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px;
  border: 2px solid #e8e8e8;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
  position: relative;
}

.coupon-item:hover {
  border-color: #409EFF;
}

.coupon-item.selected {
  border-color: #409EFF;
  background-color: #ecf5ff;
}

.coupon-left {
  flex: 0 0 120px;
  display: flex;
  flex-direction: column;
  align-items: center;
  padding-right: 16px;
  border-right: 1px dashed #d9d9d9;
}

.coupon-value {
  display: flex;
  align-items: baseline;
  margin-bottom: 4px;
}

.coupon-type {
  font-size: 14px;
  font-weight: bold;
  color: #67C23A;
}

.coupon-amount {
  font-size: 24px;
  font-weight: bold;
  color: #67C23A;
  margin: 0 2px;
}

.coupon-unit {
  font-size: 12px;
  color: #67C23A;
}

.coupon-condition {
  font-size: 11px;
  color: #909399;
}

.coupon-right {
  flex: 1;
}

.coupon-name {
  font-size: 14px;
  font-weight: 500;
  color: #303133;
  margin-bottom: 4px;
}

.coupon-merchant {
  font-size: 12px;
  color: #909399;
}

.check-icon {
  position: absolute;
  top: 8px;
  right: 8px;
  font-size: 20px;
  color: #409EFF;
}

@media (max-width: 768px) {
  .service-info {
    flex-direction: column;
  }
  
  .service-image {
    width: 100%;
    height: 200px;
  }
  
  .coupon-item {
    flex-direction: column;
    align-items: flex-start;
  }
  
  .coupon-left {
    border-right: none;
    border-bottom: 1px dashed #d9d9d9;
    padding-right: 0;
    padding-bottom: 12px;
    margin-bottom: 12px;
    width: 100%;
  }
}
</style>
