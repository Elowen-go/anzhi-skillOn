<template>
  <div class="create-skill-container">
    <el-card class="create-skill-card">
      <template #header>
        <div class="card-header">
          <h2>{{ isEditMode ? '确定编辑' : '发布技能' }}</h2>
        </div>
      </template>
      <el-form :model="skillForm" label-width="120px" class="create-skill-form">
        <el-form-item label="技能标题" required>
          <el-input v-model="skillForm.title" placeholder="请输入技能标题" />
        </el-form-item>
        <el-form-item label="我能提供" required>
          <el-input
            v-model="skillForm.iCan"
            type="textarea"
            :rows="3"
            placeholder="请详细描述您能提供的技能"
          />
        </el-form-item>
        <el-form-item label="我想学习" required>
          <el-input
            v-model="skillForm.iWant"
            type="textarea"
            :rows="3"
            placeholder="请详细描述您想要学习的技能"
          />
        </el-form-item>
        <el-form-item label="技能分类" required>
          <el-select v-model="skillForm.categoryId" placeholder="请选择技能分类">
            <el-option
              v-for="category in categories"
              :key="category.id"
              :label="category.name"
              :value="String(category.id)"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="所在城市" required>
          <el-input v-model="skillForm.city" placeholder="请输入您所在的城市" />
        </el-form-item>
        <el-form-item label="学习类型" required>
          <el-select v-model="skillForm.learnType" placeholder="请选择学习类型">
            <el-option label="线上" value="0" />
            <el-option label="线下" value="1" />
          </el-select>
        </el-form-item>
        <el-form-item label="技能描述" required>
          <el-input
            v-model="skillForm.description"
            type="textarea"
            :rows="4"
            placeholder="请详细描述您的技能和交换需求"
          />
        </el-form-item>
        <el-form-item label="封面图片">
          <el-upload
            class="cover-image-uploader"
            :show-file-list="false"
            :on-success="handleCoverImageSuccess"
            :before-upload="beforeCoverImageUpload"
            action="/api/files/upload"
          >
            <img v-if="skillForm.coverImage" :src="skillForm.coverImage" class="cover-image" />
            <el-icon v-else class="cover-image-uploader-icon"><Plus /></el-icon>
          </el-upload>
          <div class="cover-image-tip">建议上传 400x300 像素的图片</div>
        </el-form-item>
        <el-form-item label="技能标签">
          <el-input
            v-model="tagInput"
            placeholder="请输入技能标签，按回车键添加"
            @keyup.enter="addTag"
          />
          <div class="tags-container">
            <el-tag
              v-for="(tag, index) in skillForm.tags"
              :key="index"
              closable
              @close="removeTag(index)"
            >
              {{ tag }}
            </el-tag>
          </div>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="submitForm" :loading="loading">
            {{ isEditMode ? '编辑技能' : '发布技能' }}
          </el-button>
          <el-button @click="resetForm">重置</el-button>
          <el-button @click="navigateBack">返回</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script lang="ts" setup>
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { skillExchangeApi } from '../../api/skillexchange'
import { categoryApi } from '../../api/category'

const router = useRouter()
const route = useRoute()

// 分类数据
const categories = ref<Array<{ id: number | string; name: string }>>([])

// 加载分类
const loadCategories = async () => {
  try {
    let response = await categoryApi.getAllCategories() as any
    console.log('分类原始响应:', response)
    
    // 处理响应数据
    if (response.data) {
      response = response.data
    }
    
    let categoryList: any[] = []
    if (Array.isArray(response)) {
      categoryList = response
    } else if (response.records) {
      categoryList = response.records
    } else if (response.data && Array.isArray(response.data)) {
      categoryList = response.data
    }
    console.log('分类列表:', categoryList)
    
    // 只保存一级分类（用于选择）
    categories.value = categoryList
      .filter((cat: any) => cat.parentId === 0 || cat.parentId === '0')
      .sort((a: any, b: any) => (a.sort || 0) - (b.sort || 0))
      .map((cat: any) => ({
        id: cat.id,
        name: cat.name
      }))
    console.log('一级分类列表:', categories.value)
  } catch (err) {
    console.error('加载分类失败:', err)
  }
}

// 技能表单数据
const skillForm = ref({
  id: '',
  title: '',
  iCan: '',
  iWant: '',
  categoryId: '',
  city: '',
  learnType: '',
  description: '',
  tags: [] as string[],
  coverImage: ''
})

// 标签输入
const tagInput = ref('')

// 加载状态
const loading = ref(false)

// 编辑模式
const isEditMode = ref(false)
const skillId = ref(route.params.id as string)

// 页面加载时检查是否是编辑模式
onMounted(async () => {
  await loadCategories()
  if (skillId.value) {
    isEditMode.value = true
    loadSkillDetail()
  }
})

// 加载技能详情
const loadSkillDetail = async () => {
  if (!skillId.value) return
  
  loading.value = true
  try {
    // 确保使用字符串ID调用API
    const response = await skillExchangeApi.getSkillExchangeDetail(String(skillId.value)) as any
    console.log('技能详情响应:', response)
    
    // 处理完整的Axios响应对象
    let data = response.data ? response.data : response
    
    // 检查是否需要进一步获取data字段
    if (data?.data) {
      data = data.data
    }
    
    if (data) {
      skillForm.value = {
        id: String(data.id), // 确保ID是字符串类型
        title: data.title || '',
        iCan: data.iCan || '',
        iWant: data.iWant || '',
        categoryId: String(data.categoryId || ''),
        city: data.city || '',
        learnType: String(data.learnType || ''),
        description: data.description || '',
        tags: data.tags ? data.tags.split(',') : [],
        coverImage: data.coverImage || ''
      }
    }
  } catch (err) {
    console.error('获取技能详情失败:', err)
    ElMessage.error('获取技能详情失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

// 添加标签
const addTag = () => {
  if (tagInput.value && !skillForm.value.tags.includes(tagInput.value)) {
    skillForm.value.tags.push(tagInput.value)
    tagInput.value = ''
  }
}

// 移除标签
const removeTag = (index: number) => {
  skillForm.value.tags.splice(index, 1)
}

// 封面图片上传前检查
const beforeCoverImageUpload = (file: File) => {
  const isJPG = file.type === 'image/jpeg'
  const isPNG = file.type === 'image/png'
  const isLt2M = file.size / 1024 / 1024 < 2

  if (!isJPG && !isPNG) {
    ElMessage.error('上传封面图片只能是 JPG/PNG 格式!')
    return false
  }
  if (!isLt2M) {
    ElMessage.error('上传封面图片大小不能超过 2MB!')
    return false
  }
  return true
}

// 封面图片上传成功
const handleCoverImageSuccess = (response: any) => {
  if (response.code === 200) {
    skillForm.value.coverImage = response.data
    ElMessage.success('封面图片上传成功')
  } else {
    ElMessage.error(response.message || '封面图片上传失败')
  }
}



// 提交表单
const submitForm = async () => {
  // 检查用户是否登录
  if (!localStorage.getItem('userId')) {
    ElMessage.error('请先登录后再发布技能')
    router.push('/login')
    return
  }
  
  // 表单验证
  if (!skillForm.value.title) {
    ElMessage.error('请输入技能标题')
    return
  }
  if (!skillForm.value.iCan) {
    ElMessage.error('请输入您能提供的技能')
    return
  }
  if (!skillForm.value.iWant) {
    ElMessage.error('请输入您想要学习的技能')
    return
  }
  if (!skillForm.value.categoryId) {
    ElMessage.error('请选择技能分类')
    return
  }
  if (!skillForm.value.city) {
    ElMessage.error('请输入所在城市')
    return
  }
  if (!skillForm.value.learnType) {
    ElMessage.error('请选择学习类型')
    return
  }
  if (!skillForm.value.description) {
    ElMessage.error('请输入技能描述')
    return
  }

  loading.value = true
  try {
    // 准备提交数据
    const submitData = {
      ...skillForm.value,
      tags: skillForm.value.tags.join(','), // 转换为逗号分隔的字符串
      userId: parseInt(localStorage.getItem('userId') || '1'), // 从localStorage获取用户ID
      status: 1, // 1表示发布中
      viewCount: 0,
      applyCount: 0,
      coverImage: skillForm.value.coverImage
    }
    console.log('提交数据:', submitData)
    
    // 根据是否是编辑模式调用不同的API
    if (isEditMode.value) {
      await skillExchangeApi.updateSkillExchange(skillForm.value.id, submitData)
      ElMessage.success('技能编辑成功')
    } else {
      await skillExchangeApi.createSkillExchange(submitData)
      ElMessage.success('技能发布成功')
    }
    // 跳转到技能交换列表页
    router.push('/user/skill-exchange')
  } catch (error) {
    ElMessage.error(isEditMode.value ? '技能编辑失败，请稍后重试' : '技能发布失败，请稍后重试')
    console.error(isEditMode.value ? '技能编辑失败:' : '技能发布失败:', error)
  } finally {
    loading.value = false
  }
}

// 重置表单
const resetForm = () => {
  skillForm.value = {
    id: '',
    title: '',
    iCan: '',
    iWant: '',
    categoryId: '',
    city: '',
    learnType: '',
    description: '',
    tags: [],
    coverImage: ''
  }
  tagInput.value = ''
}

// 返回上一页
const navigateBack = () => {
  if (isEditMode.value) {
    router.push(`/user/skill-detail/${skillForm.value.id}`)
  } else {
    router.push('/user/skill-exchange')
  }
}
</script>

<style scoped>
.create-skill-container {
  padding: 20px;
}

.create-skill-card {
  max-width: 800px;
  margin: 0 auto;
}

.card-header h2 {
  margin: 0;
  font-size: 20px;
  color: var(--el-color-primary);
}

.create-skill-form {
  margin-top: 20px;
}

.tags-container {
  margin-top: 10px;
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.cover-image-uploader {
  :deep(.el-upload) {
    border: 1px dashed var(--el-border-color);
    border-radius: 6px;
    cursor: pointer;
    position: relative;
    overflow: hidden;
    transition: var(--el-transition-duration-fast);
  }

  :deep(.el-upload:hover) {
    border-color: var(--el-color-primary);
  }
}

.cover-image-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 178px;
  height: 178px;
  text-align: center;
  display: flex;
  align-items: center;
  justify-content: center;
}

.cover-image {
  width: 178px;
  height: 178px;
  display: block;
  object-fit: cover;
}

.cover-image-tip {
  font-size: 12px;
  color: #909399;
  margin-top: 8px;
}
</style>