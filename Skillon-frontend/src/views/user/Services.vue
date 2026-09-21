<template>
  <div class="services">
    <div class="container">
      <h1 class="page-title">服务列表</h1>
      
      <!-- 搜索和筛选 -->
      <div class="filter-card">
      <div class="filter-row">
        <div class="search-box">
          <div class="selector-label">搜索服务</div>
          <div class="search-input-wrapper">
            <div class="search-icon">
              <svg width="18" height="18" viewBox="0 0 1024 1024" fill="#857F79">
                <path d="M909.6 854.5L649.9 594.8C690.2 542.7 714 477.5 714 408c0-172.3-139.7-312-312-312S90 235.7 90 408s139.7 312 312 312c69.5 0 134.7-23.8 186.8-64.1l259.7 259.7c6.6 6.6 15.3 10 24 10s17.4-3.4 24-10c13.3-13.3 13.3-34.7 0-48zM402 660c-139.2 0-252-112.8-252-252s112.8-252 252-252 252 112.8 252 252-112.8 252-252 252z"></path>
              </svg>
            </div>
            <input 
              v-model="searchForm.keyword" 
              type="text" 
              placeholder="搜索服务名称..." 
              class="search-input" 
              @keyup.enter="handleSearch"
            />
          </div>
        </div>
        
        <div class="category-selector">
          <div class="selector-label">服务分类</div>
          <div class="custom-select" :class="{ active: showCategoryDropdown || searchForm.category }" @click="toggleCategoryDropdown">
            <span class="selected-value">{{ selectedCategoryName || '全部分类' }}</span>
            <svg class="dropdown-arrow" width="12" height="12" viewBox="0 0 1024 1024" fill="#857F79">
              <path d="M831.872 340.864 512 652.672 192.128 340.864a30.59 30.59 0 0 0-42.752 0 29.12 29.12 0 0 0 0 41.6L489.664 714.24a32 32 0 0 0 44.672 0l340.288-331.712a29.12 29.12 0 0 0 0-41.728 30.59 30.59 0 0 0-42.752 0z"></path>
            </svg>
          </div>
          <div v-if="showCategoryDropdown" class="dropdown-menu">
            <div 
              class="dropdown-item" 
              :class="{ active: !searchForm.category }"
              @click="selectCategory('')"
            >
              全部分类
            </div>
            <div 
              v-for="cat in categoryOptions" 
              :key="cat.id" 
              class="dropdown-item"
              :class="{ active: String(searchForm.category) === String(cat.id) }"
              @click="selectCategory(cat.id)"
            >
              {{ cat.name }}
            </div>
          </div>
        </div>
        
        <div class="price-range">
          <div class="selector-label">价格范围</div>
          <div class="price-display">
            <span>0</span>
            <div class="price-track" ref="priceTrackRef" @mousedown="startDrag" @touchstart="startDrag">
              <div class="price-fill" :style="{ width: `${priceRangePercent}%` }"></div>
              <div class="price-slider" :style="{ left: `${priceRangePercent}%` }"></div>
            </div>
            <span>{{ maxPrice }}</span>
          </div>
        </div>
      </div>
      
      <div class="filter-row">
        <div class="sort-section">
          <span class="sort-label">排序：</span>
          <div class="sort-buttons">
            <button 
              class="sort-btn" 
              :class="{ active: !searchForm.sort || searchForm.sort === '' }"
              @click="selectSort('')"
            >
              默认排序
            </button>
            <button 
              class="sort-btn" 
              :class="{ active: searchForm.sort === 'price-asc' }"
              @click="selectSort('price-asc')"
            >
              价格 ↑
            </button>
            <button 
              class="sort-btn" 
              :class="{ active: searchForm.sort === 'price-desc' }"
              @click="selectSort('price-desc')"
            >
              价格 ↓
            </button>
            <button 
              class="sort-btn" 
              :class="{ active: searchForm.sort === 'sales-desc' }"
              @click="selectSort('sales-desc')"
            >
              销量
            </button>
            <button 
              class="sort-btn" 
              :class="{ active: searchForm.sort === 'rating-desc' }"
              @click="selectSort('rating-desc')"
            >
              评分
            </button>
            <button 
              class="sort-btn" 
              :class="{ active: searchForm.sort === 'newest' }"
              @click="selectSort('newest')"
            >
              最新发布
            </button>
          </div>
        </div>
        
        <div class="service-count">
          共 <span class="count-number">{{ total }}</span> 个服务
        </div>
      </div>
    </div>
    
    <!-- 服务列表 -->
    <div v-if="loading" class="service-list-state" aria-live="polite">
      <div class="empty-state-icon loading-icon">
        <el-icon :size="30"><Loading /></el-icon>
      </div>
      <h3>正在加载服务</h3>
      <p>正在为你整理可用的技能服务，请稍候。</p>
    </div>

    <div v-else-if="error" class="service-list-state" aria-live="polite">
      <div class="empty-state-icon error-state-icon">
        <el-icon :size="30"><WarningFilled /></el-icon>
      </div>
      <h3>服务加载失败</h3>
      <p>{{ error }}</p>
      <button class="empty-state-action" type="button" @click="loadServices">
        重新加载
      </button>
    </div>

    <div v-else-if="!serviceList.length" class="service-list-state" aria-live="polite">
      <div class="empty-state-icon">
        <el-icon :size="30"><ServiceIcon /></el-icon>
      </div>
      <h3>{{ hasActiveFilters ? '没有找到匹配的服务' : '暂时还没有服务' }}</h3>
      <p>{{ hasActiveFilters ? '可以调整筛选条件，换个关键词再试试。' : '服务正在准备中，稍后再来看看吧。' }}</p>
      <button v-if="hasActiveFilters" class="empty-state-action" type="button" @click="resetFilters">
        清除筛选
      </button>
    </div>

    <div v-else class="service-list">
      <div class="service-card" v-for="service in serviceList" :key="service.id" @click="handleServiceClick(service.id)">
          <div class="service-image-wrapper">
            <div class="service-image">
              <img :src="getImageUrl(service.image)" alt="服务图片" />
              <span class="service-price-tag">¥{{ service.price ? service.price.toFixed(2) : '0' }}起</span>
            </div>
          </div>
        <div class="service-content">
          <div class="service-category">
            <span>{{ service.tags.join('、') || '服务' }}</span>
          </div>
          <h3 class="service-title">{{ service.title }}</h3>
          <div class="service-rating-row">
            <el-rate v-model="service.rating" disabled :max="5" show-score text-color="#D4A373" />
            <span class="rating-count">({{ service.ratingCount }})</span>
          </div>
          <div class="service-stats">
            <span class="service-sales">销量: {{ service.sales }}</span>
            <span class="service-orders">订单: {{ service.orders }}</span>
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
    
    <!-- 分页 -->
    <div class="pagination">
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        :total="total"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
    </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onBeforeUnmount, reactive, computed, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { serviceApi } from '../../api/service'
import { categoryApi, type Category } from '../../api/category'
import { getImageUrl } from '../../utils/url'
import type { Id } from '../../types'
import { Loading, Service as ServiceIcon, WarningFilled } from '@element-plus/icons-vue'

// 服务类型定义
interface Service {
  id: Id
  title: string
  price: number
  rating: number
  ratingCount: number
  merchantName: string
  sales: number
  orders: number
  image: string
  tags: string[]
  avatar: string
}

const router = useRouter()
const route = useRoute()

// 分类数据
const categories = ref<Category[]>([])

const categoryOptions = ref<any[]>([])

// 搜索表单
const searchForm = reactive({
  keyword: '',
  category: '',
  priceRange: '',
  sort: ''
})

// 新筛选UI相关状态
const showCategoryDropdown = ref(false)
const priceRangePercent = ref(100)
const maxPrice = ref('500¥')
const priceTrackRef = ref<HTMLElement | null>(null)
const isDragging = ref(false)
const MAX_PRICE = 500
let priceUpdateTimer: number | null = null

// 获取选中分类名称
const selectedCategoryName = computed(() => {
  if (!searchForm.category) return ''
  const targetId = String(searchForm.category)

  const findCategoryName = (tree: Category[]): string => {
    for (const category of tree) {
      if (String(category.id) === targetId) {
        return category.name
      }
      if (category.children && category.children.length > 0) {
        const childName = findCategoryName(category.children)
        if (childName) {
          return childName
        }
      }
    }
    return ''
  }

  return findCategoryName(categoryOptions.value)
})

// 切换分类下拉框
const toggleCategoryDropdown = () => {
  showCategoryDropdown.value = !showCategoryDropdown.value
}

// 选择分类
const selectCategory = (categoryId: any) => {
  searchForm.category = categoryId
  showCategoryDropdown.value = false
  currentPage.value = 1
  loadServices()
}

// 选择排序
const selectSort = (sortValue: string) => {
  searchForm.sort = sortValue
  currentPage.value = 1
  loadServices()
}

// 更新价格范围（仅更新UI，不立即请求）
const updatePriceRange = (clientX: number) => {
  if (!priceTrackRef.value) return
  
  const rect = priceTrackRef.value.getBoundingClientRect()
  const x = clientX - rect.left
  const percent = Math.max(0, Math.min(100, (x / rect.width) * 100))
  
  priceRangePercent.value = percent
  
  const currentMaxPrice = Math.round((percent / 100) * MAX_PRICE)
  maxPrice.value = `${currentMaxPrice}¥`
  
  // 更新搜索表单
  searchForm.priceRange = `0-${currentMaxPrice}`
}

// 延迟加载服务列表

// 开始拖动
const startDrag = (e: MouseEvent | TouchEvent) => {
  e.preventDefault()
  isDragging.value = true
  document.body.classList.add('price-dragging')
  const clientX = 'touches' in e ? e.touches[0].clientX : e.clientX
  updatePriceRange(clientX)
  
  // 添加移动和结束事件监听
  window.addEventListener('mousemove', doDrag)
  window.addEventListener('mouseup', stopDrag)
  window.addEventListener('touchmove', doDrag)
  window.addEventListener('touchend', stopDrag)
}

// 拖动中（仅更新UI，不计算）
const doDrag = (e: MouseEvent | TouchEvent) => {
  if (!isDragging.value) return
  e.preventDefault()
  const clientX = 'touches' in e ? e.touches[0].clientX : e.clientX
  updatePriceRange(clientX)
}

// 结束拖动
const stopDrag = () => {
  isDragging.value = false
  document.body.classList.remove('price-dragging')
  window.removeEventListener('mousemove', doDrag)
  window.removeEventListener('mouseup', stopDrag)
  window.removeEventListener('touchmove', doDrag)
  window.removeEventListener('touchend', stopDrag)
  
  // 松开鼠标后，等待300ms再计算
  if (priceUpdateTimer) {
    clearTimeout(priceUpdateTimer)
  }
  priceUpdateTimer = window.setTimeout(() => {
    currentPage.value = 1
    loadServices()
  }, 300)
}

onBeforeUnmount(() => {
  isDragging.value = false
  document.body.classList.remove('price-dragging')
  window.removeEventListener('mousemove', doDrag)
  window.removeEventListener('mouseup', stopDrag)
  window.removeEventListener('touchmove', doDrag)
  window.removeEventListener('touchend', stopDrag)
  if (priceUpdateTimer) {
    clearTimeout(priceUpdateTimer)
  }
})

// 点击外部关闭下拉框
onMounted(() => {
  document.addEventListener('click', (e) => {
    const target = e.target as HTMLElement
    if (!target.closest('.category-selector')) {
      showCategoryDropdown.value = false
    }
  })
})

// 监听搜索关键词变化
watch(
  () => searchForm.keyword,
  () => {
    currentPage.value = 1
    loadServices()
  }
)

// 服务列表
const serviceList = ref<Service[]>([])
// 分页
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
// 加载状态
const loading = ref(false)
// 错误信息
const error = ref('')

const hasActiveFilters = computed(() => Boolean(
  searchForm.keyword || searchForm.category || searchForm.priceRange || searchForm.sort
))

const resetFilters = () => {
  searchForm.keyword = ''
  searchForm.category = ''
  searchForm.priceRange = ''
  searchForm.sort = ''
  priceRangePercent.value = 100
  maxPrice.value = '500元'
  currentPage.value = 1
  loadServices()
}

// 加载服务列表
const loadServices = async () => {
  loading.value = true
  error.value = ''
  try {
    const params: any = {
      page: currentPage.value,
      size: pageSize.value
    }
    
    // 添加搜索条件
    if (searchForm.keyword) params.keyword = searchForm.keyword
    if (searchForm.category) params.category = searchForm.category
    if (searchForm.sort) params.sort = searchForm.sort
    if (searchForm.priceRange) params.priceRange = searchForm.priceRange
    
    const response = await serviceApi.getServices(params) as any
    
    // 处理不同的响应结构
    let services = []
    let totalCount = 0
    
    if (response.data) {
      if (response.data.data) {
        if (response.data.data.records) {
          // 后端返回的是带有records和total属性的对象
          services = response.data.data.records
          totalCount = response.data.data.total || 0
        } else if (response.data.data.data) {
          // 后端返回的是带有data和total属性的对象
          services = response.data.data.data
          totalCount = response.data.data.total || 0
        } else {
          // 后端返回的是直接的数组
          services = response.data.data
          totalCount = services.length
        }
      }
    }
    
    // 转换服务数据格式
    serviceList.value = Array.isArray(services) ? services.map((service: any) => ({
      id: service.id,
      title: service.title,
      price: service.price,
      rating: service.rating || 0,
      ratingCount: service.ratingCount || 0,
      merchantName: service.merchantName || '商家',
      sales: service.orderCount || 0,
      orders: service.orderCount || 0,
      image: service.coverImage || '/images/placeholder.svg',
      tags: service.tags ? service.tags.split(',') : [],
      avatar: service.merchantAvatar || service.merchantLogo || ''
    })) : []
    total.value = totalCount
  } catch (err) {
    error.value = '数据加载失败，请稍后重试'

  } finally {
    loading.value = false
  }
}

// 搜索
const handleSearch = () => {
  currentPage.value = 1
  loadServices()
}

// 服务点击
const handleServiceClick = (serviceId: Id) => {
  // 跳转到服务详情页
  router.push(`/user/service/${String(serviceId)}`)
}

// 分页
const handleSizeChange = (size: number) => {
  pageSize.value = size
  currentPage.value = 1
  loadServices()
}

const handleCurrentChange = (current: number) => {
  currentPage.value = current
  loadServices()
}

// 加载分类
const loadCategories = async () => {
  try {
    const categoryResponse = await categoryApi.getCategoryTree()
    
    // 保存原始的树形数据给级联选择器
    categoryOptions.value = categoryResponse.data || []
    
    // 同时也保存扁平化的一级分类数据
    categories.value = flattenCategories(categoryResponse.data || [])
  } catch (err) {

  }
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
  })
  return result
}

onMounted(async () => {
  // 先加载分类
  await loadCategories()
  
  // 从URL参数获取搜索条件
  const keyword = route.query.keyword as string
  const category = route.query.category as string
  if (keyword) searchForm.keyword = keyword
  if (category) searchForm.category = category
  
  // 加载服务列表
  loadServices()
})
</script>

<style scoped>
.services {
  padding: 0;
  min-height: 100vh;
  background: #EBE5DF;
}

.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
}

.page-title {
  font-size: 32px;
  font-weight: 700;
  margin-bottom: 40px;
  color: #4A4238;
  padding-top: 40px;
}

.filter-card {
  margin-bottom: 40px;
  background: #EBE5DF;
  border-radius: 32px;
  padding: 24px;
  box-shadow: 
    12px 12px 24px rgba(205, 199, 192, 0.6),
    -12px -12px 24px rgba(255, 255, 255, 0.9),
    6px 6px 12px rgba(180, 175, 170, 0.4);
}

.filter-row {
  display: flex;
  align-items: flex-end;
  gap: 24px;
  margin-bottom: 20px;
}

.filter-row:last-child {
  margin-bottom: 0;
  justify-content: space-between;
}

.search-box {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.search-icon {
  position: absolute;
  left: 16px;
  top: 50%;
  transform: translateY(-50%);
  display: flex;
  align-items: center;
  justify-content: center;
}

.search-input-wrapper {
  position: relative;
  display: flex;
  align-items: center;
}

.search-input {
  width: 100%;
  padding: 12px 16px 12px 48px;
  background: #EBE5DF;
  border: none;
  border-radius: 24px;
  font-size: 14px;
  color: #4A4238;
  box-shadow: 
    inset 3px 3px 6px rgba(205, 199, 192, 0.5),
    inset -3px -3px 6px rgba(255, 255, 255, 0.8);
  outline: none;
  transition: all 0.3s ease;
}

.search-input:focus {
  box-shadow: 
    inset 4px 4px 8px rgba(205, 199, 192, 0.6),
    inset -4px -4px 8px rgba(255, 255, 255, 0.9);
}

.search-input::placeholder {
  color: #857F79;
}

.category-selector {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 8px;
  position: relative;
}

.selector-label {
  font-size: 13px;
  color: #857F79;
  margin-bottom: 4px;
}

.custom-select {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 16px;
  background: #EBE5DF;
  border-radius: 24px;
  cursor: pointer;
  box-shadow: 
    3px 3px 6px rgba(205, 199, 192, 0.5),
    -3px -3px 6px rgba(255, 255, 255, 0.8);
  transition: all 0.3s ease;
}

.custom-select:hover {
  box-shadow: 
    4px 4px 8px rgba(205, 199, 192, 0.6),
    -4px -4px 8px rgba(255, 255, 255, 0.9);
}

.custom-select.active {
  box-shadow: 
    inset 3px 3px 6px rgba(205, 199, 192, 0.5),
    inset -3px -3px 6px rgba(255, 255, 255, 0.8);
  color: #D4A373;
}

.custom-select.active .selected-value {
  color: #D4A373;
}

.selected-value {
  font-size: 14px;
  color: #4A4238;
}

.dropdown-arrow {
  transition: transform 0.3s ease;
}

.dropdown-menu {
  position: absolute;
  top: 100%;
  left: 0;
  right: 0;
  margin-top: 8px;
  background: #EBE5DF;
  border-radius: 16px;
  box-shadow: 
    8px 8px 16px rgba(205, 199, 192, 0.6),
    -8px -8px 16px rgba(255, 255, 255, 0.9);
  z-index: 100;
  overflow: hidden;
}

.dropdown-item {
  padding: 12px 16px;
  font-size: 14px;
  color: #4A4238;
  cursor: pointer;
  transition: all 0.3s ease;
}

.dropdown-item:hover {
  background: rgba(212, 163, 115, 0.1);
}

.dropdown-item.active {
  color: #D4A373;
  font-weight: 500;
}

.price-range {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.price-display {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 13px;
  color: #857F79;
}

.price-track {
  flex: 1;
  height: 8px;
  background: #EBE5DF;
  border-radius: 4px;
  position: relative;
  box-shadow: 
    inset 2px 2px 4px rgba(205, 199, 192, 0.5),
    inset -2px -2px 4px rgba(255, 255, 255, 0.8);
  user-select: none;
  -webkit-user-select: none;
  touch-action: none;
  cursor: grab;
}

.price-fill {
  position: absolute;
  left: 0;
  top: 0;
  height: 100%;
  background: linear-gradient(90deg, #D4A373, #E29578);
  border-radius: 4px;
  transition: width 0.3s ease;
}

.price-slider {
  position: absolute;
  top: 50%;
  transform: translate(-50%, -50%);
  width: 20px;
  height: 20px;
  background: #EBE5DF;
  border-radius: 50%;
  box-shadow: 
    3px 3px 6px rgba(205, 199, 192, 0.6),
    -3px -3px 6px rgba(255, 255, 255, 0.9);
  cursor: grab;
  z-index: 10;
  user-select: none;
  -webkit-user-select: none;
  touch-action: none;
}

.price-track:active,
.price-slider:active {
  cursor: grabbing;
}

:global(body.price-dragging) {
  user-select: none;
  -webkit-user-select: none;
}

.sort-section {
  display: flex;
  align-items: center;
  gap: 12px;
}

.sort-label {
  font-size: 14px;
  color: #857F79;
}

.sort-buttons {
  display: flex;
  gap: 8px;
}

.sort-btn {
  padding: 8px 16px;
  background: #EBE5DF;
  border: none;
  border-radius: 20px;
  font-size: 13px;
  color: #857F79;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 
    3px 3px 6px rgba(205, 199, 192, 0.4),
    -3px -3px 6px rgba(255, 255, 255, 0.8);
}

.sort-btn:hover {
  box-shadow: 
    4px 4px 8px rgba(205, 199, 192, 0.5),
    -4px -4px 8px rgba(255, 255, 255, 0.9);
}

.sort-btn.active {
  color: #D4A373;
  box-shadow: 
    inset 2px 2px 4px rgba(205, 199, 192, 0.5),
    inset -2px -2px 4px rgba(255, 255, 255, 0.8);
  font-weight: 500;
}

.service-count {
  font-size: 14px;
  color: #857F79;
}

.count-number {
  color: #D4A373;
  font-weight: 600;
}

.service-list-state {
  min-height: 300px;
  margin-bottom: 40px;
  padding: 48px 24px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  text-align: center;
  border: 1px solid rgba(212, 163, 115, 0.14);
  border-radius: 28px;
  background: rgba(235, 229, 223, 0.58);
  box-shadow:
    inset 4px 4px 10px rgba(205, 199, 192, 0.38),
    inset -4px -4px 10px rgba(255, 255, 255, 0.74);
}

.empty-state-icon {
  width: 68px;
  height: 68px;
  margin-bottom: 18px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  color: #D4A373;
  background: #EBE5DF;
  box-shadow:
    6px 6px 12px rgba(205, 199, 192, 0.62),
    -6px -6px 12px rgba(255, 255, 255, 0.88);
}

.loading-icon .el-icon {
  animation: service-loading 1.2s linear infinite;
}

.error-state-icon {
  color: #C98A72;
}

.service-list-state h3 {
  margin: 0 0 8px;
  color: #4A4238;
  font-size: 19px;
  font-weight: 600;
}

.service-list-state p {
  margin: 0;
  color: #857F79;
  font-size: 14px;
}

.empty-state-action {
  margin-top: 22px;
  padding: 9px 18px;
  border: none;
  border-radius: 18px;
  color: #ffffff;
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

@keyframes service-loading {
  to {
    transform: rotate(360deg);
  }
}

.service-list {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(320px, 1fr));
  gap: 32px;
  margin-bottom: 40px;
}

.service-card {
  cursor: pointer;
  transition: all 0.3s ease;
  background: #EBE5DF;
  border-radius: 32px;
  box-shadow: 8px 8px 16px rgba(205, 199, 192, 0.6), -8px -8px 16px rgba(255, 255, 255, 0.9), 4px 4px 8px rgba(180, 175, 170, 0.4);
  overflow: hidden;
  position: relative;
}

.service-card:hover {
  transform: translateY(-8px);
  box-shadow: 12px 12px 24px rgba(205, 199, 192, 0.7), -12px -12px 24px rgba(255, 255, 255, 1), 6px 6px 12px rgba(180, 175, 170, 0.5);
}

.service-card:hover .service-title {
  color: #D4A373;
}

.service-card:hover .service-view-btn {
  color: #B8860B;
}

.service-image-wrapper {
  padding: 16px;
  padding-bottom: 0;
}

.service-image {
  width: 100%;
  height: 240px;
  border-radius: 24px;
  overflow: hidden;
  position: relative;
  box-shadow: 
    inset 2px 2px 4px rgba(0, 0, 0, 0.05),
    inset -2px -2px 4px rgba(255, 255, 255, 0.5);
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

.service-content {
  padding: 20px;
}

.service-category {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 12px;
  font-size: 14px;
  color: #D4A373;
}

.service-title {
  font-size: 20px;
  font-weight: 600;
  margin-bottom: 16px;
  color: #4A4238;
  transition: color 0.3s ease;
  line-height: 1.4;
}

.service-rating-row {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 12px;
}

.rating-count {
  font-size: 14px;
  color: #D4A373;
}

.service-stats {
  display: flex;
  gap: 16px;
  font-size: 13px;
  color: #857F79;
  margin-bottom: 20px;
}

.service-sales,
.service-orders {
  display: flex;
  align-items: center;
  gap: 4px;
}

.service-footer {
  display: flex;
  align-items: center;
  gap: 16px;
}

.service-merchant {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  color: #857F79;
}

.merchant-avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  object-fit: cover;
}

.service-view-btn {
  margin-left: auto;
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

.pagination {
  display: flex;
  justify-content: center;
  margin-top: 40px;
}

.pagination :deep(.el-pagination) {
  --el-pagination-bg-color: transparent;
  --el-pagination-button-bg-color: transparent;
  --el-pagination-hover-color: #D4A373;
  display: flex;
  align-items: center;
  gap: 12px;
}

.pagination :deep(.el-pagination .el-pagination__total) {
  color: #857F79;
  font-size: 13px;
}

.pagination :deep(.el-pagination .el-pagination__sizes) {
  margin: 0;
}

.pagination :deep(.el-pagination .el-select__wrapper) {
  background: #EBE5DF;
  border-radius: 20px;
  box-shadow:
    4px 4px 8px rgba(0, 0, 0, 0.08),
    -4px -4px 8px rgba(255, 255, 255, 0.8);
  border: none;
  padding: 6px 12px;
}

.pagination :deep(.el-pagination .el-pager) {
  background: #EBE5DF;
  border-radius: 24px;
  padding: 6px 12px;
  box-shadow:
    4px 4px 8px rgba(0, 0, 0, 0.08),
    -4px -4px 8px rgba(255, 255, 255, 0.8);
  display: flex;
  gap: 4px;
}

.pagination :deep(.el-pagination .btn-prev),
.pagination :deep(.el-pagination .btn-next) {
  background: transparent;
  border: none;
  color: #857F79;
  font-size: 14px;
  padding: 0 4px;
}

.pagination :deep(.el-pagination .number) {
  background: transparent;
  border-radius: 50%;
  min-width: 32px;
  height: 32px;
  line-height: 32px;
  color: #666;
  font-size: 14px;
  transition: all 0.2s ease;
}

.pagination :deep(.el-pagination .number:hover) {
  color: #D4A373;
}

.pagination :deep(.el-pagination .number.is-active) {
  background: #D4A373;
  color: #fff;
  box-shadow:
    2px 2px 4px rgba(212, 163, 115, 0.3),
    -2px -2px 4px rgba(255, 255, 255, 0.5);
}

.pagination :deep(.el-pagination .el-pagination__jump) {
  color: #857F79;
  font-size: 13px;
  margin: 0;
}

.pagination :deep(.el-pagination .el-pagination__jump .el-input__wrapper) {
  background: #EBE5DF;
  border-radius: 20px;
  box-shadow:
    4px 4px 8px rgba(0, 0, 0, 0.08),
    -4px -4px 8px rgba(255, 255, 255, 0.8);
  border: none;
  padding: 4px 12px;
}

.pagination :deep(.el-pagination .el-input__inner) {
  background: transparent;
  border: none;
  color: #666;
  font-size: 14px;
  width: 40px;
  text-align: center;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .page-title {
    font-size: 24px;
  }
  
  .service-list {
    grid-template-columns: 1fr;
  }
  
  .pagination {
    margin-top: 24px;
  }
}
</style>
