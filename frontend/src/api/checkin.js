import { axios } from '../utils/request'

export function checkInToday (parameter) {
  return axios({
    url: '/checkin/today',
    method: 'post',
    data: parameter
  })
}

export function getCheckInStatus (userId) {
  return axios({
    url: '/checkin/status',
    method: 'get',
    params: { userId }
  })
}

export function getCheckInCalendar (userId, startDate, endDate) {
  return axios({
    url: '/checkin/calendar',
    method: 'get',
    params: { userId, startDate, endDate }
  })
}
