<template>
  <div class="order-manage">
    <h1 class="page-title">订单管理</h1>
    
    <!-- 搜索和筛选 -->
    <el-card class="search-card">
      <el-form :model="searchForm" layout="inline">
        <el-form-item label="订单号">
          <el-input v-model="searchForm.orderNo" placeholder="请输入订单号" />
        </el-form-item>
        <el-form-item label="服务名称">
          <el-input v-model="searchForm.serviceName" placeholder="请输入服务名称" />
        </el-form-item>
        <el-form-item label="用户">
          <el-input v-model="searchForm.username" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item label="状态">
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
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="resetForm">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>
    
    <!-- 订单列表 -->
    <el-card class="list-card">
      <template #header>
        <div class="card-header">
          <span>订单列表</span>
        </div>
      </template>
      
      <el-table :data="orderList" stripe style="width: 100%">
        <el-table-column type="index" label="序号" width="80"></el-table-column>
        <el-table-column prop="orderNo" label="订单号" width="180"></el-table-column>
        <el-table-column prop="serviceName" label="服务名称"></el-table-column>
        <el-table-column prop="username" label="用户" width="120"></el-table-column>
        <el-table-column prop="merchantName" label="商家" width="120"></el-table-column>
        <el-table-column prop="price" label="金额" width="100" align="right">
          <template #default="scope">
            ¥{{ scope.row.price.toFixed(2) }}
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
        <el-table-column label="操作" width="200">
          <template #default="scope">
            <el-button type="primary" size="small" @click="handleView(scope.row)">
              查看
            </el-button>
            <el-button type="info" size="small" @click="handleRefund(scope.row)">
              退款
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

// 搜索表单
const searchForm = reactive({
  orderNo: '',
  serviceName: '',
  username: '',
  status: ''
})

// 订单列表
const orderList = ref([
  {
    id: 1,
    orderNo: 'SK202604120001',
    serviceName: 'Java编程辅导',
    username: 'user1',
    merchantName: '编程学院',
    price: 199.00,
    status: 6,
    createTime: '2026-04-12 10:30:00'
  },
  {
    id: 2,
    orderNo: 'SK202604120002',
    serviceName: 'UI设计服务',
    username: 'user2',
    merchantName: '设计工作室',
    price: 299.00,
    status: 4,
    createTime: '2026-04-12 09:15:00'
  },
  {
    id: 3,
    orderNo: 'SK202604120003',
    serviceName: '英语口语培训',
    username: 'user3',
    merchantName: '语言培训中心',
    price: 149.00,
    status: 1,
    createTime: '2026-04-12 08:45:00'
  }
])

// 分页
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(3)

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
  console.log('搜索:', searchForm)
  // 模拟搜索
}

// 重置
const resetForm = () => {
  searchForm.orderNo = ''
  searchForm.serviceName = ''
  searchForm.username = ''
  searchForm.status = ''
}

// 查看
const handleView = (row: any) => {
  console.log('查看订单:', row)
  // 跳转到订单详情页
}

// 退款
const handleRefund = (_row: any) => {
  ElMessageBox.confirm('确定要退款这个订单吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    // 模拟退款
    ElMessage.success('退款成功')
  }).catch(() => {
    // 取消退款
  })
}

// 分页
const handleSizeChange = (size: number) => {
  pageSize.value = size
  // 模拟分页
}

const handleCurrentChange = (current: number) => {
  currentPage.value = current
  // 模拟分页
}

onMounted(() => {
  // 模拟数据加载
  console.log('OrderManage loaded')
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