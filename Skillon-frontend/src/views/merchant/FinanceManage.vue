<template>
  <div class="finance-manage">
    <el-card shadow="hover" class="mb-4">
      <template #header>
        <div class="flex justify-between items-center">
          <h2 class="text-xl font-bold">财务管理</h2>
          <el-button type="primary" @click="handleWithdrawal">
            <el-icon><Plus /></el-icon>
            提现申请
          </el-button>
        </div>
      </template>
      <div class="grid grid-cols-1 md:grid-cols-5 gap-4 mb-6">
        <el-card class="bg-blue-50 border-none">
          <div class="text-center">
            <p class="text-gray-500">当前余额</p>
            <p class="text-2xl font-bold text-blue-600">¥{{ balance }}</p>
          </div>
        </el-card>
        <el-card class="bg-orange-50 border-none">
          <div class="text-center">
            <p class="text-gray-500">冻结金额</p>
            <p class="text-2xl font-bold text-orange-600">¥{{ stats.frozenAmount || 0 }}</p>
          </div>
        </el-card>
        <el-card class="bg-green-50 border-none">
          <div class="text-center">
            <p class="text-gray-500">总收入</p>
            <p class="text-2xl font-bold text-green-600">¥{{ stats.totalIncome || 0 }}</p>
          </div>
        </el-card>
        <el-card class="bg-yellow-50 border-none">
          <div class="text-center">
            <p class="text-gray-500">总提现</p>
            <p class="text-2xl font-bold text-yellow-600">¥{{ stats.totalWithdrawal || 0 }}</p>
          </div>
        </el-card>
        <el-card class="bg-red-50 border-none">
          <div class="text-center">
            <p class="text-gray-500">总退款</p>
            <p class="text-2xl font-bold text-red-600">¥{{ stats.totalRefund || 0 }}</p>
          </div>
        </el-card>
      </div>
      
      <div class="mb-6">
        <h3 class="text-lg font-semibold mb-4">收入趋势</h3>
        <el-radio-group v-model="period" @change="getFinanceStats">
          <el-radio label="day">日</el-radio>
          <el-radio label="week">周</el-radio>
          <el-radio label="month">月</el-radio>
          <el-radio label="year">年</el-radio>
        </el-radio-group>
        <div class="mt-4" style="height: 300px;">
          <div ref="chartRef" style="width: 100%; height: 100%;"></div>
        </div>
      </div>
    </el-card>
    
    <el-card shadow="hover">
      <template #header>
        <div class="flex justify-between items-center">
          <h2 class="text-xl font-bold">财务记录</h2>
          <div class="flex gap-2">
            <el-select v-model="filter.type" placeholder="记录类型" clearable style="width: 120px;">
              <el-option label="收入" value="1" />
              <el-option label="提现" value="2" />
              <el-option label="退款" value="3" />
            </el-select>
            <el-select v-model="filter.status" placeholder="记录状态" clearable style="width: 120px;">
              <el-option label="待处理" value="1" />
              <el-option label="已完成" value="2" />
              <el-option label="失败" value="3" />
            </el-select>
          </div>
        </div>
      </template>
      <el-table :data="records" style="width: 100%">
        <el-table-column prop="id" label="记录ID" width="180" />
        <el-table-column label="类型" width="100">
          <template #default="scope">
            <el-tag :type="getTypeTagType(scope.row.type)">
              {{ getTypeText(scope.row.type) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="amount" label="金额" width="120">
          <template #default="scope">
            <span :class="scope.row.type === 1 ? 'text-green-600' : 'text-red-600'">
              {{ scope.row.type === 1 ? '+' : '-' }}¥{{ scope.row.amount }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="scope">
            <el-tag :type="getStatusTagType(scope.row.status)">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="orderNo" label="订单号" />
        <el-table-column prop="remark" label="备注" />
        <el-table-column prop="createTime" label="创建时间" width="180" />
      </el-table>
      <div class="mt-4 flex justify-center">
        <el-pagination
          v-model:current-page="pagination.current"
          v-model:page-size="pagination.size"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          :total="total"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>
    
    <!-- 提现申请对话框 -->
    <el-dialog v-model="withdrawalDialogVisible" title="提现申请">
      <el-form :model="withdrawalForm" label-width="120px">
        <el-form-item label="提现金额">
          <el-input-number v-model="withdrawalForm.amount" :min="10" :max="balance" :step="10" placeholder="请输入提现金额" />
          <div class="mt-2 text-gray-500">当前余额：¥{{ balance }}</div>
        </el-form-item>
        <el-form-item label="选择账户">
          <el-select 
            v-model="selectedAccountId" 
            placeholder="请选择提现账户" 
            clearable
            @change="handleSelectAccount"
            style="width: 100%;"
          >
            <el-option 
              v-for="account in withdrawalAccounts" 
              :key="account.id" 
              :label="`${account.bankName} - ${account.accountName} (${(account as any).accountNumber.slice(-4)})`" 
              :value="account.id"
            />
          </el-select>
          <div class="mt-1 text-gray-400 text-sm">选择已有账户或手动填写</div>
        </el-form-item>
        <el-form-item label="银行名称">
          <el-input v-model="withdrawalForm.bankName" placeholder="请输入银行名称" />
        </el-form-item>
        <el-form-item label="银行账号">
          <el-input v-model="withdrawalForm.bankAccount" placeholder="请输入银行账号" />
        </el-form-item>
        <el-form-item label="账户名称">
          <el-input v-model="withdrawalForm.accountName" placeholder="请输入账户名称" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="withdrawalForm.remark" type="textarea" placeholder="请输入备注" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="withdrawalDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitWithdrawal">提交</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed, watch } from 'vue';
import { Plus } from '@element-plus/icons-vue';
import * as echarts from 'echarts';
import financeApi from '../../api/finance';
import { withdrawalApi } from '../../api/withdrawal';
import { withdrawalAccountApi } from '../../api/payment';
import { merchantApi } from '../../api/merchant';
import { useUserStore } from '../../stores/user';
import type { WithdrawalAccount, FinanceStats } from '../../types';
import { ElMessage } from 'element-plus';

// 图表实例
const chartRef = ref<HTMLElement | null>(null);
let chartInstance: echarts.ECharts | null = null;

// 类型定义
interface FinanceRecord {
  id: string | number;
  type: number;
  amount: number;
  status: number;
  orderNo?: string;
  remark?: string;
  createTime: string;
}

// 状态管理
const balance = ref(0);
const stats = ref<FinanceStats>({});
const records = ref<FinanceRecord[]>([]);
const total = ref(0);
const period = ref('week');
const filter = ref({
  type: undefined,
  status: undefined
});
const pagination = ref({
  current: 1,
  size: 10
});
const withdrawalDialogVisible = ref(false);
const withdrawalForm = ref({
  amount: 0,
  bankName: '',
  bankAccount: '',
  accountName: '',
  remark: ''
});
const withdrawalAccounts = ref<WithdrawalAccount[]>([]);
const selectedAccountId = ref<number | null>(null);
const userStore = useUserStore();
const merchantId = ref<string | null>(null);

const loadMerchantContext = async () => {
  if (!userStore.user) {
    userStore.restoreState();
  }
  const userId = userStore.userId;
  if (!userId) {
    throw new Error('当前登录用户不存在');
  }
  const response = await merchantApi.getMerchantByUserId(String(userId)) as any;
  if (!response.data?.id) {
    throw new Error('当前用户尚未绑定商家');
  }
  merchantId.value = String(response.data.id);
};

// 图表配置
const chartOption = computed(() => {
  const trend = stats.value.incomeTrend || [];
  const xAxis = trend.map((item: { time: string }) => item.time);
  const series = trend.map((item: { income: number }) => item.income);
  
  return {
    tooltip: {
      trigger: 'axis',
      formatter: '{b}: ¥{c}'
    },
    xAxis: {
      type: 'category',
      data: xAxis
    },
    yAxis: {
      type: 'value',
      axisLabel: {
        formatter: '¥{value}'
      }
    },
    series: [{
      data: series,
      type: 'line',
      smooth: true,
      itemStyle: {
        color: '#409EFF'
      },
      areaStyle: {
        color: {
          type: 'linear',
          x: 0,
          y: 0,
          x2: 0,
          y2: 1,
          colorStops: [{
            offset: 0, color: 'rgba(64, 158, 255, 0.5)'
          }, {
            offset: 1, color: 'rgba(64, 158, 255, 0.1)'
          }]
        }
      }
    }]
  };
});

// 方法
const getMerchantBalance = async () => {
  try {
    if (!merchantId.value) return;
    const response = await financeApi.getMerchantBalance(merchantId.value) as any;
    balance.value = response.data || 0;
  } catch (error) {
    ElMessage.error('获取余额失败');
  }
};

// 初始化图表
const initChart = () => {
  if (chartRef.value) {
    chartInstance = echarts.init(chartRef.value);
    updateChart();
  }
};

// 更新图表
const updateChart = () => {
  if (chartInstance) {
    chartInstance.setOption(chartOption.value);
  }
};

// 监听stats变化，更新图表
watch(
  () => stats.value,
  () => {
    updateChart();
  },
  { deep: true }
);

const getFinanceStats = async () => {
  try {
    if (!merchantId.value) return;
    const response = await financeApi.getFinanceStats(merchantId.value, period.value) as any;
    stats.value = response.data || {};
  } catch (error) {
    ElMessage.error('获取财务统计失败');
  }
};

const getFinanceRecords = async () => {
  try {
    if (!merchantId.value) return;
    const response = await financeApi.getFinanceRecords(
      merchantId.value,
      pagination.value.current,
      pagination.value.size,
      filter.value.type,
      filter.value.status
    ) as any;
    records.value = response.data?.records || [];
    total.value = Number(response.data?.total || 0);
  } catch (error) {
    ElMessage.error('获取财务记录失败');
  }
};

const handleSizeChange = (size: number) => {
  pagination.value.size = size;
  getFinanceRecords();
};

const handleCurrentChange = (current: number) => {
  pagination.value.current = current;
  getFinanceRecords();
};

// 加载提现账户列表
const loadWithdrawalAccounts = async () => {
  try {
    const response = await withdrawalAccountApi.getWithdrawalAccounts() as any;
    withdrawalAccounts.value = response.data || [];
  } catch (error) {
    ElMessage.error('加载提现账户失败，请稍后重试');
  }
};

// 选择账户时填充表单
const handleSelectAccount = (accountId: number | null) => {
  selectedAccountId.value = accountId;
  if (accountId) {
    const account = withdrawalAccounts.value.find((a: WithdrawalAccount) => a.id === accountId);
    if (account) {
      // 后端字段映射：accountNumber -> bankAccount
      withdrawalForm.value.bankName = account.bankName;
      withdrawalForm.value.bankAccount = (account as any).accountNumber;
      withdrawalForm.value.accountName = account.accountName;
    }
  } else {
    withdrawalForm.value.bankName = '';
    withdrawalForm.value.bankAccount = '';
    withdrawalForm.value.accountName = '';
  }
};

const handleWithdrawal = async () => {
  withdrawalForm.value = {
    amount: 0,
    bankName: '',
    bankAccount: '',
    accountName: '',
    remark: ''
  };
  selectedAccountId.value = null;
  await loadWithdrawalAccounts();
  withdrawalDialogVisible.value = true;
};

const submitWithdrawal = async () => {
  if (!withdrawalForm.value.amount) {
    ElMessage.warning('请输入提现金额');
    return;
  }
  
  if (withdrawalForm.value.amount > balance.value) {
    ElMessage.warning('提现金额不能大于当前余额');
    return;
  }
  
  if (!withdrawalForm.value.bankName) {
    ElMessage.warning('请输入银行名称');
    return;
  }
  
  if (!withdrawalForm.value.bankAccount) {
    ElMessage.warning('请输入银行账号');
    return;
  }
  
  if (!withdrawalForm.value.accountName) {
    ElMessage.warning('请输入账户名称');
    return;
  }
  
  try {
    if (!merchantId.value) return;
    await withdrawalApi.submitWithdrawalApply({
      merchantId: merchantId.value,
      amount: withdrawalForm.value.amount,
      bankName: withdrawalForm.value.bankName,
      bankAccount: withdrawalForm.value.bankAccount,
      accountName: withdrawalForm.value.accountName,
      remark: withdrawalForm.value.remark || ''
    });
    ElMessage.success('提现申请提交成功');
    withdrawalDialogVisible.value = false;
    getMerchantBalance();
    getFinanceRecords();
  } catch (error) {
    ElMessage.error('提现申请失败，请稍后重试');
  }
};

const getTypeText = (type: number) => {
  switch (type) {
    case 1: return '收入';
    case 2: return '提现';
    case 3: return '退款';
    default: return '未知';
  }
};

const getTypeTagType = (type: number) => {
  switch (type) {
    case 1: return 'success';
    case 2: return 'warning';
    case 3: return 'danger';
    default: return 'info';
  }
};

const getStatusText = (status: number) => {
  switch (status) {
    case 1: return '待处理';
    case 2: return '已完成';
    case 3: return '失败';
    default: return '未知';
  }
};

const getStatusTagType = (status: number) => {
  switch (status) {
    case 1: return 'warning';
    case 2: return 'success';
    case 3: return 'danger';
    default: return 'info';
  }
};

// 生命周期
onMounted(async () => {
  try {
    await loadMerchantContext();
    await Promise.all([getMerchantBalance(), getFinanceStats(), getFinanceRecords()]);
  // 初始化图表
  setTimeout(() => {
    initChart();
    }, 100);
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '加载商家财务信息失败');
  }
});
</script>

<style scoped>
.finance-manage {
  padding: 20px;
}

.mb-4 {
  margin-bottom: 20px;
}

.mb-6 {
  margin-bottom: 30px;
}

.grid {
  display: grid;
}

.grid-cols-1 {
  grid-template-columns: repeat(1, minmax(0, 1fr));
}

.md\:grid-cols-4 {
  grid-template-columns: repeat(4, minmax(0, 1fr));
}

.gap-4 {
  gap: 16px;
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

.text-center {
  text-align: center;
}

.text-xl {
  font-size: 20px;
}

.font-bold {
  font-weight: 700;
}

.text-lg {
  font-size: 18px;
}

.font-semibold {
  font-weight: 600;
}

.text-gray-500 {
  color: #606266;
}

.text-blue-600 {
  color: #1E88E5;
}

.text-green-600 {
  color: #4CAF50;
}

.text-yellow-600 {
  color: #FF9800;
}

.text-red-600 {
  color: #F44336;
}

.bg-blue-50 {
  background-color: #E3F2FD;
}

.bg-green-50 {
  background-color: #E8F5E8;
}

.bg-yellow-50 {
  background-color: #FFF8E1;
}

.bg-red-50 {
  background-color: #FFEBEE;
}

.border-none {
  border: none;
}

.mt-2 {
  margin-top: 8px;
}

.mt-4 {
  margin-top: 16px;
}

.justify-center {
  justify-content: center;
}

.gap-2 {
  gap: 8px;
}
</style>
