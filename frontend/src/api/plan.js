import { axios } from '../utils/request'

export function createPlan (parameter) {
  return axios({
    url: '/plan/create',
    method: 'post',
    data: parameter
  })
}

export function getPlanList (userId, status) {
  return axios({
    url: '/plan/list',
    method: 'get',
    params: { userId, status }
  })
}

export function getPlanDetail (id) {
  return axios({
    url: `/plan/detail/${id}`,
    method: 'get'
  })
}

export function updatePlan (id, parameter) {
  return axios({
    url: `/plan/update/${id}`,
    method: 'put',
    data: parameter
  })
}

export function deletePlan (id) {
  return axios({
    url: `/plan/delete/${id}`,
    method: 'delete'
  })
}

export function addTask (parameter) {
  return axios({
    url: '/plan/task/add',
    method: 'post',
    data: parameter
  })
}

export function updateTaskStatus (id, status) {
  return axios({
    url: `/plan/task/status/${id}`,
    method: 'put',
    params: { status }
  })
}

export function deleteTask (id) {
  return axios({
    url: `/plan/task/delete/${id}`,
    method: 'delete'
  })
}

export function getTodayTasks (userId) {
  return axios({
    url: '/plan/today',
    method: 'get',
    params: { userId }
  })
}
