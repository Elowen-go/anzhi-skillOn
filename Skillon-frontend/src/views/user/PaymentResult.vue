<template>
  <main class="payment-result">
    <el-result :icon="paid ? 'success' : error ? 'warning' : 'info'" :title="title" :sub-title="description">
      <template #extra>
        <div class="result-actions">
          <el-button v-if="!paid && orderId" type="primary" :loading="checking" @click="restartQuery">重新查询</el-button>
          <el-button v-if="canContinuePayment" :disabled="checking" @click="continuePayment">继续支付</el-button>
          <el-button v-if="orderId" @click="viewOrder">查看订单</el-button>
          <el-button @click="router.push('/user/orders')">我的订单</el-button>
        </div>
      </template>
    </el-result>
  </main>
</template>

<script setup lang="ts">
import { computed, onMounted, onUnmounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { alipayApi } from '../../api/alipay'
import { closePaymentWindow, forgetPendingPayment } from '../../utils/pendingPayment'

const route = useRoute()
const router = useRouter()
const rawOrderId = route.query.alipayOrderId || route.query.orderId
const orderId = typeof rawOrderId === 'string' && /^\d+$/.test(rawOrderId) ? rawOrderId : ''
const checking = ref(false)
const paid = ref(false)
const error = ref('')
const tradeStatus = ref('')
const orderStatus = ref<number | null>(null)
const attempts = ref(0)
let timer: ReturnType<typeof setTimeout> | undefined
let disposed = false

const title = computed(() => paid.value ? '支付成功' : error.value ? '支付结果暂未确认' :
  tradeStatus.value === 'TRADE_CLOSED' ? '交易已关闭' : checking.value ? '正在核对支付结果' : '等待支付结果')
const description = computed(() => paid.value ? '订单已更新，即将进入订单详情。' : error.value ||
  (tradeStatus.value === 'TRADE_CLOSED' ? '请查看订单状态；如已扣款，请联系客服核实。' :
    '请在支付宝收银台完成支付。如已扣款，请勿重复支付，可重新查询。'))

const viewOrder = () => router.replace(`/user/order/${orderId}`)
const canContinuePayment = computed(() => !paid.value && !error.value && orderStatus.value === 0 &&
  ['WAIT_BUYER_PAY', 'TRADE_NOT_EXIST'].includes(tradeStatus.value))
const continuePayment = () => {
  if (!canContinuePayment.value || checking.value) return
  clearTimeout(timer)
  forgetPendingPayment(orderId)
  void router.replace({ path: '/user/payment', query: { orderId } })
}
const queryPayment = async () => {
  if (disposed || checking.value || !orderId) return
  checking.value = true
  attempts.value++
  try {
    const { data } = await alipayApi.syncPayment(orderId)
    if (disposed) return
    paid.value = data.paid
    orderStatus.value = data.orderStatus
    tradeStatus.value = data.tradeStatus || ''
    if (data.paid) {
      forgetPendingPayment(orderId)
      closePaymentWindow(orderId)
      timer = setTimeout(viewOrder, 1200)
    } else if (tradeStatus.value !== 'TRADE_CLOSED' && attempts.value < 20) {
      timer = setTimeout(queryPayment, 3000)
    }
  } catch (err: unknown) {
    if (!disposed) {
      error.value = (err as { message?: string })?.message || '查询暂时失败，请勿重复支付，稍后重试。'
    }
  } finally {
    checking.value = false
  }
}

const restartQuery = () => {
  if (checking.value) return
  clearTimeout(timer)
  error.value = ''
  attempts.value = 0
  void queryPayment()
}
const onFocus = () => {
  if (!paid.value && !error.value && attempts.value < 20) {
    clearTimeout(timer)
    void queryPayment()
  }
}

onMounted(() => {
  if (!orderId) error.value = '缺少订单编号，请从我的订单进入并查询支付结果。'
  void queryPayment()
  window.addEventListener('focus', onFocus)
})
onUnmounted(() => {
  disposed = true
  clearTimeout(timer)
  window.removeEventListener('focus', onFocus)
})
</script>

<style scoped>
.payment-result { max-width: 960px; margin: 0 auto; padding: 64px 24px; }
.result-actions { display: flex; flex-wrap: wrap; justify-content: center; gap: 12px; }
.result-actions .el-button { margin: 0; }
@media (max-width: 600px) { .payment-result { padding: 32px 12px; } }
</style>
