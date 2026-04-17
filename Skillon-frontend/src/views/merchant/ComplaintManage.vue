<template>
  <div class="complaint-manage">
    <el-card class="filter-card">
      <div class="filter-header">
        <h2>投诉管理</h2>
      </div>
      <div class="filter-content">
        <el-input
          v-model="complaintId"
          placeholder="投诉编号"
          prefix-icon="Search"
          class="complaint-id-input"
        />
        <el-input
          v-model="customerName"
          placeholder="客户名称"
          prefix-icon="User"
          class="customer-input"
        />
        <el-select
          v-model="complaintStatus"
          placeholder="投诉状态"
          class="status-select"
        >
          <el-option label="全部" value="all" />
          <el-option label="待处理" value="pending" />
          <el-option label="处理中" value="processing" />
          <el-option label="已解决" value="resolved" />
          <el-option label="已驳回" value="rejected" />
        </el-select>
        <el-button type="primary" @click="searchComplaints">
          <el-icon><Search /></el-icon>
          搜索
        </el-button>
      </div>
    </el-card>

    <el-card class="complaint-list-card">
      <el-table :data="filteredComplaints" stripe>
        <el-table-column type="index" label="序号" width="60" />
        <el-table-column prop="id" label="投诉编号" width="180" />
        <el-table-column prop="serviceName" label="服务名称" min-width="200" />
        <el-table-column prop="customerName" label="客户名称" width="120" />
        <el-table-column prop="complaintReason" label="投诉原因" min-width="150" />
        <el-table-column prop="status" label="投诉状态" width="100">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="投诉时间" width="180" />
        <el-table-column prop="updatedAt" label="处理时间" width="180" />
        <el-table-column label="操作" width="200">
          <template #default="scope">
            <el-button type="primary" size="small" @click="viewComplaintDetail(scope.row.id)">
              查看
            </el-button>
            <el-button
              v-if="scope.row.status === 'pending'"
              type="success"
              size="small"
              @click="processComplaint(scope.row.id)"
            >
              处理
            </el-button>
            <el-button
              v-if="scope.row.status === 'processing'"
              type="warning"
              size="small"
              @click="completeComplaint(scope.row.id)"
            >
              已完成处理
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
          :total="totalComplaints"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <!-- 投诉详情对话框 -->
    <el-dialog v-model="detailDialogVisible" title="投诉详情" width="600px">
      <div v-loading="loadingDetail" class="complaint-detail">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="投诉编号">
            {{ currentComplaint.id }}
          </el-descriptions-item>
          <el-descriptions-item label="服务名称">
            {{ currentComplaint.serviceName }}
          </el-descriptions-item>
          <el-descriptions-item label="客户名称">
            {{ currentComplaint.customerName }}
          </el-descriptions-item>
          <el-descriptions-item label="投诉原因">
            {{ currentComplaint.complaintReason }}
          </el-descriptions-item>
          <el-descriptions-item label="投诉状态">
            <el-tag :type="getStatusType(currentComplaint.status)">
              {{ getStatusText(currentComplaint.status) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="处理备注" v-if="currentComplaint.processingNotes">
            {{ currentComplaint.processingNotes }}
          </el-descriptions-item>
          <el-descriptions-item label="投诉图片" v-if="currentComplaint.evidence && currentComplaint.evidence.length > 0">
            <div class="complaint-images">
              <el-image
                v-for="(image, index) in currentComplaint.evidence"
                :key="index"
                :src="image.startsWith('http') ? image : `/api${image}`"
                fit="cover"
                class="complaint-image"
                :preview-src-list="currentComplaint.evidence.map(img => img.startsWith('http') ? img : `/api${img}`)"
              />
            </div>
          </el-descriptions-item>
          <el-descriptions-item label="投诉时间">
            {{ currentComplaint.createdAt }}
          </el-descriptions-item>
          <el-descriptions-item label="处理时间" v-if="currentComplaint.updatedAt">
            {{ currentComplaint.updatedAt }}
          </el-descriptions-item>
        </el-descriptions>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="detailDialogVisible = false">关闭</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { Search } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { complaintApi } from '../../api/complaint'
import { merchantApi } from '../../api/merchant'
import { userApi } from '../../api/user'
import { orderApi } from '../../api/order'
import { serviceApi } from '../../api/service'


// 搜索和筛选
const complaintId = ref('')
const customerName = ref('')
const complaintStatus = ref('all')

// 分页
const currentPage = ref(1)
const pageSize = ref(10)
const totalComplaints = ref(0)

// 投诉数据
const complaints = ref<any[]>([])

// 投诉详情相关
const detailDialogVisible = ref(false)
const loadingDetail = ref(false)
const currentComplaint = ref<{
  id: string
  serviceName: string
  customerName: string
  complaintReason: string
  status: string
  processingNotes: string
  evidence: string[]
  createdAt: string
  updatedAt: string
}>({
  id: '',
  serviceName: '',
  customerName: '',
  complaintReason: '',
  status: '',
  processingNotes: '',
  evidence: [],
  createdAt: '',
  updatedAt: ''
})

// 加载投诉数据
const loadComplaints = async () => {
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
      const merchantResponse = await merchantApi.getMerchantByUserId(parseInt(userId)) as any
      // 正确解析响应结构：response.data.data
      const merchant = merchantResponse.data?.data || merchantResponse.data || merchantResponse
      console.log('获取到的商家信息:', merchant)
      if (merchant && merchant.id) {
        merchantId = merchant.id
      } else {
        ElMessage.error('您还不是商家，请先申请成为商家')
        return
      }
    } catch (err) {
      console.error('获取商家信息失败:', err)
      ElMessage.error('获取商家信息失败，请稍后重试')
      return
    }
    
    // 获取投诉列表
    const response = await complaintApi.getMerchantComplaints({
      merchantId: merchantId,
      page: currentPage.value,
      size: pageSize.value
    })
    
    const complaintList = response.data?.data || response.data || response || []
    console.log('获取到的投诉列表:', complaintList)
    
    // 转换数据结构，添加服务名称和客户名称
    const complaintsWithDetails = await Promise.all((Array.isArray(complaintList) ? complaintList : []).map(async (complaint: any) => {
      let serviceName = '未知服务'
      let customerName = '未知用户'
      let status = 'pending'
      
      // 获取服务名称
      if (complaint.orderId) {
        try {
          // 调用订单API获取订单详情，然后从订单中获取服务ID和服务名称
          const orderResponse = await orderApi.getOrderDetail(complaint.orderId.toString()) as any
          const orderData = orderResponse.data?.data || orderResponse.data
          if (orderData) {
            // 如果订单中有serviceName就直接使用
            serviceName = orderData.serviceName || orderData.service?.title || '未知服务'
            // 如果订单中没有服务名称但有serviceId，可以尝试获取服务详情
            if (!serviceName || serviceName === '未知服务') {
              const serviceId = orderData.serviceId || orderData.service?.id
              if (serviceId) {
                const serviceResponse = await serviceApi.getServiceDetail(serviceId.toString()) as any
                const serviceData = serviceResponse.data?.data || serviceResponse.data
                if (serviceData && serviceData.title) {
                  serviceName = serviceData.title
                }
              }
            }
          }
        } catch (err) {
          console.error('获取服务信息失败:', err)
          serviceName = '未知服务'
        }
      }
      
      // 获取客户名称
      if (complaint.userId) {
        try {
          const userResponse = await userApi.getUserById(complaint.userId) as any
          const user = userResponse.data || userResponse
          if (user && user.username) {
            customerName = user.username
          }
        } catch (err) {
          console.error('获取用户信息失败:', err)
        }
      }
      
      // 转换状态
      switch (complaint.status) {
        case 0: status = 'pending'; break
        case 1: status = 'processing'; break
        case 2: status = 'rejected'; break
        case 3: status = 'resolved'; break
        default: status = 'pending'
      }
      
      // 处理证据图片
      let evidence = []
      if (complaint.evidence) {
        if (typeof complaint.evidence === 'string') {
          // 如果是字符串，按逗号分割
          evidence = complaint.evidence.split(',').filter((item: string) => item.trim())
        } else if (Array.isArray(complaint.evidence)) {
          // 如果是数组，直接使用
          evidence = complaint.evidence
        }
      }
      
      return {
        id: complaint.id,
        serviceName: serviceName,
        customerName: customerName,
        complaintReason: complaint.content || '暂无投诉原因',
        status: status,
        processingNotes: complaint.processingNotes || '',
        evidence: evidence,
        createdAt: complaint.createTime || '',
        updatedAt: complaint.updateTime || ''
      }
    }))
    
    complaints.value = complaintsWithDetails
    totalComplaints.value = complaintsWithDetails.length
  } catch (err) {
    console.error('加载投诉失败:', err)
    ElMessage.error('加载投诉失败，请稍后重试')
  }
}

// 筛选后的投诉列表
const filteredComplaints = computed(() => {
  let result = [...complaints.value]
  
  // 投诉编号筛选
  if (complaintId.value) {
    result = result.filter(complaint => complaint.id.toString().includes(complaintId.value))
  }
  
  // 客户名称筛选
  if (customerName.value) {
    result = result.filter(complaint => complaint.customerName.includes(customerName.value))
  }
  
  // 状态筛选
  if (complaintStatus.value !== 'all') {
    result = result.filter(complaint => complaint.status === complaintStatus.value)
  }
  
  // 分页
  const start = (currentPage.value - 1) * pageSize.value
  const end = start + pageSize.value
  return result.slice(start, end)
})

// 获取状态类型
const getStatusType = (status: string) => {
  switch (status) {
    case 'pending': return 'warning'
    case 'processing': return 'primary'
    case 'resolved': return 'success'
    case 'rejected': return 'danger'
    default: return 'info'
  }
}

// 获取状态文本
const getStatusText = (status: string) => {
  switch (status) {
    case 'pending': return '待处理'
    case 'processing': return '处理中'
    case 'resolved': return '已解决'
    case 'rejected': return '已驳回'
    default: return '未知'
  }
}

// 搜索投诉
const searchComplaints = () => {
  currentPage.value = 1
  loadComplaints()
}

// 查看投诉详情
const viewComplaintDetail = (id: number) => {
  console.log('查看投诉详情:', id)
  // 找到对应的投诉数据
  const complaint = complaints.value.find(item => item.id === id)
  if (complaint) {
    currentComplaint.value = {
      id: complaint.id,
      serviceName: complaint.serviceName,
      customerName: complaint.customerName,
      complaintReason: complaint.complaintReason,
      status: complaint.status,
      processingNotes: complaint.processingNotes || '',
      evidence: complaint.evidence || [],
      createdAt: complaint.createdAt,
      updatedAt: complaint.updatedAt || ''
    }
    detailDialogVisible.value = true
  } else {
    ElMessage.error('未找到投诉信息')
  }
}

// 处理投诉
const processComplaint = async (id: number) => {
  ElMessageBox.confirm('确定要处理这个投诉吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'success'
  }).then(async () => {
    try {
      // 调用处理投诉的API
      await complaintApi.processComplaint(id, 1, '正在处理')
      ElMessage.success('投诉已开始处理')
      // 重新加载投诉列表
      loadComplaints()
    } catch (err: any) {
      console.error('处理投诉失败:', err)
      ElMessage.error(err?.message || '处理投诉失败，请稍后重试')
    }
  }).catch(() => {
    // 取消操作
  })
}

// 完成投诉处理
const completeComplaint = async (id: number) => {
  ElMessageBox.prompt('请输入处理结果说明：', '完成投诉处理', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    inputPlaceholder: '请输入处理结果说明',
    inputValidator: (value: string) => {
      if (!value || value.trim() === '') {
        return '请输入处理结果说明'
      }
      return true
    }
  }).then(async (action: any) => {
    try {
      // 调用处理投诉的API，状态设为3表示已解决
      await complaintApi.processComplaint(id, 3, action.value)
      ElMessage.success('投诉已处理完成')
      // 重新加载投诉列表
      loadComplaints()
    } catch (err: any) {
      console.error('处理投诉失败:', err)
      ElMessage.error(err?.message || '处理投诉失败，请稍后重试')
    }
  }).catch(() => {
    // 取消操作
  })
}

// 分页处理
const handleSizeChange = (size: number) => {
  pageSize.value = size
  loadComplaints()
}

const handleCurrentChange = (current: number) => {
  currentPage.value = current
  loadComplaints()
}

// 初始加载
onMounted(() => {
  loadComplaints()
})
</script>

<style scoped>
.complaint-manage {
  padding: 0;
}

.filter-card {
  margin-bottom: 24px;
}

.filter-header {
  margin-bottom: 16px;
}

.filter-header h2 {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  color: #303133;
}

.filter-content {
  display: flex;
  gap: 16px;
  align-items: center;
  flex-wrap: wrap;
}

.complaint-id-input,
.customer-input {
  width: 200px;
}

.status-select {
  width: 150px;
}

.complaint-list-card {
  margin-bottom: 24px;
}

.pagination-container {
  display: flex;
  justify-content: center;
  margin-top: 24px;
}

@media (max-width: 768px) {
  .filter-content {
    flex-direction: column;
    align-items: stretch;
  }
  
  .complaint-id-input,
  .customer-input,
  .status-select {
    width: 100%;
  }
}

/* 投诉图片样式 */
.complaint-images {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
  margin-top: 10px;
}

.complaint-image {
  width: 100px;
  height: 100px;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.complaint-image:hover {
  transform: scale(1.05);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}
</style>