<template>
  <div class="marketing-tool">
    <el-card shadow="hover">
      <template #header>
        <h2 class="text-xl font-bold">营销工具</h2>
      </template>
      <el-tabs v-model="activeTab" class="mt-4">
        <el-tab-pane label="优惠券管理" name="coupon">
          <div class="flex justify-between items-center mb-4">
            <div></div>
            <el-button type="primary" @click="handleCreateCoupon">
              <el-icon><Plus /></el-icon>
              创建优惠券
            </el-button>
          </div>
          <el-table :data="coupons" style="width: 100%">
            <el-table-column prop="id" label="优惠券ID" width="120" />
            <el-table-column prop="name" label="优惠券名称" />
            <el-table-column prop="code" label="优惠券码" />
            <el-table-column label="类型" width="100">
              <template #default="scope">
                <el-tag :type="scope.row.type === 1 ? 'success' : 'warning'">
                  {{ scope.row.type === 1 ? '满减券' : '折扣券' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="value" label="优惠金额/折扣" width="150">
              <template #default="scope">
                {{ scope.row.type === 1 ? '¥' + scope.row.value : scope.row.value * 10 + '折' }}
              </template>
            </el-table-column>
            <el-table-column prop="minOrderAmount" label="最低订单金额" width="120">
              <template #default="scope">
                ¥{{ scope.row.minOrderAmount }}
              </template>
            </el-table-column>
            <el-table-column prop="quantity" label="发放数量" width="100" />
            <el-table-column prop="usedQuantity" label="已使用" width="100" />
            <el-table-column label="状态" width="100">
              <template #default="scope">
                <el-tag :type="getStatusTagType(scope.row.status)">
                  {{ getStatusText(scope.row.status) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="startTime" label="开始时间" width="180" />
            <el-table-column prop="endTime" label="结束时间" width="180" />
            <el-table-column label="操作" width="150">
              <template #default="scope">
                <el-button size="small" @click="handleEditCoupon(scope.row)">编辑</el-button>
                <el-button size="small" type="danger" @click="handleDeleteCoupon(scope.row.id)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>
        <!-- 促销活动tab暂时隐藏，方便以后恢复
        <el-tab-pane label="促销活动" name="promotion">
          <div class="flex justify-between items-center mb-4">
            <div></div>
            <el-button type="primary" @click="handleCreatePromotion">
              <el-icon><Plus /></el-icon>
              创建促销活动
            </el-button>
          </div>
          <el-table :data="promotions" style="width: 100%">
            <el-table-column prop="id" label="活动ID" width="120" />
            <el-table-column prop="name" label="活动名称" />
            <el-table-column prop="description" label="活动描述" />
            <el-table-column label="类型" width="100">
              <template #default="scope">
                <el-tag :type="getPromotionTypeTagType(scope.row.type)">
                  {{ getPromotionTypeText(scope.row.type) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="discount" label="折扣" width="100">
              <template #default="scope">
                {{ scope.row.discount * 10 }}折
              </template>
            </el-table-column>
            <el-table-column prop="minSpend" label="最低消费" width="100">
              <template #default="scope">
                ¥{{ scope.row.minSpend }}
              </template>
            </el-table-column>
            <el-table-column label="状态" width="100">
              <template #default="scope">
                <el-tag :type="getStatusTagType(scope.row.status)">
                  {{ getStatusText(scope.row.status) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="startTime" label="开始时间" width="180" />
            <el-table-column prop="endTime" label="结束时间" width="180" />
            <el-table-column label="操作" width="150">
              <template #default="scope">
                <el-button size="small" @click="handleEditPromotion(scope.row)">编辑</el-button>
                <el-button size="small" type="danger" @click="handleDeletePromotion(scope.row.id)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>
        -->
      </el-tabs>
    </el-card>
    
    <!-- 优惠券创建/编辑对话框 -->
    <el-dialog v-model="couponDialogVisible" :title="couponForm.id ? '编辑优惠券' : '创建优惠券'">
      <el-form :model="couponForm" label-width="120px">
        <el-form-item label="优惠券名称">
          <el-input v-model="couponForm.name" placeholder="请输入优惠券名称" />
        </el-form-item>
        <el-form-item label="优惠券码">
          <el-input v-model="couponForm.code" placeholder="请输入优惠券码" />
        </el-form-item>
        <el-form-item label="优惠券类型">
          <el-radio-group v-model="couponForm.type">
            <el-radio label="1">满减券</el-radio>
            <el-radio label="2">折扣券</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="优惠金额/折扣">
          <el-input v-model="couponForm.value" placeholder="请输入优惠金额或折扣" />
          <div class="mt-2 text-gray-500">
            {{ couponForm.type === 1 ? '满减券请输入金额，例如：10' : '折扣券请输入折扣比例，例如：0.9（9折）' }}
          </div>
        </el-form-item>
        <el-form-item label="最低订单金额">
          <el-input v-model="couponForm.minOrderAmount" placeholder="请输入最低订单金额" />
        </el-form-item>
        <el-form-item label="发放数量">
          <el-input v-model="couponForm.quantity" type="number" placeholder="请输入发放数量" />
        </el-form-item>
        <el-form-item label="开始时间">
          <el-date-picker v-model="couponForm.startTime" type="datetime" placeholder="选择开始时间" />
        </el-form-item>
        <el-form-item label="结束时间">
          <el-date-picker v-model="couponForm.endTime" type="datetime" placeholder="选择结束时间" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="couponDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitCoupon">提交</el-button>
        </span>
      </template>
    </el-dialog>
    
    <!-- 促销活动创建/编辑对话框 -->
    <el-dialog v-model="promotionDialogVisible" :title="promotionForm.id ? '编辑促销活动' : '创建促销活动'" width="800px">
      <el-form :model="promotionForm" label-width="120px">
        <el-form-item label="活动名称">
          <el-input v-model="promotionForm.name" placeholder="请输入活动名称" />
        </el-form-item>
        <el-form-item label="活动描述">
          <el-input v-model="promotionForm.description" type="textarea" placeholder="请输入活动描述" :rows="4" />
        </el-form-item>
        <el-form-item label="活动类型">
          <el-radio-group v-model="promotionForm.type">
            <el-radio label="1">限时折扣</el-radio>
            <el-radio label="2">买一送一</el-radio>
            <el-radio label="3">满减</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="折扣比例">
          <el-input v-model="promotionForm.discount" placeholder="请输入折扣比例，例如：0.9（9折）" />
        </el-form-item>
        <el-form-item label="最低消费">
          <el-input v-model="promotionForm.minSpend" placeholder="请输入最低消费" />
        </el-form-item>
        <el-form-item label="最大折扣金额">
          <el-input v-model="promotionForm.maxDiscount" placeholder="请输入最大折扣金额" />
        </el-form-item>
        <el-form-item label="开始时间">
          <el-date-picker v-model="promotionForm.startTime" type="datetime" placeholder="选择开始时间" />
        </el-form-item>
        <el-form-item label="结束时间">
          <el-date-picker v-model="promotionForm.endTime" type="datetime" placeholder="选择结束时间" />
        </el-form-item>
        <el-form-item label="关联服务">
          <el-select v-model="selectedServiceIds" multiple placeholder="请选择关联服务">
            <el-option v-for="service in services" :key="service.id" :label="service.title" :value="service.id" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="promotionDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitPromotion">提交</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, reactive } from 'vue';
import { Plus } from '@element-plus/icons-vue';
import { marketingApi } from '../../api/marketing';
import { serviceApi } from '../../api/service';
import { merchantApi } from '../../api/merchant';
import { ElMessage } from 'element-plus';

// 类型定义
interface Service {
  id: number;
  title: string;
  description: string;
  price: number;
  merchantId: number;
  status: number;
}

// 状态管理
const activeTab = ref('coupon');
const coupons = ref([]);
const promotions = ref([]);
const services = ref<Service[]>([]);
const selectedServiceIds = ref<number[]>([]);
const currentMerchantId = ref<number | null>(null);

// 优惠券表单
const couponDialogVisible = ref(false);
const couponForm = reactive({
  id: 0,
  merchantId: 0,
  name: '',
  code: '',
  type: 1,
  value: 0,
  minOrderAmount: 0,
  quantity: 0,
  startTime: '',
  endTime: ''
});

// 促销活动表单
const promotionDialogVisible = ref(false);
const promotionForm = reactive({
  id: 0,
  merchantId: 0,
  name: '',
  description: '',
  type: 1,
  discount: 0.9,
  minSpend: 0,
  maxDiscount: 0,
  startTime: '',
  endTime: ''
});

// 方法
const loadMerchantId = () => {
  return currentMerchantId.value;
};

const initializeMerchantId = async () => {
  const userId = localStorage.getItem('userId');
  if (!userId) {
    ElMessage.error('用户未登录');
    return null;
  }
  
  try {
    // 根据用户ID获取商家信息
    const response = await merchantApi.getMerchantByUserId(Number(userId)) as any;
    console.log('商家信息响应:', response);
    
    let merchantData = response.data;
    if (merchantData?.data) {
      merchantData = merchantData.data;
    }
    
    if (merchantData && merchantData.id) {
      currentMerchantId.value = merchantData.id;
      console.log('成功获取商家ID:', merchantData.id);
      return merchantData.id;
    }
    
    ElMessage.error('该用户没有关联的商家信息，请使用商家账号登录');
    return null;
  } catch (error) {
    console.error('获取商家信息失败:', error);
    ElMessage.error('获取商家信息失败，请检查是否已登录商家账号');
    return null;
  }
};

const loadCoupons = async () => {
  try {
    const merchantId = loadMerchantId();
    if (!merchantId) return;
    
    const response = await marketingApi.coupon.getCouponsByMerchantId(merchantId);
    console.log('优惠券列表响应:', response);
    
    let data = response.data;
    if (data?.data) {
      data = data.data;
    }
    coupons.value = data || [];
  } catch (error: any) {
    console.error('获取优惠券列表失败:', error);
    ElMessage.error(error?.message || '获取优惠券列表失败');
  }
};

const loadPromotions = async () => {
  try {
    const merchantId = loadMerchantId();
    if (!merchantId) return;
    
    const response = await marketingApi.promotion.getPromotionsByMerchantId(merchantId);
    console.log('促销活动列表响应:', response);
    
    let data = response.data;
    if (data?.data) {
      data = data.data;
    }
    promotions.value = data || [];
  } catch (error: any) {
    console.error('获取促销活动列表失败:', error);
    ElMessage.error(error?.message || '获取促销活动列表失败');
  }
};

const loadServices = async () => {
  try {
    const merchantId = loadMerchantId();
    if (!merchantId) return;
    
    const response = await serviceApi.getServicesByMerchantId(merchantId);
    console.log('服务列表响应:', response);
    
    let data = response.data;
    if (data?.data) {
      data = data.data;
    }
    services.value = data || [];
  } catch (error: any) {
    console.error('获取服务列表失败:', error);
    ElMessage.error(error?.message || '获取服务列表失败');
  }
};

const handleCreateCoupon = async () => {
  const merchantId = loadMerchantId();
  if (!merchantId) {
    ElMessage.error('商家信息未加载');
    return;
  }
  
  couponForm.id = 0;
  couponForm.merchantId = merchantId;
  couponForm.name = '';
  couponForm.code = '';
  couponForm.type = 1;
  couponForm.value = 0;
  couponForm.minOrderAmount = 0;
  couponForm.quantity = 0;
  couponForm.startTime = '';
  couponForm.endTime = '';
  
  couponDialogVisible.value = true;
};

const handleEditCoupon = (coupon: any) => {
  Object.assign(couponForm, coupon);
  couponDialogVisible.value = true;
};

const submitCoupon = async () => {
  try {
    if (!couponForm.name || !couponForm.code || !couponForm.value || !couponForm.quantity) {
      ElMessage.warning('请填写完整的优惠券信息');
      return;
    }
    
    console.log('提交的优惠券数据:', couponForm);
    
    let response;
    if (couponForm.id) {
      // 更新优惠券
      response = await marketingApi.coupon.updateCoupon(couponForm.id, couponForm);
    } else {
      // 创建优惠券
      response = await marketingApi.coupon.createCoupon(couponForm);
    }
    
    console.log('优惠券操作响应:', response);
    
    if (response.code === 200 || response.data?.success) {
      ElMessage.success(couponForm.id ? '更新成功' : '创建成功');
      couponDialogVisible.value = false;
      loadCoupons();
    } else {
      ElMessage.error(response.message || '操作失败');
    }
  } catch (error: any) {
    console.error('优惠券操作失败:', error);
    ElMessage.error(error?.message || '操作失败，请稍后重试');
  }
};

const handleDeleteCoupon = async (couponId: number) => {
  try {
    const response = await marketingApi.coupon.deleteCoupon(couponId);
    if (response.code === 200 || response.data?.success) {
      ElMessage.success('删除成功');
      loadCoupons();
    } else {
      ElMessage.error(response.message || '删除失败');
    }
  } catch (error: any) {
    console.error('删除优惠券失败:', error);
    ElMessage.error(error?.message || '删除失败，请稍后重试');
  }
};

const _handleCreatePromotion = () => {
  const merchantId = loadMerchantId();
  if (!merchantId) return;
  
  promotionForm.id = 0;
  promotionForm.merchantId = merchantId;
  promotionForm.name = '';
  promotionForm.description = '';
  promotionForm.type = 1;
  promotionForm.discount = 0.9;
  promotionForm.minSpend = 0;
  promotionForm.maxDiscount = 0;
  promotionForm.startTime = '';
  promotionForm.endTime = '';
  selectedServiceIds.value = [];
  
  promotionDialogVisible.value = true;
};

const handleEditPromotion = async (promotion: any) => {
  Object.assign(promotionForm, promotion);
  
  // 加载关联的服务
  try {
    const response = await marketingApi.promotion.getServiceIdsByPromotionId(promotion.id);
    selectedServiceIds.value = response.data.data;
  } catch (error) {
    console.error('获取关联服务失败:', error);
  }
  
  promotionDialogVisible.value = true;
};

const submitPromotion = async () => {
  try {
    if (!promotionForm.name || !promotionForm.description || !promotionForm.discount) {
      ElMessage.warning('请填写完整的促销活动信息');
      return;
    }
    
    console.log('提交的促销活动数据:', promotionForm);
    
    let response;
    if (promotionForm.id) {
      // 更新促销活动
      response = await marketingApi.promotion.updatePromotion(promotionForm.id, promotionForm, selectedServiceIds.value);
    } else {
      // 创建促销活动
      response = await marketingApi.promotion.createPromotion(promotionForm, selectedServiceIds.value);
    }
    
    console.log('促销活动操作响应:', response);
    
    if (response.code === 200 || response.data?.success) {
      ElMessage.success(promotionForm.id ? '更新成功' : '创建成功');
      promotionDialogVisible.value = false;
      loadPromotions();
    } else {
      ElMessage.error(response.message || '操作失败');
    }
  } catch (error: any) {
    console.error('促销活动操作失败:', error);
    ElMessage.error(error?.message || '操作失败，请稍后重试');
  }
};

const handleDeletePromotion = async (promotionId: number) => {
  try {
    const response = await marketingApi.promotion.deletePromotion(promotionId);
    if (response.code === 200 || response.data?.success) {
      ElMessage.success('删除成功');
      loadPromotions();
    } else {
      ElMessage.error(response.message || '删除失败');
    }
  } catch (error: any) {
    console.error('删除促销活动失败:', error);
    ElMessage.error(error?.message || '删除失败，请稍后重试');
  }
};

const getStatusText = (status: number) => {
  switch (status) {
    case 1: return '未开始';
    case 2: return '进行中';
    case 3: return '已结束';
    default: return '未知';
  }
};

const getStatusTagType = (status: number) => {
  switch (status) {
    case 1: return 'warning';
    case 2: return 'success';
    case 3: return 'info';
    default: return 'info';
  }
};

const getPromotionTypeText = (type: number) => {
  switch (type) {
    case 1: return '限时折扣';
    case 2: return '买一送一';
    case 3: return '满减';
    default: return '未知';
  }
};

const getPromotionTypeTagType = (type: number) => {
  switch (type) {
    case 1: return 'success';
    case 2: return 'warning';
    case 3: return 'danger';
    default: return 'info';
  }
};

// 生命周期
onMounted(async () => {
  await initializeMerchantId();
  loadCoupons();
  loadPromotions();
  loadServices();
});
</script>

<style scoped>
.marketing-tool {
  padding: 20px;
}

.text-xl {
  font-size: 20px;
}

.font-bold {
  font-weight: 700;
}

.mt-4 {
  margin-top: 16px;
}

.mb-4 {
  margin-bottom: 16px;
}

.flex {
  display: flex;
}

.justify-between {
  justify-content: space-between;
}

.items-center {
  align-items: center;
}

.text-gray-500 {
  color: #606266;
}

.mt-2 {
  margin-top: 8px;
}
</style>