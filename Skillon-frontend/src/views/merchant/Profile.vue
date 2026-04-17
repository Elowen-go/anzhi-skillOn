<template>
  <div class="profile-container">
    <el-card class="account-settings-card">
      <template #header>
        <div class="card-header">
          <h3>账户设置</h3>
        </div>
      </template>
      <el-form label-width="120px">
        <el-form-item label="登录密码">
          <el-button type="primary" @click="changePassword">
            <el-icon><Lock /></el-icon>
            修改密码
          </el-button>
        </el-form-item>
        <el-form-item label="支付方式">
          <el-button type="primary" @click="managePayment">
            <el-icon><Money /></el-icon>
            管理支付方式
          </el-button>
        </el-form-item>
        <el-form-item label="提现账户">
          <el-button type="primary" @click="manageWithdrawal">
            <el-icon><Money /></el-icon>
            管理提现账户
          </el-button>
        </el-form-item>
        <el-form-item label="营业执照">
          <div class="license-section">
            <div v-if="businessLicense" class="license-preview">
              <img :src="businessLicense" alt="营业执照" class="license-img" />
            </div>
            <el-button type="primary" @click="manageLicense">
              <el-icon><Upload /></el-icon>
              {{ businessLicense ? '更新营业执照' : '上传营业执照' }}
            </el-button>
          </div>
        </el-form-item>
      </el-form>
    </el-card>

    <el-dialog v-model="licenseDialogVisible" title="营业执照管理" width="600px">
      <div class="license-dialog-content">
        <div v-if="tempLicenseUrl" class="license-preview-dialog">
          <img :src="tempLicenseUrl" alt="营业执照预览" class="license-img-dialog" />
        </div>
        <el-upload
          class="license-uploader"
          :show-file-list="false"
          :http-request="customLicenseUpload"
          :before-upload="beforeLicenseUpload"
        >
          <el-button type="primary">
            <el-icon><Upload /></el-icon>
            选择图片上传
          </el-button>
          <div class="el-upload__tip">只能上传 jpg/png 文件，且不超过 5MB</div>
        </el-upload>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="licenseDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="confirmLicense" :disabled="!tempLicenseUrl">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { Lock, Money, Upload } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { merchantApi } from '../../api/merchant'
import request from '../../api/request'

const businessLicense = ref('')
const tempLicenseUrl = ref('')
const licenseDialogVisible = ref(false)
const currentMerchantId = ref<number | null>(null)

// 修改密码
const changePassword = () => {
  console.log('修改密码')
  ElMessage.success('修改密码功能开发中')
}

// 管理支付方式
const managePayment = () => {
  console.log('管理支付方式')
  ElMessage.success('管理支付方式功能开发中')
}

// 管理提现账户
const manageWithdrawal = () => {
  console.log('管理提现账户')
  ElMessage.success('管理提现账户功能开发中')
}

// 管理营业执照
const manageLicense = () => {
  tempLicenseUrl.value = businessLicense.value
  licenseDialogVisible.value = true
}

// 营业执照上传前检查
const beforeLicenseUpload = (file: File) => {
  const isJPGOrPNG = file.type === 'image/jpeg' || file.type === 'image/png'
  const isLt5M = file.size / 1024 / 1024 < 5

  if (!isJPGOrPNG) {
    ElMessage.error('只能上传 JPG/PNG 格式的图片!')
    return false
  }
  if (!isLt5M) {
    ElMessage.error('图片大小不能超过 5MB!')
    return false
  }
  return true
}

// 自定义营业执照上传
const customLicenseUpload = async (options: any) => {
  const { file } = options
  const formData = new FormData()
  formData.append('file', file)

  try {
    const response = await request.post('/api/files/upload', formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    }) as any
    if (response.code === 200) {
      tempLicenseUrl.value = response.data
      ElMessage.success('营业执照上传成功，请点击确定保存')
    } else {
      ElMessage.error(response.message || '上传失败')
    }
  } catch (error: any) {
    console.error('上传营业执照失败:', error)
    ElMessage.error(error?.message || '上传失败，请稍后重试')
  }
}

// 确认保存营业执照
const confirmLicense = async () => {
  if (!currentMerchantId.value) {
    ElMessage.error('商家信息加载失败，请刷新页面重试')
    return
  }

  try {
    const response = await merchantApi.updateMerchant(currentMerchantId.value, {
      businessLicense: tempLicenseUrl.value
    }) as any
    console.log('保存营业执照响应:', response)
    if (response.data) {
      businessLicense.value = tempLicenseUrl.value
      ElMessage.success('营业执照保存成功')
      licenseDialogVisible.value = false
    } else {
      ElMessage.error('保存失败')
    }
  } catch (error: any) {
    console.error('保存营业执照失败:', error)
    ElMessage.error(error?.message || '保存失败，请稍后重试')
  }
}

// 加载商家信息
const loadMerchantInfo = async () => {
  try {
    const userId = localStorage.getItem('userId')
    if (!userId) return

    const response = await merchantApi.getMerchantByUserId(parseInt(userId)) as any
    const merchantData = response.data?.data || response.data
    if (merchantData) {
      currentMerchantId.value = merchantData.id
      if (merchantData.businessLicense) {
        businessLicense.value = merchantData.businessLicense
      }
    }
  } catch (error) {
    console.error('加载商家信息失败:', error)
  }
}

onMounted(() => {
  loadMerchantInfo()
})
</script>

<style scoped>
.profile-container {
  padding: 0;
}

.account-settings-card {
  margin-bottom: 24px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-header h3 {
  margin: 0;
  font-size: 16px;
  font-weight: 600;
  color: var(--el-text-color-primary);
}

.license-section {
  display: flex;
  align-items: center;
  gap: 16px;
}

.license-preview {
  max-width: 200px;
}

.license-img {
  width: 100%;
  height: auto;
  border-radius: 4px;
  border: 1px solid #e8e8e8;
}

.license-dialog-content {
  padding: 10px 0;
}

.license-preview-dialog {
  margin-bottom: 20px;
  text-align: center;
}

.license-img-dialog {
  max-width: 100%;
  max-height: 400px;
  border-radius: 4px;
  border: 1px solid #e8e8e8;
}

.license-uploader {
  width: 100%;
}

.el-upload__tip {
  margin-top: 8px;
  font-size: 12px;
  color: #909399;
}
</style>
