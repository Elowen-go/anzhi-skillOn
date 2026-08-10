import request from './request'
import type { Id } from '../types'

const API_PREFIX = '/skill-exchange/match'

export const skillExchangeMatchApi = {
  getMatchesForUser(userId: Id, limit = 10) {
    return request.get(`${API_PREFIX}/user/${userId}`, { params: { limit } })
  },

  getMatchesForSkillExchange(skillExchangeId: Id, limit = 10) {
    return request.get(`${API_PREFIX}/skill/${skillExchangeId}`, { params: { limit } })
  }
}
