import { ElMessageBox } from 'element-plus'

let loginPromptVisible = false

export const isAuthPage = () => ['/login', '/register'].includes(window.location.pathname)

export const promptLogin = (redirectPath?: string) => {
  if (loginPromptVisible || isAuthPage()) {
    return
  }

  loginPromptVisible = true
  void ElMessageBox.confirm(
    '该功能需要登录后使用，登录后即可继续当前操作。',
    '请先登录',
    {
      confirmButtonText: '去登录',
      cancelButtonText: '暂不登录',
      type: 'info',
      customClass: 'skillon-login-dialog'
    }
  )
    .then(() => {
      const redirect = redirectPath || `${window.location.pathname}${window.location.search}${window.location.hash}`
      window.location.href = `/login?redirect=${encodeURIComponent(redirect)}`
    })
    .catch(() => undefined)
    .finally(() => {
      loginPromptVisible = false
    })
}
