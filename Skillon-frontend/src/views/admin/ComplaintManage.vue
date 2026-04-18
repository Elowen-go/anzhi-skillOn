<template>
  <div class="complaint-manage">
    <h1 class="page-title">投诉管理</h1>
    
    <!-- 搜索和筛选 -->
    <el-card class="search-card">
      <el-form :model="searchForm" class="search-form">
        <div class="search-row">
          <el-form-item label="关键词" class="form-item">
            <el-input v-model="searchForm.keyword" placeholder="请输入关键词（投诉人/被投诉人/内容）" />
          </el-form-item>
          <el-form-item label="投诉类型" class="form-item">
            <el-select v-model="searchForm.complaintType" placeholder="请选择投诉类型" clearable>
              <el-option label="全部" :value="null" />
              <el-option label="服务投诉" :value="0" />
              <el-option label="对商家的投诉" :value="1" />
            </el-select>
          </el-form-item>
        </div>
        <div class="search-row">
          <el-form-item label="状态" class="form-item">
            <el-select v-model="searchForm.status" placeholder="请选择状态" clearable>
              <el-option label="全部" :value="null" />
              <el-option label="待处理" :value="0" />
              <el-option label="处理中" :value="1" />
              <el-option label="已处理" :value="2" />
              <el-option label="已关闭" :value="3" />
            </el-select>
          </el-form-item>
        </div>
        <div class="search-actions">
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="resetForm">重置</el-button>
        </div>
      </el-form>
    </el-card>
    
    <!-- 投诉列表 -->
    <el-card class="list-card">
      <template #header>
        <div class="card-header">
          <span>投诉列表</span>
        </div>
      </template>
      
      <el-table :data="paginatedComplaintList" stripe style="width: 100%" v-loading="loading">
        <el-table-column type="index" label="序号" width="80"></el-table-column>
        <el-table-column prop="id" label="投诉ID" width="100"></el-table-column>
        <el-table-column prop="complainantName" label="投诉人" width="120"></el-table-column>
        <el-table-column prop="targetUserName" label="被投诉人" width="120"></el-table-column>
        <el-table-column prop="complaintType" label="投诉类型" width="140">
          <template #default="scope">
            <el-tag :type="getTypeType(scope.row.complaintType)">
              {{ getTypeText(scope.row.complaintType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="content" label="投诉内容" show-overflow-tooltip></el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="投诉时间" width="180"></el-table-column>
        <el-table-column label="操作" width="180">
          <template #default="scope">
            <div class="action-buttons">
              <el-button type="primary" size="small" @click="handleView(scope.row)">
                查看
              </el-button>
              <el-button type="info" size="small" @click="handleProcess(scope.row)" :disabled="scope.row.status === 2 || scope.row.status === 3">
                处理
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

    <!-- 查看投诉详情对话框 -->
    <el-dialog
      v-model="viewDialogVisible"
      title="投诉详情"
      width="600px"
    >
      <el-descriptions :column="1" border v-if="currentComplaint">
        <el-descriptions-item label="投诉ID">{{ currentComplaint.id }}</el-descriptions-item>
        <el-descriptions-item label="投诉人">{{ currentComplaint.complainantName }}</el-descriptions-item>
        <el-descriptions-item label="被投诉人">{{ currentComplaint.targetUserName }}</el-descriptions-item>
        <el-descriptions-item label="投诉类型">
          <el-tag :type="getTypeType(currentComplaint.complaintType)">
            {{ getTypeText(currentComplaint.complaintType) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="订单号">{{ currentComplaint.orderId || '无' }}</el-descriptions-item>
        <el-descriptions-item label="投诉内容">{{ currentComplaint.content || '无内容' }}</el-descriptions-item>
        <el-descriptions-item label="证据">
          <div v-if="currentComplaint.evidence" style="white-space: pre-wrap;">{{ currentComplaint.evidence }}</div>
          <span v-else style="color: #999;">无证据</span>
        </el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusType(currentComplaint.status)">
            {{ getStatusText(currentComplaint.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="处理备注">
          <div v-if="currentComplaint.processingNotes" style="white-space: pre-wrap;">{{ currentComplaint.processingNotes }}</div>
          <span v-else style="color: #999;">暂无处理备注</span>
        </el-descriptions-item>
        <el-descriptions-item label="投诉时间">{{ currentComplaint.createTime }}</el-descriptions-item>
        <el-descriptions-item label="更新时间">{{ currentComplaint.updateTime || '暂无' }}</el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="viewDialogVisible = false">关闭</el-button>
          <el-button type="info" @click="handleProcess(currentComplaint)" :disabled="currentComplaint && (currentComplaint.status === 2 || currentComplaint.status === 3)" v-if="currentComplaint">
            处理
          </el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 处理投诉对话框 -->
    <el-dialog
      v-model="processDialogVisible"
      title="处理投诉"
      width="500px"
    >
      <el-form :model="processForm" label-width="100px">
        <el-form-item label="当前状态">
          <el-tag :type="getStatusType(currentComplaint?.status)">
            {{ getStatusText(currentComplaint?.status) }}
          </el-tag>
        </el-form-item>
        <el-form-item label="处理状态">
          <el-select v-model="processForm.status" placeholder="请选择处理状态">
            <el-option label="处理中" :value="1" />
            <el-option label="已处理" :value="2" />
            <el-option label="已关闭" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="处理备注">
          <el-input
            v-model="processForm.processingNotes"
            type="textarea"
            :rows="4"
            placeholder="请输入处理备注"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="processDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitProcess" :loading="submitting">
            提交
          </el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { complaintApi } from '../../api/complaint'

const loading = ref(false)
const submitting = ref(false)

// 搜索表单
const searchForm = reactive({
  keyword: '',
  status: null as number | null,
  complaintType: null as number | null
})

// 投诉列表
const complaintList = ref<any[]>([])
const allComplaints = ref<any[]>([])

// 分页
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 对话框
const viewDialogVisible = ref(false)
const processDialogVisible = ref(false)
const currentComplaint = ref<any>(null)

// 处理表单
const processForm = reactive({
  status: 1,
  processingNotes: ''
})

// 加载投诉列表
const loadComplaints = async () => {
  loading.value = true
  try {
    const params: any = {
      page: currentPage.value,
      size: pageSize.value
    }
    if (searchForm.status !== null) {
      params.status = searchForm.status
    }
    if (searchForm.complaintType !== null) {
      params.complaintType = searchForm.complaintType
    }
    if (searchForm.keyword) {
      params.keyword = searchForm.keyword
    }
    
    const response: any = await complaintApi.getAllComplaints(params)
    const complaints = response.data?.list || []
    allComplaints.value = complaints
    complaintList.value = complaints
    total.value = response.data?.total || complaints.length
  } catch (error) {
    console.error('加载投诉列表失败:', error)
    ElMessage.error('加载投诉列表失败')
  } finally {
    loading.value = false
  }
}

// 分页后的投诉列表
const paginatedComplaintList = computed(() => {
  return complaintList.value
})

// 获取投诉类型文本
const getTypeText = (type: number) => {
  const typeMap: Record<number, string> = {
    0: '服务投诉',
    1: '对商家的投诉'
  }
  return typeMap[type] || '未知'
}

// 获取投诉类型样式
const getTypeType = (type: number) => {
  const typeMap: Record<number, string> = {
    0: 'warning',
    1: 'danger'
  }
  return typeMap[type] || 'info'
}

// 获取投诉状态文本
const getStatusText = (status: number) => {
  const statusMap: Record<number, string> = {
    0: '待处理',
    1: '处理中',
    2: '已处理',
    3: '已关闭'
  }
  return statusMap[status] || '未知'
}

// 获取投诉状态样式
const getStatusType = (status: number) => {
  const statusMap: Record<number, string> = {
    0: 'info',
    1: 'warning',
    2: 'success',
    3: 'danger'
  }
  return statusMap[status] || 'info'
}

// 搜索
const handleSearch = () => {
  currentPage.value = 1
  loadComplaints()
}

// 重置
const resetForm = () => {
  searchForm.keyword = ''
  searchForm.status = null
  searchForm.complaintType = null
  currentPage.value = 1
  loadComplaints()
}

// 查看
const handleView = (row: any) => {
  currentComplaint.value = row
  viewDialogVisible.value = true
}

// 处理
const handleProcess = (row: any) => {
  currentComplaint.value = row
  processForm.status = row.status === 0 ? 1 : row.status
  processForm.processingNotes = row.processingNotes || ''
  viewDialogVisible.value = false
  processDialogVisible.value = true
}

// 提交处理
const submitProcess = async () => {
  if (!currentComplaint.value) {
    return
  }
  
  if (!processForm.processingNotes) {
    ElMessage.warning('请输入处理备注')
    return
  }
  
  submitting.value = true
  try {
    await complaintApi.processComplaint(
      currentComplaint.value.id,
      processForm.status,
      processForm.processingNotes
    )
    ElMessage.success('处理成功')
    processDialogVisible.value = false
    loadComplaints()
  } catch (error) {
    console.error('处理投诉失败:', error)
    ElMessage.error('处理投诉失败')
  } finally {
    submitting.value = false
  }
}

// 分页
const handleSizeChange = (size: number) => {
  pageSize.value = size
  loadComplaints()
}

const handleCurrentChange = (current: number) => {
  currentPage.value = current
  loadComplaints()
}

onMounted(() => {
  loadComplaints()
})
</script>

<style scoped>
.complaint-manage {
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

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.action-buttons {
  display: flex;
  gap: 8px;
  align-items: center;
  white-space: nowrap;
}

.pagination {
  margin-top: 24px;
  display: flex;
  justify-content: flex-end;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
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
