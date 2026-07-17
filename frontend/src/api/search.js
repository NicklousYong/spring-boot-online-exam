import { axios } from '../utils/request'

export function searchQuestions (params) {
  return axios({
    url: '/search/questions',
    method: 'get',
    params
  })
}

export function searchKnowledge (params) {
  return axios({
    url: '/search/knowledge',
    method: 'get',
    params
  })
}

export function searchAll (keyword) {
  return axios({
    url: '/search/all',
    method: 'get',
    params: { keyword }
  })
}
