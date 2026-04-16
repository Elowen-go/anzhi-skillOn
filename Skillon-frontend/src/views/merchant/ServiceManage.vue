<template>
  <div class="service-manage">
    <el-card class="filter-card">
      <div class="filter-header">
        <h2>服务管理</h2>
        <div class="header-actions">
          <div class="batch-actions" v-if="selectedServices.length > 0">
            <el-button type="success" size="small" @click="batchPublish" :disabled="selectedServices.length === 0">
              批量上架
            </el-button>
            <el-button type="warning" size="small" @click="batchUnpublish" :disabled="selectedServices.length === 0">
              批量下架
            </el-button>
            <el-button type="danger" size="small" @click="batchDelete" :disabled="selectedServices.length === 0">
              批量删除
            </el-button>
          </div>
          <el-button type="primary" @click="addService">
            <el-icon><Plus /></el-icon>
            添加服务
          </el-button>
        </div>
      </div>
      <div class="filter-content">
        <el-input
          v-model="searchQuery"
          placeholder="搜索服务名称"
          prefix-icon="Search"
          class="search-input"
        />
        <el-select
          v-model="serviceStatus"
          placeholder="服务状态"
          class="status-select"
        >
          <el-option label="全部" value="all" />
          <el-option label="待审核" value="pending" />
          <el-option label="上架" value="active" />
          <el-option label="下架" value="inactive" />
        </el-select>
        <el-button type="primary" @click="searchServices">
          <el-icon><Search /></el-icon>
          搜索
        </el-button>
      </div>
    </el-card>

    <el-card class="service-list-card">
      <el-table :data="filteredServices" stripe @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="50" />
        <el-table-column type="index" label="序号" width="60" />
        <el-table-column prop="id" label="服务ID" width="100" />
        <el-table-column prop="title" label="服务名称" width="180" />
        <el-table-column prop="price" label="价格" width="100">
          <template #default="scope">
            ¥{{ scope.row.price.toFixed(2) }}
          </template>
        </el-table-column>
        <el-table-column prop="category" label="分类" width="120" />
        <el-table-column prop="stock" label="库存" width="100">
          <template #default="scope">
            <div v-if="!scope.row.isLimited">
              无限
            </div>
            <div v-else>
              <el-input-number 
                v-model="scope.row.stock" 
                :min="0" 
                size="small"
                @change="updateStock(scope.row.id, scope.row.stock)"
              />
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.status === 'active' ? 'success' : scope.row.status === 'pending' ? 'info' : 'warning'">
              {{ scope.row.status === 'active' ? '上架' : scope.row.status === 'pending' ? '待审核' : '下架' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" width="180" />
        <el-table-column prop="sales" label="销量" width="80" />
        <el-table-column label="操作" width="280">
          <template #default="scope">
            <el-button type="info" size="small" @click="viewService(scope.row.id)">
              查看
            </el-button>
            <el-button type="primary" size="small" @click="editService(scope.row.id)">
              编辑
            </el-button>
            <el-button
              v-if="scope.row.status !== 'pending'"
              :type="scope.row.status === 'active' ? 'warning' : 'success'"
              size="small"
              @click="toggleStatus(scope.row.id, scope.row.status)"
            >
              {{ scope.row.status === 'active' ? '下架' : '上架' }}
            </el-button>
            <el-button type="danger" size="small" @click="deleteService(scope.row.id)">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-container">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          :total="totalServices"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <!-- 服务表单对话框 -->
    <ServiceForm
      v-model:visible="serviceFormVisible"
      :is-edit="isEditMode"
      :service-id="currentServiceId"
      :current-service-id="currentServiceId"
      @refresh="loadServices"
    />
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { Plus, Search } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { serviceApi } from '../../api/service'
import { merchantApi } from '../../api/merchant'
import { categoryApi } from '../../api/category'
import ServiceForm from '../../components/ServiceForm.vue'

// 搜索和筛选
const searchQuery = ref('')
const serviceStatus = ref('all')

// 分页
const currentPage = ref(1)
const pageSize = ref(10)
const totalServices = ref(50)

// 服务数据
const services = ref<Service[]>([])
// 分类数据
const categories = ref<Map<number, string>>(new Map())
// 加载状态
const loading = ref(false)
// 错误信息
const error = ref('')
// 服务表单对话框可见性
const serviceFormVisible = ref(false)
// 是否为编辑模式
const isEditMode = ref(false)
// 当前编辑的服务ID
const currentServiceId = ref(0)
// 选中的服务列表
const selectedServices = ref<Service[]>([])

// 服务类型定义
interface Service {
  id: number
  title: string
  price: number
  category: string
  status: string
  stock: number
  isLimited: boolean
  createdAt: string
  sales: number
}

// 筛选后的服务列表
const filteredServices = computed(() => {
  let result = [...services.value]
  
  // 搜索筛选
  if (searchQuery.value) {
    const query = searchQuery.value.toLowerCase()
    result = result.filter(service => 
      service.title.toLowerCase().includes(query)
    )
  }
  
  // 状态筛选
  if (serviceStatus.value !== 'all') {
    result = result.filter(service => service.status === serviceStatus.value)
  }
  
  // 分页
  const start = (currentPage.value - 1) * pageSize.value
  const end = start + pageSize.value
  return result.slice(start, end)
})

// 加载分类信息
const loadCategories = async () => {
  try {
    const response = await categoryApi.getAllCategories() as any
    const categoryList = response.data?.data || response.data || response || []
    console.log('获取到的分类列表:', categoryList)
    const categoryMap = new Map<number, string>()
    if (Array.isArray(categoryList)) {
      categoryList.forEach((category: any) => {
        categoryMap.set(category.id, category.name)
      })
    }
    categories.value = categoryMap
  } catch (err) {
    console.error('加载分类失败:', err)
  }
}

// 加载服务列表
const loadServices = async () => {
  loading.value = true
  try {
    // 从localStorage获取用户ID
    const userId = localStorage.getItem('userId')
    if (!userId) {
      ElMessage.error('请先登录')
      return
    }
    
    // 获取商家信息
    const merchantResponse = await merchantApi.getMerchantByUserId(parseInt(userId)) as any
    // 正确解析响应结构：response.data.data
    const merchant = merchantResponse.data?.data || merchantResponse.data || merchantResponse
    console.log('获取到的商家信息:', merchant)
    if (!merchant || !merchant.id) {
      ElMessage.error('您还不是商家，请先申请成为商家')
      return
    }
    
    const params: any = {}
    
    // 添加搜索条件
    if (searchQuery.value) params.keyword = searchQuery.value
    if (serviceStatus.value !== 'all') params.status = serviceStatus.value
    
    const response = await serviceApi.getAllServicesByMerchantId(merchant.id, params) as any
    const serviceList = response.data?.data || response.data || response || []
    console.log('获取到的服务列表:', serviceList)
    // 转换状态为前端期望的格式
    services.value = serviceList.map((service: any) => ({
      ...service,
      category: categories.value.get(service.categoryId) || '未知分类',
      status: service.status === 1 ? 'active' : service.status === 0 ? 'pending' : 'inactive',
      stock: service.stock || 0,
      isLimited: service.isLimited || false,
      createdAt: service.createTime || service.createdAt,
      sales: service.orderCount || service.sales || 0
    }))
    totalServices.value = services.value.length
  } catch (err) {
    error.value = '数据加载失败，请稍后重试'
    console.error('数据加载失败:', err)
  } finally {
    loading.value = false
  }
}

// 搜索服务
const searchServices = () => {
  currentPage.value = 1
  loadServices()
}

// 添加服务
const addService = () => {
  isEditMode.value = false
  currentServiceId.value = 0
  serviceFormVisible.value = true
}

// 查看服务
const viewService = (id: number) => {
  isEditMode.value = false
  currentServiceId.value = id
  serviceFormVisible.value = true
}

// 编辑服务
const editService = (id: number) => {
  isEditMode.value = true
  currentServiceId.value = id
  serviceFormVisible.value = true
}

// 切换服务状态
const toggleStatus = async (id: number, status: string) => {
  try {
    await serviceApi.updateServiceStatus(id, status === 'active' ? 'inactive' : 'active')
    ElMessage.success(`服务已${status === 'active' ? '下架' : '上架'}`)
    loadServices()
  } catch (err) {
    ElMessage.error('操作失败，请稍后重试')
    console.error('切换服务状态失败:', err)
  }
}

// 更新服务库存
const updateStock = async (id: number, stock: number) => {
  try {
    await serviceApi.updateServiceStock(id, stock)
    ElMessage.success('库存已更新')
  } catch (err) {
    ElMessage.error('更新库存失败，请稍后重试')
    console.error('更新服务库存失败:', err)
    // 重新加载服务列表，恢复原始库存值
    loadServices()
  }
}

// 删除服务
const deleteService = async (id: number) => {
  ElMessageBox.confirm('确定要删除这个服务吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await serviceApi.deleteService(id)
      ElMessage.success('服务已删除')
      loadServices()
    } catch (err) {
      ElMessage.error('删除失败，请稍后重试')
      console.error('删除服务失败:', err)
    }
  }).catch(() => {
    // 取消删除
  })
}

// 批量上架服务
const batchPublish = async () => {
  if (selectedServices.value.length === 0) {
    ElMessage.warning('请选择要上架的服务')
    return
  }
  
  try {
    const serviceIds = selectedServices.value.map(service => service.id)
    await serviceApi.batchUpdateStatus(serviceIds, 1)
    ElMessage.success('批量上架成功')
    loadServices()
    selectedServices.value = []
  } catch (err) {
    ElMessage.error('批量上架失败，请稍后重试')
    console.error('批量上架服务失败:', err)
  }
}

// 批量下架服务
const batchUnpublish = async () => {
  if (selectedServices.value.length === 0) {
    ElMessage.warning('请选择要下架的服务')
    return
  }
  
  try {
    const serviceIds = selectedServices.value.map(service => service.id)
    await serviceApi.batchUpdateStatus(serviceIds, 2)
    ElMessage.success('批量下架成功')
    loadServices()
    selectedServices.value = []
  } catch (err) {
    ElMessage.error('批量下架失败，请稍后重试')
    console.error('批量下架服务失败:', err)
  }
}

// 批量删除服务
const batchDelete = async () => {
  if (selectedServices.value.length === 0) {
    ElMessage.warning('请选择要删除的服务')
    return
  }
  
  ElMessageBox.confirm(`确定要删除选中的 ${selectedServices.value.length} 个服务吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const serviceIds = selectedServices.value.map(service => service.id)
      await serviceApi.batchDelete(serviceIds)
      ElMessage.success('批量删除成功')
      loadServices()
      selectedServices.value = []
    } catch (err) {
      ElMessage.error('批量删除失败，请稍后重试')
      console.error('批量删除服务失败:', err)
    }
  }).catch(() => {
    // 取消删除
  })
}

// 处理选择变化
const handleSelectionChange = (val: Service[]) => {
  selectedServices.value = val
}

// 分页处理
const handleSizeChange = (size: number) => {
  pageSize.value = size
  currentPage.value = 1
  loadServices()
}

const handleCurrentChange = (current: number) => {
  currentPage.value = current
  loadServices()
}

onMounted(async () => {
  await loadCategories()
  loadServices()
  console.log('Service Manage loaded')
})
</script>

<style scoped>
.service-manage {
  padding: 0;
}

.filter-card {
  margin-bottom: 24px;
}

.filter-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.filter-header h2 {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  color: #303133;
}

.filter-content {
  display: flex;
  gap: 16px;
  align-items: center;
}

.search-input {
  width: 300px;
}

.status-select {
  width: 150px;
}

.service-list-card {
  margin-bottom: 24px;
}

.pagination-container {
  display: flex;
  justify-content: center;
  margin-top: 24px;
}

@media (max-width: 768px) {
  .filter-content {
    flex-direction: column;
    align-items: stretch;
  }
  
  .search-input,
  .status-select {
    width: 100%;
  }
}
</style>