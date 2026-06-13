<template>
  <div class="merchant-entry-page">
    <!-- 加载中 -->
    <div v-if="loading" class="status-card">
      <div class="status-icon loading">
        <el-icon :size="48"><Loading /></el-icon>
      </div>
      <p>正在检查商家状态...</p>
    </div>

    <!-- 未入驻 → 显示申请表单 -->
    <div v-else-if="merchantStatus === 'none'" class="merchant-entry-container">
      <div class="page-header">
        <h2>商家入驻申请</h2>
        <p>填写以下信息申请成为商家，审核通过后即可发布服务</p>
      </div>

      <div class="apply-card">
        <el-form ref="formRef" :model="form" :rules="rules" label-width="120px" class="apply-form">
          <h3 class="section-title">店铺信息</h3>

          <el-form-item label="店铺名称" prop="merchantName">
            <el-input v-model="form.merchantName" placeholder="请输入店铺名称" size="large" />
          </el-form-item>

          <el-form-item label="店铺描述" prop="description">
            <el-input v-model="form.description" type="textarea" :rows="4"
              placeholder="请描述您的店铺业务范围和服务内容" size="large" />
          </el-form-item>

          <el-form-item label="店铺地址" prop="address">
            <el-input v-model="form.address" placeholder="请输入店铺所在城市和地址" size="large" />
          </el-form-item>

          <h3 class="section-title">联系人信息</h3>

          <el-form-item label="联系人" prop="contactName">
            <el-input v-model="form.contactName" placeholder="请输入联系人姓名" size="large" />
          </el-form-item>

          <el-form-item label="联系电话" prop="contactPhone">
            <el-input v-model="form.contactPhone" placeholder="请输入联系电话" size="large" />
          </el-form-item>

          <el-form-item label="联系邮箱" prop="contactEmail">
            <el-input v-model="form.contactEmail" placeholder="请输入联系邮箱" size="large" />
          </el-form-item>

          <h3 class="section-title">资质信息</h3>

          <el-form-item label="营业执照" prop="businessLicense">
            <div class="license-uploader">
              <el-upload ref="uploadRef" class="license-upload" :http-request="handleUpload"
                :before-upload="beforeUpload" :show-file-list="false" accept="image/*">
                <div v-if="!form.businessLicense" class="upload-placeholder">
                  <el-icon class="upload-icon"><Plus /></el-icon>
                  <span>上传营业执照</span>
                </div>
                <div v-else class="upload-preview">
                  <img :src="getImageUrl(form.businessLicense)" alt="营业执照" />
                  <div class="upload-actions">
                    <el-button size="small" type="primary" @click.stop="reUpload">重新上传</el-button>
                  </div>
                </div>
              </el-upload>
              <p class="upload-tip">支持 jpg、png 格式，建议文件大小不超过 5MB</p>
            </div>
          </el-form-item>

          <el-form-item>
            <div class="form-actions">
              <el-button type="primary" size="large" class="submit-btn" @click="handleSubmit" :loading="submitting">
                提交申请
              </el-button>
            </div>
          </el-form-item>
        </el-form>
      </div>
    </div>

    <!-- 审核中 -->
    <div v-else-if="merchantStatus === 'pending'" class="status-card">
      <div class="status-icon pending">
        <el-icon :size="48"><Clock /></el-icon>
      </div>
      <h2>入驻申请已提交</h2>
      <p>您的商家入驻申请正在审核中，请耐心等待管理员审核。</p>
      <p class="status-tip">审核通过后即可进入商家管理后台</p>
      <div class="status-footer">
        <el-button class="logout-btn" @click="handleLogout">返回登录</el-button>
      </div>
    </div>

    <!-- 已拒绝 -->
    <div v-else-if="merchantStatus === 'rejected'" class="status-card">
      <div class="status-icon rejected">
        <el-icon :size="48"><Close /></el-icon>
      </div>
      <h2>入驻申请未通过</h2>
      <p>您的商家入驻申请已被拒绝，请重新提交申请。</p>
      <div class="status-footer">
        <el-button type="primary" size="large" class="retry-btn" @click="resetAndApply">
          重新申请
        </el-button>
        <el-button class="logout-btn" @click="handleLogout">返回登录</el-button>
      </div>
    </div>

    <!-- 已通过 → 跳转到商家管理后台 -->
    <!-- 在 handleMerchantCheck 中处理 redirect -->
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Plus, Loading, Clock, Close } from '@element-plus/icons-vue'
import { merchantApi } from '../api/merchant'
import { useUserStore } from '../stores/user'
import { getImageUrl } from '../utils/url'
import request from '../api/request'

const router = useRouter()
const userStore = useUserStore()

const loading = ref(true)
const submitting = ref(false)
const merchantStatus = ref<'none' | 'pending' | 'rejected' | 'approved'>('none')
const formRef = ref()
const uploadRef = ref()

const form = reactive({
  merchantName: '',
  description: '',
  address: '',
  contactName: '',
  contactPhone: '',
  contactEmail: '',
  businessLicense: ''
})

const rules = {
  merchantName: [{ required: true, message: '请输入店铺名称', trigger: 'blur' }],
  description: [{ required: true, message: '请输入店铺描述', trigger: 'blur' }],
  address: [{ required: true, message: '请输入店铺地址', trigger: 'blur' }],
  contactName: [{ required: true, message: '请输入联系人姓名', trigger: 'blur' }],
  contactPhone: [
    { required: true, message: '请输入联系电话', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号码', trigger: 'blur' }
  ],
  contactEmail: [
    { required: true, message: '请输入联系邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ],
  businessLicense: [{ required: true, message: '请上传营业执照', trigger: 'change' }]
}

onMounted(async () => {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  await checkMerchantStatus()
})

const checkMerchantStatus = async () => {
  loading.value = true
  try {
    const response = await merchantApi.getMerchantByUserId(userStore.userId!) as any
    const merchant = response.data?.data || response.data || response

    if (merchant && merchant.id) {
      if (merchant.status === 0) {
        merchantStatus.value = 'pending'
      } else if (merchant.status === 2) {
        merchantStatus.value = 'rejected'
      } else if (merchant.status === 1) {
        // 已通过，跳转到商家管理后台
        merchantStatus.value = 'approved'
        router.replace('/merchant/home')
        return
      }
    } else {
      merchantStatus.value = 'none'
    }
  } catch (err) {
    // API 报错（如网络问题）也视为未入驻
    merchantStatus.value = 'none'
  } finally {
    loading.value = false
  }
}

// 图片上传
const beforeUpload = (file: File) => {
  const isImage = file.type.startsWith('image/')
  const isLt5M = file.size / 1024 / 1024 < 5
  if (!isImage) { ElMessage.error('只支持图片格式'); return false }
  if (!isLt5M) { ElMessage.error('图片大小不能超过 5MB'); return false }
  return true
}

const handleUpload = async (options: any) => {
  try {
    const formData = new FormData()
    formData.append('file', options.file)
    const response = await request.post('/files/upload', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    }) as any
    const fileUrl = response.data?.data || response.data
    if (fileUrl) {
      form.businessLicense = fileUrl
      ElMessage.success('营业执照上传成功')
    } else {
      ElMessage.error('上传失败，请重试')
    }
  } catch {
    ElMessage.error('上传失败，请重试')
  }
}

const reUpload = () => { form.businessLicense = '' }

const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid: boolean) => {
    if (!valid) return
    submitting.value = true
    try {
      await merchantApi.applyForMerchant({
        userId: userStore.userId!,
        merchantName: form.merchantName,
        contactName: form.contactName,
        contactPhone: form.contactPhone,
        contactEmail: form.contactEmail,
        businessLicense: form.businessLicense,
        description: form.description,
        address: form.address
      })
      submitting.value = false
      ElMessage.success('入驻申请已提交，请等待管理员审核')
      merchantStatus.value = 'pending'
    } catch {
      submitting.value = false
      ElMessage.error('提交失败，请稍后重试')
    }
  })
}

const resetAndApply = () => {
  merchantStatus.value = 'none'
}

const handleLogout = () => {
  userStore.logout()
  router.push('/login')
}
</script>

<style scoped>
.merchant-entry-page {
  min-height: 100vh;
  background: #EBE5DF;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px 20px;
}

.merchant-entry-container {
  width: 100%;
  max-width: 800px;
  margin: 0 auto;
}

.page-header {
  text-align: center;
  margin-bottom: 32px;
}

.page-header h2 {
  font-size: 28px;
  color: #4A4238;
  margin-bottom: 8px;
}

.page-header p {
  font-size: 14px;
  color: #857F79;
}

/* 申请表单卡片 */
.apply-card {
  background: #EBE5DF;
  border-radius: 20px;
  padding: 40px;
  box-shadow:
    12px 12px 24px #cdc7c0,
    -12px -12px 24px #ffffff;
}

.section-title {
  font-size: 18px;
  color: #4A4238;
  margin-bottom: 24px;
  padding-bottom: 12px;
  border-bottom: 2px solid #D4A373;
}

.section-title:not(:first-child) {
  margin-top: 32px;
}

.apply-form :deep(.el-input__wrapper) {
  background: #EBE5DF !important;
  box-shadow:
    inset 4px 4px 8px #cdc7c0,
    inset -4px -4px 8px #ffffff !important;
  border: none !important;
  border-radius: 12px !important;
  padding: 4px 16px 4px 12px !important;
}

.apply-form :deep(.el-input__inner) {
  background: transparent !important;
  color: #4A4238 !important;
  height: 48px !important;
}

.apply-form :deep(.el-input__inner::placeholder) {
  color: #a69b8d !important;
}

.apply-form :deep(.el-textarea__inner) {
  background: #EBE5DF !important;
  box-shadow:
    inset 4px 4px 8px #cdc7c0,
    inset -4px -4px 8px #ffffff !important;
  border: none !important;
  border-radius: 12px !important;
  padding: 12px 16px !important;
  color: #4A4238 !important;
  resize: vertical;
}

.apply-form :deep(.el-textarea__inner::placeholder) {
  color: #a69b8d !important;
}

/* 营业执照上传 */
.license-uploader {
  width: 100%;
}

.license-upload :deep(.el-upload) {
  width: 100%;
  min-height: 180px;
  border: 2px dashed #D4A373;
  border-radius: 12px;
  background: #EBE5DF;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s;
}

.license-upload :deep(.el-upload:hover) {
  border-color: #c49363;
  background: #e8dfd8;
}

.upload-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  color: #D4A373;
  padding: 40px;
}

.upload-icon { font-size: 40px; }

.upload-preview {
  position: relative;
  width: 100%;
  min-height: 180px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.upload-preview img {
  max-width: 100%;
  max-height: 200px;
  object-fit: contain;
  border-radius: 8px;
}

.upload-actions {
  position: absolute;
  bottom: 8px;
  right: 8px;
}

.upload-tip {
  font-size: 12px;
  color: #a69b8d;
  margin-top: 8px;
}

.form-actions {
  display: flex;
  gap: 16px;
  margin-top: 16px;
}

.submit-btn {
  width: 200px;
  height: 48px;
  font-size: 16px;
  border-radius: 12px;
  background: linear-gradient(145deg, #D4A373, #c49363) !important;
  border: none !important;
  box-shadow:
    6px 6px 12px #c49363,
    -6px -6px 12px #e6b585 !important;
}

.submit-btn:hover {
  box-shadow:
    8px 8px 16px #c49363,
    -8px -8px 16px #e6b585 !important;
  transform: translateY(-2px);
}

.submit-btn:active {
  box-shadow:
    inset 4px 4px 8px #b8895e,
    inset -4px -4px 8px #e0b080 !important;
  transform: translateY(0);
}

/* 状态卡片 */
.status-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 80px 40px;
  background: #EBE5DF;
  border-radius: 24px;
  box-shadow:
    20px 20px 60px #c4bdb5,
    -20px -20px 60px #ffffff;
  text-align: center;
  max-width: 600px;
  width: 100%;
  margin: 0 auto;
}

.status-icon {
  margin-bottom: 24px;
  width: 100px;
  height: 100px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #EBE5DF;
  box-shadow:
    10px 10px 20px #cdc7c0,
    -10px -10px 20px #ffffff;
}

.status-icon.loading { color: #D4A373; }
.status-icon.pending { color: #E6A23C; }
.status-icon.rejected { color: #F56C6C; }

.status-card h2 {
  font-size: 24px;
  color: #4A4238;
  margin-bottom: 12px;
}

.status-card p {
  font-size: 14px;
  color: #857F79;
  line-height: 1.6;
}

.status-card .status-tip {
  font-size: 12px;
  color: #D4A373;
  margin-top: 8px;
  margin-bottom: 0;
}

.status-footer {
  margin-top: 32px;
  display: flex;
  gap: 12px;
}

.retry-btn {
  height: 44px;
  padding: 0 32px;
  font-size: 15px;
  border-radius: 12px;
  background: linear-gradient(145deg, #D4A373, #c49363) !important;
  border: none !important;
  box-shadow:
    6px 6px 12px #c49363,
    -6px -6px 12px #e6b585 !important;
}

.logout-btn {
  height: 44px;
  padding: 0 24px;
  font-size: 14px;
  border-radius: 12px;
}

@media (max-width: 768px) {
  .merchant-entry-page { padding: 20px; }
  .apply-card { padding: 24px; }
  .status-card { padding: 40px 24px; }
  .form-actions { flex-direction: column; }
  .submit-btn { width: 100%; }
  .status-footer { flex-direction: column; }
}
</style>
