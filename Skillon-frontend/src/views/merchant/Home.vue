<template>
  <div class="merchant-home">
    <el-card class="stats-card">
      <template #header>
        <div class="card-header">
          <h2>业务概览</h2>
        </div>
      </template>
      <div class="stats-grid">
        <el-card class="stat-item">
          <div class="stat-content">
            <div class="stat-value">{{ totalServices }}</div>
            <div class="stat-label">服务总数</div>
          </div>
          <div class="stat-icon service-icon">
            <el-icon><Goods /></el-icon>
          </div>
        </el-card>
        <el-card class="stat-item">
          <div class="stat-content">
            <div class="stat-value">{{ totalOrders }}</div>
            <div class="stat-label">订单总数</div>
          </div>
          <div class="stat-icon order-icon">
            <el-icon><Ticket /></el-icon>
          </div>
        </el-card>
        <el-card class="stat-item">
          <div class="stat-content">
            <div class="stat-value">{{ totalEvaluations }}</div>
            <div class="stat-label">评价总数</div>
          </div>
          <div class="stat-icon evaluation-icon">
            <el-icon><Star /></el-icon>
          </div>
        </el-card>
        <el-card class="stat-item">
          <div class="stat-content">
            <div class="stat-value">¥{{ totalRevenue.toFixed(2) }}</div>
            <div class="stat-label">总收入</div>
          </div>
          <div class="stat-icon revenue-icon">
            <el-icon><Money /></el-icon>
          </div>
        </el-card>
        <el-card class="stat-item">
          <div class="stat-content">
            <div class="stat-value">{{ typeof averageRating === 'number' ? averageRating.toFixed(1) : '0.0' }}</div>
            <div class="stat-label">平均评分</div>
          </div>
          <div class="stat-icon rating-icon">
            <el-icon><Star /></el-icon>
          </div>
        </el-card>
      </div>
    </el-card>

    <div class="charts-section">
      <el-card class="chart-card">
        <template #header>
          <div class="card-header">
            <h3>订单趋势</h3>
          </div>
        </template>
        <div ref="orderTrendChartRef" class="chart-container"></div>
      </el-card>
      <el-card class="chart-card">
        <template #header>
          <div class="card-header">
            <h3>服务销售排行</h3>
          </div>
        </template>
        <div ref="serviceRankChartRef" class="chart-container"></div>
      </el-card>
    </div>

    <div class="charts-section">
      <el-card class="chart-card">
        <template #header>
          <div class="card-header">
            <h3>评价趋势</h3>
            <el-select v-model="evaluationPeriod" @change="loadStatistics" size="small">
              <el-option label="按日" value="day" />
              <el-option label="按周" value="week" />
              <el-option label="按月" value="month" />
            </el-select>
          </div>
        </template>
        <div ref="evaluationTrendChartRef" class="chart-container"></div>
      </el-card>
      <el-card class="chart-card">
        <template #header>
          <div class="card-header">
            <h3>服务评价对比</h3>
          </div>
        </template>
        <div ref="serviceEvaluationChartRef" class="chart-container"></div>
      </el-card>
    </div>

    <el-card class="keywords-card">
      <template #header>
        <div class="card-header">
          <h3>评价关键词</h3>
        </div>
      </template>
      <div class="keywords-content">
        <el-tag 
          v-for="(keyword, index) in evaluationKeywords" 
          :key="index" 
          size="large"
          class="keyword-tag"
        >
          {{ keyword }}
        </el-tag>
      </div>
    </el-card>

    <el-card class="recent-orders-card">
      <template #header>
        <div class="card-header">
          <h3>最近订单</h3>
          <el-button type="primary" size="small" @click="navigateToOrders">
            查看全部
          </el-button>
        </div>
      </template>
      <el-table :data="recentOrders" stripe>
        <el-table-column prop="id" label="订单编号" width="180" />
        <el-table-column prop="serviceName" label="服务名称" min-width="200" />
        <el-table-column prop="customerName" label="客户名称" width="120" />
        <el-table-column prop="price" label="订单金额" width="100">
          <template #default="scope">
            ¥{{ scope.row.price.toFixed(2) }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="订单状态" width="100">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="下单时间" width="180" />
        <el-table-column label="操作" width="120">
          <template #default="scope">
            <el-button type="primary" size="small" @click="viewOrderDetail(scope.row.id)">
              查看
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { Goods, Ticket, Star, Money } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import { serviceApi } from '../../api/service'
import { orderApi } from '../../api/order'
import { evaluationApi } from '../../api/evaluation'
import { merchantApi } from '../../api/merchant'
import { dashboardApi } from '../../api/dashboard'

const router = useRouter()

// 统计数据
const totalServices = ref(0)
const totalOrders = ref(0)
const totalEvaluations = ref(0)
const totalRevenue = ref(0)
const averageRating = ref(0)

// 最近订单
const recentOrders = ref<Order[]>([])

// 订单数据
const ordersData = ref<any[]>([])

// 评价相关数据
const evaluationPeriod = ref('day')
const evaluationTrendData = ref<{
  periods: string[]
  counts: number[]
  ratings: number[]
}>({
  periods: [],
  counts: [],
  ratings: []
})

const serviceEvaluationData = ref<{
  services: string[]
  counts: number[]
  ratings: number[]
}>({
  services: [],
  counts: [],
  ratings: []
})

const evaluationKeywords = ref<string[]>([])

// 图表容器
const orderTrendChartRef = ref<HTMLElement | null>(null)
const serviceRankChartRef = ref<HTMLElement | null>(null)
const evaluationTrendChartRef = ref<HTMLElement | null>(null)
const serviceEvaluationChartRef = ref<HTMLElement | null>(null)

// 图表实例
let orderTrendChart: echarts.ECharts | null = null
let serviceRankChart: echarts.ECharts | null = null
let evaluationTrendChart: echarts.ECharts | null = null
let serviceEvaluationChart: echarts.ECharts | null = null

// 图表数据
const orderTrendData = ref<{
  dates: string[]
  orders: number[]
}>({
  dates: [],
  orders: []
})

const serviceRankData = ref<{
  services: string[]
  sales: number[]
}>({
  services: [],
  sales: []
})

// 加载状态
const loading = ref(true)
// 错误信息
const error = ref('')

// 订单类型定义
interface Order {
  id: string
  serviceName: string
  customerName: string
  price: number
  status: string
  createdAt: string
}

// 获取状态类型
const getStatusType = (status: string) => {
  switch (status) {
    case 'pending': return 'warning'
    case 'paid': return 'primary'
    case 'waiting_for_accept': return 'warning'
    case 'waiting_for_service': return 'warning'
    case 'in_service': return 'success'
    case 'waiting_for_confirmation': return 'warning'
    case 'completed': return 'success'
    case 'after_sale': return 'danger'
    case 'refunded': return 'danger'
    case 'cancelled': return 'danger'
    default: return 'info'
  }
}

// 获取状态文本
const getStatusText = (status: string) => {
  switch (status) {
    case 'pending': return '待支付'
    case 'paid': return '已支付'
    case 'waiting_for_accept': return '待接单'
    case 'waiting_for_service': return '待服务'
    case 'in_service': return '服务中'
    case 'waiting_for_confirmation': return '待验收'
    case 'completed': return '已完成'
    case 'after_sale': return '售后中'
    case 'refunded': return '已退款'
    case 'cancelled': return '已取消'
    default: return '未知'
  }
}

// 加载统计数据
const loadStatistics = async () => {
  loading.value = true
  try {
    // 从localStorage获取用户ID
    const userId = localStorage.getItem('userId')
    if (!userId) {
      ElMessage.error('请先登录')
      return
    }
    
    // 获取商家信息
    let merchantId = null
    try {
    const merchantResponse = await merchantApi.getMerchantByUserId(userId) as any
      // 正确解析响应结构：response.data.data
      const merchant = merchantResponse.data?.data || merchantResponse.data || merchantResponse

      if (merchant && merchant.id) {
        merchantId = merchant.id
      } else {
        ElMessage.error('商家信息不存在')
        return
      }
    } catch (err) {
      ElMessage.error('获取商家信息失败，请稍后重试')
      return
    }
    
    // 获取仪表盘数据
    try {
      if (merchantId) {
        // 获取关键指标
        const metricsResponse = await dashboardApi.getMetrics(merchantId.toString()) as any
        const metrics = metricsResponse.data?.data || metricsResponse.data || metricsResponse

        if (metrics) {
          totalOrders.value = metrics.totalOrders || 0
          totalRevenue.value = metrics.totalRevenue || 0
          // 待处理订单数
        }
        
        // 获取销售趋势
        const salesTrendResponse = await dashboardApi.getSalesTrend(merchantId.toString()) as any
        const salesTrend = salesTrendResponse.data?.data || salesTrendResponse.data || salesTrendResponse

        if (Array.isArray(salesTrend)) {
          // 转换销售趋势数据
          const dates = salesTrend.map((item: any) => item.date)
          const orders = salesTrend.map((item: any) => item.orders)
          orderTrendData.value = {
            dates,
            orders
          }
        }
        
        // 获取热门服务
        const topServicesResponse = await dashboardApi.getTopServices(merchantId.toString()) as any
        const topServices = topServicesResponse.data?.data || topServicesResponse.data || topServicesResponse

        if (Array.isArray(topServices)) {
          // 转换热门服务数据
          const services = topServices.map((item: any) => item.serviceName)
          const sales = topServices.map((item: any) => {
            // 这里需要计算每个服务的销售额，但是后端只返回了订单数
            // 暂时使用订单数作为销售额，实际应该根据订单数和服务价格计算
            return item.orderCount || 0
          })
          serviceRankData.value = {
            services,
            sales
          }
        }
      }
    } catch (err) {
      ElMessage.error('获取仪表盘数据失败，请稍后重试')
    }
    
    // 获取服务数量
    try {
      const servicesResponse = await serviceApi.getServicesByMerchantId(merchantId) as any
      const services = servicesResponse.data?.data || servicesResponse.data || servicesResponse
      
      totalServices.value = Array.isArray(services) ? services.length : 0
    } catch (err) {
    }
    
    // 获取评价相关数据
    try {
      if (merchantId) {
        // 获取评价数量
        const evaluationsResponse = await evaluationApi.getMerchantEvaluations(merchantId.toString()) as any
        const evaluations = evaluationsResponse.data?.data || evaluationsResponse.data || evaluationsResponse

        totalEvaluations.value = Array.isArray(evaluations) ? evaluations.length : 0
        
        // 获取平均评分
        const averageRatingResponse = await evaluationApi.getMerchantAverageRating(merchantId.toString()) as any
        const rating = averageRatingResponse.data?.data || averageRatingResponse.data || averageRatingResponse

        averageRating.value = rating || 0
        
        // 获取评价趋势
        const evaluationTrendResponse = await evaluationApi.getEvaluationTrend(merchantId.toString(), evaluationPeriod.value) as any
        const evaluationTrend = evaluationTrendResponse.data?.data || evaluationTrendResponse.data || evaluationTrendResponse

        if (Array.isArray(evaluationTrend)) {
          const periods = evaluationTrend.map((item: any) => item.period)
          const counts = evaluationTrend.map((item: any) => item.count)
          const ratings = evaluationTrend.map((item: any) => item.averageRating)
          evaluationTrendData.value = {
            periods,
            counts,
            ratings
          }
        }
        
        // 获取服务评价对比
        const serviceEvaluationResponse = await evaluationApi.getServiceEvaluationComparison(merchantId.toString()) as any
        const serviceEvaluation = serviceEvaluationResponse.data?.data || serviceEvaluationResponse.data || serviceEvaluationResponse

        if (Array.isArray(serviceEvaluation)) {
          const services = serviceEvaluation.map((item: any) => item.serviceName || `服务${item.serviceId}`)
          const counts = serviceEvaluation.map((item: any) => item.count)
          const ratings = serviceEvaluation.map((item: any) => item.averageRating)
          serviceEvaluationData.value = {
            services,
            counts,
            ratings
          }
        }
        
        // 获取评价关键词
        const keywordsResponse = await evaluationApi.getEvaluationKeywords(merchantId.toString(), 10) as any
        const keywords = keywordsResponse.data?.data || keywordsResponse.data || keywordsResponse

        if (Array.isArray(keywords)) {
          evaluationKeywords.value = keywords
        }
      }
    } catch (err) {
    }
    
    // 获取最近订单
    try {
      if (merchantId) {
        const ordersResponse = await orderApi.getOrders({ merchantId: merchantId }) as any
        const payload = ordersResponse.data || {}
        const orders = Array.isArray(payload) ? payload : (payload.records || [])

        if (Array.isArray(orders)) {
          // 保存订单数据
          ordersData.value = orders
          // 获取最近订单
          recentOrders.value = orders.slice(0, 5).map((order: any) => ({
            id: order.id || '',
            serviceName: order.serviceName || '未知服务',
            // 商家订单接口返回 OrderDTO.userName，表格内部统一使用 customerName
            customerName: order.userName || order.contactName || '未知客户',
            price: order.price || 0,
            status: order.status === 0 ? 'pending' :
              order.status === 1 ? 'paid' :
              order.status === 2 ? 'waiting_for_accept' :
              order.status === 3 ? 'waiting_for_service' :
              order.status === 4 ? 'in_service' :
              order.status === 5 ? 'waiting_for_confirmation' :
              order.status === 6 ? 'completed' :
              order.status === 7 ? 'after_sale' :
              order.status === 8 ? 'refunded' :
              order.status === 9 ? 'cancelled' : 'pending',
            createdAt: order.createTime || ''
          }))
        }
      }
    } catch (err) {
    }
    
    // 更新图表
    setTimeout(() => {
      updateOrderTrendChart()
      updateServiceRankChart()
      updateEvaluationTrendChart()
      updateServiceEvaluationChart()
    }, 100)
  } catch (err) {
    error.value = '数据加载失败，请稍后重试'
  } finally {
    loading.value = false
  }
}

// 查看订单详情
const viewOrderDetail = (id: string) => {
  // 订单详情由订单管理页的弹窗承载，使用已注册路由并通过查询参数传递订单 ID
  router.push({
    name: 'MerchantOrderManage',
    query: { orderId: String(id) }
  })
}

// 初始化订单趋势图表
const initOrderTrendChart = () => {
  if (orderTrendChartRef.value) {
    orderTrendChart = echarts.init(orderTrendChartRef.value)
    updateOrderTrendChart()
  }
}

// 更新订单趋势图表
const updateOrderTrendChart = () => {
  if (orderTrendChart) {
    const option = {
      title: {
        text: '订单趋势',
        left: 'center',
        textStyle: {
          fontSize: 16,
          fontWeight: 'bold'
        }
      },
      tooltip: {
        trigger: 'axis',
        formatter: function(params: any) {
          return `${params[0].name}<br/>订单数: ${params[0].value}`
        },
        backgroundColor: 'rgba(0, 0, 0, 0.7)',
        borderColor: '#409EFF',
        textStyle: {
          color: '#fff'
        }
      },
      grid: {
        left: '3%',
        right: '4%',
        top: '15%',
        bottom: '10%',
        containLabel: true
      },
      xAxis: {
        type: 'category',
        data: orderTrendData.value.dates,
        axisLabel: {
          fontSize: 12
        },
        axisLine: {
          lineStyle: {
            color: '#e8e8e8'
          }
        }
      },
      yAxis: {
        type: 'value',
        name: '订单数',
        nameTextStyle: {
          fontSize: 12
        },
        axisLabel: {
          fontSize: 12
        },
        axisLine: {
          lineStyle: {
            color: '#e8e8e8'
          }
        },
        splitLine: {
          lineStyle: {
            color: '#f0f0f0'
          }
        }
      },
      series: [
        {
          data: orderTrendData.value.orders,
          type: 'line',
          smooth: true,
          symbol: 'circle',
          symbolSize: 6,
          itemStyle: {
            color: '#409EFF'
          },
          lineStyle: {
            width: 4,
            color: '#409EFF',
            shadowColor: 'rgba(64, 158, 255, 0.5)',
            shadowBlur: 10,
            shadowOffsetY: 5
          },
          areaStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              {
                offset: 0,
                color: 'rgba(64, 158, 255, 0.5)'
              },
              {
                offset: 1,
                color: 'rgba(64, 158, 255, 0.1)'
              }
            ])
          }
        }
      ]
    }
    orderTrendChart.setOption(option)
  }
}

// 初始化服务销售排行图表
const initServiceRankChart = () => {
  if (serviceRankChartRef.value) {
    serviceRankChart = echarts.init(serviceRankChartRef.value)
    updateServiceRankChart()
  }
}

// 更新服务销售排行图表
const updateServiceRankChart = () => {
  if (serviceRankChart) {
    const option = {
      title: {
        text: '服务销售排行',
        left: 'center',
        textStyle: {
          fontSize: 16,
          fontWeight: 'bold'
        }
      },
      tooltip: {
        trigger: 'axis',
        axisPointer: {
          type: 'shadow'
        },
        formatter: function(params: any) {
          return `${params[0].name}<br/>销售额: ¥${params[0].value}`
        },
        backgroundColor: 'rgba(0, 0, 0, 0.7)',
        borderColor: '#67C23A',
        textStyle: {
          color: '#fff'
        }
      },
      grid: {
        left: '3%',
        right: '4%',
        top: '15%',
        bottom: '20%',
        containLabel: true
      },
      xAxis: {
        type: 'category',
        data: serviceRankData.value.services,
        axisLabel: {
          interval: 0,
          rotate: 60,
          fontSize: 10,
          margin: 15
        },
        axisLine: {
          lineStyle: {
            color: '#e8e8e8'
          }
        }
      },
      yAxis: {
        type: 'value',
        name: '销售额(元)',
        nameTextStyle: {
          fontSize: 12
        },
        axisLabel: {
          fontSize: 12,
          formatter: function(value: number) {
            return '¥' + value
          }
        },
        axisLine: {
          lineStyle: {
            color: '#e8e8e8'
          }
        },
        splitLine: {
          lineStyle: {
            color: '#f0f0f0'
          }
        }
      },
      series: [
        {
          data: serviceRankData.value.sales,
          type: 'bar',
          barWidth: '60%',
          itemStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              {
                offset: 0,
                color: '#67C23A'
              },
              {
                offset: 1,
                color: '#4CAF50'
              }
            ]),
            borderRadius: [4, 4, 0, 0]
          },
          label: {
            show: true,
            position: 'top',
            formatter: function(params: any) {
              return '¥' + params.value
            },
            fontSize: 12
          }
        }
      ]
    }
    serviceRankChart.setOption(option)
  }
}

// 初始化评价趋势图表
const initEvaluationTrendChart = () => {
  if (evaluationTrendChartRef.value) {
    evaluationTrendChart = echarts.init(evaluationTrendChartRef.value)
    updateEvaluationTrendChart()
  }
}

// 更新评价趋势图表
const updateEvaluationTrendChart = () => {
  if (evaluationTrendChart) {
    const option = {
      title: {
        text: '评价趋势',
        left: 'center',
        textStyle: {
          fontSize: 16,
          fontWeight: 'bold'
        }
      },
      tooltip: {
        trigger: 'axis',
        formatter: function(params: any) {
          return `${params[0].name}<br/>评价数量: ${params[0].value}<br/>平均评分: ${params[1].value.toFixed(1)}`
        },
        backgroundColor: 'rgba(0, 0, 0, 0.7)',
        borderColor: '#E6A23C',
        textStyle: {
          color: '#fff'
        }
      },
      legend: {
        data: ['评价数量', '平均评分'],
        bottom: '5%'
      },
      grid: {
        left: '3%',
        right: '4%',
        top: '15%',
        bottom: '15%',
        containLabel: true
      },
      xAxis: {
        type: 'category',
        data: evaluationTrendData.value.periods,
        axisLabel: {
          fontSize: 12
        },
        axisLine: {
          lineStyle: {
            color: '#e8e8e8'
          }
        }
      },
      yAxis: [
        {
          type: 'value',
          name: '评价数量',
          nameTextStyle: {
            fontSize: 12
          },
          axisLabel: {
            fontSize: 12
          },
          axisLine: {
            lineStyle: {
              color: '#e8e8e8'
            }
          },
          splitLine: {
            lineStyle: {
              color: '#f0f0f0'
            }
          }
        },
        {
          type: 'value',
          name: '平均评分',
          nameTextStyle: {
            fontSize: 12
          },
          axisLabel: {
            fontSize: 12,
            formatter: function(value: number) {
              return value.toFixed(1)
            }
          },
          axisLine: {
            lineStyle: {
              color: '#e8e8e8'
            }
          },
          splitLine: {
            show: false
          },
          max: 5
        }
      ],
      series: [
        {
          name: '评价数量',
          type: 'bar',
          data: evaluationTrendData.value.counts,
          itemStyle: {
            color: '#E6A23C'
          }
        },
        {
          name: '平均评分',
          type: 'line',
          yAxisIndex: 1,
          data: evaluationTrendData.value.ratings,
          smooth: true,
          symbol: 'circle',
          symbolSize: 6,
          itemStyle: {
            color: '#F56C6C'
          },
          lineStyle: {
            width: 4,
            color: '#F56C6C'
          }
        }
      ]
    }
    evaluationTrendChart.setOption(option)
  }
}

// 初始化服务评价对比图表
const initServiceEvaluationChart = () => {
  if (serviceEvaluationChartRef.value) {
    serviceEvaluationChart = echarts.init(serviceEvaluationChartRef.value)
    updateServiceEvaluationChart()
  }
}

// 更新服务评价对比图表
const updateServiceEvaluationChart = () => {
  if (serviceEvaluationChart) {
    const option = {
      title: {
        text: '服务评价对比',
        left: 'center',
        textStyle: {
          fontSize: 16,
          fontWeight: 'bold'
        }
      },
      tooltip: {
        trigger: 'axis',
        axisPointer: {
          type: 'shadow'
        },
        formatter: function(params: any) {
          return `${params[0].name}<br/>评价数量: ${params[0].value}<br/>平均评分: ${params[1].value.toFixed(1)}`
        },
        backgroundColor: 'rgba(0, 0, 0, 0.7)',
        borderColor: '#909399',
        textStyle: {
          color: '#fff'
        }
      },
      legend: {
        data: ['评价数量', '平均评分'],
        bottom: '5%'
      },
      grid: {
        left: '3%',
        right: '4%',
        top: '15%',
        bottom: '15%',
        containLabel: true
      },
      xAxis: {
        type: 'category',
        data: serviceEvaluationData.value.services,
        axisLabel: {
          interval: 0,
          rotate: 60,
          fontSize: 10,
          margin: 15
        },
        axisLine: {
          lineStyle: {
            color: '#e8e8e8'
          }
        }
      },
      yAxis: [
        {
          type: 'value',
          name: '评价数量',
          nameTextStyle: {
            fontSize: 12
          },
          axisLabel: {
            fontSize: 12
          },
          axisLine: {
            lineStyle: {
              color: '#e8e8e8'
            }
          },
          splitLine: {
            lineStyle: {
              color: '#f0f0f0'
            }
          }
        },
        {
          type: 'value',
          name: '平均评分',
          nameTextStyle: {
            fontSize: 12
          },
          axisLabel: {
            fontSize: 12,
            formatter: function(value: number) {
              return value.toFixed(1)
            }
          },
          axisLine: {
            lineStyle: {
              color: '#e8e8e8'
            }
          },
          splitLine: {
            show: false
          },
          max: 5
        }
      ],
      series: [
        {
          name: '评价数量',
          type: 'bar',
          data: serviceEvaluationData.value.counts,
          itemStyle: {
            color: '#909399'
          }
        },
        {
          name: '平均评分',
          type: 'line',
          yAxisIndex: 1,
          data: serviceEvaluationData.value.ratings,
          smooth: true,
          symbol: 'circle',
          symbolSize: 6,
          itemStyle: {
            color: '#409EFF'
          },
          lineStyle: {
            width: 4,
            color: '#409EFF'
          }
        }
      ]
    }
    serviceEvaluationChart.setOption(option)
  }
}

// 导航到订单管理
const navigateToOrders = () => {
  router.push('/merchant/order-manage')
}

// 销毁图表实例
const destroyCharts = () => {
  if (orderTrendChart) {
    orderTrendChart.dispose()
    orderTrendChart = null
  }
  if (serviceRankChart) {
    serviceRankChart.dispose()
    serviceRankChart = null
  }
  if (evaluationTrendChart) {
    evaluationTrendChart.dispose()
    evaluationTrendChart = null
  }
  if (serviceEvaluationChart) {
    serviceEvaluationChart.dispose()
    serviceEvaluationChart = null
  }
}

onMounted(() => {
  loadStatistics()
  setTimeout(() => {
    initOrderTrendChart()
    initServiceRankChart()
    initEvaluationTrendChart()
    initServiceEvaluationChart()
  }, 100)
})

onUnmounted(() => {
  destroyCharts()
})

// 监听窗口大小变化，重绘图表
window.addEventListener('resize', () => {
  if (orderTrendChart) {
    orderTrendChart.resize()
  }
  if (serviceRankChart) {
    serviceRankChart.resize()
  }
  if (evaluationTrendChart) {
    evaluationTrendChart.resize()
  }
  if (serviceEvaluationChart) {
    serviceEvaluationChart.resize()
  }
})
</script>

<style scoped>
.merchant-home {
  padding: 0;
}

.stats-card {
  margin-bottom: 24px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-header h2 {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  color: #303133;
}

.card-header h3 {
  margin: 0;
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 16px;
}

.stat-item {
  display: flex;
  align-items: center;
  padding: 20px;
  border-radius: 8px;
  transition: all 0.3s;
}

.stat-item:hover {
  transform: translateY(-5px);
  box-shadow: 0 10px 20px rgba(0, 0, 0, 0.1);
}

.stat-content {
  flex: 1;
}

.stat-value {
  font-size: 24px;
  font-weight: bold;
  color: #303133;
  margin-bottom: 8px;
}

.stat-label {
  font-size: 14px;
  color: #909399;
}

.stat-icon {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-left: 16px;
  font-size: 24px;
  color: #fff;
}

.service-icon {
  background-color: #409EFF;
}

.order-icon {
  background-color: #67C23A;
}

.evaluation-icon {
  background-color: #E6A23C;
}

.revenue-icon {
  background-color: #F56C6C;
}

.rating-icon {
  background-color: #909399;
}

.charts-section {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(400px, 1fr));
  gap: 24px;
  margin-bottom: 24px;
}

.chart-card {
  height: 400px;
}

.chart-container {
  height: calc(100% - 48px);
  display: flex;
  align-items: center;
  justify-content: center;
}

.keywords-card {
  margin-bottom: 24px;
}

.keywords-content {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  padding: 20px 0;
}

.keyword-tag {
  margin-bottom: 8px;
  cursor: pointer;
  transition: all 0.3s;
}

.keyword-tag:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.1);
}

.recent-orders-card {
  margin-bottom: 24px;
}

@media (max-width: 768px) {
  .stats-grid {
    grid-template-columns: 1fr;
  }
  
  .charts-section {
    grid-template-columns: 1fr;
  }
  
  .chart-card {
    height: 250px;
  }
  
  .keywords-content {
    justify-content: center;
  }
}
</style>
