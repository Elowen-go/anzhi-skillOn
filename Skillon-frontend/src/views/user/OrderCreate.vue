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
          <el-image :src="getImageUrl(service.image)" fit="cover" class="service-image" />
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
          <el-button link type="primary" @click="showCouponDialog = true">
            {{ selectedCoupon ? '更换优惠券' : '选择优惠券' }}
          </el-button>
        </div>
      </template>
      <div class="coupon-selection" @click="showCouponDialog = true" style="cursor: pointer;">
        <div v-if="selectedCoupon" class="selected-coupon">
          <div class="coupon-info">
            <span class="coupon-name">{{ selectedCoupon.coupon?.name || '优惠券' }}</span>
            <span class="coupon-value">
              {{ selectedCoupon.coupon?.type === 1 ? '减¥' + selectedCoupon.coupon.value : (selectedCoupon.coupon?.value * 10).toFixed(1) + '折' }}
            </span>
          </div>
          <button class="neumorphic-btn small" @click.stop="removeCoupon">不使用</button>
        </div>
        <div v-else class="no-coupon">
          <span>暂未选择优惠券</span>
          <el-icon><ArrowRight /></el-icon>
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
      <div v-loading="loadingCoupons || loadingMerchantCoupons" class="coupon-dialog">
        <!-- 已领取的优惠券（可选择） -->
        <template v-if="availableCoupons.length > 0">
          <div class="coupon-section-label">已领取的优惠券</div>
          <div class="coupon-list">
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
        </template>
        
        <!-- 商家可领取的优惠券 -->
        <template v-if="merchantCoupons.length > 0">
          <div class="coupon-section-label" :class="{ 'section-margin': availableCoupons.length > 0 }">可领取的优惠券</div>
          <div class="coupon-list">
            <div 
              v-for="coupon in merchantCoupons" 
              :key="coupon.id"
              class="coupon-item"
            >
              <div class="coupon-left">
                <div class="coupon-value">
                  <span class="coupon-type">{{ coupon.type === 1 ? '¥' : '' }}</span>
                  <span class="coupon-amount">{{ coupon.type === 1 ? coupon.value : ((coupon.value || 0) * 10).toFixed(1) }}</span>
                  <span class="coupon-unit">{{ coupon.type === 1 ? '满减券' : '折' }}</span>
                </div>
                <div class="coupon-condition">
                  满{{ coupon.minOrderAmount || 0 }}可用
                </div>
              </div>
              <div class="coupon-right">
                <div class="coupon-name">{{ coupon.name || '优惠券' }}</div>
                <div v-if="claimedCouponIds.has(coupon.id)" class="coupon-claimed">已领取</div>
              </div>
              <el-button
                size="small"
                class="claim-btn"
                :disabled="claimedCouponIds.has(coupon.id)"
                @click="handleClaimCoupon(coupon)"
                :loading="claimingId === coupon.id"
              >
                {{ claimedCouponIds.has(coupon.id) ? '已领取' : '领取' }}
              </el-button>
            </div>
          </div>
        </template>
        
        <!-- 完全没有优惠券 -->
        <el-empty v-if="availableCoupons.length === 0 && merchantCoupons.length === 0" description="暂无可用优惠券"></el-empty>
      </div>
      <template #footer>
        <el-button @click="showCouponDialog = false">取消</el-button>
        <el-button type="primary" @click="confirmCoupon" :disabled="availableCoupons.length === 0 && !selectedCouponId">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, watch, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Check, ArrowRight } from '@element-plus/icons-vue'
import { serviceApi } from '../../api/service'
import { orderApi } from '../../api/order'
import { userCouponApi } from '../../api/userCoupon'
import { marketingApi } from '../../api/marketing'
import { getImageUrl } from '../../utils/url'
import type { Id } from '../../types'

const router = useRouter()
const route = useRoute()

const loading = ref(false)
const showCouponDialog = ref(false)
const loadingCoupons = ref(false)

// 服务数据
const service = ref({
  id: '',
  title: '',
  price: 0,
  image: '',
  merchantId: ''
})

// 订单表单
const orderForm = ref({
  contactName: '',
  contactPhone: '',
  serviceAddress: '',
  serviceTime: '',
  remark: ''
})

// 优惠券相关
interface UserCoupon {
  id: string | number
  userId: string | number
  couponId: string | number
  coupon?: any
}

const availableCoupons = ref<UserCoupon[]>([])
const allCoupons = ref<Map<Id, any>>(new Map())
const selectedCoupon = ref<any>(null)
const selectedCouponId = ref<string | number | null>(null)
const merchantCoupons = ref<any[]>([])
const claimedCouponIds = ref<Set<string | number>>(new Set())
const loadingMerchantCoupons = ref(false)
const claimingId = ref<string | number | null>(null)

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
const getUserId = (): string | null => {
  const userId = localStorage.getItem('userId')
  if (userId) {
    return userId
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
      merchantId: actualServiceData.merchantId?.toString() || ''
    }
  } catch (error) {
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
    
    if (response?.data) {
      let actualData = response.data.data || response.data
      
      if (Array.isArray(actualData)) {
        // 只筛选未使用且满足条件的优惠券
        const unusedCoupons = actualData.filter((uc: any) => uc.status === 0)
        claimedCouponIds.value = new Set(
          actualData
            .map((uc: any) => uc.couponId)
            .filter((couponId: string | number | undefined) => couponId !== undefined && couponId !== null)
        )
        
        // 加载每个优惠券的详情
        for (const userCoupon of unusedCoupons) {
          await loadCouponDetail(userCoupon)
        }
        
        // 过滤出适用于当前商家/服务的优惠券
        availableCoupons.value = unusedCoupons.filter((uc: any) => {
          if (!uc.coupon) return false
          // 如果优惠券是当前商家的，或者没有商家限制，则可用
          return String(uc.coupon.merchantId) === String(service.value.merchantId)
        })
        
      }
    }
  } catch (error) {
  } finally {
    loadingCoupons.value = false
  }
}

// 加载商家可领取的优惠券
const loadMerchantCoupons = async () => {
  loadingMerchantCoupons.value = true
  try {
    const response = await marketingApi.coupon.getAvailableCouponsByMerchantId(service.value.merchantId) as any
    if (response?.data) {
      let data = response.data.data || response.data
      if (Array.isArray(data)) {
        const now = new Date()
        merchantCoupons.value = data.filter((coupon: any) => {
          // 过滤已过期的优惠券
          if (coupon.status !== 2) return false
          if (coupon.startTime && new Date(coupon.startTime) > now) return false
          if (coupon.endTime && new Date(coupon.endTime) <= now) return false
          return !claimedCouponIds.value.has(coupon.id)
        })
      }
    }
  } catch (error) {
  } finally {
    loadingMerchantCoupons.value = false
  }
}

// 领取优惠券
const handleClaimCoupon = async (coupon: any) => {
  const userId = getUserId()
  if (!userId) {
    ElMessage.warning('请先登录')
    return
  }
  
  if (claimedCouponIds.value.has(coupon.id)) {
    ElMessage.info('这张优惠券已经领取过了')
    return
  }

  claimingId.value = coupon.id
  try {
    const response = await userCouponApi.claimCoupon(userId, coupon.id) as any
    if (response?.data) {
      ElMessage.success('领取成功')
      claimedCouponIds.value = new Set([...claimedCouponIds.value, coupon.id])
      // 从可领取列表中移除
      merchantCoupons.value = merchantCoupons.value.filter((c: any) => c.id !== coupon.id)
      // 重新加载用户优惠券，这样刚领取的会出现在已领取列表
      await loadAvailableCoupons()
    } else {
      ElMessage.error('领取失败')
    }
  } catch (error) {
    ElMessage.error('领取失败')
  } finally {
    claimingId.value = null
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
        }
      }
      
      // 存储到缓存
      allCoupons.value.set(userCoupon.couponId, couponData)
      userCoupon.coupon = couponData
    }
  } catch (error) {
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
      serviceId: service.value.id,
      contactName: orderForm.value.contactName,
      contactPhone: orderForm.value.contactPhone,
      serviceAddress: orderForm.value.serviceAddress,
      serviceTime: serviceTime,
      remark: orderForm.value.remark,
      userCouponId: selectedCoupon.value?.id || null
    }
    
    const response = await orderApi.createOrder(orderData) as any
    
    if (response?.data) {
      let result = response.data
      if (result.data) {
        result = result.data
      }
      
      if (result.id) {
        ElMessage.success('订单创建成功')
        router.push(`/user/orders`)
      } else {
        ElMessage.success('订单创建成功')
        router.push('/user/orders')
      }
    } else {
      ElMessage.error('订单创建失败')
    }
  } catch (error) {
    ElMessage.error('订单创建失败')
  } finally {
    loading.value = false
  }
}

// 取消
const handleCancel = () => {
  router.back()
}

// 打开优惠券对话框时，加载商家可领取的优惠券
watch(showCouponDialog, async (val) => {
  if (val) {
    // 先加载用户已领取记录，再筛选商家优惠券，避免请求并发导致重复显示
    await loadAvailableCoupons()
    await loadMerchantCoupons()
  }
})

onMounted(async () => {
  await loadServiceDetail()
  await loadAvailableCoupons()
})
</script>

<style scoped>
.order-create {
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

.order-card {
  margin-bottom: 24px;
  background: #EBE5DF !important;
  border-radius: 20px !important;
  box-shadow: 6px 6px 12px #cdc7c0, -6px -6px 12px #ffffff !important;
  border: 1px solid rgba(255, 255, 255, 0.3) !important;
}

.order-card :deep(.el-card__header) {
  background: #EBE5DF !important;
  padding: 20px 24px !important;
  border-bottom: 2px dashed rgba(205, 199, 192, 0.5) !important;
}

.order-card :deep(.el-card__body) {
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

.card-header .el-button {
  color: #D4A373 !important;
  font-weight: 500;
}

.service-info {
  display: flex;
  gap: 24px;
}

.service-image {
  width: 200px;
  height: 150px;
  border-radius: 16px;
  box-shadow: 4px 4px 8px #cdc7c0, -4px -4px 8px #ffffff;
}

.service-details {
  flex: 1;
}

.service-title {
  font-size: 20px;
  font-weight: 600;
  margin-bottom: 12px;
  color: #4A4238;
}

.service-price {
  font-size: 24px;
  font-weight: bold;
  color: #D4A373;
}

/* 表单样式 */
.order-card :deep(.el-form-item__label) {
  color: #4A4238 !important;
  font-weight: 500;
}

.order-card :deep(.el-input__wrapper),
.order-card :deep(.el-textarea__inner) {
  background: #EBE5DF !important;
  box-shadow: inset 3px 3px 6px #cdc7c0, inset -3px -3px 6px #ffffff !important;
  border: none !important;
  border-radius: 12px !important;
  color: #4A4238 !important;
}

.order-card :deep(.el-input__inner) {
  background: transparent !important;
  color: #4A4238 !important;
}

.order-card :deep(.el-textarea__inner) {
  min-height: 80px !important;
}

.order-card :deep(.el-date-editor) {
  background: #EBE5DF !important;
  border-radius: 12px !important;
  box-shadow: inset 3px 3px 6px #cdc7c0, inset -3px -3px 6px #ffffff !important;
  border: none !important;
}

/* 优惠券选择 */
.coupon-selection {
  padding: 16px;
  background: #EBE5DF;
  border-radius: 16px;
  box-shadow: inset 3px 3px 6px #cdc7c0, inset -3px -3px 6px #ffffff;
  transition: all 0.3s ease;
}

.coupon-selection:hover {
  box-shadow: inset 4px 4px 8px #cdc7c0, inset -4px -4px 8px #ffffff;
}

.no-coupon .el-icon {
  font-size: 18px;
  color: #857F79;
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
  color: #4A4238;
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
  color: #857F79;
}

.no-coupon .el-button {
  color: #D4A373 !important;
}

/* 支付信息 */
.payment-info {
  padding: 0;
}

.payment-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 0;
  border-bottom: 1px dashed rgba(205, 199, 192, 0.5);
}

.payment-item:last-child,
.payment-item:nth-last-child(2) {
  border-bottom: none;
}

.payment-item.total {
  border-top: 2px dashed rgba(205, 199, 192, 0.5);
  border-bottom: none !important;
  margin-top: 12px;
  padding-top: 16px;
}

.payment-label {
  font-size: 14px;
  color: #857F79;
}

.payment-value {
  font-size: 16px;
  font-weight: 500;
  color: #4A4238;
}

.payment-value.discount {
  color: #67C23A;
}

.payment-value.total-value {
  font-size: 20px;
  font-weight: bold;
  color: #D4A373;
}

/* 操作按钮 */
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

/* 优惠券对话框 */
.coupon-dialog {
  min-height: 300px;
}

:deep(.el-dialog) {
  background: #EBE5DF !important;
  border-radius: 20px !important;
  box-shadow: 10px 10px 30px #b8b2ac, -10px -10px 30px #ffffff !important;
}

:deep(.el-dialog__header) {
  background: #EBE5DF !important;
  border-bottom: 1px solid rgba(205, 199, 192, 0.3) !important;
  padding: 20px 24px !important;
  margin-right: 0 !important;
}

:deep(.el-dialog__title) {
  color: #4A4238 !important;
  font-weight: 600 !important;
}

:deep(.el-dialog__body) {
  background: #EBE5DF !important;
  padding: 20px 24px !important;
}

:deep(.el-dialog__footer) {
  background: #EBE5DF !important;
  border-top: 1px solid rgba(205, 199, 192, 0.3) !important;
  padding: 16px 24px 24px !important;
}

:deep(.el-dialog__footer .el-button) {
  background: #EBE5DF !important;
  border: none !important;
  border-radius: 12px !important;
  color: #4A4238 !important;
  box-shadow: 3px 3px 6px #cdc7c0, -3px -3px 6px #ffffff !important;
  padding: 10px 24px !important;
}

:deep(.el-dialog__footer .el-button:hover) {
  color: #D4A373 !important;
  box-shadow: 4px 4px 8px #cdc7c0, -4px -4px 8px #ffffff !important;
}

:deep(.el-dialog__footer .el-button--primary) {
  background: #D4A373 !important;
  color: #fff !important;
  box-shadow: 4px 4px 8px #c4a078, -4px -4px 8px #e8c49a !important;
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
  background: #EBE5DF;
  border-radius: 16px;
  cursor: pointer;
  transition: all 0.3s ease;
  position: relative;
  box-shadow: 4px 4px 8px #cdc7c0, -4px -4px 8px #ffffff;
  border: 1px solid rgba(255, 255, 255, 0.3);
}

.coupon-item:hover {
  transform: translateY(-2px);
  box-shadow: 6px 6px 12px #cdc7c0, -6px -6px 12px #ffffff;
}

.coupon-item.selected {
  box-shadow: inset 3px 3px 6px #cdc7c0, inset -3px -3px 6px #ffffff;
  border-color: #D4A373;
}

.coupon-left {
  flex: 0 0 120px;
  display: flex;
  flex-direction: column;
  align-items: center;
  padding-right: 16px;
  border-right: 2px dashed rgba(205, 199, 192, 0.5);
}

.coupon-value {
  display: flex;
  align-items: baseline;
  margin-bottom: 4px;
}

.coupon-type {
  font-size: 14px;
  font-weight: bold;
  color: #D4A373;
}

.coupon-amount {
  font-size: 24px;
  font-weight: bold;
  color: #D4A373;
  margin: 0 2px;
}

.coupon-unit {
  font-size: 12px;
  color: #D4A373;
}

.coupon-condition {
  font-size: 11px;
  color: #857F79;
}

.coupon-right {
  flex: 1;
}

.coupon-name {
  font-size: 14px;
  font-weight: 500;
  color: #4A4238;
  margin-bottom: 4px;
}

.coupon-merchant {
  font-size: 12px;
  color: #857F79;
}

.coupon-section-label {
  font-size: 14px;
  font-weight: 600;
  color: #4A4238;
  margin-bottom: 12px;
  padding: 8px 12px;
  background: rgba(212, 163, 115, 0.08);
  border-radius: 10px;
}

.coupon-section-label.section-margin {
  margin-top: 20px;
}

.claim-btn {
  background: #D4A373 !important;
  border: none !important;
  border-radius: 10px !important;
  color: #fff !important;
  box-shadow: 3px 3px 6px #c4a078, -3px -3px 6px #e8c49a !important;
  font-size: 13px !important;
  padding: 8px 16px !important;
  flex-shrink: 0;
}

.claim-btn:hover {
  background: #b58658 !important;
  box-shadow: 4px 4px 8px #bba693, -4px -4px 8px #f5dbb5 !important;
}

.check-icon {
  font-size: 20px;
  color: #D4A373;
}

:deep(.el-empty__description) {
  color: #857F79;
}

/* 新拟态按钮 */
.neumorphic-btn {
  background: #EBE5DF;
  border: none;
  border-radius: 12px;
  color: #4A4238;
  box-shadow: 3px 3px 6px #cdc7c0, -3px -3px 6px #ffffff;
  transition: all 0.3s ease;
  padding: 12px 28px;
  font-size: 15px;
  cursor: pointer;
}

.neumorphic-btn:hover {
  color: #D4A373;
  box-shadow: 4px 4px 8px #cdc7c0, -4px -4px 8px #ffffff;
}

.neumorphic-btn:active {
  box-shadow: inset 2px 2px 4px #cdc7c0, inset -2px -2px 4px #ffffff;
}

.neumorphic-btn.small {
  padding: 6px 14px;
  font-size: 13px;
  border-radius: 10px;
}


</style>
