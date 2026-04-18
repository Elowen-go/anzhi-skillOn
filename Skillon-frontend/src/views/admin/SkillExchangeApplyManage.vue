<template>
  <div class="skill-exchange-apply-manage">
    <el-card class="search-card">
      <div class="search-form">
        <el-input
          v-model="searchForm.keyword"
          placeholder="搜索申请说明"
          clearable
          style="width: 250px"
          @keyup.enter="handleSearch"
        />
        <el-select v-model="searchForm.status" placeholder="状态" clearable style="width: 150px">
          <el-option label="全部" :value="null" />
          <el-option label="待处理" :value="0" />
          <el-option label="已接受" :value="1" />
          <el-option label="已拒绝" :value="2" />
          <el-option label="已撤回" :value="3" />
        </el-select>
        <el-button type="primary" @click="handleSearch">搜索</el-button>
        <el-button @click="resetSearch">重置</el-button>
      </div>
    </el-card>

    <el-card class="table-card">
      <el-table :data="tableData" stripe v-loading="loading">
        <el-table-column prop="id" label="申请ID" width="100" />
        <el-table-column prop="skillExchangeId" label="技能交换ID" width="120" />
        <el-table-column prop="applicantId" label="申请人ID" width="120" />
        <el-table-column label="申请说明" min-width="200" show-overflow-tooltip>
          <template #default="{ row }">
            {{ row.applyDescription || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ getStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="申请时间" width="180">
          <template #default="{ row }">
            {{ formatDate(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="更新时间" width="180">
          <template #default="{ row }">
            {{ formatDate(row.updateTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="300" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="handleView(row)">查看</el-button>
            <el-button type="success" size="small" @click="handleAccept(row)" v-if="row.status === 0">接受</el-button>
            <el-button type="warning" size="small" @click="handleReject(row)" v-if="row.status === 0">拒绝</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.size"
        :total="pagination.total"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
        class="pagination"
      />
    </el-card>

    <!-- 详情对话框 -->
    <el-dialog
      v-model="detailDialogVisible"
      title="申请详情"
      width="600px"
    >
      <el-descriptions v-if="currentDetail" :column="1" border>
        <el-descriptions-item label="申请ID">{{ currentDetail.id }}</el-descriptions-item>
        <el-descriptions-item label="技能交换ID">{{ currentDetail.skillExchangeId }}</el-descriptions-item>
        <el-descriptions-item label="申请人ID">{{ currentDetail.applicantId }}</el-descriptions-item>
        <el-descriptions-item label="申请说明">{{ currentDetail.applyDescription || '-' }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusType(currentDetail.status)">{{ getStatusText(currentDetail.status) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="申请时间">{{ formatDate(currentDetail.createTime) }}</el-descriptions-item>
        <el-descriptions-item label="更新时间">{{ formatDate(currentDetail.updateTime) }}</el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button @click="detailDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { skillExchangeApi } from '../../api/skillexchange'

const loading = ref(false)
const tableData = ref<any[]>([])
const detailDialogVisible = ref(false)
const currentDetail = ref<any>(null)

const searchForm = reactive({
  keyword: '',
  status: null as number | null
})

const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

const getStatusText = (status: number) => {
  const map: Record<number, string> = {
    0: '待处理',
    1: '已接受',
    2: '已拒绝',
    3: '已撤回'
  }
  return map[status] || '未知'
}

const getStatusType = (status: number) => {
  const map: Record<number, string> = {
    0: 'warning',
    1: 'success',
    2: 'danger',
    3: 'info'
  }
  return map[status] || 'info'
}

const formatDate = (dateStr: string) => {
  if (!dateStr) return '-'
  const date = new Date(dateStr)
  return date.toLocaleString('zh-CN')
}

const loadData = async () => {
  loading.value = true
  try {
    const params: any = {
      page: pagination.page,
      size: pagination.size
    }
    if (searchForm.keyword) params.keyword = searchForm.keyword
    if (searchForm.status !== null) params.status = searchForm.status

    const res = await skillExchangeApi.adminGetAllApplications(params)
    const data = res.data
    if (data) {
      tableData.value = data.records || data.data?.records || []
      pagination.total = data.total || data.data?.total || 0
    }
  } catch (error) {
    console.error('加载数据失败:', error)
    ElMessage.error('加载数据失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pagination.page = 1
  loadData()
}

const resetSearch = () => {
  searchForm.keyword = ''
  searchForm.status = null
  pagination.page = 1
  loadData()
}

const handleView = (row: any) => {
  currentDetail.value = { ...row }
  detailDialogVisible.value = true
}

const handleSizeChange = (size: number) => {
  pagination.size = size
  pagination.page = 1
  loadData()
}

const handleCurrentChange = (page: number) => {
  pagination.page = page
  loadData()
}

const handleAccept = async (row: any) => {
  try {
    await ElMessageBox.confirm('确定要接受这个申请吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await skillExchangeApi.adminAcceptApplication(row.id)
    ElMessage.success('接受成功')
    loadData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('接受失败:', error)
      ElMessage.error('接受失败')
    }
  }
}

const handleReject = async (row: any) => {
  try {
    await ElMessageBox.confirm('确定要拒绝这个申请吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await skillExchangeApi.adminRejectApplication(row.id)
    ElMessage.success('拒绝成功')
    loadData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('拒绝失败:', error)
      ElMessage.error('拒绝失败')
    }
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.skill-exchange-apply-manage {
  padding: 20px;
}

.search-card {
  margin-bottom: 20px;
}

.search-form {
  display: flex;
  gap: 12px;
  align-items: center;
}

.table-card {
  margin-bottom: 20px;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}
</style>
