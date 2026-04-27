import request from './request'

const API_PREFIX = '/skill-exchange/match'

export default {
    getMatchesForUser(userId, limit = 10) {
        return request.get(`${API_PREFIX}/user/${userId}`, { limit })
    },

    getMatchesForSkillExchange(skillExchangeId, limit = 10) {
        return request.get(`${API_PREFIX}/skill/${skillExchangeId}`, { limit })
    }
}
