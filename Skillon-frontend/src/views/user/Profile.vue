<template>
  <div class="profile-container">
    <!-- 用户信息头部 -->
    <div class="profile-header">
      <div class="header-content">
        <div class="user-avatar">
          <img :src="getImageUrl(user.avatar)" alt="用户头像" />
        </div>
        <div class="user-info">
          <div class="user-top">
            <h2 class="username">{{ user.nickname || user.username }}</h2>
            <span class="user-level-tag">{{ user.level }}</span>
            <button class="edit-btn" @click="editProfile">
              编辑
            </button>
          </div>
          <div class="user-meta">
            <span class="user-id">通行证ID: {{ user.id }}</span>
            <span class="user-join-date">加入时间: {{ user.joinDate }}</span>
          </div>
          <div class="user-stats">
            <div class="stat-item">
              <span class="stat-value">{{ user.skillExchanges.length }}</span>
              <span class="stat-label">成功交换</span>
            </div>
            <div class="stat-item">
              <span class="stat-value">{{ user.level }}</span>
              <span class="stat-label">等级</span>
            </div>
            <div class="stat-item">
              <span class="stat-value">{{ user.score }}</span>
              <span class="stat-label">积分</span>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 主内容区域 -->
    <div class="main-content">
      <!-- 左侧导航 -->
      <div class="side-nav">
        <h3 class="nav-title">个人中心</h3>
        <ul class="nav-list">

          <li class="nav-item" :class="{ active: activeNav === 'skills' }" @click="activeNav = 'skills'">
            <el-icon><Message /></el-icon>
            <span>技能交换</span>
          </li>
          <li class="nav-item" :class="{ active: activeNav === 'skill-applications' }" @click="activeNav = 'skill-applications'">
            <el-icon><Message /></el-icon>
            <span>收到的申请</span>
          </li>
          <li class="nav-item" :class="{ active: activeNav === 'my-applications' }" @click="activeNav = 'my-applications'">
            <el-icon><Message /></el-icon>
            <span>我的申请</span>
          </li>
          <li class="nav-item" :class="{ active: activeNav === 'orders' }" @click="activeNav = 'orders'">
            <el-icon><ShoppingCart /></el-icon>
            <span>我的订单</span>
          </li>
          <li class="nav-item" :class="{ active: activeNav === 'evaluations' }" @click="activeNav = 'evaluations'">
            <el-icon><Star /></el-icon>
            <span>我的评价</span>
          </li>
          <li class="nav-item" :class="{ active: activeNav === 'complaints' }" @click="activeNav = 'complaints'">
            <el-icon><Warning /></el-icon>
            <span>我的投诉</span>
          </li>
          <li class="nav-item" @click="navigateTo('/user/my-coupons')">
            <el-icon><Tickets /></el-icon>
            <span>我的优惠券</span>
          </li>
          <li class="nav-item" :class="{ active: activeNav === 'favorites' }" @click="activeNav = 'favorites'">
            <el-icon><Star /></el-icon>
            <span>我的收藏</span>
          </li>
          <li class="nav-item" :class="{ active: activeNav === 'badges' }" @click="activeNav = 'badges'">
            <el-icon><Medal /></el-icon>
            <span>我的徽章</span>
          </li>
          <li class="nav-item" @click="navigateTo('/merchant-entry')">
            <el-icon><Shop /></el-icon>
            <span>商家入驻</span>
          </li>
          <li class="nav-item" :class="{ active: activeNav === 'profile' }" @click="activeNav = 'profile'">
            <el-icon><User /></el-icon>
            <span>个人资料</span>
          </li>
          <li class="nav-item" :class="{ active: activeNav === 'settings' }" @click="activeNav = 'settings'">
            <el-icon><Setting /></el-icon>
            <span>账户设置</span>
          </li>
        </ul>
      </div>

      <!-- 右侧内容 -->
      <div class="content-area">
        <!-- 技能交换 -->
        <div v-if="activeNav === 'skills'" class="content-section">
          <h3 class="section-title">技能交换</h3>
          <div v-if="user.skillExchanges.length === 0" class="empty-state">
            <el-empty description="暂无技能交换" />
            <el-button type="primary" @click="navigateTo('/user/skill-exchange')">
              <el-icon><Plus /></el-icon>
              发布技能交换
            </el-button>
          </div>
          <div v-else class="skill-exchanges-list">
            <el-card
              v-for="skillExchange in user.skillExchanges"
              :key="skillExchange.id"
              class="skill-exchange-card"
              :body-style="{ padding: '15px' }"
            >
              <div class="skill-exchange-content">
                <h4 class="skill-exchange-title">{{ skillExchange.title }}</h4>
                <p class="skill-exchange-description">{{ skillExchange.description }}</p>
                <div class="skill-exchange-actions">
                  <el-tag :type="getSkillStatusType(skillExchange.status)" size="small" style="margin-right: 8px;">{{ getSkillStatusText(skillExchange.status) }}</el-tag>
                  <el-button v-if="skillExchange.status === 1" type="primary" size="small" @click="editSkillExchange(skillExchange.id)">
                    编辑
                  </el-button>
                  <el-button v-if="skillExchange.status === 1" type="danger" size="small" @click="deleteSkillExchange(skillExchange.id)">
                    删除
                  </el-button>
                  <el-button type="info" size="small" @click="viewSkillExchangeDetail(skillExchange.id)">
                    查看
                  </el-button>
                  <el-button v-if="skillExchange.status === 3" type="success" size="small" @click="evaluateSkillExchange(skillExchange.id)">
                    评价
                  </el-button>
                </div>
              </div>
            </el-card>
          </div>
        </div>

        <!-- 收到的技能交换申请 -->
        <div v-if="activeNav === 'skill-applications'" class="content-section">
          <h3 class="section-title">收到的技能交换申请</h3>
          <div v-if="skillApplications.length === 0" class="empty-state">
            <el-empty description="暂无技能交换申请" />
          </div>
          <div v-else class="skill-applications-groups">
            <!-- 按技能交换分组显示申请 -->
            <div 
              v-for="(applications, skillExchangeTitle) in groupedSkillApplications" 
              :key="skillExchangeTitle"
              class="skill-application-group"
            >
              <el-card class="skill-application-group-card">
                <template #header>
                  <div class="skill-application-group-header">
                    <h4 class="skill-application-group-title" @click="viewSkillExchangeDetail(applications[0].skillExchangeId)">
                      {{ skillExchangeTitle }}
                    </h4>
                    <div class="skill-application-header-actions">
                      <el-button type="primary" size="small" @click="viewSkillExchangeDetail(applications[0].skillExchangeId)">
                        查看详情
                      </el-button>
                      <span class="skill-application-count">{{ applications.length }} 个申请</span>
                    </div>
                  </div>
                </template>
                <div class="skill-application-items">
                  <div 
                    v-for="application in applications" 
                    :key="application.id"
                    class="skill-application-item"
                  >
                    <div class="skill-application-item-content">
                      <div class="skill-application-item-info">
                        <p class="skill-application-applicant">申请人: {{ application.applicantName }}</p>
                        <p class="skill-application-time">申请时间: {{ formatTime(application.createTime) }}</p>
                        <div v-if="application.applyDescription" class="skill-application-reason">
                          <span class="reason-label">申请理由:</span>
                          <span class="reason-text">{{ application.applyDescription }}</span>
                        </div>
                        <div style="display: flex; gap: 8px; margin-top: 8px; align-items: center;">
                          <span style="font-size: 14px; color: #303133; font-weight: 600;">申请状态:</span>
                          <el-tag :type="getApplicationStatusType(application.status)" effect="dark" size="small" style="font-weight: 600; padding: 4px 12px;">
                            {{ getApplicationStatusText(application.status) }}
                          </el-tag>
                          <span v-if="application.skillExchangeStatus" style="font-size: 14px; color: #303133; margin-left: 12px; font-weight: 600;">交换状态:</span>
                          <el-tag v-if="application.skillExchangeStatus" :type="getSkillStatusType(application.skillExchangeStatus)" effect="dark" size="small" style="font-weight: 600; padding: 4px 12px;">
                            {{ getSkillStatusText(application.skillExchangeStatus) }}
                          </el-tag>
                        </div>
                      </div>
                      <div class="skill-application-item-actions">
                        <el-button type="primary" size="small" @click="viewUserProfile(application.applicantId)">
                          查看申请人
                        </el-button>
                        <el-button type="info" size="small" @click="contactApplicant(application.applicantId)">
                          联系申请人
                        </el-button>
                        <el-button v-if="application.status === 0" type="success" size="small" @click="acceptApplication(application.id)">
                          接受
                        </el-button>
                        <el-button v-if="application.status === 0" type="danger" size="small" @click="rejectApplication(application.id)">
                          拒绝
                        </el-button>
                      </div>
                    </div>
                  </div>
                </div>
              </el-card>
            </div>
          </div>
        </div>

        <!-- 我的技能交换申请 -->
        <div v-if="activeNav === 'my-applications'" class="content-section">
          <h3 class="section-title">我的技能交换申请</h3>
          <div v-if="myApplications.length === 0" class="empty-state">
            <el-empty description="暂无技能交换申请" />
          </div>
          <div v-else class="my-applications-list">
            <el-card
              v-for="application in myApplications"
              :key="application.id"
              class="my-application-card"
            >
              <div class="my-application-content">
                <div class="my-application-header">
                  <h4 class="my-application-skill-title">{{ application.skillExchangeTitle }}</h4>
                  <div style="display: flex; gap: 8px; align-items: center;">
                    <span style="font-size: 14px; color: #303133; font-weight: 600;">申请状态:</span>
                    <el-tag :type="getApplicationStatusType(application.status)" effect="dark" size="small" style="font-weight: 600; padding: 4px 12px;">
                      {{ getApplicationStatusText(application.status) }}
                    </el-tag>
                    <span v-if="application.skillExchangeStatus" style="font-size: 14px; color: #303133; margin-left: 12px; font-weight: 600;">交换状态:</span>
                    <el-tag v-if="application.skillExchangeStatus" :type="getSkillStatusType(application.skillExchangeStatus)" effect="dark" size="small" style="font-weight: 600; padding: 4px 12px;">
                      {{ getSkillStatusText(application.skillExchangeStatus) }}
                    </el-tag>
                  </div>
                </div>
                <div class="my-application-info">
                  <p class="my-application-time">申请时间: {{ formatTime(application.createTime) }}</p>
                  <p class="my-application-status">状态: {{ getApplicationStatusText(application.status) }}</p>
                  <div v-if="application.applyDescription" class="skill-application-reason">
                    <span class="reason-label">申请理由:</span>
                    <span class="reason-text">{{ application.applyDescription }}</span>
                  </div>
                </div>
                <div class="my-application-actions">
                  <el-button type="primary" size="small" @click="viewSkillExchangeDetail(application.skillExchangeId)">
                    查看技能详情
                  </el-button>
                  <el-button type="info" size="small" @click="contactSkillOwner(application.skillExchangeId)">
                    联系发布者
                  </el-button>
                </div>
              </div>
            </el-card>
          </div>
        </div>

        <!-- 申请人详情对话框 -->
        <el-dialog
          v-model="showUserDialog"
          title="申请人详情"
          width="500px"
        >
          <div v-loading="loadingUser" class="user-detail-content">
            <div v-if="currentUser" class="user-detail-info">
              <div class="user-detail-header">
                <div class="user-avatar">
              <img :src="getImageUrl(currentUser.avatar || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png')" alt="用户头像" />
            </div>
                <div class="user-basic-info">
                  <h3 class="user-name">{{ currentUser.username }}</h3>
                  <p class="user-level">等级: Lv.{{ Math.floor(currentUser.creditScore / 100) + 1 }}</p>
                  <p class="user-rating">评分: {{ currentUser.rating || 0 }}分</p>
                </div>
              </div>
              <div class="user-detail-body">
                <el-descriptions :column="1">
                  <el-descriptions-item label="邮箱">
                    {{ currentUser.email }}
                  </el-descriptions-item>
                  <el-descriptions-item label="电话">
                    {{ currentUser.phone }}
                  </el-descriptions-item>
                  <el-descriptions-item label="城市">
                    {{ currentUser.city }}
                  </el-descriptions-item>
                  <el-descriptions-item label="简介">
                    {{ currentUser.bio }}
                  </el-descriptions-item>
                  <el-descriptions-item label="积分">
                    {{ currentUser.creditScore }}
                  </el-descriptions-item>
                </el-descriptions>
              </div>
            </div>
          </div>
          <template #footer>
            <span class="dialog-footer">
              <el-button @click="showUserDialog = false">关闭</el-button>
              <el-button type="primary" @click="contactApplicant(currentUser?.id)">
                联系申请人
              </el-button>
            </span>
          </template>
        </el-dialog>

        <!-- 编辑个人资料对话框 -->
        <el-dialog
          v-model="showEditDialog"
          title="编辑个人资料"
          width="500px"
        >
          <div v-loading="loadingEdit" class="edit-profile-content">
            <el-form :model="editForm" label-width="80px">
              <el-form-item label="用户名">
                <el-input v-model="editForm.username" placeholder="请输入用户名" />
              </el-form-item>
              <el-form-item label="昵称">
                <el-input v-model="editForm.nickname" placeholder="请输入昵称" />
              </el-form-item>
              <el-form-item label="头像">
                <div class="avatar-uploader">
                  <el-upload
                    class="avatar-uploader"
                    :show-file-list="false"
                    :http-request="handleAvatarUpload"
                    :before-upload="beforeAvatarUpload"
                  >
                    <img v-if="avatarUrl" :src="getImageUrl(avatarUrl)" class="avatar" />
                    <el-icon v-else class="avatar-uploader-icon"><Camera /></el-icon>
                  </el-upload>
                </div>
              </el-form-item>
              <el-form-item label="邮箱">
                <el-input v-model="editForm.email" placeholder="请输入邮箱" />
              </el-form-item>
              <el-form-item label="电话">
                <el-input v-model="editForm.phone" placeholder="请输入电话" />
              </el-form-item>
              <el-form-item label="城市">
                <el-input v-model="editForm.city" placeholder="请输入城市" />
              </el-form-item>
              <el-form-item label="个人简介">
                <el-input
                  v-model="editForm.bio"
                  type="textarea"
                  :rows="4"
                  placeholder="请输入个人简介"
                />
              </el-form-item>
            </el-form>
          </div>
          <template #footer>
            <span class="dialog-footer">
              <el-button @click="showEditDialog = false">取消</el-button>
              <el-button type="primary" @click="saveProfile">
                保存
              </el-button>
            </span>
          </template>
        </el-dialog>

        <!-- 修改密码对话框 -->
        <el-dialog
          v-model="showChangePasswordDialog"
          title="修改密码"
          width="500px"
        >
          <div v-loading="loadingChangePassword" class="change-password-content">
            <el-form :model="changePasswordForm" :rules="changePasswordRules" ref="changePasswordFormRef" label-width="80px">
              <el-form-item label="旧密码" prop="oldPassword">
                <el-input
                  v-model="changePasswordForm.oldPassword"
                  type="password"
                  placeholder="请输入旧密码"
                  show-password
                />
              </el-form-item>
              <el-form-item label="新密码" prop="newPassword">
                <el-input
                  v-model="changePasswordForm.newPassword"
                  type="password"
                  placeholder="请输入新密码"
                  show-password
                />
              </el-form-item>
              <el-form-item label="确认密码" prop="confirmPassword">
                <el-input
                  v-model="changePasswordForm.confirmPassword"
                  type="password"
                  placeholder="请再次输入新密码"
                  show-password
                />
              </el-form-item>
            </el-form>
          </div>
          <template #footer>
            <span class="dialog-footer">
              <el-button @click="showChangePasswordDialog = false">取消</el-button>
              <el-button type="primary" @click="handleChangePassword">
                确认修改
              </el-button>
            </span>
          </template>
        </el-dialog>

    <!-- 绑定邮箱对话框 -->
    <el-dialog
      v-model="showBindEmailDialog"
      title="绑定邮箱"
      width="500px"
    >
      <div v-loading="loadingBindEmail" class="bind-email-content">
        <el-form :model="bindEmailForm" :rules="bindEmailRules" ref="bindEmailFormRef" label-width="80px">
          <el-form-item label="邮箱地址" prop="email">
            <el-input
              v-model="bindEmailForm.email"
              type="email"
              placeholder="请输入邮箱地址"
            />
          </el-form-item>
        </el-form>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="showBindEmailDialog = false">取消</el-button>
          <el-button type="primary" @click="handleBindEmail">
            确认绑定
          </el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 绑定手机对话框 -->
    <el-dialog
      v-model="showBindPhoneDialog"
      title="绑定手机"
      width="500px"
    >
      <div v-loading="loadingBindPhone" class="bind-phone-content">
        <el-form :model="bindPhoneForm" :rules="bindPhoneRules" ref="bindPhoneFormRef" label-width="80px">
          <el-form-item label="手机号码" prop="phone">
            <el-input
              v-model="bindPhoneForm.phone"
              placeholder="请输入手机号码"
            />
          </el-form-item>
        </el-form>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="showBindPhoneDialog = false">取消</el-button>
          <el-button type="primary" @click="handleBindPhone">
            确认绑定
          </el-button>
        </span>
      </template>
    </el-dialog>

        <!-- 我的订单 -->
        <div v-if="activeNav === 'orders'" class="content-section">
          <h3 class="section-title">我的订单</h3>
          <div v-if="user.orders.length === 0" class="empty-state">
            <el-empty description="暂无订单" />
            <el-button type="primary" @click="navigateTo('/user/orders')">
              <el-icon><View /></el-icon>
              查看全部订单
            </el-button>
          </div>
          <div v-else class="orders-list">
            <el-card
              v-for="order in user.orders"
              :key="order.id"
              class="order-card"
              :body-style="{ padding: '15px' }"
            >
              <div class="order-card-content">
                <div class="order-header">
                  <div class="order-info">
                    <span class="order-no">订单号: {{ order.orderNo }}</span>
                    <span class="order-time">下单时间: {{ formatTime(order.createTime) }}</span>
                  </div>
                  <el-tag :type="getStatusType(order.status)">{{ getStatusText(order.status) }}</el-tag>
                </div>
                <div class="order-service">
                  <div class="service-info">
                    <h4 class="service-title">{{ order.serviceName }}</h4>
                    <p class="service-price">¥{{ order.price }}</p>
                  </div>
                </div>
                <div v-if="order.status === 0" class="order-status-description">
                  <el-icon><InfoFilled /></el-icon>
                  <span>请尽快完成支付，超时订单将自动取消</span>
                  <span class="countdown" :class="{ 'countdown-warning': getOrderCountdown(order) < 600, 'countdown-danger': getOrderCountdown(order) < 300 }">
                    ({{ getCountdownText(order) }})
                  </span>
                </div>
                <div v-else-if="order.status === 2" class="order-status-description">
                  <el-icon><InfoFilled /></el-icon>
                  <span>商家正在处理您的订单</span>
                  <span class="countdown" :class="{ 'countdown-warning': getOrderCountdown(order) < 3600, 'countdown-danger': getOrderCountdown(order) < 1800 }">
                    ({{ getCountdownText(order) }})
                  </span>
                </div>
                <div v-else-if="order.status === 5 && order.applyCompleteTime" class="order-status-description">
                  <el-icon><InfoFilled /></el-icon>
                  <span>商家已申请完成服务，请您验收</span>
                  <span class="countdown">({{ getRemainingTime(order.applyCompleteTime) }})</span>
                </div>
                <div v-else-if="order.status === 6 && order.isEvaluated" class="order-status-description evaluated">
                  <el-icon><Star /></el-icon>
                  <span>您已评价，感谢您的反馈！</span>
                </div>
                <div class="order-actions">
                  <el-button type="primary" size="small" @click="viewOrderDetail(order.id)">
                    查看详情
                  </el-button>
                  <el-button v-if="order.status === 0" type="success" size="small" @click="navigateTo(`/user/payment/${order.id}`)">
                    去支付
                  </el-button>
                  <el-button v-else-if="order.status === 1 || order.status === 2 || order.status === 3 || order.status === 4 || order.status === 5" type="info" size="small" @click="handleContact(order.id)">
                    联系商家
                  </el-button>
                </div>
              </div>
            </el-card>
            <div class="view-all-orders">
              <el-button type="primary" @click="navigateTo('/user/orders')">
                <el-icon><View /></el-icon>
                查看全部订单
              </el-button>
            </div>
          </div>
        </div>

        <!-- 我的评价 -->
        <div v-if="activeNav === 'evaluations'" class="content-section">
          <h3 class="section-title">我的评价</h3>
          <el-tabs v-model="activeEvaluationTab" class="evaluation-tabs">
            <el-tab-pane label="订单评价" name="order"></el-tab-pane>
            <el-tab-pane label="技能交换评价" name="skill"></el-tab-pane>
          </el-tabs>
          
          <!-- 订单评价列表 -->
          <div v-if="activeEvaluationTab === 'order'" class="evaluations-list">
            <div v-loading="loadingEvaluations">
              <div v-if="orderEvaluations.length === 0" class="empty-state">
                <el-empty description="暂无订单评价" />
              </div>
              <div v-else>
                <el-card
                  v-for="evaluation in orderEvaluations"
                  :key="evaluation.id"
                  class="evaluation-card"
                  :body-style="{ padding: '20px' }"
                >
                  <div class="evaluation-content">
                    <div class="evaluation-header">
                      <div class="evaluation-service">
                        <h4 class="service-title">{{ evaluation.serviceTitle }}</h4>
                        <span class="evaluation-type">订单评价</span>
                      </div>
                      <div class="evaluation-rating">
                        <el-rate :model-value="evaluation.rating" disabled show-score />
                      </div>
                    </div>
                    <p class="evaluation-comment">{{ evaluation.comment }}</p>
                    <div v-if="evaluation.merchantReply" class="merchant-reply">
                      <div class="reply-header">
                        <span class="reply-label">商家回复</span>
                        <span class="reply-time">{{ evaluation.replyTime }}</span>
                      </div>
                      <p class="reply-content">{{ evaluation.merchantReply }}</p>
                    </div>
                    <div class="evaluation-footer">
                      <span class="evaluation-time">{{ evaluation.createTime }}</span>
                    </div>
                  </div>
                </el-card>
              </div>
            </div>
          </div>
          
          <!-- 技能交换评价列表 -->
          <div v-if="activeEvaluationTab === 'skill'" class="evaluations-list">
            <div v-loading="loadingEvaluations">
              <div v-if="skillEvaluations.length === 0" class="empty-state">
                <el-empty description="暂无技能交换评价" />
              </div>
              <div v-else>
                <el-card
                  v-for="evaluation in skillEvaluations"
                  :key="evaluation.id"
                  class="evaluation-card"
                  :body-style="{ padding: '20px' }"
                >
                  <div class="evaluation-content">
                    <div class="evaluation-header">
                      <div class="evaluation-service">
                        <h4 class="service-title">{{ evaluation.skillTitle }}</h4>
                        <span class="evaluation-type skill-type">技能交换评价</span>
                      </div>
                      <div class="evaluation-rating">
                        <el-rate :model-value="evaluation.rating" disabled show-score />
                      </div>
                    </div>
                    <div class="evaluatee-info">
                      <span>评价对象：{{ evaluation.evaluateeName }}</span>
                    </div>
                    <p class="evaluation-comment">{{ evaluation.comment }}</p>
                    <div class="evaluation-footer">
                      <span class="evaluation-time">{{ evaluation.createTime }}</span>
                    </div>
                  </div>
                </el-card>
              </div>
            </div>
          </div>
        </div>

        <!-- 我的收藏 -->
        <div v-if="activeNav === 'favorites'" class="content-section">
          <h3 class="section-title">我的收藏</h3>
          <div v-if="user.favorites.length === 0" class="empty-state">
            <el-empty description="暂无收藏" />
          </div>
          <div v-else class="favorites-list">
            <el-card
              v-for="favorite in user.favorites"
              :key="favorite.id"
              class="favorite-card"
              :body-style="{ padding: '15px' }"
            >
              <div class="favorite-card-content">
                <div class="favorite-image">
            <img :src="getImageUrl(favorite.serviceImage)" alt="服务图片" />
          </div>
                <div class="favorite-info">
                  <h4 class="favorite-title">{{ favorite.serviceTitle }}</h4>
                  <p class="favorite-price">¥{{ favorite.servicePrice }}</p>
                  <p class="favorite-time">收藏时间: {{ favorite.createTime }}</p>
                </div>
                <div class="favorite-actions">
                  <el-button type="primary" size="small" @click="viewServiceDetail(favorite.serviceId)">
                    查看详情
                  </el-button>
                  <el-button type="danger" size="small" @click="removeFavorite(favorite.id, favorite.serviceId)">
                    取消收藏
                  </el-button>
                </div>
              </div>
            </el-card>
          </div>
        </div>

        <!-- 我的投诉 -->
        <div v-if="activeNav === 'complaints'" class="content-section">
          <h3 class="section-title">我的投诉</h3>
          <div v-if="userComplaints.length === 0" class="empty-state">
            <el-empty description="暂无投诉记录" />
          </div>
          <div v-else class="complaints-list">
            <el-card
              v-for="complaint in userComplaints"
              :key="complaint.id"
              class="complaint-card"
              :body-style="{ padding: '15px' }"
            >
              <div class="complaint-content">
                <div class="complaint-header">
                  <div class="complaint-service">
                    <h4 class="service-title">{{ complaint.serviceTitle }}</h4>
                    <el-tag :type="getComplaintStatusType(complaint.status)" size="small">
                      {{ getComplaintStatusText(complaint.status) }}
                    </el-tag>
                  </div>
                  <span class="complaint-time">{{ complaint.createdAt }}</span>
                </div>
                <p class="complaint-reason">
                  <strong>投诉原因：</strong>{{ complaint.complaintReason }}
                </p>
                <p v-if="complaint.processingNotes" class="complaint-notes">
                  <strong>处理备注：</strong>{{ complaint.processingNotes }}
                </p>
                <div class="complaint-footer">
                  <span class="complaint-id">投诉编号：{{ complaint.id }}</span>
                  <span class="complaint-update-time">处理时间：{{ complaint.updatedAt || '待处理' }}</span>
                </div>
              </div>
            </el-card>
          </div>
        </div>

        <!-- 个人资料 -->
        <div v-if="activeNav === 'profile'" class="content-section">
          <h3 class="section-title">个人资料</h3>
          <div class="profile-form">
            <el-form :model="user" label-width="100px">
              <el-form-item label="用户名">
                <el-input v-model="user.username" disabled />
              </el-form-item>
              <el-form-item label="邮箱">
                <el-input v-model="user.email" disabled />
              </el-form-item>
              <el-form-item label="手机号">
                <el-input v-model="user.phone" disabled />
              </el-form-item>

              <el-form-item label="地址">
                <el-input v-model="user.address" disabled />
              </el-form-item>
              <el-form-item label="个人简介">
                <el-input
                  v-model="user.bio"
                  type="textarea"
                  :rows="4"
                  disabled
                />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="editProfile">
                  <el-icon><Edit /></el-icon>
                  编辑资料
                </el-button>
              </el-form-item>
            </el-form>
          </div>
        </div>

        <!-- 我的徽章 -->
        <div v-if="activeNav === 'badges'" class="content-section">
          <h3 class="section-title">我的徽章</h3>
          <div v-if="badges.length === 0" class="empty-state">
            <el-empty description="暂无徽章" />
          </div>
          <div v-else class="badges-wall">
            <div 
              v-for="badge in badges" 
              :key="badge.id" 
              class="badge-item"
              :class="{ 'badge-obtained': badge.obtained }"
            >
              <div class="badge-icon">
                <img :src="getImageUrl(badge.obtained ? badge.iconActive : badge.iconInactive)" :alt="badge.name" />
              </div>
              <div class="badge-info">
            <h4 class="badge-name">{{ badge.name }}</h4>
            <p class="badge-status">
            <el-tag :type="badge.obtained ? 'success' : 'info'" size="small">
              {{ badge.obtained ? '已获得' : '未获得' }}
            </el-tag>
            </p>
                <p v-if="badge.obtained && badge.obtainTime" class="badge-time">
                  获得时间：{{ new Date(badge.obtainTime).toLocaleDateString() }}
                </p>
              </div>
            </div>
          </div>
        </div>

        <!-- 账户设置 -->
        <div v-if="activeNav === 'settings'" class="content-section">
          <h3 class="section-title">账户设置</h3>
          <div class="settings-list">
            <el-card class="setting-card">
              <template #header>
                <div class="setting-header">
                  <span>安全设置</span>
                </div>
              </template>
              <div class="setting-items">
                <div class="setting-item">
                  <span>修改密码</span>
                  <el-button type="primary" size="small" @click="changePassword">
                    修改
                  </el-button>
                </div>
                <div class="setting-item">
                  <span>绑定邮箱</span>
                  <el-button type="primary" size="small" @click="bindEmail">
                    绑定
                  </el-button>
                </div>
                <div class="setting-item">
                  <span>绑定手机</span>
                  <el-button type="primary" size="small" @click="bindPhone">
                    绑定
                  </el-button>
                </div>
              </div>
            </el-card>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, watch, computed, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { Camera, Edit, Plus, View, Star, User, Message, ShoppingCart, Setting, Medal, InfoFilled, Warning, Tickets, Shop } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { userApi } from '../../api/user'
import { serviceApi } from '../../api/service'
import { skillExchangeApi } from '../../api/skillexchange'
import { orderApi } from '../../api/order'
import { collectionApi } from '../../api/collection'
import { evaluationApi } from '../../api/evaluation'
import { complaintApi } from '../../api/complaint'
import { badgeApi } from '../../api/badge'
import { useUserStore } from '../../stores/user'
import request from '../../api/request'
import { promptLogin } from '../../utils/loginPrompt'
import { getImageUrl } from '../../utils/url'

const router = useRouter()
const userStore = useUserStore()
const isGuest = computed(() => !userStore.isLoggedIn || !userStore.userId)

// 类型定义
interface SkillExchange {
  id: string
  title: string
  description: string
  status: number
}

interface SkillApplication {
  id: string
  skillExchangeId: string
  skillExchangeTitle: string
  applicantId: string
  applicantName: string
  status: number
  skillExchangeStatus?: number
  createTime: string
  applyDescription?: string
}

interface Badge {
  id: number
  name: string
  description: string
  iconActive: string
  iconInactive: string
  obtained: boolean
  obtainTime?: string
}

interface Order {
  id: number
  orderNo: string
  serviceId: number
  serviceName: string
  price: number
  status: number
  isEvaluated?: boolean
  createTime: string
  applyCompleteTime?: string
}

interface Favorite {
  id: string
  serviceId: string
  serviceTitle: string
  servicePrice: number
  serviceImage: string
  createTime: string
}

interface OrderEvaluation {
  id: string
  type: string
  orderId: string
  serviceId: string
  serviceTitle: string
  rating: number
  comment: string
  merchantReply?: string
  replyTime?: string
  createTime: string
}

interface SkillEvaluation {
  id: string
  type: string
  skillExchangeId: string
  evaluatorId: string
  evaluateeId: string
  skillTitle: string
  evaluateeName: string
  rating: number
  comment: string
  createTime: string
}

interface User {
  id: number
  username: string
  nickname: string
  avatar: string
  level: string
  joinDate: string
  score: number
  bio: string
  email: string
  phone: string
  address: string
  skillCount: number
  completedOrders: number
  evaluationCount: number
  followers: number
  following: number
  likes: number
  badges: Badge[]
  skills: string[]

  skillExchanges: SkillExchange[]
  orders: Order[]
  favorites: Favorite[]
}

// 激活的导航项
const activeNav = ref('skills')

// 评价相关
const activeEvaluationTab = ref('order')
const orderEvaluations = ref<OrderEvaluation[]>([])
const skillEvaluations = ref<SkillEvaluation[]>([])
const loadingEvaluations = ref(false)

// 投诉相关
const userComplaints = ref<any[]>([])
// 徽章数据（单独存储，不被 loadUserData 重置）
const badges = ref<Badge[]>([])
// 用户数据
const user = ref<User>({
  id: 0,
  username: '未知用户',
  nickname: '未知用户',
  avatar: '/images/placeholder.svg',
  level: 'Lv.1',
  joinDate: '',
  score: 0,
  bio: '',
  email: '',
  phone: '',
  address: '',
  skillCount: 0,
  completedOrders: 0,
  evaluationCount: 0,
  followers: 0,
  following: 0,
  likes: 0,
  badges: [],
  skills: [],
  skillExchanges: [],
  orders: [],
  favorites: []
})

// 技能交换申请
const skillApplications = ref<SkillApplication[]>([])

// 我的技能交换申请（作为申请者）
const myApplications = ref<SkillApplication[]>([])

// 按技能交换分组的申请
const groupedSkillApplications = computed(() => {
  return skillApplications.value.reduce((groups, application) => {
    const skillExchangeTitle = application.skillExchangeTitle
    if (!groups[skillExchangeTitle]) {
      groups[skillExchangeTitle] = []
    }
    groups[skillExchangeTitle].push(application)
    return groups
  }, {} as Record<string, SkillApplication[]>)
})

const ensureLoggedIn = () => {
  if (!isGuest.value) {
    return true
  }

  promptLogin()
  return false
}

// 申请人详情对话框
const showUserDialog = ref(false)
const currentUser = ref<any>(null)
const loadingUser = ref(false)

// 编辑个人资料对话框
const showEditDialog = ref(false)
const editForm = ref<any>({
  username: '',
  nickname: '',
  avatar: '',
  bio: '',
  city: '',
  email: '',
  phone: ''
})
const loadingEdit = ref(false)
const avatarUrl = ref('')

// 修改密码对话框
const showChangePasswordDialog = ref(false)
const changePasswordFormRef = ref()
const loadingChangePassword = ref(false)
const changePasswordForm = ref<any>({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

// 确认密码验证函数
const validateConfirmPassword = (_rule: any, value: any, callback: any) => {
  if (value === '') {
    callback(new Error('请再次输入新密码'))
  } else if (value !== changePasswordForm.value.newPassword) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

// 修改密码表单验证规则
const changePasswordRules = {
  oldPassword: [
    { required: true, message: '请输入旧密码', trigger: 'blur' }
  ],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, validator: validateConfirmPassword, trigger: 'blur' }
  ]
}

// 绑定邮箱对话框
const showBindEmailDialog = ref(false)
const bindEmailFormRef = ref()
const loadingBindEmail = ref(false)
const bindEmailForm = ref<any>({
  email: ''
})

// 邮箱格式验证
const validateEmail = (_rule: any, value: any, callback: any) => {
  const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/
  if (!value) {
    callback(new Error('请输入邮箱地址'))
  } else if (!emailRegex.test(value)) {
    callback(new Error('请输入正确的邮箱格式'))
  } else {
    callback()
  }
}

const bindEmailRules = {
  email: [
    { required: true, validator: validateEmail, trigger: 'blur' }
  ]
}

// 绑定手机对话框
const showBindPhoneDialog = ref(false)
const bindPhoneFormRef = ref()
const loadingBindPhone = ref(false)
const bindPhoneForm = ref<any>({
  phone: ''
})

// 手机号格式验证
const validatePhone = (_rule: any, value: any, callback: any) => {
  const phoneRegex = /^1[3-9]\d{9}$/
  if (!value) {
    callback(new Error('请输入手机号码'))
  } else if (!phoneRegex.test(value)) {
    callback(new Error('请输入正确的手机号码格式'))
  } else {
    callback()
  }
}

const bindPhoneRules = {
  phone: [
    { required: true, validator: validatePhone, trigger: 'blur' }
  ]
}

// 倒计时相关
let countdownTimer: number | null = null

// 计算待验收剩余时间
const getRemainingTime = (applyCompleteTime: string) => {
  if (!applyCompleteTime) return ''
  
  const applyTime = new Date(applyCompleteTime)
  const now = new Date()
  const threeDays = 3 * 24 * 60 * 60 * 1000 // 3天的毫秒数
  const deadline = new Date(applyTime.getTime() + threeDays)
  const diff = deadline.getTime() - now.getTime()
  
  if (diff <= 0) {
    return '即将自动完成'
  }
  
  const days = Math.floor(diff / (24 * 60 * 60 * 1000))
  const hours = Math.floor((diff % (24 * 60 * 60 * 1000)) / (60 * 60 * 1000))
  const minutes = Math.floor((diff % (60 * 60 * 1000)) / (60 * 1000))
  
  if (days > 0) {
    return `剩余 ${days} 天 ${hours} 小时`
  } else if (hours > 0) {
    return `剩余 ${hours} 小时 ${minutes} 分钟`
  } else {
    return `剩余 ${minutes} 分钟`
  }
}

// 计算订单倒计时（秒）
const getOrderCountdown = (order: any): number => {
  if (order.status === 0) {
    // 待支付订单：30分钟倒计时
    if (order.createTime) {
      const createTime = new Date(order.createTime).getTime()
      const now = Date.now()
      const elapsed = Math.floor((now - createTime) / 1000)
      const totalSeconds = 30 * 60 - elapsed
      return totalSeconds > 0 ? totalSeconds : 0
    }
  } else if (order.status === 2) {
    // 待接单订单：24小时倒计时
    if (order.paymentTime || order.payTime) {
      const payTime = new Date(order.paymentTime || order.payTime).getTime()
      const now = Date.now()
      const elapsed = Math.floor((now - payTime) / 1000)
      const totalSeconds = 24 * 60 * 60 - elapsed
      return totalSeconds > 0 ? totalSeconds : 0
    }
  }
  return 0
}

// 获取倒计时文本
const getCountdownText = (order: any): string => {
  const remaining = getOrderCountdown(order)
  if (remaining <= 0) {
    return '已超时'
  }
  const hours = Math.floor(remaining / 3600)
  const minutes = Math.floor((remaining % 3600) / 60)
  const seconds = remaining % 60
  return `${hours.toString().padStart(2, '0')}:${minutes.toString().padStart(2, '0')}:${seconds.toString().padStart(2, '0')}`
}

// 实时更新倒计时
const updateCountdowns = () => {
  // 强制更新计算属性
  user.value.orders = [...user.value.orders]
}

// 加载评价数据
const loadEvaluations = async () => {
  try {
    loadingEvaluations.value = true
    const userId = userStore.userId
    if (!userId) {
      return
    }
    
    const response = await evaluationApi.getUserEvaluations(String(userId)) as any
    const data = response.data.data || response.data
    
    if (data) {
      orderEvaluations.value = data.orderEvaluations || []
      skillEvaluations.value = data.skillEvaluations || []
    }
  } catch (err) {
  } finally {
    loadingEvaluations.value = false
  }
}

// 加载投诉数据
const loadUserComplaints = async () => {
  try {
    const userId = userStore.userId
    if (!userId) {
      return
    }

    const response = await complaintApi.getUserComplaints(userId) as any
    const complaintList = response.data?.data || response.data || []

    // 转换状态
    userComplaints.value = complaintList.map((complaint: any) => {
      let statusText = 'pending'
      switch (complaint.status) {
        case 0: statusText = 'pending'; break
        case 1: statusText = 'processing'; break
        case 2: statusText = 'rejected'; break
        case 3: statusText = 'resolved'; break
        default: statusText = 'pending'
      }
      return {
        id: complaint.id,
        serviceTitle: '服务投诉',
        complaintReason: complaint.content || '暂无投诉原因',
        status: statusText,
        processingNotes: complaint.processingNotes || '',
        createdAt: complaint.createTime || '',
        updatedAt: complaint.updateTime || ''
      }
    })
  } catch (err) {
  }
}

// 加载用户数据
const loadUserData = async () => {
  try {
    // 从Pinia store获取用户ID
    const userId = userStore.userId
    if (!userId) {
      // 尝试从localStorage恢复状态
      userStore.restoreState()
      
      // 再次检查用户ID
      if (!userStore.userId) {
        return
      }
    }
    
    // 获取用户信息
    const userResponse = await userApi.getUserById(userStore.userId) as any
    const userData = userResponse.data.data || userResponse.data
    
    if (userData) {
      // 转换用户数据
      user.value = {
        id: userData.id,
        username: userData.username || '未知用户',
        nickname: userData.nickname || userData.username || '未知用户',
        avatar: userData.avatar || '/images/placeholder.svg',
        level: `Lv.${Math.floor(userData.creditScore / 100) + 1}`,
        joinDate: userData.createTime || '',
        score: userData.creditScore || 0,
        bio: userData.bio || '',
        email: userData.email || '',
        phone: userData.phone || '',
        address: userData.city || '',

        skillCount: 0,
        completedOrders: 0,
        evaluationCount: 0,
        followers: 0,
        following: 0,
        likes: 0,
        badges: [],
        skills: [],
        skillExchanges: [],
        orders: [],
        favorites: []
      }
      
      // 获取用户的徽章墙
      try {
        const badgeResponse = await badgeApi.getUserBadgeWall(userStore.userId) as any
        const badgeData = badgeResponse.data.data || badgeResponse.data
        if (badgeData && Array.isArray(badgeData)) {
          badges.value = badgeData.map((badge: any) => ({
            id: badge.id,
            name: badge.name,
            description: badge.description,
            iconActive: badge.iconActive,
            iconInactive: badge.iconInactive,
            obtained: badge.obtained,
            obtainTime: badge.obtainTime
          }))
        }
      } catch (err) {
        console.error('加载徽章出错:', err)
      }
      
      // 获取用户的技能交换列表（作为发布者）
      try {
        const skillExchangesResponse = await skillExchangeApi.getSkillExchangesByUserId(userStore.userId) as any
        const skillExchanges = skillExchangesResponse.data.data || skillExchangesResponse.data
        if (skillExchanges && Array.isArray(skillExchanges)) {
          // 过滤出状态为4（已评价）的技能交换，这些是成功完成的
          const completedExchanges = skillExchanges.filter((exchange: any) => exchange.status === 4)
          user.value.skillExchanges = completedExchanges.map((skillExchange: any) => ({
            id: String(skillExchange.id),
            title: skillExchange.title || '未知技能交换',
            description: skillExchange.description || '',
            status: skillExchange.status || 1
          }))
          user.value.skillCount = skillExchanges.length
        }
      } catch (err) {
      }
      
      // 获取用户作为申请者的技能交换申请
      try {
        const myApplicationsResponse = await skillExchangeApi.getMyApplications(userStore.userId) as any
        const myApplications = myApplicationsResponse.data.data || myApplicationsResponse.data
        if (myApplications && Array.isArray(myApplications)) {
          // 过滤出已接受的申请
          const acceptedApplications = myApplications.filter((app: any) => app.status === 1)
          
          // 对每个已接受的申请，获取对应的技能交换详情
          for (const app of acceptedApplications) {
            try {
              const skillExchangeResponse = await skillExchangeApi.getSkillExchangeDetail(app.skillExchangeId) as any
              const skillExchange = skillExchangeResponse.data.data || skillExchangeResponse.data
              if (skillExchange && skillExchange.status === 4) {
                // 检查是否已经存在相同ID的技能交换，避免重复添加
                const existingExchange = user.value.skillExchanges.find(exchange => exchange.id === String(skillExchange.id))
                if (!existingExchange) {
                  // 如果技能交换已评价（成功完成）且不存在重复，添加到skillExchanges中
                  user.value.skillExchanges.push({
                    id: String(skillExchange.id),
                    title: skillExchange.title || '未知技能交换',
                    description: skillExchange.description || '',
                    status: skillExchange.status || 1
                  })
                }
              }
            } catch (err) {
            }
          }
        }
      } catch (err) {
      }
      
      // 获取用户的订单列表
      try {
        const ordersResponse = await orderApi.getOrders({ userId: userStore.userId }) as any
        const responseData = ordersResponse.data.data || ordersResponse.data
        // 处理分页数据结构 { total, records } 或直接数组
        const orders = responseData.records || responseData
        if (orders && Array.isArray(orders)) {
          // 只显示最新的5个订单
          const recentOrders = orders.slice(0, 5)
          user.value.orders = recentOrders.map((order: any) => ({
            id: order.id || 0,
            orderNo: order.orderNo || '',
            serviceId: order.serviceId || order.service?.id || 0,
            serviceName: order.serviceName || order.service?.title || order.serviceTitle || '未知服务',
            price: order.price || order.amount || 0,
            status: order.status || 0,
            isEvaluated: order.isEvaluated || false,
            createTime: order.createTime || order.createdAt || '',
            applyCompleteTime: order.applyCompleteTime || ''
          }))
          user.value.completedOrders = orders.filter((order: any) => order.status === 6).length
        }
      } catch (err) {
        console.error('加载订单失败:', err)
      }
      
      // 获取用户的收藏列表
      try {
        const collectionsResponse = await collectionApi.getUserCollections(userStore.userId) as any
        const collections = collectionsResponse.data.data || collectionsResponse.data
        if (collections && Array.isArray(collections)) {
          // 为每个收藏获取服务详情
          const favoritesPromises = collections.map(async (collection: any) => {
            try {
              const serviceResponse = await serviceApi.getServiceDetail(collection.serviceId) as any
              const serviceData = serviceResponse.data.data || serviceResponse.data
              return {
                id: String(collection.id),
                serviceId: String(collection.serviceId),
                serviceTitle: serviceData?.title || '未知服务',
                servicePrice: serviceData?.price || 0,
                serviceImage: serviceData?.coverImage || '/images/placeholder.svg',
                createTime: collection.createTime
              }
            } catch (err) {
              return null
            }
          })
          
          const favoritesResults = await Promise.all(favoritesPromises)
          user.value.favorites = favoritesResults.filter((item: any): item is Favorite => item !== null)
        }
      } catch (err) {
      }
      
      // 获取用户的技能交换申请（作为发布者收到的申请）
      try {
        // 首先获取用户发布的所有技能交换
        const skillExchangesResponse = await skillExchangeApi.getSkillExchangesByUserId(userStore.userId) as any
        const skillExchanges = skillExchangesResponse.data.data || skillExchangesResponse.data
        
        if (skillExchanges && Array.isArray(skillExchanges)) {
          // 为每个技能交换获取申请列表
          const applicationsPromises = skillExchanges.map(async (skillExchange: any) => {
            const applicationsResponse = await skillExchangeApi.getSkillExchangeApplications(skillExchange.id) as any
            const applications = applicationsResponse.data.data || applicationsResponse.data
            
            if (applications && Array.isArray(applications)) {
              // 为每个申请获取申请人信息
              return Promise.all(applications.map(async (application: any) => {

                const userResponse = await userApi.getUserById(application.applicantId) as any
                const userData = userResponse.data.data || userResponse.data
                
                // 确保ID是字符串类型，避免精度丢失
                const idStr = String(application.id)
                
                return {
                  id: idStr,
                  skillExchangeId: String(application.skillExchangeId),
                  skillExchangeTitle: skillExchange.title,
                  applicantId: String(application.applicantId),
                  applicantName: userData?.username || '未知用户',
                  status: application.status,
                  skillExchangeStatus: skillExchange.status || 1,
                  createTime: application.createTime,
                  applyDescription: application.applyDescription || ''
                }
              }))
            }
            return []
          })
          
          // 等待所有申请获取完成
          const applicationsResults = await Promise.all(applicationsPromises)
          // 扁平化为一维数组
          skillApplications.value = applicationsResults.flat()
        }
      } catch (err) {
      }
      
      // 获取用户徽章
      try {
        const badgeResponse = await request.get(`/api/badge/user/${userStore.userId}`) as any
        const badges = badgeResponse.data.data || badgeResponse.data
        if (badges && Array.isArray(badges)) {
          user.value.badges = badges
        }
      } catch (err) {
      }
      
      // 获取用户作为申请者提交的技能交换申请
      try {
        const myApplicationsResponse = await skillExchangeApi.getMyApplications(userStore.userId) as any
        const applications = myApplicationsResponse.data.data || myApplicationsResponse.data
        
        if (applications && Array.isArray(applications)) {
          // 为每个申请获取技能交换信息
          const myApplicationsPromises = applications.map(async (application: any) => {
            // 确保ID是字符串类型，避免精度丢失
            const idStr = String(application.id)
            
            // 获取技能交换信息
            const skillExchangeResponse = await skillExchangeApi.getSkillExchangeDetail(application.skillExchangeId) as any
            const skillExchange = skillExchangeResponse.data.data || skillExchangeResponse.data
            
            return {
              id: idStr,
              skillExchangeId: String(application.skillExchangeId),
              skillExchangeTitle: skillExchange?.title || '未知技能',
              applicantId: String(application.applicantId),
              applicantName: user.value.username || '我',
              status: application.status,
              skillExchangeStatus: skillExchange?.status || 1,
              createTime: application.createTime,
              applyDescription: application.applyDescription || ''
            }
          })
          
          // 等待所有申请获取完成
          myApplications.value = await Promise.all(myApplicationsPromises)
        }
      } catch (err) {
      }
      
      // 加载评价数据
      await loadEvaluations()
    }
  } catch (err) {
    ElMessage.error('加载用户数据失败，请稍后重试')
  }
}

// 监听导航变化，切换到评价时加载数据
watch(
  () => activeNav.value,
  (newValue) => {
    if (newValue === 'evaluations') {
      loadEvaluations()
    }
    if (newValue === 'complaints') {
      loadUserComplaints()
    }
  }
)

// 编辑个人资料
const editProfile = () => {
  if (!ensureLoggedIn()) return

  // 初始化表单数据
  editForm.value = {
    username: user.value.username || '',
    nickname: user.value.nickname || '',
    avatar: user.value.avatar || '',
    bio: user.value.bio || '',
    city: user.value.address || '',
    email: user.value.email || '',
    phone: user.value.phone || ''
  }
  avatarUrl.value = user.value.avatar || ''
  showEditDialog.value = true
}



// 编辑技能交换
const editSkillExchange = (_id: string) => {
  if (!ensureLoggedIn()) return

  // 这里可以实现编辑技能交换的逻辑
  ElMessage.success('编辑技能交换功能开发中')
}

// 删除技能交换
const deleteSkillExchange = (_id: string) => {
  if (!ensureLoggedIn()) return

  // 这里可以实现删除技能交换的逻辑
  ElMessage.success('技能交换已删除')
}

// 查看技能交换详情
const viewSkillExchangeDetail = (id: string) => {
  router.push(`/user/skill-detail/${id}`)
}



// 评价技能交换
const evaluateSkillExchange = (id: string) => {
  if (!ensureLoggedIn()) return

  router.push(`/user/skill-detail/${id}`)
}

// 获取技能交换状态类型
const getSkillStatusType = (status: number): string => {
  switch (status) {
    case 1:
      return 'primary'
    case 2:
      return 'success'
    case 3:
      return 'warning'
    case 4:
      return 'danger'
    default:
      return 'primary'
  }
}

// 获取技能交换状态文本
const getSkillStatusText = (status: number): string => {
  switch (status) {
    case 1:
      return '已发布'
    case 2:
      return '进行中'
    case 3:
      return '已完成'
    case 4:
      return '已评价'
    default:
      return '未知状态'
  }
}

// 获取投诉状态类型
const getComplaintStatusType = (status: string): string => {
  switch (status) {
    case 'pending':
      return 'warning'
    case 'processing':
      return 'primary'
    case 'resolved':
      return 'success'
    case 'rejected':
      return 'danger'
    default:
      return 'info'
  }
}

// 获取投诉状态文本
const getComplaintStatusText = (status: string): string => {
  switch (status) {
    case 'pending':
      return '待处理'
    case 'processing':
      return '处理中'
    case 'resolved':
      return '已解决'
    case 'rejected':
      return '已驳回'
    default:
      return '未知'
  }
}

// 查看服务详情
const viewServiceDetail = (id: string) => {
  router.push(`/user/service-detail/${id}`)
}

// 取消收藏
const removeFavorite = async (favoriteId: string, serviceId: string) => {
  try {
    if (!ensureLoggedIn()) return

    const response = await collectionApi.removeCollection(userStore.userId as string | number, serviceId)
    if (response.data.code === 200) {
      // 从收藏列表中移除
      user.value.favorites = user.value.favorites.filter(favorite => favorite.id !== favoriteId)
      ElMessage.success('取消收藏成功')
    } else {
      ElMessage.error('取消收藏失败')
    }
  } catch (err) {
    ElMessage.error('取消收藏失败')
  }
}

// 导航到指定路由
const navigateTo = (path: string) => {
  router.push(path)
}

// 修改密码
const changePassword = () => {
  if (!ensureLoggedIn()) return

  // 重置表单
  changePasswordForm.value = {
    oldPassword: '',
    newPassword: '',
    confirmPassword: ''
  }
  // 重置表单验证状态
  if (changePasswordFormRef.value) {
    changePasswordFormRef.value.resetFields()
  }
  showChangePasswordDialog.value = true
}

// 处理修改密码
const handleChangePassword = async () => {
  try {
    // 验证表单
    if (!changePasswordFormRef.value) return
    await changePasswordFormRef.value.validate()
    
    loadingChangePassword.value = true
    
    // 调用修改密码API
    const response = await userApi.changePassword(
      changePasswordForm.value.oldPassword,
      changePasswordForm.value.newPassword
    ) as any
    
    const result = response.data?.data || response.data
    
    if (result === true) {
      ElMessage.success('密码修改成功，请重新登录')
      showChangePasswordDialog.value = false
      
      // 清除用户登录状态
      userStore.logout()
      
      // 跳转到登录页
      router.push('/login')
    } else {
      ElMessage.error('旧密码错误，请重新输入')
    }
  } catch (error) {
    if (error !== false) { // 不是表单验证失败
      ElMessage.error('修改密码失败，请稍后重试')
    }
  } finally {
    loadingChangePassword.value = false
  }
}

// 绑定邮箱
const bindEmail = () => {
  if (!ensureLoggedIn()) return

  // 重置表单
  bindEmailForm.value = {
    email: user.value.email || ''
  }
  // 重置表单验证状态
  if (bindEmailFormRef.value) {
    bindEmailFormRef.value.resetFields()
  }
  showBindEmailDialog.value = true
}

// 处理绑定邮箱
const handleBindEmail = async () => {
  try {
    // 验证表单
    if (!bindEmailFormRef.value) return
    await bindEmailFormRef.value.validate()
    
    loadingBindEmail.value = true
    
    // 调用更新用户信息API
    const response = await userApi.updateUserProfile({
      id: user.value.id,
      email: bindEmailForm.value.email
    }) as any
    
    if (response.data?.code === 200 || response.code === 200 || response.data) {
      ElMessage.success('邮箱绑定成功')
      showBindEmailDialog.value = false
      // 重新加载用户数据
      await loadUserData()
    } else {
      ElMessage.error('邮箱绑定失败')
    }
  } catch (error: any) {
    if (error !== false) { // 不是表单验证失败
      ElMessage.error(error?.message || '绑定邮箱失败，请稍后重试')
    }
  } finally {
    loadingBindEmail.value = false
  }
}

// 绑定手机
const bindPhone = () => {
  if (!ensureLoggedIn()) return

  // 重置表单
  bindPhoneForm.value = {
    phone: user.value.phone || ''
  }
  // 重置表单验证状态
  if (bindPhoneFormRef.value) {
    bindPhoneFormRef.value.resetFields()
  }
  showBindPhoneDialog.value = true
}

// 处理绑定手机
const handleBindPhone = async () => {
  try {
    // 验证表单
    if (!bindPhoneFormRef.value) return
    await bindPhoneFormRef.value.validate()
    
    loadingBindPhone.value = true
    
    // 调用更新用户信息API
    const response = await userApi.updateUserProfile({
      id: user.value.id,
      phone: bindPhoneForm.value.phone
    }) as any
    
    if (response.data?.code === 200 || response.code === 200 || response.data) {
      ElMessage.success('手机绑定成功')
      showBindPhoneDialog.value = false
      // 重新加载用户数据
      await loadUserData()
    } else {
      ElMessage.error('手机绑定失败')
    }
  } catch (error: any) {
    if (error !== false) { // 不是表单验证失败
      ElMessage.error(error?.message || '绑定手机失败，请稍后重试')
    }
  } finally {
    loadingBindPhone.value = false
  }
}

// 接受技能交换申请
const acceptApplication = async (applicationId: string) => {
  try {
    if (!ensureLoggedIn()) return

    const response = await skillExchangeApi.acceptApplication(applicationId)
    
    // 检查后端返回的结果
    const result = response.data?.data || response.data
    
    if (result === true) {
      ElMessage.success('申请已接受')
      // 重新加载技能交换申请列表
      loadUserData()
    } else {
      ElMessage.error('接受申请失败，申请可能不存在')
    }
  } catch (err) {
    ElMessage.error('接受申请失败，请稍后重试')
  }
}

// 拒绝技能交换申请
const rejectApplication = async (applicationId: string) => {
  try {
    if (!ensureLoggedIn()) return

    await skillExchangeApi.rejectApplication(applicationId)
    ElMessage.success('申请已拒绝')
    // 重新加载技能交换申请列表
    loadUserData()
  } catch (err) {
    ElMessage.error('拒绝申请失败，请稍后重试')
  }
}

// 查看申请人详情
const viewUserProfile = async (userId: string) => {
  try {
    if (!ensureLoggedIn()) return

    loadingUser.value = true
    const userResponse = await userApi.getUserById(userId) as any
    const userData = userResponse.data.data || userResponse.data
    
    if (userData) {
      currentUser.value = {
        id: userData.id,
        username: userData.username || '未知用户',
        email: userData.email || '未知邮箱',
        phone: userData.phone || '未知电话',
        city: userData.city || '未知城市',
        bio: userData.bio || '暂无简介',
        creditScore: userData.creditScore || 0,
        rating: userData.rating || 0,
        avatar: userData.avatar
      }
      showUserDialog.value = true
    } else {
      ElMessage.error('获取用户信息失败')
    }
  } catch (err) {
    ElMessage.error('获取用户信息失败，请稍后重试')
  } finally {
    loadingUser.value = false
  }
}

// 联系申请人
const contactApplicant = (userId: string) => {
  if (!ensureLoggedIn()) return

  // 跳转到聊天页面
  router.push(`/user/chat?userId=${userId}`)
}

// 联系技能发布者
const contactSkillOwner = async (skillExchangeId: string) => {
  try {
    if (!ensureLoggedIn()) return

    // 获取技能交换详情，获取发布者ID
    const response = await skillExchangeApi.getSkillExchangeDetail(skillExchangeId) as any
    const skillExchange = response.data.data || response.data
    
    if (skillExchange && skillExchange.userId) {
      // 跳转到聊天页面
      router.push(`/user/chat?userId=${skillExchange.userId}`)
    } else {
      ElMessage.error('无法获取技能发布者信息')
    }
  } catch (err) {
    ElMessage.error('获取技能详情失败')
  }
}

// 保存个人资料
const saveProfile = async () => {
  try {
    if (!ensureLoggedIn()) return

    loadingEdit.value = true
    
    // 调用后端API更新个人资料
    const response = await userApi.updateUserProfile({
      id: user.value.id,
      username: editForm.value.username,
      nickname: editForm.value.nickname,
      avatar: editForm.value.avatar,
      bio: editForm.value.bio,
      city: editForm.value.city,
      email: editForm.value.email,
      phone: editForm.value.phone
    }) as any
    
    if (response.data.code === 200 || response.code === 200) {
      window.dispatchEvent(new CustomEvent('user-profile-updated', {
        detail: { avatar: editForm.value.avatar }
      }))
      // 更新成功，刷新用户数据
      ElMessage.success('个人资料更新成功')
      await loadUserData()
      showEditDialog.value = false
    } else {
      ElMessage.error('个人资料更新失败')
    }
  } catch (err) {
    ElMessage.error('个人资料更新失败，请稍后重试')
  } finally {
    loadingEdit.value = false
  }
}

// 头像上传处理
const handleAvatarUpload = async (options: any) => {
  if (!ensureLoggedIn()) {
    options.onError(new Error('请先登录'))
    return
  }

  const { file } = options
  const formData = new FormData()
  formData.append('file', file)
  
  try {
    const response = await request.post('/api/files/upload', formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })
    
    const newAvatarUrl = response.data?.data || response.data
    if (newAvatarUrl) {
      avatarUrl.value = newAvatarUrl
      editForm.value.avatar = newAvatarUrl
      options.onSuccess(response)
    } else {
      ElMessage.error('头像上传失败，请重试')
      options.onError(new Error('头像上传失败'))
    }
  } catch (error) {
    ElMessage.error('头像上传失败，请重试')
    options.onError(error)
  }
}

// 头像上传前验证
const beforeAvatarUpload = (file: any) => {
  const isJPG = file.type === 'image/jpeg'
  const isPNG = file.type === 'image/png'
  const isLt2M = file.size / 1024 / 1024 < 2

  if (!isJPG && !isPNG) {
    ElMessage.error('只能上传JPG/PNG图片!')
  }
  if (!isLt2M) {
    ElMessage.error('图片大小不能超过2MB!')
  }
  return (isJPG || isPNG) && isLt2M
}

// 获取技能交换申请状态类型
const getApplicationStatusType = (status: number): string => {
  const types: Record<number, string> = {
    0: 'warning',  // 待处理
    1: 'success', // 已接受
    2: 'danger'   // 已拒绝
  }
  return types[status] || 'info'
}

// 获取技能交换申请状态文本
const getApplicationStatusText = (status: number): string => {
  const texts: Record<number, string> = {
    0: '待处理',
    1: '已接受',
    2: '已拒绝'
  }
  return texts[status] || '未知状态'
}

// 格式化时间
const formatTime = (time: string) => {
  if (!time) return ''
  return time.replace('T', ' ')
}

// 获取订单状态类型
const getStatusType = (status: number): string => {
  const types: Record<number, string> = {
    0: 'danger',  // 待支付
    1: 'success', // 已支付
    2: 'warning', // 待接单
    3: 'warning', // 待服务
    4: 'success', // 服务中
    5: 'warning', // 待验收
    6: 'success', // 已完成
    7: 'danger',  // 售后中
    8: 'danger',  // 已退款
    9: 'danger'   // 已取消
  }
  return types[status] || 'info'
}

// 获取订单状态文本
const getStatusText = (status: number): string => {
  const texts: Record<number, string> = {
    0: '待支付',
    1: '已支付',
    2: '待接单',
    3: '待服务',
    4: '服务中',
    5: '待验收',
    6: '已完成',
    7: '售后中',
    8: '已退款',
    9: '已取消'
  }
  return texts[status] || '未知状态'
}

// 查看订单详情
const viewOrderDetail = (id: number) => {
  if (!ensureLoggedIn()) return

  router.push(`/user/order/${id}`)
}

// 联系商家
const handleContact = (orderId: number) => {
  if (!ensureLoggedIn()) return

  router.push(`/user/chat?orderId=${orderId}`)
}

// 根据导航项获取标题


// 初始加载
onMounted(() => {
  // 从localStorage恢复用户状态
  userStore.restoreState()
  if (!isGuest.value) {
    loadUserData()
  }
  
  // 启动倒计时定时器
  countdownTimer = window.setInterval(() => {
    if (activeNav.value === 'orders') {
      // 强制更新视图以刷新倒计时
      updateCountdowns()
    }
  }, 1000) // 每1秒更新一次
})

// 清理定时器
onUnmounted(() => {
  if (countdownTimer) {
    clearInterval(countdownTimer)
    countdownTimer = null
  }
})

// 监听用户状态变化
watch(
  () => userStore.isLoggedIn,
  (newValue) => {
    if (newValue) {
      // 用户登录后，重新加载用户数据
      loadUserData()
    } else {
      activeNav.value = 'skills'
    }
  }
)

// 监听用户ID变化
watch(
  () => userStore.userId,
  (newValue) => {
    if (newValue) {
      // 用户ID变化后，重新加载用户数据
      loadUserData()
    }
  }
)
</script>

<style scoped>
.profile-container {
  padding: 20px;
  min-height: 100vh;
  background: #EBE5DF;
  max-width: 1200px;
  margin: 0 auto;
}

/* 主内容区域 */
.main-content {
  display: flex;
  gap: 20px;
  height: calc(100vh - 140px);
}

/* 用户信息头部 - 新拟态风格 */
.profile-header {
  background: #EBE5DF;
  border-radius: 24px;
  box-shadow: 8px 8px 16px #cdc7c0, -8px -8px 16px #ffffff;
  margin-bottom: 20px;
  padding: 30px;
  border: 1px solid rgba(255, 255, 255, 0.3);
}

.header-content {
  display: flex;
  align-items: center;
  gap: 30px;
}

.user-avatar {
  width: 120px;
  height: 120px;
  border-radius: 50%;
  overflow: hidden;
  flex-shrink: 0;
  box-shadow: 6px 6px 12px #cdc7c0, -6px -6px 12px #ffffff;
  border: 3px solid rgba(255, 255, 255, 0.5);
}

.user-avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.user-info {
  flex: 1;
}

.user-top {
  display: flex;
  align-items: center;
  gap: 15px;
  margin-bottom: 10px;
}

.username {
  margin: 0;
  font-size: 24px;
  font-weight: 600;
  color: #4A4238;
}

.user-level-tag {
  padding: 4px 12px;
  background: rgba(212, 163, 115, 0.15);
  color: #D4A373;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 600;
}

.edit-btn {
  margin-left: auto;
  padding: 10px 24px;
  background: #EBE5DF;
  border: none;
  border-radius: 14px;
  color: #4A4238;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  box-shadow: 4px 4px 8px #cdc7c0, -4px -4px 8px #ffffff;
  transition: all 0.3s ease;
}

.edit-btn:hover {
  transform: translateY(-2px);
  box-shadow: 6px 6px 12px #cdc7c0, -6px -6px 12px #ffffff;
  color: #D4A373;
}

.edit-btn:active {
  transform: translateY(0);
  box-shadow: inset 3px 3px 6px #cdc7c0, inset -3px -3px 6px #ffffff;
}

.user-meta {
  margin-bottom: 15px;
  font-size: 14px;
  color: #857F79;
  display: flex;
  gap: 20px;
}

.user-join-date {
  margin-left: 20px;
}

.user-stats {
  display: flex;
  gap: 40px;
  padding-top: 15px;
  border-top: 1px solid rgba(205, 199, 192, 0.3);
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.stat-value {
  font-size: 20px;
  font-weight: 700;
  color: #D4A373;
}

.stat-label {
  font-size: 13px;
  color: #857F79;
  margin-top: 4px;
  display: flex;
  align-items: center;
  gap: 4px;
}

.stat-label el-icon {
  font-size: 14px;
  margin-right: 4px;
}

/* 主内容区域 */
.main-content {
  display: flex;
  gap: 20px;
}

/* 左侧导航 */
.side-nav {
  width: 240px;
  background: #EBE5DF;
  border-radius: 24px;
  box-shadow: 8px 8px 16px #cdc7c0, -8px -8px 16px #ffffff;
  padding: 24px;
  flex-shrink: 0;
  height: 100%;
  overflow-y: auto;
  border: 1px solid rgba(255, 255, 255, 0.3);
}

.nav-title {
  margin: 0 0 20px 0;
  font-size: 18px;
  font-weight: 600;
  color: #4A4238;
  padding-bottom: 16px;
  border-bottom: 1px solid rgba(205, 199, 192, 0.3);
}

.nav-list {
  list-style: none;
  padding: 0;
  margin: 0;
}

.nav-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 16px;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s ease;
  margin-bottom: 4px;
  color: #857F79;
}

.nav-item:hover {
  color: #D4A373;
  background: rgba(212, 163, 115, 0.08);
}

.nav-item.active {
  background: rgba(212, 163, 115, 0.15);
  color: #D4A373;
  font-weight: 600;
}

.nav-item .el-icon {
  font-size: 18px;
}

/* 右侧内容 */
.content-area {
  flex: 1;
  background: #EBE5DF;
  border-radius: 24px;
  box-shadow: 8px 8px 16px #cdc7c0, -8px -8px 16px #ffffff;
  padding: 30px;
  min-height: 600px;
  height: 100%;
  overflow-y: auto;
  border: 1px solid rgba(255, 255, 255, 0.3);
}

.content-section {
  width: 100%;
}

.section-title {
  margin: 0 0 24px 0;
  font-size: 20px;
  font-weight: 600;
  color: #4A4238;
  padding-bottom: 16px;
  border-bottom: 1px solid rgba(205, 199, 192, 0.3);
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 20px;
  padding: 60px 0;
}

/* 帖子列表 */
.posts-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.post-card {
  transition: all 0.3s ease;
}

.post-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 10px 20px rgba(0, 0, 0, 0.1);
}

.post-content {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.post-header {
  display: flex;
  justify-content: flex-start;
}

.post-date {
  font-size: 14px;
  color: var(--el-text-color-secondary);
}

.post-title {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  color: var(--el-text-color-primary);
}

.post-text {
  margin: 0;
  font-size: 16px;
  line-height: 1.5;
  color: var(--el-text-color-primary);
}

.post-image {
  width: 100%;
  max-width: 400px;
  border-radius: var(--el-border-radius);
  overflow: hidden;
  margin: 10px 0;
}

.post-image img {
  width: 100%;
  height: auto;
  object-fit: cover;
}

.post-stats {
  display: flex;
  gap: 20px;
  padding-top: 15px;
  border-top: 1px solid var(--el-border-color);
  font-size: 14px;
  color: var(--el-text-color-secondary);
}

.post-stat {
  display: flex;
  align-items: center;
  gap: 5px;
}

/* 收藏列表 */
.favorites-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(350px, 1fr));
  gap: 20px;
}

.favorites-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.favorite-card {
  background: #EBE5DF !important;
  border-radius: 20px !important;
  box-shadow: 6px 6px 12px #cdc7c0, -6px -6px 12px #ffffff !important;
  transition: all 0.3s ease;
  border: 1px solid rgba(255, 255, 255, 0.3) !important;
}

.favorite-card:hover {
  transform: translateY(-2px);
  box-shadow: 8px 8px 16px #cdc7c0, -8px -8px 16px #ffffff !important;
}

.favorite-card :deep(.el-card__body) {
  background: #EBE5DF;
  padding: 20px !important;
}

.favorite-card-content {
  display: flex;
  gap: 20px;
  align-items: center;
}

.favorite-image {
  width: 100px;
  height: 100px;
  border-radius: 12px;
  overflow: hidden;
  flex-shrink: 0;
  box-shadow: 3px 3px 6px #cdc7c0, -3px -3px 6px #ffffff;
}

.favorite-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.favorite-info {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.favorite-title {
  margin: 0 0 8px 0;
  font-size: 16px;
  font-weight: 600;
  color: #4A4238;
}

.favorite-price {
  margin: 0 0 8px 0;
  font-size: 18px;
  font-weight: 700;
  color: #D4A373;
}

.favorite-time {
  margin: 0;
  font-size: 12px;
  color: #857F79;
}

.favorite-actions {
  display: flex;
  flex-direction: column;
  gap: 8px;
  flex-shrink: 0;
}

.favorite-actions .el-button {
  background: #EBE5DF !important;
  border: none !important;
  border-radius: 10px !important;
  color: #4A4238 !important;
  box-shadow: 3px 3px 6px #cdc7c0, -3px -3px 6px #ffffff !important;
  transition: all 0.3s ease !important;
  padding: 10px 18px !important;
}

.favorite-actions .el-button:hover {
  color: #D4A373 !important;
  box-shadow: 4px 4px 8px #cdc7c0, -4px -4px 8px #ffffff !important;
}

.favorite-actions .el-button:active {
  box-shadow: inset 2px 2px 4px #cdc7c0, inset -2px -2px 4px #ffffff !important;
}

.favorite-actions .el-button--danger {
  color: #EF7676 !important;
}

.favorite-actions .el-button--danger:hover {
  color: #d4735a !important;
}

/* 技能交换列表 */
.skill-exchanges-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(350px, 1fr));
  gap: 20px;
}

.skill-exchanges-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.skill-exchange-card {
  background: #EBE5DF;
  border-radius: 16px;
  box-shadow: 6px 6px 12px #cdc7c0, -6px -6px 12px #ffffff;
  transition: all 0.3s ease;
  border: 1px solid rgba(255, 255, 255, 0.3);
}

.skill-exchange-card:hover {
  transform: translateY(-2px);
  box-shadow: 8px 8px 16px #cdc7c0, -8px -8px 16px #ffffff;
}

.skill-exchange-content {
  display: flex;
  flex-direction: column;
  padding: 20px;
}

.skill-exchange-title {
  margin: 0 0 10px 0;
  font-size: 16px;
  font-weight: 600;
  color: #4A4238;
}

.skill-exchange-description {
  margin: 0 0 16px 0;
  font-size: 14px;
  line-height: 1.6;
  color: #857F79;
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.skill-exchange-actions {
  display: flex;
  gap: 10px;
  margin-top: auto;
  align-items: center;
}

.skill-exchange-actions .el-tag {
  background: rgba(239, 118, 118, 0.15) !important;
  color: #EF7676 !important;
  border: none !important;
  border-radius: 8px !important;
}

.skill-exchange-actions .el-button {
  background: #EBE5DF !important;
  border: none !important;
  border-radius: 10px !important;
  color: #4A4238 !important;
  box-shadow: 3px 3px 6px #cdc7c0, -3px -3px 6px #ffffff !important;
  transition: all 0.3s ease !important;
}

.skill-exchange-actions .el-button:hover {
  color: #D4A373 !important;
  box-shadow: 4px 4px 8px #cdc7c0, -4px -4px 8px #ffffff !important;
}

.skill-exchange-actions .el-button:active {
  box-shadow: inset 2px 2px 4px #cdc7c0, inset -2px -2px 4px #ffffff !important;
}

/* 技能交换申请分组 */
.skill-applications-groups {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.skill-application-group-card {
  background: #EBE5DF;
  border-radius: 20px;
  box-shadow: 8px 8px 16px #cdc7c0, -8px -8px 16px #ffffff;
  transition: all 0.3s ease;
  border: 1px solid rgba(255, 255, 255, 0.3);
  overflow: hidden;
}

.skill-application-group-card:hover {
  transform: translateY(-2px);
  box-shadow: 10px 10px 20px #cdc7c0, -10px -10px 20px #ffffff;
}

.skill-application-group-card :deep(.el-card__header) {
  background: rgba(212, 163, 115, 0.08);
  border-bottom: 1px solid rgba(205, 199, 192, 0.3);
  padding: 16px 20px;
}

.skill-application-group-card :deep(.el-card__body) {
  padding: 20px;
  background: #EBE5DF;
}

.skill-application-group-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.skill-application-header-actions {
  display: flex;
  align-items: center;
  gap: 12px;
}

.skill-application-group-title {
  margin: 0;
  font-size: 16px;
  font-weight: 600;
  color: #4A4238;
  cursor: pointer;
  transition: color 0.3s ease;
}

.skill-application-group-title:hover {
  color: #D4A373;
}

.skill-application-count {
  font-size: 13px;
  color: #857F79;
  background: rgba(212, 163, 115, 0.15);
  padding: 4px 12px;
  border-radius: 10px;
  font-weight: 500;
}

.skill-application-items {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.skill-application-item {
  border-radius: 16px;
  padding: 20px;
  background: #EBE5DF;
  box-shadow: inset 3px 3px 6px #cdc7c0, inset -3px -3px 6px #ffffff;
  transition: all 0.3s ease;
}

.skill-application-item:hover {
  box-shadow: inset 4px 4px 8px #cdc7c0, inset -4px -4px 8px #ffffff;
}

.skill-application-item-content {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 20px;
}

.skill-application-item-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.skill-application-applicant {
  margin: 0;
  font-size: 15px;
  font-weight: 600;
  color: #4A4238;
}

.skill-application-time {
  margin: 0;
  font-size: 13px;
  color: #857F79;
}

.skill-application-reason {
  margin-top: 8px;
  padding: 12px 16px;
  background: rgba(212, 163, 115, 0.1);
  border-radius: 12px;
  border-left: 3px solid #D4A373;
}

.reason-label {
  font-size: 13px;
  font-weight: 600;
  color: #D4A373;
  margin-right: 8px;
}

.reason-text {
  font-size: 14px;
  color: #4A4238;
  line-height: 1.6;
}

.skill-application-item-actions {
  display: flex;
  flex-direction: column;
  gap: 8px;
  align-items: flex-end;
}

.skill-application-item-actions .el-button {
  background: #EBE5DF !important;
  border: none !important;
  border-radius: 10px !important;
  color: #4A4238 !important;
  box-shadow: 3px 3px 6px #cdc7c0, -3px -3px 6px #ffffff !important;
  transition: all 0.3s ease !important;
  min-width: 100px;
}

.skill-application-item-actions .el-button:hover {
  color: #D4A373 !important;
  box-shadow: 4px 4px 8px #cdc7c0, -4px -4px 8px #ffffff !important;
}

.skill-application-item-actions .el-button:active {
  box-shadow: inset 2px 2px 4px #cdc7c0, inset -2px -2px 4px #ffffff !important;
}

.skill-application-item-actions .el-button--primary {
  color: #D4A373 !important;
}

.skill-application-item-actions .el-button--success {
  color: #5ba89b !important;
}

.skill-application-item-actions .el-button--danger {
  color: #EF7676 !important;
}

.skill-application-header-actions .el-button {
  background: #EBE5DF !important;
  border: none !important;
  border-radius: 10px !important;
  color: #4A4238 !important;
  box-shadow: 3px 3px 6px #cdc7c0, -3px -3px 6px #ffffff !important;
  transition: all 0.3s ease !important;
}

.skill-application-header-actions .el-button:hover {
  color: #D4A373 !important;
  box-shadow: 4px 4px 8px #cdc7c0, -4px -4px 8px #ffffff !important;
}

@media (max-width: 768px) {
  .skill-application-item-content {
    flex-direction: column;
    align-items: flex-start;
  }
  
  .skill-application-item-actions {
    flex-direction: row;
    flex-wrap: wrap;
    align-items: center;
    margin-top: 10px;
  }
}

/* 我的技能交换申请 */
.my-applications-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.my-application-card {
  background: #EBE5DF;
  border-radius: 20px;
  overflow: hidden;
  transition: all 0.3s ease;
  box-shadow: 8px 8px 16px #cdc7c0, -8px -8px 16px #ffffff;
  border: 1px solid rgba(255, 255, 255, 0.3);
}

.my-application-card:hover {
  transform: translateY(-2px);
  box-shadow: 10px 10px 20px #cdc7c0, -10px -10px 20px #ffffff;
}

.my-application-content {
  padding: 24px;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.my-application-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  flex-wrap: wrap;
  gap: 12px;
}

.my-application-skill-title {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  color: #4A4238;
  flex: 1;
  min-width: 200px;
}

.my-application-header .el-tag {
  font-size: 13px;
  padding: 4px 12px;
  border-radius: 10px;
  border: none;
}

.my-application-info {
  display: flex;
  flex-direction: column;
  gap: 10px;
  font-size: 14px;
  color: #857F79;
  padding: 16px;
  background: rgba(212, 163, 115, 0.1);
  border-radius: 12px;
}

.my-application-time {
  margin: 0;
  display: flex;
  align-items: center;
  gap: 8px;
}

.my-application-status {
  margin: 0;
  display: flex;
  align-items: center;
  gap: 8px;
}

.my-application-actions {
  display: flex;
  gap: 12px;
  margin-top: 8px;
  padding-top: 16px;
  border-top: 1px solid rgba(205, 199, 192, 0.3);
}

.my-application-actions .el-button {
  padding: 10px 20px;
  border-radius: 10px;
  font-size: 14px;
  background: #EBE5DF !important;
  border: none !important;
  color: #4A4238 !important;
  box-shadow: 3px 3px 6px #cdc7c0, -3px -3px 6px #ffffff !important;
  transition: all 0.3s ease !important;
}

.my-application-actions .el-button:hover {
  color: #D4A373 !important;
  box-shadow: 4px 4px 8px #cdc7c0, -4px -4px 8px #ffffff !important;
}

.my-application-actions .el-button:active {
  box-shadow: inset 2px 2px 4px #cdc7c0, inset -2px -2px 4px #ffffff !important;
}

@media (max-width: 768px) {
  .my-application-content {
    padding: 16px;
  }
  
  .my-application-header {
    flex-direction: column;
    align-items: flex-start;
  }
  
  .my-application-actions {
    flex-direction: column;
  }
  
  .my-application-actions .el-button {
    width: 100%;
  }
}

/* 申请人详情对话框 */
.user-detail-content {
  padding: 20px;
}

.user-detail-info {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.user-detail-header {
  display: flex;
  gap: 20px;
  padding-bottom: 20px;
  border-bottom: 2px dashed rgba(205, 199, 192, 0.5);
}

.user-detail-header .user-avatar {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  flex-shrink: 0;
  box-shadow: 4px 4px 8px #cdc7c0, -4px -4px 8px #ffffff;
}

.user-detail-header .user-avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  border-radius: 50%;
}

.user-basic-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: center;
  gap: 8px;
}

.user-name {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  color: #4A4238;
}

.user-level {
  margin: 0;
  font-size: 14px;
  color: #857F79;
}

.user-rating {
  margin: 0;
  font-size: 14px;
  color: #857F79;
}

.user-detail-body {
  margin-top: 10px;
}

.user-detail-body :deep(.el-descriptions) {
  background: #EBE5DF !important;
  border-radius: 16px !important;
  padding: 16px !important;
  box-shadow: inset 3px 3px 6px #cdc7c0, inset -3px -3px 6px #ffffff !important;
}

.user-detail-body :deep(.el-descriptions__body) {
  background: transparent !important;
}

.user-detail-body :deep(.el-descriptions__label) {
  color: #857F79 !important;
  font-weight: 500 !important;
}

.user-detail-body :deep(.el-descriptions__content) {
  color: #4A4238 !important;
}

.user-detail-body :deep(.el-descriptions__table) {
  border-collapse: separate;
  border-spacing: 0 10px;
}

.user-detail-body :deep(.el-descriptions__cell) {
  padding: 8px 12px !important;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 16px;
}

.dialog-footer .el-button {
  background: #EBE5DF !important;
  border: none !important;
  border-radius: 12px !important;
  color: #4A4238 !important;
  box-shadow: 3px 3px 6px #cdc7c0, -3px -3px 6px #ffffff !important;
  transition: all 0.3s ease !important;
  padding: 10px 24px !important;
  font-size: 14px !important;
}

.dialog-footer .el-button:hover {
  color: #D4A373 !important;
  box-shadow: 4px 4px 8px #cdc7c0, -4px -4px 8px #ffffff !important;
}

.dialog-footer .el-button:active {
  box-shadow: inset 2px 2px 4px #cdc7c0, inset -2px -2px 4px #ffffff !important;
}

.dialog-footer .el-button--primary {
  background: #D4A373 !important;
  color: #fff !important;
  box-shadow: 4px 4px 8px #c4a078, -4px -4px 8px #e8c49a !important;
}

.dialog-footer .el-button--primary:hover {
  background: #b58658 !important;
  box-shadow: 6px 6px 12px #bba693, -6px -6px 12px #f5dbb5 !important;
}

/* 编辑个人资料对话框 */
:deep(.el-dialog) {
  background: #EBE5DF !important;
  border-radius: 20px !important;
  box-shadow: 10px 10px 30px #b8b2ac, -10px -10px 30px #ffffff !important;
}

:deep(.el-dialog__header) {
  background: #EBE5DF !important;
  border-bottom: 1px solid rgba(205, 199, 192, 0.3) !important;
  padding: 20px 24px !important;
  margin-right: 0 !important;
}

:deep(.el-dialog__title) {
  color: #4A4238 !important;
  font-weight: 600 !important;
  font-size: 18px !important;
}

:deep(.el-dialog__headerbtn) {
  top: 20px !important;
  right: 20px !important;
}

:deep(.el-dialog__headerbtn .el-dialog__close) {
  color: #857F79 !important;
}

:deep(.el-dialog__headerbtn:hover .el-dialog__close) {
  color: #D4A373 !important;
}

:deep(.el-dialog__body) {
  background: #EBE5DF !important;
  padding: 20px 24px !important;
}

:deep(.el-dialog__footer) {
  background: #EBE5DF !important;
  border-top: 1px solid rgba(205, 199, 192, 0.3) !important;
  padding: 16px 24px 24px !important;
}

.edit-profile-content {
  padding: 20px;
}

.edit-profile-content .el-form {
  width: 100%;
}

.edit-profile-content .el-form-item {
  margin-bottom: 20px;
}

.edit-profile-content :deep(.el-form-item__label) {
  color: #4A4238 !important;
  font-weight: 500;
}

.edit-profile-content :deep(.el-input__wrapper),
.edit-profile-content :deep(.el-textarea__inner) {
  background: #EBE5DF !important;
  box-shadow: inset 3px 3px 6px #cdc7c0, inset -3px -3px 6px #ffffff !important;
  border: none !important;
  border-radius: 12px !important;
  color: #4A4238 !important;
}

.edit-profile-content :deep(.el-input__inner) {
  background: transparent !important;
  color: #4A4238 !important;
}

.edit-profile-content :deep(.el-textarea__inner) {
  min-height: 100px !important;
}

/* 头像上传 */
.avatar-uploader {
  display: flex;
  align-items: center;
}

.avatar-uploader .avatar {
  width: 100px;
  height: 100px;
  border-radius: 50%;
  object-fit: cover;
  box-shadow: 4px 4px 8px #cdc7c0, -4px -4px 8px #ffffff;
}

.avatar-uploader .el-upload {
  border-radius: 50%;
  overflow: hidden;
  width: 100px;
  height: 100px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.3s ease;
  background: #EBE5DF;
  box-shadow: inset 3px 3px 6px #cdc7c0, inset -3px -3px 6px #ffffff;
}

.avatar-uploader .el-upload:hover {
  box-shadow: inset 4px 4px 8px #cdc7c0, inset -4px -4px 8px #ffffff;
}

.avatar-uploader-icon {
  font-size: 24px;
  color: #857F79;
}

/* 个人资料表单 */
.profile-form {
  max-width: 600px;
}

.profile-form :deep(.el-form-item__label) {
  color: #4A4238 !important;
  font-weight: 500;
}

.profile-form :deep(.el-input__wrapper),
.profile-form :deep(.el-textarea__inner) {
  background: #EBE5DF !important;
  box-shadow: inset 3px 3px 6px #cdc7c0, inset -3px -3px 6px #ffffff !important;
  border: none !important;
  border-radius: 12px !important;
  color: #4A4238 !important;
}

.profile-form :deep(.el-input__inner) {
  background: transparent !important;
  color: #4A4238 !important;
}

.profile-form :deep(.el-textarea__inner) {
  min-height: 100px !important;
}

.profile-form .el-button--primary {
  background: #D4A373 !important;
  border: none !important;
  border-radius: 14px !important;
  color: #fff !important;
  box-shadow: 4px 4px 8px #c4a078, -4px -4px 8px #e8c49a !important;
  padding: 12px 28px !important;
  font-size: 14px !important;
  font-weight: 600 !important;
  transition: all 0.3s ease !important;
}

.profile-form .el-button--primary:hover {
  background: #b58658 !important;
  box-shadow: 6px 6px 12px #bba693, -6px -6px 12px #f5dbb5 !important;
  transform: translateY(-2px);
}

/* 账户设置 */
.settings-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.setting-card {
  background: #EBE5DF !important;
  border-radius: 20px !important;
  box-shadow: 6px 6px 12px #cdc7c0, -6px -6px 12px #ffffff !important;
  transition: all 0.3s ease;
  border: 1px solid rgba(255, 255, 255, 0.3) !important;
}

.setting-card :deep(.el-card__body) {
  background: #EBE5DF;
  padding: 24px !important;
}

.setting-card:hover {
  transform: translateY(-2px);
  box-shadow: 8px 8px 16px #cdc7c0, -8px -8px 16px #ffffff !important;
}

.setting-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.setting-card :deep(.el-card__header) {
  padding: 20px 24px;
  border-bottom: none !important;
  background:
    repeating-linear-gradient(
      to right,
      rgba(205, 199, 192, 0.6) 0,
      rgba(205, 199, 192, 0.6) 8px,
      transparent 8px,
      transparent 16px
    ) bottom / 100% 3px no-repeat,
    #EBE5DF;
}

.setting-items {
  display: flex;
  flex-direction: column;
  gap: 0;
}

.setting-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 0;
  border-bottom: 1px dashed rgba(205, 199, 192, 0.5);
}

.setting-item:last-child {
  border-bottom: none;
}

.setting-item .el-tag {
  border: none !important;
  border-radius: 8px !important;
}

.setting-item .el-button {
  background: #EBE5DF !important;
  border: none !important;
  border-radius: 10px !important;
  color: #4A4238 !important;
  box-shadow: 3px 3px 6px #cdc7c0, -3px -3px 6px #ffffff !important;
  transition: all 0.3s ease !important;
  padding: 8px 18px !important;
}

.setting-item .el-button:hover {
  color: #D4A373 !important;
  box-shadow: 4px 4px 8px #cdc7c0, -4px -4px 8px #ffffff !important;
}

.setting-item .el-button:active {
  box-shadow: inset 2px 2px 4px #cdc7c0, inset -2px -2px 4px #ffffff !important;
}

/* 徽章墙 */
.badges-wall {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(250px, 1fr));
  gap: 20px;
}

.badge-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16px;
  padding: 28px 20px;
  background: #EBE5DF;
  border-radius: 24px;
  box-shadow: inset 5px 5px 10px #cdc7c0, inset -5px -5px 10px #ffffff;
  text-align: center;
  transition: all 0.3s ease;
  border: 1px solid rgba(255, 255, 255, 0.3);
}

.badge-item:hover {
  transform: translateY(-4px);
  box-shadow: 10px 10px 20px #cdc7c0, -10px -10px 20px #ffffff;
}

/* 已获得徽章的特殊样式 */
.badge-obtained {
  background: linear-gradient(145deg, #EBE5DF 0%, #f5e6d8 100%);
  box-shadow: 8px 8px 16px #cdc7c0, -8px -8px 16px #ffffff;
  border: 1px solid rgba(212, 163, 115, 0.3);
}

.badge-icon {
  width: 100px;
  height: 100px;
  border-radius: 50%;
  overflow: hidden;
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f5f0eb;
  box-shadow: 4px 4px 8px #cdc7c0, -4px -4px 8px #ffffff;
  padding: 10px;
}

.badge-icon img {
  width: 80%;
  height: 80%;
  object-fit: contain;
}

.badge-info {
  width: 100%;
}

.badge-name {
  margin: 0 0 10px 0;
  font-size: 17px;
  font-weight: 700;
  color: #4A4238;
}

.badge-status {
  margin: 0 0 8px 0;
}

.badge-time {
  margin: 0;
  font-size: 13px;
  color: #857F79;
}

/* 未获得徽章的灰色效果 */
.badge-item:not(.badge-obtained) .badge-icon {
  filter: grayscale(100%);
  opacity: 0.6;
}

.badge-item:not(.badge-obtained) .badge-name {
  color: #857F79;
}

/* 投诉列表 */
.complaints-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.complaints-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.complaint-card {
  background: #EBE5DF !important;
  border-radius: 20px !important;
  box-shadow: 6px 6px 12px #cdc7c0, -6px -6px 12px #ffffff !important;
  transition: all 0.3s ease;
  border: 1px solid rgba(255, 255, 255, 0.3) !important;
  overflow: hidden;
}

.complaint-card:hover {
  transform: translateY(-2px);
  box-shadow: 8px 8px 16px #cdc7c0, -8px -8px 16px #ffffff !important;
}

.complaint-card :deep(.el-card__body) {
  background: #EBE5DF;
  padding: 20px !important;
}

.complaint-content {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.complaint-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  flex-wrap: wrap;
  gap: 10px;
}

.complaint-service {
  display: flex;
  align-items: center;
  gap: 12px;
  flex: 1;
}

.complaint-service .service-title {
  margin: 0;
  font-size: 17px;
  font-weight: 600;
  color: #4A4238;
  flex: 1;
}

.complaint-service .el-tag {
  font-size: 12px;
  padding: 4px 12px;
  border-radius: 10px;
  font-weight: 500;
  border: none !important;
}

.complaint-time {
  font-size: 13px;
  color: #857F79;
  white-space: nowrap;
}

.complaint-reason {
  margin: 0;
  font-size: 14px;
  line-height: 1.6;
  color: #4A4238;
  padding: 14px 16px;
  background: rgba(212, 163, 115, 0.1);
  border-radius: 12px;
  border-left: 3px solid #D4A373;
}

.complaint-reason strong {
  color: #D4A373;
  margin-right: 8px;
}

.complaint-notes {
  margin: 0;
  font-size: 14px;
  line-height: 1.6;
  color: #4A4238;
  padding: 14px 16px;
  background: rgba(131, 197, 190, 0.15);
  border-radius: 12px;
  border-left: 3px solid #5ba89b;
}

.complaint-notes strong {
  color: #5ba89b;
  margin-right: 8px;
}

.complaint-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 10px;
  padding-top: 12px;
  border-top: 1px solid rgba(205, 199, 192, 0.3);
  font-size: 12px;
  color: #857F79;
}

.complaint-id {
  display: flex;
  align-items: center;
  gap: 4px;
}

.complaint-update-time {
  display: flex;
  align-items: center;
  gap: 4px;
}

@media (max-width: 768px) {
  .complaint-header {
    flex-direction: column;
    align-items: flex-start;
  }
  
  .complaint-footer {
    flex-direction: column;
    align-items: flex-start;
  }
  
  .complaint-content {
    padding: 16px;
  }
}

/* 订单列表 */
.orders-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.orders-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.order-card {
  background: #EBE5DF !important;
  border-radius: 20px !important;
  box-shadow: 6px 6px 12px #cdc7c0, -6px -6px 12px #ffffff !important;
  transition: all 0.3s ease;
  border: 1px solid rgba(255, 255, 255, 0.3) !important;
}

.order-card:hover {
  transform: translateY(-2px);
  box-shadow: 8px 8px 16px #cdc7c0, -8px -8px 16px #ffffff !important;
}

.order-card :deep(.el-card__body) {
  background: #EBE5DF;
  padding: 20px !important;
}

.order-card-content {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-bottom: 12px;
  border-bottom: 1px solid rgba(205, 199, 192, 0.3);
}

.order-info {
  display: flex;
  gap: 20px;
  font-size: 13px;
  color: #857F79;
}

.order-no {
  font-weight: 500;
  color: #4A4238;
}

.order-time {
  color: #857F79;
}

.order-header .el-tag {
  border: none !important;
  border-radius: 8px !important;
}

.order-service {
  display: flex;
  gap: 15px;
  padding: 12px 0;
  border-bottom: 1px solid rgba(205, 199, 192, 0.3);
}

.order-service .service-info {
  flex: 1;
}

.order-service .service-title {
  margin: 0 0 8px 0;
  font-size: 16px;
  font-weight: 600;
  color: #4A4238;
}

.order-service .service-price {
  margin: 0;
  font-size: 18px;
  font-weight: 700;
  color: #D4A373;
}

.order-status-description {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 16px;
  background: rgba(212, 163, 115, 0.1);
  border-radius: 12px;
  color: #857F79;
  font-size: 14px;
}

.order-status-description .el-icon {
  color: #D4A373;
  font-size: 18px;
}

.countdown {
  color: #EF7676;
  font-weight: 600;
}

.order-status-description.evaluated {
  background: rgba(131, 197, 190, 0.15);
  color: #5ba89b;
}

.order-status-description.evaluated .el-icon {
  color: #5ba89b;
}

.order-actions {
  display: flex;
  gap: 10px;
  justify-content: flex-end;
  padding-top: 12px;
}

.order-actions .el-button {
  background: #EBE5DF !important;
  border: none !important;
  border-radius: 10px !important;
  color: #4A4238 !important;
  box-shadow: 3px 3px 6px #cdc7c0, -3px -3px 6px #ffffff !important;
  transition: all 0.3s ease !important;
  padding: 10px 20px !important;
  font-size: 14px !important;
}

.order-actions .el-button:hover {
  color: #D4A373 !important;
  box-shadow: 4px 4px 8px #cdc7c0, -4px -4px 8px #ffffff !important;
}

.order-actions .el-button:active {
  box-shadow: inset 2px 2px 4px #cdc7c0, inset -2px -2px 4px #ffffff !important;
}

.view-all-orders {
  display: flex;
  justify-content: center;
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid rgba(205, 199, 192, 0.3);
}

.view-all-orders .el-button {
  background: #D4A373 !important;
  border: none !important;
  border-radius: 14px !important;
  color: #fff !important;
  box-shadow: 4px 4px 8px #c4a078, -4px -4px 8px #e8c49a !important;
  padding: 12px 32px !important;
  font-size: 15px !important;
  font-weight: 600 !important;
  transition: all 0.3s ease !important;
}

.view-all-orders .el-button:hover {
  background: #b58658 !important;
  box-shadow: 6px 6px 12px #bba693, -6px -6px 12px #f5dbb5 !important;
  transform: translateY(-2px);
}

/* 评价相关样式 */
.evaluation-tabs {
  margin-bottom: 20px;
}

.evaluation-tabs :deep(.el-tabs__header) {
  margin-bottom: 20px;
}

.evaluation-tabs :deep(.el-tabs__nav-wrap::after) {
  background-color: rgba(205, 199, 192, 0.3);
}

.evaluation-tabs :deep(.el-tabs__item) {
  color: #857F79;
}

.evaluation-tabs :deep(.el-tabs__item.is-active) {
  color: #D4A373;
}

.evaluation-tabs :deep(.el-tabs__active-bar) {
  background-color: #D4A373;
}

.evaluations-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.evaluation-card {
  background: #EBE5DF !important;
  border-radius: 20px !important;
  box-shadow: 6px 6px 12px #cdc7c0, -6px -6px 12px #ffffff !important;
  transition: all 0.3s ease;
  border: 1px solid rgba(255, 255, 255, 0.3) !important;
}

.evaluation-card:hover {
  transform: translateY(-2px);
  box-shadow: 8px 8px 16px #cdc7c0, -8px -8px 16px #ffffff !important;
}

.evaluation-card :deep(.el-card__body) {
  background: #EBE5DF;
  padding: 20px !important;
}

.evaluation-content {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.evaluation-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  flex-wrap: wrap;
  gap: 15px;
  padding-bottom: 8px;
}

.evaluation-service {
  display: flex;
  align-items: center;
  gap: 10px;
  flex: 1;
  min-width: 200px;
}

.evaluation-service .service-title {
  margin: 0;
  font-size: 16px;
  font-weight: 600;
  color: #4A4238;
}

.evaluation-type {
  padding: 3px 10px;
  background: rgba(212, 163, 115, 0.15);
  color: #D4A373;
  border-radius: 8px;
  font-size: 12px;
  font-weight: 500;
}

.evaluation-type.skill-type {
  background: rgba(131, 197, 190, 0.15);
  color: #5ba89b;
}

.evaluation-rating {
  flex-shrink: 0;
}

.evaluation-rating :deep(.el-rate__icon) {
  color: #d4c8b8 !important;
}

.evaluation-rating :deep(.el-rate__icon.is-active) {
  color: #D4A373 !important;
}

.evaluation-rating :deep(.el-rate__text) {
  color: #D4A373 !important;
}

.evaluatee-info {
  font-size: 13px;
  color: #857F79;
  padding: 8px 0;
}

.evaluation-comment {
  margin: 0;
  font-size: 14px;
  line-height: 1.7;
  color: #4A4238;
  padding: 8px 0;
}

.merchant-reply {
  padding: 16px;
  background: rgba(212, 163, 115, 0.08);
  border-radius: 12px;
  margin-top: 8px;
}

.reply-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.reply-label {
  font-size: 13px;
  font-weight: 600;
  color: #D4A373;
}

.reply-time {
  font-size: 12px;
  color: #857F79;
}

.reply-content {
  margin: 0;
  font-size: 14px;
  line-height: 1.6;
  color: #4A4238;
}

.evaluation-footer {
  padding-top: 12px;
  border-top: 1px solid rgba(205, 199, 192, 0.3);
}

.evaluation-time {
  font-size: 12px;
  color: #857F79;
}

/* 响应式设计 */
@media (max-width: 992px) {
  .main-content {
    flex-direction: column;
  }
  
  .side-nav {
    width: 100%;
  }
  
  .nav-list {
    display: flex;
    flex-wrap: wrap;
    gap: 10px;
  }
  
  .nav-item {
    margin-bottom: 0;
    flex: 1;
    min-width: 150px;
  }
}

@media (max-width: 768px) {
  .header-content {
    flex-direction: column;
    text-align: center;
  }
  
  .user-top {
    flex-direction: column;
    gap: 10px;
  }
  
  .edit-btn {
    margin-left: 0;
  }
  
  .user-stats {
    justify-content: space-around;
    gap: 20px;
  }
  
  .favorites-list,
  .skill-exchanges-list {
    grid-template-columns: 1fr;
  }
  
  .favorite-card-content {
    flex-direction: column;
  }
  
  .favorite-image {
    width: 100%;
    height: 200px;
  }
  
  .favorite-actions {
    flex-direction: row;
    margin-top: 10px;
  }
  
  .content-area {
    padding: 20px;
  }
  
  .profile-header {
    padding: 20px;
  }
}
</style>
