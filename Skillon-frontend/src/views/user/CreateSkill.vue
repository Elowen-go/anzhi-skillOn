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
          <div class="description-header">
            <span class="description-label">AI 助手</span>
            <div class="description-actions">
              <el-select v-model="generateStyle" size="small" style="width: 120px; margin-right: 10px;">
                <el-option label="简洁版" value="concise" />
                <el-option label="详细版" value="detailed" />
                <el-option label="专业版" value="professional" />
              </el-select>
              <el-button type="primary" size="small" @click="generateDescription" :loading="isGenerating">
                <el-icon><Plus /></el-icon>
                生成描述
              </el-button>
            </div>
          </div>
          <el-input
            v-model="skillForm.description"
            type="textarea"
            :rows="6"
            placeholder="请详细描述您的技能和交换需求，或点击上方「生成描述」让 AI 帮你写！"
          />
        </el-form-item>
        <el-form-item label="封面图片">
          <el-upload
            v-loading="uploadingCover"
            class="cover-image-uploader"
            :show-file-list="false"
            :disabled="uploadingCover || loading"
            accept="image/jpeg,image/png,image/webp,image/gif"
            :http-request="uploadCoverImage"
            :on-success="handleCoverImageSuccess"
            :on-error="handleCoverImageError"
            :before-upload="beforeCoverImageUpload"
          >
            <img v-if="skillForm.coverImage && !coverPreviewFailed" :src="getImageUrl(skillForm.coverImage)" class="cover-image" @error="coverPreviewFailed = true" />
            <span v-else-if="coverPreviewFailed" class="cover-preview-error">预览加载失败，点击重新上传</span>
            <el-icon v-else class="cover-image-uploader-icon"><Plus /></el-icon>
          </el-upload>
          <div class="cover-image-tip" :class="{ 'upload-error': coverUploadError }" role="status">
            {{ uploadingCover ? '正在上传图片…' : coverUploadError || '支持 JPG、PNG、WebP、GIF，不超过 2MB，建议尺寸 400×300' }}
          </div>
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
          <el-button type="primary" @click="submitForm" :loading="loading" :disabled="uploadingCover">
            {{ isEditMode ? '编辑技能' : '发布技能' }}
          </el-button>
          <el-button @click="resetForm" :disabled="uploadingCover || loading">重置</el-button>
          <el-button @click="navigateBack">返回</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script lang="ts" setup>
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, type UploadRequestOptions } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { skillExchangeApi } from '../../api/skillexchange'
import { categoryApi } from '../../api/category'
import { aiApi } from '../../api/ai'
import { getImageUrl } from '../../utils/url'
import { fileApi } from '../../api/file'

const router = useRouter()
const route = useRoute()

// 分类数据
const categories = ref<Array<{ id: number | string; name: string }>>([])

// 加载分类
const loadCategories = async () => {
  try {
    let response = await categoryApi.getAllCategories() as any
    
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
    
    // 只保存一级分类（用于选择）
    categories.value = categoryList
      .filter((cat: any) => cat.parentId === 0 || cat.parentId === '0')
      .sort((a: any, b: any) => (a.sort || 0) - (b.sort || 0))
      .map((cat: any) => ({
        id: cat.id,
        name: cat.name
      }))
  } catch (err) {
    ElMessage.error('加载分类失败，请稍后重试')
    return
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

const generateStyle = ref<'concise' | 'detailed' | 'professional'>('detailed')
const isGenerating = ref(false)

// 标签输入
const tagInput = ref('')

// 加载状态
const loading = ref(false)
const uploadingCover = ref(false)
const coverUploadError = ref('')
const coverPreviewFailed = ref(false)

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
  if (uploadingCover.value || loading.value) return false
  coverUploadError.value = ''
  const isImage = ['image/jpeg', 'image/png', 'image/webp', 'image/gif'].includes(file.type)

  if (!isImage) {
    coverUploadError.value = '请选择 JPG、PNG、WebP 或 GIF 图片'
    ElMessage.error(coverUploadError.value)
    return false
  }
  if (file.size === 0 || file.size > 2 * 1024 * 1024) {
    coverUploadError.value = '图片不能为空，且大小不能超过 2MB'
    ElMessage.error(coverUploadError.value)
    return false
  }
  return true
}

const uploadCoverImage = async ({ file }: UploadRequestOptions) => {
  uploadingCover.value = true
  coverUploadError.value = ''
  try {
    const response = await fileApi.uploadImage(file)
    if (typeof response.data !== 'string' || !response.data.trim()) {
      throw new Error('上传结果缺少图片地址，请重新上传')
    }
    return response
  } finally {
    uploadingCover.value = false
  }
}

// 封面图片上传成功
const handleCoverImageSuccess = (response: { data: string }) => {
  skillForm.value.coverImage = response.data
  coverPreviewFailed.value = false
  coverUploadError.value = ''
  ElMessage.success('封面图片上传成功')
}

const handleCoverImageError = (error: Error) => {
  coverUploadError.value = `${error.message || '封面图片上传失败'}，点击上传区域重试`
}

// 提交表单
const submitForm = async () => {
  if (uploadingCover.value) {
    ElMessage.warning('图片正在上传，请稍候再发布')
    return
  }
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
      userId: localStorage.getItem('userId') || '', // 保留字符串，避免大 ID 精度丢失
      status: 1, // 1表示发布中
      viewCount: 0,
      applyCount: 0,
      coverImage: skillForm.value.coverImage
    }
    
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
  } finally {
    loading.value = false
  }
}

// 重置表单
const resetForm = () => {
  if (uploadingCover.value || loading.value) return
  coverUploadError.value = ''
  coverPreviewFailed.value = false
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
const generateDescription = async () => {
  if (!skillForm.value.iCan) {
    ElMessage.warning('请先输入「我能提供」')
    return
  }
  if (!skillForm.value.iWant) {
    ElMessage.warning('请先输入「我想学习」')
    return
  }
  
  isGenerating.value = true
  try {
    const response: any = await aiApi.generateDescription({
      canProvide: skillForm.value.iCan,
      wantLearn: skillForm.value.iWant,
      categoryId: skillForm.value.categoryId || undefined,
      city: skillForm.value.city,
      learnType: skillForm.value.learnType !== '' ? Number(skillForm.value.learnType) : undefined,
      style: generateStyle.value
    })
    
    if (response.data && response.data.description) {
      skillForm.value.description = response.data.description
      ElMessage.success('生成成功！你可以继续编辑')
    } else if (response.description) {
      skillForm.value.description = response.description
      ElMessage.success('生成成功！你可以继续编辑')
    }
  } catch (error: any) {
    ElMessage.error(error.message || '生成失败，请稍后重试')
  } finally {
    isGenerating.value = false
  }
}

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
  background: #EBE5DF;
  min-height: 100vh;
}

.description-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
  padding: 8px 12px;
  background: linear-gradient(135deg, #f5f7fa 0%, #e8ecf1 100%);
  border-radius: 6px;
}

.description-label {
  font-weight: 600;
  color: #409eff;
  font-size: 14px;
}

.description-actions {
  display: flex;
  align-items: center;
}

.create-skill-card {
  max-width: 800px;
  margin: 0 auto;
  background: #EBE5DF;
  border-radius: 20px;
  box-shadow: 12px 12px 24px #d1ccc5, -8px -8px 16px #ffffff;
  border: 1px solid rgba(255, 255, 255, 0.3);
}

.card-header h2 {
  margin: 0;
  font-size: 20px;
  color: #4A4238;
}

.create-skill-form {
  margin-top: 20px;
}

/* 新拟态输入框样式 */
.create-skill-form :deep(.el-input__wrapper) {
  background: #EBE5DF !important;
  box-shadow: inset 3px 3px 6px #d1ccc5, inset -2px -2px 4px #ffffff !important;
  border: none !important;
  border-radius: 12px !important;
}

.create-skill-form :deep(.el-input__inner) {
  background: transparent !important;
  color: #4A4238 !important;
}

.create-skill-form :deep(.el-input__inner::placeholder) {
  color: #a69b8d !important;
}

/* 新拟态文本域样式 */
.create-skill-form :deep(.el-textarea__inner) {
  background: #EBE5DF !important;
  box-shadow: inset 3px 3px 6px #d1ccc5, inset -2px -2px 4px #ffffff !important;
  border: none !important;
  border-radius: 12px !important;
  color: #4A4238 !important;
}

.create-skill-form :deep(.el-textarea__inner::placeholder) {
  color: #a69b8d !important;
}

/* 新拟态下拉选择框样式 */
.create-skill-form :deep(.el-select__wrapper) {
  background: #EBE5DF !important;
  box-shadow: inset 3px 3px 6px #d1ccc5, inset -2px -2px 4px #ffffff !important;
  border: none !important;
  border-radius: 12px !important;
}

.create-skill-form :deep(.el-select__selection) {
  color: #4A4238 !important;
}

.create-skill-form :deep(.el-select__placeholder) {
  color: #a69b8d !important;
}

/* 新拟态按钮样式 */
.create-skill-form :deep(.el-button--primary) {
  background: linear-gradient(145deg, #D4A373, #c49363) !important;
  border: none !important;
  border-radius: 12px !important;
  color: #fff !important;
  box-shadow: 6px 6px 12px #c49363, -4px -4px 8px #e6b585 !important;
}

.create-skill-form :deep(.el-button--primary:hover) {
  box-shadow: 8px 8px 16px #c49363, -6px -6px 12px #e6b585 !important;
}

.create-skill-form :deep(.el-button:not(.el-button--primary)) {
  background: #EBE5DF !important;
  border: none !important;
  border-radius: 12px !important;
  color: #4A4238 !important;
  box-shadow: 6px 6px 12px #d1ccc5, -4px -4px 8px #ffffff !important;
}

.create-skill-form :deep(.el-button:not(.el-button--primary):hover) {
  color: #D4A373 !important;
  box-shadow: 8px 8px 16px #d1ccc5, -6px -6px 12px #ffffff !important;
}

/* 标签样式 */
.create-skill-form :deep(.el-tag) {
  background: rgba(212, 163, 115, 0.15) !important;
  border: none !important;
  color: #D4A373 !important;
  border-radius: 8px !important;
}

/* 描述头部新拟态风格 */
.description-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
  padding: 12px 16px;
  background: #EBE5DF;
  border-radius: 12px;
  box-shadow: inset 2px 2px 4px #d1ccc5, inset -2px -2px 4px #ffffff;
}

.description-label {
  font-weight: 600;
  color: #D4A373;
  font-size: 14px;
}

.description-actions {
  display: flex;
  align-items: center;
}

/* 上传区域新拟态风格 */
.cover-image-uploader :deep(.el-upload) {
  background: #EBE5DF !important;
  border: 2px dashed #d1ccc5 !important;
  border-radius: 12px !important;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  transition: all 0.3s ease;
  box-shadow: inset 2px 2px 4px #d1ccc5, inset -2px -2px 4px #ffffff;
}

.cover-image-uploader :deep(.el-upload:hover) {
  border-color: #D4A373 !important;
  box-shadow: inset 3px 3px 6px #d1ccc5, inset -3px -3px 6px #ffffff;
}

.cover-image-uploader-icon {
  font-size: 28px;
  color: #D4A373;
  width: 178px;
  height: 178px;
  text-align: center;
  display: flex;
  align-items: center;
  justify-content: center;
}

.cover-image-tip {
  font-size: 12px;
  color: #a69b8d;
  margin-top: 8px;
}

.cover-image-tip.upload-error {
  color: #c45656;
}

.cover-preview-error {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 178px;
  height: 178px;
  padding: 16px;
  box-sizing: border-box;
  color: #857f79;
  font-size: 13px;
  text-align: center;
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
