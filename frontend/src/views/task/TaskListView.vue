<template>
  <div class="page-container">
    <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px">
      <h2>📝 任务管理</h2>
      <div>
        <el-button type="success" @click="handleExport">
          <el-icon><Download /></el-icon> 导出Excel
        </el-button>
        <el-button type="primary" @click="openCreateDialog">
          <el-icon><Plus /></el-icon> 新建任务
        </el-button>
      </div>
    </div>

    <!-- 筛选栏 -->
    <el-card shadow="never" style="margin-bottom: 20px">
      <div class="filter-bar">
        <el-input
          v-model="taskStore.filters.keyword"
          placeholder="搜索标题/描述"
          style="width: 220px"
          clearable
          :prefix-icon="Search"
          @clear="handleSearch"
          @keyup.enter="handleSearch"
        />
        <el-select v-model="taskStore.filters.status" placeholder="状态" clearable style="width: 120px" @change="handleSearch">
          <el-option v-for="s in statusOptions" :key="s.value" :label="s.label" :value="s.value" />
        </el-select>
        <el-select v-model="taskStore.filters.priority" placeholder="优先级" clearable style="width: 120px" @change="handleSearch">
          <el-option v-for="p in priorityOptions" :key="p.value" :label="p.label" :value="p.value" />
        </el-select>
        <el-select v-if="userStore.isMentor" v-model="taskStore.filters.assigneeId" placeholder="指派人" clearable style="width: 140px" @change="handleSearch">
          <el-option v-for="u in interns" :key="u.id" :label="u.name" :value="u.id" />
        </el-select>
        <el-button type="primary" @click="handleSearch">搜索</el-button>
        <el-button @click="handleReset">重置</el-button>
      </div>
    </el-card>

    <!-- 任务列表 -->
    <el-table :data="taskStore.tasks" v-loading="taskStore.loading" stripe style="width: 100%"
              @row-click="handleRowClick" row-style="cursor: pointer">
      <el-table-column prop="title" label="任务标题" min-width="200">
        <template #default="{ row }">
          <div :class="{ 'task-overdue': row.overdue, 'task-near-deadline': row.nearDeadline }" style="padding-left: 8px">
            <span>{{ row.title }}</span>
            <el-tag v-if="row.overdue" type="danger" size="small" style="margin-left: 8px">逾期</el-tag>
            <el-tag v-if="row.nearDeadline" type="warning" size="small" style="margin-left: 8px">即将到期</el-tag>
          </div>
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="110">
        <template #default="{ row }">
          <el-tag :type="getStatusTag(row.status).type" size="small">
            {{ getStatusTag(row.status).label }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="priority" label="优先级" width="100">
        <template #default="{ row }">
          <span :class="'priority-' + row.priority.toLowerCase()">
            {{ getPriorityTag(row.priority).label }}
          </span>
        </template>
      </el-table-column>
      <el-table-column prop="assigneeName" label="指派人" width="100" />
      <el-table-column prop="creatorName" label="创建人" width="100" />
      <el-table-column prop="deadline" label="截止日期" width="120">
        <template #default="{ row }">
          <span :style="{ color: row.overdue ? '#f56c6c' : row.nearDeadline ? '#e6a23c' : '' }">
            {{ row.deadline || '-' }}
          </span>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="{ row }">
          <el-button size="small" @click.stop="openEditDialog(row)">编辑</el-button>
          <el-button size="small" type="warning" @click.stop="openStatusDialog(row)">状态流转</el-button>
          <el-button size="small" type="danger" @click.stop="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <div style="display: flex; justify-content: center; margin-top: 20px">
      <el-pagination
        v-model:current-page="currentPage"
        :page-size="taskStore.filters.size"
        :total="taskStore.totalElements"
        layout="total, prev, pager, next, sizes"
        :page-sizes="[5, 10, 20, 50]"
        @current-change="handlePageChange"
        @size-change="handleSizeChange"
      />
    </div>

    <!-- 新建/编辑对话框 -->
    <el-dialog v-model="taskDialogVisible" :title="isEdit ? '编辑任务' : '新建任务'" width="600px" destroy-on-close>
      <el-form ref="taskFormRef" :model="taskForm" :rules="taskRules" label-width="80px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="taskForm.title" placeholder="请输入任务标题" />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input v-model="taskForm.description" type="textarea" :rows="3" placeholder="请输入任务描述" />
        </el-form-item>
        <el-form-item label="优先级" prop="priority">
          <el-select v-model="taskForm.priority" placeholder="请选择优先级" style="width: 100%">
            <el-option v-for="p in priorityOptions" :key="p.value" :label="p.label" :value="p.value">
              <span :class="'priority-' + p.value.toLowerCase()">{{ p.label }}</span>
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="截止日期" prop="deadline">
          <el-date-picker v-model="taskForm.deadline" type="date" placeholder="选择截止日期"
                          value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
        <el-form-item v-if="userStore.isMentor" label="指派给" prop="assigneeId">
          <el-select v-model="taskForm.assigneeId" placeholder="选择实习生" clearable style="width: 100%">
            <el-option v-for="u in interns" :key="u.id" :label="u.name" :value="u.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="标签" prop="tags">
          <el-input v-model="taskForm.tags" placeholder="多个标签用逗号分隔" />
        </el-form-item>
        <el-form-item label="关联资讯" prop="relatedNewsTitle">
          <div style="display: flex; gap: 8px; width: 100%">
            <el-input v-model="taskForm.relatedNewsTitle" placeholder="资讯标题" />
            <el-button @click="openNewsPicker">选择资讯</el-button>
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="taskDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSaveTask">确定</el-button>
      </template>
    </el-dialog>

    <!-- 状态流转对话框 -->
    <el-dialog v-model="statusDialogVisible" title="任务状态流转" width="450px" destroy-on-close>
      <el-form :model="statusForm" label-width="80px">
        <el-form-item label="当前状态">
          <el-tag :type="getStatusTag(currentTask?.status).type">
            {{ getStatusTag(currentTask?.status).label }}
          </el-tag>
        </el-form-item>
        <el-form-item label="目标状态">
          <el-select v-model="statusForm.status" placeholder="请选择目标状态" style="width: 100%">
            <el-option v-for="s in availableStatuses" :key="s.value" :label="s.label" :value="s.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="statusForm.remark" type="textarea" :rows="2" placeholder="可选" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="statusDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleStatusChange">确定</el-button>
      </template>
    </el-dialog>

    <!-- 资讯选择对话框 -->
    <el-dialog v-model="newsPickerVisible" title="选择关联资讯" width="700px" destroy-on-close>
      <el-input v-model="newsSearchKeyword" placeholder="搜索资讯" :prefix-icon="Search" style="margin-bottom: 16px" @keyup.enter="handleNewsSearch" />
      <div style="max-height: 400px; overflow-y: auto">
        <div v-for="item in newsList" :key="item.id" class="news-item" style="cursor: pointer; padding: 8px"
             @click="selectNews(item)">
          <div style="font-weight: 500">{{ item.title }}</div>
          <div style="font-size: 12px; color: #909399; margin-top: 4px">
            {{ item.author }} · {{ item.time }} · ⭐ {{ item.score }}
          </div>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Search, Plus, Download } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useTaskStore } from '@/stores/task'
import { useUserStore } from '@/stores/user'
import { statusOptions, priorityOptions, getStatusTag, getPriorityTag } from '@/utils/constants'
import { changeTaskStatus, exportTasks } from '@/api/task'
import { getAllInterns } from '@/api/auth'
import { getTopNews, searchNews } from '@/api/news'

const router = useRouter()
const taskStore = useTaskStore()
const userStore = useUserStore()

const interns = ref([])
const taskDialogVisible = ref(false)
const statusDialogVisible = ref(false)
const newsPickerVisible = ref(false)
const isEdit = ref(false)
const currentTask = ref(null)
const taskFormRef = ref(null)
const newsSearchKeyword = ref('')
const newsList = ref([])

const currentPage = computed({
  get: () => taskStore.currentPage + 1,
  set: (val) => taskStore.setFilter('page', val - 1),
})

const taskForm = reactive({
  id: null,
  title: '',
  description: '',
  priority: 'MEDIUM',
  deadline: '',
  assigneeId: null,
  relatedNewsUrl: '',
  relatedNewsTitle: '',
  tags: '',
})

const statusForm = reactive({
  status: '',
  remark: '',
})

const taskRules = {
  title: [{ required: true, message: '请输入任务标题', trigger: 'blur' }],
  priority: [{ required: true, message: '请选择优先级', trigger: 'change' }],
}

// 根据当前状态获取可流转的状态
const availableStatuses = computed(() => {
  if (!currentTask.value) return statusOptions
  const current = currentTask.value.status
  const transitions = {
    TODO: ['IN_PROGRESS', 'CANCELLED'],
    IN_PROGRESS: ['IN_REVIEW', 'TODO', 'CANCELLED'],
    IN_REVIEW: ['DONE', 'IN_PROGRESS', 'CANCELLED'],
    DONE: [],
    CANCELLED: [],
  }
  const available = transitions[current] || []
  return statusOptions.filter(s => available.includes(s.value))
})

function openCreateDialog() {
  isEdit.value = false
  Object.assign(taskForm, {
    id: null, title: '', description: '', priority: 'MEDIUM',
    deadline: '', assigneeId: null, relatedNewsUrl: '', relatedNewsTitle: '', tags: '',
  })
  taskDialogVisible.value = true
}

function openEditDialog(task) {
  isEdit.value = true
  currentTask.value = task
  Object.assign(taskForm, {
    id: task.id,
    title: task.title,
    description: task.description,
    priority: task.priority,
    deadline: task.deadline,
    assigneeId: task.assigneeId,
    relatedNewsUrl: task.relatedNewsUrl,
    relatedNewsTitle: task.relatedNewsTitle,
    tags: task.tags,
  })
  taskDialogVisible.value = true
}

async function handleSaveTask() {
  const valid = await taskFormRef.value.validate().catch(() => false)
  if (!valid) return

  try {
    if (isEdit.value) {
      await taskStore.updateTask(taskForm.id, taskForm)
    } else {
      await taskStore.createTask(taskForm)
    }
    taskDialogVisible.value = false
  } catch (e) {
    // 错误已在拦截器处理
  }
}

function openStatusDialog(task) {
  currentTask.value = task
  statusForm.status = ''
  statusForm.remark = ''
  statusDialogVisible.value = true
}

async function handleStatusChange() {
  if (!statusForm.status) {
    ElMessage.warning('请选择目标状态')
    return
  }
  try {
    await changeTaskStatus(currentTask.value.id, statusForm)
    ElMessage.success('状态变更成功')
    statusDialogVisible.value = false
    taskStore.fetchTasks()
  } catch (e) {
    // 错误已处理
  }
}

async function handleDelete(task) {
  await ElMessageBox.confirm(`确定删除任务「${task.title}」？`, '确认删除', { type: 'warning' })
  await taskStore.removeTask(task.id)
}

function handleRowClick(row) {
  router.push(`/tasks/${row.id}`)
}

function handleSearch() {
  taskStore.setFilter('page', 0)
  taskStore.fetchTasks()
}

function handleReset() {
  taskStore.resetFilters()
  taskStore.fetchTasks()
}

function handlePageChange(page) {
  taskStore.setFilter('page', page - 1)
  taskStore.fetchTasks()
}

function handleSizeChange(size) {
  taskStore.setFilter('size', size)
  taskStore.setFilter('page', 0)
  taskStore.fetchTasks()
}

async function handleExport() {
  try {
    const res = await exportTasks(taskStore.filters)
    const blob = new Blob([res], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' })
    const link = document.createElement('a')
    link.href = URL.createObjectURL(blob)
    link.download = `tasks_${new Date().toISOString().slice(0, 10)}.xlsx`
    link.click()
    URL.revokeObjectURL(link.href)
    ElMessage.success('导出成功')
  } catch (e) {
    ElMessage.error('导出失败')
  }
}

async function openNewsPicker() {
  newsPickerVisible.value = true
  try {
    const res = await getTopNews()
    newsList.value = res.data || []
  } catch (e) {
    // 静默
  }
}

async function handleNewsSearch() {
  try {
    const res = await searchNews(newsSearchKeyword.value)
    newsList.value = res.data || []
  } catch (e) {
    // 静默
  }
}

function selectNews(item) {
  taskForm.relatedNewsUrl = item.url
  taskForm.relatedNewsTitle = item.title
  newsPickerVisible.value = false
  ElMessage.success('已关联资讯')
}

onMounted(async () => {
  taskStore.fetchTasks()
  if (userStore.isMentor) {
    try {
      const res = await getAllInterns()
      interns.value = res.data || []
    } catch (e) {
      // 静默
    }
  }
})
</script>
