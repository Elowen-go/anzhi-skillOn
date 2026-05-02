<template>
  <div class="skill-exchange-container">
    <el-card class="filter-card">
      <div class="filter-header">
        <h2>技能交换</h2>
        <el-button type="primary" @click="navigateToCreateSkill">
          <el-icon><Plus /></el-icon>
          发布技能
        </el-button>
      </div>
      <div class="search-section">
        <el-input
          v-model="searchQuery"
          placeholder="搜索技能"
          prefix-icon="el-icon-search"
          class="search-input"
          @keyup.enter="handleSearch"
        />
        <el-button type="primary" @click="handleSearch">
          搜索
        </el-button>
      </div>
      <div class="filter-section">
        <div class="filter-item">
          <label class="filter-label">技能分类：</label>
          <el-select
            v-model="selectedCategory"
            placeholder="选择技能分类"
            class="filter-select"
            clearable
            @change="handleCategoryChange"
          >
            <el-option label="全部" value="" />
            <el-option
              v-for="category in topLevelCategories"
              :key="category.id"
              :label="category.name"
              :value="category.id"
            />
          </el-select>
        </div>
        <div class="filter-item">
          <label class="filter-label">排序方式：</label>
          <el-select
            v-model="sortBy"
            placeholder="选择排序方式"
            class="filter-select"
          >
            <el-option label="最新发布" value="newest" />
            <el-option label="热度最高" value="popular" />
          </el-select>
        </div>
      </div>
    </el-card>

    <el-card v-if="recommendedMatches.length > 0" class="filter-card" style="margin-bottom: 20px;">
      <div class="filter-header" style="border-bottom: 2px solid #f0f0f0; padding-bottom: 15px; margin-bottom: 15px;">
        <h3>AI智能匹配</h3>
        <span style="font-size: 15px; color: #999;">基于你的技能需求，为你精准推荐 （{{ recommendedMatches.length }}条）</span>
      </div>
      <div class="skill-list">
        <el-card
          v-for="match in recommendedMatches"
          :key="match.skillExchange.id"
          class="skill-card"
          :body-style="{ padding: '0' }"
        >
          <div class="skill-card-content">
            <div class="skill-image">
              <img :src="getImageUrl(match.skillExchange.image)" alt="技能图片" />
            </div>
            <div class="skill-info">
              <h3 class="skill-title">{{ match.skillExchange.title }}</h3>
              <div class="skill-meta" style="display: flex; align-items: center; gap: 10px;">
                <span class="skill-category">{{ match.skillExchange.category }}</span>
                <span class="skill-user">{{ match.skillExchange.username || '用户' }}</span>
                <span class="skill-city">{{ match.skillExchange.city }}</span>
                <el-tag 
                  type="primary" 
                  size="small" 
                  effect="dark"
                  color="#52c41a"
                  style="border: none; font-weight: 500;"
                >
                  <el-icon><MagicStick /></el-icon>
                  {{ Math.round(match.matchScore * 100) }}% 匹配
                </el-tag>
              </div>
              <p class="skill-description">{{ match.matchReason }}</p>
              <div class="skill-tags">
                <el-tag size="small" effect="plain" v-if="match.isSkillMatch">技能互补</el-tag>
                <el-tag size="small" effect="plain" v-if="match.isLocationMatch">同城</el-tag>
                <el-tag size="small" effect="plain" v-if="match.isCategoryMatch">同类</el-tag>
              </div>
              <div class="skill-actions">
                <el-button type="primary" @click="viewSkillDetail(match.skillExchange.id)">
                  查看详情
                </el-button>
              </div>
            </div>
          </div>
        </el-card>
      </div>
    </el-card>

    <div class="skill-list">
      <el-card
        v-for="skill in filteredSkills"
        :key="skill.id"
        class="skill-card"
        :body-style="{ padding: '0' }"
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
              <span class="skill-time">{{ skill.createdAt }}</span>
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
              <el-button type="primary" @click="viewSkillDetail(skill.id)">
                查看详情
              </el-button>
              <template v-if="String(skill.userId) === currentUserId">
                <el-button type="info" @click="editSkill(skill.id)">
                  编辑
                </el-button>
                <el-button type="danger" @click="deleteSkill(skill.id)">
                  删除
                </el-button>
              </template>
              <template v-else>
                <el-button @click="contactUser(skill.userId)">
                  联系对方
                </el-button>
              </template>
            </div>
          </div>
        </div>
      </el-card>
    </div>

    <div class="pagination-container">
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next, jumper"
        :total="totalSkills"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
    </div>
  </div>
</template>

<script lang="ts" setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Plus, MagicStick } from '@element-plus/icons-vue'
import { skillExchangeApi } from '../../api/skillexchange'
import { userApi } from '../../api/user'
import { categoryApi } from '../../api/category'
import { skillExchangeMatchApi } from '../../api/skillExchangeMatch'
import { getImageUrl } from '../../utils/url'

// 分类类型定义
interface Category {
  id: number
  name: string
}

// 技能交换类型定义
interface Skill {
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

interface MatchDTO {
  skillExchange: Skill
  matchScore: number
  matchReason: string
  skillMatchReason?: string
  locationMatchReason?: string
  categoryMatchReason?: string
  isSkillMatch: boolean
  isLocationMatch: boolean
  isCategoryMatch: boolean
}

const router = useRouter()

const recommendedMatches = ref<MatchDTO[]>([])

// 当前登录用户ID
const currentUserId = ref(localStorage.getItem('userId'))

// 分类数据
const categories = ref<Category[]>([])
// 用于筛选显示的一级分类
const topLevelCategories = ref<Category[]>([])

// 搜索和筛选
const searchQuery = ref('')
const selectedCategory = ref<number | string>('')
const sortBy = ref('newest')

// 分页
const currentPage = ref(1)
const pageSize = ref(10)
const totalSkills = ref(50)

// 技能数据
const skills = ref<Skill[]>([])
// 加载状态
const loading = ref(false)
// 错误信息
const error = ref('')

// 加载分类
const loadCategories = async () => {
  try {
    let response = await categoryApi.getAllCategories() as any

    
    // 处理响应数据
    if (response.data) {
      response = response.data
    }
    
    let categoryList: any[] = []
    if (Array.isArray(response)) {
      categoryList = response
    } else if (response.records) {
      categoryList = response.records
    } else if (response.data && Array.isArray(response.data)) {
      categoryList = response.data
    }

    
    // 保存所有分类（用于显示技能的分类）
    categories.value = categoryList
      .sort((a: any, b: any) => (a.sort || 0) - (b.sort || 0))
      .map((cat: any) => ({
        id: cat.id,
        name: cat.name
      }))

    
    // 只保存一级分类（用于筛选下拉框显示）
    topLevelCategories.value = categoryList
      .filter((cat: any) => cat.parentId === 0 || cat.parentId === '0')
      .sort((a: any, b: any) => (a.sort || 0) - (b.sort || 0))
      .map((cat: any) => ({
        id: cat.id,
        name: cat.name
      }))

  } catch (err) {

  }
}

// 加载技能交换列表
const loadSkills = async () => {
  loading.value = true
  try {
    const params: any = {
      page: currentPage.value,
      size: pageSize.value
    }
    
    // 添加搜索条件
    if (searchQuery.value) params.keyword = searchQuery.value
    if (selectedCategory.value !== '') params.categoryId = selectedCategory.value
    

    let response = await skillExchangeApi.getSkillExchanges(params) as any

    
    // 处理完整的Axios响应对象
    if (response.data) {
      response = response.data
    }
    
    // 转换后端返回的数据格式
    if (Array.isArray(response)) {
      // 后端返回的是直接的数组

      skills.value = response.map((skill: any, index: number) => {


        return {
          id: String(skill.id || 0),
          title: skill.title || '未知技能',
          description: skill.description || '暂无描述',
          category: getCategoryName(skill.categoryId), // 直接传原始值
          tags: skill.tags ? skill.tags.split(',') : [],
          image: skill.coverImage || `https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=${encodeURIComponent(skill.title || 'skill')}&image_size=square`,
          username: skill.userName || '未知用户',
          userId: skill.userId || 0,
          city: skill.city || '未知城市',
          learnType: getLearnType(skill.learnType || 1),
          createdAt: formatDate(skill.createTime || '')
        }
      })
      totalSkills.value = Number(response.length || 0)
    } else if (response && response.records) {
      // 后端返回的是带有records和total属性的对象

      skills.value = response.records.map((skill: any, index: number) => {


        return {
          id: String(skill.id || 0),
          title: skill.title || '未知技能',
          description: skill.description || '暂无描述',
          category: getCategoryName(skill.categoryId), // 直接传原始值
          tags: skill.tags ? skill.tags.split(',') : [],
          image: skill.coverImage || `https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=${encodeURIComponent(skill.title || 'skill')}&image_size=square`,
          username: skill.userName || '未知用户',
          userId: skill.userId || 0,
          city: skill.city || '未知城市',
          learnType: getLearnType(skill.learnType || 1),
          createdAt: formatDate(skill.createTime || '')
        }
      })
      totalSkills.value = Number(response.total || 0)
    } else if (response && response.data && response.data.records) {
      // 后端返回的是带有data.records和data.total属性的对象

      skills.value = response.data.records.map((skill: any, index: number) => {


        return {
          id: String(skill.id || 0),
          title: skill.title || '未知技能',
          description: skill.description || '暂无描述',
          category: getCategoryName(skill.categoryId), // 直接传原始值
          tags: skill.tags ? skill.tags.split(',') : [],
          image: skill.coverImage || `https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=${encodeURIComponent(skill.title || 'skill')}&image_size=square`,
          username: skill.userName || '未知用户',
          userId: skill.userId || 0,
          city: skill.city || '未知城市',
          learnType: getLearnType(skill.learnType || 1),
          createdAt: formatDate(skill.createTime || '')
        }
      })
      totalSkills.value = Number(response.total || 0)
    } else {
      skills.value = []
      totalSkills.value = 0
    }
    
    // 获取用户信息
    if (skills.value.length > 0) {
      try {
        // 收集所有需要获取的用户ID
        const userIds = [...new Set(skills.value.map(skill => skill.userId).filter(id => id > 0))]
        
        // 并行获取用户信息
        const userPromises = userIds.map(userId => {
          return userApi.getUserById(userId).catch(err => {
  
            return null
          })
        })
        
        const userResponses = await Promise.all(userPromises)
        
        // 创建用户ID到用户名的映射
        const userMap = new Map()
        userResponses.forEach(response => {
          if (response) {
            let userData = response.data ? response.data : response
            if (userData?.data) {
              userData = userData.data
            }
            if (userData.id && userData.username) {
              userMap.set(String(userData.id), userData.username)
            }
          }
        })
        
        // 更新技能列表中的用户名
        skills.value.forEach(skill => {
          const username = userMap.get(String(skill.userId))
          if (username) {
            skill.username = username
          }
        })
      } catch (err) {
    
        // 不影响技能列表的显示
      }
    }
  } catch (err) {
    error.value = '数据加载失败，请稍后重试'

    ElMessage.error('数据加载失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

// 根据分类ID获取分类名称
const getCategoryName = (categoryId: number | string | null | undefined): string => {



  
  if (categoryId == null) return '其他'
  
  // 尝试各种方式匹配
  const id = Number(categoryId)
  const idStr = String(categoryId)
  

  
  // 1. 数字匹配
  let category = categories.value.find(cat => cat.id === id)
  if (category) {
  
    return category.name
  }
  
  // 2. 字符串匹配
  category = categories.value.find(cat => String(cat.id) === idStr)
  if (category) {
  
    return category.name
  }
  
  // 3. 宽松匹配（兼容不同类型）
  category = categories.value.find(cat => cat.id == categoryId) // == 而不是 ===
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

// 筛选后的技能列表
const filteredSkills = computed(() => {
  return skills.value
})

// 分页处理
const handleSizeChange = (size: number) => {
  pageSize.value = size
  currentPage.value = 1
  loadSkills()
}

const handleCurrentChange = (current: number) => {
  currentPage.value = current
  loadSkills()
}

// 搜索
const handleSearch = () => {
  currentPage.value = 1
  loadSkills()
}

// 分类变更
const handleCategoryChange = () => {
  currentPage.value = 1
  loadSkills()
}

// 查看技能详情
const viewSkillDetail = (id: number | string) => {
  // 确保传递的ID是字符串类型，避免大数字精度问题
  router.push(`/user/skill-detail/${String(id)}`)
}

// 联系用户
const contactUser = (userId: number) => {
  // 这里可以实现联系用户的逻辑

  ElMessage.success('已发送联系请求')
}

// 编辑技能
const editSkill = (id: string | number) => {
  router.push(`/user/create-skill/${id}`)
}

// 删除技能
const deleteSkill = (id: string | number) => {
  if (confirm('确定要删除这个技能吗？')) {
    skillExchangeApi.deleteSkillExchange(id)
      .then(() => {
        ElMessage.success('技能删除成功')
        // 重新加载技能列表
        loadSkills()
      })
      .catch(err => {
        ElMessage.error('技能删除失败，请稍后重试')
  
      })
  }
}

// 导航到创建技能页面
const navigateToCreateSkill = () => {
  router.push('/user/create-skill')
}

// 加载AI智能推荐
const loadAIMatches = async () => {
  try {
    const userId = localStorage.getItem('userId')
    if (!userId) {
      return
    }
    
    const response = await skillExchangeMatchApi.getMatchesForUser(Number(userId), 5)
    let data = response.data?.data || response.data
    
    if (Array.isArray(data)) {
      recommendedMatches.value = data.map((match: any) => ({
        ...match,
        skillExchange: {
          id: String(match.skillExchange.id),
          title: match.skillExchange.title || '未知技能',
          description: match.skillExchange.description || '暂无描述',
          category: match.skillExchange.categoryName || '技能交换',
          tags: match.skillExchange.tags ? match.skillExchange.tags.split(',') : [],
          image: match.skillExchange.coverImage || 
            `https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=${encodeURIComponent(match.skillExchange.title || 'skill')}&image_size=square`,
          username: match.skillExchange.username || match.skillExchange.userName || '未知用户',
          userId: match.skillExchange.userId || 0,
          city: match.skillExchange.city || '未知城市',
          learnType: getLearnType(match.skillExchange.learnType || 1),
          createdAt: formatDate(match.skillExchange.createTime || '')
        }
      }))
    }
  } catch (err) {
  }
}

// 组件挂载时加载数据
onMounted(async () => {
  await loadCategories()
  loadSkills()
  loadAIMatches()
})
</script>

<style scoped>
.skill-exchange-container {
  padding: 20px;
  min-height: 100vh;
  background: linear-gradient(135deg, #f5f7fa 0%, #e8ecf1 50%, #f0f4f8 100%);
}

.filter-card {
  margin-bottom: 20px;
}

.filter-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.filter-header h2 {
  margin: 0;
  font-size: 24px;
  color: var(--el-color-primary);
}

.search-section {
  display: flex;
  gap: 12px;
  margin-bottom: 20px;
  align-items: center;
}

.search-input {
  flex: 1;
  min-width: 300px;
}

.filter-section {
  display: flex;
  gap: 24px;
  align-items: center;
}

.filter-item {
  display: flex;
  align-items: center;
  gap: 8px;
}

.filter-label {
  font-size: 14px;
  color: var(--el-text-color-primary);
  white-space: nowrap;
}

.filter-select {
  width: 200px;
}

.skill-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(350px, 1fr));
  gap: 20px;
  margin-bottom: 30px;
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
  color: var(--el-text-color-primary);
}

.skill-meta {
  display: flex;
  gap: 15px;
  margin-bottom: 10px;
  font-size: 12px;
  color: var(--el-text-color-secondary);
}

.skill-description {
  margin: 0 0 15px 0;
  font-size: 14px;
  line-height: 1.5;
  color: var(--el-text-color-primary);
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  line-clamp: 3;
  -webkit-box-orient: vertical;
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

.pagination-container {
  display: flex;
  justify-content: center;
  margin-top: 30px;
}

@media (max-width: 768px) {
  .search-section {
    flex-direction: column;
    align-items: stretch;
    gap: 10px;
  }
  
  .search-input {
    width: 100%;
    min-width: unset;
  }
  
  .filter-section {
    flex-direction: column;
    align-items: stretch;
    gap: 12px;
  }
  
  .filter-item {
    flex-direction: column;
    align-items: flex-start;
    gap: 4px;
  }
  
  .filter-select {
    width: 100%;
  }
  
  .skill-list {
    grid-template-columns: 1fr;
  }
}
</style>