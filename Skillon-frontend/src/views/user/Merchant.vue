<template>
  <div class="merchant-page">
    <el-skeleton v-if="loading" style="width: 100%">
      <template #template>
        <el-skeleton-item variant="p" style="height: 200px; margin-bottom: 24px" />
        <el-skeleton-item variant="p" style="height: 150px; margin-bottom: 24px" />
        <el-skeleton-item variant="p" style="height: 300px" />
      </template>
    </el-skeleton>
    
    <template v-else>
      <!-- 商家信息 -->
      <el-card class="merchant-info-card">
        <div class="merchant-header">
          <el-avatar :size="128" :src="merchant.avatar" class="merchant-avatar" />
          <div class="merchant-details">
            <h1 class="merchant-name">{{ merchant.name }}</h1>
            <div class="merchant-stats">
              <span class="stat-item">服务数: {{ merchant.serviceCount }}</span>
              <span class="stat-item">好评率: {{ merchant.rating }}%</span>
              <span class="stat-item">入驻时间: {{ merchant.joinTime }}</span>
            </div>
            <div class="merchant-description">{{ merchant.description }}</div>
            
            <!-- 店铺地址 -->
            <div class="merchant-address" v-if="merchant.address">
              <el-icon><Location /></el-icon>
              <span>{{ merchant.address }}</span>
            </div>
            
            <!-- 营业时间直接放在商家信息里 -->
            <div class="merchant-business-hours" v-if="merchant.businessHours && merchant.businessHours.length > 0">
              <div class="hours-title-inline">
                <el-icon><Clock /></el-icon>
                营业时间
              </div>
              <div class="business-hours-inline">
                <div class="hours-item-inline" v-for="(day, index) in merchant.businessHours" :key="index">
                  <span class="day-name-inline">{{ day.name }}</span>
                  <span class="hours-content-inline">
                    <el-tag :type="day.isOpen ? 'success' : 'info'" size="small">
                      {{ day.isOpen ? '营业' : '休息' }}
                    </el-tag>
                    <span class="time-range-inline" v-if="day.isOpen">
                      {{ day.startTime }} - {{ day.endTime }}
                    </span>
                  </span>
                </div>
              </div>
            </div>
            
            <!-- 投诉商家按钮 -->
            <div class="merchant-actions">
              <el-button type="danger" @click="handleComplaintMerchant" size="small">
                <el-icon><Warning /></el-icon>
                投诉商家
              </el-button>
            </div>
          </div>
        </div>
      </el-card>
      
      <!-- 店铺公告 -->
      <el-card class="announcement-card" v-if="merchant.announcement">
        <template #header>
          <div class="card-header">
            <span class="announcement-title">
              <el-icon><Bell /></el-icon>
              店铺公告
            </span>
          </div>
        </template>
        <div class="announcement-content">{{ merchant.announcement }}</div>
      </el-card>
      
      <!-- 优惠券领取 -->
      <el-card class="coupons-card" v-if="coupons.length > 0">
        <template #header>
          <div class="card-header">
            <span class="coupons-title">
              <el-icon><Tickets /></el-icon>
              优惠券
            </span>
            <span class="coupons-tip">点击领取优惠券</span>
          </div>
        </template>
        <div class="coupons-list">
          <div class="coupon-item" v-for="coupon in coupons" :key="coupon.id">
            <div class="coupon-left">
              <div class="coupon-value">
                <span class="coupon-type">{{ coupon.type === 1 ? '¥' : '' }}</span>
                <span class="coupon-amount">{{ coupon.type === 1 ? coupon.value : (coupon.value * 10).toFixed(1) }}</span>
                <span class="coupon-unit">{{ coupon.type === 1 ? '满减券' : '折' }}</span>
              </div>
              <div class="coupon-condition">
                满{{ coupon.minOrderAmount }}可用
              </div>
            </div>
            <div class="coupon-right">
              <div class="coupon-name">{{ coupon.name }}</div>
              <div class="coupon-time">
                {{ formatCouponTime(coupon) }}
              </div>
              <el-button 
                :type="hasClaimedCoupons.has(coupon.id) ? 'info' : (isCouponAvailable(coupon) ? 'primary' : 'info')" 
                size="small" 
                :disabled="hasClaimedCoupons.has(coupon.id) || !isCouponAvailable(coupon)"
                @click="handleClaimCoupon(coupon.id)"
                :loading="claimingCouponId === coupon.id"
              >
                {{ hasClaimedCoupons.has(coupon.id) ? '已领取' : (isCouponAvailable(coupon) ? '立即领取' : '已抢光') }}
              </el-button>
            </div>
          </div>
        </div>
      </el-card>
      
      <!-- 服务列表 -->
      <el-card class="services-card">
        <template #header>
          <div class="card-header">
            <span>商家服务</span>
          </div>
        </template>
        <div class="services-list">
          <div class="service-item" v-for="service in services" :key="service.id">
            <el-image :src="service.coverImage" fit="cover" class="service-image" />
            <div class="service-info">
              <h3 class="service-title">{{ service.title }}</h3>
              <div class="service-price">¥{{ service.price.toFixed(2) }}</div>
              <div class="service-tags">
                <el-tag size="small" v-for="tag in service.tags" :key="tag">{{ tag }}</el-tag>
              </div>
              <div class="service-stats">
                <span class="sales">销量: {{ service.orderCount }}</span>
                <span class="rating">评分: {{ service.rating }}</span>
              </div>
              <el-button type="primary" class="view-service" @click="handleViewService(service.id)">
                查看详情
              </el-button>
            </div>
          </div>
        </div>
      </el-card>
    </template>
    
    <!-- 投诉商家弹窗 -->
    <el-dialog v-model="complaintDialogVisible" title="投诉商家" width="500px">
      <el-form :model="complaintForm" label-width="80px">
        <el-form-item label="投诉内容">
          <el-input
            v-model="complaintForm.content"
            type="textarea"
            :rows="4"
            placeholder="请详细描述您的投诉内容"
          />
        </el-form-item>
        <el-form-item label="证据上传">
          <el-upload
            action="/api/files/upload"
            :on-success="(response) => {
              if (response.data) {
                complaintForm.evidence = response.data
              }
            }"
            :on-error="() => ElMessage.error('上传失败')"
            :limit="1"
            :auto-upload="true"
            list-type="picture"
            :preview-src-list="[complaintForm.evidence]"
          >
            <el-button type="primary">
              <el-icon><Upload /></el-icon>
              上传图片
            </el-button>
          </el-upload>
          <div class="el-upload__tip">支持上传图片作为证据</div>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="complaintDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitComplaint" :loading="complaintLoading">
            提交投诉
          </el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, reactive } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElDialog, ElForm, ElFormItem, ElInput, ElUpload, ElButton, ElIcon } from 'element-plus'
import { Bell, Clock, Location, Tickets, Warning, Upload } from '@element-plus/icons-vue'
import { merchantApi } from '../../api/merchant'
import { serviceApi } from '../../api/service'
import { evaluationApi } from '../../api/evaluation'
import { marketingApi } from '../../api/marketing'
import { userCouponApi } from '../../api/userCoupon'
import { complaintApi } from '../../api/complaint'

const route = useRoute()
const router = useRouter()

// 商家信息
const merchant = ref({
  id: '',
  name: '',
  avatar: '',
  description: '',
  serviceCount: 0,
  rating: 0,
  joinTime: '',
  announcement: '',
  address: '',
  businessHours: [] as Array<{
    name: string
    startTime: string
    endTime: string
    isOpen: boolean
  }>
})

// 服务列表
const services = ref([] as any[])

// 优惠券列表
const coupons = ref<any[]>([])
const hasClaimedCoupons = reactive(new Set<number>())
const claimingCouponId = ref<number | null>(null)

// 加载状态
const loading = ref(true)

// 投诉弹窗
const complaintDialogVisible = ref(false)
const complaintForm = reactive({
  content: '',
  evidence: ''
})
const complaintLoading = ref(false)



// 获取用户ID
const getUserId = () => {
  const userId = localStorage.getItem('userId')
  if (userId) {
    return parseInt(userId) || null
  }
  return null
}

// 格式化优惠券时间
const formatCouponTime = (coupon: any) => {
  if (coupon.startTime && coupon.endTime) {
    const start = new Date(coupon.startTime).toLocaleDateString('zh-CN')
    const end = new Date(coupon.endTime).toLocaleDateString('zh-CN')
    return `${start} - ${end}`
  }
  return '永久有效'
}

// 检查优惠券是否可领取
const isCouponAvailable = (coupon: any): boolean => {
  const now = new Date()
  
  // 1. 状态必须是进行中
  if (coupon.status !== 2) return false
  
  // 2. 检查是否还有库存
  if (coupon.quantity != null && coupon.usedQuantity != null) {
    if (coupon.usedQuantity >= coupon.quantity) return false
  }
  
  // 3. 检查是否在有效期内
  if (coupon.startTime && new Date(coupon.startTime) > now) return false
  if (coupon.endTime && new Date(coupon.endTime) < now) return false
  
  return true
}

// 加载商家信息
const loadMerchantInfo = async () => {
  try {
    loading.value = true
    const id = route.params.id as string
    
    // 调用API获取商家信息
    const merchantData = await merchantApi.getMerchantById(Number(id)) as any
    console.log('商家信息响应:', merchantData)
    
    if (merchantData?.data) {
      let actualMerchantData = merchantData.data
      if (actualMerchantData?.data) {
        actualMerchantData = actualMerchantData.data
      }
      
      // 处理商家头像
      let avatarUrl = actualMerchantData.logo || actualMerchantData.avatar || ''
      if (avatarUrl && !avatarUrl.startsWith('http')) {
        avatarUrl = '/api' + avatarUrl
      }
      
      // 处理营业时间
      let businessHours = []
      if (actualMerchantData.businessHours) {
        try {
          if (typeof actualMerchantData.businessHours === 'string') {
            businessHours = JSON.parse(actualMerchantData.businessHours)
          } else if (Array.isArray(actualMerchantData.businessHours)) {
            businessHours = actualMerchantData.businessHours
          }
        } catch (e) {
          console.error('解析营业时间失败:', e)
        }
      }
      
      merchant.value = {
        id: actualMerchantData.id?.toString() || '',
        name: actualMerchantData.merchantName || actualMerchantData.name || '',
        avatar: avatarUrl,
        description: actualMerchantData.description || '',
        serviceCount: 0, // 稍后计算
        rating: 0, // 稍后计算
        joinTime: actualMerchantData.createTime || '',
        announcement: actualMerchantData.announcement || '',
        address: actualMerchantData.address || '',
        businessHours: businessHours
      }
    }
    
    // 调用API获取商家服务列表
    const servicesData = await serviceApi.getServicesByMerchantId(Number(id)) as any
    console.log('商家服务列表响应:', servicesData)
    
    if (servicesData?.data) {
      let actualServicesData = servicesData.data
      if (actualServicesData?.data) {
        actualServicesData = actualServicesData.data
      }
      
      // 计算服务数
      merchant.value.serviceCount = actualServicesData.length
      
      // 处理服务列表
      const serviceItems = []
      let totalRating = 0
      let ratingCount = 0
      
      for (const service of actualServicesData) {
        // 获取服务的平均评分
        let serviceRating = 0
        try {
          const rating = await evaluationApi.getMerchantAverageRating(Number(service.id).toString()) as any
          console.log('服务评分响应:', rating)
          
          let actualRatingData = rating.data
          if (actualRatingData?.data) {
            actualRatingData = actualRatingData.data
          }
          
          if (actualRatingData) {
            serviceRating = actualRatingData
            totalRating += actualRatingData
            ratingCount++
          }
        } catch (error) {
          console.error('Failed to get service rating:', error)
        }
        
        serviceItems.push({
          id: service.id?.toString() || '',
          title: service.title || '',
          price: service.price || 0,
          rating: serviceRating,
          orderCount: service.orderCount || 0,
          coverImage: service.coverImage || '',
          tags: service.tags ? service.tags.split(',').map((tag: string) => tag.trim()) : []
        })
      }
      
      services.value = serviceItems
      
      // 计算商家的平均好评率
      if (ratingCount > 0) {
        merchant.value.rating = Math.round((totalRating / ratingCount) * 100) / 100
      }
    }
  } catch (error) {
    console.error('Failed to load merchant info:', error)
    ElMessage.error('加载商家信息失败')
  } finally {
    loading.value = false
  }
}

// 加载商家优惠券
const loadMerchantCoupons = async () => {
  try {
    const merchantId = route.params.id as string
    const response = await marketingApi.coupon.getAvailableCouponsByMerchantId(Number(merchantId)) as any
    console.log('商家优惠券响应:', response)
    
    if (response?.data) {
      let actualData = response.data
      if (actualData?.data) {
        actualData = actualData.data
      }
      
      // 只显示可领取的优惠券
      const now = new Date()
      const availableCoupons = Array.isArray(actualData) 
        ? actualData.filter((c: any) => {
            // 1. 状态必须是进行中
            if (c.status !== 2) return false
            
            // 2. 检查是否还有库存
            if (c.quantity != null && c.usedQuantity != null) {
              if (c.usedQuantity >= c.quantity) return false
            }
            
            // 3. 检查是否在有效期内
            if (c.startTime && new Date(c.startTime) > now) return false
            if (c.endTime && new Date(c.endTime) < now) return false
            
            return true
          })
        : []
      
      coupons.value = availableCoupons
      
      // 检查用户已领取的优惠券
      const userId = getUserId()
      if (userId && coupons.value.length > 0) {
        for (const coupon of coupons.value) {
          try {
            const checkResponse = await userCouponApi.checkClaim(userId, coupon.id) as any
            if (checkResponse?.data?.data?.hasClaimed) {
              hasClaimedCoupons.add(coupon.id)
            }
          } catch (error) {
            console.error('检查优惠券领取状态失败:', error)
          }
        }
      }
    }
  } catch (error) {
    console.error('加载优惠券失败:', error)
  }
}

// 领取优惠券
const handleClaimCoupon = async (couponId: number) => {
  const userId = getUserId()
  if (!userId) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  
  claimingCouponId.value = couponId
  try {
    const response = await userCouponApi.claimCoupon(userId, couponId) as any
    console.log('领取优惠券响应:', response)
    
    if (response?.data?.success) {
      ElMessage.success('优惠券领取成功')
      hasClaimedCoupons.add(couponId)
    } else {
      ElMessage.error(response?.data?.message || '领取失败')
    }
  } catch (error: any) {
    console.error('领取优惠券失败:', error)
    ElMessage.error(error?.message || '领取失败，请稍后重试')
  } finally {
    claimingCouponId.value = null
  }
}

// 查看服务详情
const handleViewService = (serviceId: string) => {
  router.push(`/user/service/${serviceId}`)
}

// 打开投诉商家弹窗
const handleComplaintMerchant = () => {
  const userId = getUserId()
  if (!userId) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  complaintDialogVisible.value = true
  // 重置表单
  complaintForm.content = ''
  complaintForm.evidence = ''
}

// 提交投诉
const submitComplaint = async () => {
  const userId = getUserId()
  if (!userId) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }

  if (!complaintForm.content) {
    ElMessage.warning('请输入投诉内容')
    return
  }

  complaintLoading.value = true
  try {
    const merchantId = route.params.id as string
    const response = await complaintApi.submitComplaint({
      userId: userId,
      targetUserId: merchantId, // 目标用户ID为商家ID
      content: complaintForm.content,
      evidence: complaintForm.evidence,
      complaintType: 1 // 1-对商家的投诉
    })
    
    if (response?.code === 200 || response?.data === true) {
      ElMessage.success('投诉提交成功，管理员将尽快处理')
      complaintDialogVisible.value = false
    } else {
      ElMessage.error(response?.message || '投诉提交失败，请稍后重试')
    }
  } catch (error: any) {
    console.error('提交投诉失败:', error)
    ElMessage.error(error?.message || '提交投诉失败，请稍后重试')
  } finally {
    complaintLoading.value = false
  }
}

onMounted(() => {
  loadMerchantInfo()
  loadMerchantCoupons()
})
</script>

<style scoped>
.merchant-page {
  padding: 0;
}

.merchant-info-card {
  margin-bottom: 24px;
}

.merchant-header {
  display: flex;
  gap: 24px;
}

.merchant-avatar {
  flex: 0 0 128px;
}

.merchant-details {
  flex: 1;
}

.merchant-name {
  font-size: 24px;
  font-weight: bold;
  margin-bottom: 16px;
  color: #303133;
}

.merchant-stats {
  display: flex;
  gap: 24px;
  margin-bottom: 16px;
  font-size: 14px;
  color: #606266;
}

.merchant-description {
  line-height: 1.6;
  color: #303133;
  margin-bottom: 12px;
}

.merchant-address {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #606266;
  font-size: 14px;
  margin-bottom: 12px;
}

.merchant-business-hours {
  border-top: 1px solid #e8e8e8;
  padding-top: 16px;
}

.merchant-actions {
  margin-top: 16px;
  display: flex;
  gap: 12px;
}

.hours-title-inline {
  display: flex;
  align-items: center;
  gap: 6px;
  font-weight: 500;
  color: #303133;
  font-size: 14px;
  margin-bottom: 8px;
}

.business-hours-inline {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 4px;
}

.hours-item-inline {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 2px 0;
}

.day-name-inline {
  width: 40px;
  font-weight: 500;
  color: #303133;
  font-size: 13px;
}

.hours-content-inline {
  display: flex;
  align-items: center;
  gap: 6px;
}

.time-range-inline {
  color: #606266;
  font-size: 12px;
}

.announcement-card,
.coupons-card {
  margin-bottom: 24px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.announcement-title,
.coupons-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 500;
  color: #303133;
}

.coupons-tip {
  font-size: 12px;
  color: #909399;
}

.announcement-content {
  padding: 12px;
  background-color: #f5f7fa;
  border-radius: 4px;
  line-height: 1.6;
  color: #606266;
}

.coupons-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 16px;
}

.coupon-item {
  display: flex;
  border: 1px solid #e8e8e8;
  border-radius: 8px;
  overflow: hidden;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.coupon-left {
  flex: 0 0 40%;
  padding: 16px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  background: rgba(255, 255, 255, 0.1);
  border-right: 1px dashed rgba(255, 255, 255, 0.3);
}

.coupon-value {
  display: flex;
  align-items: baseline;
  margin-bottom: 8px;
}

.coupon-type {
  font-size: 16px;
  font-weight: bold;
}

.coupon-amount {
  font-size: 32px;
  font-weight: bold;
  margin: 0 4px;
}

.coupon-unit {
  font-size: 14px;
}

.coupon-condition {
  font-size: 12px;
  opacity: 0.9;
}

.coupon-right {
  flex: 1;
  padding: 12px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  gap: 8px;
}

.coupon-name {
  font-size: 14px;
  font-weight: 500;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.coupon-time {
  font-size: 11px;
  opacity: 0.8;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.coupon-right .el-button {
  width: 100%;
}

.services-card {
  margin-bottom: 24px;
}

.services-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 24px;
}

.service-item {
  border: 1px solid #e8e8e8;
  border-radius: 8px;
  overflow: hidden;
  transition: all 0.3s;
}

.service-item:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  transform: translateY(-2px);
}

.service-image {
  width: 100%;
  height: 200px;
}

.service-info {
  padding: 16px;
}

.service-title {
  font-size: 16px;
  font-weight: 500;
  margin-bottom: 12px;
  color: #303133;
}

.service-price {
  font-size: 20px;
  font-weight: bold;
  color: #F56C6C;
  margin-bottom: 12px;
}

.service-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 12px;
}

.service-stats {
  display: flex;
  justify-content: space-between;
  margin-bottom: 16px;
  font-size: 14px;
  color: #909399;
}

.view-service {
  width: 100%;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .merchant-header {
    flex-direction: column;
    align-items: center;
  }
  
  .merchant-details {
    text-align: center;
  }
  
  .merchant-stats {
    justify-content: center;
  }
  
  .merchant-address {
    justify-content: center;
  }
  
  .business-hours-inline {
    grid-template-columns: 1fr;
  }
  
  .coupons-list {
    grid-template-columns: 1fr;
  }
  
  .services-list {
    grid-template-columns: 1fr;
  }
}
</style>
