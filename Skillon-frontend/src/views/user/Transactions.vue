<template>
  <div class="transactions-container">
    <div class="page-title">交易记录</div>

    <div class="neumorphic-card filter-card">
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
          popper-class="neumorphic-popper"
        />
        <button class="neumorphic-btn" @click="searchTransactions">
          <i class="el-icon"><svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 1024 1024"><path fill="currentColor" d="M795.904 750.72 928 882.816 882.816 928 750.72 795.904a396.8 396.8 0 1 1 45.248-45.248zM576 128a320 320 0 1 0 0 640 320 320 0 0 0 0-640"/></svg></i>
          搜索
        </button>
      </div>
    </div>

    <div class="neumorphic-card transactions-card">
      <div class="card-header">
        <h3>交易列表</h3>
        <button class="neumorphic-btn small" @click="exportTransactions">
          <i class="el-icon"><svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 1024 1024"><path fill="currentColor" d="M544 862.528c0 17.664-14.272 32-32 32s-32-14.336-32-32V288h64zM256 320V160a32 32 0 0 1 32-32h448a32 32 0 0 1 32 32v160h64V160a96 96 0 0 0-96-96H288a96 96 0 0 0-96 96v160zm0 0v64H128V288a32 32 0 0 1 64 0m640-32v96h-64v-96a32 32 0 0 1 64 0M544 288V160h-64v128z"/></svg></i>
          导出记录
        </button>
      </div>

      <el-table
        :data="filteredTransactions"
        style="width: 100%"
        stripe
        class="neumorphic-table"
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
            <button
              class="neumorphic-btn small"
              @click="viewTransactionDetail(scope.row.id)"
            >
              查看详情
            </button>
            <button
              v-if="scope.row.status === 'pending'"
              class="neumorphic-btn small danger"
              style="margin-left: 8px;"
              @click="cancelTransaction(scope.row.id)"
            >
              取消
            </button>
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
    </div>
  </div>
</template>

<script lang="ts" setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { orderApi } from '../../api/order'

// 筛选条件
const transactionType = ref('all')
const transactionStatus = ref('all')
const dateRange = ref<[Date, Date] | null>(null)

// 分页
const currentPage = ref(1)
const pageSize = ref(10)
const totalTransactions = ref(50)

// 交易数据
const demoTransactions = ref([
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
void demoTransactions

interface TransactionRow {
  id: string
  orderId: string
  type: 'service'
  title: string
  amount: number
  status: 'pending' | 'paid' | 'completed' | 'cancelled'
  createdAt: string
}

const transactions = ref<TransactionRow[]>([])

const loadTransactions = async () => {
  const userId = localStorage.getItem('userId')
  if (!userId) {
    transactions.value = []
    totalTransactions.value = 0
    return
  }

  try {
    const response = await orderApi.getOrders({ userId, page: 1, size: 100 })
    const records = response.data?.records || response.data?.data || []
    transactions.value = records.map((order: any): TransactionRow => ({
      id: order.orderNo || String(order.id),
      orderId: String(order.id),
      type: 'service',
      title: order.serviceName || '服务订单',
      amount: Number(order.price || 0),
      status: order.status === 0
        ? 'pending'
        : order.status === 6
          ? 'completed'
          : order.status === 9 || order.status === 8
            ? 'cancelled'
            : 'paid',
      createdAt: String(order.createTime || '').replace('T', ' ')
    }))
    totalTransactions.value = transactions.value.length
  } catch {
    transactions.value = []
    totalTransactions.value = 0
  }
}

// 筛选后的交易列表
const filteredTransactions = computed(() => {
  let result = [...transactions.value]
  
  if (transactionType.value !== 'all') {
    result = result.filter(transaction => transaction.type === transactionType.value)
  }
  
  if (transactionStatus.value !== 'all') {
    result = result.filter(transaction => transaction.status === transactionStatus.value)
  }
  
  if (dateRange.value) {
    const startDate = dateRange.value[0]
    const endDate = dateRange.value[1]
    result = result.filter(transaction => {
      const transactionDate = new Date(transaction.createdAt)
      return transactionDate >= startDate && transactionDate <= endDate
    })
  }
  
  const start = (currentPage.value - 1) * pageSize.value
  const end = start + pageSize.value
  return result.slice(start, end)
})

const getStatusType = (status: string) => {
  switch (status) {
    case 'pending': return 'warning'
    case 'paid': return 'primary'
    case 'completed': return 'success'
    case 'cancelled': return 'danger'
    default: return 'info'
  }
}

const getStatusText = (status: string) => {
  switch (status) {
    case 'pending': return '待支付'
    case 'paid': return '已支付'
    case 'completed': return '已完成'
    case 'cancelled': return '已取消'
    default: return '未知'
  }
}

const legacySearchTransactions = () => {
  ElMessage.success('搜索功能开发中')
}

const exportTransactions = () => {
  ElMessage.success('导出功能开发中')
}

const viewTransactionDetail = (_id: string) => {
  ElMessage.success('查看交易详情功能开发中')
}

const legacyCancelTransaction = (_id: string) => {
  ElMessage.success('交易已取消')
}

const handleSizeChange = (size: number) => {
  pageSize.value = size
}

const handleCurrentChange = (current: number) => {
  currentPage.value = current
}

const searchTransactions = () => {
  currentPage.value = 1
}

const cancelTransaction = async (id: string) => {
  const row = transactions.value.find(transaction => transaction.id === id)
  if (!row) return
  try {
    await orderApi.cancelOrder(row.orderId)
    await loadTransactions()
    ElMessage.success('交易已取消')
  } catch {
    // 请求层负责展示后端错误
  }
}

onMounted(loadTransactions)
void legacySearchTransactions
void legacyCancelTransaction
</script>

<style scoped>
.transactions-container {
  padding: 20px;
  background: #EBE5DF;
  min-height: 100vh;
}

.page-title {
  font-size: 28px;
  font-weight: 700;
  color: #4A4238;
  margin-bottom: 24px;
  letter-spacing: 1px;
}

/* ===== 新拟态卡片 ===== */
.neumorphic-card {
  background: #EBE5DF;
  border-radius: 20px;
  box-shadow: 12px 12px 24px #d1ccc5, -8px -8px 16px #ffffff;
  padding: 24px;
  margin-bottom: 20px;
}

/* ===== 筛选卡片 ===== */
.filter-content {
  display: flex;
  gap: 15px;
  align-items: center;
  flex-wrap: wrap;
}

.type-select,
.status-select {
  width: 150px;
}

.date-select {
  width: 300px;
}

/* ===== 新拟态按钮 ===== */
.neumorphic-btn {
  background: #EBE5DF;
  border: none;
  border-radius: 12px;
  padding: 10px 24px;
  font-size: 14px;
  font-weight: 600;
  color: #4A4238;
  cursor: pointer;
  box-shadow: 6px 6px 12px #d1ccc5, -4px -4px 8px #ffffff;
  transition: all 0.2s ease;
  display: inline-flex;
  align-items: center;
  gap: 6px;
  white-space: nowrap;
}

.neumorphic-btn:hover {
  color: #D4A373;
  box-shadow: 8px 8px 16px #d1ccc5, -6px -6px 12px #ffffff;
}

.neumorphic-btn:active {
  box-shadow: inset 4px 4px 8px #d1ccc5, inset -2px -2px 4px #ffffff;
  color: #D4A373;
}

.neumorphic-btn.small {
  padding: 6px 14px;
  font-size: 13px;
  border-radius: 10px;
}

.neumorphic-btn .el-icon {
  font-size: 16px;
  display: inline-flex;
  align-items: center;
}

.neumorphic-btn .el-icon svg {
  width: 16px;
  height: 16px;
}

/* ===== 卡片头部 ===== */
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
  padding-bottom: 16px;
  border-bottom: 2px dashed #d4cec7;
}

.card-header h3 {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  color: #4A4238;
}

/* ===== 表格 ===== */
.neumorphic-table {
  background: transparent;
  border-radius: 16px;
  overflow: hidden;
}

.neumorphic-table :deep(.el-table__header th) {
  background: #e3ddd6;
  color: #4A4238;
  font-weight: 600;
  border-bottom: 2px solid #d4cec7;
}

.neumorphic-table :deep(.el-table__body td) {
  border-bottom: 1px solid #d4cec7;
  color: #5a5248;
  background: transparent;
}

.neumorphic-table :deep(.el-table__row--striped td) {
  background: #e5dfd9;
}

.neumorphic-table :deep(.el-table__body tr:hover td) {
  background: #e0d9d2;
}

.neumorphic-table :deep(.el-tag) {
  border: none;
  font-weight: 500;
}

/* ===== 分页 ===== */
.pagination-container {
  display: flex;
  justify-content: center;
  margin-top: 30px;
  padding-top: 20px;
  border-top: 2px dashed #d4cec7;
}

.pagination-container :deep(.el-pagination) {
  --el-pagination-button-color: #5a5248;
  --el-pagination-hover-color: #D4A373;
  --el-pagination-button-bg-color: transparent;
  --el-pagination-button-hover-bg-color: transparent;
}

.pagination-container :deep(.el-pagination button) {
  background: #EBE5DF;
  border-radius: 8px;
  box-shadow: 3px 3px 6px #d1ccc5, -2px -2px 4px #ffffff;
  border: none;
  min-width: 32px;
  height: 32px;
}

.pagination-container :deep(.el-pagination button:hover) {
  color: #D4A373;
}

.pagination-container :deep(.el-pager li) {
  background: #EBE5DF;
  border-radius: 8px;
  box-shadow: 3px 3px 6px #d1ccc5, -2px -2px 4px #ffffff;
  border: none;
  min-width: 32px;
  height: 32px;
  margin: 0 2px;
  font-weight: 500;
  color: #5a5248;
}

.pagination-container :deep(.el-pager li.is-active) {
  background: #D4A373;
  color: #fff;
  box-shadow: inset 2px 2px 4px #b8895e, inset -1px -1px 2px #f0d4b0;
}

.pagination-container :deep(.el-pager li:hover) {
  color: #D4A373;
}

/* ===== 选择器 ===== */
.filter-content :deep(.el-select),
.filter-content :deep(.el-date-editor) {
  --el-input-bg-color: #EBE5DF;
  --el-input-border-color: transparent;
  --el-input-hover-border-color: #D4A373;
  --el-input-focus-border-color: #D4A373;
  --el-input-text-color: #4A4238;
  --el-input-placeholder-color: #a69b8d;
  --el-select-input-focus-border-color: #D4A373;
}

.filter-content :deep(.el-input__wrapper) {
  background: #EBE5DF;
  box-shadow: inset 3px 3px 6px #d1ccc5, inset -2px -2px 4px #ffffff;
  border-radius: 12px;
  border: none;
}

.filter-content :deep(.el-input__wrapper.is-focus) {
  box-shadow: inset 3px 3px 6px #d1ccc5, inset -2px -2px 4px #ffffff;
}

.filter-content :deep(.el-select .el-input__inner),
.filter-content :deep(.el-date-editor .el-input__inner) {
  color: #4A4238;
  font-weight: 500;
}

.filter-content :deep(.el-input__prefix-inner),
.filter-content :deep(.el-input__suffix-inner) {
  color: #a69b8d;
}

/* ===== 响应式 ===== */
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
