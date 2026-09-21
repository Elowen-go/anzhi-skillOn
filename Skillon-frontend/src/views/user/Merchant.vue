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
      <div class="neumorphic-card merchant-info-card">
        <div class="merchant-header">
          <div class="merchant-avatar-wrapper">
            <el-avatar :size="128" :src="getImageUrl(merchant.avatar)" class="merchant-avatar" />
          </div>
          <div class="merchant-details">
            <h1 class="merchant-name">{{ merchant.name }}</h1>
            <div class="merchant-stats">
              <span class="stat-item">
                <i class="el-icon"><svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 1024 1024"><path fill="currentColor" d="M224 480h640a32 32 0 1 1 0 64H224a32 32 0 0 1 0-64z"/><path fill="currentColor" d="m237.248 512 265.408 265.344a32 32 0 0 1-45.312 45.312l-288-288a32 32 0 0 1 0-45.312l288-288a32 32 0 1 1 45.312 45.312z"/></svg></i>
                服务数: {{ merchant.serviceCount }}
              </span>
              <span class="stat-item">
                <i class="el-icon"><svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 1024 1024"><path fill="currentColor" d="M283.84 867.84 512 747.776l228.16 119.936a6.4 6.4 0 0 0 9.28-6.72l-43.52-254.08 184.512-179.904a6.4 6.4 0 0 0-3.52-10.88l-255.04-37.12L517.76 147.904a6.4 6.4 0 0 0-11.52 0L392.64 379.072l-255.04 37.12a6.4 6.4 0 0 0-3.52 10.88L318.08 607.04l-43.52 254.08a6.4 6.4 0 0 0 9.28 6.72z"/></svg></i>
                好评率: {{ merchant.rating }}%
              </span>
              <span class="stat-item">
                <i class="el-icon"><svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 1024 1024"><path fill="currentColor" d="M512 896a384 384 0 1 0 0-768 384 384 0 0 0 0 768m0 64a448 448 0 1 1 0-896 448 448 0 0 1 0 896"/><path fill="currentColor" d="M480 256a32 32 0 0 1 32 32v256a32 32 0 0 1-64 0V288a32 32 0 0 1 32-32"/><path fill="currentColor" d="M480 512h256q32 0 32 32t-32 32H480q-32 0-32-32t32-32"/></svg></i>
                入驻时间: {{ formatDate(merchant.joinTime) }}
              </span>
            </div>
            <div class="merchant-description">{{ merchant.description }}</div>
            
            <!-- 店铺地址 -->
            <div class="merchant-address" v-if="merchant.address">
              <i class="el-icon"><svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 1024 1024"><path fill="currentColor" d="M800 416a288 288 0 1 0-576 0c0 118.144 94.528 272.128 288 456.576C705.472 688.128 800 534.144 800 416M512 960C277.312 746.688 160 565.312 160 416a352 352 0 0 1 704 0c0 149.312-117.312 330.688-352 544"/><path fill="currentColor" d="M512 512a96 96 0 1 0 0-192 96 96 0 0 0 0 192m0 64a160 160 0 1 1 0-320 160 160 0 0 1 0 320"/></svg></i>
              <span>{{ merchant.address }}</span>
            </div>
            
            <!-- 营业时间直接放在商家信息里 -->
            <div class="merchant-business-hours" v-if="merchant.businessHours && merchant.businessHours.length > 0">
              <div class="hours-title-inline">
                <i class="el-icon"><svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 1024 1024"><path fill="currentColor" d="M512 896a384 384 0 1 0 0-768 384 384 0 0 0 0 768m0 64a448 448 0 1 1 0-896 448 448 0 0 1 0 896"/><path fill="currentColor" d="M480 256a32 32 0 0 1 32 32v256a32 32 0 0 1-64 0V288a32 32 0 0 1 32-32"/><path fill="currentColor" d="M480 512h256q32 0 32 32t-32 32H480q-32 0-32-32t32-32"/></svg></i>
                营业时间
              </div>
              <div class="business-hours-inline">
                <div class="hours-item-inline" v-for="(day, index) in merchant.businessHours" :key="index">
                  <span class="day-name-inline">{{ day.name }}</span>
                  <span class="hours-content-inline">
                    <span class="status-tag" :class="day.isOpen ? 'open' : 'closed'">
                      {{ day.isOpen ? '营业' : '休息' }}
                    </span>
                    <span class="time-range-inline" v-if="day.isOpen">
                      {{ day.startTime }} - {{ day.endTime }}
                    </span>
                  </span>
                </div>
              </div>
            </div>
          </div>
          
          <!-- 投诉商家按钮 - 右上角 -->
          <div class="merchant-actions-top">
            <button class="neumorphic-btn danger small" @click="handleComplaintMerchant">
              <i class="el-icon"><svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 1024 1024"><path fill="currentColor" d="M512 64a448 448 0 1 1 0 896 448 448 0 0 1 0-896m0 832a384 384 0 0 0 0-768 384 384 0 0 0 0 768m48-176a48 48 0 1 1-96 0 48 48 0 0 1 96 0m-48-464a32 32 0 0 1 32 32v288a32 32 0 0 1-64 0V288a32 32 0 0 1 32-32"/></svg></i>
              投诉商家
            </button>
          </div>
        </div>
      </div>
      
      <!-- 店铺公告 -->
      <div class="neumorphic-card announcement-card" v-if="merchant.announcement">
        <div class="card-header">
          <span class="announcement-title">
            <i class="el-icon"><svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 1024 1024"><path fill="currentColor" d="M512 64a64 64 0 0 1 64 64v64H448v-64a64 64 0 0 1 64-64"/><path fill="currentColor" d="M256 768h512V448a256 256 0 1 0-512 0zm256-640a320 320 0 0 1 320 320v384H192V448a320 320 0 0 1 320-320"/><path fill="currentColor" d="M96 768h832q32 0 32 32t-32 32H96q-32 0-32-32t32-32m352 128h128a64 64 0 0 1-128 0"/></svg></i>
            店铺公告
          </span>
        </div>
        <div class="announcement-content">{{ merchant.announcement }}</div>
      </div>
      
      <!-- 优惠券领取 -->
      <div class="neumorphic-card coupons-card" v-if="coupons.length > 0">
        <div class="card-header">
          <span class="coupons-title">
            <i class="el-icon"><svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 1024 1024"><path fill="currentColor" d="M192 128v768h640V128zm-32-64h704a32 32 0 0 1 32 32v832a32 32 0 0 1-32 32H160a32 32 0 0 1-32-32V96a32 32 0 0 1 32-32m160 448h384v64H320zm0-192h192v64H320zm0 384h384v64H320z"/></svg></i>
            优惠券
          </span>
          <span class="coupons-tip">点击领取优惠券</span>
        </div>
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
              <button 
                class="neumorphic-btn small"
                :class="{ 
                  'disabled': hasClaimedCoupons.has(coupon.id) || !isCouponAvailable(coupon),
                  'primary': !hasClaimedCoupons.has(coupon.id) && isCouponAvailable(coupon)
                }"
                :disabled="hasClaimedCoupons.has(coupon.id) || !isCouponAvailable(coupon)"
                @click="handleClaimCoupon(coupon.id)"
              >
                {{ hasClaimedCoupons.has(coupon.id) ? '已领取' : (isCouponAvailable(coupon) ? '立即领取' : '已抢光') }}
              </button>
            </div>
          </div>
        </div>
      </div>
      
      <!-- 服务列表 -->
      <div class="neumorphic-card services-card">
        <div class="card-header">
          <span class="card-title">商家服务</span>
        </div>
        <div class="services-list">
          <div class="service-item" v-for="service in services" :key="service.id">
            <div class="service-image-wrapper">
              <el-image :src="getImageUrl(service.coverImage)" fit="cover" class="service-image" />
            </div>
            <div class="service-info">
              <h3 class="service-title">{{ service.title }}</h3>
              <div class="service-price">¥{{ service.price.toFixed(2) }}</div>
              <div class="service-tags">
                <span class="service-tag" v-for="tag in service.tags" :key="tag">{{ tag }}</span>
              </div>
              <div class="service-stats">
                <span class="sales">销量: {{ service.orderCount }}</span>
                <span class="rating">评分: {{ service.rating }} ({{ service.ratingCount }}条评价)</span>
              </div>
              <button class="neumorphic-btn primary view-service" @click="handleViewService(service.id)">
                查看详情
              </button>
            </div>
          </div>
        </div>
      </div>
    </template>
    
    <!-- 投诉商家弹窗 -->
    <el-dialog v-model="complaintDialogVisible" title="投诉商家" width="500px" class="neumorphic-dialog">
      <div class="dialog-content">
        <div class="dialog-form-item">
          <span class="dialog-label">投诉内容</span>
          <el-input
            v-model="complaintForm.content"
            type="textarea"
            :rows="4"
            placeholder="请详细描述您的投诉内容"
            class="neumorphic-textarea"
          />
        </div>
        <div class="dialog-form-item">
          <span class="dialog-label">证据上传</span>
          <div class="evidence-upload">
            <el-upload
              action="/api/files/upload"
              :on-success="(response: any) => {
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
              <button class="neumorphic-btn small">
                <i class="el-icon"><svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 1024 1024"><path fill="currentColor" d="M544 862.528c0 17.664-14.272 32-32 32s-32-14.336-32-32V288h64zM256 320V160a32 32 0 0 1 32-32h448a32 32 0 0 1 32 32v160h64V160a96 96 0 0 0-96-96H288a96 96 0 0 0-96 96v160zm0 0v64H128V288a32 32 0 0 1 64 0m640-32v96h-64v-96a32 32 0 0 1 64 0M544 288V160h-64v128z"/></svg></i>
                上传图片
              </button>
            </el-upload>
            <div class="upload-tip">支持上传图片作为证据</div>
          </div>
        </div>
      </div>
      <template #footer>
        <div class="dialog-footer">
          <button class="neumorphic-btn" @click="complaintDialogVisible = false">取消</button>
          <button class="neumorphic-btn primary" @click="submitComplaint" :disabled="complaintLoading">
            提交投诉
          </button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, reactive } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { merchantApi } from '../../api/merchant'
import { serviceApi } from '../../api/service'
import { marketingApi } from '../../api/marketing'
import { userCouponApi } from '../../api/userCoupon'
import { complaintApi } from '../../api/complaint'
import { useUserStore } from '../../stores/user'
import { promptLogin } from '../../utils/loginPrompt'
import { getImageUrl } from '../../utils/url'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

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
const hasClaimedCoupons = reactive(new Set<string | number>())
const claimingCouponId = ref<string | number | null>(null)

// 加载状态
const loading = ref(true)

// 投诉弹窗
const complaintDialogVisible = ref(false)
const complaintForm = reactive({
  content: '',
  evidence: ''
})
const complaintLoading = ref(false)

// 格式化日期
const formatDate = (dateStr: string) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return date.toLocaleDateString('zh-CN')
}

// 获取用户ID
const getUserId = () => {
  if (!userStore.isLoggedIn && !localStorage.getItem('token')) {
    return null
  }

  const userId = userStore.userId || localStorage.getItem('userId')
  if (userId) {
    return String(userId)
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
    const merchantData = await merchantApi.getMerchantById(id) as any
    
    if (merchantData?.data) {
      let actualMerchantData = merchantData.data
      if (actualMerchantData?.data) {
        actualMerchantData = actualMerchantData.data
      }
      
      // 处理商家头像
      let avatarUrl = actualMerchantData.logo || actualMerchantData.avatar || ''
      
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
          console.error('解析营业时间失败', e)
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
    const servicesData = await serviceApi.getServicesByMerchantId(id) as any
    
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
        const serviceRating = service.rating || 0
        const serviceRatingCount = service.ratingCount || 0
        
        if (serviceRatingCount > 0) {
          totalRating += serviceRating
          ratingCount++
        }
        
        serviceItems.push({
          id: service.id?.toString() || '',
          title: service.title || '',
          price: service.price || 0,
          rating: serviceRating,
          ratingCount: serviceRatingCount,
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
    ElMessage.error('加载商家信息失败')
  } finally {
    loading.value = false
  }
}

// 加载商家优惠券
const loadMerchantCoupons = async () => {
  try {
    const merchantId = route.params.id as string
    const response = await marketingApi.coupon.getAvailableCouponsByMerchantId(merchantId) as any
    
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
            console.error('检查领取状态失败', error)
          }
        }
      }
    }
  } catch (error) {
    ElMessage.error('加载优惠券失败')
  }
}

// 领取优惠券
const handleClaimCoupon = async (couponId: number) => {
  const userId = getUserId()
  if (!userId) {
    promptLogin()
    return
  }
  
  claimingCouponId.value = couponId
  try {
    const response = await userCouponApi.claimCoupon(userId, couponId) as any
    
    if (response?.data?.success) {
      ElMessage.success('优惠券领取成功')
      hasClaimedCoupons.add(couponId)
    } else {
      ElMessage.error(response?.data?.message || '领取失败')
    }
  } catch (error: any) {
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
    promptLogin()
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
    promptLogin()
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
    ElMessage.error(error?.message || '提交投诉失败，请稍后重试')
  } finally {
    complaintLoading.value = false
  }
}

onMounted(() => {
  userStore.restoreState()
  loadMerchantInfo()
  loadMerchantCoupons()
})
</script>

<style scoped>
.merchant-page {
  padding: 20px;
  background: #EBE5DF;
  min-height: 100vh;
  max-width: 1200px;
  margin: 0 auto;
}

/* ===== 新拟态卡片 ===== */
.neumorphic-card {
  background: #EBE5DF;
  border-radius: 20px;
  box-shadow: 12px 12px 24px #d1ccc5, -8px -8px 16px #ffffff;
  padding: 24px;
  margin-bottom: 20px;
}

/* ===== 商家信息 ===== */
.merchant-header {
  display: flex;
  gap: 24px;
}

.merchant-avatar-wrapper {
  flex: 0 0 128px;
}

.merchant-avatar {
  box-shadow: 6px 6px 12px #d1ccc5, -4px -4px 8px #ffffff;
}

.merchant-details {
  flex: 1;
}

.merchant-name {
  font-size: 24px;
  font-weight: 700;
  margin-bottom: 16px;
  color: #4A4238;
}

.merchant-stats {
  display: flex;
  gap: 24px;
  margin-bottom: 16px;
  font-size: 14px;
  color: #5a5248;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 6px;
}

.stat-item .el-icon {
  font-size: 14px;
  color: #D4A373;
  display: inline-flex;
}

.stat-item .el-icon svg {
  width: 14px;
  height: 14px;
}

.merchant-description {
  line-height: 1.6;
  color: #5a5248;
  margin-bottom: 12px;
}

.merchant-address {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #8b7f72;
  font-size: 14px;
  margin-bottom: 12px;
}

.merchant-address .el-icon {
  font-size: 16px;
  color: #D4A373;
  display: inline-flex;
}

.merchant-address .el-icon svg {
  width: 16px;
  height: 16px;
}

.merchant-business-hours {
  border-top: 2px dashed #d4cec7;
  padding-top: 16px;
  margin-top: 16px;
}

.hours-title-inline {
  display: flex;
  align-items: center;
  gap: 6px;
  font-weight: 600;
  color: #4A4238;
  font-size: 14px;
  margin-bottom: 12px;
}

.hours-title-inline .el-icon {
  font-size: 16px;
  color: #D4A373;
  display: inline-flex;
}

.hours-title-inline .el-icon svg {
  width: 16px;
  height: 16px;
}

.business-hours-inline {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 8px;
}

.hours-item-inline {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 6px 10px;
  background: #f5f0eb;
  border-radius: 8px;
}

.day-name-inline {
  width: 40px;
  font-weight: 500;
  color: #4A4238;
  font-size: 13px;
}

.hours-content-inline {
  display: flex;
  align-items: center;
  gap: 8px;
}

.status-tag {
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 12px;
  font-weight: 500;
}

.status-tag.open {
  background: #67C23A;
  color: #fff;
}

.status-tag.closed {
  background: #909399;
  color: #fff;
}

.time-range-inline {
  color: #8b7f72;
  font-size: 12px;
}

.merchant-info-card {
  position: relative;
}

.merchant-actions-top {
  position: absolute;
  top: 24px;
  right: 24px;
}

.merchant-actions {
  margin-top: 16px;
  display: flex;
  gap: 12px;
}

/* ===== 新拟态按钮 ===== */
.neumorphic-btn {
  background: #EBE5DF;
  border: none;
  border-radius: 12px;
  padding: 12px 24px;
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
  font-size: 14px;
  display: inline-flex;
  align-items: center;
}

.neumorphic-btn .el-icon svg {
  width: 14px;
  height: 14px;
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

/* ===== 店铺公告 ===== */
.announcement-title,
.coupons-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 600;
  color: #4A4238;
  font-size: 16px;
}

.announcement-title .el-icon,
.coupons-title .el-icon {
  font-size: 18px;
  color: #D4A373;
  display: inline-flex;
}

.announcement-title .el-icon svg,
.coupons-title .el-icon svg {
  width: 18px;
  height: 18px;
}

.coupons-tip {
  font-size: 12px;
  color: #a69b8d;
}

.announcement-content {
  padding: 16px;
  background: #f5f0eb;
  border-radius: 12px;
  line-height: 1.6;
  color: #5a5248;
  box-shadow: inset 2px 2px 4px #d1ccc5, inset -2px -2px 4px #ffffff;
}

/* ===== 优惠券 ===== */
.coupons-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 16px;
}

.coupon-item {
  display: flex;
  border-radius: 16px;
  overflow: hidden;
  background: linear-gradient(145deg, #e0c8a0, #d4b890);
  color: white;
  box-shadow: 6px 6px 12px #d1ccc5, -4px -4px 8px #ffffff;
  position: relative;
}

.coupon-left {
  flex: 0 0 40%;
  padding: 16px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  background: rgba(255, 255, 255, 0.1);
  position: relative;
}

.coupon-left::before,
.coupon-left::after {
  content: '';
  position: absolute;
  right: -12px;
  width: 24px;
  height: 24px;
  background: #EBE5DF;
  border-radius: 50%;
  z-index: 1;
}

.coupon-left::before {
  top: -12px;
}

.coupon-left::after {
  bottom: -12px;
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
  font-weight: 600;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.coupon-time {
  font-size: 11px;
  opacity: 0.85;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

/* ===== 服务列表 ===== */
.services-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 20px;
}

.service-item {
  border-radius: 16px;
  overflow: hidden;
  background: #EBE5DF;
  box-shadow: 8px 8px 16px #d1ccc5, -6px -6px 12px #ffffff;
  transition: all 0.3s ease;
}

.service-item:hover {
  box-shadow: 12px 12px 24px #d1ccc5, -8px -8px 16px #ffffff;
  transform: translateY(-4px);
}

.service-image-wrapper {
  width: 100%;
  height: 180px;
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

.service-info {
  padding: 16px;
}

.service-title {
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 10px;
  color: #4A4238;
}

.service-price {
  font-size: 20px;
  font-weight: 700;
  color: #D4A373;
  margin-bottom: 10px;
}

.service-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  margin-bottom: 12px;
}

.service-tag {
  padding: 4px 10px;
  background: #f5f0eb;
  border-radius: 6px;
  font-size: 12px;
  color: #5a5248;
  box-shadow: inset 1px 1px 2px #d1ccc5, inset -1px -1px 2px #ffffff;
}

.service-stats {
  display: flex;
  justify-content: space-between;
  margin-bottom: 14px;
  font-size: 13px;
  color: #8b7f72;
}

.view-service {
  width: 100%;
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

.dialog-label {
  font-size: 14px;
  color: #8b7f72;
  font-weight: 500;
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

/* ===== 上传 ===== */
.evidence-upload {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.upload-tip {
  font-size: 12px;
  color: #a69b8d;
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
    flex-wrap: wrap;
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

/* ===== 优惠券按钮样式 ===== */
.coupon-right .neumorphic-btn.primary {
  background: linear-gradient(145deg, #e8823a, #d96a2e);
  color: #fff;
  box-shadow: 0 4px 12px rgba(217, 106, 46, 0.5);
  font-weight: 700;
  border-radius: 10px;
  width: 100%;
  justify-content: center;
}

.coupon-right .neumorphic-btn.primary:hover {
  box-shadow: 0 6px 18px rgba(217, 106, 46, 0.6);
  transform: translateY(-1px);
}

.coupon-right .neumorphic-btn.primary:active {
  box-shadow: inset 3px 3px 6px #c45a22, inset -2px -2px 4px #f0a070;
}

.coupon-right .neumorphic-btn.disabled {
  width: 100%;
  justify-content: center;
}
</style>
