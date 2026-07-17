import { axios } from '../utils/request'

export function getUserStatistics (userId) {
  return axios({
    url: '/statistics/user',
    method: 'get',
    params: { userId }
  })
}

export function getDailyRecords (userId, startDate, endDate) {
  return axios({
    url: '/statistics/daily',
    method: 'get',
    params: { userId, startDate, endDate }
  })
}

export function getWeeklyReport (userId) {
  return axios({
    url: '/statistics/weekly',
    method: 'get',
    params: { userId }
  })
}

export function getCategoryStats (userId) {
  return axios({
    url: '/statistics/category',
    method: 'get',
    params: { userId }
  })
}

export function recordAnswer (parameter) {
  return axios({
    url: '/statistics/record-answer',
    method: 'post',
    data: parameter
  })
}

export function addStudyTime (parameter) {
  return axios({
    url: '/statistics/add-study-time',
    method: 'post',
    data: parameter
  })
}
