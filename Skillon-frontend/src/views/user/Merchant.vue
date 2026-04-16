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
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { merchantApi } from '../../api/merchant'
import { serviceApi } from '../../api/service'
import { evaluationApi } from '../../api/evaluation'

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
  joinTime: ''
})

// 服务列表
const services = ref([] as any[])

// 加载状态
const loading = ref(true)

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
      
      merchant.value = {
        id: actualMerchantData.id?.toString() || '',
        name: actualMerchantData.name || '',
        avatar: actualMerchantData.avatar || '',
        description: actualMerchantData.description || '',
        serviceCount: 0, // 稍后计算
        rating: 0, // 稍后计算
        joinTime: actualMerchantData.createTime || ''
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

// 查看服务详情
const handleViewService = (serviceId: string) => {
  router.push(`/user/service/${serviceId}`)
}

onMounted(() => {
  loadMerchantInfo()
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
}

.services-card {
  margin-bottom: 24px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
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
  
  .services-list {
    grid-template-columns: 1fr;
  }
}
</style>