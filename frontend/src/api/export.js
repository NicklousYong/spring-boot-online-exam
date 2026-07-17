import { axios } from '../utils/request'

export function exportQuestionsJson (categoryId) {
  return axios({
    url: '/export/questions/json',
    method: 'get',
    params: { categoryId },
    responseType: 'blob'
  })
}

export function exportQuestionsCsv (categoryId) {
  return axios({
    url: '/export/questions/csv',
    method: 'get',
    params: { categoryId },
    responseType: 'blob'
  })
}

export function exportWrongJson (userId) {
  return axios({
    url: '/export/wrong/json',
    method: 'get',
    params: { userId },
    responseType: 'blob'
  })
}

export function exportWrongCsv (userId) {
  return axios({
    url: '/export/wrong/csv',
    method: 'get',
    params: { userId },
    responseType: 'blob'
  })
}

export function exportLearningJson (userId) {
  return axios({
    url: '/export/learning/json',
    method: 'get',
    params: { userId },
    responseType: 'blob'
  })
}

export function exportLearningCsv (userId) {
  return axios({
    url: '/export/learning/csv',
    method: 'get',
    params: { userId },
    responseType: 'blob'
  })
}

export function exportExamReport (userId) {
  return axios({
    url: '/export/exam/report',
    method: 'get',
    params: { userId },
    responseType: 'blob'
  })
}

export function downloadFile (blob, filename) {
  const url = window.URL.createObjectURL(blob)
  const link = document.createElement('a')
  link.href = url
  link.download = filename
  document.body.appendChild(link)
  link.click()
  document.body.removeChild(link)
  window.URL.revokeObjectURL(url)
}
