import { axios } from '../utils/request'

export function analyzeWrong (parameter) {
  return axios({
    url: '/ai/analyze-wrong',
    method: 'post',
    data: parameter
  })
}

export function summarizeKnowledge (parameter) {
  return axios({
    url: '/ai/summarize-knowledge',
    method: 'post',
    data: parameter
  })
}

export function generateExam (parameter) {
  return axios({
    url: '/ai/generate-exam',
    method: 'post',
    data: parameter
  })
}

export function getLearningAdvice (userId) {
  return axios({
    url: '/ai/learning-advice',
    method: 'get',
    params: { userId }
  })
}
