<template>
  <div class="merchant-manage">
    <h1 class="page-title">商家管理</h1>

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
            <el-option label="启用" value="1" />
            <el-option label="禁用" value="0" />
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
          <span>商家列表</span>
        </div>
      </template>

      <el-table :data="merchantList" stripe style="width: 100%" v-loading="loading">
        <el-table-column type="index" label="序号" width="80"></el-table-column>
        <el-table-column prop="id" label="商家ID" width="100"></el-table-column>
        <el-table-column prop="merchantName" label="商家名称" width="150"></el-table-column>
        <el-table-column prop="contactName" label="联系人" width="120"></el-table-column>
        <el-table-column prop="contactPhone" label="手机号" width="150"></el-table-column>
        <el-table-column prop="contactEmail" label="邮箱" width="200"></el-table-column>
        <el-table-column prop="isEnabled" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.isEnabled === 1 ? 'success' : 'danger'">
              {{ scope.row.isEnabled === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180"></el-table-column>
        <el-table-column label="操作" width="150">
          <template #default="scope">
            <el-button type="info" size="small" @click="handleView(scope.row)">
              查看
            </el-button>
            <el-button
              :type="scope.row.isEnabled === 1 ? 'warning' : 'success'"
              size="small"
              @click="handleStatusChange(scope.row)"
            >
              {{ scope.row.isEnabled === 1 ? '禁用' : '启用' }}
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
      width="500px"
    >
      <el-descriptions :column="1" border>
        <el-descriptions-item label="商家ID">{{ currentMerchant?.id }}</el-descriptions-item>
        <el-descriptions-item label="商家名称">{{ currentMerchant?.merchantName }}</el-descriptions-item>
        <el-descriptions-item label="联系人">{{ currentMerchant?.contactName }}</el-descriptions-item>
        <el-descriptions-item label="手机号">{{ currentMerchant?.contactPhone }}</el-descriptions-item>
        <el-descriptions-item label="邮箱">{{ currentMerchant?.contactEmail }}</el-descriptions-item>
        <el-descriptions-item label="地址">{{ currentMerchant?.address }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="currentMerchant?.isEnabled === 1 ? 'success' : 'danger'">
            {{ currentMerchant?.isEnabled === 1 ? '启用' : '禁用' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ currentMerchant?.createTime }}</el-descriptions-item>
        <el-descriptions-item label="更新时间">{{ currentMerchant?.updateTime }}</el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="detailDialogVisible = false">关闭</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { merchantApi } from '../../api/merchant'

const loading = ref(false)

const searchForm = reactive({
  merchantName: '',
  contactPhone: '',
  status: ''
})

const merchantList = ref<any[]>([])
const currentMerchant = ref<any>(null)

const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const detailDialogVisible = ref(false)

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
    console.error('加载商家列表失败:', error)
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

const handleStatusChange = async (row: any) => {
  const newStatus = row.isEnabled === 1 ? 0 : 1
  try {
    await merchantApi.updateMerchantStatus(row.id, newStatus)
    ElMessage.success(newStatus === 1 ? '启用成功' : '禁用成功')
    loadMerchants()
  } catch (error) {
    ElMessage.error('状态变更失败')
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
.merchant-manage {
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