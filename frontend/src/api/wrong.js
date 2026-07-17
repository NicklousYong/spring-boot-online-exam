import { axios } from '../utils/request'

export function getWrongList (userId) {
  return axios({
    url: '/wrong/list',
    method: 'get',
    params: { userId }
  })
}

export function getWrongListByMastery (userId, masteryLevel) {
  return axios({
    url: '/wrong/list-by-mastery',
    method: 'get',
    params: { userId, masteryLevel }
  })
}

export function addWrong (parameter) {
  return axios({
    url: '/wrong/add',
    method: 'post',
    data: parameter
  })
}

export function updateMastery (id, masteryLevel) {
  return axios({
    url: `/wrong/mastery/${id}`,
    method: 'put',
    data: { masteryLevel }
  })
}

export function removeWrong (userId, questionId) {
  return axios({
    url: '/wrong/remove',
    method: 'delete',
    params: { userId, questionId }
  })
}
