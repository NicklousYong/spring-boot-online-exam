import { axios } from '../utils/request'

export function importJson (file) {
  const formData = new FormData()
  formData.append('file', file)
  return axios({
    url: '/import/questions/json',
    method: 'post',
    data: formData,
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}

export function importCsv (file) {
  const formData = new FormData()
  formData.append('file', file)
  return axios({
    url: '/import/questions/csv',
    method: 'post',
    data: formData,
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}

export function importBatch (questions) {
  return axios({
    url: '/import/questions/batch',
    method: 'post',
    data: questions
  })
}

export function getImportTemplate () {
  return axios({
    url: '/import/template',
    method: 'get'
  })
}
