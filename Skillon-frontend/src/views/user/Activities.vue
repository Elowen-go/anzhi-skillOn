<template>
  <div class="activities-container">
    <div class="header">
      <h1>活动中心</h1>
      <p>发现精彩，技能升级</p>
    </div>

    <div class="hot-section" v-if="hotActivities.length > 0">
      <h2 class="section-title">
        <span class="icon">🌟</span>
        精选活动
      </h2>
      <div class="hot-card">
        <div class="hot-card-image">
          <img 
            :src="getCoverImage(hotActivities[0])" 
            :alt="hotActivities[0].name"
          />
        </div>
        <div class="hot-card-content">
          <div class="badge" :class="hotActivities[0].type">
            {{ hotActivities[0].type === 'promotion' ? '🎉 促销' : '🎫 优惠券' }}
          </div>
          <h3>{{ hotActivities[0].name }}</h3>
          <p class="description">{{ hotActivities[0].description || '' }}</p>
          <div class="merchant-info">
            <img
              v-if="hotActivities[0].merchantAvatar"
              :src="getImageUrl(hotActivities[0].merchantAvatar)"
              alt=""
              @error="handleImageError"
            />
            <span v-else class="merchant-avatar-placeholder">
              {{ getMerchantInitial(hotActivities[0].merchantName) }}
            </span>
            <span>{{ hotActivities[0].merchantName || '未知商家' }}</span>
          </div>
          <div class="time-info">
            {{ formatDate(hotActivities[0].startTime) }} - {{ formatDate(hotActivities[0].endTime) }}
          </div>
          <div class="hot-card-actions" v-if="hotActivities[0].type === 'coupon'">
            <button 
              class="neumorphic-btn"
              :class="{ 'disabled': hasClaimedCoupons.has(hotActivities[0].id) }"
              @click.stop="handleClaimCoupon(hotActivities[0])"
              :disabled="hasClaimedCoupons.has(hotActivities[0].id)"
            >
              {{ hasClaimedCoupons.has(hotActivities[0].id) ? '已领取' : '立即领取' }}
            </button>
          </div>
        </div>
      </div>
    </div>

    <div class="all-section">
      <h2 class="section-title">
        <span class="icon">🎁</span>
        全部活动
      </h2>
      <div class="activities-grid">
        <div 
          v-for="activity in activities" 
          :key="`${activity.type}-${activity.id}`"
          class="activity-card"
        >
          <div class="card-image">
            <div class="image-wrapper">
              <img :src="getCoverImage(activity)" :alt="activity.name" />
            </div>
            <div class="badge" :class="activity.type">
              {{ activity.type === 'promotion' ? '促销' : '优惠券' }}
            </div>
          </div>
          <div class="card-content">
            <h3>{{ activity.name }}</h3>
            <p class="description">{{ activity.description || '' }}</p>
            <div class="merchant-info">
              <img
                v-if="activity.merchantAvatar"
                :src="getImageUrl(activity.merchantAvatar)"
                alt=""
                @error="handleImageError"
              />
              <span v-else class="merchant-avatar-placeholder">
                {{ getMerchantInitial(activity.merchantName) }}
              </span>
              <span>{{ activity.merchantName || '未知商家' }}</span>
            </div>
            <div class="time-info">
              {{ formatDate(activity.startTime) }} - {{ formatDate(activity.endTime) }}
            </div>
            <div class="card-actions" v-if="activity.type === 'coupon'">
              <button 
                class="neumorphic-btn small"
                :class="{ 'disabled': hasClaimedCoupons.has(activity.id) }"
                @click.stop="handleClaimCoupon(activity)"
                :disabled="hasClaimedCoupons.has(activity.id)"
              >
                {{ hasClaimedCoupons.has(activity.id) ? '已领取' : '立即领取' }}
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import activityApi from '../../api/activity'
import { userCouponApi } from '../../api/userCoupon'
import { useUserStore } from '../../stores/user'
import { promptLogin } from '../../utils/loginPrompt'
import { getImageUrl } from '../../utils/url'

const userStore = useUserStore()

interface Activity {
  id: string | number
  type: string
  name: string
  description: string
  coverImage?: string
  startTime: string
  endTime: string
  merchantId: string | number
  merchantName: string
  merchantAvatar: string
}

const activities = ref<Activity[]>([])
const hotActivities = ref<Activity[]>([])
const hasClaimedCoupons = ref<Set<string | number>>(new Set())

const getCoverImage = (activity: Activity) => {
  if (activity.coverImage) {
    return getImageUrl(activity.coverImage)
  }
  return '/images/placeholder.svg'
}

const getMerchantInitial = (name?: string) => {
  const value = (name || '商').trim()
  return value.charAt(0)
}

const handleImageError = (event: Event) => {
  const image = event.target as HTMLImageElement
  image.onerror = null
  image.src = '/images/placeholder.svg'
}

const formatDate = (dateString: string) => {
  if (!dateString) return ''
  const date = new Date(dateString)
  return `${date.getFullYear()}/${String(date.getMonth() + 1).padStart(2, '0')}/${String(date.getDate()).padStart(2, '0')}`
}

const handleClaimCoupon = async (activity: Activity) => {
  try {
    const userId = userStore.userId
    if (!userId) {
      promptLogin()
      return
    }
    
    const result = await userCouponApi.claimCoupon(userId, activity.id)
    
    let claimData = result.data
    if (claimData?.data) {
      claimData = claimData.data
    }
    
    if (claimData) {
      ElMessage.success('领取成功')
      hasClaimedCoupons.value.add(activity.id)
    } else {
      ElMessage.error('领取失败，优惠券可能已领完或您已领取过')
    }
  } catch (e) {
    ElMessage.error('领取失败')
  }
}

const loadActivities = async () => {
  try {
    const [allResult, hotResult] = await Promise.all([
      activityApi.getAll(),
      activityApi.getHot()
    ])
    
    let allData = allResult.data
    if (allData?.data) {
      allData = allData.data
    }
    
    let hotData = hotResult.data
    if (hotData?.data) {
      hotData = hotData.data
    }
    
    activities.value = allData || []
    hotActivities.value = hotData || []
    
    const userId = userStore.userId
    if (userId) {
      const allCouponIds = [
        ...activities.value.filter(a => a.type === 'coupon').map(a => a.id),
        ...hotActivities.value.filter(a => a.type === 'coupon').map(a => a.id)
      ]
      const uniqueCouponIds = [...new Set(allCouponIds)]
      
      for (const id of uniqueCouponIds) {
        try {
          const checkResult = await userCouponApi.checkClaim(userId, id)
          
          let checkData = checkResult.data
          if (checkData?.data) {
            checkData = checkData.data
          }
          
          const hasClaimed = checkData?.hasClaimed || false
          
          if (hasClaimed) {
            hasClaimedCoupons.value.add(id)
          }
        } catch (e) {}
      }
    }
  } catch (e) {
    console.error('加载活动失败:', e)
  }
}

onMounted(() => {
  userStore.restoreState()
  loadActivities()
})
</script>

<style scoped>
.activities-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 40px 20px;
  min-height: 100vh;
  background: #EBE5DF;
}

.header {
  text-align: center;
  margin-bottom: 60px;
}

.header h1 {
  font-size: 36px;
  color: #4A4238;
  margin-bottom: 10px;
  font-weight: 600;
}

.header p {
  font-size: 16px;
  color: #857F79;
}

.section-title {
  font-size: 24px;
  color: #4A4238;
  margin-bottom: 30px;
  display: flex;
  align-items: center;
  gap: 10px;
  font-weight: 600;
}

.section-title .icon {
  font-size: 28px;
}

.hot-section {
  margin-bottom: 60px;
}

.hot-card {
  display: grid;
  grid-template-columns: 1fr 1fr;
  background: #EBE5DF;
  border-radius: 20px;
  overflow: hidden;
  box-shadow: 6px 6px 12px #cdc7c0, -6px -6px 12px #ffffff;
  border: 1px solid rgba(255, 255, 255, 0.3);
  cursor: pointer;
  transition: all 0.3s ease;
}

.hot-card:hover {
  transform: translateY(-4px);
  box-shadow: 8px 8px 16px #cdc7c0, -8px -8px 16px #ffffff;
}

.hot-card-image {
  position: relative;
  height: 400px;
  overflow: hidden;
}

.hot-card-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.5s ease;
}

.hot-card:hover .hot-card-image img {
  transform: scale(1.05);
}

.hot-card-content {
  padding: 40px;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.hot-card-content .badge {
  display: inline-block;
  padding: 6px 16px;
  border-radius: 20px;
  font-size: 14px;
  font-weight: 500;
  margin-bottom: 20px;
  width: fit-content;
  box-shadow: 2px 2px 4px #cdc7c0, -2px -2px 4px #ffffff;
}

.hot-card-content .badge.promotion {
  background: linear-gradient(135deg, #D4A373 0%, #b58658 100%);
  color: white;
}

.hot-card-content .badge.coupon {
  background: linear-gradient(135deg, #E29578 0%, #c97a5f 100%);
  color: white;
}

.hot-card-content h3 {
  font-size: 28px;
  color: #4A4238;
  margin-bottom: 16px;
  font-weight: 600;
}

.hot-card-content .description {
  font-size: 16px;
  color: #857F79;
  margin-bottom: 24px;
  line-height: 1.6;
}

.hot-card-content .merchant-info {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 16px;
}

.hot-card-content .merchant-info img {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  object-fit: cover;
  box-shadow: 2px 2px 4px #cdc7c0, -2px -2px 4px #ffffff;
}

.hot-card-content .merchant-info .merchant-avatar-placeholder,
.card-content .merchant-info .merchant-avatar-placeholder {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  flex: 0 0 auto;
  border-radius: 50%;
  background: #d4a373;
  color: #fff;
  font-weight: 600;
  box-shadow: 2px 2px 4px #cdc7c0, -2px -2px 4px #ffffff;
}

.hot-card-content .merchant-info .merchant-avatar-placeholder {
  width: 36px;
  height: 36px;
}

.hot-card-content .merchant-info span {
  font-size: 14px;
  color: #857F79;
}

.hot-card-content .time-info {
  font-size: 14px;
  color: #A6A09A;
  margin-bottom: 24px;
}

.all-section {
  margin-top: 60px;
}

.activities-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(350px, 1fr));
  gap: 24px;
}

.activity-card {
  background: #EBE5DF;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 4px 4px 8px #cdc7c0, -4px -4px 8px #ffffff;
  border: 1px solid rgba(255, 255, 255, 0.3);
  cursor: pointer;
  transition: all 0.3s ease;
}

.activity-card:hover {
  transform: translateY(-4px);
  box-shadow: 6px 6px 12px #cdc7c0, -6px -6px 12px #ffffff;
}

.card-image {
  position: relative;
  height: 220px;
  overflow: hidden;
  padding: 12px;
}

.card-image .image-wrapper {
  width: 100%;
  height: 100%;
  overflow: hidden;
  border-radius: 16px;
  box-shadow: inset 2px 2px 4px #d1ccc5, inset -2px -2px 4px #ffffff;
}

.card-image .image-wrapper img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.4s ease;
}

.activity-card:hover .card-image .image-wrapper img {
  transform: scale(1.05);
}

.card-image .badge {
  position: absolute;
  top: 16px;
  left: 16px;
  padding: 6px 14px;
  border-radius: 20px;
  font-size: 13px;
  font-weight: 500;
  box-shadow: 2px 2px 4px rgba(0,0,0,0.2);
}

.card-image .badge.promotion {
  background: linear-gradient(135deg, #D4A373 0%, #b58658 100%);
  color: white;
}

.card-image .badge.coupon {
  background: linear-gradient(135deg, #E29578 0%, #c97a5f 100%);
  color: white;
}

.card-content {
  padding: 24px;
}

.card-content h3 {
  font-size: 18px;
  color: #4A4238;
  margin-bottom: 10px;
  font-weight: 600;
}

.card-content .description {
  font-size: 14px;
  color: #857F79;
  margin-bottom: 16px;
  line-height: 1.5;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.card-content .merchant-info {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 12px;
}

.card-content .merchant-info img {
  width: 28px;
  height: 28px;
  border-radius: 50%;
  object-fit: cover;
  box-shadow: 2px 2px 4px #cdc7c0, -2px -2px 4px #ffffff;
}

.card-content .merchant-info .merchant-avatar-placeholder {
  width: 28px;
  height: 28px;
  font-size: 12px;
}

.card-content .merchant-info span {
  font-size: 13px;
  color: #857F79;
}

.card-content .time-info {
  font-size: 13px;
  color: #A6A09A;
  margin-bottom: 16px;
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
  font-weight: 500;
}

.neumorphic-btn:hover {
  color: #D4A373;
  box-shadow: 4px 4px 8px #cdc7c0, -4px -4px 8px #ffffff;
}

.neumorphic-btn:active {
  box-shadow: inset 2px 2px 4px #cdc7c0, inset -2px -2px 4px #ffffff;
}

.neumorphic-btn.small {
  padding: 8px 20px;
  font-size: 14px;
  border-radius: 10px;
}

.neumorphic-btn.disabled {
  background: #EBE5DF;
  color: #A6A09A;
  box-shadow: inset 2px 2px 4px #cdc7c0, inset -2px -2px 4px #ffffff;
  cursor: not-allowed;
}

@media (max-width: 768px) {
  .activities-container {
    padding: 20px;
  }
  
  .header {
    margin-bottom: 40px;
  }
  
  .header h1 {
    font-size: 28px;
  }
  
  .hot-card {
    grid-template-columns: 1fr;
  }
  
  .hot-card-image {
    height: 250px;
  }
  
  .hot-card-content {
    padding: 24px;
  }
  
  .activities-grid {
    grid-template-columns: 1fr;
  }
}
</style>
