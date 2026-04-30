
<template>
  <div class="badge-manage">
    <h1 class="page-title">徽章管理</h1>

    <!-- 搜索和新增 -->
    <el-card class="search-card">
      <el-form :model="searchForm" class="search-form">
        <div class="search-row">
          <el-form-item label="徽章名称" class="form-item">
            <el-input v-model="searchForm.name" placeholder="请输入徽章名称" />
          </el-form-item>
          <div class="search-actions">
            <el-button type="primary" @click="loadBadges">刷新</el-button>
            <el-button type="success" @click="handleAdd">新增徽章</el-button>
          </div>
        </div>
      </el-form>
    </el-card>

    <!-- 徽章列表 -->
    <el-card class="list-card">
      <template #header>
        <div class="card-header">
          <span>徽章列表</span>
        </div>
      </template>

      <el-table :data="badgeList" stripe style="width: 100%" v-loading="loading">
        <el-table-column type="index" label="序号" width="80" />
        <el-table-column prop="id" label="徽章ID" width="100" />
        <el-table-column label="点亮图标" width="120">
          <template #default="scope">
            <img v-if="scope.row.iconActive" :src="getImageUrl(scope.row.iconActive)" style="width: 60px; height: 60px; object-fit: contain; border-radius: 50%;" />
          </template>
        </el-table-column>
        <el-table-column prop="name" label="徽章名称" width="150" />
        <el-table-column prop="description" label="描述" min-width="200" />
        <el-table-column prop="conditionType" label="条件类型" width="120">
          <template #default="scope">
            <el-tag v-if="scope.row.conditionType === 'credit'">积分</el-tag>
            <el-tag v-else>{{ scope.row.conditionType }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="conditionValue" label="条件值" width="100" />
        <el-table-column prop="sort" label="排序" width="80" />
        <el-table-column prop="isActive" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.isActive ? 'success' : 'danger'">
              {{ scope.row.isActive ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="240" fixed="right">
          <template #default="scope">
            <div class="action-buttons">
              <el-button type="primary" size="small" @click="handleEdit(scope.row)">编辑</el-button>
              <el-button type="warning" size="small" @click="handleAward(scope.row)">发放</el-button>
              <el-button type="danger" size="small" @click="handleDelete(scope.row)">删除</el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 徽章编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑徽章' : '新增徽章'"
      width="600px"
    >
      <el-form :model="badgeForm" ref="formRef" label-width="120px">
        <el-form-item label="徽章名称" prop="name">
          <el-input v-model="badgeForm.name" placeholder="请输入徽章名称" />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input v-model="badgeForm.description" type="textarea" :rows="2" placeholder="请输入徽章描述" />
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="点亮图标" prop="iconActive">
              <div class="upload-wrapper">
                <el-input v-model="badgeForm.iconActive" placeholder="请上传或输入点亮图" />
                <el-upload
                  class="upload-btn"
                  :show-file-list="false"
                  :before-upload="beforeUpload"
                  :http-request="handleUploadActive"
                >
                  <el-button type="primary" size="small">上传</el-button>
                </el-upload>
              </div>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="未点亮图标" prop="iconInactive">
              <div class="upload-wrapper">
                <el-input v-model="badgeForm.iconInactive" placeholder="请上传或输入未点亮图" />
                <el-upload
                  class="upload-btn"
                  :show-file-list="false"
                  :before-upload="beforeUpload"
                  :http-request="handleUploadInactive"
                >
                  <el-button type="primary" size="small">上传</el-button>
                </el-upload>
              </div>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="条件类型" prop="conditionType">
          <el-select v-model="badgeForm.conditionType" placeholder="请选择条件类型" style="width: 100%;">
            <el-option label="积分" value="credit" />
          </el-select>
        </el-form-item>
        <el-form-item label="条件值" prop="conditionValue">
          <el-input-number v-model="badgeForm.conditionValue" :min="0" placeholder="请输入条件值" style="width: 100%;" />
        </el-form-item>
        <el-form-item label="排序" prop="sort">
          <el-input-number v-model="badgeForm.sort" :min="0" placeholder="请输入排序" style="width: 100%;" />
        </el-form-item>
        <el-form-item label="状态" prop="isActive">
          <el-switch v-model="badgeForm.isActive" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSubmit">确定</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 手动发放徽章对话框 -->
    <el-dialog v-model="awardDialogVisible" title="手动发放徽章" width="400px">
      <el-form :model="awardForm" label-width="100px">
        <el-form-item label="用户ID">
          <el-input-number v-model="awardForm.userId" :min="1" style="width: 100%;" placeholder="请输入用户ID" />
        </el-form-item>
        <el-form-item label="徽章">
          <el-tag>{{ selectedBadgeName }}</el-tag>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="awardDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleAwardSubmit">发放</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance } from 'element-plus'
import { getAllBadges, createBadge, updateBadge, deleteBadge, awardBadgeToUser } from '../../api/admin/badge'
import request from '../../api/request'
import { getImageUrl } from '../../utils/url'

interface Badge {
  id: number
  name: string
  description: string
  iconActive: string
  iconInactive: string
  conditionType: string
  conditionValue: number
  sort: number
  isActive: number
  createTime: string
}

interface BadgeForm {
  id: number | null
  name: string
  description: string
  iconActive: string
  iconInactive: string
  conditionType: string
  conditionValue: number
  sort: number
  isActive: number
}

interface AwardForm {
  userId: number | null
  badgeId: number | null
}

interface SearchForm {
  name: string
}

const loading = ref(false)
const badgeList = ref<Badge[]>([])
const dialogVisible = ref(false)
const awardDialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref<FormInstance>()
const selectedBadgeName = ref('')

const searchForm = reactive<SearchForm>({
  name: ''
})

const badgeForm = reactive<BadgeForm>({
  id: null,
  name: '',
  description: '',
  iconActive: '',
  iconInactive: '',
  conditionType: 'credit',
  conditionValue: 0,
  sort: 0,
  isActive: 1
})

const awardForm = reactive<AwardForm>({
  userId: null,
  badgeId: null
})

const loadBadges = async () => {
  loading.value = true
  try {
    const res = await getAllBadges()
    badgeList.value = res.data.data || res.data
  } catch (err) {
    ElMessage.error('加载失败')
  } finally {
    loading.value = false
  }
}

const resetForm = () => {
  badgeForm.id = null
  badgeForm.name = ''
  badgeForm.description = ''
  badgeForm.iconActive = ''
  badgeForm.iconInactive = ''
  badgeForm.conditionType = 'credit'
  badgeForm.conditionValue = 0
  badgeForm.sort = 0
  badgeForm.isActive = 1
}

const handleAdd = () => {
  isEdit.value = false
  resetForm()
  dialogVisible.value = true
}

const handleEdit = (row: Badge) => {
  isEdit.value = true
  badgeForm.id = row.id
  badgeForm.name = row.name
  badgeForm.description = row.description
  badgeForm.iconActive = row.iconActive
  badgeForm.iconInactive = row.iconInactive
  badgeForm.conditionType = row.conditionType
  badgeForm.conditionValue = row.conditionValue
  badgeForm.sort = row.sort
  badgeForm.isActive = row.isActive
  dialogVisible.value = true
}

const handleDelete = (row: Badge) => {
  ElMessageBox.confirm('确定要删除这个徽章吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await deleteBadge(row.id)
      ElMessage.success('删除成功')
      loadBadges()
    } catch (err) {
      ElMessage.error('删除失败')
    }
  }).catch(() => {})
}

const handleSubmit = async () => {
  try {
    if (isEdit.value) {
      await updateBadge(badgeForm)
      ElMessage.success('更新成功')
    } else {
      await createBadge(badgeForm)
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    loadBadges()
  } catch (err) {
    ElMessage.error('操作失败')
  }
}

const handleAward = (row: Badge) => {
  selectedBadgeName.value = row.name
  awardForm.badgeId = row.id
  awardForm.userId = null
  awardDialogVisible.value = true
}

const handleAwardSubmit = async () => {
  if (!awardForm.userId) {
    ElMessage.error('请输入用户ID')
    return
  }
  try {
    await awardBadgeToUser(awardForm.userId, awardForm.badgeId!)
    ElMessage.success('发放成功')
    awardDialogVisible.value = false
  } catch (err) {
    ElMessage.error('发放失败')
  }
}

const beforeUpload = (file: File) => {
  const isJPG = file.type === 'image/jpeg'
  const isPNG = file.type === 'image/png'
  const isJPG2 = file.type === 'image/jpg'
  const isLt2M = file.size / 1024 / 1024 < 2
  if (!isJPG && !isPNG && !isJPG2) {    ElMessage.error('上传图片只能是 JPG 或 PNG 格式!')
    return false
  }
  if (!isLt2M) {
    ElMessage.error('上传图片大小不能超过 2MB!')
    return false
  }
  return true
}

const handleUploadActive = async (options: any) => {
  const formData = new FormData()
  formData.append('file', options.file)
  try {
    const res = await request({
      url: '/api/files/badge-upload',
      method: 'post',
      data: formData,
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })
    badgeForm.iconActive = res.data.data || res.data
    ElMessage.success('上传成功')
  } catch (err) {
    ElMessage.error('上传失败')
  }
}

const handleUploadInactive = async (options: any) => {
  const formData = new FormData()
  formData.append('file', options.file)
  try {
    const res = await request({
      url: '/api/files/badge-upload',
      method: 'post',
      data: formData,
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })
    badgeForm.iconInactive = res.data.data || res.data
    ElMessage.success('上传成功')
  } catch (err) {
    ElMessage.error('上传失败')
  }
}

onMounted(() => {
  loadBadges()
})
</script>

<style scoped>
.badge-manage {
  padding: 20px;
}

.page-title {
  margin-bottom: 20px;
  font-size: 24px;
  font-weight: bold;
}

.search-card {
  margin-bottom: 20px;
}

.search-form {
  width: 100%;
}

.search-row {
  display: flex;
  align-items: center;
  gap: 20px;
}

.form-item {
  margin-bottom: 0;
  min-width: 200px;
}

.search-actions {
  display: flex;
  gap: 10px;
  margin-left: auto;
}

.list-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
}

.action-buttons {
  display: flex;
  gap: 10px;
}

.upload-wrapper {
  display: flex;
  gap: 10px;
  width: 100%;
}

.upload-wrapper .el-input {
  flex: 1;
}
</style>
