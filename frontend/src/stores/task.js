import { defineStore } from 'pinia'
import { getTasks as getTasksApi, createTask as createTaskApi, updateTask as updateTaskApi, deleteTask as deleteTaskApi } from '../api/task'
import { ElMessage } from 'element-plus'

export const useTaskStore = defineStore('task', {
  state: () => ({
    tasks: [],
    totalElements: 0,
    totalPages: 0,
    currentPage: 0,
    loading: false,
    filters: {
      keyword: '',
      status: '',
      priority: '',
      assigneeId: null,
      page: 0,
      size: 10,
      sortBy: 'createdAt',
      sortDir: 'desc',
    },
  }),

  actions: {
    async fetchTasks() {
      this.loading = true
      try {
        const res = await getTasksApi(this.filters)
        this.tasks = res.data.content
        this.totalElements = res.data.totalElements
        this.totalPages = res.data.totalPages
        this.currentPage = res.data.currentPage
      } finally {
        this.loading = false
      }
    },

    async createTask(data) {
      await createTaskApi(data)
      ElMessage.success('任务创建成功')
      this.fetchTasks()
    },

    async updateTask(id, data) {
      await updateTaskApi(id, data)
      ElMessage.success('任务更新成功')
      this.fetchTasks()
    },

    async removeTask(id) {
      await deleteTaskApi(id)
      ElMessage.success('任务删除成功')
      this.fetchTasks()
    },

    setFilter(key, value) {
      this.filters[key] = value
      if (key !== 'page') {
        this.filters.page = 0
      }
    },

    resetFilters() {
      this.filters = {
        keyword: '',
        status: '',
        priority: '',
        assigneeId: null,
        page: 0,
        size: 10,
        sortBy: 'createdAt',
        sortDir: 'desc',
      }
    },
  },
})
