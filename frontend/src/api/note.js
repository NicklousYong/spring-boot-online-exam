import { axios } from '../utils/request'

export function createNote (parameter) {
  return axios({
    url: '/note/create',
    method: 'post',
    data: parameter
  })
}

export function updateNote (id, parameter) {
  return axios({
    url: `/note/update/${id}`,
    method: 'put',
    data: parameter
  })
}

export function getNoteList (userId, type) {
  return axios({
    url: '/note/list',
    method: 'get',
    params: { userId, type }
  })
}

export function searchNotes (userId, keyword) {
  return axios({
    url: '/note/search',
    method: 'get',
    params: { userId, keyword }
  })
}

export function getNoteByTarget (userId, type, targetId) {
  return axios({
    url: '/note/target',
    method: 'get',
    params: { userId, type, targetId }
  })
}

export function deleteNote (id) {
  return axios({
    url: `/note/delete/${id}`,
    method: 'delete'
  })
}
