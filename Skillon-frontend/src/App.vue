<template>
  <div id="app">
    <router-view />
  </div>
</template>

<script setup lang="ts">
import { onMounted } from 'vue'
import { useUserStore } from './stores/user'

// App.vue 作为应用的根组件
onMounted(() => {
  // 应用初始化时恢复用户登录状态
  const userStore = useUserStore()
  userStore.restoreState()
})
</script>

<style>
/* 全局样式 */
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

body {
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
  font-size: 14px;
  line-height: 1.5;
  color: #303133;
  background-color: #f5f7fa;
}

#app {
  min-height: 100vh;
}

/* 自定义滚动条 */
::-webkit-scrollbar {
  width: 8px;
  height: 8px;
}

::-webkit-scrollbar-track {
  background: #f1f1f1;
}

::-webkit-scrollbar-thumb {
  background: #c1c1c1;
  border-radius: 4px;
}

::-webkit-scrollbar-thumb:hover {
  background: #a8a8a8;
}

/* 统一登录引导弹窗与暖色品牌界面 */
.el-overlay-message-box .skillon-login-dialog {
  width: min(420px, calc(100vw - 32px));
  padding: 0;
  overflow: hidden;
  border: 1px solid rgba(212, 163, 115, 0.28);
  border-radius: 16px;
  background: #EBE5DF;
  box-shadow: 14px 14px 32px #c4bdb5, -8px -8px 20px #ffffff;
}

.skillon-login-dialog .el-message-box__header {
  padding: 22px 24px 8px;
}

.skillon-login-dialog .el-message-box__title {
  color: #4A4238;
  font-size: 18px;
  font-weight: 600;
}

.skillon-login-dialog .el-message-box__headerbtn {
  top: 18px;
  right: 18px;
  width: 28px;
  height: 28px;
  border-radius: 50%;
  color: #8f8378;
}

.skillon-login-dialog .el-message-box__headerbtn:hover {
  background: rgba(212, 163, 115, 0.16);
  color: #D4A373;
}

.skillon-login-dialog .el-message-box__content {
  padding: 12px 24px 18px;
}

.skillon-login-dialog .el-message-box__container {
  align-items: flex-start;
  gap: 10px;
}

.skillon-login-dialog .el-message-box__status {
  margin-top: 2px;
  color: #D4A373;
}

.skillon-login-dialog .el-message-box__message {
  color: #75695d;
  font-size: 14px;
  line-height: 1.7;
}

.skillon-login-dialog .el-message-box__btns {
  gap: 10px;
  padding: 0 24px 22px;
}

.skillon-login-dialog .el-message-box__btns .el-button {
  min-width: 88px;
  height: 36px;
  border-radius: 10px;
  font-weight: 500;
}

.skillon-login-dialog .el-message-box__btns .el-button:not(.el-button--primary) {
  border-color: rgba(212, 163, 115, 0.42);
  background: rgba(255, 255, 255, 0.3);
  color: #75695d;
}

.skillon-login-dialog .el-message-box__btns .el-button:not(.el-button--primary):hover {
  border-color: #D4A373;
  background: rgba(212, 163, 115, 0.12);
  color: #A9784D;
}

.skillon-login-dialog .el-message-box__btns .el-button--primary {
  border-color: #D4A373;
  background: #D4A373;
  color: #ffffff;
  box-shadow: 4px 4px 10px rgba(196, 147, 99, 0.35);
}

.skillon-login-dialog .el-message-box__btns .el-button--primary:hover {
  border-color: #c49363;
  background: #c49363;
}

@media (max-width: 480px) {
  .el-overlay-message-box .skillon-login-dialog {
    width: calc(100vw - 32px);
  }

  .skillon-login-dialog .el-message-box__header,
  .skillon-login-dialog .el-message-box__content {
    padding-left: 20px;
    padding-right: 20px;
  }

  .skillon-login-dialog .el-message-box__btns {
    padding-left: 20px;
    padding-right: 20px;
  }
}
</style>
