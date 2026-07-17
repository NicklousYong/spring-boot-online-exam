import { axios } from '../utils/request'

export function getDifficultyList (difficulty, categoryId) {
  return axios({
    url: '/difficulty/list',
    method: 'get',
    params: { difficulty, categoryId }
  })
}

export function getDifficultyDistribution (categoryId) {
  return axios({
    url: '/difficulty/distribution',
    method: 'get',
    params: { categoryId }
  })
}

export function updateDifficulty (questionId, difficulty) {
  return axios({
    url: '/difficulty/update',
    method: 'put',
    data: { questionId, difficulty }
  })
}

export function recommendByLevel (correctRate, categoryId, limit) {
  return axios({
    url: '/difficulty/recommend',
    method: 'get',
    params: { correctRate, categoryId, limit }
  })
}
