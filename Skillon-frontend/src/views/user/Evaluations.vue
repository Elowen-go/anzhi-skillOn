<template>
  <div class="evaluations-container">
    <el-card class="filter-card">
      <div class="filter-header">
        <h2>评价管理</h2>
      </div>
      <div class="filter-content">
        <el-select
          v-model="evaluationType"
          placeholder="评价类型"
          class="type-select"
        >
          <el-option label="全部" value="all" />
          <el-option label="我收到的评价" value="received" />
          <el-option label="我发出的评价" value="sent" />
        </el-select>
        <el-select
          v-model="serviceType"
          placeholder="服务类型"
          class="service-select"
        >
          <el-option label="全部" value="all" />
          <el-option label="购买服务" value="service" />
          <el-option label="技能交换" value="skill" />
        </el-select>
        <el-select
          v-model="rating"
          placeholder="评分"
          class="rating-select"
        >
          <el-option label="全部" value="all" />
          <el-option label="5星" value="5" />
          <el-option label="4星" value="4" />
          <el-option label="3星" value="3" />
          <el-option label="2星" value="2" />
          <el-option label="1星" value="1" />
        </el-select>
        <el-button type="primary" @click="searchEvaluations">
          <el-icon><Search /></el-icon>
          搜索
        </el-button>
      </div>
    </el-card>

    <el-card class="evaluations-card">
      <template #header>
        <div class="card-header">
          <h3>评价列表</h3>
        </div>
      </template>

      <el-table
        :data="filteredEvaluations"
        style="width: 100%"
        stripe
      >
        <el-table-column prop="id" label="评价编号" width="180" />
        <el-table-column label="评价类型" width="120">
          <template #default="scope">
            <el-tag :type="scope.row.type === 'received' ? 'primary' : 'success'">
              {{ scope.row.type === 'received' ? '收到的' : '发出的' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="serviceTitle" label="服务名称" min-width="200" />
        <el-table-column label="评分" width="100">
          <template #default="scope">
            <div class="rating-stars">
              <el-rate
                v-model="scope.row.rating"
                disabled
                show-score
                text-color="#ff9900"
              />
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="comment" label="评价内容" min-width="300" />
        <el-table-column prop="createdAt" label="评价时间" width="180" />
        <el-table-column label="操作" width="150">
          <template #default="scope">
            <el-button
              type="primary"
              size="small"
              @click="viewEvaluationDetail(scope.row.id)"
            >
              查看详情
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
          :total="totalEvaluations"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>
  </div>
</template>

<script lang="ts" setup>
import { ref, computed } from 'vue'
import { Search } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

// 筛选条件
const evaluationType = ref('all')
const serviceType = ref('all')
const rating = ref('all')

// 分页
const currentPage = ref(1)
const pageSize = ref(10)
const totalEvaluations = ref(50)

// 评价数据
const evaluations = ref([
  {
    id: 'EVAL20240115001',
    type: 'received',
    serviceTitle: '前端开发服务',
    serviceType: 'service',
    rating: 5,
    comment: '服务非常好，技术专业，沟通顺畅，按时完成任务。',
    createdAt: '2024-01-15 10:30:00'
  },
  {
    id: 'EVAL20240114002',
    type: 'received',
    serviceTitle: '网站设计服务',
    serviceType: 'service',
    rating: 4,
    comment: '设计效果不错，有一些小细节需要调整。',
    createdAt: '2024-01-14 14:20:00'
  },
  {
    id: 'EVAL20240113003',
    type: 'sent',
    serviceTitle: '后端开发服务',
    serviceType: 'service',
    rating: 5,
    comment: '技术非常专业，解决问题速度快，服务态度好。',
    createdAt: '2024-01-13 09:15:00'
  },
  {
    id: 'EVAL20240112004',
    type: 'received',
    serviceTitle: '前端开发技能交换',
    serviceType: 'skill',
    rating: 5,
    comment: '技能交换非常愉快，学到了很多知识。',
    createdAt: '2024-01-12 16:45:00'
  },
  {
    id: 'EVAL20240111005',
    type: 'sent',
    serviceTitle: 'UI设计技能交换',
    serviceType: 'skill',
    rating: 4,
    comment: '设计技巧分享很实用，收获很大。',
    createdAt: '2024-01-11 11:20:00'
  }
])

// 筛选后的评价列表
const filteredEvaluations = computed(() => {
  let result = [...evaluations.value]
  
  // 评价类型筛选
  if (evaluationType.value !== 'all') {
    result = result.filter(evaluation => evaluation.type === evaluationType.value)
  }
  
  // 服务类型筛选
  if (serviceType.value !== 'all') {
    result = result.filter(evaluation => evaluation.serviceType === serviceType.value)
  }
  
  // 评分筛选
  if (rating.value !== 'all') {
    result = result.filter(evaluation => evaluation.rating === parseInt(rating.value))
  }
  
  // 分页
  const start = (currentPage.value - 1) * pageSize.value
  const end = start + pageSize.value
  return result.slice(start, end)
})

// 搜索评价
const searchEvaluations = () => {
  // 这里可以实现搜索评价的逻辑
  console.log('搜索评价')
  ElMessage.success('搜索功能开发中')
}

// 查看评价详情
const viewEvaluationDetail = (id: string) => {
  // 这里可以实现查看评价详情的逻辑
  console.log('查看评价详情:', id)
  ElMessage.success('查看评价详情功能开发中')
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
.evaluations-container {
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

.type-select,
.service-select,
.rating-select {
  width: 150px;
}

.evaluations-card {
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

.rating-stars {
  display: flex;
  align-items: center;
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
  
  .type-select,
  .service-select,
  .rating-select {
    width: 100%;
  }
}
</style>