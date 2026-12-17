import request from './request'

interface FileUploadResponse {
  code: number
  message: string
  data: string
}

export const fileApi = {
  uploadImage(file: File) {
    const data = new FormData()
    data.append('file', file)
    return request.post<FileUploadResponse>('/files/upload', data)
  }
}
