<template>
  <div class="profile-container">
    <el-card class="profile-header-card">
      <div class="profile-header">
        <div class="profile-avatar">
          <img :src="merchant.avatar" alt="商家头像" />
          <el-button type="primary" plain class="avatar-upload-btn">
            <el-icon><Camera /></el-icon>
            更换头像
          </el-button>
        </div>
        <div class="profile-info">
          <div class="profile-top">
            <h2 class="profile-username">{{ merchant.name }}</h2>
            <el-tag size="medium" type="primary">{{ merchant.level }}</el-tag>
            <el-button type="primary" @click="editProfile" class="edit-profile-btn">
              <el-icon><Edit /></el-icon>
              编辑资料
            </el-button>
          </div>
          <div class="profile-meta">
            <span class="profile-id">商家ID: {{ merchant.id }}</span>
            <span class="profile-join-date">加入时间: {{ merchant.joinDate }}</span>
            <span class="profile-score">评分: {{ merchant.score }}分</span>
          </div>
          <p class="profile-bio">{{ merchant.description }}</p>
          <div class="profile-stats">
            <div class="stat-item">
              <span class="stat-value">{{ merchant.serviceCount }}</span>
              <span class="stat-label">服务数量</span>
            </div>
            <div class="stat-item">
              <span class="stat-value">{{ merchant.orderCount }}</span>
              <span class="stat-label">订单数量</span>
            </div>
            <div class="stat-item">
              <span class="stat-value">{{ merchant.evaluationCount }}</span>
              <span class="stat-label">评价数量</span>
            </div>
            <div class="stat-item">
              <span class="stat-value">¥{{ merchant.totalRevenue.toFixed(2) }}</span>
              <span class="stat-label">总收入</span>
            </div>
          </div>
        </div>
      </div>
    </el-card>

    <el-card class="profile-info-card">
      <template #header>
        <div class="card-header">
          <h3>商家信息</h3>
        </div>
      </template>
      <el-form :model="merchant" label-width="120px">
        <el-form-item label="商家名称">
          <el-input v-model="merchant.name" disabled />
        </el-form-item>
        <el-form-item label="联系电话">
          <el-input v-model="merchant.phone" disabled />
        </el-form-item>
        <el-form-item label="电子邮箱">
          <el-input v-model="merchant.email" disabled />
        </el-form-item>
        <el-form-item label="所在地区">
          <el-input v-model="merchant.address" disabled />
        </el-form-item>
        <el-form-item label="商家类型">
          <el-input v-model="merchant.type" disabled />
        </el-form-item>
        <el-form-item label="营业执照">
          <div v-if="merchant.businessLicense" class="license-image">
            <img :src="merchant.businessLicense" alt="营业执照" class="license-img" />
          </div>
          <div v-else class="license-placeholder">
            <el-empty description="暂无营业执照" />
          </div>
        </el-form-item>
      </el-form>
    </el-card>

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
      </el-form>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { Camera, Edit, Lock, Money } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { merchantApi } from '../../api/merchant'
import { serviceApi } from '../../api/service'
import { orderApi } from '../../api/order'
import { evaluationApi } from '../../api/evaluation'

// 类型定义
interface Merchant {
  id: string
  name: string
  avatar: string
  level: string
  joinDate: string
  score: number
  description: string
  serviceCount: number
  orderCount: number
  evaluationCount: number
  totalRevenue: number
  phone: string
  email: string
  address: string
  type: string
  businessLicense: string
}

// 商家数据
const merchant = ref<Merchant>({
  id: 'M1001',
  name: '编程学院',
  avatar: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=merchant%20avatar%20icon&image_size=square',
  level: 'Lv.3',
  joinDate: '2024-01-01',
  score: 4.8,
  description: '专业的编程教育机构，提供Java、Python、前端等多种编程课程',
  serviceCount: 12,
  orderCount: 156,
  evaluationCount: 142,
  totalRevenue: 12800.50,
  phone: '13800138000',
  email: 'contact@programming.com',
  address: '北京市海淀区中关村',
  type: '教育培训',
  businessLicense: '京ICP备12345678号'
})

// 加载商家数据
const loadMerchantData = async () => {
  try {
    // 从localStorage获取用户ID
    const userId = localStorage.getItem('userId')
    if (!userId) {
      ElMessage.error('请先登录')
      return
    }
    
    // 获取商家信息
    try {
      const merchantResponse = await merchantApi.getMerchantByUserId(parseInt(userId)) as any
      // 正确解析响应结构：response.data.data
      const merchantData = merchantResponse.data?.data || merchantResponse.data || merchantResponse
      console.log('获取到的商家信息:', merchantData)
      
      if (merchantData) {
        // 转换商家数据
        merchant.value = {
          id: `M${merchantData.id}`,
          name: merchantData.merchantName || '未知商家',
          avatar: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=merchant%20avatar%20icon&image_size=square',
          level: `Lv.${Math.floor(Math.random() * 5) + 1}`, // 模拟等级
          joinDate: merchantData.createTime || '',
          score: 4.8, // 模拟评分
          description: merchantData.description || '',
          serviceCount: 0,
          orderCount: 0,
          evaluationCount: 0,
          totalRevenue: 0,
          phone: merchantData.contactPhone || '',
          email: merchantData.contactEmail || '',
          address: '',
          type: '教育培训', // 模拟类型
          businessLicense: merchantData.businessLicense || ''
        }
        
        // 获取服务数量
        try {
          const servicesResponse = await serviceApi.getServicesByMerchantId(merchantData.id) as any
          const services = servicesResponse.data?.data || servicesResponse.data || servicesResponse || []
          console.log('获取到的服务列表:', services)
          if (Array.isArray(services)) {
            merchant.value.serviceCount = services.length
          }
        } catch (err) {
          console.error('获取服务数量失败:', err)
        }
        
        // 获取订单数量和总收入
        try {
          const ordersResponse = await orderApi.getOrders({ merchantId: merchantData.id }) as any
          const orders = ordersResponse.data?.data || ordersResponse.data || ordersResponse || []
          console.log('获取到的订单列表:', orders)
          if (Array.isArray(orders)) {
            merchant.value.orderCount = orders.length
            // 计算总收入
            merchant.value.totalRevenue = orders.reduce((sum: number, order: any) => sum + (order.price || 0), 0)
          }
        } catch (err) {
          console.error('获取订单数据失败:', err)
        }
        
        // 获取评价数量
        try {
          const evaluationsResponse = await evaluationApi.getMerchantEvaluations(merchantData.id.toString()) as any
          const evaluations = evaluationsResponse.data?.data || evaluationsResponse.data || evaluationsResponse || []
          console.log('获取到的评价列表:', evaluations)
          if (Array.isArray(evaluations)) {
            merchant.value.evaluationCount = evaluations.length
          }
        } catch (err) {
          console.error('获取评价数量失败:', err)
        }
      } else {
        ElMessage.error('获取商家信息失败')
      }
    } catch (err) {
      console.error('获取商家信息失败:', err)
      ElMessage.error('获取商家信息失败，请稍后重试')
    }
  } catch (err) {
    console.error('加载商家数据失败:', err)
    ElMessage.error('加载商家数据失败，请稍后重试')
  }
}

// 编辑资料
const editProfile = () => {
  console.log('编辑资料')
  ElMessage.success('编辑资料功能开发中')
}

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

// 初始加载
onMounted(() => {
  loadMerchantData()
})
</script>

<style scoped>
.profile-container {
  padding: 0;
}

.profile-header-card {
  margin-bottom: 24px;
}

.profile-header {
  display: flex;
  gap: 40px;
  padding: 20px;
}

.profile-avatar {
  position: relative;
  width: 150px;
  height: 150px;
  border-radius: 50%;
  overflow: hidden;
  border: 3px solid var(--el-color-primary);
}

.profile-avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.avatar-upload-btn {
  position: absolute;
  bottom: 0;
  left: 0;
  width: 100%;
  background-color: rgba(0, 0, 0, 0.6);
  border: none;
  border-radius: 0;
}

.profile-info {
  flex: 1;
}

.profile-top {
  display: flex;
  align-items: center;
  gap: 15px;
  margin-bottom: 15px;
}

.profile-username {
  margin: 0;
  font-size: 24px;
  font-weight: 600;
  color: var(--el-text-color-primary);
}

.edit-profile-btn {
  margin-left: auto;
}

.profile-meta {
  display: flex;
  gap: 20px;
  margin-bottom: 15px;
  font-size: 14px;
  color: var(--el-text-color-secondary);
}

.profile-bio {
  margin: 0 0 20px 0;
  font-size: 16px;
  line-height: 1.5;
  color: var(--el-text-color-primary);
}

.profile-stats {
  display: flex;
  gap: 40px;
  padding-top: 20px;
  border-top: 1px solid var(--el-border-color);
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.stat-value {
  font-size: 20px;
  font-weight: 600;
  color: var(--el-color-primary);
}

.stat-label {
  font-size: 14px;
  color: var(--el-text-color-secondary);
  margin-top: 5px;
}

.profile-info-card,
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

@media (max-width: 768px) {
  .profile-header {
    flex-direction: column;
    align-items: center;
    text-align: center;
  }
  
  .profile-top {
    flex-direction: column;
    gap: 10px;
  }
  
  .edit-profile-btn {
    margin-left: 0;
  }
  
  .profile-meta {
    flex-wrap: wrap;
    justify-content: center;
  }
  
  .profile-stats {
    justify-content: space-around;
    gap: 20px;
  }
}

/* 营业执照样式 */
.license-image {
  max-width: 300px;
  margin-top: 5px;
}

.license-img {
  width: 100%;
  height: auto;
  border-radius: 4px;
  border: 1px solid #e8e8e8;
}

.license-placeholder {
  padding: 20px 0;
}
</style>