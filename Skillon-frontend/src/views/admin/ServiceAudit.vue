<template>
  <div class="service-audit">
    <h1 class="page-title">服务审核</h1>

    <!-- 搜索和筛选 -->
    <el-card class="search-card">
      <el-form :model="searchForm" class="search-form">
        <div class="search-row">
          <el-form-item label="服务名称" class="form-item">
            <el-input v-model="searchForm.title" placeholder="请输入服务名称" />
          </el-form-item>
          <el-form-item label="商家名称" class="form-item">
            <el-input v-model="searchForm.merchantName" placeholder="请输入商家名称" />
          </el-form-item>
        </div>
        <div class="search-row">
          <el-form-item label="状态" class="form-item">
            <el-select v-model="searchForm.status" placeholder="请选择状态">
              <el-option label="全部" value="" />
              <el-option label="待审核" value="0" />
              <el-option label="已通过" value="1" />
              <el-option label="已拒绝" value="2" />
            </el-select>
          </el-form-item>
          <div class="form-item-placeholder"></div>
        </div>
        <div class="search-actions">
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="resetForm">重置</el-button>
        </div>
      </el-form>
    </el-card>

    <!-- 服务列表 -->
    <el-card class="list-card">
      <template #header>
        <div class="card-header">
          <span>待审核服务列表</span>
        </div>
      </template>

      <el-table :data="paginatedServiceList" stripe style="width: 100%" v-loading="loading">
        <el-table-column type="index" label="序号" width="80"></el-table-column>
        <el-table-column prop="id" label="服务ID" width="100"></el-table-column>
        <el-table-column prop="title" label="服务名称" width="200"></el-table-column>
        <el-table-column prop="merchantName" label="商家名称" width="150"></el-table-column>
        <el-table-column prop="price" label="价格" width="100" align="right">
          <template #default="scope">
            ¥{{ scope.row.price?.toFixed(2) }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180"></el-table-column>
        <el-table-column label="操作" width="240">
          <template #default="scope">
            <div class="action-buttons">
              <el-button type="info" size="small" @click="handleView(scope.row)">
                查看
              </el-button>
              <el-button type="success" size="small" @click="handleApprove(scope.row)" v-if="scope.row.status === 0">
                通过
              </el-button>
              <el-button type="danger" size="small" @click="handleReject(scope.row)" v-if="scope.row.status === 0">
                拒绝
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

    <!-- 查看服务详情对话框 -->
    <el-dialog
      v-model="detailDialogVisible"
      title="服务详情"
      width="700px"
    >
      <el-descriptions :column="2" border>
        <el-descriptions-item label="服务ID">{{ currentService?.id }}</el-descriptions-item>
        <el-descriptions-item label="服务名称">{{ currentService?.title }}</el-descriptions-item>
        <el-descriptions-item label="商家名称">{{ getMerchantName(currentService?.merchantId) }}</el-descriptions-item>
        <el-descriptions-item label="服务价格">¥{{ currentService?.price?.toFixed(2) }}</el-descriptions-item>
        <el-descriptions-item label="服务时长">{{ currentService?.duration }}小时</el-descriptions-item>
        <el-descriptions-item label="服务状态">
          <el-tag :type="getStatusType(currentService?.status)">
            {{ getStatusText(currentService?.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="服务封面" :span="2">
          <el-image
            v-if="currentService?.coverImage"
            :src="getImageUrl(currentService?.coverImage)"
            fit="cover"
            style="width: 200px; height: 200px;"
          />
          <span v-else>无封面图片</span>
        </el-descriptions-item>
        <el-descriptions-item label="服务标签">{{ currentService?.tags || '无标签' }}</el-descriptions-item>
        <el-descriptions-item label="库存数量">{{ currentService?.stock || '无限制' }}</el-descriptions-item>
        <el-descriptions-item label="服务描述" :span="2">
          {{ currentService?.description || '无描述' }}
        </el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ currentService?.createTime }}</el-descriptions-item>
        <el-descriptions-item label="更新时间">{{ currentService?.updateTime }}</el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="detailDialogVisible = false">关闭</el-button>
          <el-button type="success" @click="handleApprove(currentService)" v-if="currentService?.status === 0">通过</el-button>
          <el-button type="danger" @click="handleReject(currentService)" v-if="currentService?.status === 0">拒绝</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 拒绝原因对话框 -->
    <el-dialog
      v-model="rejectDialogVisible"
      title="拒绝原因"
      width="400px"
    >
      <el-form :model="rejectForm" ref="rejectFormRef" label-width="80px">
        <el-form-item label="拒绝原因" prop="reason">
          <el-input
            v-model="rejectForm.reason"
            type="textarea"
            rows="4"
            placeholder="请输入拒绝原因"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="rejectDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitReject">提交</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { serviceApi } from '../../api/service'
import { merchantApi } from '../../api/merchant'
import { getImageUrl } from '../../utils/url'

const loading = ref(false)

const searchForm = reactive({
  title: '',
  merchantName: '',
  status: ''
})

const serviceList = ref<any[]>([])
const merchantNames = ref<Map<number, string>>(new Map())
const currentService = ref<any>(null)
const currentServiceId = ref<number | null>(null)

const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const detailDialogVisible = ref(false)
const rejectDialogVisible = ref(false)

const rejectForm = reactive({
  reason: ''
})

const getStatusText = (status: number) => {
  switch (status) {
    case 0:
      return '待审核'
    case 1:
      return '已通过'
    case 2:
      return '已拒绝'
    default:
      return '未知'
  }
}

const getStatusType = (status: number) => {
  switch (status) {
    case 0:
      return 'warning'
    case 1:
      return 'success'
    case 2:
      return 'danger'
    default:
      return ''
  }
}

const getMerchantName = (merchantId: number) => {
  return merchantNames.value.get(merchantId) || '未知商家'
}

// 加载商家名称
const loadMerchantNames = async () => {
  try {
    const response = await merchantApi.getMerchantList({ page: 1, size: 1000 }) as any
    const merchants = response.data?.data || []
    merchantNames.value = new Map()
    merchants.forEach((merchant: any) => {
      merchantNames.value.set(merchant.id, merchant.merchantName || merchant.name || '未知商家')
    })
  } catch (err) {
    ElMessage.error('加载商家名称失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

const loadServices = async () => {
  loading.value = true
  try {
    const response: any = await serviceApi.getAllServices()
    let services = response.data?.data || response.data || []
    
    if (!Array.isArray(services)) {
      services = services?.data || []
    }
    
    // 根据搜索条件过滤服务
    services = services.filter((service: any) => {
      if (searchForm.title && !service.title?.includes(searchForm.title)) {
        return false
      }
      if (searchForm.merchantName) {
        const merchantName = getMerchantName(service.merchantId)
        if (!merchantName.includes(searchForm.merchantName)) {
          return false
        }
      }
      if (searchForm.status) {
        if (service.status !== parseInt(searchForm.status)) {
          return false
        }
      }
      return true
    })
    
    // 添加商家名称
    serviceList.value = services.map((service: any) => ({
      ...service,
      merchantName: getMerchantName(service.merchantId),
      createTime: service.createTime || service.createdAt
    }))
    
    total.value = serviceList.value.length
  } catch (error) {
    console.error('加载服务列表失败:', error)
    ElMessage.error('加载服务列表失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  currentPage.value = 1
  loadServices()
}

const resetForm = () => {
  searchForm.title = ''
  searchForm.merchantName = ''
  searchForm.status = ''
  handleSearch()
}

const handleView = (row: any) => {
  currentService.value = { ...row }
  detailDialogVisible.value = true
}

const handleApprove = async (row: any) => {
  ElMessageBox.confirm('确定要通过该服务的审核吗？', '审核通过', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'success'
  }).then(async () => {
    try {
      await serviceApi.approveService(row.id)
      ElMessage.success('审核通过成功')
      detailDialogVisible.value = false
      loadServices()
    } catch (error) {
      ElMessage.error('审核通过失败')
    }
  }).catch(() => {
    // 取消操作
    ElMessage.info('已取消审核')
  })
}

const handleReject = (row: any) => {
  currentServiceId.value = row.id
  rejectForm.reason = ''
  rejectDialogVisible.value = true
}

const submitReject = async () => {
  if (!rejectForm.reason.trim()) {
    ElMessage.error('请输入拒绝原因')
    return
  }

  try {
    await serviceApi.rejectService(currentServiceId.value!, rejectForm.reason)
    ElMessage.success('拒绝成功')
    rejectDialogVisible.value = false
    detailDialogVisible.value = false
    loadServices()
  } catch (error) {
    ElMessage.error('拒绝失败')
  }
}

const handleSizeChange = (size: number) => {
  pageSize.value = size
  loadServices()
}

const handleCurrentChange = (current: number) => {
  currentPage.value = current
  loadServices()
}

// 分页后的服务列表
const paginatedServiceList = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  const end = start + pageSize.value
  return serviceList.value.slice(start, end)
})

onMounted(async () => {
  await loadMerchantNames()
  loadServices()
})
</script>

<style scoped>
.service-audit {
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

.form-item-placeholder {
  flex: 1;
}

.search-actions {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-top: 16px;
}

.action-buttons {
  display: flex;
  gap: 8px;
  align-items: center;
  white-space: nowrap;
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

  .form-item-placeholder {
    display: none;
  }

  .pagination {
    margin-top: 16px;
  }
}
</style>
