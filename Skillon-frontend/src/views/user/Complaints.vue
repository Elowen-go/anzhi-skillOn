<template>
  <div class="complaints-container">
    <el-card class="filter-card">
      <div class="filter-header">
        <h2>投诉管理</h2>
      </div>
      <div class="filter-content">
        <el-select
          v-model="complaintStatus"
          placeholder="投诉状态"
          class="status-select"
        >
          <el-option label="全部" value="all" />
          <el-option label="待处理" value="pending" />
          <el-option label="处理中" value="processing" />
          <el-option label="已解决" value="resolved" />
          <el-option label="已驳回" value="rejected" />
        </el-select>
        <el-date-picker
          v-model="dateRange"
          type="daterange"
          range-separator="至"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          class="date-select"
        />
        <el-button type="primary" @click="searchComplaints">
          <el-icon><Search /></el-icon>
          搜索
        </el-button>
        <el-button type="success" @click="createComplaint">
          <el-icon><Plus /></el-icon>
          提交投诉
        </el-button>
      </div>
    </el-card>

    <el-card class="complaints-card">
      <template #header>
        <div class="card-header">
          <h3>投诉列表</h3>
        </div>
      </template>

      <el-table
        :data="filteredComplaints"
        style="width: 100%"
        stripe
      >
        <el-table-column prop="id" label="投诉编号" width="180" />
        <el-table-column prop="serviceTitle" label="服务名称" min-width="200" />
        <el-table-column prop="complaintReason" label="投诉原因" min-width="200" />
        <el-table-column label="投诉状态" width="120">
          <template #default="scope">
            <el-tag
              :type="getStatusType(scope.row.status)"
              effect="dark"
            >
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="投诉时间" width="180" />
        <el-table-column prop="updatedAt" label="处理时间" width="180" />
        <el-table-column label="操作" width="150">
          <template #default="scope">
            <el-button
              type="primary"
              size="small"
              @click="viewComplaintDetail(scope.row.id)"
            >
              查看详情
            </el-button>
            <el-button
              v-if="scope.row.status === 'pending'"
              type="danger"
              size="small"
              @click="cancelComplaint(scope.row.id)"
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
          :total="totalComplaints"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>
  </div>
</template>

<script lang="ts" setup>
import { ref, computed } from 'vue'
import { Search, Plus } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

// 筛选条件
const complaintStatus = ref('all')
const dateRange = ref<[Date, Date] | null>(null)

// 分页
const currentPage = ref(1)
const pageSize = ref(10)
const totalComplaints = ref(50)

// 投诉数据
const complaints = ref([
  {
    id: 'COMP20240115001',
    serviceTitle: '前端开发服务',
    complaintReason: '服务质量不符合要求，代码存在多处bug',
    status: 'pending',
    createdAt: '2024-01-15 10:30:00',
    updatedAt: '2024-01-15 10:30:00'
  },
  {
    id: 'COMP20240114002',
    serviceTitle: '网站设计服务',
    complaintReason: '设计效果与预期不符，多次修改仍不满意',
    status: 'processing',
    createdAt: '2024-01-14 14:20:00',
    updatedAt: '2024-01-14 16:30:00'
  },
  {
    id: 'COMP20240113003',
    serviceTitle: '后端开发服务',
    complaintReason: '服务超时未完成，影响项目进度',
    status: 'resolved',
    createdAt: '2024-01-13 09:15:00',
    updatedAt: '2024-01-14 10:20:00'
  },
  {
    id: 'COMP20240112004',
    serviceTitle: '前端开发技能交换',
    complaintReason: '对方技能水平不符合描述',
    status: 'rejected',
    createdAt: '2024-01-12 16:45:00',
    updatedAt: '2024-01-13 09:30:00'
  }
])

// 筛选后的投诉列表
const filteredComplaints = computed(() => {
  let result = [...complaints.value]
  
  // 状态筛选
  if (complaintStatus.value !== 'all') {
    result = result.filter(complaint => complaint.status === complaintStatus.value)
  }
  
  // 日期筛选
  if (dateRange.value) {
    const startDate = dateRange.value[0]
    const endDate = dateRange.value[1]
    result = result.filter(complaint => {
      const complaintDate = new Date(complaint.createdAt)
      return complaintDate >= startDate && complaintDate <= endDate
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
    case 'processing': return 'primary'
    case 'resolved': return 'success'
    case 'rejected': return 'danger'
    default: return 'info'
  }
}

// 获取状态文本
const getStatusText = (status: string) => {
  switch (status) {
    case 'pending': return '待处理'
    case 'processing': return '处理中'
    case 'resolved': return '已解决'
    case 'rejected': return '已驳回'
    default: return '未知'
  }
}

// 搜索投诉
const searchComplaints = () => {
  // 这里可以实现搜索投诉的逻辑
  console.log('搜索投诉')
  ElMessage.success('搜索功能开发中')
}

// 提交投诉
const createComplaint = () => {
  // 这里可以实现提交投诉的逻辑
  console.log('提交投诉')
  ElMessage.success('提交投诉功能开发中')
}

// 查看投诉详情
const viewComplaintDetail = (id: string) => {
  // 这里可以实现查看投诉详情的逻辑
  console.log('查看投诉详情:', id)
  ElMessage.success('查看投诉详情功能开发中')
}

// 取消投诉
const cancelComplaint = (id: string) => {
  // 这里可以实现取消投诉的逻辑
  console.log('取消投诉:', id)
  ElMessage.success('投诉已取消')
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
.complaints-container {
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

.status-select {
  width: 150px;
}

.date-select {
  width: 300px;
}

.complaints-card {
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
  
  .status-select,
  .date-select {
    width: 100%;
  }
}
</style>