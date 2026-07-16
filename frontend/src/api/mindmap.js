import { axios } from '../utils/request'

export function getMindMaps (parameter) {
  return axios({
    url: '/mindmap/all',
    method: 'get',
    params: parameter
  })
}

export function getMindMapByCategory (categoryId) {
  return axios({
    url: `/mindmap/category/${categoryId}`,
    method: 'get'
  })
}

export function getMindMapById (id) {
  return axios({
    url: `/mindmap/${id}`,
    method: 'get'
  })
}

export function createMindMap (parameter) {
  return axios({
    url: '/mindmap',
    method: 'post',
    data: parameter
  })
}

export function updateMindMap (id, parameter) {
  return axios({
    url: `/mindmap/${id}`,
    method: 'put',
    data: parameter
  })
}

export function deleteMindMap (id) {
  return axios({
    url: `/mindmap/${id}`,
    method: 'delete'
  })
}
