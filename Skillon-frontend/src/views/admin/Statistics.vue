<template>
  <div class="statistics">
    <h1 class="page-title">数据统计</h1>
    
    <!-- 概览统计卡片 -->
    <div class="stats-cards">
      <el-card class="stat-card">
        <div class="stat-content">
          <div class="stat-info">
            <div class="stat-number">{{ totalUsers }}</div>
            <div class="stat-label">总用户数</div>
            <div class="stat-trend" v-if="userTrend !== null">
              <el-icon v-if="userTrend > 0"><TrendCharts /></el-icon>
              <span :class="userTrend > 0 ? 'up' : 'down'">{{ Math.abs(userTrend) }}%</span>
              <span class="trend-label">较上周</span>
            </div>
          </div>
          <div class="stat-icon user-icon">
            <el-icon><User /></el-icon>
          </div>
        </div>
      </el-card>
      
      <el-card class="stat-card">
        <div class="stat-content">
          <div class="stat-info">
            <div class="stat-number">{{ totalMerchants }}</div>
            <div class="stat-label">总商家数</div>
            <div class="stat-trend" v-if="merchantTrend !== null">
              <el-icon v-if="merchantTrend > 0"><TrendCharts /></el-icon>
              <span :class="merchantTrend > 0 ? 'up' : 'down'">{{ Math.abs(merchantTrend) }}%</span>
              <span class="trend-label">较上周</span>
            </div>
          </div>
          <div class="stat-icon merchant-icon">
            <el-icon><Shop /></el-icon>
          </div>
        </div>
      </el-card>
      
      <el-card class="stat-card">
        <div class="stat-content">
          <div class="stat-info">
            <div class="stat-number">{{ totalServices }}</div>
            <div class="stat-label">总服务数</div>
            <div class="stat-trend" v-if="serviceTrend !== null">
              <el-icon v-if="serviceTrend > 0"><TrendCharts /></el-icon>
              <span :class="serviceTrend > 0 ? 'up' : 'down'">{{ Math.abs(serviceTrend) }}%</span>
              <span class="trend-label">较上周</span>
            </div>
          </div>
          <div class="stat-icon service-icon">
            <el-icon><Goods /></el-icon>
          </div>
        </div>
      </el-card>
      
      <el-card class="stat-card">
        <div class="stat-content">
          <div class="stat-info">
            <div class="stat-number">¥{{ totalRevenue.toFixed(2) }}</div>
            <div class="stat-label">总收入</div>
            <div class="stat-trend" v-if="revenueTrend !== null">
              <el-icon v-if="revenueTrend > 0"><TrendCharts /></el-icon>
              <span :class="revenueTrend > 0 ? 'up' : 'down'">{{ Math.abs(revenueTrend) }}%</span>
              <span class="trend-label">较上周</span>
            </div>
          </div>
          <div class="stat-icon revenue-icon">
            <el-icon><Wallet /></el-icon>
          </div>
        </div>
      </el-card>
    </div>

    <!-- 技能交换统计卡片 -->
    <div class="stats-cards">
      <el-card class="stat-card">
        <div class="stat-content">
          <div class="stat-info">
            <div class="stat-number">{{ totalSkillExchanges }}</div>
            <div class="stat-label">技能交换数</div>
            <div class="stat-trend" v-if="skillExchangeTrend !== null">
              <el-icon v-if="skillExchangeTrend > 0"><TrendCharts /></el-icon>
              <span :class="skillExchangeTrend > 0 ? 'up' : 'down'">{{ Math.abs(skillExchangeTrend) }}%</span>
              <span class="trend-label">较上周</span>
            </div>
          </div>
          <div class="stat-icon skill-icon">
            <el-icon><Connection /></el-icon>
          </div>
        </div>
      </el-card>
      
      <el-card class="stat-card">
        <div class="stat-content">
          <div class="stat-info">
            <div class="stat-number">{{ pendingSkillExchanges }}</div>
            <div class="stat-label">待审核技能交换</div>
          </div>
          <div class="stat-icon pending-icon">
            <el-icon><Clock /></el-icon>
          </div>
        </div>
      </el-card>
      
      <el-card class="stat-card">
        <div class="stat-content">
          <div class="stat-info">
            <div class="stat-number">{{ totalSkillApplications }}</div>
            <div class="stat-label">申请总数</div>
          </div>
          <div class="stat-icon apply-icon">
            <el-icon><Document /></el-icon>
          </div>
        </div>
      </el-card>
      
      <el-card class="stat-card">
        <div class="stat-content">
          <div class="stat-info">
            <div class="stat-number">{{ completedSkillExchanges }}</div>
            <div class="stat-label">已完成技能交换</div>
          </div>
          <div class="stat-icon complete-icon">
            <el-icon><CircleCheck /></el-icon>
          </div>
        </div>
      </el-card>
    </div>

    <!-- 图表区域 -->
    <div class="charts-section">
      <!-- 订单趋势图 -->
      <el-card class="chart-card">
        <template #header>
          <div class="card-header">
            <span>订单趋势</span>
            <el-radio-group v-model="orderPeriod" size="small" @change="loadOrderChart">
              <el-radio-button value="7">近7天</el-radio-button>
              <el-radio-button value="30">近30天</el-radio-button>
            </el-radio-group>
          </div>
        </template>
        <div class="chart-container" ref="orderChartRef"></div>
      </el-card>

      <!-- 收入趋势图 -->
      <el-card class="chart-card">
        <template #header>
          <div class="card-header">
            <span>收入趋势</span>
            <el-radio-group v-model="revenuePeriod" size="small" @change="loadRevenueChart">
              <el-radio-button value="7">近7天</el-radio-button>
              <el-radio-button value="30">近30天</el-radio-button>
            </el-radio-group>
          </div>
        </template>
        <div class="chart-container" ref="revenueChartRef"></div>
      </el-card>
    </div>

    <!-- 技能交换状态分布 -->
    <div class="charts-section">
      <el-card class="chart-card">
        <template #header>
          <div class="card-header">
            <span>技能交换状态分布</span>
          </div>
        </template>
        <div class="chart-container" ref="skillExchangeChartRef"></div>
      </el-card>

      <!-- 热门城市 -->
      <el-card class="chart-card">
        <template #header>
          <div class="card-header">
            <span>热门城市TOP10</span>
          </div>
        </template>
        <div class="chart-container" ref="cityChartRef"></div>
      </el-card>
    </div>

    <!-- 数据明细 -->
    <div class="detail-section">
      <!-- 最新订单 -->
      <el-card class="detail-card">
        <template #header>
          <div class="card-header">
            <span>最新订单</span>
            <el-button type="primary" size="small" @click="viewAllOrders">查看全部</el-button>
          </div>
        </template>
        <el-table :data="recentOrders" stripe style="width: 100%">
          <el-table-column prop="orderNo" label="订单号" width="180"></el-table-column>
          <el-table-column prop="serviceName" label="服务名称"></el-table-column>
          <el-table-column prop="price" label="金额" width="100" align="right">
            <template #default="scope">
              ¥{{ scope.row.price.toFixed(2) }}
            </template>
          </el-table-column>
          <el-table-column prop="status" label="状态" width="100">
            <template #default="scope">
              <el-tag :type="getOrderStatusType(scope.row.status)">
                {{ getOrderStatusText(scope.row.status) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="createTime" label="创建时间" width="180"></el-table-column>
        </el-table>
      </el-card>

      <!-- 最新技能交换 -->
      <el-card class="detail-card">
        <template #header>
          <div class="card-header">
            <span>最新技能交换</span>
            <el-button type="primary" size="small" @click="viewAllSkillExchanges">查看全部</el-button>
          </div>
        </template>
        <el-table :data="recentSkillExchanges" stripe style="width: 100%">
          <el-table-column prop="title" label="标题"></el-table-column>
          <el-table-column prop="iCan" label="我会"></el-table-column>
          <el-table-column prop="iWant" label="我想"></el-table-column>
          <el-table-column prop="status" label="状态" width="100">
            <template #default="scope">
              <el-tag :type="getSkillExchangeStatusType(scope.row.status)">
                {{ getSkillExchangeStatusText(scope.row.status) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="createTime" label="创建时间" width="180"></el-table-column>
        </el-table>
      </el-card>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, nextTick, onBeforeUnmount } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import {
  User,
  Shop,
  Goods,
  Wallet,
  Connection,
  Clock,
  Document,
  CircleCheck,
  TrendCharts
} from '@element-plus/icons-vue'
import { statisticsApi } from '../../api/statistics'
import { skillExchangeApi } from '../../api/skillexchange'
import { orderApi } from '../../api/order'

const router = useRouter()

// 统计数据
const totalUsers = ref(0)
const totalMerchants = ref(0)
const totalServices = ref(0)
const totalRevenue = ref(0)
const totalSkillExchanges = ref(0)
const pendingSkillExchanges = ref(0)
const totalSkillApplications = ref(0)
const completedSkillExchanges = ref(0)

// 趋势数据（模拟）
const userTrend = ref(12)
const merchantTrend = ref(8)
const serviceTrend = ref(-3)
const revenueTrend = ref(15)
const skillExchangeTrend = ref(20)

// 时间周期
const orderPeriod = ref('7')
const revenuePeriod = ref('7')

// 图表引用
const orderChartRef = ref<HTMLElement>()
const revenueChartRef = ref<HTMLElement>()
const skillExchangeChartRef = ref<HTMLElement>()
const cityChartRef = ref<HTMLElement>()

// 图表实例
let orderChart: echarts.ECharts | null = null
let revenueChart: echarts.ECharts | null = null
let skillExchangeChart: echarts.ECharts | null = null
let cityChart: echarts.ECharts | null = null

// 最近订单
const recentOrders = ref<any[]>([])

// 最近技能交换
const recentSkillExchanges = ref<any[]>([])

// 获取订单状态文本
const getOrderStatusText = (status: number) => {
  const statusMap: Record<number, string> = {
    0: '待支付',
    1: '已支付',
    2: '待接单',
    3: '待服务',
    4: '服务中',
    5: '待验收',
    6: '已完成',
    7: '售后中',
    8: '已退款',
    9: '已取消'
  }
  return statusMap[status] || '未知'
}

// 获取订单状态类型
const getOrderStatusType = (status: number) => {
  const typeMap: Record<number, string> = {
    0: 'info',
    1: 'primary',
    2: 'warning',
    3: 'warning',
    4: 'success',
    5: 'success',
    6: 'success',
    7: 'danger',
    8: 'danger',
    9: 'info'
  }
  return typeMap[status] || 'info'
}

// 获取技能交换状态文本
const getSkillExchangeStatusText = (status: number) => {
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

// 获取技能交换状态类型
const getSkillExchangeStatusType = (status: number) => {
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

// 查看全部订单
const viewAllOrders = () => {
  router.push('/admin/order-manage')
}

// 查看全部技能交换
const viewAllSkillExchanges = () => {
  router.push('/admin/skill-exchange-manage')
}

// 初始化订单图表
const loadOrderChart = async () => {
  if (!orderChartRef.value) return
  if (orderChart) orderChart.dispose()
  orderChart = echarts.init(orderChartRef.value)
  
  try {
    const days = orderPeriod.value === '7' ? 7 : 30
    const res = await statisticsApi.getOrderTrend(days) as any
    const data = res.data || {}
    
    const option = {
      tooltip: { trigger: 'axis' },
      grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
      xAxis: { type: 'category', boundaryGap: false, data: data.dates || [] },
      yAxis: { type: 'value' },
      series: [{
        name: '订单数',
        type: 'line',
        stack: 'Total',
        data: data.counts || [],
        smooth: true,
        areaStyle: { opacity: 0.3 }
      }]
    }
    
    orderChart.setOption(option)
  } catch (err) {
    console.error('加载订单趋势失败:', err)
  }
}

// 初始化收入图表
const loadRevenueChart = async () => {
  if (!revenueChartRef.value) return
  if (revenueChart) revenueChart.dispose()
  revenueChart = echarts.init(revenueChartRef.value)
  
  try {
    const days = revenuePeriod.value === '7' ? 7 : 30
    const res = await statisticsApi.getRevenueTrend(days) as any
    const data = res.data || {}
    
    const option = {
      tooltip: { trigger: 'axis' },
      grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
      xAxis: { type: 'category', boundaryGap: false, data: data.dates || [] },
      yAxis: { type: 'value' },
      series: [{
        name: '收入',
        type: 'bar',
        data: data.amounts || [],
        itemStyle: { color: '#409eff' }
      }]
    }
    
    revenueChart.setOption(option)
  } catch (err) {
    console.error('加载收入趋势失败:', err)
  }
}

// 初始化技能交换状态图表
const loadSkillExchangeChart = async () => {
  if (!skillExchangeChartRef.value) return
  if (skillExchangeChart) skillExchangeChart.dispose()
  skillExchangeChart = echarts.init(skillExchangeChartRef.value)
  
  try {
    const res = await statisticsApi.getSkillExchangeStatusDistribution() as any
    const data = res.data || []
    
    const option = {
      tooltip: { trigger: 'item' },
      legend: { orient: 'vertical', left: 'left' },
      series: [{
        name: '技能交换状态',
        type: 'pie',
        radius: ['40%', '70%'],
        avoidLabelOverlap: false,
        itemStyle: { borderRadius: 10, borderColor: '#fff', borderWidth: 2 },
        label: { show: true, formatter: '{b}: {c}' },
        emphasis: { label: { show: true, fontSize: 20, fontWeight: 'bold' } },
        data: data
      }]
    }
    
    skillExchangeChart.setOption(option)
  } catch (err) {
    console.error('加载状态分布失败:', err)
  }
}

// 初始化城市图表
const loadCityChart = async () => {
  if (!cityChartRef.value) return
  if (cityChart) cityChart.dispose()
  cityChart = echarts.init(cityChartRef.value)
  
  try {
    const res = await statisticsApi.getTopCities(10) as any
    const data = res.data || {}
    
    const option = {
      tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
      grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
      xAxis: { type: 'value' },
      yAxis: { type: 'category', data: data.cities || [] },
      series: [{
        name: '技能交换数',
        type: 'bar',
        data: data.counts || [],
        itemStyle: { color: '#67c23a' }
      }]
    }
    
    cityChart.setOption(option)
  } catch (err) {
    console.error('加载热门城市失败:', err)
  }
}

// 加载统计数据
const loadStatisticsData = async () => {
  try {
    // 获取基础统计数据
    const basicRes = await statisticsApi.getBasicStats() as any
    const basicData = basicRes.data || {}
    totalUsers.value = basicData.totalUsers || 0
    totalMerchants.value = basicData.totalMerchants || 0
    totalServices.value = basicData.totalServices || 0
    totalRevenue.value = basicData.totalRevenue || 0
    // 获取真实的趋势数据
    userTrend.value = basicData.userTrend || 0
    merchantTrend.value = basicData.merchantTrend || 0
    serviceTrend.value = basicData.serviceTrend || 0
    revenueTrend.value = basicData.revenueTrend || 0
    
    // 获取技能交换统计数据
    const skillRes = await statisticsApi.getSkillExchangeStats() as any
    const skillData = skillRes.data || {}
    totalSkillExchanges.value = skillData.totalSkillExchanges || 0
    pendingSkillExchanges.value = skillData.pendingSkillExchanges || 0
    totalSkillApplications.value = skillData.totalSkillApplications || 0
    completedSkillExchanges.value = skillData.completedSkillExchanges || 0
    // 获取真实的技能交换趋势数据
    skillExchangeTrend.value = skillData.skillExchangeTrend || 0
    
    // 获取最近订单
    try {
      const ordersResponse = await orderApi.getAllOrders() as any
      const orders = ordersResponse.data.data || ordersResponse.data || []
      recentOrders.value = orders.slice(0, 5)
    } catch (err) {
      console.error('获取最近订单失败:', err)
    }
    
    // 获取最近技能交换
    try {
      const skillExchangesResponse = await skillExchangeApi.adminGetAllSkillExchanges({}) as any
      const skillExchanges = skillExchangesResponse.data.records || skillExchangesResponse.data.data?.records || skillExchangesResponse.data || []
      recentSkillExchanges.value = skillExchanges.slice(0, 5)
    } catch (err) {
      console.error('获取最近技能交换失败:', err)
    }
    
    // 初始化图表
    await nextTick()
    await loadOrderChart()
    await loadRevenueChart()
    await loadSkillExchangeChart()
    await loadCityChart()
    
  } catch (err) {
    console.error('数据加载失败:', err)
    ElMessage.error('数据加载失败，请稍后重试')
  }
}

// 窗口大小变化时重新渲染图表
const handleResize = () => {
  if (orderChart) orderChart.resize()
  if (revenueChart) revenueChart.resize()
  if (skillExchangeChart) skillExchangeChart.resize()
  if (cityChart) cityChart.resize()
}

onMounted(() => {
  loadStatisticsData()
  window.addEventListener('resize', handleResize)
})

// 组件卸载时清理图表
onBeforeUnmount(() => {
  if (orderChart) orderChart.dispose()
  if (revenueChart) revenueChart.dispose()
  if (skillExchangeChart) skillExchangeChart.dispose()
  if (cityChart) cityChart.dispose()
  window.removeEventListener('resize', handleResize)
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

.stats-cards {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 24px;
  margin-bottom: 24px;
}

.stat-card {
  transition: all 0.3s;
}

.stat-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 10px 20px rgba(0, 0, 0, 0.1);
}

.stat-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.stat-info {
  flex: 1;
}

.stat-number {
  font-size: 24px;
  font-weight: bold;
  color: #303133;
  margin-bottom: 8px;
}

.stat-label {
  font-size: 14px;
  color: #909399;
  margin-bottom: 8px;
}

.stat-trend {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
}

.stat-trend .up {
  color: #67c23a;
}

.stat-trend .down {
  color: #f56c6c;
}

.trend-label {
  color: #909399;
}

.stat-icon {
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

.revenue-icon {
  background-color: #f9f0ff;
  color: #722ed1;
}

.skill-icon {
  background-color: #e6f7ff;
  color: #13c2c2;
}

.pending-icon {
  background-color: #fffbe6;
  color: #faad14;
}

.apply-icon {
  background-color: #f6ffed;
  color: #52c41a;
}

.complete-icon {
  background-color: #e6f7ff;
  color: #1890ff;
}

.charts-section {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(450px, 1fr));
  gap: 24px;
  margin-bottom: 24px;
}

.chart-card {
  height: 400px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.chart-container {
  width: 100%;
  height: 320px;
}

.detail-section {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(500px, 1fr));
  gap: 24px;
}

.detail-card {
  margin-bottom: 24px;
}

/* 响应式设计 */
@media (max-width: 1200px) {
  .charts-section {
    grid-template-columns: 1fr;
  }
  
  .detail-section {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .stats-cards {
    grid-template-columns: 1fr;
  }
  
  .charts-section {
    grid-template-columns: 1fr;
  }
  
  .detail-section {
    grid-template-columns: 1fr;
  }
}
</style>
