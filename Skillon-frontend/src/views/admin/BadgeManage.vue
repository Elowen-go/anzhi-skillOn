
&lt;template&gt;
  &lt;div class="badge-manage"&gt;
    &lt;h1 class="page-title"&gt;徽章管理&lt;/h1&gt;

    &lt;!-- 搜索和新增 --&gt;
    &lt;el-card class="search-card"&gt;
      &lt;el-form :model="searchForm" class="search-form"&gt;
        &lt;div class="search-row"&gt;
          &lt;el-form-item label="徽章名称" class="form-item"&gt;
            &lt;el-input v-model="searchForm.name" placeholder="请输入徽章名称" /&gt;
          &lt;/el-form-item&gt;
          &lt;div class="search-actions"&gt;
            &lt;el-button type="primary" @click="loadBadges"&gt;刷新&lt;/el-button&gt;
            &lt;el-button type="success" @click="handleAdd"&gt;新增徽章&lt;/el-button&gt;
          &lt;/div&gt;
        &lt;/div&gt;
      &lt;/el-form&gt;
    &lt;/el-card&gt;

    &lt;!-- 徽章列表 --&gt;
    &lt;el-card class="list-card"&gt;
      &lt;template #header&gt;
        &lt;div class="card-header"&gt;
          &lt;span&gt;徽章列表&lt;/span&gt;
        &lt;/div&gt;
      &lt;/template&gt;

      &lt;el-table :data="badgeList" stripe style="width: 100%" v-loading="loading"&gt;
        &lt;el-table-column type="index" label="序号" width="80"&gt;&lt;/el-table-column&gt;
        &lt;el-table-column prop="id" label="徽章ID" width="100"&gt;&lt;/el-table-column&gt;
        &lt;el-table-column label="点亮图标" width="120"&gt;
          &lt;template #default="scope"&gt;
            &lt;img v-if="scope.row.iconActive" :src="scope.row.iconActive" style="width: 60px; height: 60px; object-fit: contain; border-radius: 50%;" /&gt;
          &lt;/template&gt;
        &lt;/el-table-column&gt;
        &lt;el-table-column prop="name" label="徽章名称" width="150"&gt;&lt;/el-table-column&gt;
        &lt;el-table-column prop="description" label="描述" min-width="200"&gt;&lt;/el-table-column&gt;
        &lt;el-table-column prop="conditionType" label="条件类型" width="120"&gt;
          &lt;template #default="scope"&gt;
            &lt;el-tag v-if="scope.row.conditionType === 'credit'"&gt;积分&lt;/el-tag&gt;
            &lt;el-tag v-else&gt;{{ scope.row.conditionType }}&lt;/el-tag&gt;
          &lt;/template&gt;
        &lt;/el-table-column&gt;
        &lt;el-table-column prop="conditionValue" label="条件值" width="100"&gt;&lt;/el-table-column&gt;
        &lt;el-table-column prop="sort" label="排序" width="80"&gt;&lt;/el-table-column&gt;
        &lt;el-table-column prop="isActive" label="状态" width="100"&gt;
          &lt;template #default="scope"&gt;
            &lt;el-tag :type="scope.row.isActive ? 'success' : 'danger'"&gt;
              {{ scope.row.isActive ? '启用' : '禁用' }}
            &lt;/el-tag&gt;
          &lt;/template&gt;
        &lt;/el-table-column&gt;
        &lt;el-table-column prop="createTime" label="创建时间" width="180"&gt;&lt;/el-table-column&gt;
        &lt;el-table-column label="操作" width="240" fixed="right"&gt;
          &lt;template #default="scope"&gt;
            &lt;div class="action-buttons"&gt;
              &lt;el-button type="primary" size="small" @click="handleEdit(scope.row)"&gt;
                编辑
              &lt;/el-button&gt;
              &lt;el-button type="warning" size="small" @click="handleAward(scope.row)"&gt;
                发放
              &lt;/el-button&gt;
              &lt;el-button type="danger" size="small" @click="handleDelete(scope.row)"&gt;
                删除
              &lt;/el-button&gt;
            &lt;/div&gt;
          &lt;/template&gt;
        &lt;/el-table-column&gt;
      &lt;/el-table&gt;
    &lt;/el-card&gt;

    &lt;!-- 徽章编辑对话框 --&gt;
    &lt;el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑徽章' : '新增徽章'"
      width="600px"
    &gt;
      &lt;el-form :model="badgeForm" ref="formRef" label-width="120px"&gt;
        &lt;el-form-item label="徽章名称" prop="name"&gt;
          &lt;el-input v-model="badgeForm.name" placeholder="请输入徽章名称" /&gt;
        &lt;/el-form-item&gt;
        &lt;el-form-item label="描述" prop="description"&gt;
          &lt;el-input v-model="badgeForm.description" type="textarea" :rows="2" placeholder="请输入徽章描述" /&gt;
        &lt;/el-form-item&gt;
        &lt;el-row :gutter="20"&gt;
          &lt;el-col :span="12"&gt;
            &lt;el-form-item label="点亮图标" prop="iconActive"&gt;
              &lt;div class="upload-wrapper"&gt;
                &lt;el-input v-model="badgeForm.iconActive" placeholder="请上传或输入点亮图" /&gt;
                &lt;el-upload
                  class="upload-btn"
                  :show-file-list="false"
                  :before-upload="beforeUpload"
                  :http-request="handleUploadActive"
                &gt;
                  &lt;el-button type="primary" size="small"&gt;上传&lt;/el-button&gt;
                &lt;/el-upload&gt;
              &lt;/div&gt;
            &lt;/el-form-item&gt;
          &lt;/el-col&gt;
          &lt;el-col :span="12"&gt;
            &lt;el-form-item label="未点亮图标" prop="iconInactive"&gt;
              &lt;div class="upload-wrapper"&gt;
                &lt;el-input v-model="badgeForm.iconInactive" placeholder="请上传或输入未点亮图" /&gt;
                &lt;el-upload
                  class="upload-btn"
                  :show-file-list="false"
                  :before-upload="beforeUpload"
                  :http-request="handleUploadInactive"
                &gt;
                  &lt;el-button type="primary" size="small"&gt;上传&lt;/el-button&gt;
                &lt;/el-upload&gt;
              &lt;/div&gt;
            &lt;/el-form-item&gt;
          &lt;/el-col&gt;
        &lt;/el-row&gt;
        &lt;el-form-item label="条件类型" prop="conditionType"&gt;
          &lt;el-select v-model="badgeForm.conditionType" placeholder="请选择条件类型" style="width: 100%;"&gt;
            &lt;el-option label="积分" value="credit" /&gt;
          &lt;/el-select&gt;
        &lt;/el-form-item&gt;
        &lt;el-form-item label="条件值" prop="conditionValue"&gt;
          &lt;el-input-number v-model="badgeForm.conditionValue" :min="0" placeholder="请输入条件值" style="width: 100%;" /&gt;
        &lt;/el-form-item&gt;
        &lt;el-form-item label="排序" prop="sort"&gt;
          &lt;el-input-number v-model="badgeForm.sort" :min="0" placeholder="请输入排序" style="width: 100%;" /&gt;
        &lt;/el-form-item&gt;
        &lt;el-form-item label="状态" prop="isActive"&gt;
          &lt;el-switch v-model="badgeForm.isActive" :active-value="1" :inactive-value="0" /&gt;
        &lt;/el-form-item&gt;
      &lt;/el-form&gt;
      &lt;template #footer&gt;
        &lt;span class="dialog-footer"&gt;
          &lt;el-button @click="dialogVisible = false"&gt;取消&lt;/el-button&gt;
          &lt;el-button type="primary" @click="handleSubmit"&gt;确定&lt;/el-button&gt;
        &lt;/span&gt;
      &lt;/template&gt;
    &lt;/el-dialog&gt;

    &lt;!-- 手动发放徽章对话框 --&gt;
    &lt;el-dialog v-model="awardDialogVisible" title="手动发放徽章" width="400px"&gt;
      &lt;el-form :model="awardForm" label-width="100px"&gt;
        &lt;el-form-item label="用户ID"&gt;
          &lt;el-input-number v-model="awardForm.userId" :min="1" style="width: 100%;" placeholder="请输入用户ID" /&gt;
        &lt;/el-form-item&gt;
        &lt;el-form-item label="徽章"&gt;
          &lt;el-tag&gt;{{ selectedBadgeName &lt;/el-tag&gt;
        &lt;/el-form-item&gt;
      &lt;/el-form&gt;
      &lt;template #footer&gt;
        &lt;span class="dialog-footer"&gt;
          &lt;el-button @click="awardDialogVisible = false"&gt;取消&lt;/el-button&gt;
          &lt;el-button type="primary" @click="handleAwardSubmit"&gt;发放&lt;/el-button&gt;
        &lt;/span&gt;
      &lt;/template&gt;
    &lt;/el-dialog&gt;
  &lt;/div&gt;
&lt;/template&gt;

&lt;script setup&gt;
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getAllBadges, createBadge, updateBadge, deleteBadge, awardBadgeToUser } from '@/api/admin/badge'
import request from '@/utils/request'

const loading = ref(false)
const badgeList = ref([])
const dialogVisible = ref(false)
const awardDialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const selectedBadgeName = ref('')

const searchForm = reactive({
  name: ''
})

const badgeForm = reactive({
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

const awardForm = reactive({
  userId: null,
  badgeId: null
})

const loadBadges = async () =&gt; {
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

const resetForm = () =&gt; {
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

const handleAdd = () =&gt; {
  isEdit.value = false
  resetForm()
  dialogVisible.value = true
}

const handleEdit = (row) =&gt; {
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

const handleDelete = (row) =&gt; {
  ElMessageBox.confirm('确定要删除这个徽章吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () =&gt; {
    try {
      await deleteBadge(row.id)
      ElMessage.success('删除成功')
      loadBadges()
    } catch (err) {
      ElMessage.error('删除失败')
    }
  }).catch(() =&gt; {})
}

const handleSubmit = async () =&gt; {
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

const handleAward = (row) =&gt; {
  selectedBadgeName.value = row.name
  awardForm.badgeId = row.id
  awardForm.userId = null
  awardDialogVisible.value = true
}

const handleAwardSubmit = async () =&gt; {
  try {
    await awardBadgeToUser(awardForm.userId, awardForm.badgeId)
    ElMessage.success('发放成功')
    awardDialogVisible.value = false
  } catch (err) {
    ElMessage.error('发放失败')
  }
}

const beforeUpload = (file) =&gt; {
  const isJPG = file.type === 'image/jpeg'
  const isPNG = file.type === 'image/png'
  const isJPG2 = file.type === 'image/jpg'
  const isLt2M = file.size / 1024 / 1024 &lt; 2
  if (!isJPG &amp;&amp; !isPNG &amp;&amp; !isJPG2) {
    ElMessage.error('上传图片只能是 JPG 或 PNG 格式!')
    return false
  }
  if (!isLt2M) {
    ElMessage.error('上传图片大小不能超过 2MB!')
    return false
  }
  return true
}

const handleUploadActive = async (options) =&gt; {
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

const handleUploadInactive = async (options) =&gt; {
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

onMounted(() =&gt; {
  loadBadges()
})
&lt;/script&gt;

&lt;style scoped&gt;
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
&lt;/style&gt;
