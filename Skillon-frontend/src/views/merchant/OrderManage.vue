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
          <el-option :label="ORDER_STATUS_TEXT[ORDER_STATUS.UNPAID]" :value="ORDER_STATUS.UNPAID" />
          <el-option :label="ORDER_STATUS_TEXT[ORDER_STATUS.PAID]" :value="ORDER_STATUS.PAID" />
          <el-option :label="ORDER_STATUS_TEXT[ORDER_STATUS.WAITING_ACCEPTANCE]" :value="ORDER_STATUS.WAITING_ACCEPTANCE" />
          <el-option :label="ORDER_STATUS_TEXT[ORDER_STATUS.WAITING_SERVICE]" :value="ORDER_STATUS.WAITING_SERVICE" />
          <el-option :label="ORDER_STATUS_TEXT[ORDER_STATUS.IN_SERVICE]" :value="ORDER_STATUS.IN_SERVICE" />
          <el-option :label="ORDER_STATUS_TEXT[ORDER_STATUS.WAITING_CONFIRMATION]" :value="ORDER_STATUS.WAITING_CONFIRMATION" />
          <el-option :label="ORDER_STATUS_TEXT[ORDER_STATUS.COMPLETED]" :value="ORDER_STATUS.COMPLETED" />
          <el-option :label="ORDER_STATUS_TEXT[ORDER_STATUS.AFTER_SALE]" :value="ORDER_STATUS.AFTER_SALE" />
          <el-option :label="ORDER_STATUS_TEXT[ORDER_STATUS.REFUNDED]" :value="ORDER_STATUS.REFUNDED" />
          <el-option :label="ORDER_STATUS_TEXT[ORDER_STATUS.CANCELLED]" :value="ORDER_STATUS.CANCELLED" />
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
        <el-table-column label="倒计时" width="150">
          <template #default="scope">
            <div v-if="scope.row.status === ORDER_STATUS.WAITING_ACCEPTANCE" class="countdown-cell">
              <span class="countdown-text" :class="{ 'countdown-warning': getOrderCountdown(scope.row) < 3600, 'countdown-danger': getOrderCountdown(scope.row) < 1800 }">
                {{ getCountdownText(scope.row) }}
              </span>
            </div>
            <div v-else>
              -  
            </div>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="350">
          <template #default="scope">
            <el-button type="primary" size="small" @click="viewOrderDetail(scope.row.id)">
              查看
            </el-button>
            <el-button
              v-if="scope.row.status === ORDER_STATUS.WAITING_ACCEPTANCE"
              type="success"
              size="small"
              @click="acceptOrder(scope.row.id)"
            >
              接单
            </el-button>
            <el-button
              v-if="scope.row.status === ORDER_STATUS.WAITING_ACCEPTANCE"
              type="danger"
              size="small"
              @click="rejectOrder(scope.row.id)"
            >
              拒单
            </el-button>
            <el-button
              v-if="scope.row.status === ORDER_STATUS.WAITING_SERVICE"
              type="success"
              size="small"
              @click="startService(scope.row.id)"
            >
              开始服务
            </el-button>
            <el-button
              v-if="scope.row.status === ORDER_STATUS.IN_SERVICE"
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
import { ref, computed, onMounted, onUnmounted, watch } from 'vue'
import { useRoute } from 'vue-router'
import { Search } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { orderApi } from '../../api/order'
import { merchantApi } from '../../api/merchant'
import { ORDER_STATUS, ORDER_STATUS_TEXT, ORDER_STATUS_TYPE } from '../../constants/orderStatus'

const route = useRoute()
const orderId = ref('')
const customerName = ref('')
const orderStatus = ref<number | 'all'>('all')
const dateRange = ref<[Date, Date] | null>(null)

const currentPage = ref(1)
const pageSize = ref(10)
const totalOrders = ref(0)

const orders = ref<Order[]>([])
const loading = ref(false)
const error = ref('')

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

// 倒计时相关
const countdownTimer = ref<number | null>(null)

interface Order {
  id: string
  serviceName: string
  customerName: string
  price: number
  status: number
  createdAt: string
  paidAt: string | null
  paymentTime?: string
  createTime?: string
}

const filteredOrders = computed(() => {
  let result = [...orders.value]

  if (orderId.value) {
    result = result.filter(order => order.id.includes(orderId.value))
  }

  if (customerName.value) {
    result = result.filter(order => order.customerName.includes(customerName.value))
  }

  if (orderStatus.value !== 'all') {
    result = result.filter(order => order.status === orderStatus.value)
  }

  if (dateRange.value && dateRange.value.length === 2) {
    const [start, end] = dateRange.value
    const startDate = new Date(start)
    const endDate = new Date(end)
    endDate.setHours(23, 59, 59, 999)
    result = result.filter(order => {
      const orderDate = new Date(order.createdAt)
      return orderDate >= startDate && orderDate <= endDate
    })
  }

  return result
})

const getStatusType = (status: number) => ORDER_STATUS_TYPE[status] || 'info'

const getStatusText = (status: number) => ORDER_STATUS_TEXT[status] || '未知状态'

// 计算订单倒计时（秒）
const getOrderCountdown = (order: Order): number => {
  if (order.status !== ORDER_STATUS.WAITING_ACCEPTANCE) {
    return 0
  }
  
  const paymentTime = order.paidAt || order.paymentTime
  if (!paymentTime) {
    return 0
  }
  
  const payTime = new Date(paymentTime).getTime()
  const now = Date.now()
  const elapsed = Math.floor((now - payTime) / 1000)
  const totalSeconds = 24 * 60 * 60 - elapsed // 24小时
  
  return totalSeconds > 0 ? totalSeconds : 0
}

// 获取倒计时文本
const getCountdownText = (order: Order): string => {
  const remaining = getOrderCountdown(order)
  
  if (remaining <= 0) {
    return '已超时'
  }
  
  const hours = Math.floor(remaining / 3600)
  const minutes = Math.floor((remaining % 3600) / 60)
  const seconds = remaining % 60
  
  return `${hours.toString().padStart(2, '0')}:${minutes.toString().padStart(2, '0')}:${seconds.toString().padStart(2, '0')}`
}

// 实时更新倒计时
const updateCountdowns = () => {
  // 强制更新计算属性
  orders.value = [...orders.value]
}

const loadOrders = async () => {
  loading.value = true
  try {
    const userId = localStorage.getItem('userId')
    if (!userId) {
      ElMessage.error('请先登录')
      return
    }

    const merchantResponse = await merchantApi.getMerchantByUserId(userId) as any
    const merchant = merchantResponse.data?.data || merchantResponse.data || merchantResponse

    if (!merchant || !merchant.id) {
      ElMessage.error('您还不是商家，请先申请成为商家')
      return
    }

    const params: any = {
      merchantId: merchant.id,
      page: currentPage.value,
      size: pageSize.value
    }

    if (orderId.value) params.id = orderId.value
    if (customerName.value) params.customerName = customerName.value
    if (orderStatus.value !== 'all') {
      params.status = orderStatus.value
    }

    const response = await orderApi.getOrders(params) as any
    const payload = response.data || {}
    const orderList = Array.isArray(payload) ? payload : (payload.records || [])

    orders.value = orderList.map((order: any) => ({
      ...order,
      status: Number(order.status),
      customerName: order.userName || order.contactName,
      createdAt: order.createTime || order.createdAt,
      paidAt: order.paymentTime || order.payTime || order.paidAt,
      paymentTime: order.paymentTime,
      createTime: order.createTime
    }))
    totalOrders.value = Number(Array.isArray(payload) ? orders.value.length : payload.total || 0)
  } catch (err) {
    error.value = '数据加载失败，请稍后重试'
  } finally {
    loading.value = false
  }
}

const searchOrders = () => {
  currentPage.value = 1
  loadOrders()
}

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

const getPaymentMethodText = (method: number) => {
  switch (method) {
    case 1: return '微信支付'
    case 2: return '支付宝支付'
    case 3: return '银行卡支付'
    default: return '未知'
  }
}

const viewOrderDetail = async (id: string) => {
  detailDialogVisible.value = true
  detailLoading.value = true
  try {
    const response = await orderApi.getOrderDetail(id) as any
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
  } finally {
    detailLoading.value = false
  }
}

const openOrderDetailFromQuery = async () => {
  const queryOrderId = route.query.orderId
  if (typeof queryOrderId === 'string' && queryOrderId) {
    await viewOrderDetail(queryOrderId)
  }
}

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
    }
  }).catch(() => {
    ElMessage.info('已取消操作')
  })
}

// Merchant cancellation is intentionally unavailable; only reject-before-accept is supported.
void cancelOrder

const acceptOrder = async (id: string) => {
  try {
    await orderApi.updateOrderStatus(id, ORDER_STATUS.WAITING_SERVICE)
    ElMessage.success('订单已接单')
    loadOrders()
  } catch (err) {
    ElMessage.error('操作失败，请稍后重试')
  }
}

const rejectOrder = async (id: string) => {
  ElMessageBox.confirm('确定要拒绝这个订单吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await orderApi.rejectOrder(id)
      ElMessage.success('订单已拒绝')
      loadOrders()
    } catch (err) {
      ElMessage.error('操作失败，请稍后重试')
    }
  }).catch(() => {
    ElMessage.info('已取消操作')
  })
}

const startService = async (id: string) => {
  try {
    await orderApi.updateOrderStatus(id, ORDER_STATUS.IN_SERVICE)
    ElMessage.success('服务已开始')
    loadOrders()
  } catch (err) {
    ElMessage.error('操作失败，请稍后重试')
  }
}

const applyComplete = async (id: string) => {
  try {
    await orderApi.updateOrderStatus(id, ORDER_STATUS.WAITING_CONFIRMATION)
    ElMessage.success('已申请完成服务')
    loadOrders()
  } catch (err) {
    ElMessage.error('操作失败，请稍后重试')
  }
}

const handleSizeChange = (size: number) => {
  pageSize.value = size
  currentPage.value = 1
  loadOrders()
}

const handleCurrentChange = (current: number) => {
  currentPage.value = current
  loadOrders()
}

onMounted(async () => {
  await loadOrders()
  await openOrderDetailFromQuery()
  // 启动倒计时更新
  countdownTimer.value = window.setInterval(updateCountdowns, 1000)
})

watch(() => route.query.orderId, (queryOrderId) => {
  if (typeof queryOrderId === 'string' && queryOrderId) {
    void viewOrderDetail(queryOrderId)
  }
})

onUnmounted(() => {
  if (countdownTimer.value) {
    clearInterval(countdownTimer.value)
  }
})
</script>

<style scoped>
.order-manage {
  padding: 0;
}

.filter-header h2 {
  margin: 0;
  font-size: 18px;
  font-weight: 500;
}

.filter-content {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
  align-items: center;
}

.order-id-input,
.customer-input,
.status-select,
.date-select {
  width: 200px;
}

.order-list-card {
  margin-top: 16px;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.detail-card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.detail-info,
.detail-contact,
.detail-payment {
  padding: 8px 0;
}

.detail-item {
  display: flex;
  justify-content: space-between;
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
}

.detail-service {
  padding: 12px 0;
}

.detail-service-title {
  font-size: 16px;
  font-weight: 500;
  margin-bottom: 8px;
}

.detail-service-price {
  font-size: 20px;
  color: #F56C6C;
  font-weight: bold;
}

.refund-amount {
  font-size: 18px;
  font-weight: bold;
  color: #E6A23C;
}

.countdown-cell {
  display: flex;
  align-items: center;
  justify-content: center;
}

.countdown-text {
  font-size: 14px;
  font-weight: 500;
  color: #E6A23C;
}

.countdown-warning {
  color: #E6A23C !important;
}

.countdown-danger {
  color: #F56C6C !important;
  font-weight: bold !important;
}
</style>
