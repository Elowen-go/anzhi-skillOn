<template>
  <div class="merchant-manage">
    <h1 class="page-title">商家管理</h1>
    
    <!-- 搜索和筛选 -->
    <el-card class="search-card">
      <el-form :model="searchForm" layout="inline">
        <el-form-item label="商家名称">
          <el-input v-model="searchForm.name" placeholder="请输入商家名称" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="searchForm.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态">
            <el-option label="全部" value="" />
            <el-option label="启用" value="1" />
            <el-option label="禁用" value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="resetForm">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>
    
    <!-- 商家列表 -->
    <el-card class="list-card">
      <template #header>
        <div class="card-header">
          <span>商家列表</span>
          <el-button type="primary" @click="handleAdd">新增商家</el-button>
        </div>
      </template>
      
      <el-table :data="merchantList" stripe style="width: 100%">
        <el-table-column type="index" label="序号" width="80"></el-table-column>
        <el-table-column prop="id" label="商家ID" width="100"></el-table-column>
        <el-table-column prop="name" label="商家名称" width="150"></el-table-column>
        <el-table-column prop="contactName" label="联系人" width="120"></el-table-column>
        <el-table-column prop="phone" label="手机号" width="150"></el-table-column>
        <el-table-column prop="email" label="邮箱" width="200"></el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-switch
              v-model="scope.row.status"
              active-text="启用"
              inactive-text="禁用"
              @change="handleStatusChange(scope.row)"
            />
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180"></el-table-column>
        <el-table-column label="操作" width="200">
          <template #default="scope">
            <el-button type="primary" size="small" @click="handleEdit(scope.row)">
              编辑
            </el-button>
            <el-button type="danger" size="small" @click="handleDelete(scope.row.id)">
              删除
            </el-button>
            <el-button type="info" size="small" @click="handleView(scope.row)">
              查看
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
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'

// 搜索表单
const searchForm = reactive({
  name: '',
  phone: '',
  status: ''
})

// 商家列表
const merchantList = ref([
  {
    id: 1,
    name: '编程学院',
    contactName: '张老师',
    phone: '13800138001',
    email: 'merchant1@example.com',
    status: 1,
    createTime: '2026-04-01 00:00:00'
  },
  {
    id: 2,
    name: '设计工作室',
    contactName: '李设计师',
    phone: '13800138002',
    email: 'merchant2@example.com',
    status: 1,
    createTime: '2026-04-02 00:00:00'
  },
  {
    id: 3,
    name: '语言培训中心',
    contactName: '王老师',
    phone: '13800138003',
    email: 'merchant3@example.com',
    status: 0,
    createTime: '2026-04-03 00:00:00'
  }
])

// 分页
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(3)

// 搜索
const handleSearch = () => {
  console.log('搜索:', searchForm)
  // 模拟搜索
}

// 重置
const resetForm = () => {
  searchForm.name = ''
  searchForm.phone = ''
  searchForm.status = ''
}

// 新增
const handleAdd = () => {
  console.log('新增商家')
  // 跳转到新增商家页面
}

// 编辑
const handleEdit = (row: any) => {
  console.log('编辑商家:', row)
  // 跳转到编辑商家页面
}

// 删除
const handleDelete = (_id: number) => {
  ElMessageBox.confirm('确定要删除这个商家吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    // 模拟删除
    ElMessage.success('删除成功')
  }).catch(() => {
    // 取消删除
  })
}

// 查看
const handleView = (row: any) => {
  console.log('查看商家:', row)
  // 跳转到商家详情页
}

// 状态变更
const handleStatusChange = (row: any) => {
  console.log('状态变更:', row)
  // 模拟状态变更
  ElMessage.success(row.status ? '启用成功' : '禁用成功')
}

// 分页
const handleSizeChange = (size: number) => {
  pageSize.value = size
  // 模拟分页
}

const handleCurrentChange = (current: number) => {
  currentPage.value = current
  // 模拟分页
}

onMounted(() => {
  // 模拟数据加载
  console.log('MerchantManage loaded')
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

/* 响应式设计 */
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