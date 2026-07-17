import { axios } from '../utils/request'

export function getMasteryOverview (userId) {
  return axios({
    url: '/mastery/overview',
    method: 'get',
    params: { userId }
  })
}

export function getMasteryRadar (userId) {
  return axios({
    url: '/mastery/radar',
    method: 'get',
    params: { userId }
  })
}

export function updateMastery (parameter) {
  return axios({
    url: '/mastery/update',
    method: 'post',
    data: parameter
  })
}
