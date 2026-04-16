<template>
  <div class="home">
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
            <div class="category-icon" :style="{ backgroundColor: category.color }">
              <el-icon :size="40"><component :is="category.icon" /></el-icon>
            </div>
            <div class="category-name">{{ category.name }}</div>
          </div>
        </div>
      </div>
    </section>
    
    <!-- 推荐服务 -->
    <section class="service-section">
      <div class="container">
        <div class="section-header">
          <h2 class="section-title">推荐服务</h2>
          <a href="/user/services" class="view-more">查看更多</a>
        </div>
        <div class="service-grid">
          <div class="service-card" v-for="service in recommendedServices" :key="service.id" @click="handleServiceClick(service.id)">
            <div class="service-image">
              <img :src="service.image" :alt="service.title" />
            </div>
            <div class="service-content">
              <h3 class="service-title">{{ service.title }}</h3>
              <div class="service-info">
                <span class="service-price">¥{{ service.price ? service.price.toFixed(2) : '0.00' }}</span>
                <div class="service-rating">
                  <el-rate :value="service.rating" disabled :max="5" show-score />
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
    
    <!-- 技能交换 -->
    <section class="skill-section">
      <div class="container">
        <div class="section-header">
          <h2 class="section-title">技能交换</h2>
          <a href="/user/skill-exchanges" class="view-more">查看更多</a>
        </div>
        <div class="skill-grid">
          <div class="skill-card" v-for="skill in skillExchanges" :key="skill.id" @click="handleSkillClick(skill.id)">
            <div class="skill-content">
              <h3 class="skill-title">{{ skill.title }}</h3>
              <div class="skill-info">
                <div class="skill-offer">
                  <span class="skill-label">我提供：</span>
                  <span class="skill-value">{{ skill.offerSkill }}</span>
                </div>
                <div class="skill-want">
                  <span class="skill-label">我想学：</span>
                  <span class="skill-value">{{ skill.wantSkill }}</span>
                </div>
              </div>
              <div class="skill-user">
                <el-avatar :size="32" :src="skill.userAvatar"></el-avatar>
                <span class="skill-username">{{ skill.username }}</span>
              </div>
              <div class="skill-apply">
                <el-button type="primary" size="small" @click.stop="handleApplySkill(skill.id)">
                  申请交换
                </el-button>
              </div>
            </div>
          </div>
        </div>
      </div>
    </section>
    
    <!-- 行动号召 -->
    <section class="cta-section">
      <div class="container">
        <div class="cta-content">
          <h2 class="cta-title">准备好开始你的技能之旅了吗？</h2>
          <p class="cta-subtitle">加入 Skillon 社区，发现无限可能</p>
          <div class="cta-buttons">
            <el-button type="primary" size="large" @click="goToServices">浏览服务</el-button>
            <el-button type="info" size="large" @click="goToSkillExchanges">技能交换</el-button>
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

// 服务类型定义
interface Service {
  id: number
  title: string
  price: number
  rating: number
  merchantName: string
  image: string
  tags: string[]
}

// 技能交换类型定义
interface SkillExchange {
  id: number
  title: string
  offerSkill: string
  wantSkill: string
  username: string
  userAvatar: string
}
import {
  Monitor,
  Message,
  VideoPlay
} from '@element-plus/icons-vue'

const router = useRouter()

// 搜索关键词
const searchKeyword = ref('')

// 服务分类
const categories = ref([
  {
    id: 1,
    name: '编程开发',
    icon: Monitor,
    color: '#409EFF'
  },
  {
    id: 2,
    name: '设计创意',
    icon: VideoPlay,
    color: '#67C23A'
  },
  {
    id: 3,
    name: '语言学习',
    icon: Message,
    color: '#E6A23C'
  },
  {
    id: 4,
    name: '教育培训',
    icon: Message,
    color: '#F56C6C'
  },
  {
    id: 5,
    name: '音视频制作',
    icon: VideoPlay,
    color: '#909399'
  },
  {
    id: 6,
    name: '其他服务',
    icon: Monitor,
    color: '#722ED1'
  }
])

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
  console.log('搜索:', searchKeyword.value)
  // 跳转到搜索结果页
  router.push(`/user/services?keyword=${searchKeyword.value}`)
}

// 分类点击
const handleCategoryClick = (categoryId: number) => {
  console.log('分类点击:', categoryId)
  // 跳转到分类服务页
  router.push(`/user/services?category=${categoryId}`)
}

// 服务点击
const handleServiceClick = (serviceId: number) => {
  console.log('服务点击:', serviceId)
  // 跳转到服务详情页
  router.push(`/user/service/${serviceId}`)
}

// 技能交换点击
const handleSkillClick = (skillId: number) => {
  console.log('技能交换点击:', skillId)
  // 跳转到技能交换详情页
  router.push(`/user/skill-exchange/${skillId}`)
}

// 申请技能交换
const handleApplySkill = (skillId: number) => {
  console.log('申请技能交换:', skillId)
  // 跳转到申请页面
  router.push(`/user/skill-exchange/${skillId}/apply`)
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
    // 获取推荐服务
    const servicesResponse = await serviceApi.getServices({
      page: 1,
      size: 4
    })
    recommendedServices.value = servicesResponse.data?.data || []
    
    // 获取技能交换
    const skillsResponse = await skillExchangeApi.getSkillExchanges({
      page: 1,
      size: 3
    })
    skillExchanges.value = skillsResponse.data || []
  } catch (err) {
    error.value = '数据加载失败，请稍后重试'
    console.error('数据加载失败:', err)
  } finally {
    loading.value = false
  }
  console.log('Home loaded')
})
</script>

<style scoped>
/* 全局样式 */
:root {
  --primary-color: #2E7D32; /* 绿色主色调 */
  --secondary-color: #66BB6A; /* 浅绿色 */
  --accent-color: #FFEB3B; /* 黄色强调色 */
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
  background-color: var(--bg-light);
}

.section-title {
  font-size: 32px;
  font-weight: bold;
  margin-bottom: 40px;
  color: var(--text-primary);
  text-align: center;
}

.category-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 32px;
}

.category-card {
  text-align: center;
  padding: 32px;
  cursor: pointer;
  transition: all 0.3s ease;
  border-radius: var(--border-radius);
  background-color: var(--white);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
}

.category-card:hover {
  transform: translateY(-8px);
  box-shadow: var(--shadow);
}

.category-icon {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 20px;
  color: var(--white);
  font-weight: bold;
}

.category-name {
  font-size: 18px;
  font-weight: 500;
  color: var(--text-primary);
}

/* 推荐服务 */
.service-section {
  padding: 80px 0;
  background-color: var(--white);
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

/* 技能交换 */
.skill-section {
  padding: 80px 0;
  background-color: var(--bg-light);
}

.skill-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(350px, 1fr));
  gap: 32px;
}

.skill-card {
  border-radius: var(--border-radius);
  transition: all 0.3s ease;
  background-color: var(--white);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
}

.skill-card:hover {
  transform: translateY(-8px);
  box-shadow: var(--shadow);
}

.skill-content {
  padding: 28px;
}

.skill-title {
  font-size: 20px;
  font-weight: 600;
  margin-bottom: 20px;
  color: var(--text-primary);
  line-height: 1.3;
}

.skill-info {
  margin-bottom: 20px;
}

.skill-offer,
.skill-want {
  margin-bottom: 12px;
  display: flex;
  align-items: center;
  padding: 12px;
  background-color: var(--bg-light);
  border-radius: 6px;
}

.skill-label {
  font-size: 14px;
  color: var(--text-secondary);
  margin-right: 12px;
  width: 80px;
  font-weight: 500;
}

.skill-value {
  font-size: 16px;
  color: var(--text-primary);
  font-weight: 500;
  flex: 1;
}

.skill-user {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 20px;
  font-size: 16px;
  color: var(--text-secondary);
  padding: 12px 0;
  border-top: 1px solid #e4e7ed;
  border-bottom: 1px solid #e4e7ed;
}

.skill-apply {
  display: flex;
  justify-content: flex-end;
}

/* 行动号召 */
.cta-section {
  padding: 100px 0;
  background: linear-gradient(135deg, #409EFF 0%, #667eea 100%);
  text-align: center;
  color: var(--white);
}

.cta-content {
  max-width: 600px;
  margin: 0 auto;
}

.cta-title {
  font-size: 36px;
  font-weight: bold;
  margin-bottom: 20px;
}

.cta-subtitle {
  font-size: 18px;
  margin-bottom: 40px;
  opacity: 0.9;
}

.cta-buttons {
  display: flex;
  gap: 20px;
  justify-content: center;
  flex-wrap: wrap;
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
</style>