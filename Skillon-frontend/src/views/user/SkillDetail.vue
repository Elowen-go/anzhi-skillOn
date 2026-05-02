<template>
  <div class="skill-detail-container">
    <el-breadcrumb separator="/" class="breadcrumb">
      <el-breadcrumb-item><router-link to="/user/home">首页</router-link></el-breadcrumb-item>
      <el-breadcrumb-item><router-link to="/user/skill-exchange">技能交换</router-link></el-breadcrumb-item>
      <el-breadcrumb-item>{{ skill.title }}</el-breadcrumb-item>
    </el-breadcrumb>

    <el-card class="skill-detail-card">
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
            <el-tag
              v-for="tag in skill.tags"
              :key="tag"
              size="small"
            >
              {{ tag }}
            </el-tag>
          </div>
          <h3>所在城市</h3>
          <p>{{ skill.city }}</p>
          <h3>学习类型</h3>
          <p>{{ skill.learnType }}</p>
        </div>
      </div>

      <div class="user-info-section">
        <h3>发布者信息</h3>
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
              <el-button v-if="skill.status === 1" type="info" @click="editSkill">
                编辑
              </el-button>
              <el-button v-if="skill.status === 1" type="danger" @click="deleteSkill">
                删除
              </el-button>
              <template v-if="hasAcceptedApplication">
                <el-button v-if="!skill.initiatorCompleted" type="success" @click="completeSkillExchange">
                  确认完成交换
                </el-button>
                <el-button v-else type="info" disabled>
                  已确认完成
                </el-button>
                <template v-if="skill.status === 2">
                  <el-button type="info" disabled>
                    技能交换进行中
                  </el-button>
                </template>
                <template v-else>
                  <template v-if="skill.status === 4">
                    <el-button type="success" disabled>
                      技能交换已评价
                    </el-button>
                  </template>
                  <template v-else-if="skill.status === 3">
                    <el-button type="success" disabled>
                      技能交换已完成
                    </el-button>
                    <el-button v-if="!hasEvaluated" type="primary" @click="showEvaluateDialog = true">
                      评价交换
                    </el-button>
                    <el-button v-else type="info" disabled>
                      已评价
                    </el-button>
                  </template>
                  <template v-else-if="Boolean(skill.initiatorCompleted) && !Boolean(skill.applicantCompleted)">
                    <el-button type="warning" disabled>
                      对方已确认，等待系统处理
                    </el-button>
                  </template>
                  <template v-else-if="!Boolean(skill.initiatorCompleted) && Boolean(skill.applicantCompleted)">
                    <el-button type="warning" disabled>
                      对方已确认，等待系统处理
                    </el-button>
                  </template>
                  <template v-else>
                    <el-button type="info" disabled>
                      等待对方确认完成
                    </el-button>
                  </template>
                </template>
              </template>
            </template>
            <template v-else>
              <el-button type="primary" @click="contactUser">
                <el-icon><ChatDotRound /></el-icon>
                联系对方
              </el-button>
              <el-button 
                :type="hasApplied ? 'info' : 'success'" 
                :disabled="hasApplied"
                @click="showApplyDialog = true"
              >
                <el-icon><RefreshLeft /></el-icon>
                {{ hasApplied ? '已申请交换' : '申请交换' }}
              </el-button>
              <template v-if="hasAcceptedApplication">
                <el-button v-if="!skill.applicantCompleted" type="success" @click="completeSkillExchange">
                  确认完成交换
                </el-button>
                <el-button v-else type="info" disabled>
                  已确认完成
                </el-button>
                <template v-if="skill.status === 4">
                  <el-button type="success" disabled>
                    技能交换已评价
                  </el-button>
                </template>
                <template v-else-if="skill.status === 3">
                  <el-button type="success" disabled>
                    技能交换已完成
                  </el-button>
                  <el-button v-if="!hasEvaluated" type="primary" @click="showEvaluateDialog = true">
                    评价交换
                  </el-button>
                  <el-button v-else type="info" disabled>
                    已评价
                  </el-button>
                </template>
                <template v-else-if="Boolean(skill.initiatorCompleted) && !Boolean(skill.applicantCompleted)">
                  <el-button type="warning" disabled>
                    对方已确认，等待系统处理
                  </el-button>
                </template>
                <template v-else-if="!Boolean(skill.initiatorCompleted) && Boolean(skill.applicantCompleted)">
                  <el-button type="warning" disabled>
                    对方已确认，等待系统处理
                  </el-button>
                </template>
                <template v-else>
                  <el-button type="info" disabled>
                    等待对方确认完成
                  </el-button>
                </template>
              </template>
            </template>
          </div>
          
          <!-- 申请交换对话框 -->
          <el-dialog
            v-model="showApplyDialog"
            title="申请技能交换"
            width="500px"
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
                <el-button @click="showApplyDialog = false">取消</el-button>
                <el-button type="primary" @click="submitApplication">提交申请</el-button>
              </span>
            </template>
          </el-dialog>
          
          <!-- 评价对话框 -->
          <el-dialog
            v-model="showEvaluateDialog"
            title="评价技能交换"
            width="500px"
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
                <el-button @click="showEvaluateDialog = false">取消</el-button>
                <el-button type="primary" @click="submitEvaluation">提交评价</el-button>
              </span>
            </template>
          </el-dialog>
        </div>
      </div>

      <div class="related-skills-section">
        <h3>相关技能</h3>
        <div class="related-skills">
          <div
            v-for="relatedSkill in relatedSkills"
            :key="relatedSkill.id"
            class="related-skill-card"
            @click="viewSkillDetail(relatedSkill.id)"
          >
            <div class="related-skill-image">
              <img
                :src="relatedSkill.coverImage ? getImageUrl(relatedSkill.coverImage) : getRelatedSkillImage(relatedSkill)"
                :alt="relatedSkill.title"
              />
            </div>
            <div class="related-skill-content">
              <div class="related-skill-category" v-if="relatedSkill.category">{{ relatedSkill.category }}</div>
              <h4 class="related-skill-title">{{ relatedSkill.title }}</h4>
              <p class="related-skill-desc">{{ relatedSkill.description }}</p>
              <div class="related-skill-meta">
                <span class="meta-item">
                  <el-icon><User /></el-icon>
                  {{ relatedSkill.username }}
                </span>
                <span class="meta-item">
                  <el-icon><Clock /></el-icon>
                  {{ relatedSkill.createdAt }}
                </span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script lang="ts" setup>
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ChatDotRound, RefreshLeft, User, Clock } from '@element-plus/icons-vue'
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
  createdAt: string;
  coverImage: string;
  category: string;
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
        createdAt: formatDate(item.createTime || item.createdAt || ''),
        coverImage: item.coverImage || item.skillImage || item.image || '',
        category: item.categoryName || item.category || ''
      }))
    } else if (response && response.records) {
      relatedSkills.value = response.records.map((item: any) => ({
        id: item.id || 0,
        title: item.title || item.skillTitle || '未知技能',
        description: item.description || item.skillDesc || '暂无描述',
        username: item.userName || item.username || '未知用户',
        createdAt: formatDate(item.createTime || item.createdAt || ''),
        coverImage: item.coverImage || item.skillImage || item.image || '',
        category: item.categoryName || item.category || ''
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
  padding: 20px;
  min-height: 100vh;
  background: linear-gradient(135deg, #f5f7fa 0%, #e8ecf1 50%, #f0f4f8 100%);
}

.breadcrumb {
  margin-bottom: 20px;
}

.skill-detail-card {
  margin-bottom: 30px;
}

.skill-detail-header {
  margin-bottom: 30px;
}

.skill-title {
  margin: 0 0 15px 0;
  font-size: 28px;
  font-weight: 600;
  color: var(--el-text-color-primary);
}

.skill-meta {
  display: flex;
  gap: 20px;
  font-size: 14px;
  color: var(--el-text-color-secondary);
}

.skill-content {
  display: grid;
  grid-template-columns: 1fr 2fr;
  gap: 30px;
  margin-bottom: 40px;
}

.skill-image {
  width: 100%;
  border-radius: 8px;
  overflow: hidden;
}

.skill-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.skill-description h3 {
  margin: 0 0 15px 0;
  font-size: 18px;
  font-weight: 600;
  color: var(--el-text-color-primary);
}

.skill-description p {
  margin: 0 0 30px 0;
  font-size: 16px;
  line-height: 1.6;
  color: var(--el-text-color-primary);
}

.skill-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-top: 10px;
}

.user-info-section {
  margin-bottom: 40px;
  padding-top: 30px;
  border-top: 1px solid var(--el-border-color);
}

.user-info-section h3 {
  margin: 0 0 20px 0;
  font-size: 18px;
  font-weight: 600;
  color: var(--el-text-color-primary);
}

.user-info {
  display: flex;
  align-items: center;
  gap: 30px;
  padding: 20px;
  background-color: var(--el-color-primary-light-9);
  border-radius: 8px;
}

.user-avatar {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  overflow: hidden;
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
  margin: 0 0 10px 0;
  font-size: 18px;
  font-weight: 600;
  color: var(--el-text-color-primary);
}

.user-level {
  margin: 0 0 10px 0;
  font-size: 14px;
  color: var(--el-text-color-secondary);
}

.user-skills {
  margin: 0;
  font-size: 14px;
  color: var(--el-text-color-secondary);
}

.user-actions {
  display: flex;
  gap: 10px;
}

.related-skills-section {
  padding-top: 30px;
  border-top: 1px solid var(--el-border-color);
}

.related-skills-section h3 {
  margin: 0 0 20px 0;
  font-size: 18px;
  font-weight: 600;
  color: var(--el-text-color-primary);
}

.related-skills {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 24px;
}

.related-skill-card {
  background: white;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  flex-direction: column;
}

.related-skill-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
}

.related-skill-image {
  width: 100%;
  height: 180px;
  overflow: hidden;
  flex-shrink: 0;
}

.related-skill-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s ease;
}

.related-skill-card:hover .related-skill-image img {
  transform: scale(1.05);
}

.related-skill-content {
  padding: 20px;
  flex: 1;
  display: flex;
  flex-direction: column;
}

.related-skill-category {
  display: inline-block;
  padding: 4px 12px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border-radius: 12px;
  font-size: 12px;
  margin-bottom: 12px;
  align-self: flex-start;
}

.related-skill-title {
  margin: 0 0 12px 0;
  font-size: 18px;
  font-weight: 600;
  color: var(--text-primary);
  line-height: 1.4;
}

.related-skill-desc {
  margin: 0 0 16px 0;
  font-size: 14px;
  line-height: 1.6;
  color: var(--text-secondary);
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.related-skill-meta {
  display: flex;
  justify-content: space-between;
  font-size: 13px;
  color: var(--text-tertiary);
  padding-top: 12px;
  border-top: 1px solid var(--border-color);
}

.related-skill-meta .meta-item {
  display: flex;
  align-items: center;
  gap: 4px;
}

@media (max-width: 768px) {
  .skill-content {
    grid-template-columns: 1fr;
  }
  
  .user-info {
    flex-direction: column;
    align-items: flex-start;
  }
  
  .user-actions {
    width: 100%;
    justify-content: space-between;
  }
  
  .related-skills {
    grid-template-columns: 1fr;
  }
}
</style>