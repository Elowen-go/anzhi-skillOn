/**
 * 处理图片 URL
 * @param urlOrFilename - 完整URL 或 文件名
 * @returns 完整的图片访问地址
 */
export function getImageUrl(urlOrFilename: string | null | undefined): string {
  if (!urlOrFilename) {
    return ''
  }

  if (urlOrFilename.startsWith('http://') || urlOrFilename.startsWith('https://')) {
    return urlOrFilename
  }

  const baseUrl = import.meta.env.VITE_API_BASE_URL || '/api'
  const normalizedBaseUrl = baseUrl.endsWith('/') ? baseUrl.slice(0, -1) : baseUrl
  if (urlOrFilename.startsWith(`${normalizedBaseUrl}/files/`)) {
    return urlOrFilename
  }
  if (urlOrFilename.startsWith('/files/')) {
    return `${normalizedBaseUrl}${urlOrFilename}`
  }
  if (urlOrFilename.startsWith('/')) {
    return urlOrFilename
  }
  return `${normalizedBaseUrl}/files/${urlOrFilename.replace(/^\/+/, '')}`
}
