<template>
  <div class="service-manage">
    <h1 class="page-title">服务管理</h1>
    
    <!-- 搜索和筛选 -->
    <el-card class="search-card">
      <el-form :model="searchForm" layout="inline">
        <el-form-item label="服务名称">
          <el-input v-model="searchForm.title" placeholder="请输入服务名称" />
        </el-form-item>
        <el-form-item label="商家">
          <el-input v-model="searchForm.merchantName" placeholder="请输入商家名称" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态">
            <el-option label="全部" value="" />
            <el-option label="上架" value="1" />
            <el-option label="下架" value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="resetForm">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>
    
    <!-- 服务列表 -->
    <el-card class="list-card">
      <template #header>
        <div class="card-header">
          <span>服务列表</span>
          <el-button type="primary" @click="handleAdd">新增服务</el-button>
        </div>
      </template>
      
      <el-table :data="serviceList" stripe style="width: 100%">
        <el-table-column type="index" label="序号" width="80"></el-table-column>
        <el-table-column prop="id" label="服务ID" width="100"></el-table-column>
        <el-table-column prop="title" label="服务名称" width="200"></el-table-column>
        <el-table-column prop="merchantName" label="商家" width="150"></el-table-column>
        <el-table-column prop="price" label="价格" width="100" align="right">
          <template #default="scope">
            ¥{{ scope.row.price.toFixed(2) }}
          </template>
        </el-table-column>
        <el-table-column prop="orderCount" label="订单数" width="100" align="center"></el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-switch
              v-model="scope.row.status"
              active-text="上架"
              inactive-text="下架"
              @change="handleStatusChange(scope.row)"
            />
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180"></el-table-column>
        <el-table-column label="操作" width="200">
          <template #default="scope">
            <el-button type="primary" size="small" @click="handleEdit(scope.row)">
              编辑
            </el-button>
            <el-button type="danger" size="small" @click="handleDelete(scope.row.id)">
              删除
            </el-button>
            <el-button type="info" size="small" @click="handleView(scope.row)">
              查看
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      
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
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { serviceApi } from '../../api/service'


// 搜索表单
const searchForm = reactive({
  title: '',
  merchantName: '',
  status: ''
})

// 服务列表
const serviceList = ref<any[]>([])
// 加载状态
const loading = ref(false)
// 错误信息
const error = ref('')

// 分页
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 商家名称映射
const merchantNames = ref<Map<number, string>>(new Map())

// 加载商家名称
const loadMerchantNames = async () => {
  try {
    // 这里需要一个获取所有商家的API
    // 暂时使用模拟数据
    merchantNames.value.set(1, '编程学院')
    merchantNames.value.set(2, '设计工作室')
    merchantNames.value.set(3, '语言培训中心')
  } catch (err) {
    console.error('加载商家名称失败:', err)
  }
}

// 加载服务列表
const loadServices = async () => {
  loading.value = true
  try {
    const response = await serviceApi.getAllServices() as any
    const services = response.data || response || []
    
    // 转换服务数据，添加商家名称
    serviceList.value = services.map((service: any) => ({
      ...service,
      merchantName: merchantNames.value.get(service.merchantId) || '未知商家',
      createTime: service.createTime || service.createdAt
    }))
    
    total.value = serviceList.value.length
  } catch (err) {
    error.value = '数据加载失败，请稍后重试'
    console.error('数据加载失败:', err)
  } finally {
    loading.value = false
  }
}

// 搜索
const handleSearch = () => {
  console.log('搜索:', searchForm)
  // 这里可以根据搜索条件过滤服务
  // 暂时重新加载所有服务
  loadServices()
}

// 重置
const resetForm = () => {
  searchForm.title = ''
  searchForm.merchantName = ''
  searchForm.status = ''
  loadServices()
}

// 新增
const handleAdd = () => {
  console.log('新增服务')
  // 跳转到新增服务页面
}

// 编辑
const handleEdit = (row: any) => {
  console.log('编辑服务:', row)
  // 跳转到编辑服务页面
}

// 删除
const handleDelete = async (id: number) => {
  ElMessageBox.confirm('确定要删除这个服务吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await serviceApi.deleteService(id)
      ElMessage.success('删除成功')
      loadServices()
    } catch (err) {
      ElMessage.error('删除失败，请稍后重试')
      console.error('删除服务失败:', err)
    }
  }).catch(() => {
    // 取消删除
  })
}

// 查看
const handleView = (row: any) => {
  console.log('查看服务:', row)
  // 跳转到服务详情页
}

// 状态变更
const handleStatusChange = async (row: any) => {
  try {
    await serviceApi.updateServiceStatus(row.id, row.status)
    ElMessage.success(row.status ? '上架成功' : '下架成功')
  } catch (err) {
    ElMessage.error('操作失败，请稍后重试')
    console.error('切换服务状态失败:', err)
    // 恢复原来的状态
    row.status = !row.status
  }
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

onMounted(async () => {
  await loadMerchantNames()
  loadServices()
  console.log('ServiceManage loaded')
})
</script>

<style scoped>
.service-manage {
  padding: 0;
}

.page-title {
  font-size: 24px;
  font-weight: bold;
  margin-bottom: 24px;
  color: #303133;
}

.search-card {
  margin-bottom: 24px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.pagination {
  margin-top: 24px;
  display: flex;
  justify-content: flex-end;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .page-title {
    font-size: 20px;
  }
  
  .search-card {
    margin-bottom: 16px;
  }
  
  .pagination {
    margin-top: 16px;
  }
}
</style>