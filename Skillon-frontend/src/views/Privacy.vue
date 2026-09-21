<template>
  <div class="privacy-page">
    <div class="container">
      <h1 class="page-title">隐私政策</h1>
      
      <div class="content">
        <section class="section">
          <h2 class="section-title">1. 信息收集</h2>
          <p class="section-text">
            我们会收集您注册时提供的个人信息，以及使用平台时产生的使用信息，
            以提供更好的服务。
          </p>
        </section>

        <section class="section">
          <h2 class="section-title">2. 信息使用</h2>
          <p class="section-text">
            我们收集的信息将用于提供、维护和改进我们的服务，
            并保障您的账号安全。
          </p>
        </section>

        <section class="section">
          <h2 class="section-title">3. 信息共享</h2>
          <p class="section-text">
            我们不会出售您的个人信息。在法律要求或保护用户权益的情况下，
            我们可能会共享您的信息。
          </p>
        </section>

        <section class="section">
          <h2 class="section-title">4. 信息安全</h2>
          <p class="section-text">
            我们采取合理的技术和管理措施保护您的信息安全，
            但请注意，互联网传输无法保证100%安全。
          </p>
        </section>

        <section class="section">
          <h2 class="section-title">5. 您的权利</h2>
          <p class="section-text">
            您有权访问、更新或删除您的个人信息，也可以选择退出某些信息收集。
          </p>
        </section>

        <section class="section">
          <h2 class="section-title">6. 政策更新</h2>
          <p class="section-text">
            我们可能会更新本隐私政策，更新后的政策将在平台上公布。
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
</script>

<style scoped>
.privacy-page {
  min-height: 100vh;
  padding: 48px 0 72px;
  background: #EBE5DF;
}

.container {
  max-width: 800px;
  margin: 0 auto;
  padding: 0 20px;
}

.page-title {
  font-size: 32px;
  font-weight: bold;
  color: #4A4238;
  text-align: center;
  margin-bottom: 40px;
}

.content {
  background: #EBE5DF;
  border-radius: 24px;
  padding: 40px;
  box-shadow: 8px 8px 16px #cdc7c0, -8px -8px 16px #ffffff;
  border: 1px solid rgba(255, 255, 255, 0.3);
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
  color: #4A4238;
  margin-bottom: 12px;
}

.section-text {
  font-size: 15px;
  line-height: 1.8;
  color: #857F79;
  margin: 0;
}

.last-updated {
  margin-top: 48px;
  padding-top: 24px;
  border-top: 1px solid rgba(205, 199, 192, 0.3);
  text-align: center;
  color: #A69B8D;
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
