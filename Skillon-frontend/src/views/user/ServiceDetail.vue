<template>
  <div class="service-detail">
    <el-skeleton v-if="loading" style="width: 100%">
      <template #template>
        <el-skeleton-item variant="p" style="height: 300px; margin-bottom: 24px" />
        <el-skeleton-item variant="p" style="height: 150px; margin-bottom: 24px" />
        <el-skeleton-item variant="p" style="height: 200px; margin-bottom: 24px" />
        <el-skeleton-item variant="p" style="height: 150px" />
      </template>
    </el-skeleton>
    
    <template v-else>
      <!-- 服务信息 -->
      <el-card class="service-info-card">
        <div class="service-header">
          <div class="service-images">
            <el-image :src="service.image" fit="cover" class="main-image" />
            <div class="image-list">
              <el-image :src="img" fit="cover" v-for="(img, index) in service.images" :key="index" class="thumb-image" />
            </div>
          </div>
          <div class="service-info">
            <h1 class="service-title">{{ service.title }}</h1>
            <div class="service-rating">
              <el-rate v-model="service.rating" disabled :max="5" show-score />
              <span class="rating-count">({{ service.ratingCount }}条评价)</span>
            </div>
            <div class="service-price">
              <span class="price">¥{{ service.price.toFixed(2) }}</span>
              <span class="sales">销量: {{ service.sales }}</span>
            </div>
            <div class="service-tags">
              <el-tag size="small" v-for="tag in service.tags" :key="tag">{{ tag }}</el-tag>
            </div>
            <div class="service-actions">
              <el-button type="primary" size="large" class="buy-button" @click="handleBuy">
                立即购买
              </el-button>
              <el-button :type="isCollected ? 'info' : 'default'" size="large" class="collect-button" @click="handleCollect" :loading="collectLoading">
                <el-icon><Star /></el-icon>
                {{ isCollected ? '已收藏' : '收藏' }}
              </el-button>
              <el-button size="large" class="chat-button" @click="handleChat">
                <el-icon><Message /></el-icon>
                联系商家
              </el-button>
            </div>
          </div>
        </div>
      </el-card>
      
      <!-- 商家信息 -->
      <el-card class="merchant-card">
        <template #header>
          <div class="card-header">
            <span>商家信息</span>
          </div>
        </template>
        <div class="merchant-info">
          <el-avatar :size="64" :src="service.merchantAvatar"></el-avatar>
          <div class="merchant-details">
            <h3 class="merchant-name">{{ service.merchantName }}</h3>
            <div class="merchant-stats">
              <span class="stat-item">服务数: {{ service.merchantServiceCount }}</span>
              <span class="stat-item">好评率: {{ service.merchantRating }}%</span>
              <span class="stat-item">入驻时间: {{ service.merchantJoinTime }}</span>
            </div>
          </div>
          <el-button type="primary" class="view-merchant" @click="handleViewMerchant">
            查看店铺
          </el-button>
        </div>
      </el-card>
      
      <!-- 服务详情 -->
      <el-card class="detail-card">
        <template #header>
          <div class="card-header">
            <span>服务详情</span>
          </div>
        </template>
        <div class="service-description">
          <p>{{ service.description }}</p>
          <div class="service-features">
            <h4>服务特色</h4>
            <ul>
              <li v-for="(feature, index) in service.features" :key="index">
                {{ feature }}
              </li>
            </ul>
          </div>
        </div>
      </el-card>
      
      <!-- 评价列表 -->
      <el-card class="evaluation-card">
        <template #header>
          <div class="card-header">
            <span>评价列表</span>
            <a href="#" class="view-all">查看全部</a>
          </div>
        </template>
        <div class="evaluation-list">
          <div class="evaluation-item" v-for="(evaluation, index) in service.evaluations" :key="index">
            <div class="evaluation-header">
              <div class="evaluation-user">
                <el-avatar :size="40" :src="evaluation.userAvatar"></el-avatar>
                <span class="username">{{ evaluation.username }}</span>
              </div>
              <div class="evaluation-rating">
                <el-rate v-model="evaluation.rating" disabled :max="5" />
                <span class="evaluation-time">{{ evaluation.createTime }}</span>
              </div>
            </div>
            <div class="evaluation-content">{{ evaluation.content }}</div>
            <div class="evaluation-images" v-if="evaluation.images && evaluation.images.length > 0">
              <el-image :src="img" fit="cover" v-for="(img, imgIndex) in evaluation.images" :key="imgIndex" class="eval-image" />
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
      </el-card>
    </template>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  Star,
  Message
} from '@element-plus/icons-vue'
import { serviceApi } from '../../api/service'
import { merchantApi } from '../../api/merchant'
import { collectionApi } from '../../api/collection'
import { evaluationApi } from '../../api/evaluation'

const router = useRouter()
const route = useRoute()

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
  const userId = localStorage.getItem('userId')
  if (userId) {
    return parseInt(userId) || null
  }
  return null
}

// 加载服务详情
const loadServiceDetail = async () => {
  try {
    loading.value = true
    const id = route.params.id as string
    console.log('Loading service detail for ID:', id)
    
    // 调用API获取服务详情
    const serviceData = await serviceApi.getServiceDetail(id) as any
    console.log('服务详情响应:', serviceData)
    
    // 检查serviceData和serviceData.data是否存在
    if (!serviceData || !serviceData.data) {
      console.error('Service data is null or undefined')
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
      ratingCount: 0, // 后端暂时没有这个字段
      sales: actualServiceData.orderCount || 0,
      description: actualServiceData.description || '',
      features: [], // 后端暂时没有这个字段
      image: actualServiceData.coverImage || '',
      images: images,
      tags: tags,
      merchantName: '', // 后端暂时没有这个字段
      merchantAvatar: '', // 后端暂时没有这个字段
      merchantServiceCount: 0, // 后端暂时没有这个字段
      merchantRating: 0, // 后端暂时没有这个字段
      merchantJoinTime: '', // 后端暂时没有这个字段
      evaluations: [] // 后端暂时没有这个字段
    }
    
    // 调用商家API获取商家信息
    try {
      if (actualServiceData.merchantId) {
        const merchantData = await merchantApi.getMerchantById(Number(actualServiceData.merchantId)) as any
        console.log('商家信息响应:', merchantData)
        
        let actualMerchantData = merchantData.data
        if (actualMerchantData?.data) {
          actualMerchantData = actualMerchantData.data
        }
        
        if (actualMerchantData) {
          service.value.merchantName = actualMerchantData.merchantName || actualMerchantData.name || ''
          let avatarUrl = actualMerchantData.logo || actualMerchantData.avatar || ''
          if (avatarUrl && !avatarUrl.startsWith('http')) {
            avatarUrl = '/api' + avatarUrl
          }
          service.value.merchantAvatar = avatarUrl
          service.value.merchantJoinTime = actualMerchantData.createTime || ''
        }
        
        // 获取商家服务数和好评率
        try {
          const servicesData = await serviceApi.getServicesByMerchantId(Number(actualServiceData.merchantId)) as any
          console.log('商家服务列表响应:', servicesData)
          
          let actualServicesData = servicesData.data
          if (actualServicesData?.data) {
            actualServicesData = actualServicesData.data
          }
          
          if (actualServicesData) {
            service.value.merchantServiceCount = actualServicesData.length
            
            // 计算好评率
            if (actualServicesData.length > 0) {
              let totalRating = 0
              let ratingCount = 0
              
              for (const serviceItem of actualServicesData) {
                if (serviceItem.id) {
                  try {
                    const rating = await evaluationApi.getMerchantAverageRating(Number(serviceItem.id).toString()) as any
                    console.log('服务评分响应:', rating)
                    
                    let actualRatingData = rating.data
                    if (actualRatingData?.data) {
                      actualRatingData = actualRatingData.data
                    }
                    
                    if (actualRatingData) {
                      totalRating += actualRatingData
                      ratingCount++
                    }
                  } catch (error) {
                    console.error('Failed to get service rating:', error)
                  }
                }
              }
              
              if (ratingCount > 0) {
                service.value.merchantRating = Math.round((totalRating / ratingCount) * 100) / 100
              }
            }
          }
        } catch (servicesError) {
          console.error('Failed to load merchant services:', servicesError)
        }
      }
    } catch (merchantError) {
      console.error('Failed to load merchant info:', merchantError)
    }
    
    console.log('Service detail loaded:', service.value)

    // 检查服务是否已被收藏
    await checkCollectionStatus()

    // 加载服务评价列表
    if (service.value.id) {
      try {
        const evaluationData = await evaluationApi.getServiceEvaluations(service.value.id) as any
        console.log('服务评价响应:', evaluationData)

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
        console.error('Failed to load service evaluations:', evalError)
      }
    }
  } catch (error) {
    console.error('Failed to load service detail:', error)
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
      const isCollectedStatus = await collectionApi.checkCollection(userId, service.value.id)
      console.log('Collection status:', isCollectedStatus)
      // 确保isCollectedStatus是布尔值，正确处理后端返回的数据结构
      isCollected.value = Boolean(isCollectedStatus?.data?.data)
    } catch (error) {
      console.error('Failed to check collection status:', error)
      // 出错时默认设为未收藏
      isCollected.value = false
    }
  } else {
    // 没有userId或serviceId时默认设为未收藏
    isCollected.value = false
  }
}

// 立即购买
const handleBuy = () => {
  console.log('立即购买:', service.value.id)
  // 跳转到订单创建页面
  router.push(`/user/order/create?serviceId=${service.value.id}`)
}

// 收藏
const handleCollect = async () => {
  const userId = getUserId()
  if (!userId) {
    ElMessage.warning('请先登录')
    router.push('/login')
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
      console.log('Remove collection result:', result)
      if (result?.data) {
        ElMessage.success('取消收藏成功')
        isCollected.value = false
      } else {
        ElMessage.error('取消收藏失败')
      }
    } else {
      // 添加收藏
      const result = await collectionApi.addCollection(userId, service.value.id)
      console.log('Add collection result:', result)
      if (result?.data) {
        ElMessage.success('收藏成功')
        isCollected.value = true
      } else {
        ElMessage.error('收藏失败，该服务已被收藏')
      }
    }
  } catch (error) {
    console.error('Failed to handle collection:', error)
    ElMessage.error(isCollected.value ? '取消收藏失败' : '收藏失败')
  } finally {
    collectLoading.value = false
  }
}

// 联系商家
const handleChat = () => {
  console.log('联系商家:', service.value.merchantName)
  // 跳转到聊天页面
  if (service.value.merchantId) {
    router.push(`/user/chat?merchantId=${service.value.merchantId}`)
  } else {
    ElMessage.error('商家信息不存在')
  }
}

// 查看店铺
const handleViewMerchant = () => {
  console.log('查看店铺:', service.value.merchantName)
  // 跳转到商家店铺页面
  if (service.value.merchantId) {
    router.push(`/user/merchant/${service.value.merchantId}`)
  } else {
    ElMessage.error('商家信息不存在')
  }
}

onMounted(() => {
  // 加载服务详情
  loadServiceDetail()
})
</script>

<style scoped>
.service-detail {
  padding: 0;
}

.service-info-card {
  margin-bottom: 24px;
}

.service-header {
  display: flex;
  gap: 24px;
}

.service-images {
  flex: 0 0 400px;
}

.main-image {
  width: 100%;
  height: 300px;
  border-radius: 8px;
  margin-bottom: 12px;
}

.image-list {
  display: flex;
  gap: 12px;
}

.thumb-image {
  width: 80px;
  height: 80px;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.3s;
}

.thumb-image:hover {
  transform: scale(1.05);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.service-info {
  flex: 1;
}

.service-title {
  font-size: 24px;
  font-weight: bold;
  margin-bottom: 16px;
  color: #303133;
}

.service-rating {
  display: flex;
  align-items: center;
  margin-bottom: 16px;
}

.rating-count {
  margin-left: 12px;
  font-size: 14px;
  color: #909399;
}

.service-price {
  display: flex;
  align-items: center;
  margin-bottom: 16px;
}

.price {
  font-size: 28px;
  font-weight: bold;
  color: #F56C6C;
  margin-right: 24px;
}

.sales {
  font-size: 14px;
  color: #909399;
}

.service-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 24px;
}

.service-actions {
  display: flex;
  gap: 12px;
}

.buy-button {
  flex: 1;
}

.collect-button {
  /* 确保已收藏状态显示为浅蓝色 */
  &.el-button--info {
    --el-button-bg-color: #ecf5ff;
    --el-button-border-color: #d9ecff;
    --el-button-text-color: #409eff;
  }
}

.merchant-card {
  margin-bottom: 24px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.merchant-info {
  display: flex;
  align-items: center;
  gap: 24px;
}

.merchant-details {
  flex: 1;
}

.merchant-name {
  font-size: 18px;
  font-weight: 500;
  margin-bottom: 8px;
  color: #303133;
}

.merchant-stats {
  display: flex;
  gap: 24px;
  font-size: 14px;
  color: #606266;
}

.detail-card {
  margin-bottom: 24px;
}

.service-description {
  line-height: 1.6;
  color: #303133;
}

.service-features {
  margin-top: 24px;
}

.service-features h4 {
  margin-bottom: 12px;
  font-size: 16px;
  font-weight: 500;
  color: #303133;
}

.service-features ul {
  list-style: disc;
  padding-left: 24px;
}

.service-features li {
  margin-bottom: 8px;
  color: #606266;
}

.evaluation-card {
  margin-bottom: 24px;
}

.view-all {
  color: #409EFF;
  text-decoration: none;
  font-size: 14px;
  transition: color 0.3s;
}

.view-all:hover {
  color: #66b1ff;
}

.evaluation-item {
  padding: 20px 0;
  border-bottom: 1px solid #e8e8e8;
}

.evaluation-item:last-child {
  border-bottom: none;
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

.username {
  font-size: 14px;
  font-weight: 500;
  color: #303133;
}

.evaluation-rating {
  display: flex;
  align-items: center;
  gap: 12px;
}

.evaluation-time {
  font-size: 12px;
  color: #909399;
}

.evaluation-content {
  margin-bottom: 12px;
  line-height: 1.6;
  color: #606266;
}

.evaluation-images {
  display: flex;
  gap: 12px;
}

.eval-image {
  width: 80px;
  height: 80px;
  border-radius: 4px;
}

.merchant-reply {
  margin-top: 12px;
  padding: 12px;
  background-color: #f5f7fa;
  border-radius: 4px;
}

.reply-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.reply-label {
  font-size: 12px;
  font-weight: 500;
  color: #409eff;
}

.reply-time {
  font-size: 10px;
  color: #909399;
}

.reply-content {
  font-size: 12px;
  line-height: 1.5;
  color: #606266;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .service-header {
    flex-direction: column;
  }
  
  .service-images {
    flex: 1;
    width: 100%;
  }
  
  .main-image {
    height: 200px;
  }
  
  .service-actions {
    flex-direction: column;
  }
  
  .merchant-info {
    flex-direction: column;
    align-items: flex-start;
  }
  
  .merchant-stats {
    flex-wrap: wrap;
  }
}
</style>
