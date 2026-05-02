<template>
  <div class="home" :style="{ backgroundImage: `url(${bgImage})` }">
    <!-- 英雄区域 -->
    <section class="hero-section">
      <div class="hero-container">
        <div class="hero-text">
          <h1 class="hero-title">
            Let's <span class="highlight">EXPLORE</span><br>
            技能服务与交换
          </h1>
          <p class="hero-subtitle">Skillon 是一个连接服务提供者和技能交换者的平台，让每个人都能发挥自己的特长，学习新技能，共同成长。</p>
          <div class="hero-search">
            <el-input
              v-model="searchKeyword"
              placeholder="搜索服务或技能"
              class="hero-search-input"
              prefix-icon="Search"
              @keyup.enter="handleSearch"
            />
            <el-button type="primary" class="hero-search-button" @click="handleSearch">
              搜索
            </el-button>
          </div>
        </div>
        <div class="hero-image">
          <img src="https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=people%20exchanging%20skills%20and%20services%20in%20a%20modern%20setting&image_size=landscape_16_9" alt="技能交换与服务" />
        </div>
      </div>
    </section>
    
    <!-- 服务分类 -->
    <section class="category-section">
      <div class="container">
        <h2 class="section-title">服务分类</h2>
        <div class="category-grid">
          <div class="category-card" v-for="category in categories" :key="category.id" @click="handleCategoryClick(category.id)">
            <div class="category-icon" :style="{ backgroundColor: categoryColorMap[category.id] || '#409EFF' }">
              <el-icon :size="40"><component :is="categoryIconMap[category.id] || Monitor" /></el-icon>
            </div>
            <div class="category-name">{{ category.name }}</div>
          </div>
        </div>
      </div>
    </section>
    
    <!-- 二级分类抽屉 -->
    <el-drawer
      v-model="drawerVisible"
      :title="selectedCategory?.name || '选择分类'"
      direction="rtl"
      size="400px"
    >
      <div class="subcategory-content">
        <el-empty v-if="!selectedCategory?.children || selectedCategory.children.length === 0" description="暂无二级分类" />
        <div v-else class="subcategory-grid">
          <div
            class="subcategory-item"
            v-for="subcategory in selectedCategory.children"
            :key="subcategory.id"
            @click="selectSubcategory(subcategory.id)"
          >
            <span class="subcategory-name">{{ subcategory.name }}</span>
          </div>
        </div>
      </div>
    </el-drawer>
    
    <!-- 热门服务 -->
    <section class="service-section">
      <div class="container">
        <div class="section-header">
          <h2 class="section-title">热门服务</h2>
          <a href="/user/services" class="view-more">查看更多</a>
        </div>
        <div class="service-grid">
          <div class="service-card" v-for="service in recommendedServices" :key="service.id" @click="handleServiceClick(service.id)">
            <div class="service-image">
          <img :src="getImageUrl(service.image)" :alt="service.title" />
        </div>
            <div class="service-content">
              <h3 class="service-title">{{ service.title }}</h3>
              <div class="service-info">
                <span class="service-price">¥{{ service.price ? service.price.toFixed(2) : '0.00' }}</span>
                <div class="service-rating">
                  <el-rate v-model="service.rating" disabled :max="5" show-score />
                  <span class="rating-count">({{ service.ratingCount }})</span>
                </div>
              </div>
              <div class="service-merchant">{{ service.merchantName }}</div>
              <div class="service-tags">
                <el-tag size="small" v-for="tag in service.tags" :key="tag">{{ tag }}</el-tag>
              </div>
            </div>
          </div>
        </div>
      </div>
    </section>
    
    <!-- 热门技能交换 -->
    <section class="skill-section">
      <div class="container">
        <div class="section-header">
          <h2 class="section-title">热门技能交换</h2>
          <a href="/user/skill-exchanges" class="view-more">查看更多</a>
        </div>
        <div class="skill-grid">
          <el-card
            v-for="skill in skillExchanges"
            :key="skill.id"
            class="skill-card"
            :body-style="{ padding: '0' }"
            @click="handleSkillClick(skill.id)"
          >
            <div class="skill-card-content">
              <div class="skill-image">
                <img :src="getImageUrl(skill.image)" alt="技能图片" />
              </div>
              <div class="skill-info">
                <h3 class="skill-title">{{ skill.title }}</h3>
                <div class="skill-meta">
                  <span class="skill-category">{{ skill.category }}</span>
                  <span class="skill-user">{{ skill.username }}</span>
                  <span class="skill-city">{{ skill.city }}</span>
                  <span class="skill-learn-type">{{ skill.learnType }}</span>
                </div>
                <p class="skill-description">{{ skill.description }}</p>
                <div class="skill-tags">
                  <el-tag
                    v-for="tag in skill.tags"
                    :key="tag"
                    size="small"
                    effect="plain"
                  >
                    {{ tag }}
                  </el-tag>
                </div>
                <div class="skill-actions">
                  <el-button type="primary" size="small" @click.stop="handleSkillClick(skill.id)">
                    查看详情
                  </el-button>
                </div>
              </div>
            </div>
          </el-card>
        </div>
      </div>
    </section>
    
    <!-- 行动号召 -->
    <section class="cta-section">
      <div class="container">
        <div class="cta-content">
          <!-- 环绕图标 -->
          <div class="cta-icons">
            <div class="cta-icon icon-1">
              <el-icon :size="24"><Opportunity /></el-icon>
            </div>
            <div class="cta-icon icon-2">
              <el-icon :size="24"><Share /></el-icon>
            </div>
            <div class="cta-icon icon-3">
              <el-icon :size="24"><Star /></el-icon>
            </div>
            <div class="cta-icon icon-4">
              <el-icon :size="24"><ChatDotRound /></el-icon>
            </div>
          </div>
          
          <!-- 中心内容 -->
          <div class="cta-center">
            <h2 class="cta-title">准备好开始你的技能之旅了吗？</h2>
            <p class="cta-subtitle">加入 Skillon 社区，发现无限可能</p>
            <div class="cta-buttons">
              <el-button type="primary" size="large" @click="goToServices">浏览服务</el-button>
              <el-button type="info" size="large" @click="goToSkillExchanges">技能交换</el-button>
            </div>
          </div>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { serviceApi } from '../../api/service'
import { skillExchangeApi } from '../../api/skillexchange'
import { categoryApi, type Category } from '../../api/category'
import { getImageUrl } from '../../utils/url'
import bgImage from '../../assets/bg.jpg'
import { 
  Opportunity, 
  Share, 
  Trophy, 
  UserFilled, 
  Star, 
  Connection, 
  MagicStick,
  ChatDotRound
} from '@element-plus/icons-vue'

// 服务类型定义
interface Service {
  id: number
  title: string
  price: number
  rating: number
  ratingCount: number
  merchantName: string
  image: string
  tags: string[]
}

// 技能交换类型定义 - 更新为新的数据结构
interface SkillExchange {
  id: string
  title: string
  description: string
  category: string
  tags: string[]
  image: string
  username: string
  userId: number
  city: string
  learnType: string
  createdAt: string
}
import {
  Monitor,
  Message,
  VideoPlay
} from '@element-plus/icons-vue'

const router = useRouter()

// 搜索关键词
const searchKeyword = ref('')

// 服务分类 - 动态从后端获取
const categories = ref<Category[]>([])
// 完整的分类树（带children）
const categoryTree = ref<Category[]>([])
// 所有分类列表（包括一级和二级，用于技能交换卡片分类显示）
const allCategories = ref<Category[]>([])

// 分类图标和颜色映射
const categoryIconMap: Record<number, any> = {}
const categoryColorMap: Record<number, string> = {}

// 抽屉相关
const drawerVisible = ref(false)
const selectedCategory = ref<Category | null>(null)

// 默认的图标和颜色，用于没有映射的分类
const defaultIcons = [Monitor, VideoPlay, Message]
const defaultColors = ['#409EFF', '#67C23A', '#E6A23C', '#F56C6C', '#909399', '#722ED1']

// 推荐服务
const recommendedServices = ref<Service[]>([])
// 技能交换
const skillExchanges = ref<SkillExchange[]>([])
// 加载状态
const loading = ref(true)
// 错误信息
const error = ref('')

// 搜索
const handleSearch = () => {
  // 跳转到搜索结果页
  router.push(`/user/services?keyword=${searchKeyword.value}`)
}

// 分类点击
const handleCategoryClick = (categoryId: number) => {
  
  // 查找选中的分类
  const category = categoryTree.value.find(cat => cat.id === categoryId)
  if (category) {
    selectedCategory.value = category
    drawerVisible.value = true
  } else {
    // 如果没有找到或者没有子分类，直接跳转
    router.push(`/user/services?category=${categoryId}`)
  }
}

// 选择二级分类
const selectSubcategory = (subcategoryId: number) => {
  
  drawerVisible.value = false
  // 跳转到服务列表页，带上二级分类
  router.push(`/user/services?category=${subcategoryId}`)
}

// 服务点击
const handleServiceClick = (serviceId: number) => {
  
  // 跳转到服务详情页
  router.push(`/user/service/${serviceId}`)
}

// 技能交换点击
const handleSkillClick = (skillId: string) => {
  // 跳转到技能交换详情页
  router.push(`/user/skill-detail/${skillId}`)
}

// 申请技能交换
const handleApplySkill = (skillId: string) => {
  // 跳转到申请页面
  router.push(`/user/skill-detail/${skillId}`)
}

// 跳转到服务列表
const goToServices = () => {
  router.push('/user/services')
}

// 跳转到技能交换列表
const goToSkillExchanges = () => {
  router.push('/user/skill-exchanges')
}

onMounted(async () => {
  loading.value = true
  try {
    // 1. 获取分类树（用于服务分类筛选）
    const categoryTreeResponse = await categoryApi.getCategoryTree()
    
    // 保存完整的分类树
    categoryTree.value = categoryTreeResponse.data || []
    
    // 处理分类数据 - 扁平化为一级分类（用于服务分类筛选）
    categories.value = flattenCategories(categoryTreeResponse.data || [])
    
    // 2. 获取所有分类列表（用于技能交换分类显示）
    const allCategoriesResponse = await categoryApi.getAllCategories() as any
    
    let categoryList: any[] = []
    if (Array.isArray(allCategoriesResponse.data)) {
      categoryList = allCategoriesResponse.data
    } else if (allCategoriesResponse.data?.records) {
      categoryList = allCategoriesResponse.data.records
    } else if (allCategoriesResponse.data?.data) {
      categoryList = allCategoriesResponse.data.data
    } else if (allCategoriesResponse.records) {
      categoryList = allCategoriesResponse.records
    }
    
    allCategories.value = categoryList
      .sort((a: any, b: any) => (a.sort || 0) - (b.sort || 0))
      .map((cat: any) => ({
        id: cat.id,
        name: cat.name
      }))
    
    // 为每个分类添加默认的图标和颜色
    categories.value.forEach((cat, index) => {
      categoryIconMap[cat.id] = defaultIcons[index % defaultIcons.length]
      categoryColorMap[cat.id] = defaultColors[index % defaultColors.length]
    })
    
    // 获取热门服务
    const servicesResponse = await serviceApi.getHotServices({
      topN: 6
    })
    
    // 处理服务数据映射
    const servicesData = servicesResponse.data || []
    recommendedServices.value = servicesData.map((service: any) => {
      return {
        id: service.id,
        title: service.title,
        price: service.price || 0,
        rating: service.rating || 0,
        ratingCount: service.ratingCount || 0,
        merchantName: service.merchantName || '商家',
        image: service.coverImage || getDefaultServiceImage(),
        tags: service.tags ? service.tags.split(',').map((tag: string) => tag.trim()) : []
      }
    })
    
    // 获取热门技能交换
    const skillsResponse = await skillExchangeApi.getHotSkillExchanges({
      topN: 6
    })
    
    // 处理技能交换数据映射
    let skillsData: any[] = skillsResponse.data || []
    
    skillExchanges.value = skillsData.map((skill: any, index: number) => {
      return {
        id: String(skill.id || 0),
        title: skill.title || '未知技能',
        description: skill.description || '暂无描述',
        category: getCategoryName(skill.categoryId), // 直接传原始值
        tags: skill.tags ? skill.tags.split(',') : [],
        image: skill.coverImage || `https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=${encodeURIComponent(skill.title || 'skill')}&amp;image_size=square`,
        username: skill.username || skill.userName || '未知用户',
        userId: skill.userId || 0,
        city: skill.city || '未知城市',
        learnType: getLearnType(skill.learnType || 1),
        createdAt: formatDate(skill.createTime || '')
      }
    })
    
  } catch (err) {
    error.value = '数据加载失败，请稍后重试'
  } finally {
    loading.value = false
  }
})

// 获取默认服务图片
const getDefaultServiceImage = () => {
  const serviceImages = [
    'https://images.unsplash.com/photo-1486312338219-ce68d2c6f44d?w=800',
    'https://images.unsplash.com/photo-1522202176988-66273c2fd55f?w=800',
    'https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=800',
    'https://images.unsplash.com/photo-1519389950473-47ba0277781c?w=800'
  ]
  return serviceImages[Math.floor(Math.random() * serviceImages.length)]
}

// 获取默认头像
const getDefaultAvatar = () => {
  const avatars = [
    'https://api.dicebear.com/7.x/avataaars/svg?seed=Felix',
    'https://api.dicebear.com/7.x/avataaars/svg?seed=Lucy',
    'https://api.dicebear.com/7.x/avataaars/svg?seed=John',
    'https://api.dicebear.com/7.x/avataaars/svg?seed=Jane'
  ]
  return avatars[Math.floor(Math.random() * avatars.length)]
}

// 扁平化分类树 - 只使用一级分类
const flattenCategories = (categoryTree: Category[]): Category[] => {
  const result: Category[] = []
  categoryTree.forEach(cat => {
    result.push({
      id: cat.id,
      name: cat.name,
      parentId: cat.parentId,
      level: cat.level,
      sort: cat.sort
    })
    // 如果有子分类，也可以添加，但这里我们只展示一级分类
  })
  return result
}

// 根据分类ID获取分类名称
const getCategoryName = (categoryId: number | string | null | undefined): string => {
  if (categoryId == null) return '其他'
  
  // 尝试各种方式匹配
  const id = Number(categoryId)
  const idStr = String(categoryId)
  
  // 1. 数字匹配
  let category = allCategories.value.find(cat => cat.id === id)
  if (category) {
    return category.name
  }
  
  // 2. 字符串匹配
  category = allCategories.value.find(cat => String(cat.id) === idStr)
  if (category) {
    return category.name
  }
  
  // 3. 宽松匹配（兼容不同类型）
  category = allCategories.value.find(cat => cat.id == categoryId) // == 而不是 ===
  if (category) {
    return category.name
  }
  
  return '其他'
}

// 格式化日期
const formatDate = (dateString: string): string => {
  if (!dateString) return ''
  const date = new Date(dateString)
  return date.toLocaleDateString('zh-CN')
}

// 获取学习类型文本
const getLearnType = (learnType: number | string): string => {
  const learnTypes = {
    '0': '线上',
    '1': '线下'
  }
  const key = learnType.toString()
  return learnTypes[key as keyof typeof learnTypes] || '未知'
}
</script>

<style scoped>
/* 全局样式 */
:root {
  --primary-color: #2E7D32; /* 绿色主色调 */
  --secondary-color: #66BB6A; /* 浅绿色 */
  --accent-color: #FFEB3B; /* 黄色强调色 */
  --danger-color: #F56C6C; /* 危险/价格色 */
  --text-primary: #212121;
  --text-secondary: #616161;
  --text-light: #9E9E9E;
  --bg-light: #F5F5F5;
  --white: #FFFFFF;
  --shadow: 0 10px 20px rgba(0, 0, 0, 0.1);
  --border-radius: 4px;
}

.home {
  padding: 0;
  font-family: 'Inter', -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
  background-size: cover;
  background-position: center;
  background-repeat: no-repeat;
  background-attachment: fixed;
  min-height: 100vh;
}

.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
}

/* 英雄区域 */
.hero-section {
  background-color: var(--primary-color);
  padding: 0;
  color: var(--white);
  position: relative;
  overflow: hidden;
}

.hero-container {
  display: flex;
  align-items: stretch;
  min-height: 600px;
}

.hero-text {
  flex: 1;
  padding: 100px 60px;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.hero-image {
  flex: 1;
  position: relative;
  overflow: hidden;
}

.hero-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.hero-title {
  font-size: 48px;
  font-weight: bold;
  margin-bottom: 24px;
  line-height: 1.2;
}

.highlight {
  background-color: var(--accent-color);
  color: var(--text-primary);
  padding: 0 16px;
  font-weight: bold;
  display: inline-block;
  margin: 0 4px;
}

.hero-subtitle {
  font-size: 20px;
  margin-bottom: 40px;
  opacity: 0.9;
  max-width: 80%;
}

.hero-search {
  display: flex;
  max-width: 600px;
  gap: 16px;
  margin-top: 30px;
}

.hero-search-input {
  flex: 1;
  height: 56px;
  border-radius: var(--border-radius);
  font-size: 16px;
}

.hero-search-button {
  height: 56px;
  border-radius: var(--border-radius);
  padding: 0 40px;
  font-size: 16px;
  font-weight: 500;
  background-color: var(--accent-color);
  color: var(--text-primary);
  border: none;
}

.hero-search-button:hover {
  background-color: #FDD835;
  color: var(--text-primary);
}

/* 服务分类 */
.category-section {
  padding: 80px 0;
  background-color: rgba(245, 245, 245, 0.7);
}

.section-title {
  font-size: 32px;
  font-weight: bold;
  margin-bottom: 40px;
  color: var(--text-primary);
  text-align: center;
}

.category-grid {
  display: flex;
  gap: 24px;
  justify-content: center;
  flex-wrap: wrap;
}

.category-card {
  text-align: center;
  padding: 32px 40px;
  cursor: pointer;
  transition: all 0.4s cubic-bezier(0.25, 0.46, 0.45, 0.94);
  border-radius: 20px;
  background: linear-gradient(145deg, #ffffff, #f5f5f5);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.08);
  min-width: 130px;
  flex-shrink: 0;
  border: 1px solid rgba(255, 255, 255, 0.9);
  position: relative;
  overflow: hidden;
}

.category-card::after {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 3px;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.8), transparent);
  transition: all 0.4s;
}

.category-card:hover {
  transform: translateY(-12px) scale(1.02);
  box-shadow: 0 16px 40px rgba(0, 0, 0, 0.12);
}

.category-card:hover::after {
  height: 100%;
  background: linear-gradient(180deg, rgba(255, 255, 255, 0.4), transparent);
}

.category-icon {
  width: 70px;
  height: 70px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 16px;
  color: var(--white);
  font-weight: bold;
}

.category-name {
  font-size: 16px;
  font-weight: 500;
  color: var(--text-primary);
}

/* 推荐服务 */
.service-section {
  padding: 80px 0;
  background-color: rgba(255, 255, 255, 0.7);
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 40px;
}

.view-more {
  color: var(--primary-color);
  text-decoration: none;
  font-size: 16px;
  font-weight: 500;
  transition: color 0.3s;
  display: inline-flex;
  align-items: center;
}

.view-more:hover {
  color: #66b1ff;
}

.view-more::after {
  content: '→';
  margin-left: 8px;
  transition: transform 0.3s;
}

.view-more:hover::after {
  transform: translateX(4px);
}

.service-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 32px;
}

.service-card {
  cursor: pointer;
  transition: all 0.3s ease;
  border-radius: var(--border-radius);
  overflow: hidden;
  background-color: var(--white);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
}

.service-card:hover {
  transform: translateY(-8px);
  box-shadow: var(--shadow);
}

.service-image {
  height: 200px;
  overflow: hidden;
  position: relative;
}

.service-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s ease;
}

.service-card:hover .service-image img {
  transform: scale(1.05);
}

.service-content {
  padding: 24px;
}

.service-title {
  font-size: 20px;
  font-weight: 600;
  margin-bottom: 16px;
  color: var(--text-primary);
  line-height: 1.3;
}

.service-info {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.service-price {
  font-size: 24px;
  font-weight: bold;
  color: var(--danger-color);
}

.service-rating {
  display: flex;
  align-items: center;
}

.service-merchant {
  font-size: 14px;
  color: var(--text-light);
  margin-bottom: 16px;
}

.service-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

/* 技能交换 - 使用和技能交换页面一样的样式 */
.skill-section {
  padding: 80px 0;
  background-color: rgba(245, 245, 245, 0.7);
}

.skill-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(350px, 1fr));
  gap: 20px;
}

.skill-card {
  transition: all 0.3s ease;
}

.skill-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 10px 20px rgba(0, 0, 0, 0.1);
}

.skill-card-content {
  display: flex;
  flex-direction: column;
  height: 100%;
}

.skill-image {
  width: 100%;
  height: 200px;
  overflow: hidden;
}

.skill-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s ease;
}

.skill-card:hover .skill-image img {
  transform: scale(1.05);
}

.skill-info {
  padding: 15px;
  flex: 1;
  display: flex;
  flex-direction: column;
}

.skill-title {
  margin: 0 0 10px 0;
  font-size: 18px;
  font-weight: 600;
  color: var(--text-primary);
}

.skill-meta {
  display: flex;
  gap: 15px;
  margin-bottom: 10px;
  font-size: 12px;
  color: var(--text-secondary);
}

.skill-description {
  margin: 0 0 15px 0;
  font-size: 14px;
  line-height: 1.6;
  color: var(--text-primary);
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  max-height: 67px; /* 3行 * 22px(line-height) */
}

.skill-tags {
  margin-bottom: 15px;
  display: flex;
  flex-wrap: wrap;
  gap: 5px;
}

.skill-actions {
  display: flex;
  gap: 10px;
  margin-top: auto;
}

/* 行动号召 */
.cta-section {
  padding: 120px 0;
  background: transparent;
  text-align: center;
  position: relative;
  overflow: hidden;
}

.cta-content {
  max-width: 900px;
  margin: 0 auto;
  position: relative;
  min-height: 450px;
  display: flex;
  align-items: center;
  justify-content: center;
}

/* 环绕图标 */
.cta-icons {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  pointer-events: none;
}

.cta-icon {
  position: absolute;
  width: 50px;
  height: 50px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.9);
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.1);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #666;
  animation: float 6s ease-in-out infinite;
}

.icon-1 {
  top: 5%;
  left: 5%;
  animation-delay: 0s;
}

.icon-2 {
  top: 10%;
  right: 10%;
  animation-delay: 1s;
}

.icon-3 {
  bottom: 15%;
  right: 5%;
  animation-delay: 2s;
}

.icon-4 {
  bottom: 5%;
  left: 10%;
  animation-delay: 3s;
}

@keyframes float {
  0%, 100% {
    transform: translateY(0) scale(1);
  }
  50% {
    transform: translateY(-8px) scale(1.05);
  }
}

/* 中心内容 */
.cta-center {
  background: rgba(255, 255, 255, 0.95);
  padding: 60px 80px;
  border-radius: 24px;
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.12);
  position: relative;
  z-index: 10;
  border: 1px solid rgba(0, 0, 0, 0.08);
  backdrop-filter: blur(10px);
  min-width: 500px;
}

.cta-title {
  font-size: 38px;
  font-weight: bold;
  margin-bottom: 16px;
  color: #333;
  line-height: 1.3;
}

.cta-subtitle {
  font-size: 18px;
  margin-bottom: 40px;
  color: #888;
}

.cta-buttons {
  display: flex;
  gap: 20px;
  justify-content: center;
  flex-wrap: wrap;
}

.cta-buttons .el-button {
  padding: 14px 44px;
  font-size: 16px;
  font-weight: 500;
  border-radius: 12px;
  transition: all 0.3s ease;
}

.cta-buttons .el-button--primary {
  background: linear-gradient(135deg, #5f6c7b, #6c7a89);
  color: white;
  border: none;
  box-shadow: 0 4px 12px rgba(95, 108, 123, 0.25);
}

.cta-buttons .el-button--primary:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 18px rgba(95, 108, 123, 0.35);
}

.cta-buttons .el-button--info {
  background: white;
  color: #5f6c7b;
  border: 2px solid #5f6c7b;
}

.cta-buttons .el-button--info:hover {
  background: #f5f7fa;
  transform: translateY(-2px);
}

/* 响应式设计 */
@media (max-width: 768px) {
  .hero-container {
    flex-direction: column;
    min-height: auto;
  }
  
  .hero-text {
    padding: 60px 30px;
    text-align: center;
  }
  
  .hero-image {
    height: 400px;
  }
  
  .hero-title {
    font-size: 32px;
  }
  
  .hero-subtitle {
    font-size: 16px;
    max-width: 100%;
    margin: 0 auto 30px;
  }
  
  .hero-search {
    flex-direction: column;
    max-width: 100%;
  }
  
  .hero-search-input,
  .hero-search-button {
    width: 100%;
  }
  
  .section-title {
    font-size: 24px;
  }
  
  .category-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: 20px;
  }
  
  .service-grid {
    grid-template-columns: 1fr;
    gap: 20px;
  }
  
  .skill-grid {
    grid-template-columns: 1fr;
    gap: 20px;
  }
  
  .cta-buttons {
    flex-direction: column;
    align-items: center;
  }
  
  .section-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }
  
  .view-more {
    align-self: flex-end;
  }
}

@media (max-width: 480px) {
  .hero-text {
    padding: 40px 20px;
  }
  
  .hero-image {
    height: 300px;
  }
  
  .hero-title {
    font-size: 28px;
  }
  
  .category-section,
  .service-section,
  .skill-section {
    padding: 60px 0;
  }
  
  .category-grid {
    grid-template-columns: 1fr;
  }
  
  .section-title {
    font-size: 20px;
  }
}

/* 二级分类抽屉样式 */
.subcategory-content {
  padding: 20px;
}

.subcategory-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(150px, 1fr));
  gap: 16px;
}

.subcategory-item {
  padding: 16px;
  background-color: #f5f7fa;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s ease;
  text-align: center;
}

.subcategory-item:hover {
  background-color: #e6a23c;
  color: white;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.subcategory-name {
  font-size: 14px;
  font-weight: 500;
}
</style>