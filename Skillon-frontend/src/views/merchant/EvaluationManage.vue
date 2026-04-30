<template>
  <div class="evaluation-manage">
    <el-card class="filter-card">
      <div class="filter-header">
        <h2>评价管理</h2>
      </div>
      <div class="filter-content">
        <el-input
          v-model="searchQuery"
          placeholder="搜索服务名称或客户名称"
          prefix-icon="Search"
          class="search-input"
        />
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

    <el-card class="evaluation-list-card">
      <el-table :data="evaluations" stripe>
        <el-table-column type="index" label="序号" width="60" />
        <el-table-column prop="id" label="评价编号" width="180" />
        <el-table-column prop="serviceName" label="服务名称" min-width="200" />
        <el-table-column prop="customerName" label="客户名称" width="120" />
        <el-table-column prop="rating" label="评分" width="100">
          <template #default="scope">
            <el-rate v-model="scope.row.rating" disabled show-score text-color="#ff9900" />
          </template>
        </el-table-column>
        <el-table-column prop="content" label="评价内容" min-width="300">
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
        <el-table-column prop="merchantReply" label="商家回复" min-width="300">
          <template #default="scope">
            <div v-if="scope.row.merchantReply" class="merchant-reply">
              {{ scope.row.merchantReply }}
              <div class="reply-time">{{ scope.row.replyTime }}</div>
            </div>
            <div v-else class="no-reply">未回复</div>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="评价时间" width="180" />
        <el-table-column label="操作" width="120">
          <template #default="scope">
            <el-button 
              type="primary" 
              size="small" 
              @click="openReplyDialog(scope.row)"
              :disabled="scope.row.merchantReply"
            >
              {{ scope.row.merchantReply ? '已回复' : '回复' }}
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

    <!-- 回复对话框 -->
    <el-dialog
      v-model="replyDialogVisible"
      title="回复评价"
      width="500px"
    >
      <el-form :model="replyForm" label-width="80px">
        <el-form-item label="评价内容">
          <div v-if="replyForm.images && replyForm.images.length > 0" class="reply-dialog-images">
            <el-image
              v-for="(img, idx) in replyForm.images"
              :key="idx"
              :src="getImageUrl(img)"
              fit="cover"
              style="width: 80px; height: 80px; margin-right: 10px;"
              :preview-src-list="replyForm.images.map(getImageUrl)"
            ></el-image>
          </div>
          <el-input
            v-model="replyForm.content"
            type="textarea"
            :rows="4"
            disabled
          />
        </el-form-item>
        <el-form-item label="回复内容">
          <el-input
            v-model="replyForm.reply"
            type="textarea"
            rows="4"
            placeholder="请输入回复内容"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="replyDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitReply">提交回复</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { Search } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { evaluationApi } from '../../api/evaluation'
import { merchantApi } from '../../api/merchant'
import { serviceApi } from '../../api/service'
import { userApi } from '../../api/user'
import { getImageUrl } from '../../utils/url'

// 搜索和筛选
const searchQuery = ref('')
const rating = ref('all')

// 分页
const currentPage = ref(1)
const pageSize = ref(10)
const totalEvaluations = ref(0)

// 评价数据
const evaluations = ref<any[]>([])

// 回复对话框
const replyDialogVisible = ref(false)
const replyForm = ref({
  evaluationId: '',
  content: '',
  images: [] as string[],
  reply: ''
})

// 加载评价数据
const loadEvaluations = async () => {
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

      if (merchant && merchant.id) {
        merchantId = merchant.id
      } else {
        ElMessage.error('您还不是商家，请先申请成为商家')
        return
      }
    } catch (err) {
      ElMessage.error('获取商家信息失败，请稍后重试')
      return
    }
    
    // 获取评价列表
    const response = await evaluationApi.getMerchantEvaluations(merchantId.toString())
    
    const evaluationList = response.data?.data || response.data || response || []

    
    // 转换数据结构，添加服务名称和客户名称
    const evaluationsWithDetails = await Promise.all(evaluationList.map(async (evaluation: any) => {
      let serviceName = '未知服务'
      let customerName = '未知用户'
      
      // 获取服务名称
      try {
        const serviceResponse = await serviceApi.getServiceDetail(evaluation.serviceId) as any
        const service = serviceResponse.data?.data || serviceResponse.data || serviceResponse
        if (service && service.title) {
          serviceName = service.title
        }
      } catch (err) {
        ElMessage.error('获取服务信息失败，请稍后重试')
      }
      
      // 获取客户名称
      try {
        const userResponse = await userApi.getUserById(evaluation.userId) as any
        const user = userResponse.data?.data || userResponse.data || userResponse
        if (user && user.username) {
          customerName = user.username
        }
      } catch (err) {
        ElMessage.error('获取用户信息失败，请稍后重试')
      }
      
      return {
        id: evaluation.id,
        serviceId: evaluation.serviceId,
        userId: evaluation.userId,
        serviceName: serviceName,
        customerName: customerName,
        rating: evaluation.rating,
        content: evaluation.content,
        images: evaluation.images ? (typeof evaluation.images === 'string' ? evaluation.images.split(',') : evaluation.images) : [],
        merchantReply: evaluation.merchantReply,
        replyTime: evaluation.replyTime,
        createTime: evaluation.createTime
      }
    }))
    
    evaluations.value = evaluationsWithDetails
    totalEvaluations.value = evaluationsWithDetails.length
  } catch (err) {
    ElMessage.error('加载评价失败，请稍后重试')
  }
}

// 搜索评价
const searchEvaluations = () => {
  currentPage.value = 1
  loadEvaluations()
}

// 打开回复对话框
const openReplyDialog = (evaluation: any) => {
  replyForm.value = {
    evaluationId: evaluation.id.toString(),
    content: evaluation.content,
    images: evaluation.images,
    reply: ''
  }
  replyDialogVisible.value = true
}

// 提交回复
const submitReply = async () => {
  if (!replyForm.value.reply.trim()) {
    ElMessage.error('请输入回复内容')
    return
  }
  
  try {
    const response = await evaluationApi.replyToEvaluation(replyForm.value.evaluationId, replyForm.value.reply)
    if (response) {
      ElMessage.success('回复成功')
      replyDialogVisible.value = false
      loadEvaluations() // 重新加载评价列表
    } else {
      ElMessage.error('回复失败，请稍后重试')
    }
  } catch (err) {
    ElMessage.error('回复评价失败，请稍后重试')
  }
}

// 分页处理
const handleSizeChange = (size: number) => {
  pageSize.value = size
  loadEvaluations()
}

const handleCurrentChange = (current: number) => {
  currentPage.value = current
  loadEvaluations()
}

// 初始加载
onMounted(() => {
  loadEvaluations()
})
</script>

<style scoped>
.evaluation-manage {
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
}

.search-input {
  width: 300px;
}

.rating-select {
  width: 120px;
}

.evaluation-list-card {
  margin-bottom: 24px;
}

.pagination-container {
  display: flex;
  justify-content: center;
  margin-top: 24px;
}

.merchant-reply {
  background-color: #f0f9ff;
  padding: 10px;
  border-radius: 4px;
  font-size: 14px;
}

.reply-time {
  font-size: 12px;
  color: #999;
  margin-top: 5px;
  text-align: right;
}

.no-reply {
  color: #999;
  font-size: 14px;
}

.dialog-footer {
  text-align: right;
}

@media (max-width: 768px) {
  .filter-content {
    flex-direction: column;
    align-items: stretch;
  }
  
  .search-input,
  .rating-select {
    width: 100%;
  }
}
</style>