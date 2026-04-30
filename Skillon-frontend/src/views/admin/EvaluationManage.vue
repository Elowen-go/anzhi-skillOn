<template>
  <div class="evaluation-manage">
    <h1 class="page-title">评价管理</h1>
    
    <!-- 搜索和筛选 -->
    <el-card class="search-card">
      <el-form :model="searchForm" class="search-form">
        <div class="search-row">
          <el-form-item label="服务名称" class="form-item">
            <el-input v-model="searchForm.serviceName" placeholder="请输入服务名称" />
          </el-form-item>
          <el-form-item label="用户" class="form-item">
            <el-input v-model="searchForm.username" placeholder="请输入用户名" />
          </el-form-item>
        </div>
        <div class="search-row">
          <el-form-item label="商家" class="form-item">
            <el-input v-model="searchForm.merchantName" placeholder="请输入商家名称" />
          </el-form-item>
          <el-form-item label="评分" class="form-item">
            <el-select v-model="searchForm.score" placeholder="请选择评分">
              <el-option label="全部" value="" />
              <el-option label="5星" value="5" />
              <el-option label="4星" value="4" />
              <el-option label="3星" value="3" />
              <el-option label="2星" value="2" />
              <el-option label="1星" value="1" />
            </el-select>
          </el-form-item>
        </div>
        <div class="search-actions">
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="resetForm">重置</el-button>
        </div>
      </el-form>
    </el-card>
    
    <!-- 评价列表 -->
    <el-card class="list-card">
      <template #header>
        <div class="card-header">
          <span>评价列表</span>
        </div>
      </template>
      
      <el-table :data="paginatedEvaluationList" stripe style="width: 100%" v-loading="loading">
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
        <el-table-column prop="content" label="评价内容" show-overflow-tooltip>
          <template #default="scope">
            <div v-if="scope.row.images && scope.row.images.length > 0" class="evaluation-images">
              <el-image
                v-for="(img, idx) in scope.row.images"
                :key="idx"
                :src="getImageUrl(img)"
                fit="cover"
                style="width: 60px; height: 60px; margin-right: 8px;"
                :preview-src-list="scope.row.images.map(getImageUrl)"
              ></el-image>
            </div>
            <div>{{ scope.row.content }}</div>
          </template>
        </el-table-column>
        <el-table-column prop="merchantReply" label="商家回复" show-overflow-tooltip>
          <template #default="scope">
            <span v-if="scope.row.merchantReply" :style="{ color: '#666' }">{{ scope.row.merchantReply }}</span>
            <span v-else style="color: #999">暂无回复</span>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="评价时间" width="180"></el-table-column>
        <el-table-column label="操作" width="160">
          <template #default="scope">
            <div class="action-buttons">
              <el-button type="primary" size="small" @click="handleView(scope.row)">
                查看
              </el-button>
              <el-button type="danger" size="small" @click="handleDelete(scope.row)">
                删除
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

    <!-- 查看评价详情对话框 -->
    <el-dialog
      v-model="detailDialogVisible"
      title="评价详情"
      width="600px"
    >
      <el-descriptions :column="1" border v-if="currentEvaluation">
        <el-descriptions-item label="评价ID">{{ currentEvaluation.id }}</el-descriptions-item>
        <el-descriptions-item label="服务名称">{{ currentEvaluation.serviceName }}</el-descriptions-item>
        <el-descriptions-item label="用户">{{ currentEvaluation.username }}</el-descriptions-item>
        <el-descriptions-item label="商家">{{ currentEvaluation.merchantName }}</el-descriptions-item>
        <el-descriptions-item label="评分">
          <el-rate v-model="currentEvaluation.score" disabled :max="5" />
        </el-descriptions-item>
        <el-descriptions-item label="评价内容" :span="1">
          <div v-if="currentEvaluation.images && currentEvaluation.images.length > 0" style="margin-bottom: 8px;">
            <el-image
              v-for="(img, idx) in currentEvaluation.images"
              :key="idx"
              :src="getImageUrl(img)"
              fit="cover"
              style="width: 80px; height: 80px; margin-right: 10px;"
              :preview-src-list="currentEvaluation.images.map(getImageUrl)"
            ></el-image>
          </div>
          {{ currentEvaluation.content || '无内容' }}
        </el-descriptions-item>
        <el-descriptions-item label="商家回复">{{ currentEvaluation.merchantReply || '暂无回复' }}</el-descriptions-item>
        <el-descriptions-item label="评价时间">{{ currentEvaluation.createTime }}</el-descriptions-item>
        <el-descriptions-item label="回复时间">{{ currentEvaluation.replyTime || '暂无' }}</el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="detailDialogVisible = false">关闭</el-button>
          <el-button type="danger" @click="handleDelete(currentEvaluation)" v-if="currentEvaluation">
            删除
          </el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { evaluationApi } from '../../api/evaluation'
import { getImageUrl } from '../../utils/url'

const loading = ref(false)

// 搜索表单
const searchForm = reactive({
  serviceName: '',
  username: '',
  merchantName: '',
  score: ''
})

// 评价列表
const evaluationList = ref<any[]>([])
const allEvaluations = ref<any[]>([])

// 分页
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 详情对话框
const detailDialogVisible = ref(false)
const currentEvaluation = ref<any>(null)

// 加载评价列表
const loadEvaluations = async () => {
  loading.value = true
  try {
    const params: any = {
      page: currentPage.value,
      size: pageSize.value
    }
    
    if (searchForm.score !== '') {
      params.rating = parseInt(searchForm.score)
    }
    
    const response: any = await evaluationApi.getAllEvaluations(
      params.page,
      params.size,
      params.rating
    )
    
    const evaluations = response.data?.list || response.data || []
    allEvaluations.value = evaluations
    
    // 处理评价图片字符串转数组
    const processedEvaluations = evaluations.map((evalItem: any) => ({
      ...evalItem,
      images: evalItem.images ? (typeof evalItem.images === 'string' ? evalItem.images.split(',') : evalItem.images) : []
    }))
    
    allEvaluations.value = processedEvaluations
    
    // 本地筛选
    let filteredEvaluations = [...processedEvaluations]
    
    if (searchForm.serviceName) {
      filteredEvaluations = filteredEvaluations.filter(evalItem => 
        evalItem.serviceName?.toLowerCase().includes(searchForm.serviceName.toLowerCase())
      )
    }
    
    if (searchForm.username) {
      filteredEvaluations = filteredEvaluations.filter(evalItem => 
        evalItem.username?.toLowerCase().includes(searchForm.username.toLowerCase())
      )
    }
    
    if (searchForm.merchantName) {
      filteredEvaluations = filteredEvaluations.filter(evalItem => 
        evalItem.merchantName?.toLowerCase().includes(searchForm.merchantName.toLowerCase())
      )
    }
    
    evaluationList.value = filteredEvaluations
    total.value = filteredEvaluations.length || (response.data?.total || 0)
  } catch (error) {
    ElMessage.error('加载评价列表失败')
  } finally {
    loading.value = false
  }
}

// 分页后的评价列表
const paginatedEvaluationList = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  const end = start + pageSize.value
  return evaluationList.value.slice(start, end)
})

// 搜索
const handleSearch = () => {
  currentPage.value = 1
  loadEvaluations()
}

// 重置
const resetForm = () => {
  searchForm.serviceName = ''
  searchForm.username = ''
  searchForm.merchantName = ''
  searchForm.score = ''
  currentPage.value = 1
  loadEvaluations()
}

// 查看
const handleView = (row: any) => {
  currentEvaluation.value = row
  detailDialogVisible.value = true
}

// 删除
const handleDelete = (row: any) => {
  ElMessageBox.confirm('确定要删除这个评价吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await evaluationApi.deleteEvaluation(row.id)
      ElMessage.success('删除成功')
      detailDialogVisible.value = false
      loadEvaluations()
    } catch (error) {
      ElMessage.error('删除失败')
    }
  }).catch(() => {
    // 取消删除
    ElMessage.info('已取消删除')
  })
}

// 分页
const handleSizeChange = (size: number) => {
  pageSize.value = size
  loadEvaluations()
}

const handleCurrentChange = (current: number) => {
  currentPage.value = current
  loadEvaluations()
}

onMounted(() => {
  loadEvaluations()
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

.score {
  display: flex;
  align-items: center;
  justify-content: center;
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