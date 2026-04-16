<template>
  <div class="order-manage">
    <el-card class="filter-card">
      <div class="filter-header">
        <h2>订单管理</h2>
      </div>
      <div class="filter-content">
        <el-input
          v-model="orderId"
          placeholder="订单编号"
          prefix-icon="Search"
          class="order-id-input"
        />
        <el-input
          v-model="customerName"
          placeholder="客户名称"
          prefix-icon="User"
          class="customer-input"
        />
        <el-select
          v-model="orderStatus"
          placeholder="订单状态"
          class="status-select"
        >
          <el-option label="全部" value="all" />
          <el-option label="待支付" value="pending" />
          <el-option label="已支付" value="paid" />
          <el-option label="已完成" value="completed" />
          <el-option label="已取消" value="cancelled" />
        </el-select>
        <el-date-picker
          v-model="dateRange"
          type="daterange"
          range-separator="至"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          class="date-select"
        />
        <el-button type="primary" @click="searchOrders">
          <el-icon><Search /></el-icon>
          搜索
        </el-button>
      </div>
    </el-card>

    <el-card class="order-list-card">
      <el-table :data="filteredOrders" stripe>
        <el-table-column type="index" label="序号" width="60" />
        <el-table-column prop="id" label="订单编号" width="180" />
        <el-table-column prop="serviceName" label="服务名称" min-width="200" />
        <el-table-column prop="customerName" label="客户名称" width="120" />
        <el-table-column prop="price" label="订单金额" width="100">
          <template #default="scope">
            ¥{{ scope.row.price.toFixed(2) }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="订单状态" width="100">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="下单时间" width="180" />
        <el-table-column prop="paidAt" label="支付时间" width="180" />
        <el-table-column label="操作" width="200">
          <template #default="scope">
            <el-button type="primary" size="small" @click="viewOrderDetail(scope.row.id)">
              查看
            </el-button>
            <el-button
              v-if="scope.row.status === 'paid'"
              type="success"
              size="small"
              @click="completeOrder(scope.row.id)"
            >
              完成
            </el-button>
            <el-button
              v-if="scope.row.status === 'pending'"
              type="danger"
              size="small"
              @click="cancelOrder(scope.row.id)"
            >
              取消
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
          :total="totalOrders"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { Search } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { orderApi } from '../../api/order'
import { merchantApi } from '../../api/merchant'

// 搜索和筛选
const orderId = ref('')
const customerName = ref('')
const orderStatus = ref('all')
const dateRange = ref<[Date, Date] | null>(null)

// 分页
const currentPage = ref(1)
const pageSize = ref(10)
const totalOrders = ref(50)

// 订单数据
const orders = ref<Order[]>([])
// 加载状态
const loading = ref(false)
// 错误信息
const error = ref('')

// 订单类型定义
interface Order {
  id: string
  serviceName: string
  customerName: string
  price: number
  status: string
  createdAt: string
  paidAt: string | null
}

// 筛选后的订单列表
const filteredOrders = computed(() => {
  let result = [...orders.value]
  
  // 订单编号筛选
  if (orderId.value) {
    result = result.filter(order => order.id.includes(orderId.value))
  }
  
  // 客户名称筛选
  if (customerName.value) {
    result = result.filter(order => order.customerName.includes(customerName.value))
  }
  
  // 状态筛选
  if (orderStatus.value !== 'all') {
    result = result.filter(order => order.status === orderStatus.value)
  }
  
  // 日期筛选
  if (dateRange.value) {
    const startDate = dateRange.value[0]
    const endDate = dateRange.value[1]
    result = result.filter(order => {
      const orderDate = new Date(order.createdAt)
      return orderDate >= startDate && orderDate <= endDate
    })
  }
  
  // 分页
  const start = (currentPage.value - 1) * pageSize.value
  const end = start + pageSize.value
  return result.slice(start, end)
})

// 获取状态类型
const getStatusType = (status: string) => {
  switch (status) {
    case 'pending': return 'warning'
    case 'paid': return 'primary'
    case 'completed': return 'success'
    case 'cancelled': return 'danger'
    default: return 'info'
  }
}

// 获取状态文本
const getStatusText = (status: string) => {
  switch (status) {
    case 'pending': return '待支付'
    case 'paid': return '已支付'
    case 'completed': return '已完成'
    case 'cancelled': return '已取消'
    default: return '未知'
  }
}

// 加载订单列表
const loadOrders = async () => {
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
    
    const params: any = {
      merchantId: merchant.id,
      page: currentPage.value,
      size: pageSize.value
    }
    
    // 添加搜索条件
    if (orderId.value) params.id = orderId.value
    if (customerName.value) params.customerName = customerName.value
    if (orderStatus.value !== 'all') {
      // 将前端字符串状态映射到后端数字状态
      const statusMap: Record<string, number> = {
        'pending': 0,
        'paid': 1,
        'completed': 2,
        'cancelled': 3
      }
      params.status = statusMap[orderStatus.value] || 0
    }
    
    const response = await orderApi.getOrders(params) as any
    const orderList = response.data?.data || response.data || response || []
    console.log('获取到的订单列表:', orderList)
    // 转换状态为前端期望的格式
    orders.value = orderList.map((order: any) => ({
      ...order,
      status: order.status === 0 ? 'pending' : order.status === 1 ? 'paid' : order.status === 2 ? 'completed' : order.status === 3 ? 'cancelled' : 'pending',
      createdAt: order.createTime || order.createdAt,
      paidAt: order.payTime || order.paidAt
    }))
    totalOrders.value = orders.value.length
  } catch (err) {
    error.value = '数据加载失败，请稍后重试'
    console.error('数据加载失败:', err)
  } finally {
    loading.value = false
  }
}

// 搜索订单
const searchOrders = () => {
  currentPage.value = 1
  loadOrders()
}

// 查看订单详情
const viewOrderDetail = (id: string) => {
  console.log('查看订单详情:', id)
  ElMessage.success('查看订单详情功能开发中')
}

// 完成订单
const completeOrder = async (id: string) => {
  ElMessageBox.confirm('确定要完成这个订单吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'success'
  }).then(async () => {
    try {
      await orderApi.completeOrder(id)
      ElMessage.success('订单已完成')
      loadOrders()
    } catch (err) {
      ElMessage.error('操作失败，请稍后重试')
      console.error('完成订单失败:', err)
    }
  }).catch(() => {
    // 取消操作
  })
}

// 取消订单
const cancelOrder = async (id: string) => {
  ElMessageBox.confirm('确定要取消这个订单吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await orderApi.cancelOrder(id)
      ElMessage.success('订单已取消')
      loadOrders()
    } catch (err) {
      ElMessage.error('操作失败，请稍后重试')
      console.error('取消订单失败:', err)
    }
  }).catch(() => {
    // 取消操作
  })
}

// 分页处理
const handleSizeChange = (size: number) => {
  pageSize.value = size
  currentPage.value = 1
  loadOrders()
}

const handleCurrentChange = (current: number) => {
  currentPage.value = current
  loadOrders()
}

onMounted(() => {
  loadOrders()
  console.log('Order Manage loaded')
})
</script>

<style scoped>
.order-manage {
  padding: 0;
}

.filter-card {
  margin-bottom: 24px;
}

.filter-header {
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
  flex-wrap: wrap;
}

.order-id-input,
.customer-input {
  width: 200px;
}

.status-select {
  width: 150px;
}

.date-select {
  width: 300px;
}

.order-list-card {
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
  
  .order-id-input,
  .customer-input,
  .status-select,
  .date-select {
    width: 100%;
  }
}
</style>