/**
 * 处理图片 URL
 * @param urlOrFilename - 完整URL 或 文件名
 * @returns 完整的图片访问地址
 */
export function getImageUrl(urlOrFilename: string | null | undefined): string {
  if (!urlOrFilename) {
    return ''
  }
  
  // 如果已经是完整 URL（http 或 https 开头），直接返回
  if (urlOrFilename.startsWith('http://') || urlOrFilename.startsWith('https://')) {
    return urlOrFilename
  }
  
  // 否则，拼接 base URL
  const baseUrl = import.meta.env.VITE_API_BASE_URL || '/api'
  // 移除末尾的 /
  const normalizedBaseUrl = baseUrl.endsWith('/') ? baseUrl.slice(0, -1) : baseUrl
  return `${normalizedBaseUrl}/files/${urlOrFilename}`
}
