import { axios } from '../utils/request'

export function getRecommendQuestions (userId, limit) {
  return axios({
    url: '/recommend/questions',
    method: 'get',
    params: { userId, limit }
  })
}

export function getRecommendPath (userId) {
  return axios({
    url: '/recommend/path',
    method: 'get',
    params: { userId }
  })
}
