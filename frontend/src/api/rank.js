import { axios } from '../utils/request'

export function getExamRank (examId) {
  return axios({
    url: `/rank/exam/${examId}`,
    method: 'get'
  })
}

export function getUserRank (userId) {
  return axios({
    url: `/rank/user/${userId}`,
    method: 'get'
  })
}

export function getCurrentRank (userId) {
  return axios({
    url: `/rank/user/current/${userId}`,
    method: 'get'
  })
}

export function generateRank (examId) {
  return axios({
    url: `/rank/generate/${examId}`,
    method: 'post'
  })
}

export function getLeaderboard (limit) {
  return axios({
    url: '/rank/leaderboard',
    method: 'get',
    params: { limit }
  })
}

export function getRankTrend (userId) {
  return axios({
    url: `/rank/trend/${userId}`,
    method: 'get'
  })
}
