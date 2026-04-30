<template>
  <el-container style="min-height: 100vh">
    <el-aside :width="isCollapse ? '64px' : '200px'" class="aside" :class="{ 'is-collapse': isCollapse }">
      <div class="logo">
        <h3 class="logo-text">Skillon</h3>
      </div>
      <el-menu
        :default-active="activeMenu"
        class="menu"
        :collapse="isCollapse"
        :collapse-transition="false"
        router
        background-color="#ffffff"
        text-color="#303133"
        active-text-color="#409EFF"
      >
        <el-menu-item index="/admin/home">
          <el-icon><House /></el-icon>
          <template #title>仪表盘</template>
        </el-menu-item>
        <el-sub-menu index="user">
          <template #title>
            <el-icon><User /></el-icon>
            <span>用户管理</span>
          </template>
          <el-menu-item index="/admin/user-manage">用户列表</el-menu-item>
          <el-menu-item index="/admin/user-role">角色管理</el-menu-item>
        </el-sub-menu>
        <el-sub-menu index="merchant">
          <template #title>
            <el-icon><Shop /></el-icon>
            <span>商家管理</span>
          </template>
          <el-menu-item index="/admin/merchant-manage">商家列表</el-menu-item>
          <el-menu-item index="/admin/merchant-audit">商家审核</el-menu-item>
          <el-menu-item index="/admin/withdrawal-audit">提现审核</el-menu-item>
        </el-sub-menu>
        <el-sub-menu index="service">
          <template #title>
            <el-icon><Goods /></el-icon>
            <span>服务管理</span>
          </template>
          <el-menu-item index="/admin/service-manage">服务列表</el-menu-item>
          <el-menu-item index="/admin/service-audit">服务审核</el-menu-item>
          <el-menu-item index="/admin/category">分类管理</el-menu-item>
        </el-sub-menu>
        <el-menu-item index="/admin/order-manage">
          <el-icon><Ticket /></el-icon>
          <template #title>订单管理</template>
        </el-menu-item>
        <el-menu-item index="/admin/evaluation-manage">
          <el-icon><Star /></el-icon>
          <template #title>评价管理</template>
        </el-menu-item>
        <el-menu-item index="/admin/complaint-manage">
          <el-icon><Warning /></el-icon>
          <template #title>投诉管理</template>
        </el-menu-item>
        <el-sub-menu index="skill">
          <template #title>
            <el-icon><MagicStick /></el-icon>
            <span>技能交换</span>
          </template>
          <el-menu-item index="/admin/skill-exchange-manage">交换列表</el-menu-item>
          <el-menu-item index="/admin/skill-exchange-apply">申请管理</el-menu-item>
        </el-sub-menu>
        <el-menu-item index="/admin/badge-manage">
          <el-icon><Badge /></el-icon>
          <template #title>徽章管理</template>
        </el-menu-item>
        <el-menu-item index="/admin/statistics">
          <el-icon><DataAnalysis /></el-icon>
          <template #title>数据统计</template>
        </el-menu-item>
        <el-menu-item index="/admin/system">
          <el-icon><Setting /></el-icon>
          <template #title>系统设置</template>
        </el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="header">
        <div class="header-left">
          <el-button type="text" @click="toggleCollapse">
            <el-icon><Menu /></el-icon>
          </el-button>
          <el-breadcrumb>
            <el-breadcrumb-item v-for="(item, index) in breadcrumb" :key="index" :to="item.path">
              {{ item.title }}
            </el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="header-right">
          <el-dropdown>
            <span class="user">
              <el-avatar :size="32" :src="userAvatar"></el-avatar>
              <span>{{ username }}</span>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="handleProfile">个人中心</el-dropdown-item>
                <el-dropdown-item @click="handleLogout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>
      <el-main class="main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import {
  House,
  User,
  Shop,
  Goods,
  Ticket,
  Star,
  Warning,
  MagicStick,
  DataAnalysis,
  Setting,
  Menu
} from '@element-plus/icons-vue'
import { getImageUrl } from '../../utils/url'

const router = useRouter()
const route = useRoute()

const isCollapse = ref(false)
const activeMenu = ref('/admin/home')
const breadcrumb = ref([{ title: '仪表盘', path: '/admin/home' }])
const username = ref('管理员')
const userAvatar = ref('https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=admin%20avatar%20icon&image_size=square')

const toggleCollapse = () => {
  isCollapse.value = !isCollapse.value
}

const handleProfile = () => {
  // 跳转到个人中心
}

const handleLogout = () => {
  // 退出登录
  localStorage.removeItem('token')
  localStorage.removeItem('role')
  router.push('/login')
}

interface BreadcrumbItem {
  title: string
  path: string
}

const updateBreadcrumb = () => {
  const path = route.path
  const pathArr = path.split('/').filter(item => item)
  const breadcrumbArr: BreadcrumbItem[] = []
  
  let currentPath = ''
  pathArr.forEach((item) => {
    currentPath += `/${item}`
    let title = ''
    switch (item) {
      case 'admin':
        title = '管理中心'
        break
      case 'home':
        title = '仪表盘'
        break
      case 'user-manage':
        title = '用户列表'
        break
      case 'user-role':
        title = '角色管理'
        break
      case 'merchant-manage':
        title = '商家列表'
        break
      case 'merchant-audit':
        title = '商家审核'
        break
      case 'service-manage':
        title = '服务列表'
        break
      case 'service-audit':
        title = '服务审核'
        break
      case 'category':
        title = '分类管理'
        break
      case 'order-manage':
        title = '订单管理'
        break
      case 'evaluation-manage':
        title = '评价管理'
        break
      case 'complaint-manage':
        title = '投诉管理'
        break
      case 'skill-exchange-manage':
        title = '技能交换列表'
        break
      case 'skill-exchange-apply':
        title = '申请管理'
        break
      case 'statistics':
        title = '数据统计'
        break
      case 'system':
        title = '系统设置'
        break
      default:
        title = item
    }
    breadcrumbArr.push({ title, path: currentPath })
  })
  
  breadcrumb.value = breadcrumbArr
  activeMenu.value = path
}

watch(
  () => route.path,
  () => {
    updateBreadcrumb()
  }
)

onMounted(() => {
  updateBreadcrumb()
})
</script>

<style scoped>
.aside {
  background-color: #fff;
  border-right: 1px solid #e8e8e8;
  transition: width 0.3s;
  overflow-y: auto;
  overflow-x: hidden;
}

.aside.is-collapse {
  width: 64px !important;
}

.logo {
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0 20px;
  transition: all 0.3s;
}

.logo-text {
  font-size: 20px;
  font-weight: bold;
  color: #409EFF;
  margin: 0;
  text-align: center;
  writing-mode: horizontal-tb;
  letter-spacing: 2px;
  transition: all 0.3s ease;
}

.is-collapse .logo-text {
  font-size: 24px;
  letter-spacing: 0;
}

.menu {
  border-right: none;
  height: calc(100vh - 64px);
  overflow-y: auto;
  overflow-x: hidden;
}

.header {
  background-color: #fff;
  border-bottom: 1px solid #e8e8e8;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  height: 64px;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

.user {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
}

/* 面包屑导航样式 */
:deep(.el-breadcrumb__item__inner a) {
  color: #303133 !important;
}

:deep(.el-breadcrumb__item:last-child .el-breadcrumb__item__inner) {
  color: #303133 !important;
}

:deep(.el-breadcrumb__separator) {
  color: #909399 !important;
}

/* 侧边栏菜单激活状态样式 */
:deep(.el-menu-item.is-active) {
  background-color: #ecf5ff !important;
}

:deep(.el-menu-item.is-active::before) {
  background-color: #409EFF !important;
}

:deep(.el-sub-menu.is-active > .el-sub-menu__title) {
  background-color: #ecf5ff !important;
}

:deep(.el-sub-menu.is-active > .el-sub-menu__title::before) {
  background-color: #409EFF !important;
}

.main {
  padding: 24px;
  background-color: #f0f2f5;
  min-height: calc(100vh - 64px);
}

/* 响应式设计 */
@media (max-width: 768px) {
  .aside {
    position: fixed;
    left: 0;
    top: 0;
    z-index: 1000;
    height: 100vh;
  }
  
  .header {
    padding: 0 16px;
  }
  
  .main {
    padding: 16px;
  }
}
</style>