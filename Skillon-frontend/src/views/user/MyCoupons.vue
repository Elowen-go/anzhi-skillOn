<template>
  <div class="my-coupons-page">
    <el-card class="page-header">
      <h2>我的优惠券</h2>
    </el-card>
    
    <!-- 优惠券统计 -->
    <el-row :gutter="20" class="stats-row">
      <el-col :span="8">
        <el-card class="stat-card">
          <div class="stat-content">
            <el-icon class="stat-icon" color="#409EFF"><Tickets /></el-icon>
            <div class="stat-info">
              <div class="stat-value">{{ stats.total }}</div>
              <div class="stat-label">全部优惠券</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card class="stat-card">
          <div class="stat-content">
            <el-icon class="stat-icon" color="#67C23A"><SuccessFilled /></el-icon>
            <div class="stat-info">
              <div class="stat-value">{{ stats.unused }}</div>
              <div class="stat-label">未使用</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card class="stat-card">
          <div class="stat-content">
            <el-icon class="stat-icon" color="#E6A23C"><Clock /></el-icon>
            <div class="stat-info">
              <div class="stat-value">{{ stats.expired }}</div>
              <div class="stat-label">已使用/已过期</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    
    <!-- 优惠券列表 -->
    <el-card class="coupons-list-card">
      <template #header>
        <div class="card-header">
          <span>优惠券列表</span>
          <el-tabs v-model="activeTab" @tab-change="handleTabChange">
            <el-tab-pane label="全部" name="all"></el-tab-pane>
            <el-tab-pane label="未使用" name="unused"></el-tab-pane>
            <el-tab-pane label="已使用" name="used"></el-tab-pane>
            <el-tab-pane label="已过期" name="expired"></el-tab-pane>
          </el-tabs>
        </div>
      </template>
      
      <div v-loading="loading">
        <el-empty v-if="filteredCoupons.length === 0" description="暂无优惠券"></el-empty>
        
        <div v-else class="coupons-grid">
          <div 
            v-for="userCoupon in filteredCoupons" 
            :key="userCoupon.id" 
            class="coupon-card"
            :class="{ 'coupon-used': userCoupon.status !== 0 }"
          >
            <div class="coupon-main">
              <div class="coupon-left">
                <div class="coupon-value">
                  <span class="coupon-type">{{ userCoupon.coupon?.type === 1 ? '¥' : '' }}</span>
                  <span class="coupon-amount">{{ userCoupon.coupon?.type === 1 ? userCoupon.coupon?.value : ((userCoupon.coupon?.value || 0) * 10).toFixed(1) }}</span>
                  <span class="coupon-unit">{{ userCoupon.coupon?.type === 1 ? '满减券' : '折' }}</span>
                </div>
                <div class="coupon-condition">
                  满{{ userCoupon.coupon?.minOrderAmount || 0 }}可用
                </div>
                <div class="coupon-merchant">
                  来自: {{ userCoupon.coupon?.merchantName || '平台优惠券' }}
                </div>
              </div>
              <div class="coupon-right">
                <div class="coupon-name">{{ userCoupon.coupon?.name || '优惠券' }}</div>
                <div class="coupon-time">
                  领取时间: {{ formatTime(userCoupon.claimTime) }}
                </div>
                <div class="coupon-validity" v-if="userCoupon.coupon?.endTime">
                  有效期至: {{ formatDate(userCoupon.coupon?.endTime) }}
                </div>
                <el-tag 
                  :type="getStatusType(userCoupon.status)" 
                  size="small"
                  class="coupon-status"
                >
                  {{ getStatusText(userCoupon.status) }}
                </el-tag>
              </div>
            </div>
            <div class="coupon-description" v-if="userCoupon.coupon?.description">
              {{ userCoupon.coupon?.description }}
            </div>
          </div>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Tickets, SuccessFilled, Clock } from '@element-plus/icons-vue'
import { userCouponApi } from '../../api/userCoupon'
import { marketingApi } from '../../api/marketing'

interface UserCoupon {
  id: number
  userId: number
  couponId: number
  claimTime: string
  status: number
  usedTime?: string
  orderId?: number
  coupon?: {
    id: number
    merchantId: number
    name: string
    type: number
    value: number
    minOrderAmount: number
    startTime: string
    endTime: string
    description?: string
    merchantName?: string
  }
}

const loading = ref(false)
const activeTab = ref('all')
const userCoupons = ref<UserCoupon[]>([])
const allCoupons = ref<Map<number, any>>(new Map())

const stats = computed(() => {
  return {
    total: userCoupons.value.length,
    unused: userCoupons.value.filter(c => c.status === 0).length,
    expired: userCoupons.value.filter(c => c.status !== 0).length
  }
})

const filteredCoupons = computed(() => {
  switch (activeTab.value) {
    case 'unused':
      return userCoupons.value.filter(c => c.status === 0)
    case 'used':
      return userCoupons.value.filter(c => c.status === 1)
    case 'expired':
      return userCoupons.value.filter(c => c.status === 2)
    default:
      return userCoupons.value
  }
})

const getUserId = () => {
  const userId = localStorage.getItem('userId')
  if (userId) {
    return parseInt(userId) || null
  }
  return null
}

const formatTime = (time: string) => {
  if (!time) return '-'
  return time.replace('T', ' ')
}

const formatDate = (date: string) => {
  if (!date) return '-'
  return new Date(date).toLocaleDateString('zh-CN')
}

const getStatusType = (status: number) => {
  switch (status) {
    case 0: return 'success'
    case 1: return 'info'
    case 2: return 'danger'
    default: return 'info'
  }
}

const getStatusText = (status: number) => {
  switch (status) {
    case 0: return '未使用'
    case 1: return '已使用'
    case 2: return '已过期'
    default: return '未知'
  }
}

const handleTabChange = () => {
  // Tab切换时不需要重新加载数据，只需过滤显示
}

const loadUserCoupons = async () => {
  const userId = getUserId()
  if (!userId) {
    ElMessage.warning('请先登录')
    return
  }

  loading.value = true
  try {
    const response = await userCouponApi.getUserCoupons(userId) as any
    console.log('用户优惠券响应:', response)

    if (response?.data) {
      let actualData = response.data.data || response.data
      
      if (Array.isArray(actualData)) {
        userCoupons.value = actualData
        
        // 加载每个优惠券的详情
        for (const userCoupon of userCoupons.value) {
          if (userCoupon.couponId) {
            await loadCouponDetail(userCoupon)
          }
        }
      }
    }
  } catch (error) {
    console.error('加载优惠券失败:', error)
    ElMessage.error('加载优惠券失败')
  } finally {
    loading.value = false
  }
}

const loadCouponDetail = async (userCoupon: UserCoupon) => {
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

onMounted(() => {
  loadUserCoupons()
})
</script>

<style scoped>
.my-coupons-page {
  padding: 0;
}

.page-header {
  margin-bottom: 24px;
}

.page-header h2 {
  margin: 0;
  font-size: 20px;
  font-weight: 500;
  color: #303133;
}

.stats-row {
  margin-bottom: 24px;
}

.stat-card {
  text-align: center;
}

.stat-content {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 16px;
}

.stat-icon {
  font-size: 32px;
}

.stat-info {
  text-align: left;
}

.stat-value {
  font-size: 24px;
  font-weight: bold;
  color: #303133;
}

.stat-label {
  font-size: 14px;
  color: #909399;
  margin-top: 4px;
}

.coupons-list-card {
  min-height: 400px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-header .el-tabs {
  margin-bottom: 0;
}

.coupons-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(400px, 1fr));
  gap: 20px;
}

.coupon-card {
  border: 1px solid #e8e8e8;
  border-radius: 8px;
  overflow: hidden;
  transition: all 0.3s;
}

.coupon-card:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.coupon-card.coupon-used {
  opacity: 0.6;
}

.coupon-main {
  display: flex;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  padding: 16px;
}

.coupon-left {
  flex: 0 0 40%;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  border-right: 1px dashed rgba(255, 255, 255, 0.3);
  padding-right: 16px;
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
  margin-bottom: 4px;
}

.coupon-merchant {
  font-size: 11px;
  opacity: 0.8;
}

.coupon-right {
  flex: 1;
  padding-left: 16px;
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

.coupon-time,
.coupon-validity {
  font-size: 11px;
  opacity: 0.8;
}

.coupon-status {
  align-self: flex-start;
  margin-top: 4px;
}

.coupon-description {
  padding: 12px;
  background-color: #f5f7fa;
  font-size: 12px;
  color: #606266;
  border-top: 1px solid #e8e8e8;
}

@media (max-width: 768px) {
  .coupons-grid {
    grid-template-columns: 1fr;
  }
  
  .coupon-main {
    flex-direction: column;
  }
  
  .coupon-left {
    border-right: none;
    border-bottom: 1px dashed rgba(255, 255, 255, 0.3);
    padding-right: 0;
    padding-bottom: 16px;
    margin-bottom: 16px;
  }
}
</style>
