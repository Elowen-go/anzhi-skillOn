import request from './request'
import type { Id } from '../types'

export default {
  getAll: () => {
    return request.get('/activities/all')
  },
  getHot: () => {
    return request.get('/activities/hot')
  },
  incrementView: (id: Id, type: string) => {
    return request.post(`/activities/view?id=${id}&type=${type}`)
  }
}
