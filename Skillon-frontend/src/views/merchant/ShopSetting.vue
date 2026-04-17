<template>
  <div class="shop-setting">
    <el-card shadow="hover">
      <template #header>
        <h2 class="text-xl font-bold">店铺设置</h2>
      </template>
      <el-tabs v-model="activeTab" class="mt-4">
        <el-tab-pane label="基本信息" name="basic">
          <el-form :model="merchantForm" label-width="120px" class="mt-4">
            <el-form-item label="店铺名称">
              <el-input v-model="merchantForm.merchantName" placeholder="请输入店铺名称" />
            </el-form-item>
            <el-form-item label="店铺描述">
              <el-input v-model="merchantForm.description" type="textarea" placeholder="请输入店铺描述" :rows="4" />
            </el-form-item>
            <el-form-item label="店铺地址">
              <el-input v-model="merchantForm.address" placeholder="请输入店铺地址" />
            </el-form-item>
            <el-form-item label="联系人">
              <el-input v-model="merchantForm.contactName" placeholder="请输入联系人" />
            </el-form-item>
            <el-form-item label="联系电话">
              <el-input v-model="merchantForm.contactPhone" placeholder="请输入联系电话" />
            </el-form-item>
            <el-form-item label="联系邮箱">
              <el-input v-model="merchantForm.contactEmail" type="email" placeholder="请输入联系邮箱" />
            </el-form-item>
            <el-form-item label="店铺Logo">
              <el-upload
                class="avatar-uploader"
                :http-request="uploadLogo"
                :show-file-list="false"
                :before-upload="beforeLogoUpload"
              >
                <img v-if="merchantForm.logo" :src="merchantForm.logo" class="avatar" />
                <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
              </el-upload>
              <div class="mt-2 text-gray-500">建议尺寸：200x200px</div>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="saveBasicInfo">保存基本信息</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>
        <el-tab-pane label="营业时间" name="hours">
          <el-form :model="businessHoursForm" label-width="120px" class="mt-4">
            <div v-for="(day, index) in businessHoursForm.days" :key="index" class="mb-4">
              <el-form-item :label="day.name">
                <div class="flex gap-4">
                  <el-time-picker
                    v-model="day.startTime"
                    format="HH:mm"
                    value-format="HH:mm"
                    placeholder="开始时间"
                  />
                  <span class="text-gray-500">至</span>
                  <el-time-picker
                    v-model="day.endTime"
                    format="HH:mm"
                    value-format="HH:mm"
                    placeholder="结束时间"
                  />
                  <el-switch v-model="day.isOpen" active-text="营业" inactive-text="休息" />
                </div>
              </el-form-item>
            </div>
            <el-form-item>
              <el-button type="primary" @click="saveBusinessHours">保存营业时间</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>
        <el-tab-pane label="店铺公告" name="announcement">
          <el-form :model="announcementForm" label-width="120px" class="mt-4">
            <el-form-item label="公告内容">
              <el-input v-model="announcementForm.content" type="textarea" placeholder="请输入店铺公告" :rows="6" />
            </el-form-item>
            <el-form-item label="是否显示">
              <el-switch v-model="announcementForm.isVisible" active-text="显示" inactive-text="隐藏" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="saveAnnouncement">保存公告</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, reactive } from 'vue';
import { Plus } from '@element-plus/icons-vue';
import { merchantApi } from '../../api/merchant';
import { ElMessage } from 'element-plus';
import request from '../../api/request';

// 状态管理
const activeTab = ref('basic');
const merchantForm = reactive({
  id: 0,
  merchantName: '',
  description: '',
  address: '',
  contactName: '',
  contactPhone: '',
  contactEmail: '',
  logo: ''
});

const businessHoursForm = reactive({
  days: [
    { name: '周一', startTime: '09:00', endTime: '18:00', isOpen: true },
    { name: '周二', startTime: '09:00', endTime: '18:00', isOpen: true },
    { name: '周三', startTime: '09:00', endTime: '18:00', isOpen: true },
    { name: '周四', startTime: '09:00', endTime: '18:00', isOpen: true },
    { name: '周五', startTime: '09:00', endTime: '18:00', isOpen: true },
    { name: '周六', startTime: '10:00', endTime: '16:00', isOpen: true },
    { name: '周日', startTime: '10:00', endTime: '16:00', isOpen: false }
  ]
});

const announcementForm = reactive({
  content: '',
  isVisible: true
});

// 方法
const loadMerchantInfo = async () => {
  try {
    const userId = localStorage.getItem('userId');
    console.log('店铺设置 - localStorage userId:', userId);
    console.log('店铺设置 - localStorage数据:', localStorage);
    if (!userId) {
      ElMessage.error('用户未登录');
      return;
    }

    const response = await merchantApi.getMerchantByUserId(Number(userId));
    console.log('店铺设置 - API响应:', response);
    console.log('店铺设置 - response.data:', response.data);
    console.log('店铺设置 - response.data.data:', response.data?.data);

    // 正确处理响应数据
    let merchant = response.data?.data || response.data;
    console.log('店铺设置 - 解析后的merchant:', merchant);

    if (merchant) {
      merchantForm.id = merchant.id || 0;
      merchantForm.merchantName = merchant.merchantName || merchant.merchant_name || '';
      merchantForm.description = merchant.description || '';
      merchantForm.address = merchant.address || '';
      merchantForm.contactName = merchant.contactName || merchant.contact_name || '';
      merchantForm.contactPhone = merchant.contactPhone || merchant.contact_phone || '';
      merchantForm.contactEmail = merchant.contactEmail || merchant.contact_email || '';
      merchantForm.logo = merchant.logo || '';

      console.log('店铺设置 - merchantForm:', merchantForm);

      // 加载营业时间
      if (merchant.businessHours) {
        try {
          const businessHours = typeof merchant.businessHours === 'string'
            ? JSON.parse(merchant.businessHours)
            : merchant.businessHours;
          if (Array.isArray(businessHours) && businessHours.length > 0) {
            businessHoursForm.days = businessHours;
          }
        } catch (e) {
          console.error('解析营业时间失败:', e);
        }
      }

      // 加载店铺公告
      if (merchant.announcement) {
        announcementForm.content = merchant.announcement;
        announcementForm.isVisible = true;
      }
    } else {
      console.warn('店铺设置 - 未获取到商家信息');
      ElMessage.warning('未找到商家信息，请先申请成为商家');
    }
  } catch (error) {
    console.error('获取店铺信息失败:', error);
    ElMessage.error('获取店铺信息失败，请检查网络连接');
  }
};

const saveBasicInfo = async () => {
  try {
    if (!merchantForm.merchantName) {
      ElMessage.warning('请输入店铺名称');
      return;
    }
    
    if (!merchantForm.id) {
      ElMessage.error('未获取到商家ID');
      return;
    }
    
    const response = await merchantApi.updateMerchant(merchantForm.id, {
      merchantName: merchantForm.merchantName,
      description: merchantForm.description,
      address: merchantForm.address,
      contactName: merchantForm.contactName,
      contactPhone: merchantForm.contactPhone,
      contactEmail: merchantForm.contactEmail,
      logo: merchantForm.logo
    });
    
    console.log('保存基本信息响应:', response);
    
    if (response.data) {
      ElMessage.success('保存成功');
    } else {
      ElMessage.error('保存失败');
    }
  } catch (error) {
    ElMessage.error('保存失败');
    console.error('保存基本信息失败:', error);
  }
};

const saveBusinessHours = async () => {
  try {
    if (!merchantForm.id) {
      ElMessage.error('未获取到商家ID');
      return;
    }
    
    const businessHours = JSON.stringify(businessHoursForm.days);
    console.log('保存营业时间数据:', businessHours);
    
    const response = await merchantApi.updateMerchant(merchantForm.id, {
      businessHours: businessHours
    });
    
    console.log('保存营业时间响应:', response);
    
    if (response.data) {
      ElMessage.success('保存成功');
    } else {
      ElMessage.error('保存失败');
    }
  } catch (error) {
    ElMessage.error('保存失败');
    console.error('保存营业时间失败:', error);
  }
};

const saveAnnouncement = async () => {
  try {
    if (!merchantForm.id) {
      ElMessage.error('未获取到商家ID');
      return;
    }
    
    const response = await merchantApi.updateMerchant(merchantForm.id, {
      announcement: announcementForm.isVisible ? announcementForm.content : ''
    });
    
    console.log('保存公告响应:', response);
    
    if (response.data) {
      ElMessage.success('保存成功');
    } else {
      ElMessage.error('保存失败');
    }
  } catch (error) {
    ElMessage.error('保存失败');
    console.error('保存公告失败:', error);
  }
};

const beforeLogoUpload = (file: File) => {
  const isJpgOrPng = file.type === 'image/jpeg' || file.type === 'image/png';
  const isLt2M = file.size / 1024 / 1024 < 2;
  
  if (!isJpgOrPng) {
    ElMessage.error('只能上传JPG或PNG图片');
    return false;
  }
  if (!isLt2M) {
    ElMessage.error('图片大小不能超过2MB');
    return false;
  }
  return true;
};

const uploadLogo = async (options: any) => {
  const { file } = options;
  const formData = new FormData();
  formData.append('file', file);
  
  try {
    const response = await request.post('/api/files/upload', formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    });
    
    if (response.data) {
      merchantForm.logo = response.data;
      options.onSuccess(response);
      ElMessage.success('Logo上传成功');
    } else {
      options.onError(response);
      ElMessage.error('Logo上传失败');
    }
  } catch (error) {
    console.error('上传Logo失败:', error);
    options.onError(error);
    ElMessage.error('Logo上传失败');
  }
};

// 生命周期
onMounted(() => {
  loadMerchantInfo();
});
</script>

<style scoped>
.shop-setting {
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

.gap-4 {
  gap: 16px;
}

.text-gray-500 {
  color: #606266;
}

.mt-2 {
  margin-top: 8px;
}

.avatar-uploader .el-upload {
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  transition: border-color .3s;
}

.avatar-uploader .el-upload:hover {
  border-color: #409EFF;
}

.avatar-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 100px;
  height: 100px;
  line-height: 100px;
  text-align: center;
}

.avatar {
  width: 100px;
  height: 100px;
  display: block;
}
</style>