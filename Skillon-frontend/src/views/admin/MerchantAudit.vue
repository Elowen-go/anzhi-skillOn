<template>
  <div class="merchant-audit">
    <h1 class="page-title">商家审核</h1>

    <!-- 搜索和筛选 -->
    <el-card class="search-card">
      <el-form :model="searchForm" layout="inline" class="search-form">
        <el-form-item label="商家名称" style="flex: 1; min-width: 200px;">
          <el-input v-model="searchForm.merchantName" placeholder="请输入商家名称" style="width: 100%;" />
        </el-form-item>
        <el-form-item label="手机号" style="flex: 1; min-width: 200px;">
          <el-input v-model="searchForm.contactPhone" placeholder="请输入手机号" style="width: 100%;" />
        </el-form-item>
        <el-form-item label="状态" style="flex: 1; min-width: 150px;">
          <el-select v-model="searchForm.status" placeholder="请选择状态" style="width: 100%;">
            <el-option label="全部" value="" />
            <el-option label="待审核" value="0" />
            <el-option label="已通过" value="1" />
            <el-option label="已拒绝" value="2" />
          </el-select>
        </el-form-item>
        <el-form-item style="flex: 0 0 auto;">
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="resetForm" style="margin-left: 8px;">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 商家列表 -->
    <el-card class="list-card">
      <template #header>
        <div class="card-header">
          <span>待审核商家列表</span>
        </div>
      </template>

      <el-table :data="merchantList" stripe style="width: 100%" v-loading="loading">
        <el-table-column type="index" label="序号" width="80"></el-table-column>
        <el-table-column prop="id" label="商家ID" width="100"></el-table-column>
        <el-table-column prop="merchantName" label="商家名称" width="150"></el-table-column>
        <el-table-column prop="contactName" label="联系人" width="120"></el-table-column>
        <el-table-column prop="contactPhone" label="手机号" width="150"></el-table-column>
        <el-table-column prop="contactEmail" label="邮箱" width="200"></el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180"></el-table-column>
        <el-table-column label="操作" width="200">
          <template #default="scope">
            <el-button type="primary" size="small" @click="handleView(scope.row)">
              查看
            </el-button>
            <el-button type="success" size="small" @click="handleApprove(scope.row)" v-if="scope.row.status === 0">
              通过
            </el-button>
            <el-button type="danger" size="small" @click="handleReject(scope.row)" v-if="scope.row.status === 0">
              拒绝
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

    <!-- 查看商家详情对话框 -->
    <el-dialog
      v-model="detailDialogVisible"
      title="商家详情"
      width="600px"
    >
      <el-descriptions :column="2" border>
        <el-descriptions-item label="商家ID">{{ currentMerchant?.id }}</el-descriptions-item>
        <el-descriptions-item label="商家名称">{{ currentMerchant?.merchantName }}</el-descriptions-item>
        <el-descriptions-item label="联系人">{{ currentMerchant?.contactName }}</el-descriptions-item>
        <el-descriptions-item label="手机号">{{ currentMerchant?.contactPhone }}</el-descriptions-item>
        <el-descriptions-item label="邮箱">{{ currentMerchant?.contactEmail }}</el-descriptions-item>
        <el-descriptions-item label="地址">{{ currentMerchant?.address }}</el-descriptions-item>
        <el-descriptions-item label="状态" :span="2">
          <el-tag :type="getStatusType(currentMerchant?.status)">
            {{ getStatusText(currentMerchant?.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ currentMerchant?.createTime }}</el-descriptions-item>
        <el-descriptions-item label="更新时间">{{ currentMerchant?.updateTime }}</el-descriptions-item>
        <el-descriptions-item label="营业执照" :span="2">
          <el-image
            v-if="currentMerchant?.businessLicense"
            :src="getImageUrl(currentMerchant?.businessLicense)"
            fit="cover"
            style="width: 100%; max-height: 300px;"
          />
          <span v-else>无营业执照</span>
        </el-descriptions-item>
        <el-descriptions-item label="商家描述" :span="2">
          {{ currentMerchant?.description || '无描述' }}
        </el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="detailDialogVisible = false">关闭</el-button>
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
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { merchantApi } from '../../api/merchant'
import { getImageUrl } from '../../utils/url'

const loading = ref(false)

const searchForm = reactive({
  merchantName: '',
  contactPhone: '',
  status: ''
})

const merchantList = ref<any[]>([])
const currentMerchant = ref<any>(null)
const currentMerchantId = ref<number | null>(null)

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

const loadMerchants = async () => {
  loading.value = true
  try {
    const params: any = {
      page: currentPage.value,
      size: pageSize.value
    }
    if (searchForm.merchantName) params.name = searchForm.merchantName
    if (searchForm.contactPhone) params.phone = searchForm.contactPhone
    if (searchForm.status) params.status = parseInt(searchForm.status)

    const res: any = await merchantApi.getMerchantList(params)
    if (res.code === 200 && res.data) {
      merchantList.value = res.data.data || []
      total.value = res.data.total || 0
    }
  } catch (error) {
    ElMessage.error('加载商家列表失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  currentPage.value = 1
  loadMerchants()
}

const resetForm = () => {
  searchForm.merchantName = ''
  searchForm.contactPhone = ''
  searchForm.status = ''
  handleSearch()
}

const handleView = (row: any) => {
  currentMerchant.value = { ...row }
  detailDialogVisible.value = true
}

const handleApprove = async (row: any) => {
  ElMessageBox.confirm('确定要通过该商家的审核吗？', '审核通过', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'success'
  }).then(async () => {
    try {
      await merchantApi.approveMerchant(row.id)
      ElMessage.success('审核通过成功')
      loadMerchants()
    } catch (error) {
      ElMessage.error('审核通过失败')
    }
  }).catch(() => {
    // 取消操作
    ElMessage.info('已取消审核')
  })
}

const handleReject = (row: any) => {
  currentMerchantId.value = row.id
  rejectForm.reason = ''
  rejectDialogVisible.value = true
}

const submitReject = async () => {
  if (!rejectForm.reason.trim()) {
    ElMessage.error('请输入拒绝原因')
    return
  }

  try {
    await merchantApi.rejectMerchant(currentMerchantId.value!, rejectForm.reason)
    ElMessage.success('拒绝成功')
    rejectDialogVisible.value = false
    loadMerchants()
  } catch (error) {
    ElMessage.error('拒绝失败')
  }
}

const handleSizeChange = (size: number) => {
  pageSize.value = size
  loadMerchants()
}

const handleCurrentChange = (current: number) => {
  currentPage.value = current
  loadMerchants()
}

onMounted(() => {
  loadMerchants()
})
</script>

<style scoped>
.merchant-audit {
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
  display: flex;
  align-items: center;
  gap: 16px;
  flex-wrap: wrap;
}

.search-form .el-form-item {
  margin-right: 0;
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