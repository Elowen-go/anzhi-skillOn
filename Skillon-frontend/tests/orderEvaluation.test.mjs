import assert from 'node:assert/strict'
import { readFileSync } from 'node:fs'
import test from 'node:test'
import ts from 'typescript'

const source = readFileSync(new URL('../src/constants/orderStatus.ts', import.meta.url), 'utf8')
const { outputText } = ts.transpileModule(source, {
  compilerOptions: { module: ts.ModuleKind.ESNext }
})
const { canEvaluateOrder, ORDER_STATUS } = await import(
  `data:text/javascript;base64,${Buffer.from(outputText).toString('base64')}`
)

test('only completed, unevaluated orders allow evaluation', () => {
  for (const status of Object.values(ORDER_STATUS)) {
    for (const isEvaluated of [0, false, undefined]) {
      assert.equal(canEvaluateOrder({ status, isEvaluated }), status === ORDER_STATUS.COMPLETED)
    }
    for (const isEvaluated of [1, true]) {
      assert.equal(canEvaluateOrder({ status, isEvaluated }), false)
    }
  }
  assert.equal(canEvaluateOrder(null), false)
  assert.equal(canEvaluateOrder(undefined), false)
})

test('order list and detail use the same evaluation rule at every entry point', () => {
  for (const page of ['Orders', 'OrderDetail']) {
    const component = readFileSync(new URL(`../src/views/user/${page}.vue`, import.meta.url), 'utf8')
    assert.match(component, /v-if="canEvaluateOrder\(order\)"/)
    assert.match(component, /const handleEvaluate = [\s\S]*?if \(!canEvaluateOrder\(/)
    assert.match(component, /const handleSubmitEvaluate = async \(\) => \{\s*if \(!canEvaluateOrder\(/)
  }
})
