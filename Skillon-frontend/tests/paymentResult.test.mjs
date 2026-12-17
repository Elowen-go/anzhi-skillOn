import assert from 'node:assert/strict'
import { readFileSync } from 'node:fs'
import test from 'node:test'
import { parse, compileScript } from '@vue/compiler-sfc'
import * as vue from 'vue'
import ts from 'typescript'

const source = readFileSync(new URL('../src/views/user/PaymentResult.vue', import.meta.url), 'utf8')
const { descriptor } = parse(source)
const script = compileScript(descriptor, { id: 'payment-result-test' })
const { outputText } = ts.transpileModule(script.content, {
  compilerOptions: { module: ts.ModuleKind.ESNext, target: ts.ScriptTarget.ES2020 }
})
let sequence = 0

async function setupPage(orderId = '10') {
  const events = new Map()
  const timers = new Map()
  let timerId = 0
  const harness = {
    mounted: [], unmounted: [], navigations: [], forgotten: [], closedWindows: [], queries: [],
    reply: { orderId: 10, orderStatus: 0, paid: false, tradeStatus: 'WAIT_BUYER_PAY' },
    queryError: null,
    vue: { ...vue,
      onMounted: callback => harness.mounted.push(callback),
      onUnmounted: callback => harness.unmounted.push(callback)
    },
    router: {
      useRoute: () => ({ query: { alipayOrderId: orderId } }),
      useRouter: () => ({
        replace: location => harness.navigations.push(location),
        push: location => harness.navigations.push(location)
      })
    },
    alipay: { alipayApi: {
      syncPayment: async id => {
        harness.queries.push(id)
        if (harness.queryError) throw harness.queryError
        return { data: harness.reply }
      }
    } },
    pending: {
      forgetPendingPayment: id => harness.forgotten.push(id),
      closePaymentWindow: id => harness.closedWindows.push(id)
    },
    setTimeout: callback => { timers.set(++timerId, callback); return timerId },
    clearTimeout: id => timers.delete(id)
  }
  globalThis.__paymentHarness = harness
  globalThis.window = {
    addEventListener: (name, callback) => events.set(name, callback),
    removeEventListener: name => events.delete(name)
  }
  const imports = { vue: 'vue', 'vue-router': 'router', '../../api/alipay': 'alipay', '../../utils/pendingPayment': 'pending' }
  const rewritten = outputText.replace(/import \{([^}]+)\} from ['"]([^'"]+)['"];?/g, (_match, names, path) => {
    assert.ok(imports[path], `Unexpected component import: ${path}`)
    return `const {${names.replace(/\bas\b/g, ':')}} = globalThis.__paymentHarness.${imports[path]};`
  })
  const moduleSource = `const { setTimeout, clearTimeout } = globalThis.__paymentHarness;\n${rewritten}\n// ${++sequence}`
  const { default: component } = await import(`data:text/javascript;base64,${Buffer.from(moduleSource).toString('base64')}`)
  const page = component.setup({}, { expose() {} })
  return { page, harness, timers, events }
}

test('pending result polls, confirmed payment clears recovery state and opens order detail', async () => {
  const { page, harness, timers } = await setupPage()
  await page.queryPayment()
  assert.equal(page.paid.value, false)
  assert.equal(page.canContinuePayment.value, true)
  assert.deepEqual(harness.closedWindows, [])
  assert.equal(timers.size, 1)
  const retry = [...timers.values()][0]
  timers.clear()
  harness.reply = { orderId: 10, orderStatus: 2, paid: true, tradeStatus: 'TRADE_SUCCESS' }
  await retry()
  assert.equal(page.paid.value, true)
  assert.equal(page.canContinuePayment.value, false)
  assert.deepEqual(harness.forgotten, ['10'])
  assert.deepEqual(harness.closedWindows, ['10'])
  assert.equal(timers.size, 1)
  await [...timers.values()][0]()
  assert.deepEqual(harness.navigations, ['/user/order/10'])
})

test('query errors are not mistaken for unpaid orders and can be retried', async () => {
  const { page, harness, timers } = await setupPage()
  harness.queryError = new Error('query unavailable')
  await page.queryPayment()
  assert.equal(page.error.value, 'query unavailable')
  assert.equal(page.canContinuePayment.value, false)
  assert.equal(timers.size, 0)
  assert.deepEqual(harness.forgotten, [])
  assert.deepEqual(harness.closedWindows, [])
  harness.queryError = null
  page.restartQuery()
  await new Promise(resolve => setImmediate(resolve))
  assert.equal(page.error.value, '')
  assert.equal(page.canContinuePayment.value, true)
})

test('closed trades cannot continue payment and are not polled indefinitely', async () => {
  const { page, harness, timers } = await setupPage()
  harness.reply.tradeStatus = 'TRADE_CLOSED'
  await page.queryPayment()
  assert.equal(page.canContinuePayment.value, false)
  assert.equal(timers.size, 0)
  assert.equal(page.title.value, '交易已关闭')
})

test('automatic polling has a bounded retry count', async () => {
  const { page, harness, timers } = await setupPage()
  await page.queryPayment()
  while (timers.size) {
    const callback = [...timers.values()][0]
    timers.clear()
    await callback()
  }
  assert.equal(harness.queries.length, 20)
  assert.equal(page.paid.value, false)
})

test('leaving result page removes events and cancels pending timers', async () => {
  const { harness, timers, events } = await setupPage()
  harness.mounted.forEach(callback => callback())
  await new Promise(resolve => setImmediate(resolve))
  assert.equal(events.size, 1)
  assert.equal(timers.size, 1)
  harness.unmounted.forEach(callback => callback())
  assert.equal(events.size, 0)
  assert.equal(timers.size, 0)
})

test('missing order identity never queries the backend', async () => {
  const { page, harness } = await setupPage('')
  harness.mounted.forEach(callback => callback())
  assert.match(page.error.value, /缺少订单编号/)
  assert.deepEqual(harness.queries, [])
  harness.unmounted.forEach(callback => callback())
})

test('continue payment is available only after a confirmed pending query', async () => {
  const { page, harness, timers } = await setupPage()
  page.continuePayment()
  assert.equal(harness.navigations.length, 0)
  await page.queryPayment()
  page.continuePayment()
  assert.deepEqual(harness.forgotten, ['10'])
  assert.deepEqual(harness.navigations, [{ path: '/user/payment', query: { orderId: '10' } }])
  assert.equal(timers.size, 0)
})
