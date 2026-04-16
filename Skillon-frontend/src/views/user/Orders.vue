<template>
  <div class="orders">
    <h1 class="page-title">我的订单</h1>
    
    <!-- 订单状态筛选 -->
    <div class="order-tabs">
      <el-tabs v-model="activeTab" @tab-click="handleTabClick">
        <el-tab-pane label="全部" name="all"></el-tab-pane>
        <el-tab-pane label="待支付" name="0"></el-tab-pane>
        <el-tab-pane label="已支付" name="1"></el-tab-pane>
        <el-tab-pane label="已完成" name="2"></el-tab-pane>
        <el-tab-pane label="已取消" name="3"></el-tab-pane>
        <el-tab-pane label="退款中" name="4"></el-tab-pane>
        <el-tab-pane label="已退款" name="5"></el-tab-pane>
      </el-tabs>
    </div>
    
    <!-- 订单列表 -->
    <div class="order-list">
      <el-card class="order-card" v-for="order in orderList" :key="order.id">
        <div class="order-header">
          <div class="order-info">
            <span class="order-no">订单号: {{ order.orderNo }}</span>
            <span class="order-time">下单时间: {{ formatTime(order.createTime) }}</span>
          </div>
          <el-tag :type="getStatusType(order.status)">{{ getStatusText(order.status) }}</el-tag>
        </div>
        <div class="order-content">
          <div class="order-service">
            <el-image :src="order.serviceImage" fit="cover" class="service-image" />
            <div class="service-info">
              <h3 class="service-title">{{ order.serviceTitle }}</h3>
              <div class="service-price">¥{{ order.price.toFixed(2) }}</div>
            </div>
          </div>
          <div class="order-amount">
            <div class="amount-label">合计</div>
            <div class="amount-value">¥{{ order.price.toFixed(2) }}</div>
          </div>
        </div>
        <div class="order-footer">
          <div class="order-actions">
            <el-button type="primary" size="small" v-if="order.status === 0" @click="handlePay(order.id)">
              立即支付
            </el-button>
            <el-button size="small" v-if="order.status === 0" @click="handleCancel(order.id)">
              取消订单
            </el-button>
            <el-button type="primary" size="small" v-if="order.status === 2" @click="handleEvaluate(order.id)">
              评价
            </el-button>
            <el-button size="small" v-if="order.status === 1" @click="handleContact(order.id)">
              联系商家
            </el-button>
            <el-button size="small" @click="handleView(order.id)">
              查看详情
            </el-button>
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
import { ref, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { orderApi } from '../../api/order'
import { useUserStore } from '../../stores/user'

const router = useRouter()
const userStore = useUserStore()

// 活跃标签
const activeTab = ref('all')

// 订单列表
const orderList = ref<any[]>([])
// 加载状态
const loading = ref(false)
// 错误信息
const error = ref('')

// 分页
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 加载订单列表
const loadOrders = async () => {
  // 从Pinia store获取用户ID
  const userId = userStore.userId
  if (!userId) {
    // 尝试从localStorage恢复状态
    userStore.restoreState()
    
    // 再次检查用户ID
    if (!userStore.userId) {
      // 用户未登录，显示默认数据
      ElMessage.info('请先登录以查看订单列表')
      return
    }
  }
  
  loading.value = true
  try {
    const status = activeTab.value === 'all' ? undefined : Number(activeTab.value)
    const response = await orderApi.getOrders({
      userId: userStore.userId,
      status,
      page: currentPage.value,
      size: pageSize.value
    }) as any
    
    const orders = response.data.data || response.data || response || []
    orderList.value = orders.map((order: any) => ({
      ...order,
      serviceTitle: order.serviceName || order.service?.title || order.serviceTitle || '未知服务',
      serviceImage: order.serviceImage || order.service?.image || '',
      price: order.price || order.amount || 0,
      createTime: order.createTime || order.createdAt
    }))
    
    total.value = orders.length
  } catch (err) {
    error.value = '数据加载失败，请稍后重试'
    console.error('数据加载失败:', err)
  } finally {
    loading.value = false
  }
}

// 获取订单状态文本
const getStatusText = (status: number) => {
  const statusMap: Record<number, string> = {
    0: '待支付',
    1: '已支付',
    2: '已完成',
    3: '已取消',
    4: '退款中',
    5: '已退款'
  }
  return statusMap[status] || '未知'
}

// 获取订单状态类型
const getStatusType = (status: number) => {
  const typeMap: Record<number, string> = {
    0: 'danger',  // 待支付
    1: 'success', // 已支付
    2: 'success', // 已完成
    3: 'danger',  // 已取消
    4: 'warning', // 退款中
    5: 'danger'   // 已退款
  }
  return typeMap[status] || 'info'
}

// 格式化时间
const formatTime = (time: string) => {
  if (!time) return ''
  return time.replace('T', ' ')
}

// 标签点击
const handleTabClick = (tab: any) => {
  console.log('标签点击:', tab.props.name)
  currentPage.value = 1
  loadOrders()
}

// 支付
const handlePay = (orderId: number) => {
  console.log('支付:', orderId)
  // 跳转到支付页面
  router.push(`/user/payment?orderId=${orderId}`)
}

// 取消订单
const handleCancel = async (orderId: number) => {
  ElMessageBox.confirm('确定要取消这个订单吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await orderApi.cancelOrder(orderId.toString())
      ElMessage.success('取消成功')
      loadOrders()
    } catch (err) {
      ElMessage.error('取消失败，请稍后重试')
      console.error('取消订单失败:', err)
    }
  }).catch(() => {
    // 取消操作
  })
}

// 评价
const handleEvaluate = (orderId: number) => {
  console.log('评价:', orderId)
  // 跳转到评价页面
  router.push(`/user/order/${orderId}/evaluate`)
}

// 联系商家
const handleContact = (orderId: number) => {
  console.log('联系商家:', orderId)
  // 跳转到聊天页面
  router.push(`/user/chat?orderId=${orderId}`)
}

// 查看详情
const handleView = (orderId: number) => {
  console.log('查看详情:', orderId)
  // 跳转到订单详情页面
  router.push(`/user/order/${orderId}`)
}

// 分页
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
  // 从localStorage恢复用户状态
  userStore.restoreState()
  // 加载订单数据
  loadOrders()
  console.log('Orders loaded')
})

// 监听用户状态变化
watch(
  () => userStore.isLoggedIn,
  (newValue) => {
    if (newValue) {
      // 用户登录后，重新加载订单数据
      loadOrders()
    }
  }
)
</script>

<style scoped>
.orders {
  padding: 0;
}

.page-title {
  font-size: 24px;
  font-weight: bold;
  margin-bottom: 24px;
  color: #303133;
}

.order-tabs {
  margin-bottom: 24px;
}

.order-list {
  margin-bottom: 24px;
}

.order-card {
  margin-bottom: 24px;
  border-radius: 8px;
  overflow: hidden;
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 0;
  border-bottom: 1px solid #e8e8e8;
  margin-bottom: 16px;
}

.order-info {
  display: flex;
  gap: 24px;
  font-size: 14px;
  color: #606266;
}

.order-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.order-service {
  display: flex;
  gap: 16px;
  flex: 1;
}

.service-image {
  width: 80px;
  height: 80px;
  border-radius: 4px;
}

.service-info {
  flex: 1;
}

.service-title {
  font-size: 16px;
  font-weight: 500;
  margin-bottom: 8px;
  color: #303133;
}

.service-price {
  font-size: 14px;
  color: #F56C6C;
  font-weight: 500;
}

.order-amount {
  text-align: right;
}

.amount-label {
  font-size: 14px;
  color: #606266;
  margin-bottom: 4px;
}

.amount-value {
  font-size: 18px;
  font-weight: bold;
  color: #F56C6C;
}

.order-footer {
  border-top: 1px solid #e8e8e8;
  padding-top: 16px;
  display: flex;
  justify-content: flex-end;
}

.order-actions {
  display: flex;
  gap: 12px;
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
  
  .order-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 8px;
  }
  
  .order-content {
    flex-direction: column;
    align-items: flex-start;
    gap: 16px;
  }
  
  .order-amount {
    align-self: flex-end;
  }
  
  .order-actions {
    flex-wrap: wrap;
  }
  
  .pagination {
    margin-top: 16px;
  }
}
</style>