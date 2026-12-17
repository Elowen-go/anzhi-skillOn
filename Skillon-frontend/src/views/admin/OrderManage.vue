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
        <el-table-column label="操作" width="225">
          <template #default="scope">
            <div class="action-buttons">
              <el-button type="primary" size="small" @click="handleView(scope.row)">
                查看
              </el-button>
              <el-button type="success" size="small" @click="handleRefund(scope.row, 1)" :disabled="scope.row.status !== 7">
                同意退款
              </el-button>
              <el-button type="danger" size="small" @click="handleRefund(scope.row, 2)" :disabled="scope.row.status !== 7">
                驳回申请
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
          <el-button type="success" @click="handleRefund(currentOrder, 1)" v-if="currentOrder && currentOrder.status === 7">
            同意退款
          </el-button>
          <el-button type="danger" @click="handleRefund(currentOrder, 2)" v-if="currentOrder && currentOrder.status === 7">
            驳回申请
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
import { ORDER_STATUS_TEXT, ORDER_STATUS_TYPE } from '../../constants/orderStatus'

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
  return ORDER_STATUS_TEXT[status] || '未知状态'
}

// 获取订单状态类型
const getStatusType = (status: number) => {
  return ORDER_STATUS_TYPE[status] || 'info'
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
    ElMessage.error('获取订单详情失败')
    currentOrder.value = row
    detailDialogVisible.value = true
  }
}

// 退款
const handleRefund = async (row: any, decision: 1 | 2) => {
  try {
    const { refundApi } = await import('../../api/refund')
    const response: any = await refundApi.getByOrderId(row.id)
    const refund = response.data?.data || response.data
    if (!refund?.id) throw new Error('该订单没有退款申请')

    const merchantResponded = refund.merchantStatus !== null && refund.merchantStatus !== undefined && refund.merchantStatus !== 0
    const createdAt = refund.createTime ? new Date(refund.createTime).getTime() : 0
    const timedOut = createdAt > 0 && Date.now() - createdAt >= 24 * 60 * 60 * 1000
    if (!merchantResponded && !timedOut) {
      throw new Error('商家尚未反馈，需等待商家反馈或申请满24小时后再审核')
    }

    const merchantOpinion = refund.merchantStatus === 1 ? '商家意见：同意退款' : refund.merchantStatus === 2
      ? `商家意见：提出异议。${refund.merchantNotes || ''}` : '商家24小时未反馈，可由平台介入处理。'
    const message = `用户原因：${refund.reason || '未填写'}\n${merchantOpinion}\n\n确认${decision === 1 ? '同意退款申请' : '驳回退款申请'}？此操作仅更新平台业务状态，不会发起支付渠道退款。`
    await ElMessageBox.confirm(message, decision === 1 ? '审核通过' : '驳回申请', {
      confirmButtonText: decision === 1 ? '确认通过' : '确认驳回',
      cancelButtonText: '取消',
      type: decision === 1 ? 'warning' : 'info',
      confirmButtonClass: decision === 2 ? 'el-button--danger' : undefined
    })
    await refundApi.processRefund(refund.id, decision, decision === 1 ? '管理员审核通过' : '管理员审核驳回')
    ElMessage.success(decision === 1 ? '已通过退款申请，订单状态已更新' : '已驳回退款申请，订单状态已恢复')
    detailDialogVisible.value = false
    await loadOrders()
  } catch (error: any) {
    if (error === 'cancel' || error === 'close') return
    ElMessage.error(error?.message || '退款审核失败，请稍后重试')
  }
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
