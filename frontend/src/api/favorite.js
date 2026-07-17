import { axios } from '../utils/request'

export function toggleFavorite (parameter) {
  return axios({
    url: '/favorite/toggle',
    method: 'post',
    data: parameter
  })
}

export function getFavoriteList (userId, folderName) {
  return axios({
    url: '/favorite/list',
    method: 'get',
    params: { userId, folderName }
  })
}

export function checkFavorite (userId, questionId) {
  return axios({
    url: '/favorite/check',
    method: 'get',
    params: { userId, questionId }
  })
}

export function getFavoriteFolders (userId) {
  return axios({
    url: '/favorite/folders',
    method: 'get',
    params: { userId }
  })
}

export function updateFavoriteFolder (id, folderName) {
  return axios({
    url: `/favorite/folder/${id}`,
    method: 'put',
    data: { folderName }
  })
}

export function removeFavorite (id) {
  return axios({
    url: `/favorite/${id}`,
    method: 'delete'
  })
}
