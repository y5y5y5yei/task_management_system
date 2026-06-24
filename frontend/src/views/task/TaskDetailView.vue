<template>
  <div class="page-container">
    <el-page-header @back="router.push('/tasks')" style="margin-bottom: 20px">
      <template #content>
        <span>任务详情</span>
      </template>
    </el-page-header>

    <el-row :gutter="16">
      <!-- 左侧任务信息 -->
      <el-col :span="16">
        <el-card shadow="hover" v-loading="loading">
          <div v-if="task">
            <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px">
              <h2>{{ task.title }}</h2>
              <div>
                <el-tag :type="getStatusTag(task.status).type" size="large">
                  {{ getStatusTag(task.status).label }}
                </el-tag>
                <el-tag :class="'priority-' + task.priority.toLowerCase()" size="large" style="margin-left: 8px">
                  {{ getPriorityTag(task.priority).label }}
                </el-tag>
              </div>
            </div>

            <el-descriptions :column="2" border style="margin-bottom: 20px">
              <el-descriptions-item label="创建人">{{ task.creatorName }}</el-descriptions-item>
              <el-descriptions-item label="指派人">{{ task.assigneeName || '未指派' }}</el-descriptions-item>
              <el-descriptions-item label="截止日期">
                <span :style="{ color: task.overdue ? '#f56c6c' : task.nearDeadline ? '#e6a23c' : '' }">
                  {{ task.deadline || '未设置' }}
                  <el-tag v-if="task.overdue" type="danger" size="small">逾期</el-tag>
                  <el-tag v-if="task.nearDeadline" type="warning" size="small">即将到期</el-tag>
                </span>
              </el-descriptions-item>
              <el-descriptions-item label="标签">{{ task.tags || '无' }}</el-descriptions-item>
              <el-descriptions-item label="创建时间">{{ task.createdAt }}</el-descriptions-item>
              <el-descriptions-item label="更新时间">{{ task.updatedAt }}</el-descriptions-item>
            </el-descriptions>

            <div style="margin-bottom: 20px">
              <h4>任务描述</h4>
              <div style="padding: 12px; background: #f5f7fa; border-radius: 4px; min-height: 60px; white-space: pre-wrap">
                {{ task.description || '暂无描述' }}
              </div>
            </div>

            <!-- 关联资讯 -->
            <div v-if="task.relatedNewsTitle" style="margin-bottom: 20px">
              <h4>📎 关联资讯</h4>
              <el-link type="primary" :href="task.relatedNewsUrl" target="_blank">
                {{ task.relatedNewsTitle }}
              </el-link>
            </div>

            <!-- 状态流转 -->
            <div style="margin-bottom: 20px">
              <h4>状态变更</h4>
              <el-timeline>
                <el-timeline-item v-for="log in statusLogs" :key="log.id"
                  :timestamp="log.changedAt" placement="top">
                  <el-tag size="small">{{ statusMap[log.fromStatus]?.label || log.fromStatus }}</el-tag>
                  <span style="margin: 0 8px">→</span>
                  <el-tag size="small" :type="statusMap[log.toStatus]?.type || 'info'">
                    {{ statusMap[log.toStatus]?.label || log.toStatus }}
                  </el-tag>
                  <span v-if="log.remark" style="color: #909399; margin-left: 8px; font-size: 12px">
                    ({{ log.remark }})
                  </span>
                </el-timeline-item>
              </el-timeline>
              <el-empty v-if="statusLogs.length === 0" description="暂无状态变更记录" :image-size="60" />
            </div>
          </div>
        </el-card>
      </el-col>

      <!-- 右侧评论区 -->
      <el-col :span="8">
        <el-card shadow="hover">
          <template #header>
            <span>💬 评论 ({{ comments.length }})</span>
          </template>
          <div style="margin-bottom: 16px">
            <el-input v-model="commentForm.content" type="textarea" :rows="3" placeholder="发表评论..." />
            <el-button type="primary" style="margin-top: 8px; width: 100%" @click="handleAddComment">
              发表评论
            </el-button>
          </div>
          <div style="max-height: 400px; overflow-y: auto">
            <div v-for="c in comments" :key="c.id"
                 style="padding: 12px 0; border-bottom: 1px solid #ebeef5">
              <div style="display: flex; justify-content: space-between; margin-bottom: 4px">
                <span style="font-weight: 500; color: #303133">{{ c.userName }}</span>
                <el-tag size="small" :type="c.userRole === 'MENTOR' ? 'warning' : ''">
                  {{ roleMap[c.userRole] }}
                </el-tag>
              </div>
              <div style="font-size: 14px; color: #606266; white-space: pre-wrap">{{ c.content }}</div>
              <div style="font-size: 12px; color: #c0c4cc; margin-top: 4px">{{ c.createdAt }}</div>
            </div>
            <el-empty v-if="comments.length === 0" description="暂无评论" :image-size="60" />
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getTaskById, getStatusLog, changeTaskStatus } from '@/api/task'
import { getComments, addComment } from '@/api/comment'
import { getStatusTag, getPriorityTag, statusMap, roleMap } from '@/utils/constants'
import { ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()
const taskId = route.params.id

const loading = ref(true)
const task = ref(null)
const statusLogs = ref([])
const comments = ref([])

const commentForm = reactive({ content: '' })

async function fetchTask() {
  loading.value = true
  try {
    const res = await getTaskById(taskId)
    task.value = res.data
  } finally {
    loading.value = false
  }
}

async function fetchStatusLogs() {
  try {
    const res = await getStatusLog(taskId)
    statusLogs.value = res.data || []
  } catch (e) { /* 静默 */ }
}

async function fetchComments() {
  try {
    const res = await getComments(taskId)
    comments.value = res.data || []
  } catch (e) { /* 静默 */ }
}

async function handleAddComment() {
  if (!commentForm.content.trim()) {
    ElMessage.warning('请输入评论内容')
    return
  }
  try {
    await addComment(taskId, commentForm)
    commentForm.content = ''
    fetchComments()
    ElMessage.success('评论成功')
  } catch (e) { /* 已处理 */ }
}

onMounted(() => {
  fetchTask()
  fetchStatusLogs()
  fetchComments()
})
</script>
