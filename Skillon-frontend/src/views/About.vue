<template>
  <div class="about-page">
    <div class="container">
      <h1 class="page-title">关于我们</h1>
      
      <div class="content">
        <section class="section">
          <h2 class="section-title">我们是谁</h2>
          <p class="section-text">
            SkillOn 是一个专注于技能交换的在线平台，我们相信每个人都拥有独特的技能和知识，
            也都有学习新技能的渴望。我们致力于打造一个开放、友好的社区，让技能流动起来，
            让知识共享变得简单。
          </p>
        </section>

        <section class="section">
          <h2 class="section-title">我们的使命</h2>
          <p class="section-text">
            通过技能交换，打破传统的学习和交易模式，让每个人都能以自己的方式成长。
            无论你是想学习编程、设计、语言，还是想分享你的艺术、运动、生活技能，
            都能在这里找到志同道合的伙伴。
          </p>
        </section>

        <section class="section">
          <h2 class="section-title">我们的价值观</h2>
          <div class="values-grid">
            <div class="value-card">
              <h3>开放</h3>
              <p>欢迎所有背景的人加入</p>
            </div>
            <div class="value-card">
              <h3>尊重</h3>
              <p>尊重每一位用户和他们的技能</p>
            </div>
            <div class="value-card">
              <h3>分享</h3>
              <p>鼓励知识和技能的交流</p>
            </div>
            <div class="value-card">
              <h3>成长</h3>
              <p>帮助每个人实现自我提升</p>
            </div>
          </div>
        </section>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
</script>

<style scoped>
.about-page {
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
  margin-bottom: 40px;
}

.section:last-child {
  margin-bottom: 0;
}

.section-title {
  font-size: 20px;
  font-weight: bold;
  color: #4A4238;
  margin-bottom: 16px;
}

.section-text {
  font-size: 15px;
  line-height: 1.8;
  color: #857F79;
  margin: 0;
}

.values-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
  gap: 24px;
  margin-top: 24px;
}

.value-card {
  text-align: center;
  padding: 24px;
  background: #EBE5DF;
  border-radius: 16px;
  box-shadow: 4px 4px 8px #cdc7c0, -4px -4px 8px #ffffff;
}

.value-card h3 {
  font-size: 18px;
  font-weight: bold;
  color: #D4A373;
  margin: 0 0 8px 0;
}

.value-card p {
  font-size: 14px;
  color: #857F79;
  margin: 0;
}

@media (max-width: 768px) {
  .page-title {
    font-size: 24px;
  }
  
  .content {
    padding: 24px;
  }
  
  .values-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: 16px;
  }
}
</style>
