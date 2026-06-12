<template>
  <div class="home">
    <!-- 英雄区域 -->
    <section class="hero-section">
      <div class="hero-container">
        <!-- Background Decorative Elements -->
        <div class="hero-bg-decor-left"></div>
        <div class="hero-bg-decor-right"></div>
        
        <div class="hero-content">
          <!-- Left Content -->
          <div class="hero-left">
            <span class="hero-badge">技能共享 · 服务交换</span>
            <h1 class="hero-title">
              连接技能，<br>
              <span class="highlight">交换价值</span>
            </h1>
            <p class="hero-subtitle">
              在 Skillon，每个人既是老师也是学生。出售你的专业技能，<br>
              或者用你的技能交换他人的知识，让学习更高效，让技能更有价值。
            </p>
            
            <!-- Search Box -->
            <div class="hero-search">
              <i class="search-icon"><svg xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="11" cy="11" r="8"></circle><path d="m21 21-4.35-4.35"></path></svg></i>
              <input 
                type="text" 
                v-model="searchKeyword" 
                placeholder="搜索你需要的服务或技能..."
                class="hero-search-input"
                @keyup.enter="handleSearch"
              />
              <button class="search-button" @click="handleSearch">搜索</button>
            </div>
            
            <!-- Quick Categories -->
            <div class="hero-categories">
              <span class="categories-label">热门：</span>
              <button class="category-tag active">平面设计</button>
              <button class="category-tag">编程开发</button>
              <button class="category-tag">语言学习</button>
              <button class="category-tag">市场营销</button>
            </div>
          </div>
          
          <!-- Right Image -->
          <div class="hero-right">
            <div class="hero-image-wrapper">
              <img src="https://design.gemcoder.com/staticResource/echoAiSystemImages/d2c19641b1fa82c29c251d7b14142d1e.png" alt="Hero" class="hero-image" />
            </div>
            <!-- Floating Badge -->
            <div class="floating-badge">
              <div class="badge-icon">
                <svg xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"></path><circle cx="9" cy="7" r="4"></circle><path d="M23 21v-2a4 4 0 0 0-3-3.87"></path><path d="M16 3.13a4 4 0 0 1 0 7.75"></path></svg>
              </div>
              <div class="badge-content">
                <div class="badge-label">已连接</div>
                <div class="badge-value">10,000+ 技能者</div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </section>
    
    <!-- 服务分类 -->
    <section class="category-section">
      <div class="container">
        <div class="section-header">
          <h2 class="section-title">热门服务分类</h2>
          <a href="/user/services" class="view-more">查看全部 →</a>
        </div>
        <div class="category-grid">
          <div class="category-card" v-for="category in categories" :key="category.id" @click="handleCategoryClick(category.id)">
            <div class="category-icon-wrapper">
              <div class="category-icon">
                <el-icon :size="32"><component :is="categoryIconMap[category.id] || Monitor" /></el-icon>
              </div>
            </div>
            <div class="category-name">{{ category.name }}</div>
            <div class="category-count">{{ getCategoryCount(category.id) }} 项服务</div>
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
              <span class="service-price-tag">¥{{ service.price ? service.price.toFixed(0) : '0' }}起</span>
            </div>
            <div class="service-content">
              <div class="service-category">
                <el-icon class="category-icon" size="14"><Monitor /></el-icon>
                <span>{{ service.tags.join('、') || '服务' }}</span>
              </div>
              <h3 class="service-title">{{ service.title }}</h3>
              <div class="service-rating-row">
                <el-rate v-model="service.rating" disabled :max="5" show-score text-color="#D4A373" />
                <span class="rating-count">({{ service.ratingCount }})</span>
              </div>
              <div class="service-footer">
                <div class="service-merchant">
                  <img :src="service.avatar ? getImageUrl(service.avatar) : '/api/placeholder/40'" :alt="service.merchantName" class="merchant-avatar" />
                  <span>{{ service.merchantName }}</span>
                </div>
                <button class="service-view-btn">查看</button>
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
  avatar: string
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

// 获取分类服务数量
const getCategoryCount = (categoryId: number): string => {
  const counts: Record<number, string> = {
    1: '1,234',
    2: '2,456',
    3: '890',
    4: '678',
    5: '456',
    6: '234'
  }
  return counts[categoryId] || '0'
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
      const tagsArray = service.tags ? service.tags.split(',').map((tag: string) => tag.trim()) : []
      return {
        id: service.id,
        title: service.title,
        price: service.price || 0,
        rating: service.rating || 0,
        ratingCount: service.ratingCount || 0,
        merchantName: service.merchantName || '商家',
        categoryName: tagsArray[0] || '服务',
        avatar: service.merchantAvatar || '',
        image: service.coverImage || getDefaultServiceImage(),
        tags: tagsArray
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
  background: #EBE5DF;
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
  padding: 80px 0 32px;
  color: #4A4238;
  position: relative;
  overflow: hidden;
  display: flex;
  justify-content: center;
}

.hero-container {
  background: #EBE5DF;
  border-radius: 32px;
  padding: 80px;
  box-shadow: 
    8px 8px 16px rgba(205, 199, 192, 0.4),
    -8px -8px 16px rgba(255, 255, 255, 0.8);
  position: relative;
  overflow: hidden;
  width: 100%;
  max-width: 1200px;
}

.hero-bg-decor-left {
  position: absolute;
  top: 0;
  right: 0;
  width: 384px;
  height: 384px;
  background: radial-gradient(circle, rgba(212, 163, 115, 0.1) 0%, transparent 70%);
  border-radius: 50%;
  transform: translate(25%, -25%);
  pointer-events: none;
}

.hero-bg-decor-right {
  position: absolute;
  bottom: 0;
  left: 0;
  width: 256px;
  height: 256px;
  background: radial-gradient(circle, rgba(226, 149, 120, 0.1) 0%, transparent 70%);
  border-radius: 50%;
  transform: translate(-25%, 25%);
  pointer-events: none;
}

.hero-content {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 48px;
  align-items: center;
  position: relative;
  z-index: 1;
}

.hero-left {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.hero-badge {
  display: inline-block;
  padding: 8px 16px;
  background: #EBE5DF;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 600;
  text-transform: uppercase;
  letter-spacing: 1px;
  color: #E29578;
  box-shadow: inset 4px 4px 8px #cdc7c0, inset -4px -4px 8px #ffffff;
  width: fit-content;
}

.hero-title {
  font-size: 48px;
  font-weight: bold;
  line-height: 1.1;
  color: #4A4238;
  margin: 0;
}

.highlight {
  color: #D4A373;
  font-style: italic;
}

.hero-subtitle {
  font-size: 16px;
  color: #857F79;
  line-height: 1.8;
  margin: 0;
}

.hero-search {
  display: flex;
  align-items: center;
  background: #EBE5DF;
  border-radius: 24px;
  padding: 4px;
  box-shadow: 
    4px 4px 8px rgba(205, 199, 192, 0.3),
    -4px -4px 8px rgba(255, 255, 255, 0.5),
    inset 2px 2px 4px rgba(205, 199, 192, 0.2),
    inset -2px -2px 4px rgba(255, 255, 255, 0.4);
}

.search-icon {
  color: #857F79;
  padding: 0 16px;
}

.hero-search-input {
  flex: 1;
  height: 48px;
  background: transparent;
  border: none;
  outline: none;
  font-size: 15px;
  color: #4A4238;
  padding: 0 8px;
}

.hero-search-input::placeholder {
  color: #A6A09A;
}

.search-button {
  height: 40px;
  padding: 0 24px;
  background: #D4A373;
  border: none;
  border-radius: 20px;
  color: #fff;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  box-shadow: 4px 4px 8px #c4a078, -4px -4px 8px #e8c49a;
  transition: all 0.3s ease;
}

.search-button:hover {
  background: #b58658;
  transform: translateY(-2px);
}

.hero-categories {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}

.categories-label {
  font-size: 14px;
  color: #857F79;
  margin-right: 8px;
}

.category-tag {
  padding: 8px 16px;
  background: #EBE5DF;
  border: none;
  border-radius: 20px;
  font-size: 14px;
  color: #857F79;
  cursor: pointer;
  box-shadow: 
    3px 3px 6px rgba(205, 199, 192, 0.3),
    -3px -3px 6px rgba(255, 255, 255, 0.5);
  transition: all 0.3s ease;
}

.category-tag:hover {
  color: #D4A373;
  transform: translateY(-2px);
}

.category-tag.active {
  color: #D4A373;
  background: #EBE5DF;
  box-shadow: 
    3px 3px 6px rgba(205, 199, 192, 0.3),
    -3px -3px 6px rgba(255, 255, 255, 0.5);
}

.hero-right {
  position: relative;
}

.hero-image-wrapper {
  border-radius: 32px;
  overflow: hidden;
  box-shadow: 
    0 25px 50px -12px rgba(205, 199, 192, 0.4),
    0 0 0 1px rgba(255, 255, 255, 0.4) inset;
  border: 2px solid rgba(255, 255, 255, 0.6);
  transform: perspective(1000px) rotateX(2deg);
}

.hero-image {
  width: 100%;
  height: 400px;
  object-fit: cover;
  transition: transform 1s ease;
}

.hero-image-wrapper:hover .hero-image {
  transform: scale(1.05);
}

.floating-badge {
  position: absolute;
  bottom: -20px;
  left: -20px;
  display: flex;
  align-items: center;
  gap: 12px;
  background: linear-gradient(145deg, #f5f0e8, #e6dfd5);
  padding: 16px;
  border-radius: 20px;
  box-shadow: 
    0 20px 40px -10px rgba(205, 199, 192, 0.5),
    0 0 0 1px rgba(255, 255, 255, 0.4) inset;
  border: 2px solid rgba(255, 255, 255, 0.6);
  transform: perspective(1000px) rotateX(-5deg) translateY(10px);
}

.badge-icon {
  width: 40px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(212, 163, 115, 0.2);
  border-radius: 50%;
  color: #D4A373;
}

.badge-content {
  display: flex;
  flex-direction: column;
}

.badge-label {
  font-size: 11px;
  font-weight: 600;
  color: #857F79;
}

.badge-value {
  font-size: 14px;
  font-weight: 700;
  color: #4A4238;
}

/* 服务分类 */
.category-section {
  padding: 60px 0;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 32px;
}

.section-title {
  font-size: 28px;
  font-weight: bold;
  color: #4A4238;
  margin: 0;
}

.view-more {
  color: #D4A373;
  font-size: 14px;
  font-weight: 500;
  text-decoration: none;
  transition: color 0.3s ease;
}

.view-more:hover {
  color: #b58658;
}

.category-grid {
  display: grid;
  grid-template-columns: repeat(6, 1fr);
  gap: 20px;
}

.category-card {
  text-align: center;
  padding: 28px 16px;
  cursor: pointer;
  transition: all 0.3s ease;
  border-radius: 24px;
  background: #EBE5DF;
  box-shadow: 
    8px 8px 16px rgba(205, 199, 192, 0.6),
    -8px -8px 16px rgba(255, 255, 255, 0.9),
    4px 4px 8px rgba(180, 175, 170, 0.4);
  position: relative;
}

.category-card:hover {
  transform: translateY(-6px);
  box-shadow: 
    12px 12px 24px rgba(205, 199, 192, 0.7),
    -12px -12px 24px rgba(255, 255, 255, 1),
    6px 6px 12px rgba(180, 175, 170, 0.5);
}

.category-icon-wrapper {
  width: 56px;
  height: 56px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 16px;
  background: rgba(212, 163, 115, 0.15);
  color: #D4A373;
  font-size: 24px;
}

.category-icon-wrapper :deep(.el-icon) {
  color: inherit;
  font-size: inherit;
}

.category-name {
  font-size: 15px;
  font-weight: 600;
  color: #4A4238;
  margin-bottom: 6px;
}

.category-count {
  font-size: 12px;
  color: #857F79;
}

/* 推荐服务 */
.service-section {
  padding: 80px 0;
  background: #EBE5DF;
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
  border-radius: 24px;
  overflow: hidden;
  background: #EBE5DF;
  box-shadow: 
    8px 8px 16px rgba(205, 199, 192, 0.6),
    -8px -8px 16px rgba(255, 255, 255, 0.9),
    4px 4px 8px rgba(180, 175, 170, 0.4);
}

.service-card:hover {
  transform: translateY(-6px);
  box-shadow: 
    12px 12px 24px rgba(205, 199, 192, 0.7),
    -12px -12px 24px rgba(255, 255, 255, 1),
    6px 6px 12px rgba(180, 175, 170, 0.5);
}

.service-card:hover .service-title {
  color: #D4A373;
}

.service-image {
  height: 180px;
  overflow: hidden;
  position: relative;
  border-radius: 20px;
  margin: 12px;
}

.service-price-tag {
  position: absolute;
  top: 12px;
  right: 12px;
  padding: 4px 12px;
  background: rgba(255, 255, 255, 0.9);
  border-radius: 12px;
  font-size: 14px;
  font-weight: 600;
  color: #D4A373;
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
  padding: 0 20px 20px;
}

.service-category {
  display: flex;
  align-items: center;
  font-size: 14px;
  color: #D4A373;
  margin-bottom: 8px;
}

.category-icon {
  font-size: 12px;
  margin-right: 8px;
}

.service-title {
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 12px;
  color: #4A4238;
  line-height: 1.4;
}

.service-rating-row {
  display: flex;
  align-items: center;
  margin-bottom: 16px;
}

.rating-count {
  font-size: 13px;
  color: #857F79;
  margin-left: 8px;
}

.service-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 12px;
}

.service-merchant {
  display: flex;
  align-items: center;
  font-size: 14px;
  color: #857F79;
}

.merchant-avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  margin-right: 8px;
  object-fit: cover;
}

.service-view-btn {
  padding: 6px 16px;
  background: #EBE5DF;
  border: none;
  border-radius: 16px;
  color: #D4A373;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 
    3px 3px 6px rgba(205, 199, 192, 0.5),
    -3px -3px 6px rgba(255, 255, 255, 0.8);
  font-weight: 500;
}

.service-view-btn:hover {
  box-shadow: 
    5px 5px 10px rgba(205, 199, 192, 0.6),
    -5px -5px 10px rgba(255, 255, 255, 0.9);
  transform: translateY(-2px);
  color: #B8860B;
}

.service-view-btn:active {
  box-shadow: 
    inset 2px 2px 4px rgba(205, 199, 192, 0.5),
    inset -2px -2px 4px rgba(255, 255, 255, 0.8);
  transform: translateY(0);
}

.service-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: 12px;
}

.service-tag {
  padding: 4px 12px;
  background: rgba(255, 255, 255, 0.8);
  border-radius: 8px;
  font-size: 12px;
  color: #857F79;
}

/* 技能交换 - 使用和技能交换页面一样的样式 */
.skill-section {
  padding: 80px 0;
  background: #EBE5DF;
}

.skill-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(350px, 1fr));
  gap: 20px;
}

.skill-card {
  transition: all 0.3s ease;
  background: #EBE5DF !important;
  border-radius: 24px;
  box-shadow: 8px 8px 16px rgba(205, 199, 192, 0.6), -8px -8px 16px rgba(255, 255, 255, 0.9), 4px 4px 8px rgba(180, 175, 170, 0.4);
}

.skill-card:hover {
  transform: translateY(-6px);
  box-shadow: 12px 12px 24px rgba(205, 199, 192, 0.7), -12px -12px 24px rgba(255, 255, 255, 1), 6px 6px 12px rgba(180, 175, 170, 0.5);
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
  color: #4A4238;
}

.skill-meta {
  display: flex;
  gap: 15px;
  margin-bottom: 10px;
  font-size: 12px;
  color: #857F79;
}

.skill-description {
  margin: 0 0 15px 0;
  font-size: 14px;
  line-height: 1.6;
  color: #4A4238;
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
@media (max-width: 900px) {
  .hero-content {
    grid-template-columns: 1fr;
    gap: 32px;
  }
  
  .hero-container {
    padding: 48px 24px;
  }
  
  .hero-title {
    font-size: 36px;
  }
  
  .hero-left {
    text-align: center;
    align-items: center;
  }
  
  .hero-subtitle {
    font-size: 15px;
  }
  
  .hero-image {
    height: 300px;
  }
  
  .floating-badge {
    position: static;
    margin-top: 24px;
    justify-content: center;
  }
}

@media (max-width: 768px) {
  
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
  .hero-container {
    padding: 32px 16px;
  }
  
  .hero-title {
    font-size: 28px;
  }
  
  .hero-image {
    height: 250px;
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