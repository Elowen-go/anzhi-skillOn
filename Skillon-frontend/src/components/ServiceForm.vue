<template>
  <el-dialog
    v-model="dialogVisible"
    :title="isEdit ? '编辑服务' : currentServiceId ? '查看服务' : '添加服务'"
    width="600px"
  >
    <el-form
      :model="serviceForm"
      :rules="rules"
      ref="formRef"
      label-width="120px"
    >
      <el-form-item label="服务标题" prop="title">
        <el-input v-model="serviceForm.title" placeholder="请输入服务标题" :disabled="isViewMode" />
      </el-form-item>
      
      <el-form-item label="服务分类" prop="categoryId">
        <el-select v-model="serviceForm.categoryId" placeholder="请选择服务分类" :disabled="isViewMode">
          <el-option
            v-for="category in categories"
            :key="category.id"
            :label="category.name"
            :value="category.id"
          />
        </el-select>
      </el-form-item>
      
      <el-form-item v-if="isAdminMode" label="所属商家" prop="merchantId">
        <el-select v-model="serviceForm.merchantId" placeholder="请选择商家" :disabled="isViewMode">
          <el-option
            v-for="merchant in merchants"
            :key="merchant.id"
            :label="merchant.merchantName || merchant.name"
            :value="merchant.id"
          />
        </el-select>
      </el-form-item>
      
      <el-form-item label="服务价格" prop="price">
        <el-input-number
          v-model="serviceForm.price"
          :min="0"
          :step="0.01"
          :precision="2"
          placeholder="请输入服务价格"
          :disabled="isViewMode"
        />
      </el-form-item>
      
      <el-form-item label="服务时长" prop="duration">
        <el-input-number
          v-model="serviceForm.duration"
          :min="1"
          :step="1"
          placeholder="请输入服务时长（小时）"
          :disabled="isViewMode"
        />
      </el-form-item>
      
      <el-form-item label="服务描述" prop="description">
        <el-input
          v-model="serviceForm.description"
          type="textarea"
          placeholder="请输入服务描述"
          :rows="3"
          :disabled="isViewMode"
        />
      </el-form-item>
      
      <el-form-item label="服务标签" prop="tags">
        <el-input v-model="serviceForm.tags" placeholder="请输入服务标签，多个标签用逗号分隔" :disabled="isViewMode" />
      </el-form-item>
      
      <el-form-item label="封面图片" prop="coverImage">
        <div class="image-upload-container">
          <el-upload
            v-if="!isViewMode"
            class="avatar-uploader"
            :http-request="uploadCoverImage"
            :show-file-list="false"
            :before-upload="beforeUpload"
          >
            <img v-if="serviceForm.coverImage" :src="getImageUrl(serviceForm.coverImage)" class="avatar" />
            <div v-else class="upload-placeholder">
              <el-icon class="avatar-uploader-icon"><Plus /></el-icon>
              <div class="upload-text">上传封面图片</div>
            </div>
          </el-upload>
          <img v-else-if="serviceForm.coverImage" :src="getImageUrl(serviceForm.coverImage)" class="avatar" />
          <div v-else class="upload-placeholder">
            <div class="upload-text">无封面图片</div>
          </div>
        </div>
      </el-form-item>
      
      <el-form-item label="详情图片" prop="detailImages">
        <div class="detail-images-upload">
          <el-upload
            v-if="!isViewMode"
            class="detail-uploader"
            :http-request="uploadDetailImage"
            multiple
            :before-upload="beforeUpload"
          >
            <el-button type="primary">
              <el-icon><Plus /></el-icon>
              上传详情图片
            </el-button>
          </el-upload>
          <div class="uploaded-images" v-if="detailImagesList.length > 0">
            <div v-for="(image, index) in detailImagesList" :key="index" class="uploaded-image-item">
              <img :src="getImageUrl(image)" class="uploaded-image" />
              <el-button v-if="!isViewMode" type="danger" size="small" @click="removeDetailImage(index)">删除</el-button>
            </div>
          </div>
          <div v-else class="upload-text">无详情图片</div>
        </div>
      </el-form-item>
      
      <el-form-item label="是否限量" prop="isLimited">
        <el-switch v-model="serviceForm.isLimited" :disabled="isViewMode" />
      </el-form-item>
      
      <el-form-item label="库存数量" prop="stock" v-if="serviceForm.isLimited">
        <el-input-number
          v-model="serviceForm.stock"
          :min="0"
          :step="1"
          placeholder="请输入库存数量"
          :disabled="isViewMode"
        />
      </el-form-item>
    </el-form>
    <template #footer>
      <span class="dialog-footer">
        <el-button @click="dialogVisible = false">{{ isViewMode ? '关闭' : '取消' }}</el-button>
        <el-button v-if="!isViewMode" type="primary" @click="submitForm">确定</el-button>
      </span>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { serviceApi } from '../api/service'
import { categoryApi } from '../api/category'
import { merchantApi } from '../api/merchant'
import { getImageUrl } from '../utils/url'
import type { Id } from '../types'

// Props
const props = defineProps<{
  visible: boolean
  isEdit: boolean
  serviceId?: Id
  currentServiceId?: Id
  isAdmin?: boolean
}>()

// Emits
const emit = defineEmits<{
  (e: 'update:visible', value: boolean): void
  (e: 'refresh'): void
}>()

// 表单引用
const formRef = ref()

// 对话框可见性
const dialogVisible = computed({
  get: () => props.visible,
  set: (value) => emit('update:visible', value)
})

// 是否为查看模式
const isViewMode = computed(() => {
  return props.currentServiceId && !props.isEdit
})

// 是否为管理端模式
const isAdminMode = computed(() => props.isAdmin || false)

// 分类列表
const categories = ref<any[]>([])

// 商家列表
const merchants = ref<any[]>([])

// 服务表单
const serviceForm = reactive({
  id: 0,
  title: '',
  categoryId: 0,
  merchantId: '',
  price: 0,
  duration: 1,
  description: '',
  tags: '',
  coverImage: '',
  detailImages: '',
  isLimited: false,
  stock: 0
})

// 详情图片列表
const detailImagesList = ref<string[]>([])

// 表单验证规则
const rules = {
  title: [
    { required: true, message: '请输入服务标题', trigger: 'blur' },
    { min: 2, max: 100, message: '服务标题长度在 2 到 100 个字符', trigger: 'blur' }
  ],
  categoryId: [
    { required: true, message: '请选择服务分类', trigger: 'change' }
  ],
  price: [
    { required: true, message: '请输入服务价格', trigger: 'blur' },
    { type: 'number', min: 0, message: '服务价格必须大于等于 0', trigger: 'blur' }
  ],
  duration: [
    { required: true, message: '请输入服务时长', trigger: 'blur' },
    { type: 'number', min: 1, message: '服务时长必须大于等于 1', trigger: 'blur' }
  ],
  description: [
    { required: true, message: '请输入服务描述', trigger: 'blur' }
  ]
}

// 加载分类信息
const loadCategories = async () => {
  try {
    const response = await categoryApi.getAllCategories() as any
    categories.value = response.data || response || []
  } catch (err) {
    ElMessage.error('加载分类失败，请稍后重试')
  }
}

// 加载商家列表（管理端使用）
const loadMerchants = async () => {
  try {
    const response = await merchantApi.getMerchantList({ page: 1, size: 1000 }) as any
    merchants.value = response.data?.data || []
  } catch (err) {
    ElMessage.error('加载商家列表失败，请稍后重试')
  }
}

// 加载服务详情
const loadServiceDetail = async (id: Id) => {
  try {
    const response = await serviceApi.getServiceDetail(id) as any
    const service = response.data || response
    if (service) {
      serviceForm.id = service.id
      serviceForm.title = service.title
      serviceForm.categoryId = service.categoryId
      serviceForm.merchantId = service.merchantId || 0
      serviceForm.price = service.price
      serviceForm.duration = service.duration
      serviceForm.description = service.description
      serviceForm.tags = service.tags
      serviceForm.coverImage = service.coverImage || ''
      serviceForm.detailImages = service.detailImages || ''
      serviceForm.isLimited = service.isLimited || false
      serviceForm.stock = service.stock || 0
      // 转换详情图片字符串为数组
      if (serviceForm.detailImages) {
        detailImagesList.value = serviceForm.detailImages.split(',')
      } else {
        detailImagesList.value = []
      }
    }
  } catch (err) {
    ElMessage.error('加载服务详情失败，请稍后重试')
  }
}

// 导入request工具
import request from '../api/request'

// 处理封面图片上传
const handleCoverImageUpload = (response: any) => {
  if (response && response.data) {
    serviceForm.coverImage = response.data
  }
}

// 处理详情图片上传
const handleDetailImageUpload = (response: any) => {
  if (response && response.data) {
    detailImagesList.value.push(response.data)
    serviceForm.detailImages = detailImagesList.value.join(',')
  }
}

// 自定义封面图片上传方法
const uploadCoverImage = async (options: any) => {
  const { file } = options
  const formData = new FormData()
  formData.append('file', file)
  
  try {
    const response = await request.post('/api/files/upload', formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })
    
    if (response.data) {
      handleCoverImageUpload(response)
      options.onSuccess(response)
    } else {
      options.onError(response)
    }
  } catch (error) {
    ElMessage.error('上传封面图片失败，请稍后重试')
    options.onError(error)
  }
}

// 自定义详情图片上传方法
const uploadDetailImage = async (options: any) => {
  const { file } = options
  const formData = new FormData()
  formData.append('file', file)
  
  try {
    const response = await request.post('/api/files/upload', formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })
    
    if (response.data) {
      handleDetailImageUpload(response)
      options.onSuccess(response)
    } else {
      options.onError(response)
    }
  } catch (error) {
    ElMessage.error('上传详情图片失败，请稍后重试')
    options.onError(error)
  }
}

// 移除详情图片
const removeDetailImage = (index: number) => {
  detailImagesList.value.splice(index, 1)
  serviceForm.detailImages = detailImagesList.value.join(',')
}

// 上传前校验
const beforeUpload = (file: any) => {
  const isJPG = file.type === 'image/jpeg' || file.type === 'image/png' || file.type === 'image/gif'
  const isLt2M = file.size / 1024 / 1024 < 2
  
  if (!isJPG) {
    ElMessage.error('只能上传 JPG、PNG 或 GIF 图片！')
  }
  if (!isLt2M) {
    ElMessage.error('图片大小不能超过 2MB！')
  }
  
  return isJPG && isLt2M
}

// 提交表单
const submitForm = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid: boolean) => {
    if (valid) {
      try {
        let merchantId = serviceForm.merchantId
        
        // 如果是商家端模式，需要获取当前用户的商家信息
        if (!isAdminMode.value) {
          // 从localStorage获取用户ID
          const userId = localStorage.getItem('userId')
          if (!userId) {
            ElMessage.error('请先登录')
            return
          }
          
          // 获取商家信息
          try {
            const merchantResponse = await merchantApi.getMerchantByUserId(userId) as any
            const merchant = merchantResponse.data || merchantResponse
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
        } else if (!merchantId) {
          // 管理端模式需要选择商家
          ElMessage.error('请选择商家')
          return
        }
        
        const submitData = {
          ...serviceForm,
          merchantId: merchantId
        }
        
        if (props.isEdit) {
          await serviceApi.updateService(serviceForm.id, submitData)
          ElMessage.success('服务更新成功')
        } else {
          await serviceApi.createService(submitData)
          ElMessage.success('服务添加成功')
        }
        
        dialogVisible.value = false
        emit('refresh')
      } catch (err) {
        ElMessage.error('操作失败，请稍后重试')
      }
    }
  })
}

// 监听服务ID变化
watch(() => props.serviceId, (newId) => {
  if (newId) {
    loadServiceDetail(newId)
  }
})

// 监听当前服务ID变化（查看模式）
watch(() => props.currentServiceId, (newId) => {
  if (newId) {
    loadServiceDetail(newId)
  }
})

// 监听可见性变化
watch(() => props.visible, async (newVisible) => {
  if (newVisible) {
    loadCategories()
    if (isAdminMode.value) {
      loadMerchants()
    }
    // 只有新增模式才重置表单，查看和编辑模式都不重置
    if (!props.isEdit && !props.currentServiceId) {
      // 重置表单
      Object.assign(serviceForm, {
        id: 0,
        title: '',
        categoryId: 0,
        merchantId: '',
        price: 0,
        duration: 1,
        description: '',
        tags: '',
        coverImage: '',
        detailImages: '',
        isLimited: false,
        stock: 0
      })
      // 重置详情图片列表
      detailImagesList.value = []
    } else if (props.currentServiceId) {
      // 查看模式，加载服务详情
      await loadServiceDetail(props.currentServiceId)
    } else if (props.isEdit && props.serviceId) {
      // 编辑模式，加载服务详情
      await loadServiceDetail(props.serviceId)
    }
  }
})

onMounted(() => {
  if (props.visible) {
    loadCategories()
    if (isAdminMode.value) {
      loadMerchants()
    }
    if (props.currentServiceId) {
      // 查看模式
      loadServiceDetail(props.currentServiceId)
    } else if (props.isEdit && props.serviceId) {
      // 编辑模式
      loadServiceDetail(props.serviceId)
    }
  }
})
</script>

<style scoped>
.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}

.image-upload-container {
  margin-top: 10px;
}

.avatar-uploader {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.avatar {
  width: 150px;
  height: 150px;
  object-fit: cover;
  border-radius: 8px;
}

.upload-placeholder {
  width: 150px;
  height: 150px;
  border: 1px dashed #d9d9d9;
  border-radius: 8px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.3s;
}

.upload-placeholder:hover {
  border-color: #409EFF;
  background-color: #f5f7fa;
}

.avatar-uploader-icon {
  font-size: 24px;
  color: #909399;
}

.upload-text {
  margin-top: 8px;
  font-size: 14px;
  color: #909399;
}

.detail-images-upload {
  margin-top: 10px;
}

.uploaded-images {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-top: 10px;
}

.uploaded-image-item {
  position: relative;
}

.uploaded-image {
  width: 100px;
  height: 100px;
  object-fit: cover;
  border-radius: 8px;
}

.uploaded-image-item .el-button {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  margin: 0;
  border-radius: 0 0 8px 8px;
  opacity: 0.8;
}
</style>
