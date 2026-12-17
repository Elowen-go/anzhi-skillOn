import assert from 'node:assert/strict'
import { readFileSync } from 'node:fs'
import test from 'node:test'
import { parse, compileScript } from '@vue/compiler-sfc'
import { createRenderer, h, nextTick, reactive } from 'vue'
import ts from 'typescript'

const moduleUrl = source => `data:text/javascript;base64,${Buffer.from(source).toString('base64')}`
const transpile = source => ts.transpileModule(source, {
  compilerOptions: { module: ts.ModuleKind.ESNext, target: ts.ScriptTarget.ES2020 }
}).outputText
const urlSource = readFileSync(new URL('../src/utils/url.ts', import.meta.url), 'utf8')
const imageModule = moduleUrl(transpile(urlSource.replace('import.meta.env.VITE_API_BASE_URL', "'/api'")))
const source = readFileSync(new URL('../src/components/NameAvatar.vue', import.meta.url), 'utf8')
const { descriptor } = parse(source)
const script = compileScript(descriptor, { id: 'name-avatar-test', inlineTemplate: true })
const compiled = transpile(script.content)
  .replaceAll(/from ['"]vue['"]/g, `from '${import.meta.resolve('vue')}'`)
  .replaceAll(/from ['"]\.\.\/utils\/url['"]/g, `from '${imageModule}'`)
const { default: NameAvatar } = await import(moduleUrl(compiled))

const node = tag => ({ tag, props: {}, children: [], text: '', parent: null })
const renderer = createRenderer({
  createElement: node,
  createText: text => ({ ...node('#text'), text }),
  createComment: text => ({ ...node('#comment'), text }),
  setText: (element, text) => { element.text = text },
  setElementText: (element, text) => { element.text = text; element.children = [] },
  patchProp: (element, key, _oldValue, value) => { element.props[key] = value },
  parentNode: element => element.parent,
  nextSibling: element => element.parent?.children[element.parent.children.indexOf(element) + 1] || null,
  insert(element, parent, anchor = null) {
    if (element.parent) this.remove(element)
    const index = anchor ? parent.children.indexOf(anchor) : -1
    parent.children.splice(index < 0 ? parent.children.length : index, 0, element)
    element.parent = parent
  },
  remove(element) {
    if (element.parent) {
      const siblings = element.parent.children
      siblings.splice(siblings.indexOf(element), 1)
      element.parent = null
    }
  }
})

function mountAvatar(values) {
  const props = reactive(values)
  const root = node('root')
  const app = renderer.createApp({ render: () => h(NameAvatar, props) })
  app.mount(root)
  return { props, app, content: () => root.children[0].children[0] }
}

test('missing or whitespace-only avatar renders the merchant initial without an image request', () => {
  for (const src of [undefined, null, '', '   ']) {
    const { content, app } = mountAvatar({ src, name: ' 青禾设计工作室 ' })
    assert.equal(content().tag, 'span')
    assert.equal(content().text, '青')
    assert.equal(content().props['aria-label'], '青禾设计工作室头像')
    app.unmount()
  }
})

test('valid merchant images retain their existing URL and alternative text', () => {
  const { content, app } = mountAvatar({ src: 'merchant.jpg', name: '艺术工作室' })
  assert.equal(content().tag, 'img')
  assert.equal(content().props.src, '/api/files/merchant.jpg')
  assert.equal(content().props.alt, '艺术工作室')
  app.unmount()
})

test('a failed image is replaced by the current merchant initial', async () => {
  const { props, content, app } = mountAvatar({ src: '/missing.png', name: '拾光技能课堂' })
  content().props.onError()
  await nextTick()
  assert.equal(content().tag, 'span')
  assert.equal(content().text, '拾')
  props.name = '青禾设计工作室'
  await nextTick()
  assert.equal(content().text, '青')
  app.unmount()
})

test('changing the avatar after an error retries the new URL', async () => {
  const { props, content, app } = mountAvatar({ src: '/missing.png', name: '青禾设计工作室' })
  content().props.onError()
  await nextTick()
  props.src = 'https://example.com/avatar.png'
  await nextTick()
  assert.equal(content().tag, 'img')
  assert.equal(content().props.src, 'https://example.com/avatar.png')
  props.src = ''
  await nextTick()
  assert.equal(content().tag, 'span')
  app.unmount()
})

test('an absent merchant name has a readable fallback', () => {
  const { content, app } = mountAvatar({ name: ' ', fallbackName: '商家' })
  assert.equal(content().text, '商')
  assert.equal(content().props['aria-label'], '商家头像')
  app.unmount()
})

test('home and service list share avatar fallback instead of requesting a placeholder endpoint', () => {
  for (const view of ['Home', 'Services']) {
    const page = readFileSync(new URL(`../src/views/user/${view}.vue`, import.meta.url), 'utf8')
    assert.match(page, /<NameAvatar :src="service.avatar" :name="service.merchantName" fallback-name="商家"/)
    assert.doesNotMatch(page, /\/api\/placeholder\/40/)
  }
})

test('API placeholder images show profile initials rather than the generic picture', () => {
  for (const src of ['/images/placeholder.svg', '/images/placeholder.svg?v=1', 'https://example.com/images/placeholder.svg']) {
    const { content, app } = mountAvatar({ src, name: '周可心', size: 24 })
    assert.equal(content().tag, 'span')
    assert.equal(content().text, '周')
    assert.equal(content().props['aria-label'], '周可心头像')
    app.unmount()
  }
})

test('user avatars support skill-specific and generic fallback names', () => {
  for (const [props, expected] of [[{}, '用'], [{ fallbackName: '技能伙伴' }, '技']]) {
    const { content, app } = mountAvatar(props)
    assert.equal(content().text, expected)
    app.unmount()
  }
})

test('skill list, recommendations and home skill cards use the shared small avatar', () => {
  const skillPage = readFileSync(new URL('../src/views/user/SkillExchange.vue', import.meta.url), 'utf8')
  assert.match(skillPage, /<NameAvatar :src="skill.userAvatar" :name="skill.userNickname \|\| skill.username" fallback-name="技能伙伴" :size="24"/)
  assert.match(skillPage, /<NameAvatar :src="match.skillExchange.userAvatar" :name="match.skillExchange.userNickname \|\| match.skillExchange.username" fallback-name="技能伙伴" :size="24"/)
  const home = readFileSync(new URL('../src/views/user/Home.vue', import.meta.url), 'utf8')
  assert.match(home, /<NameAvatar :src="skill.userAvatar" :name="skill.username" fallback-name="未知用户" :size="24"/)
})
