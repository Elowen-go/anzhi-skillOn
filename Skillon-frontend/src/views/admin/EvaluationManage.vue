<template>
  <div class="evaluation-manage">
    <h1 class="page-title">评价管理</h1>
    
    <!-- 搜索和筛选 -->
    <el-card class="search-card">
      <el-form :model="searchForm" layout="inline">
        <el-form-item label="服务名称">
          <el-input v-model="searchForm.serviceName" placeholder="请输入服务名称" />
        </el-form-item>
        <el-form-item label="用户">
          <el-input v-model="searchForm.username" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item label="商家">
          <el-input v-model="searchForm.merchantName" placeholder="请输入商家名称" />
        </el-form-item>
        <el-form-item label="评分">
          <el-select v-model="searchForm.score" placeholder="请选择评分">
            <el-option label="全部" value="" />
            <el-option label="5星" value="5" />
            <el-option label="4星" value="4" />
            <el-option label="3星" value="3" />
            <el-option label="2星" value="2" />
            <el-option label="1星" value="1" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="resetForm">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>
    
    <!-- 评价列表 -->
    <el-card class="list-card">
      <template #header>
        <div class="card-header">
          <span>评价列表</span>
        </div>
      </template>
      
      <el-table :data="evaluationList" stripe style="width: 100%">
        <el-table-column type="index" label="序号" width="80"></el-table-column>
        <el-table-column prop="id" label="评价ID" width="100"></el-table-column>
        <el-table-column prop="serviceName" label="服务名称"></el-table-column>
        <el-table-column prop="username" label="用户" width="120"></el-table-column>
        <el-table-column prop="merchantName" label="商家" width="120"></el-table-column>
        <el-table-column prop="score" label="评分" width="100" align="center">
          <template #default="scope">
            <div class="score">
              <el-rate v-model="scope.row.score" disabled :max="5" />
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="content" label="评价内容"></el-table-column>
        <el-table-column prop="createTime" label="评价时间" width="180"></el-table-column>
        <el-table-column label="操作" width="120">
          <template #default="scope">
            <el-button type="primary" size="small" @click="handleView(scope.row)">
              查看
            </el-button>
            <el-button type="danger" size="small" @click="handleDelete(scope.row.id)">
              删除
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
  serviceName: '',
  username: '',
  merchantName: '',
  score: ''
})

// 评价列表
const evaluationList = ref([
  {
    id: 1,
    serviceName: 'Java编程辅导',
    username: 'user1',
    merchantName: '编程学院',
    score: 5,
    content: '老师很专业，讲解很详细，非常满意！',
    createTime: '2026-04-12 10:30:00'
  },
  {
    id: 2,
    serviceName: 'UI设计服务',
    username: 'user2',
    merchantName: '设计工作室',
    score: 4,
    content: '设计效果不错，沟通也很顺畅。',
    createTime: '2026-04-12 09:15:00'
  },
  {
    id: 3,
    serviceName: '英语口语培训',
    username: 'user3',
    merchantName: '语言培训中心',
    score: 3,
    content: '课程内容还可以，希望能更系统一些。',
    createTime: '2026-04-12 08:45:00'
  }
])

// 分页
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(3)

// 搜索
const handleSearch = () => {
  console.log('搜索:', searchForm)
  // 模拟搜索
}

// 重置
const resetForm = () => {
  searchForm.serviceName = ''
  searchForm.username = ''
  searchForm.merchantName = ''
  searchForm.score = ''
}

// 查看
const handleView = (row: any) => {
  console.log('查看评价:', row)
  // 跳转到评价详情页
}

// 删除
const handleDelete = (_id: number) => {
  ElMessageBox.confirm('确定要删除这个评价吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    // 模拟删除
    ElMessage.success('删除成功')
  }).catch(() => {
    // 取消删除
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
  console.log('EvaluationManage loaded')
})
</script>

<style scoped>
.evaluation-manage {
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

.score {
  display: flex;
  align-items: center;
  justify-content: center;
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