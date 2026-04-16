<template>
  <div class="system">
    <h1 class="page-title">系统设置</h1>
    
    <!-- 系统信息 -->
    <el-card class="info-card">
      <template #header>
        <div class="card-header">
          <span>系统信息</span>
        </div>
      </template>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="系统名称">Skillon 技能交易平台</el-descriptions-item>
        <el-descriptions-item label="版本">v1.0.0</el-descriptions-item>
        <el-descriptions-item label="运行环境">生产环境</el-descriptions-item>
        <el-descriptions-item label="服务器地址">http://localhost:8080</el-descriptions-item>
        <el-descriptions-item label="数据库状态">正常</el-descriptions-item>
        <el-descriptions-item label="缓存状态">正常</el-descriptions-item>
        <el-descriptions-item label="最后更新">2026-04-12 12:00:00</el-descriptions-item>
        <el-descriptions-item label="系统状态">运行中</el-descriptions-item>
      </el-descriptions>
    </el-card>
    
    <!-- 配置管理 -->
    <el-card class="config-card">
      <template #header>
        <div class="card-header">
          <span>配置管理</span>
        </div>
      </template>
      <el-tabs v-model="activeTab">
        <el-tab-pane label="基础配置" name="basic">
          <el-form :model="basicConfig" label-width="120px">
            <el-form-item label="系统名称">
              <el-input v-model="basicConfig.systemName" />
            </el-form-item>
            <el-form-item label="系统描述">
              <el-input v-model="basicConfig.systemDescription" type="textarea" />
            </el-form-item>
            <el-form-item label="联系方式">
              <el-input v-model="basicConfig.contact" />
            </el-form-item>
            <el-form-item label="版权信息">
              <el-input v-model="basicConfig.copyright" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="saveBasicConfig">保存配置</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>
        <el-tab-pane label="邮件配置" name="email">
          <el-form :model="emailConfig" label-width="120px">
            <el-form-item label="SMTP服务器">
              <el-input v-model="emailConfig.smtpServer" />
            </el-form-item>
            <el-form-item label="SMTP端口">
              <el-input v-model="emailConfig.smtpPort" type="number" />
            </el-form-item>
            <el-form-item label="发件人邮箱">
              <el-input v-model="emailConfig.senderEmail" />
            </el-form-item>
            <el-form-item label="发件人密码">
              <el-input v-model="emailConfig.senderPassword" type="password" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="saveEmailConfig">保存配置</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>
        <el-tab-pane label="支付配置" name="payment">
          <el-form :model="paymentConfig" label-width="120px">
            <el-form-item label="微信支付商户ID">
              <el-input v-model="paymentConfig.wechatMerchantId" />
            </el-form-item>
            <el-form-item label="微信支付密钥">
              <el-input v-model="paymentConfig.wechatApiKey" type="password" />
            </el-form-item>
            <el-form-item label="支付宝商户ID">
              <el-input v-model="paymentConfig.alipayMerchantId" />
            </el-form-item>
            <el-form-item label="支付宝应用ID">
              <el-input v-model="paymentConfig.alipayAppId" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="savePaymentConfig">保存配置</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>
      </el-tabs>
    </el-card>
    
    <!-- 操作日志 -->
    <el-card class="log-card">
      <template #header>
        <div class="card-header">
          <span>操作日志</span>
        </div>
      </template>
      <el-table :data="logList" stripe style="width: 100%">
        <el-table-column prop="id" label="日志ID" width="100"></el-table-column>
        <el-table-column prop="username" label="操作用户" width="120"></el-table-column>
        <el-table-column prop="operation" label="操作内容"></el-table-column>
        <el-table-column prop="ip" label="IP地址" width="150"></el-table-column>
        <el-table-column prop="createTime" label="操作时间" width="180"></el-table-column>
      </el-table>
      
      <!-- 分页 -->
      <div class="pagination">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          :total="total"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'

// 标签页
const activeTab = ref('basic')

// 基础配置
const basicConfig = reactive({
  systemName: 'Skillon 技能交易平台',
  systemDescription: '技能交易与交换平台',
  contact: 'contact@skillon.com',
  copyright: '© 2026 Skillon. All rights reserved.'
})

// 邮件配置
const emailConfig = reactive({
  smtpServer: 'smtp.example.com',
  smtpPort: 587,
  senderEmail: 'noreply@skillon.com',
  senderPassword: 'password'
})

// 支付配置
const paymentConfig = reactive({
  wechatMerchantId: '1234567890',
  wechatApiKey: 'wechat_api_key',
  alipayMerchantId: '2088123456789012',
  alipayAppId: '2021000000000000'
})

// 操作日志
const logList = ref([
  {
    id: 1,
    username: 'admin',
    operation: '登录系统',
    ip: '127.0.0.1',
    createTime: '2026-04-12 10:30:00'
  },
  {
    id: 2,
    username: 'admin',
    operation: '修改用户状态',
    ip: '127.0.0.1',
    createTime: '2026-04-12 10:15:00'
  },
  {
    id: 3,
    username: 'admin',
    operation: '审核商家',
    ip: '127.0.0.1',
    createTime: '2026-04-12 09:45:00'
  }
])

// 分页
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(3)

// 保存基础配置
const saveBasicConfig = () => {
  console.log('保存基础配置:', basicConfig)
  ElMessage.success('保存成功')
}

// 保存邮件配置
const saveEmailConfig = () => {
  console.log('保存邮件配置:', emailConfig)
  ElMessage.success('保存成功')
}

// 保存支付配置
const savePaymentConfig = () => {
  console.log('保存支付配置:', paymentConfig)
  ElMessage.success('保存成功')
}

// 分页
const handleSizeChange = (size: number) => {
  pageSize.value = size
  // 模拟分页
}

const handleCurrentChange = (current: number) => {
  currentPage.value = current
  // 模拟分页
}

onMounted(() => {
  // 模拟数据加载
  console.log('System loaded')
})
</script>

<style scoped>
.system {
  padding: 0;
}

.page-title {
  font-size: 24px;
  font-weight: bold;
  margin-bottom: 24px;
  color: #303133;
}

.info-card {
  margin-bottom: 24px;
}

.config-card {
  margin-bottom: 24px;
}

.log-card {
  margin-bottom: 24px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.pagination {
  margin-top: 24px;
  display: flex;
  justify-content: flex-end;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .page-title {
    font-size: 20px;
  }
  
  .info-card,
  .config-card,
  .log-card {
    margin-bottom: 16px;
  }
  
  .pagination {
    margin-top: 16px;
  }
}
</style>