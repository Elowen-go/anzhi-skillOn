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
import { Bell, Clock, Location } from '@element-plus/icons-vue'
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

.announcement-card {
  margin-bottom: 24px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.announcement-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 500;
  color: #303133;
}

.announcement-content {
  padding: 12px;
  background-color: #f5f7fa;
  border-radius: 4px;
  line-height: 1.6;
  color: #606266;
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
  
  .services-list {
    grid-template-columns: 1fr;
  }
}
</style>
