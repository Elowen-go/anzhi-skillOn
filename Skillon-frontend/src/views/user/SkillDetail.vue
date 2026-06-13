<template>
  <div class="skill-detail-container">
    <!-- 主卡片 -->
    <div class="neumorphic-card" style="position: relative;">
      <button class="back-btn-top" @click="$router.back()">
        <el-icon><ArrowLeft /></el-icon>
        返回
      </button>
      <div class="skill-detail-header">
        <h1 class="skill-title">{{ skill.title }}</h1>
        <div class="skill-meta">
          <span class="skill-category">{{ skill.category }}</span>
          <span class="skill-time">{{ skill.createdAt }}</span>
          <span class="skill-views">{{ skill.views }} 次浏览</span>
        </div>
      </div>

      <div class="skill-content">
        <div class="skill-image">
          <img :src="getImageUrl(skill.image)" alt="技能图片" />
        </div>
        <div class="skill-description">
          <h3>技能描述</h3>
          <p>{{ skill.description }}</p>
          <h3>交换条件</h3>
          <p>{{ skill.exchangeCondition }}</p>
          <h3>技能标签</h3>
          <div class="skill-tags">
            <span class="neumorphic-tag" v-for="tag in skill.tags" :key="tag">{{ tag }}</span>
          </div>
          <h3>所在城市</h3>
          <p>{{ skill.city }}</p>
          <h3>学习类型</h3>
          <p>{{ skill.learnType }}</p>
        </div>
      </div>
    </div>

    <!-- 发布者信息 -->
    <div class="neumorphic-card">
      <div class="card-header">
        <span class="card-header-title">发布者信息</span>
      </div>
      <div class="user-info">
        <div class="user-avatar">
          <img :src="getImageUrl(skill.userAvatar)" alt="用户头像" />
        </div>
        <div class="user-details">
          <h4>{{ skill.username }}</h4>
          <p class="user-level">等级: {{ skill.userLevel }}</p>
          <p class="user-skills">
            擅长技能:
            <span v-for="(userSkill, index) in skill.userSkills" :key="index">
              {{ userSkill }}{{ index < skill.userSkills.length - 1 ? ', ' : '' }}
            </span>
          </p>
        </div>
        <div class="user-actions">
          <template v-if="String(skill.userId) === currentUserId">
            <button v-if="skill.status === 1" class="neumorphic-btn" @click="editSkill">编辑</button>
            <button v-if="skill.status === 1" class="neumorphic-btn danger" @click="deleteSkill">删除</button>
            <template v-if="hasAcceptedApplication">
              <button v-if="!skill.initiatorCompleted" class="neumorphic-btn primary" @click="completeSkillExchange">确认完成交换</button>
              <button v-else class="neumorphic-btn" disabled>已确认完成</button>
              <template v-if="skill.status === 2">
                <button class="neumorphic-btn" disabled>技能交换进行中</button>
              </template>
              <template v-else>
                <template v-if="skill.status === 4">
                  <button class="neumorphic-btn success" disabled>技能交换已评价</button>
                </template>
                <template v-else-if="skill.status === 3">
                  <button class="neumorphic-btn success" disabled>技能交换已完成</button>
                  <button v-if="!hasEvaluated" class="neumorphic-btn primary" @click="showEvaluateDialog = true">评价交换</button>
                  <button v-else class="neumorphic-btn" disabled>已评价</button>
                </template>
                <template v-else-if="Boolean(skill.initiatorCompleted) && !Boolean(skill.applicantCompleted)">
                  <button class="neumorphic-btn warning" disabled>对方已确认，等待系统处理</button>
                </template>
                <template v-else-if="!Boolean(skill.initiatorCompleted) && Boolean(skill.applicantCompleted)">
                  <button class="neumorphic-btn warning" disabled>对方已确认，等待系统处理</button>
                </template>
                <template v-else>
                  <button class="neumorphic-btn" disabled>等待对方确认完成</button>
                </template>
              </template>
            </template>
          </template>
          <template v-else>
            <button class="neumorphic-btn primary" @click="contactUser">
              <el-icon><ChatDotRound /></el-icon>
              联系对方
            </button>
            <button
              class="neumorphic-btn"
              :class="{ 'applied': hasApplied }"
              :disabled="hasApplied"
              @click="showApplyDialog = true"
            >
              <el-icon><RefreshLeft /></el-icon>
              {{ hasApplied ? '已申请交换' : '申请交换' }}
            </button>
            <template v-if="hasAcceptedApplication">
              <button v-if="!skill.applicantCompleted" class="neumorphic-btn primary" @click="completeSkillExchange">确认完成交换</button>
              <button v-else class="neumorphic-btn" disabled>已确认完成</button>
              <template v-if="skill.status === 4">
                <button class="neumorphic-btn success" disabled>技能交换已评价</button>
              </template>
              <template v-else-if="skill.status === 3">
                <button class="neumorphic-btn success" disabled>技能交换已完成</button>
                <button v-if="!hasEvaluated" class="neumorphic-btn primary" @click="showEvaluateDialog = true">评价交换</button>
                <button v-else class="neumorphic-btn" disabled>已评价</button>
              </template>
              <template v-else-if="Boolean(skill.initiatorCompleted) && !Boolean(skill.applicantCompleted)">
                <button class="neumorphic-btn warning" disabled>对方已确认，等待系统处理</button>
              </template>
              <template v-else-if="!Boolean(skill.initiatorCompleted) && Boolean(skill.applicantCompleted)">
                <button class="neumorphic-btn warning" disabled>对方已确认，等待系统处理</button>
              </template>
              <template v-else>
                <button class="neumorphic-btn" disabled>等待对方确认完成</button>
              </template>
            </template>
          </template>
        </div>
      </div>
    </div>

    <!-- 申请交换对话框 -->
    <el-dialog
      v-model="showApplyDialog"
      title="申请技能交换"
      width="500px"
      class="neumorphic-dialog"
    >
      <el-form :model="applyForm" label-width="80px">
        <el-form-item label="申请说明">
          <el-input
            v-model="applyForm.description"
            type="textarea"
            rows="4"
            placeholder="请输入您的申请说明，介绍您能提供的技能和学习需求"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <button class="neumorphic-btn" @click="showApplyDialog = false">取消</button>
          <button class="neumorphic-btn primary" @click="submitApplication">提交申请</button>
        </span>
      </template>
    </el-dialog>

    <!-- 评价对话框 -->
    <el-dialog
      v-model="showEvaluateDialog"
      title="评价技能交换"
      width="500px"
      class="neumorphic-dialog"
    >
      <el-form :model="evaluateForm" label-width="80px">
        <el-form-item label="评分">
          <el-rate v-model="evaluateForm.rating" :max="5" show-score />
        </el-form-item>
        <el-form-item label="评价内容">
          <el-input
            v-model="evaluateForm.comment"
            type="textarea"
            :rows="4"
            placeholder="请输入您的评价..."
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <button class="neumorphic-btn" @click="showEvaluateDialog = false">取消</button>
          <button class="neumorphic-btn primary" @click="submitEvaluation">提交评价</button>
        </span>
      </template>
    </el-dialog>

    <!-- 相关技能 -->
    <div class="neumorphic-card">
      <div class="card-header">
        <span class="card-header-title">相关技能</span>
      </div>
      <div class="related-skills">
        <div
          v-for="relatedSkill in relatedSkills"
          :key="relatedSkill.id"
          class="related-skill-card"
          @click="viewSkillDetail(relatedSkill.id)"
        >
          <div class="related-skill-image-wrapper">
            <img
              :src="relatedSkill.coverImage ? getImageUrl(relatedSkill.coverImage) : getRelatedSkillImage(relatedSkill)"
              :alt="relatedSkill.title"
            />
          </div>
          <div class="related-skill-info">
            <h4 class="related-skill-title">{{ relatedSkill.title }}</h4>
            <div class="related-skill-author">
              <img v-if="relatedSkill.userAvatar" :src="getImageUrl(relatedSkill.userAvatar)" class="related-skill-avatar" />
              <span v-else class="related-skill-avatar-placeholder">{{ relatedSkill.username?.charAt(0) || '?' }}</span>
              <span>{{ relatedSkill.username || '未知用户' }}</span>
              <span v-if="relatedSkill.city" class="related-skill-city">{{ relatedSkill.city }}</span>
            </div>
            <div class="related-skill-provide">
              <span class="related-skill-label">提供：</span>
              <span class="related-skill-tag provide">{{ relatedSkill.iCan || relatedSkill.title || '技能交换' }}</span>
            </div>
            <div class="related-skill-want">
              <span class="related-skill-label">想要：</span>
              <span class="related-skill-tag want">{{ relatedSkill.iWant || relatedSkill.category || '学习交流' }}</span>
            </div>
            <p class="related-skill-desc">{{ relatedSkill.description }}</p>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script lang="ts" setup>
import { ref, onMounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ChatDotRound, RefreshLeft, User, Clock, ArrowLeft } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { skillExchangeApi } from '../../api/skillexchange'
import { userApi } from '../../api/user'
import { categoryApi } from '../../api/category'
import { getImageUrl } from '../../utils/url'

const router = useRouter()
const route = useRoute()

// 分类数据
const categories = ref<Array<{ id: number; name: string }>>([])

// 加载分类
const loadCategories = async () => {
  try {
    let response = await categoryApi.getAllCategories() as any

    
    // 处理响应数据
    if (response.data) {
      response = response.data
    }
    
    let categoryList: any[] = []
    if (Array.isArray(response)) {
      categoryList = response
    } else if (response.records) {
      categoryList = response.records
    } else if (response.data && Array.isArray(response.data)) {
      categoryList = response.data
    }

    
    // 保存所有分类（用于显示技能的分类）
    categories.value = categoryList
      .sort((a: any, b: any) => (a.sort || 0) - (b.sort || 0))
      .map((cat: any) => ({
        id: cat.id,
        name: cat.name
      }))

  } catch (err) {

  }
}

// 加载状态
const loading = ref(false)

// 当前登录用户ID
const currentUserId = ref(localStorage.getItem('userId'))

// 是否已申请交换
const hasApplied = ref(false)

// 是否有已接受的申请
const hasAcceptedApplication = ref(false)

// 申请对话框
const showApplyDialog = ref(false)
const applyForm = ref({
  description: ''
})

// 评价对话框
const showEvaluateDialog = ref(false)
const evaluateForm = ref({
  rating: 5,
  comment: ''
})

// 是否已评价
const hasEvaluated = ref(false)

// 技能数据
const skill = ref({
  id: '1',
  title: '前端开发技能交换',
  description: '我可以教授Vue、React等前端框架，包括组件开发、状态管理、路由配置等核心概念。我有5年的前端开发经验，曾参与多个大型项目的开发。希望通过技能交换，学习Python后端开发技能，特别是Django框架和数据库设计。',
  exchangeCondition: '希望交换Python后端开发技能，特别是Django框架和数据库设计。每周可以安排2-3次学习时间，每次1-2小时。',
  category: '编程开发',
  tags: ['Vue', 'React', '前端', 'JavaScript'],
  image: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=frontend%20development%20skills&image_size=landscape_16_9',
  username: '张三',
  userId: 101,
  userAvatar: 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png',
  userLevel: 'Lv.3',
  userSkills: ['Vue', 'React', 'JavaScript', 'TypeScript'],
  city: '北京',
  learnType: '线上',
  createdAt: '2024-01-15',
  views: 128,
  status: 0,
  initiatorCompleted: false,
  applicantCompleted: false
})

// 相关技能
const relatedSkills = ref<Array<{
  id: number;
  title: string;
  description: string;
  username: string;
  userAvatar: string;
  city: string;
  createdAt: string;
  coverImage: string;
  category: string;
  iCan: string;
  iWant: string;
}>>([])

// 加载技能详情
const loadSkillDetail = async () => {
  // 确保id始终是字符串类型，避免大数字精度问题
  const id = String(route.params.id)
  if (!id || id === 'undefined' || id === 'null') return
  
  loading.value = true
  try {


    
    // 直接使用字符串id调用API
    let response = await skillExchangeApi.getSkillExchangeDetail(id) as any

    
    // 处理完整的Axios响应对象
    if (response.data) {
      response = response.data

      
      // 检查是否需要进一步获取data字段
      if (response.data) {
        response = response.data

      }
    }
    
    // 转换后端返回的数据格式


    skill.value = {
      id: String(response.id || 0),
      title: response.title || '未知技能',
      description: response.description || '暂无描述',
      exchangeCondition: response.iWant || '暂无交换条件',
      category: getCategoryName(response.categoryId), // 直接传原始值
      tags: response.tags ? response.tags.split(',') : [],
      image: response.coverImage || `https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=${encodeURIComponent(response.title || 'skill')}&image_size=landscape_16_9`,
      username: response.userName || '未知用户',
      userId: response.userId || 0,
      userAvatar: `https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png`,
      userLevel: 'Lv.3', // 实际应该从用户信息中获取
      userSkills: response.iCan ? response.iCan.split(',') : [],
      city: response.city || '未知城市',
      learnType: getLearnType(response.learnType || 1),
      createdAt: formatDate(response.createTime || ''),
      views: response.viewCount || 0,
      status: response.status || 0,
      initiatorCompleted: Boolean(response.initiatorCompleted),
      applicantCompleted: Boolean(response.applicantCompleted)
    }
    
    // 获取用户信息
    if (response.userId) {
      try {
        const userResponse = await userApi.getUserById(response.userId) as any
    
        
        // 处理完整的Axios响应对象
        let userData = userResponse.data ? userResponse.data : userResponse
        if (userData?.data) {
          userData = userData.data
        }
        
        if (userData.username) {
          skill.value.username = userData.username
        }
        // 更新用户头像和等级
        if (userData.avatar) {
          skill.value.userAvatar = userData.avatar
        }
        
        if (userData.creditScore) {
          skill.value.userLevel = `Lv.${Math.floor(userData.creditScore / 100) + 1}`
        }
      } catch (err) {
    
        // 不影响技能详情的显示
      }
    }
    

    
    // 检查用户是否已经申请过该技能交换
    if (currentUserId.value) {
      try {
        // 获取用户的技能交换申请
        const myApplicationsResponse = await skillExchangeApi.getMyApplications(currentUserId.value) as any
        const myApplications = myApplicationsResponse.data.data || myApplicationsResponse.data
        
        if (myApplications && Array.isArray(myApplications)) {
          // 检查是否有针对当前技能交换的申请
          const hasApplication = myApplications.some((app: any) => 
            String(app.skillExchangeId) === String(skill.value.id)
          )
          hasApplied.value = hasApplication
      
          
          // 检查是否有已接受的申请
          const hasAcceptedApp = myApplications.some((app: any) => 
            String(app.skillExchangeId) === String(skill.value.id) && app.status === 1
          )
          hasAcceptedApplication.value = hasAcceptedApp
      
        }
      } catch (err) {
    
        // 不影响技能详情的显示
      }
    }
    
    // 如果是技能发布者，获取所有申请并检查是否有已接受的申请
    if (String(skill.value.userId) === currentUserId.value) {
      try {
        // 获取该技能交换的所有申请
        const applicationsResponse = await skillExchangeApi.getSkillExchangeApplications(skill.value.id) as any
        const applications = applicationsResponse.data.data || applicationsResponse.data
        
        if (applications && Array.isArray(applications)) {
          // 检查是否有已接受的申请
          const hasAcceptedApp = applications.some((app: any) => app.status === 1)
          hasAcceptedApplication.value = hasAcceptedApp
      
        }
      } catch (err) {
    
        // 不影响技能详情的显示
      }
    }
    
    // 检查是否已评价
    if (currentUserId.value && skill.value.status === 3) {
      try {
        // 调用API检查是否已评价
        const hasEvaluatedResponse = await skillExchangeApi.hasEvaluated(skill.value.id, currentUserId.value) as any
        // 正确处理后端返回的false值
        if (hasEvaluatedResponse.data && hasEvaluatedResponse.data.data !== undefined) {
          hasEvaluated.value = hasEvaluatedResponse.data.data
        } else if (hasEvaluatedResponse.data !== undefined) {
          hasEvaluated.value = hasEvaluatedResponse.data
        } else {
          hasEvaluated.value = false
        }
    
      } catch (err) {
    
        // 不影响技能详情的显示
        hasEvaluated.value = false
      }
    }
  } catch (err) {

    ElMessage.error('获取技能详情失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

// 加载相关技能
const loadRelatedSkills = async () => {
  try {
    let response = await skillExchangeApi.getSkillExchanges({ size: 3 }) as any

    // 处理完整的Axios响应对象
    if (response.data) {
      response = response.data
      
      // 检查是否需要进一步获取data字段
      if (response.data) {
        response = response.data
      }
    }
    
    if (Array.isArray(response)) {
      relatedSkills.value = response.map((item: any) => ({
        id: item.id || 0,
        title: item.title || item.skillTitle || '未知技能',
        description: item.description || item.skillDesc || '暂无描述',
        username: item.userName || item.username || '未知用户',
        userAvatar: item.userAvatar || item.avatar || '',
        city: item.city || '',
        createdAt: formatDate(item.createTime || item.createdAt || ''),
        coverImage: item.coverImage || item.skillImage || item.image || '',
        category: item.categoryName || item.category || '',
        iCan: item.iCan || item.iCanDo || '',
        iWant: item.iWant || item.iWantToLearn || ''
      }))
    } else if (response && response.records) {
      relatedSkills.value = response.records.map((item: any) => ({
        id: item.id || 0,
        title: item.title || item.skillTitle || '未知技能',
        description: item.description || item.skillDesc || '暂无描述',
        username: item.userName || item.username || '未知用户',
        userAvatar: item.userAvatar || item.avatar || '',
        city: item.city || '',
        createdAt: formatDate(item.createTime || item.createdAt || ''),
        coverImage: item.coverImage || item.skillImage || item.image || '',
        category: item.categoryName || item.category || '',
        iCan: item.iCan || item.iCanDo || '',
        iWant: item.iWant || item.iWantToLearn || ''
      }))
    }
  } catch (err) {
    console.error('加载相关技能失败:', err)
  }
}

// 获取相关技能图片
const getRelatedSkillImage = (skill: any) => {
  const prompt = encodeURIComponent(`${skill.title}，技能教学，专业技能展示，高清摄影`)
  return `https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=${prompt}&image_size=square`
}

// 页面加载时获取技能详情
onMounted(async () => {
  await loadCategories()
  loadSkillDetail()
  loadRelatedSkills()
})

// 查看技能详情
const viewSkillDetail = (id: number) => {
  router.push(`/user/skill-detail/${id}`)
}

// 监听路由参数变化，重新加载数据
watch(() => route.params.id, (newId) => {
  if (newId) {
    loadSkillDetail()
    loadRelatedSkills()
  }
})

// 联系用户
const contactUser = async () => {
  if (!skill.value.userId) {
    ElMessage.error('无法获取用户信息')
    return
  }
  
  try {
    // 跳转到聊天页面
    router.push(`/user/chat?userId=${skill.value.userId}`)
  } catch (err) {

    ElMessage.error('联系用户失败')
  }
}

// 编辑技能
const editSkill = () => {
  router.push(`/user/create-skill/${skill.value.id}`)
}

// 删除技能
const deleteSkill = () => {
  if (confirm('确定要删除这个技能吗？')) {
    skillExchangeApi.deleteSkillExchange(skill.value.id)
      .then(() => {
        ElMessage.success('技能删除成功')
        router.push('/user/skill-exchange')
      })
      .catch(err => {
        ElMessage.error('技能删除失败，请稍后重试')
    
      })
  }
}

// 提交申请
const submitApplication = async () => {
  try {
    await skillExchangeApi.applySkillExchange(skill.value.id, applyForm.value.description)
    ElMessage.success('交换申请已发送')
    showApplyDialog.value = false
    hasApplied.value = true
    // 清空表单
    applyForm.value.description = ''
  } catch (err: any) {

    if (err.message === '用户未登录') {
      ElMessage.error('请先登录后再申请交换')
      router.push('/login')
    } else {
      ElMessage.error('申请交换失败，请稍后重试')
    }
  }
}

// 完成技能交换
const completeSkillExchange = async () => {
  try {

    const response = await skillExchangeApi.completeSkillExchange(skill.value.id)

    ElMessage.success('已确认完成技能交换')
    // 刷新页面或更新状态
    loadSkillDetail()
  } catch (err: any) {



    if (err.message === '用户未登录') {
      ElMessage.error('请先登录后再完成技能交换')
      router.push('/login')
    } else {
      ElMessage.error('完成技能交换失败，请稍后重试')
    }
  }
}

// 提交评价
const submitEvaluation = async () => {
  try {
    // 计算被评价人ID
    let evaluateeId = ''
    if (String(skill.value.userId) === currentUserId.value) {
      // 发布者评价申请者，需要获取已接受的申请者ID
      const applicationsResponse = await skillExchangeApi.getSkillExchangeApplications(skill.value.id) as any
      const applications = applicationsResponse.data.data || applicationsResponse.data
      if (applications && Array.isArray(applications)) {
        const acceptedApplication = applications.find((app: any) => app.status === 1)
        if (acceptedApplication) {
          evaluateeId = String(acceptedApplication.applicantId)
        }
      }
    } else {
      // 申请者评价发布者
      evaluateeId = String(skill.value.userId)
    }
    
    if (!evaluateeId) {
      ElMessage.error('无法获取被评价人信息')
      return
    }
    
    await skillExchangeApi.evaluateSkillExchange(
      skill.value.id,
      currentUserId.value!,
      evaluateeId,
      evaluateForm.value.rating,
      evaluateForm.value.comment
    )
    ElMessage.success('评价提交成功')
    showEvaluateDialog.value = false
    hasEvaluated.value = true
    // 清空表单
    evaluateForm.value = {
      rating: 5,
      comment: ''
    }
  } catch (err: any) {

    if (err.message === '用户未登录') {
      ElMessage.error('请先登录后再评价')
      router.push('/login')
    } else {
      ElMessage.error('提交评价失败，请稍后重试')
    }
  }
}

// 根据分类ID获取分类名称
const getCategoryName = (categoryId: number | string | null | undefined): string => {



  
  if (categoryId == null) return '其他'
  
  // 尝试各种方式匹配
  const id = Number(categoryId)
  const idStr = String(categoryId)
  

  
  // 1. 数字匹配
  let category = categories.value.find(cat => cat.id === id)
  if (category) {
  
    return category.name
  }
  
  // 2. 字符串匹配
  category = categories.value.find(cat => String(cat.id) === idStr)
  if (category) {
  
    return category.name
  }
  
  // 3. 宽松匹配（兼容不同类型）
  category = categories.value.find(cat => cat.id == categoryId) // == 而不是 ===
  if (category) {
  
    return category.name
  }
  

  return '其他'
}

// 格式化日期
const formatDate = (dateString: string): string => {
  if (!dateString) return ''
  const date = new Date(dateString)
  return date.toLocaleDateString('zh-CN')
}

// 获取学习类型文本
const getLearnType = (learnType: number | string): string => {
  const learnTypes = {
    '1': '线上',
    '2': '线下',
    '3': '线上+线下'
  }
  const key = learnType.toString()
  return learnTypes[key as keyof typeof learnTypes] || '未知'
}
</script>

<style scoped>
.skill-detail-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 24px 20px;
  min-height: 100vh;
  background: #EBE5DF;
}

/* 新拟态卡片 */
.neumorphic-card {
  background: #EBE5DF;
  border-radius: 24px;
  padding: 28px;
  margin-bottom: 20px;
  box-shadow: 8px 8px 16px #cdc7c0, -8px -8px 16px #ffffff;
  border: 1px solid rgba(255, 255, 255, 0.3);
}

.back-btn-top {
  position: absolute;
  top: 16px;
  right: 16px;
  background: #EBE5DF;
  border: none;
  border-radius: 12px;
  color: #4A4238;
  box-shadow: 3px 3px 6px #cdc7c0, -3px -3px 6px #ffffff;
  transition: all 0.3s ease;
  padding: 8px 16px;
  font-size: 14px;
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 4px;
  z-index: 10;
}

.back-btn-top:hover {
  color: #D4A373;
  box-shadow: 4px 4px 8px #cdc7c0, -4px -4px 8px #ffffff;
}

.back-btn-top:active {
  box-shadow: inset 2px 2px 4px #cdc7c0, inset -2px -2px 4px #ffffff;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 16px;
  border-bottom: 1px solid rgba(205, 199, 192, 0.3);
}

.card-header-title {
  font-size: 18px;
  font-weight: 600;
  color: #4A4238;
}

/* 技能标题 */
.skill-detail-header {
  margin-bottom: 28px;
}

.skill-title {
  margin: 0 0 12px 0;
  font-size: 26px;
  font-weight: 700;
  color: #4A4238;
}

.skill-meta {
  display: flex;
  gap: 20px;
  font-size: 13px;
  color: #857F79;
}

/* 技能内容 */
.skill-content {
  display: flex;
  gap: 28px;
  align-items: flex-start;
}

.skill-image {
  flex: 0 0 40%;
  height: 320px;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 4px 4px 8px #cdc7c0, -4px -4px 8px #ffffff;
}

.skill-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
}

.skill-description {
  flex: 1;
}

.skill-description h3 {
  margin: 0 0 10px 0;
  font-size: 16px;
  font-weight: 600;
  color: #4A4238;
}

.skill-description p {
  margin: 0 0 24px 0;
  font-size: 15px;
  line-height: 1.8;
  color: #857F79;
}

.skill-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 24px;
}

.neumorphic-tag {
  padding: 4px 12px;
  background: #EBE5DF;
  border-radius: 16px;
  font-size: 12px;
  color: #857F79;
  box-shadow: inset 3px 3px 6px #cdc7c0, inset -3px -3px 6px #ffffff;
}

/* 发布者信息 */
.user-info {
  display: flex;
  align-items: center;
  gap: 20px;
}

.user-avatar {
  width: 72px;
  height: 72px;
  border-radius: 50%;
  overflow: hidden;
  flex-shrink: 0;
  box-shadow: 4px 4px 8px #cdc7c0, -4px -4px 8px #ffffff;
  border: 2px solid rgba(255, 255, 255, 0.5);
}

.user-avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.user-details {
  flex: 1;
}

.user-details h4 {
  margin: 0 0 6px 0;
  font-size: 18px;
  font-weight: 600;
  color: #4A4238;
}

.user-level {
  margin: 0 0 6px 0;
  font-size: 13px;
  color: #857F79;
}

.user-skills {
  margin: 0;
  font-size: 13px;
  color: #857F79;
}

.user-actions {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
  align-items: center;
}

/* 新拟态按钮 */
.neumorphic-btn {
  padding: 10px 20px;
  border: none;
  border-radius: 14px;
  font-size: 13px;
  font-weight: 600;
  cursor: pointer;
  background: #EBE5DF;
  color: #4A4238;
  box-shadow: 4px 4px 8px #cdc7c0, -4px -4px 8px #ffffff;
  transition: all 0.3s ease;
  display: inline-flex;
  align-items: center;
  gap: 6px;
  white-space: nowrap;
}

.neumorphic-btn:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 6px 6px 12px #cdc7c0, -6px -6px 12px #ffffff;
  color: #D4A373;
}

.neumorphic-btn:active:not(:disabled) {
  transform: translateY(0);
  box-shadow: inset 3px 3px 6px #cdc7c0, inset -3px -3px 6px #ffffff;
}

.neumorphic-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
  box-shadow: inset 2px 2px 4px #cdc7c0, inset -2px -2px 4px #ffffff;
}

.neumorphic-btn.primary {
  background: #D4A373;
  color: #fff;
  box-shadow: 4px 4px 8px #c4a078, -4px -4px 8px #e8c49a;
}

.neumorphic-btn.primary:hover:not(:disabled) {
  background: #b58658;
  color: #fff;
  box-shadow: 6px 6px 12px #bba693, -6px -6px 12px #f5dbb5;
}

.neumorphic-btn.danger {
  color: #E29578;
}

.neumorphic-btn.danger:hover:not(:disabled) {
  color: #d4735a;
}

.neumorphic-btn.success {
  background: rgba(131, 197, 190, 0.2);
  color: #5ba89b;
}

.neumorphic-btn.warning {
  color: #D4A373;
}

.neumorphic-btn.applied {
  color: #D4A373;
  box-shadow: inset 3px 3px 6px #cdc7c0, inset -3px -3px 6px #ffffff;
}

/* 相关技能 */
.related-skills {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 20px;
}

.related-skill-card {
  background: #EBE5DF;
  border-radius: 16px;
  padding: 16px;
  box-shadow: 8px 8px 16px rgba(0, 0, 0, 0.12), -8px -8px 16px rgba(255, 255, 255, 0.8);
  cursor: pointer;
  transition: all 0.3s ease;
}

.related-skill-card:hover {
  box-shadow: 4px 4px 8px rgba(0, 0, 0, 0.08), -4px -4px 8px rgba(255, 255, 255, 0.9);
  transform: translateY(-2px);
}

.related-skill-image-wrapper {
  position: relative;
  width: 100%;
  height: 120px;
  border-radius: 12px;
  overflow: hidden;
  margin-bottom: 12px;
}

.related-skill-image-wrapper img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.related-skill-info {
  display: flex;
  flex-direction: column;
}

.related-skill-title {
  font-size: 16px;
  font-weight: 600;
  color: #333;
  margin: 0 0 8px 0;
}

.related-skill-author {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  color: #857F79;
  margin-bottom: 10px;
}

.related-skill-avatar {
  width: 24px;
  height: 24px;
  border-radius: 50%;
  object-fit: cover;
}

.related-skill-avatar-placeholder {
  width: 24px;
  height: 24px;
  border-radius: 50%;
  background: linear-gradient(135deg, #D4A373 0%, #b58658 100%);
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  font-weight: 600;
}

.related-skill-city {
  margin-left: auto;
  padding: 2px 8px;
  background: rgba(133, 127, 121, 0.15);
  border-radius: 8px;
  font-size: 12px;
}

.related-skill-provide,
.related-skill-want {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-bottom: 6px;
}

.related-skill-label {
  font-size: 13px;
  color: #857F79;
  flex-shrink: 0;
}

.related-skill-tag {
  padding: 3px 10px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 500;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  max-width: 150px;
}

.related-skill-tag.provide {
  background: rgba(212, 163, 115, 0.15);
  color: #D4A373;
}

.related-skill-tag.want {
  background: rgba(239, 118, 118, 0.15);
  color: #EF7676;
}

.related-skill-desc {
  font-size: 13px;
  color: #666;
  line-height: 1.5;
  margin: 8px 0 0 0;
  height: 60px;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
}

/* Dialog 新拟态样式 */
:deep(.neumorphic-dialog) {
  background: rgba(235, 229, 223, 0.85) !important;
  backdrop-filter: blur(8px);
}

:deep(.neumorphic-dialog .el-dialog) {
  background: #EBE5DF !important;
  border-radius: 24px !important;
  box-shadow: 8px 8px 16px #cdc7c0, -8px -8px 16px #ffffff !important;
  border: 1px solid rgba(255, 255, 255, 0.3);
}

:deep(.neumorphic-dialog .el-dialog__header) {
  padding: 24px 28px 16px;
  border-bottom: 1px solid rgba(205, 199, 192, 0.3);
  margin: 0;
}

:deep(.neumorphic-dialog .el-dialog__headerbtn) {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  background: #EBE5DF;
  box-shadow: 3px 3px 6px #cdc7c0, -3px -3px 6px #ffffff;
  transition: all 0.3s ease;
}

:deep(.neumorphic-dialog .el-dialog__headerbtn:hover) {
  box-shadow: inset 2px 2px 4px #cdc7c0, inset -2px -2px 4px #ffffff;
}

:deep(.neumorphic-dialog .el-dialog__headerbtn .el-dialog__close) {
  color: #857F79 !important;
  font-size: 16px;
}

:deep(.neumorphic-dialog .el-dialog__title) {
  color: #4A4238 !important;
  font-size: 18px;
  font-weight: 600;
}

:deep(.neumorphic-dialog .el-dialog__body) {
  padding: 24px 28px;
}

:deep(.neumorphic-dialog .el-dialog__footer) {
  padding: 16px 28px 24px;
  border-top: 1px solid rgba(205, 199, 192, 0.3);
}

:deep(.neumorphic-dialog .dialog-footer) {
  display: flex;
  gap: 16px;
  justify-content: flex-end;
}

:deep(.neumorphic-dialog .el-form-item__label) {
  color: #4A4238 !important;
  font-weight: 500;
}

:deep(.neumorphic-dialog .el-input__wrapper),
:deep(.neumorphic-dialog .el-textarea__inner) {
  background: #EBE5DF !important;
  box-shadow: inset 4px 4px 8px #cdc7c0, inset -4px -4px 8px #ffffff !important;
  border: none !important;
  border-radius: 16px !important;
  padding: 12px 16px !important;
}

:deep(.neumorphic-dialog .el-textarea__inner) {
  min-height: 120px !important;
  font-size: 14px !important;
  color: #4A4238 !important;
}

:deep(.neumorphic-dialog .el-textarea__inner::placeholder) {
  color: #A6A09A !important;
}

:deep(.neumorphic-dialog .el-textarea__inner:focus) {
  box-shadow: inset 6px 6px 12px #cdc7c0, inset -6px -6px 12px #ffffff !important;
}

:deep(.neumorphic-dialog .el-rate__icon) {
  color: #d4c8b8 !important;
}

:deep(.neumorphic-dialog .el-rate__icon.is-active) {
  color: #D4A373 !important;
}

:deep(.neumorphic-dialog .el-rate__text) {
  color: #D4A373 !important;
}

/* 响应式 */
@media (max-width: 900px) {
  .skill-content {
    grid-template-columns: 1fr;
  }

  .user-info {
    flex-direction: column;
    align-items: flex-start;
  }

  .user-actions {
    width: 100%;
  }

  .related-skills {
    grid-template-columns: 1fr;
  }

  .neumorphic-card {
    padding: 20px;
  }
}

@media (max-width: 576px) {
  .skill-detail-container {
    padding: 16px 12px;
  }

  .skill-title {
    font-size: 22px;
  }

  .skill-meta {
    flex-wrap: wrap;
    gap: 12px;
  }
}
</style>