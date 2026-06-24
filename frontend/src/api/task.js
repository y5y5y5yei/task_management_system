import request from '../utils/request'

export function getTasks(params) {
  return request.get('/tasks', { params })
}

export function getTaskById(id) {
  return request.get(`/tasks/${id}`)
}

export function createTask(data) {
  return request.post('/tasks', data)
}

export function updateTask(id, data) {
  return request.put(`/tasks/${id}`, data)
}

export function deleteTask(id) {
  return request.delete(`/tasks/${id}`)
}

export function changeTaskStatus(id, data) {
  return request.put(`/tasks/${id}/status`, data)
}

export function getStatusLog(id) {
  return request.get(`/tasks/${id}/status-log`)
}

export function getOverdueTasks() {
  return request.get('/tasks/overdue')
}

export function getNearDeadlineTasks() {
  return request.get('/tasks/near-deadline')
}

export function exportTasks(params) {
  return request.get('/tasks/export', {
    params,
    responseType: 'blob',
  })
}
