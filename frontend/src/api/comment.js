import request from '../utils/request'

export function getComments(taskId) {
  return request.get(`/tasks/${taskId}/comments`)
}

export function addComment(taskId, data) {
  return request.post(`/tasks/${taskId}/comments`, data)
}
