import { axios } from '../utils/request'

export function getTagList (parameter) {
  return axios({
    url: '/question-tag/all',
    method: 'get',
    params: parameter
  })
}

export function getTagListByCategory (categoryId) {
  return axios({
    url: `/question-tag/category/${categoryId}`,
    method: 'get'
  })
}

export function getTagsByQuestion (questionId) {
  return axios({
    url: `/question-tag/question/${questionId}`,
    method: 'get'
  })
}

export function createTag (parameter) {
  return axios({
    url: '/question-tag/create',
    method: 'post',
    data: parameter
  })
}

export function updateTag (parameter) {
  return axios({
    url: '/question-tag/update',
    method: 'post',
    data: parameter
  })
}

export function deleteTag (id) {
  return axios({
    url: `/question-tag/${id}`,
    method: 'delete'
  })
}

export function getWrongQuestionList (categoryId) {
  return axios({
    url: '/wrong-question/list',
    method: 'get',
    params: { categoryId }
  })
}

export function generateWrongExam (parameter) {
  return axios({
    url: '/wrong-question/generate-exam',
    method: 'post',
    data: parameter
  })
}
