<template>
  <div class="statistics">
    <h1 class="page-title">数据统计</h1>
    
    <!-- 概览卡片 -->
    <div class="overview-cards">
      <el-card class="overview-card">
        <div class="overview-content">
          <div class="overview-info">
            <div class="overview-number">{{ totalUsers }}</div>
            <div class="overview-label">总用户数</div>
          </div>
          <div class="overview-icon user-icon">
            <el-icon><User /></el-icon>
          </div>
        </div>
      </el-card>
      
      <el-card class="overview-card">
        <div class="overview-content">
          <div class="overview-info">
            <div class="overview-number">{{ totalMerchants }}</div>
            <div class="overview-label">总商家数</div>
          </div>
          <div class="overview-icon merchant-icon">
            <el-icon><Shop /></el-icon>
          </div>
        </div>
      </el-card>
      
      <el-card class="overview-card">
        <div class="overview-content">
          <div class="overview-info">
            <div class="overview-number">{{ totalServices }}</div>
            <div class="overview-label">总服务数</div>
          </div>
          <div class="overview-icon service-icon">
            <el-icon><Goods /></el-icon>
          </div>
        </div>
      </el-card>
      
      <el-card class="overview-card">
        <div class="overview-content">
          <div class="overview-info">
            <div class="overview-number">{{ totalOrders }}</div>
            <div class="overview-label">总订单数</div>
          </div>
          <div class="overview-icon order-icon">
            <el-icon><Ticket /></el-icon>
          </div>
        </div>
      </el-card>
      
      <el-card class="overview-card">
        <div class="overview-content">
          <div class="overview-info">
            <div class="overview-number">{{ totalRevenue }}</div>
            <div class="overview-label">总收入</div>
          </div>
          <div class="overview-icon revenue-icon">
            <el-icon><Money /></el-icon>
          </div>
        </div>
      </el-card>
    </div>
    
    <!-- 图表区域 -->
    <div class="charts">
      <el-card class="chart-card">
        <template #header>
          <div class="card-header">
            <span>订单趋势</span>
          </div>
        </template>
        <div class="chart-container">
          <div class="chart-placeholder">
            <el-icon class="chart-icon"><DataAnalysis /></el-icon>
            <p>订单趋势图表</p>
          </div>
        </div>
      </el-card>
      
      <el-card class="chart-card">
        <template #header>
          <div class="card-header">
            <span>服务分类分布</span>
          </div>
        </template>
        <div class="chart-container">
          <div class="chart-placeholder">
            <el-icon class="chart-icon"><PieChart /></el-icon>
            <p>服务分类分布图表</p>
          </div>
        </div>
      </el-card>
      
      <el-card class="chart-card">
        <template #header>
          <div class="card-header">
            <span>用户增长</span>
          </div>
        </template>
        <div class="chart-container">
          <div class="chart-placeholder">
            <el-icon class="chart-icon"><TrendCharts /></el-icon>
            <p>用户增长图表</p>
          </div>
        </div>
      </el-card>
      
      <el-card class="chart-card">
        <template #header>
          <div class="card-header">
            <span>商家入驻趋势</span>
          </div>
        </template>
        <div class="chart-container">
          <div class="chart-placeholder">
            <el-icon class="chart-icon"><Operation /></el-icon>
            <p>商家入驻趋势图表</p>
          </div>
        </div>
      </el-card>
    </div>
    
    <!-- 数据表格 -->
    <el-card class="data-card">
      <template #header>
        <div class="card-header">
          <span>热门服务</span>
        </div>
      </template>
      <el-table :data="hotServices" stripe style="width: 100%">
        <el-table-column type="index" label="序号" width="80"></el-table-column>
        <el-table-column prop="rank" label="排名" width="80" align="center"></el-table-column>
        <el-table-column prop="title" label="服务名称"></el-table-column>
        <el-table-column prop="merchantName" label="商家" width="150"></el-table-column>
        <el-table-column prop="price" label="价格" width="100" align="right">
          <template #default="scope">
            ¥{{ scope.row.price.toFixed(2) }}
          </template>
        </el-table-column>
        <el-table-column prop="orderCount" label="订单数" width="100" align="center"></el-table-column>
        <el-table-column prop="score" label="评分" width="100" align="center">
          <template #default="scope">
            <el-rate v-model="scope.row.score" disabled :max="5" />
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import {
  User,
  Shop,
  Goods,
  Ticket,
  Money,
  DataAnalysis,
  PieChart,
  TrendCharts,
  Operation
} from '@element-plus/icons-vue'

// 概览数据
const totalUsers = ref(1000)
const totalMerchants = ref(100)
const totalServices = ref(500)
const totalOrders = ref(2000)
const totalRevenue = ref('¥200,000')

// 热门服务
const hotServices = ref([
  {
    rank: 1,
    title: 'Java编程辅导',
    merchantName: '编程学院',
    price: 199.00,
    orderCount: 100,
    score: 5
  },
  {
    rank: 2,
    title: 'UI设计服务',
    merchantName: '设计工作室',
    price: 299.00,
    orderCount: 80,
    score: 4.8
  },
  {
    rank: 3,
    title: '英语口语培训',
    merchantName: '语言培训中心',
    price: 149.00,
    orderCount: 75,
    score: 4.5
  },
  {
    rank: 4,
    title: '前端开发辅导',
    merchantName: '编程学院',
    price: 249.00,
    orderCount: 60,
    score: 4.9
  },
  {
    rank: 5,
    title: '产品设计培训',
    merchantName: '设计工作室',
    price: 349.00,
    orderCount: 50,
    score: 4.6
  }
])

onMounted(() => {
  // 模拟数据加载
  console.log('Statistics loaded')
})
</script>

<style scoped>
.statistics {
  padding: 0;
}

.page-title {
  font-size: 24px;
  font-weight: bold;
  margin-bottom: 24px;
  color: #303133;
}

.overview-cards {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 24px;
  margin-bottom: 24px;
}

.overview-card {
  transition: all 0.3s;
}

.overview-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 10px 20px rgba(0, 0, 0, 0.1);
}

.overview-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.overview-info {
  flex: 1;
}

.overview-number {
  font-size: 24px;
  font-weight: bold;
  color: #303133;
  margin-bottom: 8px;
}

.overview-label {
  font-size: 14px;
  color: #909399;
}

.overview-icon {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
}

.user-icon {
  background-color: #e6f7ff;
  color: #1890ff;
}

.merchant-icon {
  background-color: #f6ffed;
  color: #52c41a;
}

.service-icon {
  background-color: #fff7e6;
  color: #fa8c16;
}

.order-icon {
  background-color: #fff0f0;
  color: #f5222d;
}

.revenue-icon {
  background-color: #f9f0ff;
  color: #722ed1;
}

.charts {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(400px, 1fr));
  gap: 24px;
  margin-bottom: 24px;
}

.chart-card {
  height: 300px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.chart-container {
  height: calc(100% - 48px);
  display: flex;
  align-items: center;
  justify-content: center;
}

.chart-placeholder {
  text-align: center;
  color: #909399;
}

.chart-icon {
  font-size: 48px;
  margin-bottom: 16px;
  opacity: 0.5;
}

.data-card {
  margin-bottom: 24px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .page-title {
    font-size: 20px;
  }
  
  .overview-cards {
    grid-template-columns: 1fr;
  }
  
  .charts {
    grid-template-columns: 1fr;
  }
  
  .chart-card {
    height: 250px;
  }
}
</style>