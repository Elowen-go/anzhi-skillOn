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
      <el-descriptions :column="2" border v-loading="systemInfoLoading">
        <el-descriptions-item label="系统名称">{{ systemInfo.systemName }}</el-descriptions-item>
        <el-descriptions-item label="版本">{{ systemInfo.version }}</el-descriptions-item>
        <el-descriptions-item label="运行环境">{{ systemInfo.environment }}</el-descriptions-item>
        <el-descriptions-item label="服务器地址">{{ systemInfo.serverAddress }}</el-descriptions-item>
        <el-descriptions-item label="数据库状态">
          <el-tag :type="systemInfo.databaseStatus === 'online' ? 'success' : 'danger'">
            {{ systemInfo.databaseStatus === 'online' ? '正常' : '异常' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="缓存状态">
          <el-tag :type="systemInfo.cacheStatus === 'online' ? 'success' : 'danger'">
            {{ systemInfo.cacheStatus === 'online' ? '正常' : '异常' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="最后更新">{{ systemInfo.lastUpdate || '-' }}</el-descriptions-item>
        <el-descriptions-item label="系统状态">
          <el-tag :type="systemInfo.status === 'running' ? 'success' : 'danger'">
            {{ systemInfo.status === 'running' ? '运行中' : '停止' }}
          </el-tag>
        </el-descriptions-item>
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
          <el-form :model="basicConfig" label-width="120px" v-loading="loading">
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
              <el-button type="primary" @click="saveBasicConfig" :loading="saving">保存配置</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>
        <el-tab-pane label="邮件配置" name="email">
          <el-form :model="emailConfig" label-width="120px" v-loading="loading">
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
              <el-button type="primary" @click="saveEmailConfig" :loading="saving">保存配置</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>
        <el-tab-pane label="支付配置" name="payment">
          <el-form :model="paymentConfig" label-width="120px" v-loading="loading">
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
              <el-button type="primary" @click="savePaymentConfig" :loading="saving">保存配置</el-button>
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
      <el-table :data="logList" stripe style="width: 100%" v-loading="logLoading">
        <el-table-column prop="id" label="日志ID" width="100"></el-table-column>
        <el-table-column prop="username" label="操作用户" width="120"></el-table-column>
        <el-table-column prop="operation" label="操作内容"></el-table-column>
        <el-table-column prop="ipAddress" label="IP地址" width="150"></el-table-column>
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
import { systemApi } from '../../api/system'

// 标签页
const activeTab = ref('basic')
const loading = ref(false)
const saving = ref(false)
const systemInfoLoading = ref(false)
const logLoading = ref(false)

// 系统信息
const systemInfo = reactive({
  systemName: '',
  version: '',
  environment: '',
  serverAddress: '',
  databaseStatus: '',
  cacheStatus: '',
  lastUpdate: '',
  status: ''
})

// 基础配置
const basicConfig = reactive({
  systemName: '',
  systemDescription: '',
  contact: '',
  copyright: ''
})

// 邮件配置
const emailConfig = reactive({
  smtpServer: '',
  smtpPort: '',
  senderEmail: '',
  senderPassword: ''
})

// 支付配置
const paymentConfig = reactive({
  wechatMerchantId: '',
  wechatApiKey: '',
  alipayMerchantId: '',
  alipayAppId: ''
})

// 操作日志
const logList = ref([])

// 分页
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 加载系统信息
const loadSystemInfo = async () => {
  systemInfoLoading.value = true
  try {
    const res = await systemApi.getSystemInfo()
    if (res.data) {
      Object.assign(systemInfo, res.data)
    }
  } catch (err) {
    console.error('加载系统信息失败:', err)
  } finally {
    systemInfoLoading.value = false
  }
}

// 加载配置
const loadConfigs = async () => {
  loading.value = true
  try {
    const [basicRes, emailRes, paymentRes] = await Promise.all([
      systemApi.getBasicConfig(),
      systemApi.getEmailConfig(),
      systemApi.getPaymentConfig()
    ])
    
    if (basicRes.data) {
      Object.assign(basicConfig, basicRes.data)
    }
    if (emailRes.data) {
      Object.assign(emailConfig, emailRes.data)
    }
    if (paymentRes.data) {
      Object.assign(paymentConfig, paymentRes.data)
    }
  } catch (err) {
    console.error('加载配置失败:', err)
    ElMessage.error('加载配置失败')
  } finally {
    loading.value = false
  }
}

// 加载操作日志
const loadLogs = async () => {
  logLoading.value = true
  try {
    const res = await systemApi.getLogs(currentPage.value, pageSize.value)
    if (res.data) {
      logList.value = res.data.records || []
      total.value = res.data.total || 0
    }
  } catch (err) {
    console.error('加载操作日志失败:', err)
  } finally {
    logLoading.value = false
  }
}

// 保存基础配置
const saveBasicConfig = async () => {
  saving.value = true
  try {
    await systemApi.updateBasicConfig(basicConfig)
    ElMessage.success('保存成功')
    loadSystemInfo()
  } catch (err) {
    console.error('保存基础配置失败:', err)
    ElMessage.error('保存失败')
  } finally {
    saving.value = false
  }
}

// 保存邮件配置
const saveEmailConfig = async () => {
  saving.value = true
  try {
    await systemApi.updateEmailConfig(emailConfig)
    ElMessage.success('保存成功')
  } catch (err) {
    console.error('保存邮件配置失败:', err)
    ElMessage.error('保存失败')
  } finally {
    saving.value = false
  }
}

// 保存支付配置
const savePaymentConfig = async () => {
  saving.value = true
  try {
    await systemApi.updatePaymentConfig(paymentConfig)
    ElMessage.success('保存成功')
  } catch (err) {
    console.error('保存支付配置失败:', err)
    ElMessage.error('保存失败')
  } finally {
    saving.value = false
  }
}

// 分页
const handleSizeChange = (size: number) => {
  pageSize.value = size
  loadLogs()
}

const handleCurrentChange = (current: number) => {
  currentPage.value = current
  loadLogs()
}

onMounted(() => {
  loadSystemInfo()
  loadConfigs()
  loadLogs()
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
