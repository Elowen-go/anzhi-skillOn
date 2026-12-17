<template>
  <div class="refund-manage">
    <div class="page-heading">
      <div>
        <h1>售后管理</h1>
        <p>查看用户的退款申请并提交处理意见，退款结果由平台管理员最终审核。</p>
      </div>
      <el-tag type="warning">待反馈 {{ pendingCount }}</el-tag>
    </div>

    <el-card shadow="never">
      <el-table :data="refunds" v-loading="loading" empty-text="暂无售后申请">
        <el-table-column prop="orderNo" label="订单号" min-width="170" />
        <el-table-column prop="serviceName" label="服务" min-width="160" show-overflow-tooltip />
        <el-table-column prop="customerName" label="用户" width="120" />
        <el-table-column label="金额" width="110">
          <template #default="{ row }">¥{{ Number(row.orderAmount || 0).toFixed(2) }}</template>
        </el-table-column>
        <el-table-column label="退款原因" min-width="200" show-overflow-tooltip>
          <template #default="{ row }">{{ row.reason }}</template>
        </el-table-column>
        <el-table-column label="状态" width="130">
          <template #default="{ row }">
            <el-tag :type="row.status !== 0 ? (row.status === 1 ? 'success' : 'info') : (row.merchantStatus === 0 ? 'warning' : 'primary')">
              {{ getRefundStatus(row) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="190" fixed="right">
          <template #default="{ row }">
            <template v-if="row.status === 0 && row.merchantStatus === 0">
              <el-button type="success" link @click="respond(row, 1)">同意退款</el-button>
              <el-button type="danger" link @click="respond(row, 2)">提出异议</el-button>
            </template>
            <span v-else class="muted">{{ row.merchantNotes || '已提交反馈' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="申请时间" min-width="165" />
      </el-table>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { refundApi } from '../../api/refund'

interface RefundRow {
  id: number | string
  status: number
  merchantStatus: number | null
  merchantNotes?: string
  orderNo?: string
  serviceName?: string
  customerName?: string
  orderAmount?: number
  reason: string
  createTime?: string
}

const refunds = ref<RefundRow[]>([])
const loading = ref(false)
const pendingCount = computed(() => refunds.value.filter(row => row.status === 0 && row.merchantStatus === 0).length)

const getRefundStatus = (row: RefundRow) => {
  if (row.status === 1) return '已通过'
  if (row.status === 2) return '已驳回'
  if (row.merchantStatus === 1) return '已同意，待平台审核'
  if (row.merchantStatus === 2) return '有异议，待平台审核'
  return '待商家反馈'
}

const loadRefunds = async () => {
  loading.value = true
  try {
    const response = await refundApi.getMerchantRefunds() as any
    refunds.value = Array.isArray(response.data) ? response.data : []
  } catch {
    ElMessage.error('加载售后申请失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

const respond = async (row: RefundRow, merchantStatus: number) => {
  let merchantNotes = ''
  if (merchantStatus === 1) {
    try {
      await ElMessageBox.confirm('提交后由平台管理员最终审核退款申请。', '同意退款申请', {
        confirmButtonText: '提交意见', cancelButtonText: '再考虑一下', type: 'warning'
      })
    } catch {
      return
    }
  } else {
    try {
      const result = await ElMessageBox.prompt('请说明不同意退款的原因或补充情况，供平台审核参考。', '提出异议', {
        confirmButtonText: '提交异议', cancelButtonText: '取消', inputType: 'textarea',
        inputValidator: value => Boolean(value?.trim()) || '请填写异议说明'
      })
      merchantNotes = result.value.trim()
    } catch {
      return
    }
  }

  try {
    await refundApi.respondAsMerchant(row.id, merchantStatus, merchantNotes)
    ElMessage.success('处理意见已提交，平台将进行最终审核')
    await loadRefunds()
  } catch (error: any) {
    ElMessage.error(error?.message || '提交失败，请刷新后重试')
  }
}

onMounted(loadRefunds)
</script>

<style scoped>
.refund-manage { padding: 24px; }
.page-heading { display: flex; align-items: center; justify-content: space-between; gap: 16px; margin-bottom: 20px; }
.page-heading h1 { margin: 0 0 6px; color: #3f3a34; font-size: 22px; }
.page-heading p { margin: 0; color: #81796f; font-size: 14px; }
.muted { color: #8b847b; font-size: 13px; }
</style>
