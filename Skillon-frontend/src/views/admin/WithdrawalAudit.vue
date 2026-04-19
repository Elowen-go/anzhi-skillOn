<template>
  <div class="withdrawal-audit">
    <h1 class="page-title">提现审核</h1>

    <!-- 搜索和筛选 -->
    <el-card class="search-card">
      <el-form :model="searchForm" class="search-form">
        <div class="search-row">
          <el-form-item label="商家名称" class="form-item">
            <el-input v-model="searchForm.merchantName" placeholder="请输入商家名称" clearable />
          </el-form-item>
          <el-form-item label="状态" class="form-item">
            <el-select v-model="searchForm.status" placeholder="请选择状态" clearable>
              <el-option label="全部" :value="null" />
              <el-option label="待处理" :value="0" />
              <el-option label="处理中" :value="1" />
              <el-option label="已完成" :value="2" />
              <el-option label="已拒绝" :value="3" />
            </el-select>
          </el-form-item>
        </div>
        <div class="search-actions">
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="resetForm">重置</el-button>
        </div>
      </el-form>
    </el-card>

    <!-- 提现申请列表 -->
    <el-card class="list-card">
      <template #header>
        <div class="card-header">
          <span>提现申请列表</span>
          <el-badge :value="pendingCount" type="danger" v-if="pendingCount > 0">
            <span style="margin-left: 8px;">待处理</span>
          </el-badge>
        </div>
      </template>

      <el-table :data="paginatedList" stripe style="width: 100%" v-loading="loading">
        <el-table-column type="index" label="序号" width="80"></el-table-column>
        <el-table-column prop="id" label="申请ID" width="100"></el-table-column>
        <el-table-column prop="merchantName" label="商家名称" width="150"></el-table-column>
        <el-table-column prop="amount" label="提现金额" width="120">
          <template #default="scope">
            <span class="text-danger">¥{{ scope.row.amount?.toFixed(2) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="bankName" label="银行名称" width="120"></el-table-column>
        <el-table-column prop="bankAccount" label="银行账号" width="180">
          <template #default="scope">
            {{ maskAccount(scope.row.bankAccount) }}
          </template>
        </el-table-column>
        <el-table-column prop="accountName" label="账户名称" width="120"></el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="申请时间" width="180"></el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="scope">
            <div class="action-buttons">
              <el-button type="primary" size="small" @click="handleView(scope.row)">
                查看
              </el-button>
              <el-button
                v-if="scope.row.status === 0"
                type="success"
                size="small"
                @click="handleApprove(scope.row)"
              >
                通过
              </el-button>
              <el-button
                v-if="scope.row.status === 0"
                type="danger"
                size="small"
                @click="handleReject(scope.row)"
              >
                拒绝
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

    <!-- 查看详情对话框 -->
    <el-dialog
      v-model="viewDialogVisible"
      title="提现申请详情"
      width="600px"
    >
      <el-descriptions :column="2" border v-if="currentApply">
        <el-descriptions-item label="申请ID">{{ currentApply.id }}</el-descriptions-item>
        <el-descriptions-item label="商家名称">{{ currentApply.merchantName }}</el-descriptions-item>
        <el-descriptions-item label="提现金额">
          <span class="text-danger">¥{{ currentApply.amount?.toFixed(2) }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="银行名称">{{ currentApply.bankName }}</el-descriptions-item>
        <el-descriptions-item label="银行账号">{{ currentApply.bankAccount }}</el-descriptions-item>
        <el-descriptions-item label="账户名称">{{ currentApply.accountName }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusType(currentApply.status)">
            {{ getStatusText(currentApply.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="申请时间">{{ currentApply.createTime }}</el-descriptions-item>
        <el-descriptions-item label="商家备注" :span="2">
          <div v-if="currentApply.remark" style="white-space: pre-wrap;">{{ currentApply.remark }}</div>
          <span v-else style="color: #999;">暂无</span>
        </el-descriptions-item>
        <el-descriptions-item label="处理备注" :span="2">
          <div v-if="currentApply.processingNotes" style="white-space: pre-wrap;">{{ currentApply.processingNotes }}</div>
          <span v-else style="color: #999;">暂无</span>
        </el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="viewDialogVisible = false">关闭</el-button>
          <el-button
            v-if="currentApply && currentApply.status === 0"
            type="success"
            @click="handleApprove(currentApply)"
          >
            通过
          </el-button>
          <el-button
            v-if="currentApply && currentApply.status === 0"
            type="danger"
            @click="handleReject(currentApply)"
          >
            拒绝
          </el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 拒绝原因对话框 -->
    <el-dialog
      v-model="rejectDialogVisible"
      title="拒绝提现申请"
      width="500px"
    >
      <el-form :model="rejectForm" label-width="100px">
        <el-form-item label="拒绝原因" required>
          <el-input
            v-model="rejectForm.reason"
            type="textarea"
            :rows="4"
            placeholder="请输入拒绝原因"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="rejectDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitReject" :loading="submitting">提交</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { withdrawalApi } from '../../api/withdrawal'

const loading = ref(false)
const submitting = ref(false)

// 搜索表单
const searchForm = reactive({
  merchantName: '',
  status: null as number | null
})

// 提现申请列表
const withdrawalList = ref<any[]>([])
const pendingCount = ref(0)

// 分页
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 对话框
const viewDialogVisible = ref(false)
const rejectDialogVisible = ref(false)
const currentApply = ref<any>(null)

// 拒绝表单
const rejectForm = reactive({
  reason: ''
})

// 加载提现申请列表
const loadWithdrawalList = async () => {
  loading.value = true
  try {
    const response: any = await withdrawalApi.getAllWithdrawalApplies()
    let list = response.data || []

    // 计算待处理数量
    pendingCount.value = list.filter((item: any) => item.status === 0).length

    // 根据搜索条件过滤
    if (searchForm.merchantName) {
      list = list.filter((item: any) =>
        item.merchantName?.toLowerCase().includes(searchForm.merchantName.toLowerCase())
      )
    }

    if (searchForm.status !== null) {
      list = list.filter((item: any) => item.status === searchForm.status)
    }

    total.value = list.length

    // 保存原始列表
    withdrawalList.value = list
  } catch (error) {
    console.error('加载提现申请列表失败:', error)
    ElMessage.error('加载提现申请列表失败')
  } finally {
    loading.value = false
  }
}

// 分页后的列表
const paginatedList = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  const end = start + pageSize.value
  return withdrawalList.value.slice(start, end)
})

// 获取状态文本
const getStatusText = (status: number) => {
  const statusMap: Record<number, string> = {
    0: '待处理',
    1: '处理中',
    2: '已完成',
    3: '已拒绝'
  }
  return statusMap[status] || '未知'
}

// 获取状态类型
const getStatusType = (status: number) => {
  const typeMap: Record<number, string> = {
    0: 'warning',
    1: 'primary',
    2: 'success',
    3: 'danger'
  }
  return typeMap[status] || 'info'
}

// 掩码银行账号
const maskAccount = (account: string) => {
  if (!account) return ''
  if (account.length <= 4) return account
  return '****' + account.slice(-4)
}

// 搜索
const handleSearch = () => {
  currentPage.value = 1
  loadWithdrawalList()
}

// 重置
const resetForm = () => {
  searchForm.merchantName = ''
  searchForm.status = null
  currentPage.value = 1
  loadWithdrawalList()
}

// 查看
const handleView = (row: any) => {
  currentApply.value = row
  viewDialogVisible.value = true
}

// 通过
const handleApprove = (row: any) => {
  ElMessageBox.confirm('确定要通过该提现申请吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await withdrawalApi.processWithdrawalApply(row.id, 2, '审核通过')
      ElMessage.success('操作成功')
      viewDialogVisible.value = false
      loadWithdrawalList()
    } catch (error) {
      console.error('操作失败:', error)
      ElMessage.error('操作失败')
    }
  }).catch(() => {})
}

// 拒绝
const handleReject = (row: any) => {
  currentApply.value = row
  rejectForm.reason = ''
  rejectDialogVisible.value = true
}

// 提交拒绝
const submitReject = async () => {
  if (!rejectForm.reason) {
    ElMessage.warning('请输入拒绝原因')
    return
  }

  submitting.value = true
  try {
    await withdrawalApi.processWithdrawalApply(currentApply.value.id, 3, rejectForm.reason)
    ElMessage.success('操作成功')
    rejectDialogVisible.value = false
    viewDialogVisible.value = false
    loadWithdrawalList()
  } catch (error) {
    console.error('操作失败:', error)
    ElMessage.error('操作失败')
  } finally {
    submitting.value = false
  }
}

// 分页
const handleSizeChange = (size: number) => {
  pageSize.value = size
  loadWithdrawalList()
}

const handleCurrentChange = (current: number) => {
  currentPage.value = current
  loadWithdrawalList()
}

onMounted(() => {
  loadWithdrawalList()
})
</script>

<style scoped>
.withdrawal-audit {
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

.form-item {
  flex: 1;
  min-width: 200px;
  margin-bottom: 0;
}

.search-actions {
  display: flex;
  align-items: center;
  gap: 12px;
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

.text-danger {
  color: #f56c6c;
  font-weight: bold;
}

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