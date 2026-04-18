<template>
  <div class="skill-exchange-manage">
    <el-card class="search-card">
      <div class="search-form">
        <el-input
          v-model="searchForm.keyword"
          placeholder="搜索标题或描述"
          clearable
          style="width: 250px"
          @keyup.enter="handleSearch"
        />
        <el-select v-model="searchForm.status" placeholder="状态" clearable style="width: 150px">
          <el-option label="全部" :value="null" />
          <el-option label="待审核" :value="0" />
          <el-option label="已发布" :value="1" />
          <el-option label="进行中" :value="2" />
          <el-option label="已完成" :value="3" />
          <el-option label="已评价" :value="4" />
          <el-option label="已关闭" :value="5" />
        </el-select>
        <el-button type="primary" @click="handleSearch">搜索</el-button>
        <el-button @click="resetSearch">重置</el-button>
      </div>
    </el-card>

    <el-card class="table-card">
      <el-table :data="tableData" stripe v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="title" label="标题" min-width="150" show-overflow-tooltip />
        <el-table-column label="我会的技能" min-width="120" show-overflow-tooltip>
          <template #default="{ row }">
            <span>{{ row.iCan || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="我想学习" min-width="120" show-overflow-tooltip>
          <template #default="{ row }">
            <span>{{ row.iWant || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="city" label="城市" width="100" />
        <el-table-column label="学习方式" width="100">
          <template #default="{ row }">
            {{ getLearnTypeText(row.learnType) }}
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ getStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="viewCount" label="浏览量" width="80" />
        <el-table-column prop="applyCount" label="申请数" width="80" />
        <el-table-column label="发布时间" width="180">
          <template #default="{ row }">
            {{ formatDate(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="280" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="handleView(row)">查看</el-button>
            <el-dropdown @command="(status: string) => handleUpdateStatus(row, status)">
              <el-button size="small">
                变更状态
                <el-icon><ArrowDown /></el-icon>
              </el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="0" v-if="row.status !== 0">待审核</el-dropdown-item>
                  <el-dropdown-item command="1" v-if="row.status !== 1">发布</el-dropdown-item>
                  <el-dropdown-item command="2" v-if="row.status === 1">进行中</el-dropdown-item>
                  <el-dropdown-item command="3" v-if="row.status === 2">完成</el-dropdown-item>
                  <el-dropdown-item command="5" v-if="row.status !== 5">关闭</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
            <el-button type="danger" size="small" @click="handleDelete(row)">删除</el-button>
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
      title="技能交换详情"
      width="700px"
    >
      <el-descriptions v-if="currentDetail" :column="2" border>
        <el-descriptions-item label="ID" :span="2">{{ currentDetail.id }}</el-descriptions-item>
        <el-descriptions-item label="标题" :span="2">{{ currentDetail.title }}</el-descriptions-item>
        <el-descriptions-item label="我会的技能" :span="2">{{ currentDetail.iCan || '-' }}</el-descriptions-item>
        <el-descriptions-item label="我想学习" :span="2">{{ currentDetail.iWant || '-' }}</el-descriptions-item>
        <el-descriptions-item label="城市">{{ currentDetail.city }}</el-descriptions-item>
        <el-descriptions-item label="学习方式">{{ getLearnTypeText(currentDetail.learnType) }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusType(currentDetail.status)">{{ getStatusText(currentDetail.status) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="用户ID">{{ currentDetail.userId }}</el-descriptions-item>
        <el-descriptions-item label="浏览量">{{ currentDetail.viewCount }}</el-descriptions-item>
        <el-descriptions-item label="申请数">{{ currentDetail.applyCount }}</el-descriptions-item>
        <el-descriptions-item label="发布时间" :span="2">{{ formatDate(currentDetail.createTime) }}</el-descriptions-item>
        <el-descriptions-item label="描述" :span="2">{{ currentDetail.description || '-' }}</el-descriptions-item>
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
import { ArrowDown } from '@element-plus/icons-vue'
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
    0: '待审核',
    1: '已发布',
    2: '进行中',
    3: '已完成',
    4: '已评价',
    5: '已关闭'
  }
  return map[status] || '未知'
}

const getStatusType = (status: number) => {
  const map: Record<number, string> = {
    0: 'info',
    1: 'success',
    2: 'warning',
    3: '',
    4: '',
    5: 'danger'
  }
  return map[status] || 'info'
}

const getLearnTypeText = (learnType: number | string) => {
  const map: Record<string, string> = {
    '0': '线上',
    '1': '线下'
  }
  return map[String(learnType)] || '未知'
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

    const res = await skillExchangeApi.adminGetAllSkillExchanges(params)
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

const handleUpdateStatus = async (row: any, status: string) => {
  await ElMessageBox.confirm('确定要变更状态吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  })
  try {
    await skillExchangeApi.adminUpdateSkillExchangeStatus(row.id, parseInt(status))
    ElMessage.success('状态更新成功')
    loadData()
  } catch (error) {
    console.error('更新状态失败:', error)
    ElMessage.error('更新状态失败')
  }
}

const handleDelete = async (row: any) => {
  await ElMessageBox.confirm('确定要删除这个技能交换吗？删除后不可恢复！', '警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  })
  try {
    await skillExchangeApi.adminDeleteSkillExchange(row.id)
    ElMessage.success('删除成功')
    loadData()
  } catch (error) {
    console.error('删除失败:', error)
    ElMessage.error('删除失败')
  }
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

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.skill-exchange-manage {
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
