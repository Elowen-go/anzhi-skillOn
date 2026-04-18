<template>
  <div class="terms-page">
    <div class="container">
      <h1 class="page-title">服务条款</h1>
      
      <div class="content">
        <section class="section">
          <h2 class="section-title">1. 接受条款</h2>
          <p class="section-text">
            欢迎使用 SkillOn 平台。在使用本平台服务前，请您仔细阅读并理解本服务条款。
            使用本平台即表示您同意接受本条款的约束。
          </p>
        </section>

        <section class="section">
          <h2 class="section-title">2. 用户账号</h2>
          <p class="section-text">
            您需要注册账号才能使用本平台的部分功能。您有责任保护您的账号安全，
            并对您账号下的所有行为负责。
          </p>
        </section>

        <section class="section">
          <h2 class="section-title">3. 用户行为准则</h2>
          <p class="section-text">
            在使用本平台服务时，请遵守法律法规，尊重他人，不得发布违法或不当内容。
          </p>
        </section>

        <section class="section">
          <h2 class="section-title">4. 服务内容</h2>
          <p class="section-text">
            SkillOn 提供技能交换和服务交易平台，我们不参与具体的技能交换或服务交易，
            仅提供平台服务。
          </p>
        </section>

        <section class="section">
          <h2 class="section-title">5. 免责声明</h2>
          <p class="section-text">
            在法律允许的范围内，我们不对平台服务的可用性、准确性、完整性提供任何担保。
            用户使用平台服务的风险由用户自行承担。
          </p>
        </section>

        <section class="section">
          <h2 class="section-title">6. 条款更新</h2>
          <p class="section-text">
            我们有权随时更新本服务条款，更新后的条款将在平台上公布。
            继续使用平台服务即表示您接受更新后的条款。
          </p>
        </section>

        <div class="last-updated">
          最后更新：2026年4月
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
</script>

<style scoped>
.terms-page {
  min-height: 60vh;
  padding: 40px 0;
}

.container {
  max-width: 800px;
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
  margin-bottom: 12px;
}

.section-text {
  font-size: 15px;
  line-height: 1.8;
  color: #606266;
  margin: 0;
}

.last-updated {
  margin-top: 48px;
  padding-top: 24px;
  border-top: 1px solid #e8e8e8;
  text-align: center;
  color: #909399;
  font-size: 14px;
}

@media (max-width: 768px) {
  .page-title {
    font-size: 24px;
  }
  
  .content {
    padding: 24px;
  }
}
</style>
