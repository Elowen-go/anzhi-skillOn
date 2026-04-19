<template>
  <div class="category-manage">
    <h1 class="page-title">分类管理</h1>

    <!-- 搜索和新增 -->
    <el-card class="search-card">
      <el-form :model="searchForm" class="search-form">
        <div class="search-row">
          <el-form-item label="分类名称" class="form-item">
            <el-input v-model="searchForm.name" placeholder="请输入分类名称" />
          </el-form-item>
          <div class="search-actions">
            <el-button type="primary" @click="handleSearch">搜索</el-button>
            <el-button @click="resetForm">重置</el-button>
            <el-button type="success" @click="handleAdd">新增分类</el-button>
          </div>
        </div>
      </el-form>
    </el-card>

    <!-- 分类列表 -->
    <el-card class="list-card">
      <template #header>
        <div class="card-header">
          <span>分类列表</span>
        </div>
      </template>

      <el-table :data="categoryList" stripe style="width: 100%" v-loading="loading">
        <el-table-column type="index" label="序号" width="80"></el-table-column>
        <el-table-column prop="id" label="分类ID" width="100"></el-table-column>
        <el-table-column prop="name" label="分类名称" width="200"></el-table-column>
        <el-table-column prop="parentId" label="父级ID" width="100">
          <template #default="scope">
            {{ scope.row.parentId || '无' }}
          </template>
        </el-table-column>
        <el-table-column prop="level" label="层级" width="100"></el-table-column>
        <el-table-column prop="sort" label="排序" width="100"></el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180"></el-table-column>
        <el-table-column label="操作" width="160">
          <template #default="scope">
            <div class="action-buttons">
              <el-button type="primary" size="small" @click="handleEdit(scope.row)">
                编辑
              </el-button>
              <el-button type="danger" size="small" @click="handleDelete(scope.row)">
                删除
              </el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 分类编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑分类' : '新增分类'"
      width="500px"
    >
      <el-form :model="categoryForm" ref="formRef" label-width="100px">
        <el-form-item label="分类名称" prop="name">
          <el-input v-model="categoryForm.name" placeholder="请输入分类名称" />
        </el-form-item>
        <el-form-item label="父级分类" prop="parentId">
          <el-select v-model="categoryForm.parentId" placeholder="请选择父级分类" style="width: 100%;" clearable>
            <el-option label="无（顶级分类）" :value="null" />
            <el-option 
              v-for="category in categoryList" 
              :key="category.id" 
              :label="category.name" 
              :value="category.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="层级" prop="level">
          <el-input-number 
            v-model="categoryForm.level" 
            :min="1" 
            :max="3" 
            placeholder="请输入层级"
            style="width: 100%;"
          />
        </el-form-item>
        <el-form-item label="排序" prop="sort">
          <el-input-number 
            v-model="categoryForm.sort" 
            :min="0" 
            placeholder="请输入排序"
            style="width: 100%;"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSubmit">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { categoryApi } from '../../api/category'

const loading = ref(false)

const searchForm = reactive({
  name: ''
})

const categoryList = ref<any[]>([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const currentCategoryId = ref<number | null>(null)

const categoryForm = reactive({
  name: '',
  parentId: undefined as number | undefined,
  level: 1,
  sort: 0
})

const formRef = ref()

const loadCategories = async () => {
  loading.value = true
  try {
    const response: any = await categoryApi.getAllCategories(searchForm.name || undefined)
    categoryList.value = response.data || response || []
  } catch (error) {
    console.error('加载分类列表失败:', error)
    ElMessage.error('加载分类列表失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  loadCategories()
}

const resetForm = () => {
  searchForm.name = ''
  loadCategories()
}

const handleAdd = () => {
  isEdit.value = false
  currentCategoryId.value = null
  Object.assign(categoryForm, {
    name: '',
    parentId: undefined,
    level: 1,
    sort: 0
  })
  dialogVisible.value = true
}

const handleEdit = (row: any) => {
  isEdit.value = true
  currentCategoryId.value = row.id
  Object.assign(categoryForm, {
    name: row.name,
    parentId: row.parentId,
    level: row.level,
    sort: row.sort
  })
  dialogVisible.value = true
}

const handleDelete = async (row: any) => {
  ElMessageBox.confirm(`确定要删除分类「${row.name}」吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await categoryApi.deleteCategory(row.id)
      ElMessage.success('删除成功')
      loadCategories()
    } catch (error) {
      ElMessage.error('删除失败')
      console.error('删除分类失败:', error)
    }
  }).catch(() => {
    // 取消删除
  })
}

const handleSubmit = async () => {
  if (!categoryForm.name.trim()) {
    ElMessage.error('请输入分类名称')
    return
  }

  try {
    if (isEdit.value && currentCategoryId.value) {
      await categoryApi.updateCategory(currentCategoryId.value, categoryForm)
      ElMessage.success('更新成功')
    } else {
      await categoryApi.createCategory(categoryForm)
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    loadCategories()
  } catch (error) {
    ElMessage.error('操作失败')
    console.error('提交分类失败:', error)
  }
}

onMounted(() => {
  loadCategories()
})
</script>

<style scoped>
.category-manage {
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
}

.form-item {
  flex: 1;
  min-width: 200px;
  margin-bottom: 0;
}

.search-actions {
  display: flex;
  align-items: center;
  gap: 12px;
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
    align-items: flex-start;
  }

  .form-item {
    width: 100%;
  }

  .search-actions {
    width: 100%;
  }
}
</style>
