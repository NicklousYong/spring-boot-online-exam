import { axios } from '../utils/request'

export function getKnowledgePoints (parameter) {
  return axios({
    url: '/knowledge/all',
    method: 'get',
    params: parameter
  })
}

export function getKnowledgeByCategory (categoryId) {
  return axios({
    url: `/knowledge/category/${categoryId}`,
    method: 'get'
  })
}

export function getKnowledgeByModule (module) {
  return axios({
    url: `/knowledge/module/${module}`,
    method: 'get'
  })
}

export function getKnowledgeById (id) {
  return axios({
    url: `/knowledge/${id}`,
    method: 'get'
  })
}
