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
          <el-button type="primary" @click="openChangePasswordDialog">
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

    <!-- 修改密码弹窗 -->
    <el-dialog v-model="passwordDialogVisible" title="修改密码" width="500px">
      <el-form :model="passwordForm" :rules="passwordRules" ref="passwordFormRef">
        <el-form-item label="旧密码" prop="oldPassword">
          <el-input type="password" v-model="passwordForm.oldPassword" placeholder="请输入旧密码" />
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input type="password" v-model="passwordForm.newPassword" placeholder="请输入新密码" />
        </el-form-item>
        <el-form-item label="确认新密码" prop="confirmPassword">
          <el-input type="password" v-model="passwordForm.confirmPassword" placeholder="请确认新密码" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="passwordDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitChangePassword" :loading="passwordLoading">确定</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 支付方式管理弹窗 -->
    <el-dialog v-model="paymentDialogVisible" :title="editingPaymentId ? '编辑支付方式' : '添加支付方式'" width="600px">
      <div class="dialog-content">
        <el-form :model="paymentForm" label-width="120px">
          <el-form-item label="支付方式名称">
            <el-input v-model="paymentForm.name" placeholder="请输入支付方式名称" />
          </el-form-item>
          <el-form-item label="支付类型">
            <el-radio-group v-model="paymentForm.type">
              <el-radio label="1">微信支付</el-radio>
              <el-radio label="2">支付宝</el-radio>
              <el-radio label="3">银行卡</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item label="银行名称" v-if="paymentForm.type === 3">
            <el-input v-model="paymentForm.bankName" placeholder="请输入银行名称" />
          </el-form-item>
          <el-form-item label="状态">
            <el-radio-group v-model="paymentForm.status">
              <el-radio label="1">启用</el-radio>
              <el-radio label="0">禁用</el-radio>
            </el-radio-group>
          </el-form-item>
        </el-form>
        
        <div v-if="paymentMethods.length > 0" class="payment-list">
          <h4>已添加的支付方式</h4>
          <el-table :data="paymentMethods" style="width: 100%">
            <el-table-column prop="name" label="支付方式名称" />
            <el-table-column prop="type" label="支付类型">
              <template #default="scope">
                {{ scope.row.type === 1 ? '微信支付' : scope.row.type === 2 ? '支付宝' : '银行卡' }}
              </template>
            </el-table-column>
            <el-table-column prop="bankName" label="银行名称">
              <template #default="scope">
                <span v-if="scope.row.type === 3">{{ scope.row.bankName }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态">
              <template #default="scope">
                <el-tag :type="scope.row.status === 1 ? 'success' : 'danger'">
                  {{ scope.row.status === 1 ? '启用' : '禁用' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="200">
              <template #default="scope">
                <el-button type="primary" size="small" @click="editPaymentMethod(scope.row)">编辑</el-button>
                <el-button type="danger" size="small" @click="deletePaymentMethod(scope.row.id)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="paymentDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="savePaymentMethod">保存</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 提现账户管理弹窗 -->
    <el-dialog v-model="withdrawalDialogVisible" :title="editingWithdrawalId ? '编辑提现账户' : '添加提现账户'" width="600px">
      <div class="dialog-content">
        <el-form :model="withdrawalForm" label-width="120px">
          <el-form-item label="账户类型">
            <el-radio-group v-model="withdrawalForm.accountType">
              <el-radio :label="1">银行卡</el-radio>
              <el-radio :label="2">支付宝</el-radio>
              <el-radio :label="3">微信</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item label="收款人姓名">
            <el-input v-model="withdrawalForm.accountName" placeholder="请输入收款人姓名" />
          </el-form-item>
          <el-form-item label="收款账号">
            <el-input v-model="withdrawalForm.accountNumber" placeholder="请输入收款账号" />
          </el-form-item>
          <el-form-item label="开户银行" v-if="withdrawalForm.accountType === 1">
            <el-input v-model="withdrawalForm.bankName" placeholder="请输入开户银行" />
          </el-form-item>
          <el-form-item label="状态">
            <el-radio-group v-model="withdrawalForm.status">
              <el-radio :label="1">启用</el-radio>
              <el-radio :label="0">禁用</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item label="设为默认">
            <el-checkbox v-model="withdrawalForm.isDefault">设为默认提现账户</el-checkbox>
          </el-form-item>
        </el-form>
        
        <div v-if="withdrawalAccounts.length > 0" class="withdrawal-list">
          <h4>已添加的提现账户</h4>
          <el-table :data="withdrawalAccounts" style="width: 100%">
            <el-table-column prop="accountName" label="收款人姓名" />
            <el-table-column prop="accountType" label="账户类型">
              <template #default="scope">
                {{ scope.row.accountType === 1 ? '银行卡' : scope.row.accountType === 2 ? '支付宝' : '微信' }}
              </template>
            </el-table-column>
            <el-table-column prop="accountNumber" label="收款账号" />
            <el-table-column prop="bankName" label="开户银行">
              <template #default="scope">
                <span v-if="scope.row.accountType === 1">{{ scope.row.bankName }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态">
              <template #default="scope">
                <el-tag :type="scope.row.status === 1 ? 'success' : 'danger'">
                  {{ scope.row.status === 1 ? '启用' : '禁用' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="默认" width="80">
              <template #default="scope">
                <el-tag v-if="scope.row.isDefault" type="primary">默认</el-tag>
                <el-button v-else type="primary" size="small" @click="setDefaultWithdrawalAccount(scope.row.id)">设为默认</el-button>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="200">
              <template #default="scope">
                <el-button type="primary" size="small" @click="editWithdrawalAccount(scope.row)">编辑</el-button>
                <el-button type="danger" size="small" @click="deleteWithdrawalAccount(scope.row.id)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="withdrawalDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="saveWithdrawalAccount">保存</el-button>
        </span>
      </template>
    </el-dialog>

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
import { useRouter } from 'vue-router'
import { Lock, Money, Upload } from '@element-plus/icons-vue'
import { ElMessage, ElForm, ElMessageBox } from 'element-plus'
import { merchantApi } from '../../api/merchant'
import { paymentMethodApi, withdrawalAccountApi } from '../../api/payment'
import { useUserStore } from '../../stores/user'
import request from '../../api/request'

const router = useRouter()
const userStore = useUserStore()

const businessLicense = ref('')
const tempLicenseUrl = ref('')
const licenseDialogVisible = ref(false)
const currentMerchantId = ref<number | null>(null)

// 支付方式相关
const paymentDialogVisible = ref(false)
const paymentMethods = ref<any[]>([])
const paymentForm = ref({
  name: '',
  type: 1,
  bankName: '',
  status: 1
})
const editingPaymentId = ref<number | null>(null)

// 提现账户相关
const withdrawalDialogVisible = ref(false)
const withdrawalAccounts = ref<any[]>([])
const withdrawalForm = ref({
  accountType: 1,
  accountName: '',
  accountNumber: '',
  bankName: '',
  status: 1,
  isDefault: 0
})
const editingWithdrawalId = ref<number | null>(null)

// 修改密码相关
const passwordDialogVisible = ref(false)
const passwordLoading = ref(false)
const passwordFormRef = ref<InstanceType<typeof ElForm> | null>(null)
const passwordForm = ref({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const passwordRules = ref({
  oldPassword: [
    { required: true, message: '请输入旧密码', trigger: 'blur' },
    { min: 6, message: '密码长度至少6位', trigger: 'blur' }
  ],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码长度至少6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    { 
      validator: (_: any, value: string, callback: any) => {
        if (value !== passwordForm.value.newPassword) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
})

// 打开修改密码弹窗
const openChangePasswordDialog = () => {
  passwordForm.value = {
    oldPassword: '',
    newPassword: '',
    confirmPassword: ''
  }
  if (passwordFormRef.value) {
    passwordFormRef.value.resetFields()
  }
  passwordDialogVisible.value = true
}

// 提交修改密码
const submitChangePassword = async () => {
  if (!passwordFormRef.value) return
  
  try {
    await passwordFormRef.value.validate()
    passwordLoading.value = true
    
    // 调用修改密码API
    const response = await request.post('/user/change-password', {
      oldPassword: passwordForm.value.oldPassword,
      newPassword: passwordForm.value.newPassword
    }) as any
    
    const result = response.data?.data || response.data
    
    if (result === true) {
      ElMessage.success('密码修改成功，请重新登录')
      passwordDialogVisible.value = false
      
      // 清除用户登录状态
      userStore.logout()
      
      // 跳转到登录页
      router.push('/login')
    } else {
      ElMessage.error('旧密码错误，请重新输入')
    }
  } catch (error: any) {
    if (error !== false) { // 不是表单验证失败
      console.error('修改密码失败:', error)
      ElMessage.error(error?.message || '密码修改失败，请稍后重试')
    }
  } finally {
    passwordLoading.value = false
  }
}

// 管理支付方式
const managePayment = () => {
  loadPaymentMethods()
  resetPaymentForm()
  editingPaymentId.value = null
  paymentDialogVisible.value = true
}

// 加载支付方式列表
const loadPaymentMethods = async () => {
  try {
    const response = await paymentMethodApi.getPaymentMethods() as any
    if (response.data) {
      paymentMethods.value = response.data
    }
  } catch (error) {
    console.error('加载支付方式失败:', error)
    ElMessage.error('加载支付方式失败')
  }
}

// 重置支付方式表单
const resetPaymentForm = () => {
  paymentForm.value = {
    name: '',
    type: 1,
    bankName: '',
    status: 1
  }
}

// 保存支付方式
const savePaymentMethod = async () => {
  try {
    let response
    if (editingPaymentId.value) {
      response = await paymentMethodApi.updatePaymentMethod(editingPaymentId.value, paymentForm.value) as any
    } else {
      response = await paymentMethodApi.addPaymentMethod(paymentForm.value) as any
    }
    if (response.data) {
      ElMessage.success(editingPaymentId.value ? '支付方式更新成功' : '支付方式添加成功')
      loadPaymentMethods()
      paymentDialogVisible.value = false
    }
  } catch (error: any) {
    console.error('保存支付方式失败:', error)
    ElMessage.error(error?.message || '保存失败，请稍后重试')
  }
}

// 编辑支付方式
const editPaymentMethod = (paymentMethod: any) => {
  paymentForm.value = { ...paymentMethod }
  editingPaymentId.value = paymentMethod.id
  paymentDialogVisible.value = true
}

// 删除支付方式
const deletePaymentMethod = async (id: number) => {
  try {
    await ElMessageBox.confirm('确定要删除这个支付方式吗？', '删除确认', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    const response = await paymentMethodApi.deletePaymentMethod(id) as any
    if (response.data) {
      ElMessage.success('支付方式删除成功')
      loadPaymentMethods()
    }
  } catch (error: any) {
    if (error !== 'cancel') {
      console.error('删除支付方式失败:', error)
      ElMessage.error(error?.message || '删除失败，请稍后重试')
    }
  }
}

// 管理提现账户
const manageWithdrawal = () => {
  loadWithdrawalAccounts()
  resetWithdrawalForm()
  editingWithdrawalId.value = null
  withdrawalDialogVisible.value = true
}

// 加载提现账户列表
const loadWithdrawalAccounts = async () => {
  try {
    const response = await withdrawalAccountApi.getWithdrawalAccounts() as any
    if (response.data) {
      withdrawalAccounts.value = response.data
    }
  } catch (error) {
    console.error('加载提现账户失败:', error)
    ElMessage.error('加载提现账户失败')
  }
}

// 重置提现账户表单
const resetWithdrawalForm = () => {
  withdrawalForm.value = {
    accountType: 1,
    accountName: '',
    accountNumber: '',
    bankName: '',
    status: 1,
    isDefault: 0
  }
}

// 保存提现账户
const saveWithdrawalAccount = async () => {
  try {
    let response
    const formData = {
      ...withdrawalForm.value,
      isDefault: withdrawalForm.value.isDefault ? 1 : 0
    }
    if (editingWithdrawalId.value) {
      response = await withdrawalAccountApi.updateWithdrawalAccount(editingWithdrawalId.value, formData) as any
    } else {
      response = await withdrawalAccountApi.addWithdrawalAccount(formData) as any
    }
    if (response.data) {
      ElMessage.success(editingWithdrawalId.value ? '提现账户更新成功' : '提现账户添加成功')
      loadWithdrawalAccounts()
      withdrawalDialogVisible.value = false
    }
  } catch (error: any) {
    console.error('保存提现账户失败:', error)
    ElMessage.error(error?.message || '保存失败，请稍后重试')
  }
}

// 编辑提现账户
const editWithdrawalAccount = (account: any) => {
  withdrawalForm.value = {
    ...account,
    isDefault: account.isDefault === 1
  }
  editingWithdrawalId.value = account.id
  withdrawalDialogVisible.value = true
}

// 删除提现账户
const deleteWithdrawalAccount = async (id: number) => {
  try {
    await ElMessageBox.confirm('确定要删除这个提现账户吗？', '删除确认', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    const response = await withdrawalAccountApi.deleteWithdrawalAccount(id) as any
    if (response.data) {
      ElMessage.success('提现账户删除成功')
      loadWithdrawalAccounts()
    }
  } catch (error: any) {
    if (error !== 'cancel') {
      console.error('删除提现账户失败:', error)
      ElMessage.error(error?.message || '删除失败，请稍后重试')
    }
  }
}

// 设置默认提现账户
const setDefaultWithdrawalAccount = async (id: number) => {
  try {
    const response = await withdrawalAccountApi.setDefaultWithdrawalAccount(id) as any
    if (response.data) {
      ElMessage.success('默认提现账户设置成功')
      loadWithdrawalAccounts()
    }
  } catch (error: any) {
    console.error('设置默认提现账户失败:', error)
    ElMessage.error(error?.message || '设置失败，请稍后重试')
  }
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
