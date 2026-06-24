// 状态映射
export const statusMap = {
  TODO: { label: '待办', color: '#409eff', type: 'primary' },
  IN_PROGRESS: { label: '进行中', color: '#e6a23c', type: 'warning' },
  IN_REVIEW: { label: '待审核', color: '#67c23a', type: 'success' },
  DONE: { label: '已完成', color: '#67c23a', type: 'success' },
  CANCELLED: { label: '已取消', color: '#909399', type: 'info' },
}

// 优先级映射
export const priorityMap = {
  LOW: { label: '低', color: '#67c23a', type: 'success' },
  MEDIUM: { label: '中', color: '#e6a23c', type: 'warning' },
  HIGH: { label: '高', color: '#f56c6c', type: 'danger' },
  URGENT: { label: '紧急', color: '#e040fb', type: '' },
}

// 角色映射
export const roleMap = {
  MENTOR: '导师',
  INTERN: '实习生',
}

// 状态选项
export const statusOptions = Object.entries(statusMap).map(([value, { label }]) => ({
  value,
  label,
}))

// 优先级选项
export const priorityOptions = Object.entries(priorityMap).map(([value, { label }]) => ({
  value,
  label,
}))

// 获取状态标签
export function getStatusTag(status) {
  const item = statusMap[status] || { label: status, type: 'info' }
  return item
}

// 获取优先级标签
export function getPriorityTag(priority) {
  const item = priorityMap[priority] || { label: priority, type: 'info' }
  return item
}

// 判断是否逾期
export function isOverdue(deadline, status) {
  if (!deadline) return false
  if (status === 'DONE' || status === 'CANCELLED') return false
  return new Date(deadline) < new Date()
}

// 判断是否临近截止
export function isNearDeadline(deadline, status) {
  if (!deadline) return false
  if (status === 'DONE' || status === 'CANCELLED') return false
  const deadlineDate = new Date(deadline)
  const now = new Date()
  const threeDaysLater = new Date(now.getTime() + 3 * 24 * 60 * 60 * 1000)
  return deadlineDate > now && deadlineDate <= threeDaysLater
}
