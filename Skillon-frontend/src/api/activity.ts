import request from './request'

export default {
  getAll: () => {
    return request.get('/activities/all')
  },
  getHot: () => {
    return request.get('/activities/hot')
  },
  incrementView: (id: number, type: string) => {
    return request.post(`/activities/view?id=${id}&type=${type}`)
  }
}
