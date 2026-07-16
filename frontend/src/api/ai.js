import { axios } from '../utils/request'

export function aiChat (parameter) {
  return axios({
    url: '/ai/chat',
    method: 'post',
    data: parameter,
    timeout: 300000
  })
}

export function aiChatWithKnowledge (parameter) {
  return axios({
    url: '/ai/chat-with-knowledge',
    method: 'post',
    data: parameter,
    timeout: 300000
  })
}

export function getAiSkills () {
  return axios({
    url: '/ai/skills',
    method: 'get',
    timeout: 10000
  })
}
