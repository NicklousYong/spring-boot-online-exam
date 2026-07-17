import { axios } from '../utils/request'

export function startExam (parameter) {
  return axios({
    url: '/exam-record/start',
    method: 'post',
    data: parameter
  })
}

export function submitExam (parameter) {
  return axios({
    url: '/exam-record/submit',
    method: 'post',
    data: parameter
  })
}

export function getExamDetail (id) {
  return axios({
    url: `/exam-record/detail/${id}`,
    method: 'get'
  })
}

export function getExamRecords (userId) {
  return axios({
    url: '/exam-record/records',
    method: 'get',
    params: { userId }
  })
}
