<template>
  <div class="transactions-container">
    <el-card class="filter-card">
      <div class="filter-header">
        <h2>交易记录</h2>
      </div>
      <div class="filter-content">
        <el-select
          v-model="transactionType"
          placeholder="交易类型"
          class="type-select"
        >
          <el-option label="全部" value="all" />
          <el-option label="购买服务" value="service" />
          <el-option label="技能交换" value="skill" />
        </el-select>
        <el-select
          v-model="transactionStatus"
          placeholder="交易状态"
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
        <el-button type="primary" @click="searchTransactions">
          <el-icon><Search /></el-icon>
          搜索
        </el-button>
      </div>
    </el-card>

    <el-card class="transactions-card">
      <template #header>
        <div class="card-header">
          <h3>交易列表</h3>
          <el-button type="info" @click="exportTransactions">
            <el-icon><Download /></el-icon>
            导出记录
          </el-button>
        </div>
      </template>

      <el-table
        :data="filteredTransactions"
        style="width: 100%"
        stripe
      >
        <el-table-column prop="id" label="交易编号" width="180" />
        <el-table-column label="交易类型" width="120">
          <template #default="scope">
            <el-tag :type="scope.row.type === 'service' ? 'primary' : 'success'">
              {{ scope.row.type === 'service' ? '购买服务' : '技能交换' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="title" label="交易内容" min-width="200" />
        <el-table-column prop="amount" label="金额" width="100">
          <template #default="scope">
            ¥{{ scope.row.amount.toFixed(2) }}
          </template>
        </el-table-column>
        <el-table-column label="交易状态" width="120">
          <template #default="scope">
            <el-tag
              :type="getStatusType(scope.row.status)"
              effect="dark"
            >
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="交易时间" width="180" />
        <el-table-column label="操作" width="150">
          <template #default="scope">
            <el-button
              type="primary"
              size="small"
              @click="viewTransactionDetail(scope.row.id)"
            >
              查看详情
            </el-button>
            <el-button
              v-if="scope.row.status === 'pending'"
              type="danger"
              size="small"
              @click="cancelTransaction(scope.row.id)"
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
          :total="totalTransactions"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>
  </div>
</template>

<script lang="ts" setup>
import { ref, computed } from 'vue'
import { Search, Download } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

// const router = useRouter()

// 筛选条件
const transactionType = ref('all')
const transactionStatus = ref('all')
const dateRange = ref<[Date, Date] | null>(null)

// 分页
const currentPage = ref(1)
const pageSize = ref(10)
const totalTransactions = ref(50)

// 交易数据
const transactions = ref([
  {
    id: 'TRX20240115001',
    type: 'service',
    title: '前端开发服务',
    amount: 200.00,
    status: 'completed',
    createdAt: '2024-01-15 10:30:00'
  },
  {
    id: 'TRX20240114002',
    type: 'service',
    title: '网站设计服务',
    amount: 150.00,
    status: 'completed',
    createdAt: '2024-01-14 14:20:00'
  },
  {
    id: 'TRX20240113003',
    type: 'skill',
    title: '前端开发技能交换',
    amount: 0.00,
    status: 'completed',
    createdAt: '2024-01-13 09:15:00'
  },
  {
    id: 'TRX20240112004',
    type: 'service',
    title: '后端开发服务',
    amount: 300.00,
    status: 'paid',
    createdAt: '2024-01-12 16:45:00'
  },
  {
    id: 'TRX20240111005',
    type: 'service',
    title: '移动应用开发服务',
    amount: 500.00,
    status: 'pending',
    createdAt: '2024-01-11 11:20:00'
  }
])

// 筛选后的交易列表
const filteredTransactions = computed(() => {
  let result = [...transactions.value]
  
  // 类型筛选
  if (transactionType.value !== 'all') {
    result = result.filter(transaction => transaction.type === transactionType.value)
  }
  
  // 状态筛选
  if (transactionStatus.value !== 'all') {
    result = result.filter(transaction => transaction.status === transactionStatus.value)
  }
  
  // 日期筛选
  if (dateRange.value) {
    const startDate = dateRange.value[0]
    const endDate = dateRange.value[1]
    result = result.filter(transaction => {
      const transactionDate = new Date(transaction.createdAt)
      return transactionDate >= startDate && transactionDate <= endDate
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

// 搜索交易
const searchTransactions = () => {
  // 这里可以实现搜索交易的逻辑
  console.log('搜索交易')
  ElMessage.success('搜索功能开发中')
}

// 导出交易记录
const exportTransactions = () => {
  // 这里可以实现导出交易记录的逻辑
  console.log('导出交易记录')
  ElMessage.success('导出功能开发中')
}

// 查看交易详情
const viewTransactionDetail = (id: string) => {
  // 这里可以实现查看交易详情的逻辑
  console.log('查看交易详情:', id)
  ElMessage.success('查看交易详情功能开发中')
}

// 取消交易
const cancelTransaction = (id: string) => {
  // 这里可以实现取消交易的逻辑
  console.log('取消交易:', id)
  ElMessage.success('交易已取消')
}

// 分页处理
const handleSizeChange = (size: number) => {
  pageSize.value = size
}

const handleCurrentChange = (current: number) => {
  currentPage.value = current
}
</script>

<style scoped>
.transactions-container {
  padding: 20px;
}

.filter-card {
  margin-bottom: 20px;
}

.filter-header {
  margin-bottom: 15px;
}

.filter-header h2 {
  margin: 0;
  font-size: 24px;
  color: var(--el-color-primary);
}

.filter-content {
  display: flex;
  gap: 15px;
  align-items: center;
}

.type-select,
.status-select {
  width: 150px;
}

.date-select {
  width: 300px;
}

.transactions-card {
  margin-bottom: 30px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-header h3 {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  color: var(--el-text-color-primary);
}

.pagination-container {
  display: flex;
  justify-content: center;
  margin-top: 30px;
}

@media (max-width: 768px) {
  .filter-content {
    flex-direction: column;
    align-items: stretch;
  }
  
  .type-select,
  .status-select,
  .date-select {
    width: 100%;
  }
}
</style>