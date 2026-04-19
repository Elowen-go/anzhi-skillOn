<template>
  <div class="services">
    <h1 class="page-title">服务列表</h1>
    
    <!-- 搜索和筛选 -->
    <el-card class="filter-card">
      <el-form :model="searchForm" layout="inline">
        <el-form-item label="关键词">
          <el-input v-model="searchForm.keyword" placeholder="搜索服务" />
        </el-form-item>
        <el-form-item label="分类">
          <el-cascader 
            v-model="searchForm.category" 
            :options="categoryOptions" 
            :props="cascaderProps" 
            placeholder="选择分类" 
            clearable
            style="width: 200px;" 
          />
        </el-form-item>
        <el-form-item label="价格范围">
          <el-select v-model="searchForm.priceRange" placeholder="选择价格范围" style="width: 120px;">
            <el-option label="全部" value="" />
            <el-option label="0-100" value="0-100" />
            <el-option label="100-200" value="100-200" />
            <el-option label="200-500" value="200-500" />
            <el-option label="500以上" value="500+" />
          </el-select>
        </el-form-item>
        <el-form-item label="排序">
          <el-select v-model="searchForm.sort" placeholder="选择排序" style="width: 150px;">
            <el-option label="默认" value="" />
            <el-option label="价格从低到高" value="price-asc" />
            <el-option label="价格从高到低" value="price-desc" />
            <el-option label="销量从高到低" value="sales-desc" />
            <el-option label="评分从高到低" value="rating-desc" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="resetForm">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>
    
    <!-- 服务列表 -->
    <div class="service-list">
      <el-card class="service-card" v-for="service in serviceList" :key="service.id" @click="handleServiceClick(service.id)">
        <div class="service-image">
          <el-image :src="service.image" fit="cover" />
        </div>
        <div class="service-content">
          <h3 class="service-title">{{ service.title }}</h3>
          <div class="service-info">
            <span class="service-price">¥{{ service.price.toFixed(2) }}</span>
            <div class="service-rating">
              <el-rate v-model="service.rating" disabled :max="5" show-score />
              <span class="rating-count">({{ service.ratingCount }})</span>
            </div>
          </div>
          <div class="service-merchant">{{ service.merchantName }}</div>
          <div class="service-stats">
            <span class="service-sales">销量: {{ service.sales }}</span>
            <span class="service-orders">订单: {{ service.orders }}</span>
          </div>
          <div class="service-tags">
            <el-tag size="small" v-for="tag in service.tags" :key="tag">{{ tag }}</el-tag>
          </div>
        </div>
      </el-card>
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
</template>

<script setup lang="ts">
import { ref, onMounted, reactive } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { serviceApi } from '../../api/service'
import { categoryApi, type Category } from '../../api/category'

// 服务类型定义
interface Service {
  id: number
  title: string
  price: number
  rating: number
  ratingCount: number
  merchantName: string
  sales: number
  orders: number
  image: string
  tags: string[]
}

const router = useRouter()
const route = useRoute()

// 分类数据
const categories = ref<Category[]>([])

// 级联选择器配置
const categoryOptions = ref<any[]>([])
const cascaderProps = {
  value: 'id',
  label: 'name',
  children: 'children',
  emitPath: false, // 只返回最后选中的值
  checkStrictly: true // 可以选择任意一级
}

// 搜索表单
const searchForm = reactive({
  keyword: '',
  category: '',
  priceRange: '',
  sort: ''
})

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

// 加载服务列表
const loadServices = async () => {
  loading.value = true
  try {
    const params: any = {
      page: currentPage.value,
      size: pageSize.value
    }
    
    // 添加搜索条件
    if (searchForm.keyword) params.keyword = searchForm.keyword
    if (searchForm.category) params.category = searchForm.category
    if (searchForm.sort) params.sort = searchForm.sort
    
    const response = await serviceApi.getServices(params) as any
    console.log('服务列表响应:', response)
    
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
      image: service.coverImage || 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=service%20cover&image_size=landscape_16_9',
      tags: service.tags ? service.tags.split(',') : []
    })) : []
    total.value = totalCount
  } catch (err) {
    error.value = '数据加载失败，请稍后重试'
    console.error('数据加载失败:', err)
  } finally {
    loading.value = false
  }
}

// 搜索
const handleSearch = () => {
  currentPage.value = 1
  loadServices()
}

// 重置
const resetForm = () => {
  searchForm.keyword = ''
  searchForm.category = ''
  searchForm.priceRange = ''
  searchForm.sort = ''
  currentPage.value = 1
  loadServices()
}

// 服务点击
const handleServiceClick = (serviceId: number) => {
  console.log('服务点击:', serviceId)
  // 跳转到服务详情页
  router.push(`/user/service/${serviceId}`)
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
    console.log('分类响应:', categoryResponse)
    
    // 保存原始的树形数据给级联选择器
    categoryOptions.value = categoryResponse.data || []
    console.log('树形分类数据:', categoryOptions.value)
    
    // 同时也保存扁平化的一级分类数据
    categories.value = flattenCategories(categoryResponse.data || [])
    console.log('处理后的分类:', categories.value)
  } catch (err) {
    console.error('加载分类失败:', err)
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
  console.log('Services loaded')
})
</script>

<style scoped>
.services {
  padding: 0;
}

.page-title {
  font-size: 24px;
  font-weight: bold;
  margin-bottom: 24px;
  color: #303133;
}

.filter-card {
  margin-bottom: 24px;
}

/* 确保表单在不同屏幕尺寸下正确显示 */
.el-form {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
  align-items: flex-end;
}

.el-form-item {
  margin-bottom: 12px;
}

/* 响应式调整 */
@media (max-width: 768px) {
  .el-form {
    flex-direction: column;
    align-items: stretch;
  }
  
  .el-form-item {
    width: 100%;
  }
  
  .el-form-item .el-input,
  .el-form-item .el-select {
    width: 100%;
  }
}

.service-list {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
  gap: 24px;
  margin-bottom: 24px;
}

.service-card {
  cursor: pointer;
  transition: all 0.3s;
  border-radius: 8px;
  overflow: hidden;
}

.service-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 10px 20px rgba(0, 0, 0, 0.1);
}

.service-image {
  height: 180px;
  overflow: hidden;
}

.service-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.service-content {
  padding: 16px;
}

.service-title {
  font-size: 18px;
  font-weight: 500;
  margin-bottom: 12px;
  color: #303133;
}

.service-info {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.service-price {
  font-size: 20px;
  font-weight: bold;
  color: #F56C6C;
}

.service-rating {
  display: flex;
  align-items: center;
}

.service-merchant {
  font-size: 14px;
  color: #909399;
  margin-bottom: 8px;
}

.service-stats {
  display: flex;
  gap: 16px;
  font-size: 12px;
  color: #909399;
  margin-bottom: 12px;
}

.service-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.pagination {
  display: flex;
  justify-content: flex-end;
  margin-top: 24px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .page-title {
    font-size: 20px;
  }
  
  .service-list {
    grid-template-columns: 1fr;
  }
  
  .pagination {
    margin-top: 16px;
  }
}
</style>