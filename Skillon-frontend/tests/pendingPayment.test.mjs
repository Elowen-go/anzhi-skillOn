import assert from 'node:assert/strict'
import { readFileSync } from 'node:fs'
import test from 'node:test'
import ts from 'typescript'

const storage = new Map()
globalThis.localStorage = {
  getItem: key => storage.get(key) ?? null,
  setItem: (key, value) => storage.set(key, String(value))
}
const source = readFileSync(new URL('../src/utils/pendingPayment.ts', import.meta.url), 'utf8')
const { outputText } = ts.transpileModule(source, {
  compilerOptions: { module: ts.ModuleKind.ESNext, target: ts.ScriptTarget.ES2020 }
})
const { getPendingPayments, rememberPendingPayment, forgetPendingPayment, paymentResultLocation,
  rememberPaymentWindow, closePaymentWindow } =
  await import(`data:text/javascript;base64,${Buffer.from(outputText).toString('base64')}`)

test('pending payments survive a browser return without mixing accounts or losing other orders', () => {
  storage.clear()
  localStorage.setItem('userId', '20')
  rememberPendingPayment('10')
  rememberPendingPayment('10')
  rememberPendingPayment('11')
  assert.deepEqual(getPendingPayments(), ['10', '11'])
  localStorage.setItem('userId', '21')
  assert.deepEqual(getPendingPayments(), [])
  rememberPendingPayment('12')
  localStorage.setItem('userId', '20')
  forgetPendingPayment('10')
  assert.deepEqual(getPendingPayments(), ['11'])
})

test('corrupt browser storage does not break the order or payment pages', () => {
  localStorage.setItem('userId', '30')
  localStorage.setItem('skillon:alipay:pending:30', '{')
  assert.deepEqual(getPendingPayments(), [])
  localStorage.setItem('skillon:alipay:pending:30', '[null, 1, "5", "<script>"]')
  assert.deepEqual(getPendingPayments(), ['5'])
  assert.deepEqual(paymentResultLocation('5'), { path: '/user/payment-result', query: { alipayOrderId: '5' } })
})

test('confirmation closes only the matching cashier window and only once', () => {
  const closed = []
  rememberPaymentWindow('10', { closed: false, close: () => closed.push('10') })
  rememberPaymentWindow('11', { closed: false, close: () => closed.push('11') })
  closePaymentWindow('10')
  closePaymentWindow('10')
  assert.deepEqual(closed, ['10'])
  closePaymentWindow('11')
  assert.deepEqual(closed, ['10', '11'])
})

test('missing, already closed or browser-isolated windows do not break confirmation', () => {
  closePaymentWindow('unknown')
  rememberPaymentWindow('12', { closed: true, close: () => assert.fail('already closed') })
  closePaymentWindow('12')
  rememberPaymentWindow('13', { get closed() { throw new Error('isolated') } })
  assert.doesNotThrow(() => closePaymentWindow('13'))
})
