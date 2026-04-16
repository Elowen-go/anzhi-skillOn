<template>
  <div class="complaint-manage">
    <h1 class="page-title">投诉管理</h1>
    
    <!-- 搜索和筛选 -->
    <el-card class="search-card">
      <el-form :model="searchForm" layout="inline">
        <el-form-item label="投诉人">
          <el-input v-model="searchForm.complainant" placeholder="请输入投诉人" />
        </el-form-item>
        <el-form-item label="被投诉人">
          <el-input v-model="searchForm.defendant" placeholder="请输入被投诉人" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态">
            <el-option label="全部" value="" />
            <el-option label="待处理" value="0" />
            <el-option label="处理中" value="1" />
            <el-option label="已处理" value="2" />
            <el-option label="已关闭" value="3" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="resetForm">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>
    
    <!-- 投诉列表 -->
    <el-card class="list-card">
      <template #header>
        <div class="card-header">
          <span>投诉列表</span>
        </div>
      </template>
      
      <el-table :data="complaintList" stripe style="width: 100%">
        <el-table-column type="index" label="序号" width="80"></el-table-column>
        <el-table-column prop="id" label="投诉ID" width="100"></el-table-column>
        <el-table-column prop="complainant" label="投诉人" width="120"></el-table-column>
        <el-table-column prop="defendant" label="被投诉人" width="120"></el-table-column>
        <el-table-column prop="type" label="投诉类型" width="120">
          <template #default="scope">
            <el-tag :type="getTypeType(scope.row.type)">
              {{ getTypeText(scope.row.type) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="reason" label="投诉原因"></el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="投诉时间" width="180"></el-table-column>
        <el-table-column label="操作" width="200">
          <template #default="scope">
            <el-button type="primary" size="small" @click="handleView(scope.row)">
              查看
            </el-button>
            <el-button type="info" size="small" @click="handleProcess(scope.row)">
              处理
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

// 搜索表单
const searchForm = reactive({
  complainant: '',
  defendant: '',
  status: ''
})

// 投诉列表
const complaintList = ref([
  {
    id: 1,
    complainant: 'user1',
    defendant: 'merchant1',
    type: 0,
    reason: '服务质量问题',
    status: 0,
    createTime: '2026-04-12 10:30:00'
  },
  {
    id: 2,
    complainant: 'user2',
    defendant: 'merchant2',
    type: 1,
    reason: '退款问题',
    status: 1,
    createTime: '2026-04-12 09:15:00'
  },
  {
    id: 3,
    complainant: 'user3',
    defendant: 'merchant3',
    type: 2,
    reason: '虚假宣传',
    status: 2,
    createTime: '2026-04-12 08:45:00'
  }
])

// 分页
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(3)

// 获取投诉类型文本
const getTypeText = (type: number) => {
  const typeMap: Record<number, string> = {
    0: '服务质量',
    1: '退款问题',
    2: '虚假宣传',
    3: '其他'
  }
  return typeMap[type] || '未知'
}

// 获取投诉类型样式
const getTypeType = (type: number) => {
  const typeMap: Record<number, string> = {
    0: 'danger',
    1: 'warning',
    2: 'primary',
    3: 'info'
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
  console.log('搜索:', searchForm)
  // 模拟搜索
}

// 重置
const resetForm = () => {
  searchForm.complainant = ''
  searchForm.defendant = ''
  searchForm.status = ''
}

// 查看
const handleView = (row: any) => {
  console.log('查看投诉:', row)
  // 跳转到投诉详情页
}

// 处理
const handleProcess = (row: any) => {
  console.log('处理投诉:', row)
  // 跳转到投诉处理页面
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
  console.log('ComplaintManage loaded')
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