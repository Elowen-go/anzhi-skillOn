import { createRouter, createWebHistory } from 'vue-router'

const router = createRouter({
  history: createWebHistory(),
  scrollBehavior() {
    return { top: 0 }
  },
  routes: [
    {
      path: '/login',
      name: 'Login',
      component: () => import('../views/Login.vue'),
      meta: { title: '登录' }
    },
    {
      path: '/register',
      name: 'Register',
      component: () => import('../views/Register.vue'),
      meta: { title: '注册' }
    },
    {
      path: '/about',
      name: 'About',
      component: () => import('../views/About.vue'),
      meta: { title: '关于我们' }
    },
    {
      path: '/terms',
      name: 'Terms',
      component: () => import('../views/Terms.vue'),
      meta: { title: '服务条款' }
    },
    {
      path: '/privacy',
      name: 'Privacy',
      component: () => import('../views/Privacy.vue'),
      meta: { title: '隐私政策' }
    },
    {
      path: '/contact',
      name: 'Contact',
      component: () => import('../views/Contact.vue'),
      meta: { title: '联系我们' }
    },
    {
      path: '/admin',
      name: 'Admin',
      component: () => import('../views/admin/Layout.vue'),
      meta: { title: '管理中心', requiresAuth: true, role: 1 },
      children: [
        {
          path: 'home',
          name: 'AdminHome',
          component: () => import('../views/admin/Home.vue'),
          meta: { title: '仪表盘' }
        },
        {
          path: 'user-manage',
          name: 'UserManage',
          component: () => import('../views/admin/UserManage.vue'),
          meta: { title: '用户管理' }
        },
        {
          path: 'user-role',
          name: 'UserRole',
          component: () => import('../views/admin/RoleManage.vue'),
          meta: { title: '角色管理' }
        },
        {
          path: 'merchant-manage',
          name: 'MerchantManage',
          component: () => import('../views/admin/MerchantManage.vue'),
          meta: { title: '商家管理' }
        },
        {
          path: 'merchant-audit',
          name: 'MerchantAudit',
          component: () => import('../views/admin/MerchantAudit.vue'),
          meta: { title: '商家审核' }
        },
        {
          path: 'withdrawal-audit',
          name: 'WithdrawalAudit',
          component: () => import('../views/admin/WithdrawalAudit.vue'),
          meta: { title: '提现审核' }
        },
        {
          path: 'service-manage',
          name: 'ServiceManage',
          component: () => import('../views/admin/ServiceManage.vue'),
          meta: { title: '服务管理' }
        },
        {
          path: 'service-audit',
          name: 'ServiceAudit',
          component: () => import('../views/admin/ServiceAudit.vue'),
          meta: { title: '服务审核' }
        },
        {
          path: 'order-manage',
          name: 'OrderManage',
          component: () => import('../views/admin/OrderManage.vue'),
          meta: { title: '订单管理' }
        },
        {
          path: 'evaluation-manage',
          name: 'EvaluationManage',
          component: () => import('../views/admin/EvaluationManage.vue'),
          meta: { title: '评价管理' }
        },
        {
          path: 'complaint-manage',
          name: 'ComplaintManage',
          component: () => import('../views/admin/ComplaintManage.vue'),
          meta: { title: '投诉管理' }
        },
        {
          path: 'statistics',
          name: 'Statistics',
          component: () => import('../views/admin/Statistics.vue'),
          meta: { title: '数据统计' }
        },
        {
          path: 'category',
          name: 'CategoryManage',
          component: () => import('../views/admin/CategoryManage.vue'),
          meta: { title: '分类管理' }
        },
        {
          path: 'skill-exchange-manage',
          name: 'SkillExchangeManage',
          component: () => import('../views/admin/SkillExchangeManage.vue'),
          meta: { title: '技能交换列表' }
        },
        {
          path: 'skill-exchange-apply',
          name: 'SkillExchangeApplyManage',
          component: () => import('../views/admin/SkillExchangeApplyManage.vue'),
          meta: { title: '申请管理' }
        },
        {
          path: 'system',
          name: 'System',
          component: () => import('../views/admin/System.vue'),
          meta: { title: '系统设置' }
        },
        {
          path: 'badge-manage',
          name: 'BadgeManage',
          component: () => import('../views/admin/BadgeManage.vue'),
          meta: { title: '徽章管理' }
        },
      ]
    },
    {
      path: '/user',
      name: 'User',
      component: () => import('../views/user/Layout.vue'),
      meta: { title: '用户中心' },
      children: [
        {
          path: 'home',
          name: 'UserHome',
          component: () => import('../views/user/Home.vue'),
          meta: { title: '首页' }
        },
        {
          path: 'services',
          name: 'UserServices',
          component: () => import('../views/user/Services.vue'),
          meta: { title: '服务列表' }
        },
        {
          path: 'service/:id',
          name: 'UserServiceDetail',
          component: () => import('../views/user/ServiceDetail.vue'),
          meta: { title: '服务详情' }
        },
        {
          path: 'skill-exchanges',
          redirect: '/user/skill-exchange'
        },
        {
          path: 'skill-exchange',
          name: 'UserSkillExchange',
          component: () => import('../views/user/SkillExchange.vue'),
          meta: { title: '技能交换' }
        },
        {
          path: 'skill-detail/:id',
          name: 'UserSkillDetail',
          component: () => import('../views/user/SkillDetail.vue'),
          meta: { title: '技能详情' }
        },
        {
          path: 'create-skill',
          name: 'UserCreateSkill',
          component: () => import('../views/user/CreateSkill.vue'),
          meta: { title: '发布技能', requiresAuth: true }
        },
        {
          path: 'create-skill/:id',
          name: 'UserEditSkill',
          component: () => import('../views/user/CreateSkill.vue'),
          meta: { title: '编辑技能', requiresAuth: true }
        },
        {
          path: 'orders',
          name: 'UserOrders',
          component: () => import('../views/user/Orders.vue'),
          meta: { title: '我的订单', requiresAuth: true }
        },
        {
          path: 'transactions',
          name: 'UserTransactions',
          component: () => import('../views/user/Transactions.vue'),
          meta: { title: '交易记录', requiresAuth: true }
        },
        {
          path: 'evaluations',
          name: 'UserEvaluations',
          component: () => import('../views/user/Evaluations.vue'),
          meta: { title: '评价管理', requiresAuth: true }
        },
        {
          path: 'complaints',
          name: 'UserComplaints',
          component: () => import('../views/user/Complaints.vue'),
          meta: { title: '投诉管理', requiresAuth: true }
        },
        {
          path: 'my-coupons',
          name: 'UserMyCoupons',
          component: () => import('../views/user/MyCoupons.vue'),
          meta: { title: '我的优惠券', requiresAuth: true }
        },
        {
          path: 'profile',
          name: 'UserProfile',
          component: () => import('../views/user/Profile.vue'),
          meta: { title: '个人中心', requiresAuth: true }
        },
        {
          path: 'merchant/:id',
          name: 'UserMerchant',
          component: () => import('../views/user/Merchant.vue'),
          meta: { title: '商家店铺' }
        },
        {
          path: 'order/create',
          name: 'UserOrderCreate',
          component: () => import('../views/user/OrderCreate.vue'),
          meta: { title: '创建订单', requiresAuth: true }
        },
        {
          path: 'payment',
          name: 'UserPayment',
          component: () => import('../views/user/Payment.vue'),
          meta: { title: '订单支付', requiresAuth: true }
        },
        {
          path: 'payment-result',
          name: 'UserPaymentResult',
          component: () => import('../views/user/PaymentResult.vue'),
          meta: { title: '支付结果', requiresAuth: true }
        },
        {
          path: 'order/:id',
          name: 'UserOrderDetail',
          component: () => import('../views/user/OrderDetail.vue'),
          meta: { title: '订单详情', requiresAuth: true }
        },
        {
          path: 'chat',
          name: 'UserChat',
          component: () => import('../views/user/Chat.vue'),
          meta: { title: '聊天', requiresAuth: true }
        },
        {
          path: 'messages',
          name: 'UserMessages',
          component: () => import('../views/user/Messages.vue'),
          meta: { title: '消息中心', requiresAuth: true }
        },
        {
          path: 'activities',
          name: 'Activities',
          component: () => import('../views/user/Activities.vue'),
          meta: { title: '活动中心' }
        }
      ]
    },
    {
      path: '/merchant-entry',
      name: 'MerchantEntry',
      component: () => import('../views/MerchantEntry.vue'),
      meta: { title: '商家入驻', requiresAuth: true }
    },
    {
      path: '/merchant',
      name: 'Merchant',
      component: () => import('../views/merchant/Layout.vue'),
      meta: { title: '商家中心', requiresAuth: true, role: 2 },
      children: [
        {
          path: 'home',
          name: 'MerchantHome',
          component: () => import('../views/merchant/Home.vue'),
          meta: { title: '仪表盘', requiresAuth: true, role: 2 }
        },
        {
          path: 'service-manage',
          name: 'MerchantServiceManage',
          component: () => import('../views/merchant/ServiceManage.vue'),
          meta: { title: '服务管理', requiresAuth: true, role: 2 }
        },
        {
          path: 'order-manage',
          name: 'MerchantOrderManage',
          component: () => import('../views/merchant/OrderManage.vue'),
          meta: { title: '订单管理', requiresAuth: true, role: 2 }
        },
        {
          path: 'refund-manage',
          name: 'MerchantRefundManage',
          component: () => import('../views/merchant/RefundManage.vue'),
          meta: { title: '售后管理', requiresAuth: true, role: 2 }
        },
        {
          path: 'evaluation-manage',
          name: 'MerchantEvaluationManage',
          component: () => import('../views/merchant/EvaluationManage.vue'),
          meta: { title: '评价管理', requiresAuth: true, role: 2 }
        },
        {
          path: 'complaint-manage',
          name: 'MerchantComplaintManage',
          component: () => import('../views/merchant/ComplaintManage.vue'),
          meta: { title: '投诉管理', requiresAuth: true, role: 2 }
        },
        {
          path: 'profile',
          name: 'MerchantProfile',
          component: () => import('../views/merchant/Profile.vue'),
          meta: { title: '个人中心', requiresAuth: true, role: 2 }
        },
        {
          path: 'chat',
          name: 'MerchantChat',
          component: () => import('../views/merchant/Chat.vue'),
          meta: { title: '消息', requiresAuth: true, role: 2 }
        },
        {
          path: 'finance-manage',
          name: 'MerchantFinanceManage',
          component: () => import('../views/merchant/FinanceManage.vue'),
          meta: { title: '财务管理', requiresAuth: true, role: 2 }
        },
        {
          path: 'shop-setting',
          name: 'MerchantShopSetting',
          component: () => import('../views/merchant/ShopSetting.vue'),
          meta: { title: '店铺设置', requiresAuth: true, role: 2 }
        },
        {
          path: 'marketing-tool',
          name: 'MerchantMarketingTool',
          component: () => import('../views/merchant/MarketingTool.vue'),
          meta: { title: '营销工具', requiresAuth: true, role: 2 }
        }
      ]
    },
    {
      path: '/',
      redirect: '/user/home'
    }
  ]
})

// 路由守卫
router.beforeEach((to, _from, next) => {
  // 设置页面标题
  document.title = `${to.meta.title || 'Skillon'} - 技能交易平台`
  
  // 无需登录的页面
  if (to.path === '/login') {
    next()
    return
  }
  
  // 需要登录的页面
  const token = localStorage.getItem('token')
  if (!token && to.meta.requiresAuth) {
    const redirect = encodeURIComponent(to.fullPath)
    next(`/login?redirect=${redirect}`)
    return
  }
  
  // 管理员页面需要管理员角色
  if (to.meta.requiresAuth && to.meta.role === 1) {
    const role = localStorage.getItem('role')
    if (role != '1') {
      next('/user/home')
      return
    }
  }
  
  // 商家页面需要商家角色
  if (to.meta.requiresAuth && to.meta.role === 2) {
    const role = localStorage.getItem('role')
    if (role != '2') {
      next('/user/home')
      return
    }
  }
  
  next()
})

export default router
