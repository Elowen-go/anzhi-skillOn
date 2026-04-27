import request from './request'

const API_PREFIX = '/skill-exchange/match'

export const skillExchangeMatchApi = {
  getMatchesForUser(userId: number, limit = 10) {
    return request.get(`${API_PREFIX}/user/${userId}`, { params: { limit } })
  },

  getMatchesForSkillExchange(skillExchangeId: number, limit = 10) {
    return request.get(`${API_PREFIX}/skill/${skillExchangeId}`, { params: { limit } })
  }
}
