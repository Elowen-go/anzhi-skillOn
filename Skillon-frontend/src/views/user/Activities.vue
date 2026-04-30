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
      <div class="hot-card" @click="handleActivityClick(hotActivities[0])">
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
            <img :src="getImageUrl(hotActivities[0].merchantAvatar || '')" alt="" />
            <span>{{ hotActivities[0].merchantName || '未知商家' }}</span>
          </div>
          <div class="time-info">
            {{ formatDate(hotActivities[0].startTime) }} - {{ formatDate(hotActivities[0].endTime) }}
          </div>
          <div class="hot-card-actions" v-if="hotActivities[0].type === 'coupon'">
            <el-button 
              type="primary" 
              @click.stop="handleClaimCoupon(hotActivities[0])"
              :disabled="hasClaimedCoupons.has(hotActivities[0].id)"
            >
              {{ hasClaimedCoupons.has(hotActivities[0].id) ? '已领取' : '立即领取' }}
            </el-button>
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
          @click="handleActivityClick(activity)"
        >
          <div class="card-image">
            <img :src="getCoverImage(activity)" :alt="activity.name" />
            <div class="badge" :class="activity.type">
              {{ activity.type === 'promotion' ? '促销' : '优惠券' }}
            </div>
          </div>
          <div class="card-content">
            <h3>{{ activity.name }}</h3>
            <p class="description">{{ activity.description || '' }}</p>
            <div class="merchant-info">
              <img :src="getImageUrl(activity.merchantAvatar || '')" alt="" />
              <span>{{ activity.merchantName || '未知商家' }}</span>
            </div>
            <div class="time-info">
              {{ formatDate(activity.startTime) }} - {{ formatDate(activity.endTime) }}
            </div>
            <div class="card-actions" v-if="activity.type === 'coupon'">
              <el-button 
                type="primary" 
                @click.stop="handleClaimCoupon(activity)"
                :disabled="hasClaimedCoupons.has(activity.id)"
              >
                {{ hasClaimedCoupons.has(activity.id) ? '已领取' : '立即领取' }}
              </el-button>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import activityApi from '../../api/activity'
import { userCouponApi } from '../../api/userCoupon'
import { useUserStore } from '../../stores/user'
import { getImageUrl } from '../../utils/url'

const router = useRouter()
const userStore = useUserStore()

interface Activity {
  id: number
  type: string
  name: string
  description: string
  coverImage?: string
  startTime: string
  endTime: string
  merchantId: number
  merchantName: string
  merchantAvatar: string
}

const activities = ref<Activity[]>([])
const hotActivities = ref<Activity[]>([])
const hasClaimedCoupons = ref<Set<number>>(new Set())

const getCoverImage = (activity: Activity) => {
  if (activity.coverImage) {
    return getImageUrl(activity.coverImage)
  }
  if (activity.type === 'promotion') {
    return 'https://images.unsplash.com/photo-1556742049-0cfed4f6a45d?w=600&h=400&fit=crop'
  } else {
    return 'https://images.unsplash.com/photo-1534447677768-be436bb09401?w=600&h=400&fit=crop'
  }
}

const formatDate = (dateString: string) => {
  if (!dateString) return ''
  const date = new Date(dateString)
  return `${date.getFullYear()}/${String(date.getMonth() + 1).padStart(2, '0')}/${String(date.getDate()).padStart(2, '0')}`
}

const handleActivityClick = (activity: Activity) => {
  activityApi.incrementView(activity.id, activity.type)
  
  if (activity.type === 'promotion') {
    router.push(`/merchant/${activity.merchantId}`)
  } else if (activity.type === 'coupon') {
    router.push(`/merchant/${activity.merchantId}`)
  }
}

const handleClaimCoupon = async (activity: Activity) => {
  try {
    const userId = userStore.userId
    if (!userId) {
      ElMessage.error('请先登录')
      router.push('/login')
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
}

.header {
  text-align: center;
  margin-bottom: 60px;
}

.header h1 {
  font-size: 36px;
  color: #1a1a1a;
  margin-bottom: 10px;
}

.header p {
  font-size: 16px;
  color: #888;
}

.section-title {
  font-size: 24px;
  color: #1a1a1a;
  margin-bottom: 30px;
  display: flex;
  align-items: center;
  gap: 10px;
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
  background: white;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  cursor: pointer;
  transition: transform 0.3s ease, box-shadow 0.3s ease;
}

.hot-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 30px rgba(0, 0, 0, 0.12);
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
}

.hot-card-content .badge.promotion {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.hot-card-content .badge.coupon {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
  color: white;
}

.hot-card-content h3 {
  font-size: 28px;
  color: #1a1a1a;
  margin-bottom: 16px;
}

.hot-card-content .description {
  font-size: 16px;
  color: #666;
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
}

.hot-card-content .merchant-info span {
  font-size: 14px;
  color: #666;
}

.hot-card-content .time-info {
  font-size: 14px;
  color: #999;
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
  background: white;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
  cursor: pointer;
  transition: transform 0.3s ease, box-shadow 0.3s ease;
}

.activity-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 6px 20px rgba(0, 0, 0, 0.1);
}

.card-image {
  position: relative;
  height: 220px;
  overflow: hidden;
}

.card-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.4s ease;
}

.activity-card:hover .card-image img {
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
}

.card-image .badge.promotion {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.card-image .badge.coupon {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
  color: white;
}

.card-content {
  padding: 24px;
}

.card-content h3 {
  font-size: 18px;
  color: #1a1a1a;
  margin-bottom: 10px;
}

.card-content .description {
  font-size: 14px;
  color: #666;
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
}

.card-content .merchant-info span {
  font-size: 13px;
  color: #666;
}

.card-content .time-info {
  font-size: 13px;
  color: #999;
  margin-bottom: 16px;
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
