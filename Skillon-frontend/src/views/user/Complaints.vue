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
        <el-table-column prop="processingNotes" label="处理备注" min-width="200" show-overflow-tooltip />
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

    <!-- 投诉详情弹窗 -->
    <el-dialog v-model="detailDialogVisible" title="投诉详情" width="600px">
      <div class="complaint-detail" v-if="currentComplaint">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="投诉编号">
            {{ currentComplaint.id }}
          </el-descriptions-item>
          <el-descriptions-item label="服务名称">
            {{ currentComplaint.serviceTitle }}
          </el-descriptions-item>
          <el-descriptions-item label="投诉原因">
            {{ currentComplaint.complaintReason }}
          </el-descriptions-item>
          <el-descriptions-item label="投诉状态">
            <el-tag :type="getStatusType(currentComplaint.status)">
              {{ getStatusText(currentComplaint.status) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="投诉时间">
            {{ currentComplaint.createdAt }}
          </el-descriptions-item>
          <el-descriptions-item label="处理时间">
            {{ currentComplaint.updatedAt }}
          </el-descriptions-item>
          <el-descriptions-item label="处理备注" v-if="currentComplaint.processingNotes">
            {{ currentComplaint.processingNotes }}
          </el-descriptions-item>
        </el-descriptions>
      </div>
    </el-dialog>
  </div>
</template>

<script lang="ts" setup>
import { ref, computed, onMounted } from 'vue'
import { Search, Plus } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { complaintApi } from '../../api/complaint'

// 筛选条件
const complaintStatus = ref('all')
const dateRange = ref<[Date, Date] | null>(null)

// 分页
const currentPage = ref(1)
const pageSize = ref(10)
const totalComplaints = ref(0)

// 投诉数据
const complaints = ref<any[]>([])

// 详情弹窗
const detailDialogVisible = ref(false)
const currentComplaint = ref<any>(null)

// 加载投诉数据
const loadComplaints = async () => {
  try {
    const userId = localStorage.getItem('userId')
    if (!userId) {
      ElMessage.error('请先登录')
      return
    }

    const response = await complaintApi.getUserComplaints(parseInt(userId)) as any
    const complaintList = response.data?.data || response.data || []

    // 转换状态
    complaints.value = complaintList.map((complaint: any) => {
      let statusText = 'pending'
      switch (complaint.status) {
        case 0: statusText = 'pending'; break
        case 1: statusText = 'processing'; break
        case 2: statusText = 'rejected'; break
        case 3: statusText = 'resolved'; break
        default: statusText = 'pending'
      }
      return {
        id: complaint.id,
        serviceTitle: '服务投诉', // TODO: 获取真实服务名称
        complaintReason: complaint.content || '暂无投诉原因',
        status: statusText,
        processingNotes: complaint.processingNotes || '',
        createdAt: complaint.createTime || '',
        updatedAt: complaint.updateTime || ''
      }
    })
    totalComplaints.value = complaints.value.length
  } catch (err) {
    console.error('加载投诉失败:', err)
    ElMessage.error('加载投诉失败，请稍后重试')
  }
}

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

// 查看投诉详情
const viewComplaintDetail = async (id: number) => {
  const complaint = complaints.value.find(c => c.id === id)
  if (complaint) {
    currentComplaint.value = complaint
    detailDialogVisible.value = true
  }
}

// 取消投诉
const cancelComplaint = async (id: number) => {
  ElMessageBox.confirm('确定要取消这个投诉吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await complaintApi.deleteComplaint(id)
      ElMessage.success('投诉已取消')
      loadComplaints()
    } catch (err) {
      console.error('取消投诉失败:', err)
      ElMessage.error('取消投诉失败，请稍后重试')
    }
  }).catch(() => {
    // 取消操作
  })
}

// 提交投诉
const createComplaint = () => {
  ElMessage.info('请前往订单详情页提交投诉')
}

// 搜索投诉
const searchComplaints = () => {
  currentPage.value = 1
}

// 分页处理
const handleSizeChange = (size: number) => {
  pageSize.value = size
}

const handleCurrentChange = (current: number) => {
  currentPage.value = current
}

// 页面加载时获取投诉列表
onMounted(() => {
  loadComplaints()
})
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