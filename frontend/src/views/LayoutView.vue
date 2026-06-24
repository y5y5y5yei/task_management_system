<template>
  <el-container class="layout-container">
    <!-- 侧边栏 -->
    <el-aside :width="isCollapse ? '64px' : '220px'" class="aside">
      <div class="logo">
        <span v-if="!isCollapse">📋 任务管理</span>
        <span v-else>📋</span>
      </div>
      <el-menu
        :default-active="currentRoute"
        :collapse="isCollapse"
        router
        background-color="#304156"
        text-color="#bfcbd9"
        active-text-color="#409eff"
      >
        <el-menu-item index="/dashboard">
          <el-icon><DataAnalysis /></el-icon>
          <template #title>数据仪表盘</template>
        </el-menu-item>
        <el-menu-item index="/tasks">
          <el-icon><List /></el-icon>
          <template #title>任务管理</template>
        </el-menu-item>
        <el-menu-item index="/news">
          <el-icon><Reading /></el-icon>
          <template #title>技术资讯</template>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <!-- 顶部导航 -->
      <el-header class="header">
        <div class="header-left">
          <el-icon class="collapse-btn" @click="isCollapse = !isCollapse">
            <Fold v-if="!isCollapse" />
            <Expand v-else />
          </el-icon>
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/dashboard' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item v-if="$route.meta.title">{{ $route.meta.title }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="header-right">
          <el-badge :value="reminderCount" :hidden="reminderCount === 0" class="reminder-badge">
            <el-icon :size="20" style="cursor: pointer" @click="showReminders">
              <Bell />
            </el-icon>
          </el-badge>
          <el-dropdown trigger="click">
            <span class="user-info">
              <el-avatar :size="32" style="background: #409eff">
                {{ userStore.userName?.charAt(0) }}
              </el-avatar>
              <span class="user-name">{{ userStore.userName }}</span>
              <span class="user-role">{{ roleMap[userStore.role] }}</span>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="handleLogout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <!-- 主内容 -->
      <el-main class="main-content">
        <router-view />
      </el-main>
    </el-container>

    <!-- 提醒弹窗 -->
    <el-dialog v-model="reminderDialogVisible" title="⏰ 截止日期提醒" width="600px">
      <div v-if="reminders.overdue.length > 0">
        <h4 style="color: #f56c6c">⚠️ 逾期任务 ({{ reminders.overdue.length }})</h4>
        <el-table :data="reminders.overdue" size="small" style="margin-bottom: 16px">
          <el-table-column prop="title" label="任务" />
          <el-table-column prop="deadline" label="截止日期" width="120" />
        </el-table>
      </div>
      <div v-if="reminders.nearDeadline.length > 0">
        <h4 style="color: #e6a23c">📋 即将到期 ({{ reminders.nearDeadline.length }})</h4>
        <el-table :data="reminders.nearDeadline" size="small">
          <el-table-column prop="title" label="任务" />
          <el-table-column prop="deadline" label="截止日期" width="120" />
        </el-table>
      </div>
      <div v-if="reminders.overdue.length === 0 && reminders.nearDeadline.length === 0">
        <el-empty description="暂无提醒" />
      </div>
    </el-dialog>
  </el-container>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { DataAnalysis, List, Reading, Fold, Expand, Bell } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import { roleMap } from '@/utils/constants'
import { getOverdueTasks, getNearDeadlineTasks } from '@/api/task'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const isCollapse = ref(false)
const reminderDialogVisible = ref(false)
const reminders = ref({ overdue: [], nearDeadline: [] })

const currentRoute = computed(() => route.path)
const reminderCount = computed(() => reminders.value.overdue.length + reminders.value.nearDeadline.length)

async function fetchReminders() {
  try {
    const [overdueRes, nearRes] = await Promise.all([
      getOverdueTasks(),
      getNearDeadlineTasks(),
    ])
    reminders.value.overdue = overdueRes.data || []
    reminders.value.nearDeadline = nearRes.data || []
  } catch (e) {
    // 静默处理
  }
}

function showReminders() {
  reminderDialogVisible.value = true
}

function handleLogout() {
  userStore.logout()
  router.push('/login')
}

onMounted(() => {
  fetchReminders()
})
</script>

<style scoped>
.layout-container {
  height: 100vh;
}

.aside {
  background-color: #304156;
  transition: width 0.3s;
  overflow: hidden;
}

.logo {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 18px;
  font-weight: bold;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
  white-space: nowrap;
}

.header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  border-bottom: 1px solid #ebeef5;
  background: white;
  padding: 0 20px;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.collapse-btn {
  font-size: 20px;
  cursor: pointer;
  color: #606266;
}

.collapse-btn:hover {
  color: #409eff;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 20px;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
}

.user-name {
  font-size: 14px;
  color: #303133;
}

.user-role {
  font-size: 12px;
  color: #909399;
  padding: 2px 8px;
  background: #f0f2f5;
  border-radius: 4px;
}

.main-content {
  background-color: #f0f2f5;
  overflow-y: auto;
}

.reminder-badge {
  display: flex;
  align-items: center;
}
</style>
