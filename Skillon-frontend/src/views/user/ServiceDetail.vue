<template>
  <div class="service-detail">
    <div v-if="loading" class="loading-skeleton">
      <div class="skeleton-card" style="height: 300px" />
      <div class="skeleton-card" style="height: 150px" />
      <div class="skeleton-card" style="height: 200px" />
      <div class="skeleton-card" style="height: 150px" />
    </div>
    
    <template v-else>
      <!-- 服务信息 -->
      <div class="neumorphic-card" style="position: relative;">
        <button class="back-btn-top" @click="$router.back()">
          <el-icon><ArrowLeft /></el-icon>
          返回
        </button>
        <div class="service-header">
          <div class="service-images">
            <el-image :src="getImageUrl(service.image)" fit="cover" class="main-image"></el-image>
            <div class="image-list">
              <el-image :src="getImageUrl(img)" fit="cover" v-for="(img, index) in service.images" :key="index" class="thumb-image"></el-image>
            </div>
          </div>
          <div class="service-info">
            <h1 class="service-title">{{ service.title }}</h1>
            <div class="service-rating">
              <el-rate v-model="service.rating" disabled :max="5" show-score text-color="#D4A373"></el-rate>
              <span class="rating-count">({{ service.ratingCount }}条评价)</span>
            </div>
            <div class="service-price">
              <span class="price">¥{{ service.price.toFixed(2) }}</span>
              <span class="sales">销量: {{ service.sales }}</span>
            </div>
            <div class="service-tags">
              <span class="neumorphic-tag" v-for="tag in service.tags" :key="tag">{{ tag }}</span>
            </div>
            <div class="service-actions">
              <button class="neumorphic-btn primary" @click="handleBuy">立即购买</button>
              <button class="neumorphic-btn" :class="{ 'collected': isCollected }" @click="handleCollect" :disabled="collectLoading">
                <el-icon><Star /></el-icon>
                {{ isCollected ? '已收藏' : '收藏' }}
              </button>
              <button class="neumorphic-btn outline" @click="handleChat">
                <el-icon><Message /></el-icon>
                联系商家
              </button>
            </div>
          </div>
        </div>
      </div>
      
      <!-- 商家信息 -->
      <div class="neumorphic-card">
        <div class="card-header">
          <span class="card-header-title">商家信息</span>
        </div>
        <div class="merchant-info">
          <img :src="getImageUrl(service.merchantAvatar)" class="merchant-avatar" />
          <div class="merchant-details">
            <h3 class="merchant-name">{{ service.merchantName }}</h3>
            <div class="merchant-stats">
              <span>服务数: {{ service.merchantServiceCount }}</span>
              <span>好评率: {{ service.merchantRating }}%</span>
              <span>入驻时间: {{ service.merchantJoinTime }}</span>
            </div>
          </div>
          <button class="neumorphic-btn small" @click="handleViewMerchant">查看店铺</button>
        </div>
      </div>
      
      <!-- 服务详情 -->
      <div class="neumorphic-card">
        <div class="card-header">
          <span class="card-header-title">服务详情</span>
        </div>
        <div class="service-description">
          <p>{{ service.description }}</p>
          <div class="service-features">
            <h4>服务特色</h4>
            <ul>
              <li v-for="(feature, index) in service.features" :key="index">{{ feature }}</li>
            </ul>
          </div>
        </div>
      </div>
      
      <!-- 评价列表 -->
      <div class="neumorphic-card">
        <div class="card-header">
          <span class="card-header-title">评价列表</span>
          <a href="#" class="view-all">查看全部</a>
        </div>
        <div class="evaluation-list">
          <div v-if="service.evaluations.length === 0" class="evaluation-empty">
            <div class="empty-icon">
              <svg viewBox="0 0 1024 1024" fill="#A6A09A">
                <path d="M512 64C264.6 64 64 264.6 64 512s200.6 448 448 448 448-200.6 448-448S759.4 64 512 64zm0 820c-205.4 0-372-166.6-372-372s166.6-372 372-372 372 166.6 372 372-166.6 372-372 372z"></path>
                <path d="M352 448m-32 0a32 32 0 1 0 64 0 32 32 0 1 0-64 0ZM672 448m-32 0a32 32 0 1 0 64 0 32 32 0 1 0-64 0ZM512 544c-53 0-96 43-96 96s43 96 96 96 96-43 96-96-43-96-96-96zm0 144c-26.5 0-48-21.5-48-48s21.5-48 48-48 48 21.5 48 48-21.5 48-48 48z"></path>
              </svg>
            </div>
            <p class="empty-text">暂无评价</p>
            <p class="empty-desc">该服务还没有收到评价</p>
          </div>
          <div class="evaluation-item" v-for="(evaluation, index) in service.evaluations" :key="index" v-else>
            <div class="evaluation-header">
              <div class="evaluation-user">
                <img :src="getImageUrl(evaluation.userAvatar)" class="eval-avatar" />
                <span class="username">{{ evaluation.username }}</span>
              </div>
              <div class="evaluation-rating">
                <el-rate v-model="evaluation.rating" disabled :max="5"></el-rate>
                <span class="evaluation-time">{{ evaluation.createTime }}</span>
              </div>
            </div>
            <div class="evaluation-content">{{ evaluation.content }}</div>
            <div class="evaluation-images" v-if="evaluation.images && evaluation.images.length > 0">
              <el-image :src="getImageUrl(img)" fit="cover" v-for="(img, imgIndex) in evaluation.images" :key="imgIndex" class="eval-image"></el-image>
            </div>
            <div class="merchant-reply" v-if="evaluation.merchantReply">
              <div class="reply-header">
                <span class="reply-label">商家回复：</span>
                <span class="reply-time">{{ evaluation.replyTime }}</span>
              </div>
              <div class="reply-content">{{ evaluation.merchantReply }}</div>
            </div>
          </div>
        </div>
      </div>
    </template>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  Star,
  Message,
  ArrowLeft
} from '@element-plus/icons-vue'
import { serviceApi } from '../../api/service'
import { merchantApi } from '../../api/merchant'
import { collectionApi } from '../../api/collection'
import { evaluationApi } from '../../api/evaluation'
import { useUserStore } from '../../stores/user'
import { promptLogin } from '../../utils/loginPrompt'
import { getImageUrl } from '../../utils/url'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

// 服务信息
const service = ref({
  id: '',
  merchantId: '',
  title: '',
  price: 0,
  rating: 0,
  ratingCount: 0,
  sales: 0,
  description: '',
  features: [] as string[],
  image: '',
  images: [] as string[],
  tags: [] as string[],
  merchantName: '',
  merchantAvatar: '',
  merchantServiceCount: 0,
  merchantRating: 0,
  merchantJoinTime: '',
  evaluations: [] as Array<{
    id: number
    username: string
    userAvatar: string
    rating: number
    content: string
    createTime: string
    merchantReply: string
    replyTime: string
    images: string[]
  }>
})

// 收藏状态
const isCollected = ref(false)
// 加载状态
const loading = ref(true)
// 收藏操作加载状态
const collectLoading = ref(false)

// 从localStorage获取用户信息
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

// 加载服务详情
const loadServiceDetail = async () => {
  try {
    loading.value = true
    const id = route.params.id as string
    
    // 调用API获取服务详情
    const serviceData = await serviceApi.getServiceDetail(id) as any
    
    // 检查serviceData和serviceData.data是否存在
    if (!serviceData || !serviceData.data) {
      ElMessage.error('服务不存在或已被删除')
      return
    }
    
    // 获取实际的服务数据
    let actualServiceData = serviceData.data
    
    // 检查是否需要进一步获取data字段
    if (actualServiceData.data) {
      actualServiceData = actualServiceData.data
    }
    
    // 处理标签数组
    const tags = actualServiceData.tags ? actualServiceData.tags.split(',').map((tag: string) => tag.trim()) : []
    
    // 处理图片数组
    const images = actualServiceData.detailImages ? actualServiceData.detailImages.split(',').map((img: string) => img.trim()) : []
    
    // 映射API响应数据到service对象
        service.value = {
          id: actualServiceData.id?.toString() || '',
          merchantId: actualServiceData.merchantId?.toString() || '',
          title: actualServiceData.title || '',
          price: actualServiceData.price || 0,
          rating: actualServiceData.rating || 0,
          ratingCount: actualServiceData.ratingCount || 0,
          sales: actualServiceData.orderCount || 0,
          description: actualServiceData.description || '',
          features: [], // 后端暂时没有这个字段
          image: actualServiceData.coverImage || '',
          images: images,
          tags: tags,
          merchantName: '', // 后面获取商家信息
          merchantAvatar: '', // 后面获取商家信息
          merchantServiceCount: 0, // 后面获取商家信息
          merchantRating: 0, // 后面获取商家信息
          merchantJoinTime: '', // 后面获取商家信息
          evaluations: [] // 后面获取评价信息
        }
    
    // 调用商家API获取商家信息
    try {
      if (actualServiceData.merchantId) {
        const merchantData = await merchantApi.getMerchantById(String(actualServiceData.merchantId)) as any
        
        let actualMerchantData = merchantData.data
        if (actualMerchantData?.data) {
          actualMerchantData = actualMerchantData.data
        }
        
        if (actualMerchantData) {
          service.value.merchantName = actualMerchantData.merchantName || actualMerchantData.name || ''
          let avatarUrl = actualMerchantData.logo || actualMerchantData.avatar || ''
          service.value.merchantAvatar = avatarUrl
          service.value.merchantJoinTime = formatDate(actualMerchantData.createTime || '')
          // 好评率：如果后端返回0-5的评分，转换为百分比（5=100%）
          const rawRating = actualMerchantData.rating || 0
          service.value.merchantRating = rawRating > 1 ? Math.round(rawRating * 20) : Math.round(rawRating * 100)

          // 调用服务列表API获取真实服务数量
          try {
            const servicesData = await serviceApi.getServicesByMerchantId(String(actualServiceData.merchantId)) as any
            const servicesList = servicesData?.data || servicesData?.records || []
            service.value.merchantServiceCount = Array.isArray(servicesList) ? servicesList.length : 0
          } catch {
            service.value.merchantServiceCount = 0
          }
        }
      }
    } catch (merchantError) {
    }

    // 检查服务是否已被收藏
    await checkCollectionStatus()

    // 加载服务评价列表
    if (service.value.id) {
      try {
        const evaluationData = await evaluationApi.getServiceEvaluations(service.value.id) as any

        if (evaluationData && evaluationData.data) {
          const actualData = evaluationData.data.data || evaluationData.data
          if (actualData && actualData.list) {
            service.value.evaluations = actualData.list.map((evalItem: any) => ({
              id: evalItem.id,
              username: evalItem.username || '匿名用户',
              userAvatar: evalItem.userAvatar || '',
              rating: evalItem.rating || 5,
              content: evalItem.content || '',
              createTime: evalItem.createTime || '',
              merchantReply: evalItem.merchantReply || '',
              replyTime: evalItem.replyTime || '',
              images: evalItem.images ? (typeof evalItem.images === 'string' ? evalItem.images.split(',') : evalItem.images) : []
            }))
            // 更新评分和评价数量
            if (actualData.rating) {
              service.value.rating = actualData.rating
            }
            if (actualData.total) {
              service.value.ratingCount = actualData.total
            }
          }
        }
      } catch (evalError) {
      }
    }
  } catch (error) {
    ElMessage.error('加载服务详情失败')
  } finally {
    loading.value = false
  }
}

// 检查服务是否已被收藏
const checkCollectionStatus = async () => {
  const userId = getUserId()
  if (userId && service.value.id) {
    try {
      const res = await collectionApi.checkCollection(userId, service.value.id)
      // 兼容多种返回结构: res.data / res.data.data / res.data === true
      const collected = res?.data?.data ?? res?.data ?? res
      isCollected.value = Boolean(collected)
    } catch (error) {
      isCollected.value = false
    }
  } else {
    isCollected.value = false
  }
}

// 立即购买
const handleBuy = () => {
  if (!getUserId()) {
    promptLogin()
    return
  }

  // 跳转到订单创建页面
  router.push(`/user/order/create?serviceId=${service.value.id}`)
}

// 收藏
const handleCollect = async () => {
  const userId = getUserId()
  if (!userId) {
    promptLogin()
    return
  }
  
  if (!service.value.id) {
    ElMessage.error('服务ID不存在')
    return
  }
  
  collectLoading.value = true
  try {
    if (isCollected.value) {
      // 取消收藏
      const result = await collectionApi.removeCollection(userId, service.value.id)
      if (result?.data) {
        ElMessage.success('取消收藏成功')
        isCollected.value = false
      } else {
        ElMessage.error('取消收藏失败')
      }
    } else {
      // 添加收藏
      const result = await collectionApi.addCollection(userId, service.value.id)
      if (result?.data) {
        ElMessage.success('收藏成功')
        isCollected.value = true
      } else {
        ElMessage.error('收藏失败，该服务已被收藏')
      }
    }
  } catch (error) {
    ElMessage.error(isCollected.value ? '取消收藏失败' : '收藏失败')
  } finally {
    collectLoading.value = false
  }
}

// 联系商家
const handleChat = () => {
  if (!getUserId()) {
    promptLogin()
    return
  }

  // 跳转到聊天页面
  if (service.value.merchantId) {
    router.push(`/user/chat?merchantId=${service.value.merchantId}`)
  } else {
    ElMessage.error('商家信息不存在')
  }
}

// 格式化日期
const formatDate = (time: string) => {
  if (!time) return ''
  const date = new Date(time)
  const now = new Date()
  const diff = now.getTime() - date.getTime()
  const oneDay = 24 * 60 * 60 * 1000

  if (diff < oneDay) {
    return '今天'
  } else if (diff < 2 * oneDay) {
    return '昨天'
  } else if (diff < 7 * oneDay) {
    return `${Math.floor(diff / oneDay)}天前`
  } else {
    return date.toLocaleDateString('zh-CN', { year: 'numeric', month: '2-digit', day: '2-digit' })
  }
}

// 查看店铺
const handleViewMerchant = () => {
  // 跳转到商家店铺页面
  if (service.value.merchantId) {
    router.push(`/user/merchant/${service.value.merchantId}`)
  } else {
    ElMessage.error('商家信息不存在')
  }
}

onMounted(() => {
  userStore.restoreState()
  // 加载服务详情
  loadServiceDetail()
})
</script>

<style scoped>
.service-detail {
  max-width: 1200px;
  margin: 0 auto;
  padding: 24px 20px;
  min-height: 100vh;
  background: #EBE5DF;
}

/* 骨架屏 */
.loading-skeleton {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.skeleton-card {
  background: #EBE5DF;
  border-radius: 24px;
  box-shadow: inset 6px 6px 12px #cdc7c0, inset -6px -6px 12px #ffffff;
  animation: pulse 1.5s ease-in-out infinite;
}

@keyframes pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.5; }
}

/* 新拟态卡片 */
.neumorphic-card {
  background: #EBE5DF;
  border-radius: 24px;
  padding: 28px;
  margin-bottom: 20px;
  box-shadow: 8px 8px 16px #cdc7c0, -8px -8px 16px #ffffff;
  border: 1px solid rgba(255, 255, 255, 0.3);
}

.back-btn-top {
  position: absolute;
  top: 16px;
  right: 16px;
  background: #EBE5DF;
  border: none;
  border-radius: 12px;
  color: #4A4238;
  box-shadow: 3px 3px 6px #cdc7c0, -3px -3px 6px #ffffff;
  transition: all 0.3s ease;
  padding: 8px 16px;
  font-size: 14px;
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 4px;
  z-index: 10;
}

.back-btn-top:hover {
  color: #D4A373;
  box-shadow: 4px 4px 8px #cdc7c0, -4px -4px 8px #ffffff;
}

.back-btn-top:active {
  box-shadow: inset 2px 2px 4px #cdc7c0, inset -2px -2px 4px #ffffff;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 16px;
  border-bottom: 1px solid rgba(205, 199, 192, 0.3);
}

.card-header-title {
  font-size: 18px;
  font-weight: 600;
  color: #4A4238;
}

/* 服务头部 */
.service-header {
  display: flex;
  gap: 28px;
}

.service-images {
  flex: 0 0 420px;
}

.main-image {
  width: 100%;
  height: 300px;
  border-radius: 16px;
  margin-bottom: 12px;
  box-shadow: 4px 4px 8px #cdc7c0, -4px -4px 8px #ffffff;
}

.image-list {
  display: flex;
  gap: 12px;
}

.thumb-image {
  width: 80px;
  height: 80px;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 3px 3px 6px #cdc7c0, -3px -3px 6px #ffffff;
}

.thumb-image:hover {
  transform: translateY(-3px);
  box-shadow: 5px 5px 10px #cdc7c0, -5px -5px 10px #ffffff;
}

.service-info {
  flex: 1;
}

.service-title {
  font-size: 26px;
  font-weight: 700;
  margin-bottom: 16px;
  color: #4A4238;
}

.service-rating {
  display: flex;
  align-items: center;
  margin-bottom: 16px;
}

.rating-count {
  margin-left: 12px;
  font-size: 14px;
  color: #857F79;
}

.service-price {
  display: flex;
  align-items: center;
  margin-bottom: 16px;
  gap: 24px;
}

.price {
  font-size: 32px;
  font-weight: 700;
  color: #E29578;
}

.sales {
  font-size: 14px;
  color: #857F79;
}

.service-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 24px;
}

.neumorphic-tag {
  padding: 6px 14px;
  background: #EBE5DF;
  border-radius: 20px;
  font-size: 13px;
  color: #857F79;
  box-shadow: inset 3px 3px 6px #cdc7c0, inset -3px -3px 6px #ffffff;
}

.service-actions {
  display: flex;
  gap: 12px;
}

/* 新拟态按钮 */
.neumorphic-btn {
  padding: 12px 24px;
  border: none;
  border-radius: 16px;
  font-size: 15px;
  font-weight: 600;
  cursor: pointer;
  background: #EBE5DF;
  color: #4A4238;
  box-shadow: 5px 5px 10px #cdc7c0, -5px -5px 10px #ffffff;
  transition: all 0.3s ease;
  display: inline-flex;
  align-items: center;
  gap: 8px;
}

.neumorphic-btn:hover {
  transform: translateY(-2px);
  box-shadow: 7px 7px 14px #cdc7c0, -7px -7px 14px #ffffff;
  color: #D4A373;
}

.neumorphic-btn:active {
  transform: translateY(0);
  box-shadow: inset 4px 4px 8px #cdc7c0, inset -4px -4px 8px #ffffff;
}

.neumorphic-btn.primary {
  background: #D4A373;
  color: #fff;
  box-shadow: 5px 5px 10px #c4a078, -5px -5px 10px #e8c49a;
}

.neumorphic-btn.primary:hover {
  background: #b58658;
  color: #fff;
  transform: translateY(-2px);
  box-shadow: 7px 7px 14px #bba693, -7px -7px 14px #f5dbb5;
}

.neumorphic-btn.primary:active {
  background: #b58658;
  transform: translateY(0);
  box-shadow: inset 4px 4px 8px #a89380, inset -4px -4px 8px #dab394;
}

.neumorphic-btn.collected {
  background: rgba(212, 163, 115, 0.15);
  color: #D4A373;
  box-shadow: inset 4px 4px 8px #cdc7c0, inset -4px -4px 8px #ffffff;
}

.neumorphic-btn.collected .el-icon {
  color: #D4A373;
}

.neumorphic-btn.collected:hover {
  color: #D4A373;
  box-shadow: inset 4px 4px 8px #cdc7c0, inset -4px -4px 8px #ffffff;
  transform: none;
}

.neumorphic-btn.outline {
  box-shadow: 5px 5px 10px #cdc7c0, -5px -5px 10px #ffffff;
}

.neumorphic-btn.small {
  padding: 10px 20px;
  font-size: 13px;
  border-radius: 14px;
}

/* 商家信息 */
.merchant-info {
  display: flex;
  align-items: center;
  gap: 20px;
}

.merchant-avatar {
  width: 64px;
  height: 64px;
  border-radius: 50%;
  object-fit: cover;
  box-shadow: 4px 4px 8px #cdc7c0, -4px -4px 8px #ffffff;
  border: 2px solid rgba(255, 255, 255, 0.5);
}

.merchant-details {
  flex: 1;
}

.merchant-name {
  font-size: 18px;
  font-weight: 600;
  margin-bottom: 8px;
  color: #4A4238;
}

.merchant-stats {
  display: flex;
  gap: 20px;
  font-size: 14px;
  color: #857F79;
}

/* 服务详情 */
.service-description {
  line-height: 1.8;
  color: #4A4238;
  font-size: 15px;
}

.service-features {
  margin-top: 24px;
}

.service-features h4 {
  margin-bottom: 12px;
  font-size: 16px;
  font-weight: 600;
  color: #4A4238;
}

.service-features ul {
  list-style: none;
  padding: 0;
}

.service-features li {
  margin-bottom: 10px;
  color: #857F79;
  padding-left: 20px;
  position: relative;
}

.service-features li::before {
  content: '•';
  position: absolute;
  left: 4px;
  color: #D4A373;
  font-weight: bold;
}

/* 评价列表 */
.view-all {
  color: #D4A373;
  text-decoration: none;
  font-size: 14px;
  font-weight: 500;
  transition: color 0.3s;
}

.view-all:hover {
  color: #b58658;
}

.evaluation-item {
  padding: 20px 0;
  border-bottom: 1px solid rgba(205, 199, 192, 0.3);
}

.evaluation-item:last-child {
  border-bottom: none;
  padding-bottom: 0;
}

/* 空评价提示 */
.evaluation-empty {
  text-align: center;
  padding: 24px 0;
}

.empty-icon {
  margin-bottom: 8px;
}

.empty-icon svg {
  width: 36px;
  height: 36px;
}

.empty-text {
  font-size: 14px;
  font-weight: 600;
  color: #4A4238;
  margin: 0 0 4px 0;
}

.empty-desc {
  font-size: 12px;
  color: #A6A09A;
  margin: 0;
}

.evaluation-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.evaluation-user {
  display: flex;
  align-items: center;
  gap: 12px;
}

.eval-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  object-fit: cover;
  box-shadow: 3px 3px 6px #cdc7c0, -3px -3px 6px #ffffff;
  border: 2px solid rgba(255, 255, 255, 0.5);
}

.username {
  font-size: 14px;
  font-weight: 600;
  color: #4A4238;
}

.evaluation-rating {
  display: flex;
  align-items: center;
  gap: 12px;
}

.evaluation-time {
  font-size: 12px;
  color: #A6A09A;
}

.evaluation-content {
  margin-bottom: 12px;
  line-height: 1.6;
  color: #857F79;
  font-size: 14px;
}

.evaluation-images {
  display: flex;
  gap: 12px;
}

.eval-image {
  width: 80px;
  height: 80px;
  border-radius: 12px;
  box-shadow: 3px 3px 6px #cdc7c0, -3px -3px 6px #ffffff;
}

.merchant-reply {
  margin-top: 12px;
  padding: 16px;
  background: #EBE5DF;
  border-radius: 14px;
  box-shadow: inset 4px 4px 8px #cdc7c0, inset -4px -4px 8px #ffffff;
}

.reply-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.reply-label {
  font-size: 12px;
  font-weight: 600;
  color: #D4A373;
}

.reply-time {
  font-size: 10px;
  color: #A6A09A;
}

.reply-content {
  font-size: 13px;
  line-height: 1.5;
  color: #857F79;
}

/* el-rate 主题色调整 */
:deep(.el-rate__icon) {
  color: #d4c8b8 !important;
  font-size: 18px !important;
}

:deep(.el-rate__icon.is-active) {
  color: #D4A373 !important;
}

/* 响应式 */
@media (max-width: 900px) {
  .service-header {
    flex-direction: column;
  }

  .service-images {
    flex: 1;
    width: 100%;
  }

  .main-image {
    height: 240px;
  }

  .service-actions {
    flex-direction: column;
  }

  .neumorphic-btn {
    justify-content: center;
  }

  .merchant-info {
    flex-direction: column;
    align-items: flex-start;
  }

  .merchant-stats {
    flex-wrap: wrap;
  }

  .neumorphic-card {
    padding: 20px;
  }
}

@media (max-width: 576px) {
  .service-detail {
    padding: 16px 12px;
  }

  .service-title {
    font-size: 22px;
  }

  .price {
    font-size: 26px;
  }

  .main-image {
    height: 200px;
  }
}
</style>
