import { axios } from '../utils/request'

export function getQuestionAnalysis (questionId) {
  return axios({
    url: `/question-analysis/${questionId}`,
    method: 'get'
  })
}

export function updateQuestionAnalysis (questionId, parameter) {
  return axios({
    url: `/question-analysis/${questionId}`,
    method: 'put',
    data: parameter
  })
}
