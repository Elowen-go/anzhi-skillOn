<template>
  <div class="skill-exchange-container">
    <div class="container">
      <h1 class="page-title">技能交换</h1>

    <div v-if="recommendedMatches.length > 0" class="ai-match-section">
      <div class="ai-match-header">
        <div class="ai-match-title">
          <svg width="20" height="20" viewBox="0 0 1024 1024" fill="#D4A373">
            <path d="M512 64C264.6 64 64 264.6 64 512s200.6 448 448 448 448-200.6 448-448S759.4 64 512 64zm0 820c-205.4 0-372-166.6-372-372s166.6-372 372-372 372 166.6 372 372-166.6 372-372 372z"></path>
            <path d="M512 224c-45.9 0-83.3 37.4-83.3 83.3s37.4 83.3 83.3 83.3 83.3-37.4 83.3-83.3-37.4-83.3-83.3-83.3zm0 128c-24.6 0-44.7-20.1-44.7-44.7s20.1-44.7 44.7-44.7 44.7 20.1 44.7 44.7-20.1 44.7-44.7 44.7z"></path>
            <path d="M512 448c-79.6 0-144 64.4-144 144v224c0 13.3 10.7 24 24 24s24-10.7 24-24V640c0-44.2 35.8-80 80-80s80 35.8 80 80v192c0 13.3 10.7 24 24 24s24-10.7 24-24V592c0-79.6-64.4-144-144-144zm0 208c-35.3 0-64-28.7-64-64s28.7-64 64-64 64 28.7 64 64-28.7 64-64 64z"></path>
          </svg>
          <h3>技能互补推荐</h3>
        </div>
        <p class="ai-match-subtitle">优先匹配双方能提供与想学习的技能，并参考标签、分类和城市</p>
        <button class="rematch-btn" :disabled="matchingLoading" @click="loadAIMatches">
          {{ matchingLoading ? '计算中…' : '重新计算' }}
        </button>
      </div>
      <div class="ai-match-list">
        <div
          v-for="match in recommendedMatches"
          :key="match.skillExchange.id"
          class="ai-match-card"
        >
          <div class="match-image-wrapper">
            <img :src="getImageUrl(match.skillExchange.image)" :alt="match.skillExchange.title" />
            <div class="match-badge">匹配度 {{ Math.round(match.matchScore * 100) }}%</div>
          </div>
          <div class="match-info">
            <h4 class="match-title">{{ match.skillExchange.title }}</h4>
            <div class="match-author">
              <NameAvatar :src="match.skillExchange.userAvatar" :name="match.skillExchange.userNickname || match.skillExchange.username" fallback-name="技能伙伴" :size="24" />
              <span>{{ match.skillExchange.userNickname || match.skillExchange.username || '技能伙伴' }}</span>
              <span v-if="match.skillExchange.city && !/^\d+$/.test(match.skillExchange.city)" class="match-city">{{ match.skillExchange.city }}</span>
            </div>
            <div class="match-provide">
              <span class="match-label">提供：</span>
              <span class="match-tag provide">{{ match.skillExchange.iCan || match.skillExchange.title }}</span>
            </div>
            <div class="match-want">
              <span class="match-label">想要：</span>
              <span class="match-tag want">{{ match.skillExchange.iWant || match.skillExchange.category }}</span>
            </div>
            <p v-if="match.matchReason" class="match-reason">{{ match.matchReason }}</p>
            <button class="exchange-btn" style="margin-top: 20px;" @click="viewSkillDetail(match.skillExchange.id)">立即查看</button>
          </div>
        </div>
      </div>
    </div>
      
      <div class="filter-card">
        <div class="filter-row">
          <div class="search-box">
            <div class="selector-label">搜索技能</div>
            <div class="search-input-wrapper">
              <div class="search-icon">
                <svg width="18" height="18" viewBox="0 0 1024 1024" fill="#857F79">
                  <path d="M909.6 854.5L649.9 594.8C690.2 542.7 714 477.5 714 408c0-172.3-139.7-312-312-312S90 235.7 90 408s139.7 312 312 312c69.5 0 134.7-23.8 186.8-64.1l259.7 259.7c6.6 6.6 15.3 10 24 10s17.4-3.4 24-10c13.3-13.3 13.3-34.7 0-48zM402 660c-139.2 0-252-112.8-252-252s112.8-252 252-252 252 112.8 252 252-112.8 252-252 252z"></path>
                </svg>
              </div>
              <input 
                v-model="searchQuery" 
                type="text" 
                placeholder="搜索技能..." 
                class="search-input" 
                @keyup.enter="handleSearch"
              />
            </div>
          </div>
          
          <div class="category-selector">
            <div class="selector-label">技能分类</div>
            <div class="custom-select" :class="{ active: showCategoryDropdown || selectedCategory }" @click="toggleCategoryDropdown">
              <span class="selected-value">{{ selectedCategoryName || '全部分类' }}</span>
              <svg class="dropdown-arrow" width="12" height="12" viewBox="0 0 1024 1024" fill="#857F79">
                <path d="M831.872 340.864 512 652.672 192.128 340.864a30.59 30.59 0 0 0-42.752 0 29.12 29.12 0 0 0 0 41.6L489.664 714.24a32 32 0 0 0 44.672 0l340.288-331.712a29.12 29.12 0 0 0 0-41.728 30.59 30.59 0 0 0-42.752 0z"></path>
              </svg>
            </div>
            <div v-if="showCategoryDropdown" class="dropdown-menu">
              <div 
                class="dropdown-item" 
                :class="{ active: !selectedCategory }"
                @click="selectCategory('')"
              >
                全部分类
              </div>
              <div 
                v-for="cat in topLevelCategories" 
                :key="cat.id" 
                class="dropdown-item"
                :class="{ active: selectedCategory === cat.id }"
                @click="selectCategory(cat.id)"
              >
                {{ cat.name }}
              </div>
            </div>
          </div>
          
          <div class="sort-selector">
            <div class="selector-label">排序方式</div>
            <div class="custom-select" :class="{ active: showSortDropdown || sortBy !== 'newest' }" @click="toggleSortDropdown">
              <span class="selected-value">{{ sortByName || '默认排序' }}</span>
              <svg class="dropdown-arrow" width="12" height="12" viewBox="0 0 1024 1024" fill="#857F79">
                <path d="M831.872 340.864 512 652.672 192.128 340.864a30.59 30.59 0 0 0-42.752 0 29.12 29.12 0 0 0 0 41.6L489.664 714.24a32 32 0 0 0 44.672 0l340.288-331.712a29.12 29.12 0 0 0 0-41.728 30.59 30.59 0 0 0-42.752 0z"></path>
              </svg>
            </div>
            <div v-if="showSortDropdown" class="dropdown-menu">
              <div 
                class="dropdown-item" 
                :class="{ active: sortBy === 'newest' }"
                @click="selectSort('newest')"
              >
                最新发布
              </div>
              <div 
                class="dropdown-item"
                :class="{ active: sortBy === 'popular' }"
                @click="selectSort('popular')"
              >
                热度最高
              </div>
            </div>
          </div>
        </div>
        
        <div class="filter-footer">
          <div class="skill-count">共 {{ displayedSkillCount }} 个技能</div>
          <button class="publish-btn" @click="navigateToCreateSkill">
            <svg width="16" height="16" viewBox="0 0 1024 1024" fill="currentColor">
              <path d="M480 480V128a32 32 0 0 1 64 0v352h352a32 32 0 1 1 0 64H544v352a32 32 0 1 1-64 0V544H128a32 32 0 0 1 0-64z"></path>
            </svg>
            发布技能
          </button>
        </div>
      </div>

    <div class="skill-section">
      <div v-if="loading" class="skill-list-state" aria-live="polite">
        <el-empty description="正在加载技能..." />
      </div>

      <div v-else-if="error" class="skill-list-state" aria-live="polite">
        <el-empty description="技能加载失败">
          <button class="empty-state-action" type="button" @click="loadSkills">
            重新加载
          </button>
        </el-empty>
      </div>

      <div v-else-if="!filteredSkills.length" class="skill-list-state" aria-live="polite">
        <el-empty :description="hasActiveFilters ? '没有找到匹配的技能' : '暂无可交换技能'">
          <button
            v-if="hasActiveFilters"
            class="empty-state-action"
            type="button"
            @click="resetFilters"
          >
            清除筛选
          </button>
        </el-empty>
      </div>

      <div v-else class="skill-list">
        <div
          v-for="skill in filteredSkills"
          :key="skill.id"
          class="skill-card"
        >
          <div class="skill-image-wrapper">
            <img :src="getImageUrl(skill.image)" :alt="skill.title" />
          </div>
          <div class="skill-info">
            <h4 class="skill-title">{{ skill.title }}</h4>
            <div class="match-author">
              <NameAvatar :src="skill.userAvatar" :name="skill.userNickname || skill.username" fallback-name="技能伙伴" :size="24" />
              <span>{{ skill.userNickname || skill.username || '技能伙伴' }}</span>
              <span v-if="skill.city && !/^\d+$/.test(skill.city)" class="match-city">{{ skill.city }}</span>
            </div>
            <div class="match-provide">
              <span class="match-label">提供：</span>
              <span class="match-tag provide">{{ skill.iCan || skill.title }}</span>
            </div>
            <div class="match-want">
              <span class="match-label">想要：</span>
              <span class="match-tag want">{{ skill.iWant || skill.category }}</span>
            </div>
            <p class="skill-description">{{ skill.description }}</p>
            <div class="skill-actions">
              <button class="exchange-btn" @click="viewSkillDetail(skill.id)">查看详情</button>
              <template v-if="isLoggedIn && String(skill.userId) === currentUserId">
                <button class="exchange-btn small secondary" @click="editSkill(skill.id)">编辑</button>
                <button class="exchange-btn small danger" @click="deleteSkill(skill.id)">删除</button>
              </template>
              <button v-else class="exchange-btn small secondary" @click="contactUser(skill)">联系对方</button>
            </div>
          </div>
        </div>
      </div>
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
  </div>
</template>

<script lang="ts" setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '../../stores/user'
import { skillExchangeApi } from '../../api/skillexchange'
import { userApi } from '../../api/user'
import { categoryApi } from '../../api/category'
import { skillExchangeMatchApi } from '../../api/skillExchangeMatch'
import { promptLogin } from '../../utils/loginPrompt'
import { getImageUrl } from '../../utils/url'
import NameAvatar from '../../components/NameAvatar.vue'
import type { Id } from '../../types'

// 下拉菜单状态
const showCategoryDropdown = ref(false)
const showSortDropdown = ref(false)

// 关闭所有下拉菜单
const closeAllDropdowns = () => {
  showCategoryDropdown.value = false
  showSortDropdown.value = false
}

// 点击外部关闭下拉菜单
const handleClickOutside = (event: MouseEvent) => {
  const target = event.target as HTMLElement
  if (!target.closest('.custom-select') && !target.closest('.dropdown-menu')) {
    closeAllDropdowns()
  }
}

// 分类下拉菜单
const toggleCategoryDropdown = () => {
  showCategoryDropdown.value = !showCategoryDropdown.value
  showSortDropdown.value = false
}

// 排序下拉菜单
const toggleSortDropdown = () => {
  showSortDropdown.value = !showSortDropdown.value
  showCategoryDropdown.value = false
}

// 选择分类
const selectCategory = (value: string | number) => {
  selectedCategory.value = value
  showCategoryDropdown.value = false
  currentPage.value = 1
  loadSkills()
}

// 选择排序
const selectSort = (value: string) => {
  sortBy.value = value
  showSortDropdown.value = false
  currentPage.value = 1
  loadSkills()
}

// 排序名称
const sortByName = computed(() => {
  const sortOptions: Record<string, string> = {
    'newest': '最新发布',
    'popular': '热度最高'
  }
  return sortOptions[sortBy.value] || '默认排序'
})

// 分类类型定义
interface Category {
  id: Id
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
  userNickname?: string
  userId: Id
  city: string
  learnType: string
  createdAt: string
  iCan?: string
  iWant?: string
  userAvatar?: string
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
  sourceSkillTitle?: string
  sourceICan?: string
  sourceIWant?: string
}

const router = useRouter()
const userStore = useUserStore()

const recommendedMatches = ref<MatchDTO[]>([])
const matchingLoading = ref(false)

// 当前登录用户ID
const currentUserId = computed(() => (userStore.userId ? String(userStore.userId) : ''))
const isLoggedIn = computed(() => userStore.isLoggedIn)

// 分类数据
const categories = ref<Category[]>([])
// 用于筛选显示的一级分类
const topLevelCategories = ref<Category[]>([])

// 搜索和筛选
const searchQuery = ref('')
const selectedCategory = ref<number | string>('')
const sortBy = ref('newest')

// 选中的分类名称
const selectedCategoryName = computed(() => {
  if (!selectedCategory.value) return ''
  const category = topLevelCategories.value.find(cat => cat.id == selectedCategory.value)
  return category?.name || ''
})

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

const hasActiveFilters = computed(() => Boolean(
  searchQuery.value || selectedCategory.value !== '' || sortBy.value !== 'newest'
))

const resetFilters = () => {
  searchQuery.value = ''
  selectedCategory.value = ''
  sortBy.value = 'newest'
  currentPage.value = 1
  loadSkills()
}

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
  error.value = ''
  try {
    const params: any = {
      page: currentPage.value,
      size: pageSize.value
    }
    
    // 添加搜索条件
    if (searchQuery.value) params.keyword = searchQuery.value
    if (selectedCategory.value !== '') params.categoryId = selectedCategory.value
    

    let response = await skillExchangeApi.getSkillExchanges(params) as any

    // 统一提取数据和总数 - 处理多种可能的返回格式
    let listData: any[] = []
    let totalCount: number = 0

    const rawData: any = response?.data ?? response

    if (Array.isArray(rawData)) {
      listData = rawData
      totalCount = rawData.length
    } else if (rawData && Array.isArray(rawData.records)) {
      listData = rawData.records
      totalCount = Number(rawData.total || rawData.records.length || 0)
    } else if (rawData && rawData.data && Array.isArray(rawData.data.records)) {
      listData = rawData.data.records
      totalCount = Number(rawData.data.total || rawData.data.records.length || 0)
    }

    skills.value = listData.map((skill: any) => {
      return {
        id: String(skill.id || 0),
        title: skill.title || '未知技能',
        description: skill.description || '暂无描述',
        category: getCategoryName(skill.categoryId),
        tags: skill.tags ? skill.tags.split(',') : [],
        image: skill.coverImage || '/images/placeholder.svg',
        username: skill.userName || skill.username || '',
        userNickname: skill.userNickname || skill.nickname || '',
        userAvatar: skill.userAvatar || '',
        userId: skill.userId || 0,
        city: skill.city || '未知城市',
        learnType: getLearnType(skill.learnType || 1),
        createdAt: formatDate(skill.createTime || ''),
        iCan: skill.iCan || '',
        iWant: skill.iWant || ''
      }
    })
    totalSkills.value = totalCount
    
    // 获取用户信息
    if (skills.value.length > 0) {
      try {
        // 收集所有需要获取的用户ID
        const userIds = [...new Set(skills.value.map(skill => skill.userId)
          .filter(id => id != null && String(id).length > 0))]
        
        // 并行获取用户信息
        const userPromises = userIds.map(userId => {
          return userApi.getUserById(userId).catch(() => null)
        })
        
        const userResponses = await Promise.all(userPromises)
        
        // Keep the display name and account name separate for consistent fallback behavior.
        const userMap = new Map<string, { username: string; nickname: string }>()
        userResponses.forEach(response => {
          if (response) {
            let userData = response.data ? response.data : response
            if (userData?.data) {
              userData = userData.data
            }
            if (userData.id) {
              userMap.set(String(userData.id), {
                username: userData.username || '',
                nickname: userData.nickname || userData.userNickname || ''
              })
            }
          }
        })
        
        // Apply the latest profile names while preserving names already returned with the skill.
        skills.value.forEach(skill => {
          const profile = userMap.get(String(skill.userId))
          if (profile?.username) skill.username = profile.username
          if (profile?.nickname) skill.userNickname = profile.nickname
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
  const idStr = String(categoryId)
  const category = categories.value.find(cat => String(cat.id) === idStr)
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

// 显示的技能总数（包括AI匹配和搜索结果，去重）
const displayedSkillCount = computed(() => {
  const matchIds = new Set(recommendedMatches.value.map(m => m.skillExchange.id))
  const skillIds = new Set(filteredSkills.value.map(s => s.id))
  const allIds = new Set([...matchIds, ...skillIds])
  return allIds.size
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

// 查看技能详情
const viewSkillDetail = (id: number | string) => {
  // 确保传递的ID是字符串类型，避免大数字精度问题
  router.push(`/user/skill-detail/${String(id)}`)
}

// 联系用户
const contactUser = (skill: Skill) => {
  const targetUserId = skill.userId

  if (!isLoggedIn.value || !currentUserId.value) {
    promptLogin()
    return
  }

  if (!targetUserId) {
    ElMessage.error('无法获取对方用户信息')
    return
  }

  if (String(targetUserId) === String(currentUserId.value)) {
    ElMessage.warning('不能联系自己')
    return
  }

  router.push(`/user/chat?userId=${String(targetUserId)}`)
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
      .catch(() => {
        ElMessage.error('技能删除失败，请稍后重试')
      })
  }
}

// 导航到创建技能页面
const navigateToCreateSkill = () => {
  if (!isLoggedIn.value) {
    promptLogin()
    return
  }

  router.push('/user/create-skill')
}

// 加载AI智能推荐
const loadAIMatches = async () => {
  if (matchingLoading.value) return
  matchingLoading.value = true
  try {
    const userId = userStore.userId ? String(userStore.userId) : ''
    if (!userId) {
      return
    }
    
    const response = await skillExchangeMatchApi.getMatchesForUser(userId, 3)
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
            '/images/placeholder.svg',
          username: match.skillExchange.username || match.skillExchange.userName || '',
          userNickname: match.skillExchange.userNickname || match.skillExchange.nickname || '',
          userId: match.skillExchange.userId || 0,
          city: match.skillExchange.city || '未知城市',
          learnType: getLearnType(match.skillExchange.learnType || 1),
          createdAt: formatDate(match.skillExchange.createTime || ''),
          iCan: match.skillExchange.iCan || '',
          iWant: match.skillExchange.iWant || '',
          userAvatar: match.skillExchange.userAvatar || ''
        }
      }))
    }
  } catch (err) {
    ElMessage.error('匹配结果加载失败，请稍后重试')
  } finally {
    matchingLoading.value = false
  }
}

// 组件挂载时加载数据
onMounted(async () => {
  await loadCategories()
  loadSkills()
  loadAIMatches()
  document.addEventListener('click', handleClickOutside)
})

onUnmounted(() => {
  document.removeEventListener('click', handleClickOutside)
})
</script>

<style scoped>
.skill-exchange-container {
  min-height: 100vh;
  background: #EBE5DF;
}

.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.page-title {
  font-size: 28px;
  font-weight: 600;
  color: #333;
  margin-bottom: 20px;
}

.filter-card {
  background: #EBE5DF;
  border-radius: 20px;
  padding: 24px;
  margin-bottom: 20px;
  box-shadow: 
    8px 8px 16px rgba(0, 0, 0, 0.08),
    -8px -8px 16px rgba(255, 255, 255, 0.8);
}

.filter-row {
  display: flex;
  gap: 24px;
  align-items: flex-end;
  flex-wrap: wrap;
}

.search-box,
.category-selector,
.provide-selector,
.sort-selector {
  flex: 1;
  min-width: 200px;
}

.selector-label {
  font-size: 12px;
  color: #857F79;
  margin-bottom: 8px;
  display: block;
}

.search-input-wrapper {
  display: flex;
  align-items: center;
  background: #EBE5DF;
  border-radius: 12px;
  padding: 0 16px;
  box-shadow: 
    inset 4px 4px 8px rgba(0, 0, 0, 0.08),
    inset -4px -4px 8px rgba(255, 255, 255, 0.6);
}

.search-icon {
  margin-right: 12px;
}

.search-input {
  flex: 1;
  border: none;
  background: transparent;
  padding: 12px 0;
  font-size: 14px;
  color: #333;
  outline: none;
}

.search-input::placeholder {
  color: #BBB5B0;
}

.custom-select {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: #EBE5DF;
  border-radius: 12px;
  padding: 12px 16px;
  cursor: pointer;
  box-shadow: 
    inset 4px 4px 8px rgba(0, 0, 0, 0.08),
    inset -4px -4px 8px rgba(255, 255, 255, 0.6);
  transition: all 0.3s ease;
}

.custom-select:hover {
  box-shadow: 
    inset 2px 2px 4px rgba(0, 0, 0, 0.08),
    inset -2px -2px 4px rgba(255, 255, 255, 0.6);
}

.custom-select.active {
  box-shadow: 
    inset 2px 2px 4px rgba(0, 0, 0, 0.1),
    inset -2px -2px 4px rgba(255, 255, 255, 0.4);
}

.selected-value {
  font-size: 14px;
  color: #333;
}

.dropdown-arrow {
  transition: transform 0.3s ease;
}

.custom-select.active .dropdown-arrow {
  transform: rotate(180deg);
}

.dropdown-menu {
  position: absolute;
  top: calc(100% + 8px);
  left: 0;
  right: 0;
  background: #EBE5DF;
  border-radius: 12px;
  box-shadow: 
    8px 8px 16px rgba(0, 0, 0, 0.12),
    -4px -4px 12px rgba(255, 255, 255, 0.6);
  overflow: hidden;
  z-index: 100;
}

.dropdown-item {
  padding: 12px 16px;
  font-size: 14px;
  color: #333;
  cursor: pointer;
  transition: all 0.2s ease;
}

.dropdown-item:hover {
  background: #D4A373;
  color: #fff;
}

.dropdown-item.active {
  background: #D4A373;
  color: #fff;
}

.category-selector,
.provide-selector,
.sort-selector {
  position: relative;
}

.filter-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 20px;
  padding-top: 16px;
  border-top: 1px solid rgba(0, 0, 0, 0.06);
}

.skill-count {
  font-size: 14px;
  color: #857F79;
}

.publish-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 20px;
  background: linear-gradient(135deg, #D4A373 0%, #C9945C 100%);
  border: none;
  border-radius: 12px;
  color: #fff;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  box-shadow: 
    4px 4px 8px rgba(212, 163, 115, 0.3),
    -2px -2px 6px rgba(255, 255, 255, 0.5);
  transition: all 0.3s ease;
}

.publish-btn:hover {
  transform: translateY(-2px);
  box-shadow: 
    6px 6px 12px rgba(212, 163, 115, 0.4),
    -3px -3px 8px rgba(255, 255, 255, 0.4);
}

.publish-btn:active {
  transform: translateY(0);
  box-shadow: 
    2px 2px 4px rgba(212, 163, 115, 0.3),
    -1px -1px 2px rgba(255, 255, 255, 0.3);
}

.ai-match-section {
  margin-bottom: 24px;
  background: #EBE5DF;
  border-radius: 20px;
  padding: 24px;
  box-shadow: 
    8px 8px 16px rgba(0, 0, 0, 0.08),
    -8px -8px 16px rgba(255, 255, 255, 0.8);
}

.skill-section {
  background: #EBE5DF;
  border-radius: 20px;
  padding: 24px;
  box-shadow: 
    8px 8px 16px rgba(0, 0, 0, 0.08),
    -8px -8px 16px rgba(255, 255, 255, 0.8);
}

.ai-match-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 24px;
  padding-bottom: 16px;
  border-bottom: 1px solid rgba(0, 0, 0, 0.06);
}

.ai-match-title {
  display: flex;
  align-items: center;
  gap: 8px;
}

.ai-match-title h3 {
  font-size: 18px;
  font-weight: 600;
  color: #333;
  margin: 0;
}

.ai-match-subtitle {
  font-size: 14px;
  color: #857F79;
  margin: 0;
}

.rematch-btn {
  padding: 10px 24px;
  background: linear-gradient(135deg, #D4A373 0%, #C9945C 100%);
  border: none;
  border-radius: 20px;
  color: #fff;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  box-shadow: 
    4px 4px 8px rgba(212, 163, 115, 0.3),
    -2px -2px 6px rgba(255, 255, 255, 0.5);
  transition: all 0.3s ease;
}

.rematch-btn:hover {
  transform: translateY(-2px);
  box-shadow: 
    6px 6px 12px rgba(212, 163, 115, 0.4),
    -3px -3px 8px rgba(255, 255, 255, 0.4);
}

.ai-match-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 20px;
}

.ai-match-card {
  background: #EBE5DF;
  border-radius: 16px;
  padding: 16px;
  box-shadow:
    8px 8px 16px rgba(0, 0, 0, 0.12),
    -8px -8px 16px rgba(255, 255, 255, 0.8);
  transition: all 0.3s ease;
}

.ai-match-card:hover {
  box-shadow:
    4px 4px 8px rgba(0, 0, 0, 0.08),
    -4px -4px 8px rgba(255, 255, 255, 0.9);
  transform: translateY(-2px);
}

.match-image-wrapper {
  position: relative;
  width: 100%;
  height: 120px;
  border-radius: 12px;
  overflow: hidden;
  margin-bottom: 12px;
}

.match-image-wrapper img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.match-badge {
  position: absolute;
  top: 8px;
  right: 8px;
  background: rgba(212, 163, 115, 0.9);
  color: #fff;
  padding: 4px 10px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 500;
}

.match-info {
  display: flex;
  flex-direction: column;
}

.match-title {
  font-size: 16px;
  font-weight: 600;
  color: #333;
  margin: 0 0 8px 0;
}

.match-author {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  color: #857F79;
  margin-bottom: 10px;
}

.match-city {
  margin-left: auto;
  padding: 2px 8px;
  background: rgba(133, 127, 121, 0.15);
  border-radius: 8px;
}

.match-provide,
.match-want {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 8px;
  flex-wrap: wrap;
}

.match-label {
  font-size: 13px;
  color: #857F79;
}

.match-tag {
  padding: 3px 10px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 500;
}

.match-tag.provide {
  background: rgba(212, 163, 115, 0.15);
  color: #D4A373;
}

.match-tag.want {
  background: rgba(239, 118, 118, 0.15);
  color: #EF7676;
}

.exchange-btn {
  flex: 1;
  padding: 10px;
  background: #EBE5DF;
  border: none;
  border-radius: 12px;
  color: #333;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  box-shadow: 
    4px 4px 8px rgba(0, 0, 0, 0.08),
    -4px -4px 8px rgba(255, 255, 255, 0.8);
  transition: all 0.3s ease;
}

.exchange-btn:hover {
  transform: translateY(-2px);
  box-shadow: 
    6px 6px 12px rgba(0, 0, 0, 0.1),
    -4px -4px 12px rgba(255, 255, 255, 0.6);
}

.exchange-btn:active {
  transform: translateY(0);
  box-shadow: 
    2px 2px 4px rgba(0, 0, 0, 0.08),
    -2px -2px 4px rgba(255, 255, 255, 0.4);
}

.match-meta {
  display: flex;
  gap: 12px;
  font-size: 12px;
  color: #857F79;
  margin-bottom: 10px;
}

.match-reason {
  font-size: 13px;
  color: #666;
  line-height: 1.5;
  margin: 0 0 12px 0;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
}

.match-tags {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.match-tag {
  padding: 4px 10px;
  background: rgba(212, 163, 115, 0.15);
  color: #D4A373;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 500;
}

.skill-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 20px;
}

.skill-list-state {
  min-height: 280px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 16px;
  background: rgba(255, 255, 255, 0.18);
}

.skill-list-state :deep(.el-empty) {
  padding: 40px 0;
}

.skill-list-state :deep(.el-empty__description p) {
  color: #857F79;
  font-size: 14px;
}

.empty-state-action {
  padding: 9px 18px;
  border: none;
  border-radius: 18px;
  color: #fff;
  background: #D4A373;
  box-shadow:
    4px 4px 8px rgba(196, 147, 99, 0.34),
    -3px -3px 8px rgba(255, 255, 255, 0.72);
  cursor: pointer;
  transition: all 0.2s ease;
}

.empty-state-action:hover {
  background: #c49363;
  transform: translateY(-1px);
}

.skill-card {
  background: #EBE5DF;
  border-radius: 16px;
  padding: 16px;
  box-shadow:
    8px 8px 16px rgba(0, 0, 0, 0.12),
    -8px -8px 16px rgba(255, 255, 255, 0.8);
  transition: all 0.3s ease;
}

.skill-card:hover {
  box-shadow:
    4px 4px 8px rgba(0, 0, 0, 0.08),
    -4px -4px 8px rgba(255, 255, 255, 0.9);
  transform: translateY(-2px);
}

.skill-image-wrapper {
  position: relative;
  width: 100%;
  height: 120px;
  border-radius: 12px;
  overflow: hidden;
  margin-bottom: 12px;
}

.skill-image-wrapper img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.icon-btn {
  width: 28px;
  height: 28px;
  border-radius: 8px;
  border: none;
  background: rgba(255, 255, 255, 0.9);
  backdrop-filter: blur(4px);
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.1);
  transition: all 0.2s ease;
}

.icon-btn:hover {
  transform: scale(1.1);
}

.icon-btn.edit {
  color: #D4A373;
}

.icon-btn.edit:hover {
  background: rgba(212, 163, 115, 0.15);
}

.icon-btn.delete {
  color: #EF7676;
}

.icon-btn.delete:hover {
  background: rgba(239, 118, 118, 0.15);
}

.skill-info {
  display: flex;
  flex-direction: column;
}

.skill-title {
  font-size: 16px;
  font-weight: 600;
  color: #333;
  margin: 0 0 8px 0;
}

.skill-actions {
  display: flex;
  gap: 8px;
  margin-top: 16px;
  flex-wrap: wrap;
}

.exchange-btn.secondary {
  background: #EBE5DF;
  color: #666;
}

.exchange-btn.danger {
  background: rgba(239, 118, 118, 0.15);
  color: #EF7676;
}

.exchange-btn.small {
  flex: 0 0 auto;
  padding: 10px 16px;
  font-size: 13px;
}

.skill-description {
  font-size: 13px;
  color: #666;
  line-height: 1.5;
  margin: 8px 0 0 0;
  height: 60px;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
}

.pagination-container {
  display: flex;
  justify-content: center;
  margin-top: 30px;
}

.pagination-container :deep(.el-pagination) {
  --el-pagination-bg-color: transparent;
  --el-pagination-button-bg-color: transparent;
  --el-pagination-hover-color: #D4A373;
  display: flex;
  align-items: center;
  gap: 12px;
}

.pagination-container :deep(.el-pagination .el-pagination__total) {
  color: #857F79;
  font-size: 13px;
}

.pagination-container :deep(.el-pagination .el-pagination__sizes) {
  margin: 0;
}

.pagination-container :deep(.el-pagination .el-select__wrapper) {
  background: #EBE5DF;
  border-radius: 20px;
  box-shadow:
    4px 4px 8px rgba(0, 0, 0, 0.08),
    -4px -4px 8px rgba(255, 255, 255, 0.8);
  border: none;
  padding: 6px 12px;
}

.pagination-container :deep(.el-pagination .el-pager) {
  background: #EBE5DF;
  border-radius: 24px;
  padding: 6px 12px;
  box-shadow:
    4px 4px 8px rgba(0, 0, 0, 0.08),
    -4px -4px 8px rgba(255, 255, 255, 0.8);
  display: flex;
  gap: 4px;
}

.pagination-container :deep(.el-pagination .btn-prev),
.pagination-container :deep(.el-pagination .btn-next) {
  background: transparent;
  border: none;
  color: #857F79;
  font-size: 14px;
  padding: 0 4px;
}

.pagination-container :deep(.el-pagination .number) {
  background: transparent;
  border-radius: 50%;
  min-width: 32px;
  height: 32px;
  line-height: 32px;
  color: #666;
  font-size: 14px;
  transition: all 0.2s ease;
}

.pagination-container :deep(.el-pagination .number:hover) {
  color: #D4A373;
}

.pagination-container :deep(.el-pagination .number.is-active) {
  background: #D4A373;
  color: #fff;
  box-shadow:
    2px 2px 4px rgba(212, 163, 115, 0.3),
    -2px -2px 4px rgba(255, 255, 255, 0.5);
}

.pagination-container :deep(.el-pagination .el-pagination__jump) {
  color: #857F79;
  font-size: 13px;
  margin: 0;
}

.pagination-container :deep(.el-pagination .el-pagination__jump .el-input__wrapper) {
  background: #EBE5DF;
  border-radius: 20px;
  box-shadow:
    4px 4px 8px rgba(0, 0, 0, 0.08),
    -4px -4px 8px rgba(255, 255, 255, 0.8);
  border: none;
  padding: 4px 12px;
}

.pagination-container :deep(.el-pagination .el-input__inner) {
  background: transparent;
  color: #666;
  text-align: center;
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
