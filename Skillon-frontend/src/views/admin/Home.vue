<template>
  <div class="dashboard">
    <h1 class="page-title">管理员仪表盘</h1>
    
    <!-- 统计卡片 -->
    <div class="stats-cards">
      <el-card class="stat-card">
        <div class="stat-content">
          <div class="stat-info">
            <div class="stat-number">{{ totalUsers }}</div>
            <div class="stat-label">总用户数</div>
          </div>
          <div class="stat-icon user-icon">
            <el-icon><User /></el-icon>
          </div>
        </div>
      </el-card>
      
      <el-card class="stat-card">
        <div class="stat-content">
          <div class="stat-info">
            <div class="stat-number">{{ totalMerchants }}</div>
            <div class="stat-label">总商家数</div>
          </div>
          <div class="stat-icon merchant-icon">
            <el-icon><Shop /></el-icon>
          </div>
        </div>
      </el-card>
      
      <el-card class="stat-card">
        <div class="stat-content">
          <div class="stat-info">
            <div class="stat-number">{{ totalServices }}</div>
            <div class="stat-label">总服务数</div>
          </div>
          <div class="stat-icon service-icon">
            <el-icon><Goods /></el-icon>
          </div>
        </div>
      </el-card>
      
      <el-card class="stat-card">
        <div class="stat-content">
          <div class="stat-info">
            <div class="stat-number">{{ totalOrders }}</div>
            <div class="stat-label">总订单数</div>
          </div>
          <div class="stat-icon order-icon">
            <el-icon><Ticket /></el-icon>
          </div>
        </div>
      </el-card>
    </div>
    
    <!-- 最近订单 -->
    <el-card class="recent-orders">
      <template #header>
        <div class="card-header">
          <span>最近订单</span>
          <el-button type="primary" size="small" @click="viewAllOrders">查看全部</el-button>
        </div>
      </template>
      <el-table :data="recentOrders" stripe style="width: 100%">
        <el-table-column prop="orderNo" label="订单号" width="180"></el-table-column>
        <el-table-column prop="serviceName" label="服务名称"></el-table-column>
        <el-table-column prop="userName" label="用户" width="120"></el-table-column>
        <el-table-column prop="price" label="金额" width="100" align="right">
          <template #default="scope">
            ¥{{ scope.row.price?.toFixed(2) || '0.00' }}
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
        <el-table-column label="操作" width="120">
          <template #default="scope">
            <el-button type="primary" size="small" @click="viewOrder(scope.row.id)">
              查看
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
    
    <!-- 待处理事项 -->
    <div class="pending-tasks">
      <el-card class="task-card">
        <template #header>
          <div class="card-header">
            <span>待审核商家</span>
            <el-badge :value="pendingMerchants" type="danger" />
          </div>
        </template>
        <el-list>
          <el-list-item v-for="merchant in pendingMerchantList" :key="merchant.id">
            <template #default>
              <div class="task-item">
                <div class="task-title">{{ merchant.merchantName || merchant.name }}</div>
                <div class="task-info">{{ merchant.createTime }}</div>
              </div>
            </template>
            <template #extra>
              <el-button type="primary" size="small" @click="auditMerchant(merchant.id)">
                审核
              </el-button>
            </template>
          </el-list-item>
        </el-list>
      </el-card>
      
      <el-card class="task-card">
        <template #header>
          <div class="card-header">
            <span>待审核服务</span>
            <el-badge :value="pendingServices" type="danger" />
          </div>
        </template>
        <el-list>
          <el-list-item v-for="service in pendingServiceList" :key="service.id">
            <template #default>
              <div class="task-item">
                <div class="task-title">{{ service.title }}</div>
                <div class="task-info">{{ service.createTime }}</div>
              </div>
            </template>
            <template #extra>
              <el-button type="primary" size="small" @click="auditService(service.id)">
                审核
              </el-button>
            </template>
          </el-list-item>
        </el-list>
      </el-card>
      
      <el-card class="task-card">
        <template #header>
          <div class="card-header">
            <span>待处理投诉</span>
            <el-badge :value="pendingComplaints" type="danger" />
          </div>
        </template>
        <el-list>
          <el-list-item v-for="complaint in pendingComplaintList" :key="complaint.id">
            <template #default>
              <div class="task-item">
                <div class="task-title">{{ complaint.content }}</div>
                <div class="task-info">{{ complaint.createTime }}</div>
              </div>
            </template>
            <template #extra>
              <el-button type="primary" size="small" @click="handleComplaint(complaint.id)">
                处理
              </el-button>
            </template>
          </el-list-item>
        </el-list>
      </el-card>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import {
  User,
  Shop,
  Goods,
  Ticket
} from '@element-plus/icons-vue'
import { serviceApi } from '../../api/service'
import { orderApi } from '../../api/order'
import { merchantApi } from '../../api/merchant'
import { userApi } from '../../api/user'
import { complaintApi } from '../../api/complaint'

const router = useRouter()

// 统计数据
const totalUsers = ref(0)
const totalMerchants = ref(0)
const totalServices = ref(0)
const totalOrders = ref(0)

// 待处理事项
const pendingMerchants = ref(0)
const pendingServices = ref(0)
const pendingComplaints = ref(0)

// 最近订单
const recentOrders = ref<Order[]>([])

// 待审核商家
const pendingMerchantList = ref<Merchant[]>([])

// 待审核服务
const pendingServiceList = ref<Service[]>([])

// 待处理投诉
const pendingComplaintList = ref<Complaint[]>([])

// 加载状态
const loading = ref(true)
// 错误信息
const error = ref('')

// 订单类型定义
interface Order {
  id: number
  orderNo: string
  serviceName: string
  userName?: string
  username?: string
  merchantName?: string
  price?: number
  status: number
  createTime: string
}

// 商家类型定义
interface Merchant {
  id: number
  name?: string
  merchantName?: string
  createTime: string
  status?: number
  isEnabled?: number
}

// 服务类型定义
interface Service {
  id: number
  title: string
  createTime: string
}

// 投诉类型定义
interface Complaint {
  id: number
  content: string
  createTime: string
}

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

// 查看全部订单
const viewAllOrders = () => {
  router.push('/admin/order-manage')
}

// 查看订单详情
const viewOrder = (id: number) => {
  console.log('查看订单:', id)
  // 跳转到订单管理页面，带订单ID参数
  router.push(`/admin/order-manage?id=${id}`)
}

// 审核商家
const auditMerchant = (id: number) => {
  console.log('审核商家:', id)
  // 跳转到商家管理页面，带商家ID参数
  router.push(`/admin/merchant-manage?id=${id}`)
}

// 审核服务
const auditService = (id: number) => {
  console.log('审核服务:', id)
  // 跳转到服务管理页面，带服务ID参数
  router.push(`/admin/service-manage?id=${id}`)
}

// 加载仪表盘数据
const loadDashboardData = async () => {
  loading.value = true
  try {
    // 获取用户总数
    const userCountResponse = await userApi.getUserCount() as any
    totalUsers.value = userCountResponse.data || 0
    
    // 获取商家总数
    const merchantCountResponse = await merchantApi.getMerchantCount() as any
    totalMerchants.value = merchantCountResponse.data || 0
    
    // 获取服务数据
    const servicesResponse = await serviceApi.getAllServices() as any
    totalServices.value = servicesResponse.data?.total || 0
    
    // 获取订单数据
    const ordersResponse = await orderApi.getAllOrders() as any
    totalOrders.value = ordersResponse.data?.total || 0
    
    // 获取最近订单
    recentOrders.value = (ordersResponse.data?.data || []).slice(0, 5)
    
    // 获取待审核商家
    const pendingMerchantsResponse = await merchantApi.getMerchantList({ status: 0 }) as any
    pendingMerchants.value = pendingMerchantsResponse.data?.total || 0
    pendingMerchantList.value = (pendingMerchantsResponse.data?.data || []).slice(0, 2)
    
    // 获取待审核服务
    const pendingServicesResponse = await serviceApi.getAllServices({ status: '0' }) as any
    pendingServices.value = pendingServicesResponse.data?.total || 0
    pendingServiceList.value = (pendingServicesResponse.data?.data || []).slice(0, 2)
    
    // 待处理投诉
    const pendingComplaintCountResponse = await complaintApi.getPendingComplaintCount() as any
    pendingComplaints.value = pendingComplaintCountResponse.data || 0
    
    // 待处理投诉列表（只显示对商家的投诉）
    const allComplaintsResponse = await complaintApi.getAllComplaints({}) as any
    // 投诉API的列表数据在 data.list 中（与投诉管理页面一致）
    const allComplaintsList = allComplaintsResponse.data?.list || allComplaintsResponse.data?.data || allComplaintsResponse.data || []
    
    // 过滤待处理的
    const pendingComplaintsList = Array.isArray(allComplaintsList) 
      ? allComplaintsList.filter((c: any) => c.status === 0) 
      : []
    
    pendingComplaintList.value = pendingComplaintsList.slice(0, 2)
  } catch (err) {
    error.value = '数据加载失败，请稍后重试'
    console.error('数据加载失败:', err)
  } finally {
    loading.value = false
  }
}

// 处理投诉
const handleComplaint = (id: number) => {
  console.log('处理投诉:', id)
  // 跳转到投诉管理页面，带投诉ID参数
  router.push(`/admin/complaint-manage?id=${id}`)
}

onMounted(() => {
  loadDashboardData()
  console.log('Dashboard loaded')
})
</script>

<style scoped>
.dashboard {
  padding: 0;
}

.page-title {
  font-size: 24px;
  font-weight: bold;
  margin-bottom: 24px;
  color: #303133;
}

.stats-cards {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 24px;
  margin-bottom: 24px;
}

.stat-card {
  transition: all 0.3s;
}

.stat-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 10px 20px rgba(0, 0, 0, 0.1);
}

.stat-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.stat-info {
  flex: 1;
}

.stat-number {
  font-size: 24px;
  font-weight: bold;
  color: #303133;
  margin-bottom: 8px;
}

.stat-label {
  font-size: 14px;
  color: #909399;
}

.stat-icon {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
}

.user-icon {
  background-color: #e6f7ff;
  color: #1890ff;
}

.merchant-icon {
  background-color: #f6ffed;
  color: #52c41a;
}

.service-icon {
  background-color: #fff7e6;
  color: #fa8c16;
}

.order-icon {
  background-color: #fff0f0;
  color: #f5222d;
}

.recent-orders {
  margin-bottom: 24px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.pending-tasks {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 24px;
}

.task-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.task-title {
  font-size: 14px;
  font-weight: 500;
  color: #303133;
}

.task-info {
  font-size: 12px;
  color: #909399;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .stats-cards {
    grid-template-columns: 1fr;
  }
  
  .pending-tasks {
    grid-template-columns: 1fr;
  }
}
</style>