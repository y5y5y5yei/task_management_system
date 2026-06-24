<template>
  <div class="page-container">
    <h2 style="margin-bottom: 20px">📰 技术资讯</h2>

    <!-- 搜索栏 -->
    <el-card shadow="never" style="margin-bottom: 20px">
      <div style="display: flex; gap: 12px; align-items: center">
        <el-input v-model="keyword" placeholder="搜索资讯标题" :prefix-icon="Search"
                  clearable style="width: 400px" @keyup.enter="handleSearch" @clear="handleSearch" />
        <el-button type="primary" @click="handleSearch">搜索</el-button>
        <el-button @click="fetchNews">
          <el-icon><Refresh /></el-icon> 刷新
        </el-button>
      </div>
    </el-card>

    <!-- 资讯列表 -->
    <el-card shadow="hover">
      <div v-loading="loading">
        <div v-for="item in newsList" :key="item.id" class="news-item"
             style="padding: 16px; display: flex; justify-content: space-between; align-items: flex-start">
          <div style="flex: 1">
            <div style="display: flex; align-items: center; gap: 8px">
              <el-tag v-if="item.type" size="small" type="info">{{ item.type }}</el-tag>
              <a :href="item.url" target="_blank" style="font-size: 16px; font-weight: 500; color: #303133; text-decoration: none; line-height: 1.5">
                {{ item.title }}
              </a>
            </div>
            <div style="font-size: 13px; color: #909399; margin-top: 8px">
              <span v-if="item.author">👤 {{ item.author }}</span>
              <span v-if="item.time" style="margin-left: 16px">🕐 {{ item.time }}</span>
              <span v-if="item.score" style="margin-left: 16px">⭐ {{ item.score }}</span>
            </div>
          </div>
          <el-button size="small" type="primary" plain @click="associateToTask(item)">
            关联到任务
          </el-button>
        </div>
        <el-empty v-if="!loading && newsList.length === 0" description="暂无资讯数据" />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { Search, Refresh } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { getTopNews, searchNews } from '@/api/news'
import { useRouter } from 'vue-router'

const router = useRouter()
const newsList = ref([])
const loading = ref(false)
const keyword = ref('')

async function fetchNews() {
  loading.value = true
  try {
    const res = await getTopNews()
    newsList.value = res.data || []
  } finally {
    loading.value = false
  }
}

async function handleSearch() {
  if (!keyword.value) {
    fetchNews()
    return
  }
  loading.value = true
  try {
    const res = await searchNews(keyword.value)
    newsList.value = res.data || []
  } finally {
    loading.value = false
  }
}

function associateToTask(item) {
  // 将资讯信息存入localStorage，任务创建时自动读取
  localStorage.setItem('pendingNewsAssociation', JSON.stringify({
    url: item.url,
    title: item.title,
  }))
  ElMessage.success('已选择资讯，创建/编辑任务时将自动关联')
  router.push('/tasks')
}

onMounted(() => {
  fetchNews()
})
</script>
