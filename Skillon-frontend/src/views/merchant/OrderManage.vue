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
          <el-option label="待接单" value="waiting_for_accept" />
          <el-option label="待服务" value="waiting_for_service" />
          <el-option label="服务中" value="in_service" />
          <el-option label="待验收" value="waiting_for_approval" />
          <el-option label="已完成" value="completed" />
          <el-option label="售后中" value="after_sale" />
          <el-option label="已退款" value="refunded" />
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
        <el-table-column label="操作" width="300">
          <template #default="scope">
            <el-button type="primary" size="small" @click="viewOrderDetail(scope.row.id)">
              查看
            </el-button>
            <el-button
              v-if="scope.row.status === 'pending'"
              type="danger"
              size="small"
              @click="cancelOrder(scope.row.id)"
            >
              取消
            </el-button>
            <el-button
              v-if="scope.row.status === 'paid' || scope.row.status === 'waiting_for_accept'"
              type="success"
              size="small"
              @click="acceptOrder(scope.row.id)"
            >
              接单
            </el-button>
            <el-button
              v-if="scope.row.status === 'paid' || scope.row.status === 'waiting_for_accept'"
              type="danger"
              size="small"
              @click="rejectOrder(scope.row.id)"
            >
              拒单
            </el-button>
            <el-button
              v-if="scope.row.status === 'waiting_for_service'"
              type="success"
              size="small"
              @click="startService(scope.row.id)"
            >
              开始服务
            </el-button>
            <el-button
              v-if="scope.row.status === 'in_service'"
              type="success"
              size="small"
              @click="applyComplete(scope.row.id)"
            >
              申请完成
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

    <!-- 订单详情模态框 -->
    <el-dialog v-model="detailDialogVisible" title="订单详情" width="700px" :close-on-click-modal="false">
      <div class="order-detail-content" v-loading="detailLoading">
        <el-card class="detail-card" v-if="orderDetail.id">
          <template #header>
            <div class="detail-card-header">
              <span>订单信息</span>
              <el-tag :type="getDetailStatusType(orderDetail.status)">
                {{ getDetailStatusText(orderDetail.status) }}
              </el-tag>
            </div>
          </template>
          <div class="detail-info">
            <div class="detail-item">
              <span class="detail-label">订单编号</span>
              <span class="detail-value">{{ orderDetail.orderNo }}</span>
            </div>
            <div class="detail-item">
              <span class="detail-label">下单时间</span>
              <span class="detail-value">{{ formatTime(orderDetail.createTime) }}</span>
            </div>
            <div class="detail-item">
              <span class="detail-label">支付时间</span>
              <span class="detail-value">{{ orderDetail.paymentTime ? formatTime(orderDetail.paymentTime) : '未支付' }}</span>
            </div>
            <div class="detail-item">
              <span class="detail-label">服务时间</span>
              <span class="detail-value">{{ orderDetail.serviceTime ? formatTime(orderDetail.serviceTime) : '未设置' }}</span>
            </div>
            <div class="detail-item">
              <span class="detail-label">申请完成时间</span>
              <span class="detail-value">{{ orderDetail.applyCompleteTime ? formatTime(orderDetail.applyCompleteTime) : '未申请' }}</span>
            </div>
          </div>
        </el-card>
        
        <el-card class="detail-card" v-if="orderDetail.id">
          <template #header>
            <div class="detail-card-header">
              <span>服务信息</span>
            </div>
          </template>
          <div class="detail-service">
            <div class="detail-service-title">{{ orderDetail.serviceName }}</div>
            <div class="detail-service-price">¥{{ orderDetail.price ? orderDetail.price.toFixed(2) : '0.00' }}</div>
          </div>
        </el-card>
        
        <el-card class="detail-card" v-if="orderDetail.id">
          <template #header>
            <div class="detail-card-header">
              <span>客户信息</span>
            </div>
          </template>
          <div class="detail-contact">
            <div class="detail-item">
              <span class="detail-label">客户名称</span>
              <span class="detail-value">{{ orderDetail.userName || orderDetail.contactName || '未知' }}</span>
            </div>
            <div class="detail-item">
              <span class="detail-label">联系人</span>
              <span class="detail-value">{{ orderDetail.contactName || '未填写' }}</span>
            </div>
            <div class="detail-item">
              <span class="detail-label">联系电话</span>
              <span class="detail-value">{{ orderDetail.contactPhone || '未填写' }}</span>
            </div>
            <div class="detail-item">
              <span class="detail-label">服务地址</span>
              <span class="detail-value">{{ orderDetail.serviceAddress || '未填写' }}</span>
            </div>
            <div class="detail-item">
              <span class="detail-label">备注</span>
              <span class="detail-value">{{ orderDetail.remark || '无' }}</span>
            </div>
          </div>
        </el-card>
        
        <el-card class="detail-card" v-if="orderDetail.id">
          <template #header>
            <div class="detail-card-header">
              <span>支付信息</span>
            </div>
          </template>
          <div class="detail-payment">
            <div class="detail-item">
              <span class="detail-label">服务金额</span>
              <span class="detail-value">¥{{ orderDetail.price ? orderDetail.price.toFixed(2) : '0.00' }}</span>
            </div>
            <div class="detail-item">
              <span class="detail-label">支付方式</span>
              <span class="detail-value">{{ getPaymentMethodText(orderDetail.paymentMethod) }}</span>
            </div>
            <div class="detail-item">
              <span class="detail-label">是否已评价</span>
              <span class="detail-value">{{ orderDetail.isEvaluated === 1 ? '已评价' : '未评价' }}</span>
            </div>
          </div>
        </el-card>
      </div>
      <template #footer>
        <el-button @click="detailDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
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

// 订单详情相关
const detailDialogVisible = ref(false)
const detailLoading = ref(false)
const orderDetail = ref({
  id: '',
  orderNo: '',
  serviceName: '',
  price: 0,
  status: 0,
  createTime: '',
  paymentTime: '',
  serviceTime: '',
  applyCompleteTime: '',
  userName: '',
  contactName: '',
  contactPhone: '',
  serviceAddress: '',
  remark: '',
  paymentMethod: 0,
  isEvaluated: 0
})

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
    case 'waiting_for_accept': return 'warning'
    case 'waiting_for_service': return 'warning'
    case 'in_service': return 'success'
    case 'waiting_for_approval': return 'success'
    case 'completed': return 'success'
    case 'after_sale': return 'danger'
    case 'refunded': return 'danger'
    case 'cancelled': return 'danger'
    default: return 'info'
  }
}

// 获取状态文本
const getStatusText = (status: string) => {
  switch (status) {
    case 'pending': return '待支付'
    case 'paid': return '已支付'
    case 'waiting_for_accept': return '待接单'
    case 'waiting_for_service': return '待服务'
    case 'in_service': return '服务中'
    case 'waiting_for_approval': return '待验收'
    case 'completed': return '已完成'
    case 'after_sale': return '售后中'
    case 'refunded': return '已退款'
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
        'waiting_for_accept': 2,
        'waiting_for_service': 3,
        'in_service': 4,
        'waiting_for_approval': 5,
        'completed': 6,
        'after_sale': 7,
        'refunded': 8,
        'cancelled': 9
      }
      params.status = statusMap[orderStatus.value] || 0
    }
    
    const response = await orderApi.getOrders(params) as any
    const orderList = response.data?.data || response.data || response || []
    console.log('获取到的订单列表:', orderList)
    // 转换状态为前端期望的格式
    orders.value = orderList.map((order: any) => ({
      ...order,
      status: order.status === 0 ? 'pending' : 
              order.status === 1 ? 'paid' : 
              order.status === 2 ? 'waiting_for_accept' : 
              order.status === 3 ? 'waiting_for_service' : 
              order.status === 4 ? 'in_service' : 
              order.status === 5 ? 'waiting_for_approval' : 
              order.status === 6 ? 'completed' : 
              order.status === 7 ? 'after_sale' : 
              order.status === 8 ? 'refunded' : 
              order.status === 9 ? 'cancelled' : 'pending',
      customerName: order.userName || order.contactName,
      createdAt: order.createTime || order.createdAt,
      paidAt: order.paymentTime || order.payTime || order.paidAt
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

// 格式化时间
const formatTime = (time: string | null) => {
  if (!time) return '未设置'
  const date = new Date(time)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit'
  })
}

// 获取详情状态类型
const getDetailStatusType = (status: number) => {
  switch (status) {
    case 0: return 'warning'
    case 1: return 'primary'
    case 2: return 'warning'
    case 3: return 'warning'
    case 4: return 'success'
    case 5: return 'success'
    case 6: return 'success'
    case 7: return 'danger'
    case 8: return 'danger'
    case 9: return 'danger'
    default: return 'info'
  }
}

// 获取详情状态文本
const getDetailStatusText = (status: number) => {
  switch (status) {
    case 0: return '待支付'
    case 1: return '已支付'
    case 2: return '待接单'
    case 3: return '待服务'
    case 4: return '服务中'
    case 5: return '待验收'
    case 6: return '已完成'
    case 7: return '售后中'
    case 8: return '已退款'
    case 9: return '已取消'
    default: return '未知'
  }
}

// 获取支付方式文本
const getPaymentMethodText = (method: number) => {
  switch (method) {
    case 1: return '微信支付'
    case 2: return '支付宝支付'
    default: return '未知'
  }
}

// 查看订单详情
const viewOrderDetail = async (id: string) => {
  console.log('查看订单详情:', id)
  detailDialogVisible.value = true
  detailLoading.value = true
  try {
    const response = await orderApi.getOrderDetail(id) as any
    console.log('订单详情响应:', response)
    const data = response.data?.data || response.data || response
    if (data) {
      orderDetail.value = {
        id: data.id || '',
        orderNo: data.orderNo || '',
        serviceName: data.serviceName || '',
        price: data.price || 0,
        status: data.status || 0,
        createTime: data.createTime || '',
        paymentTime: data.paymentTime || '',
        serviceTime: data.serviceTime || '',
        applyCompleteTime: data.applyCompleteTime || '',
        userName: data.userName || data.contactName || '',
        contactName: data.contactName || '',
        contactPhone: data.contactPhone || '',
        serviceAddress: data.serviceAddress || '',
        remark: data.remark || '',
        paymentMethod: data.paymentMethod || 0,
        isEvaluated: data.isEvaluated || 0
      }
    }
  } catch (err) {
    ElMessage.error('获取订单详情失败')
    console.error('获取订单详情失败:', err)
  } finally {
    detailLoading.value = false
  }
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

// 接单
const acceptOrder = async (id: string) => {
  try {
    await orderApi.updateOrderStatus(id, 3) // 待服务
    ElMessage.success('订单已接单')
    loadOrders()
  } catch (err) {
    ElMessage.error('操作失败，请稍后重试')
    console.error('接单失败:', err)
  }
}

// 拒单
const rejectOrder = async (id: string) => {
  ElMessageBox.confirm('确定要拒绝这个订单吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await orderApi.updateOrderStatus(id, 9) // 已取消
      ElMessage.success('订单已拒绝')
      loadOrders()
    } catch (err) {
      ElMessage.error('操作失败，请稍后重试')
      console.error('拒单失败:', err)
    }
  }).catch(() => {
    // 取消操作
  })
}

// 开始服务
const startService = async (id: string) => {
  try {
    await orderApi.updateOrderStatus(id, 4) // 服务中
    ElMessage.success('服务已开始')
    loadOrders()
  } catch (err) {
    ElMessage.error('操作失败，请稍后重试')
    console.error('开始服务失败:', err)
  }
}

// 申请完成
const applyComplete = async (id: string) => {
  try {
    await orderApi.updateOrderStatus(id, 5) // 待验收
    ElMessage.success('已申请完成服务')
    loadOrders()
  } catch (err) {
    ElMessage.error('操作失败，请稍后重试')
    console.error('申请完成失败:', err)
  }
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

/* 订单详情样式 */
.order-detail-content {
  max-height: 60vh;
  overflow-y: auto;
}

.detail-card {
  margin-bottom: 16px;
}

.detail-card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.detail-info,
.detail-service,
.detail-contact,
.detail-payment {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.detail-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 0;
  border-bottom: 1px solid #f0f0f0;
}

.detail-item:last-child {
  border-bottom: none;
}

.detail-label {
  color: #909399;
  font-size: 14px;
}

.detail-value {
  color: #303133;
  font-size: 14px;
  font-weight: 500;
  text-align: right;
  word-break: break-word;
  max-width: 60%;
}

.detail-service {
  text-align: center;
  padding: 20px 0;
}

.detail-service-title {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 12px;
}

.detail-service-price {
  font-size: 24px;
  font-weight: 700;
  color: #f56c6c;
}
</style>