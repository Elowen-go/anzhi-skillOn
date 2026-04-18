<template>
  <div class="order-manage">
    <h1 class="page-title">订单管理</h1>
    
    <!-- 搜索和筛选 -->
    <el-card class="search-card">
      <el-form :model="searchForm" class="search-form">
        <div class="search-row">
          <el-form-item label="订单号" class="form-item">
            <el-input v-model="searchForm.orderNo" placeholder="请输入订单号" />
          </el-form-item>
          <el-form-item label="服务名称" class="form-item">
            <el-input v-model="searchForm.serviceName" placeholder="请输入服务名称" />
          </el-form-item>
        </div>
        <div class="search-row">
          <el-form-item label="用户" class="form-item">
            <el-input v-model="searchForm.username" placeholder="请输入用户名" />
          </el-form-item>
          <el-form-item label="状态" class="form-item">
            <el-select v-model="searchForm.status" placeholder="请选择状态">
              <el-option label="全部" value="" />
              <el-option label="待支付" value="0" />
              <el-option label="已支付" value="1" />
              <el-option label="待接单" value="2" />
              <el-option label="待服务" value="3" />
              <el-option label="服务中" value="4" />
              <el-option label="待验收" value="5" />
              <el-option label="已完成" value="6" />
              <el-option label="售后中" value="7" />
              <el-option label="已退款" value="8" />
              <el-option label="已取消" value="9" />
            </el-select>
          </el-form-item>
        </div>
        <div class="search-actions">
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="resetForm">重置</el-button>
        </div>
      </el-form>
    </el-card>
    
    <!-- 订单列表 -->
    <el-card class="list-card">
      <template #header>
        <div class="card-header">
          <span>订单列表</span>
        </div>
      </template>
      
      <el-table :data="paginatedOrderList" stripe style="width: 100%" v-loading="loading">
        <el-table-column type="index" label="序号" width="80"></el-table-column>
        <el-table-column prop="orderNo" label="订单号" width="180"></el-table-column>
        <el-table-column prop="serviceName" label="服务名称" width="200" show-overflow-tooltip></el-table-column>
        <el-table-column prop="userName" label="用户" width="120"></el-table-column>
        <el-table-column prop="price" label="金额" width="100" align="right">
          <template #default="scope">
            ¥{{ scope.row.price?.toFixed(2) }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180"></el-table-column>
        <el-table-column label="操作" width="160">
          <template #default="scope">
            <div class="action-buttons">
              <el-button type="primary" size="small" @click="handleView(scope.row)">
                查看
              </el-button>
              <el-button type="info" size="small" @click="handleRefund(scope.row)" :disabled="scope.row.status !== 6 && scope.row.status !== 1 && scope.row.status !== 2 && scope.row.status !== 3 && scope.row.status !== 4 && scope.row.status !== 5">
                退款
              </el-button>
            </div>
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

    <!-- 查看订单详情对话框 -->
    <el-dialog
      v-model="detailDialogVisible"
      title="订单详情"
      width="600px"
    >
      <el-descriptions :column="2" border v-if="currentOrder">
        <el-descriptions-item label="订单号">{{ currentOrder.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="订单状态">
          <el-tag :type="getStatusType(currentOrder.status)">
            {{ getStatusText(currentOrder.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="服务名称">{{ currentOrder.serviceName }}</el-descriptions-item>
        <el-descriptions-item label="订单金额">¥{{ currentOrder.price?.toFixed(2) }}</el-descriptions-item>
        <el-descriptions-item label="用户姓名">{{ currentOrder.userName }}</el-descriptions-item>
        <el-descriptions-item label="联系人">{{ currentOrder.contactName }}</el-descriptions-item>
        <el-descriptions-item label="联系电话">{{ currentOrder.contactPhone }}</el-descriptions-item>
        <el-descriptions-item label="服务地址">{{ currentOrder.serviceAddress }}</el-descriptions-item>
        <el-descriptions-item label="服务时间">{{ currentOrder.serviceTime }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ currentOrder.createTime }}</el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">{{ currentOrder.remark || '无' }}</el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="detailDialogVisible = false">关闭</el-button>
          <el-button type="info" @click="handleRefund(currentOrder)" v-if="currentOrder && currentOrder.status !== 8 && currentOrder.status !== 9 && currentOrder.status !== 0">
            退款
          </el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { orderApi } from '../../api/order'

const loading = ref(false)

// 搜索表单
const searchForm = reactive({
  orderNo: '',
  serviceName: '',
  username: '',
  status: ''
})

// 订单列表
const orderList = ref<any[]>([])

// 所有订单数据（用于本地搜索筛选）
const allOrders = ref<any[]>([])

// 当前查看的订单
const currentOrder = ref<any>(null)
const detailDialogVisible = ref(false)

// 分页
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 加载订单列表
const loadOrders = async () => {
  loading.value = true
  try {
    const params: any = {
      page: currentPage.value,
      size: pageSize.value
    }
    
    if (searchForm.status !== '') {
      params.status = parseInt(searchForm.status)
    }
    
    const response: any = await orderApi.getAllOrders(params)
    const orders = response.data?.data || response.data || []
    
    allOrders.value = orders
    
    // 本地筛选
    let filteredOrders = [...orders]
    
    if (searchForm.orderNo) {
      filteredOrders = filteredOrders.filter(order => 
        order.orderNo?.toLowerCase().includes(searchForm.orderNo.toLowerCase())
      )
    }
    
    if (searchForm.serviceName) {
      filteredOrders = filteredOrders.filter(order => 
        order.serviceName?.toLowerCase().includes(searchForm.serviceName.toLowerCase())
      )
    }
    
    if (searchForm.username) {
      filteredOrders = filteredOrders.filter(order => 
        order.userName?.toLowerCase().includes(searchForm.username.toLowerCase())
      )
    }
    
    orderList.value = filteredOrders
    total.value = filteredOrders.length || (response.data?.total || 0)
  } catch (error) {
    console.error('加载订单失败:', error)
    ElMessage.error('加载订单失败')
  } finally {
    loading.value = false
  }
}

// 分页后的订单列表
const paginatedOrderList = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  const end = start + pageSize.value
  return orderList.value.slice(start, end)
})

// 获取订单状态文本
const getStatusText = (status: number) => {
  const statusMap: Record<number, string> = {
    0: '待支付',
    1: '已支付',
    2: '待接单',
    3: '待服务',
    4: '服务中',
    5: '待验收',
    6: '已完成',
    7: '售后中',
    8: '已退款',
    9: '已取消'
  }
  return statusMap[status] || '未知'
}

// 获取订单状态类型
const getStatusType = (status: number) => {
  const typeMap: Record<number, string> = {
    0: 'info',
    1: 'primary',
    2: 'warning',
    3: 'warning',
    4: 'success',
    5: 'success',
    6: 'success',
    7: 'danger',
    8: 'danger',
    9: 'info'
  }
  return typeMap[status] || 'info'
}

// 搜索
const handleSearch = () => {
  loadOrders()
}

// 重置
const resetForm = () => {
  searchForm.orderNo = ''
  searchForm.serviceName = ''
  searchForm.username = ''
  searchForm.status = ''
  currentPage.value = 1
  loadOrders()
}

// 查看
const handleView = async (row: any) => {
  try {
    const response: any = await orderApi.getOrderDetail(row.id)
    currentOrder.value = response.data || response
    detailDialogVisible.value = true
  } catch (error) {
    console.error('获取订单详情失败:', error)
    currentOrder.value = row
    detailDialogVisible.value = true
  }
}

// 退款
const handleRefund = (row: any) => {
  ElMessageBox.confirm('确定要退款这个订单吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      // 更新订单状态为已退款
      await orderApi.updateOrderStatus(row.id, 8)
      ElMessage.success('退款成功')
      detailDialogVisible.value = false
      loadOrders()
    } catch (error) {
      ElMessage.error('退款失败')
    }
  }).catch(() => {
    // 取消退款
  })
}

// 分页
const handleSizeChange = (size: number) => {
  pageSize.value = size
  loadOrders()
}

const handleCurrentChange = (current: number) => {
  currentPage.value = current
  loadOrders()
}

onMounted(() => {
  loadOrders()
})
</script>

<style scoped>
.order-manage {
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

.search-form {
  width: 100%;
}

.search-row {
  display: flex;
  align-items: center;
  gap: 24px;
  margin-bottom: 16px;
}

.search-row:last-of-type {
  margin-bottom: 0;
}

.form-item {
  flex: 1;
  min-width: 200px;
  margin-bottom: 0;
}

.search-actions {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-top: 16px;
}

.action-buttons {
  display: flex;
  gap: 8px;
  align-items: center;
  white-space: nowrap;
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
  
  .search-row {
    flex-direction: column;
    gap: 12px;
  }
  
  .form-item {
    width: 100%;
  }
  
  .pagination {
    margin-top: 16px;
  }
}
</style>