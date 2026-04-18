<template>
  <div class="contact-page">
    <div class="container">
      <h1 class="page-title">联系我们</h1>
      
      <div class="content">
        <div class="contact-grid">
          <div class="contact-info">
            <section class="section">
              <h2 class="section-title">联系方式</h2>
              <div class="info-item">
                <el-icon><Message /></el-icon>
                <span>{{ basicConfig.contact || 'contact@skillon.com' }}</span>
              </div>
            </section>

            <section class="section">
              <h2 class="section-title">工作时间</h2>
              <div class="info-item">
                <el-icon><Clock /></el-icon>
                <span>周一至周五 9:00 - 18:00</span>
              </div>
            </section>
          </div>

          <div class="contact-form">
            <section class="section">
              <h2 class="section-title">发送消息</h2>
              <el-form :model="form" label-width="80px">
                <el-form-item label="姓名">
                  <el-input v-model="form.name" placeholder="请输入您的姓名" />
                </el-form-item>
                <el-form-item label="邮箱">
                  <el-input v-model="form.email" placeholder="请输入您的邮箱" />
                </el-form-item>
                <el-form-item label="消息">
                  <el-input 
                    v-model="form.message" 
                    type="textarea" 
                    :rows="5" 
                    placeholder="请输入您的消息"
                  />
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" @click="handleSubmit" :loading="submitting">
                    发送
                  </el-button>
                </el-form-item>
              </el-form>
            </section>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Message, Clock } from '@element-plus/icons-vue'
import { systemApi } from '../api/system'

const basicConfig = ref({
  contact: 'contact@skillon.com'
})

const form = reactive({
  name: '',
  email: '',
  message: ''
})

const submitting = ref(false)

const loadSystemConfig = async () => {
  try {
    const res = await systemApi.getBasicConfig()
    if (res.data) {
      basicConfig.value = { ...basicConfig.value, ...res.data }
    }
  } catch (err) {
    console.error('加载系统配置失败:', err)
  }
}

const handleSubmit = async () => {
  if (!form.name || !form.email || !form.message) {
    ElMessage.warning('请填写完整信息')
    return
  }

  submitting.value = true
  try {
    // 这里应该调用真实的联系我们API
    await new Promise(resolve => setTimeout(resolve, 1000))
    
    ElMessage.success('消息发送成功！我们会尽快回复您')
    Object.assign(form, { name: '', email: '', message: '' })
  } catch (err) {
    console.error('发送失败:', err)
    ElMessage.error('发送失败，请稍后再试')
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  loadSystemConfig()
})
</script>

<style scoped>
.contact-page {
  min-height: 60vh;
  padding: 40px 0;
}

.container {
  max-width: 900px;
  margin: 0 auto;
  padding: 0 20px;
}

.page-title {
  font-size: 32px;
  font-weight: bold;
  color: #303133;
  text-align: center;
  margin-bottom: 48px;
}

.content {
  background: white;
  border-radius: 8px;
  padding: 40px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.contact-grid {
  display: grid;
  grid-template-columns: 1fr 1.5fr;
  gap: 48px;
}

.section {
  margin-bottom: 32px;
}

.section:last-child {
  margin-bottom: 0;
}

.section-title {
  font-size: 18px;
  font-weight: bold;
  color: #303133;
  margin-bottom: 16px;
}

.info-item {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 15px;
  color: #606266;
  margin-bottom: 16px;
}

.info-item:last-child {
  margin-bottom: 0;
}

.info-item .el-icon {
  font-size: 20px;
  color: #409EFF;
}

@media (max-width: 768px) {
  .page-title {
    font-size: 24px;
  }
  
  .content {
    padding: 24px;
  }
  
  .contact-grid {
    grid-template-columns: 1fr;
    gap: 32px;
  }
}
</style>
