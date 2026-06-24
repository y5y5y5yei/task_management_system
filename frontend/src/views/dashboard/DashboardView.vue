<template>
  <div class="page-container">
    <h2 style="margin-bottom: 20px">📊 数据仪表盘</h2>

    <!-- 统计卡片 -->
    <el-row :gutter="16" style="margin-bottom: 20px">
      <el-col :span="4">
        <div class="stat-card" style="background: linear-gradient(135deg, #409eff, #66b1ff)">
          <div class="stat-number" style="color: white">{{ stats.totalTasks }}</div>
          <div class="stat-label" style="color: rgba(255,255,255,0.8)">总任务数</div>
        </div>
      </el-col>
      <el-col :span="4">
        <div class="stat-card" style="background: linear-gradient(135deg, #909399, #a6a9ad)">
          <div class="stat-number" style="color: white">{{ stats.todoCount }}</div>
          <div class="stat-label" style="color: rgba(255,255,255,0.8)">待办</div>
        </div>
      </el-col>
      <el-col :span="4">
        <div class="stat-card" style="background: linear-gradient(135deg, #e6a23c, #ebb563)">
          <div class="stat-number" style="color: white">{{ stats.inProgressCount }}</div>
          <div class="stat-label" style="color: rgba(255,255,255,0.8)">进行中</div>
        </div>
      </el-col>
      <el-col :span="4">
        <div class="stat-card" style="background: linear-gradient(135deg, #67c23a, #85ce61)">
          <div class="stat-number" style="color: white">{{ stats.inReviewCount }}</div>
          <div class="stat-label" style="color: rgba(255,255,255,0.8)">待审核</div>
        </div>
      </el-col>
      <el-col :span="4">
        <div class="stat-card" style="background: linear-gradient(135deg, #f56c6c, #f78989)">
          <div class="stat-number" style="color: white">{{ stats.overdueCount }}</div>
          <div class="stat-label" style="color: rgba(255,255,255,0.8)">逾期</div>
        </div>
      </el-col>
      <el-col :span="4">
        <div class="stat-card" style="background: linear-gradient(135deg, #67c23a, #85ce61)">
          <div class="stat-number" style="color: white">{{ stats.doneCount }}</div>
          <div class="stat-label" style="color: rgba(255,255,255,0.8)">已完成</div>
        </div>
      </el-col>
    </el-row>

    <!-- 图表区域 -->
    <el-row :gutter="16" style="margin-bottom: 20px">
      <!-- 任务状态分布饼图 -->
      <el-col :span="8">
        <el-card shadow="hover">
          <template #header><span>任务状态分布</span></template>
          <v-chart :option="statusPieOption" style="height: 300px" autoresize />
        </el-card>
      </el-col>

      <!-- 优先级分布柱状图 -->
      <el-col :span="8">
        <el-card shadow="hover">
          <template #header><span>优先级分布</span></template>
          <v-chart :option="priorityBarOption" style="height: 300px" autoresize />
        </el-card>
      </el-col>

      <!-- 最近7天任务趋势 -->
      <el-col :span="8">
        <el-card shadow="hover">
          <template #header><span>近7天任务趋势</span></template>
          <v-chart :option="trendLineOption" style="height: 300px" autoresize />
        </el-card>
      </el-col>
    </el-row>

    <!-- 实习生完成率 -->
    <el-row :gutter="16">
      <el-col :span="24">
        <el-card shadow="hover">
          <template #header><span>实习生任务完成率</span></template>
          <v-chart :option="completionRateOption" style="height: 300px" autoresize />
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import VChart from 'vue-echarts'
import { use } from 'echarts/core'
import { PieChart, BarChart, LineChart } from 'echarts/charts'
import { TitleComponent, TooltipComponent, LegendComponent, GridComponent } from 'echarts/components'
import { CanvasRenderer } from 'echarts/renderers'
import { getDashboard } from '@/api/dashboard'

use([PieChart, BarChart, LineChart, TitleComponent, TooltipComponent, LegendComponent, GridComponent, CanvasRenderer])

const stats = ref({
  totalTasks: 0, todoCount: 0, inProgressCount: 0, inReviewCount: 0,
  doneCount: 0, cancelledCount: 0, overdueCount: 0, nearDeadlineCount: 0,
  priorityStats: {}, recentTaskTrend: {}, internCompletionRate: {},
})

async function fetchDashboard() {
  try {
    const res = await getDashboard()
    stats.value = res.data
  } catch (e) {
    // 静默处理
  }
}

const statusPieOption = computed(() => ({
  tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
  legend: { bottom: 0 },
  series: [{
    type: 'pie',
    radius: ['40%', '70%'],
    avoidLabelOverlap: false,
    itemStyle: { borderRadius: 8, borderColor: '#fff', borderWidth: 2 },
    label: { show: true, formatter: '{b}\n{c}' },
    data: [
      { value: stats.value.todoCount, name: '待办', itemStyle: { color: '#409eff' } },
      { value: stats.value.inProgressCount, name: '进行中', itemStyle: { color: '#e6a23c' } },
      { value: stats.value.inReviewCount, name: '待审核', itemStyle: { color: '#67c23a' } },
      { value: stats.value.doneCount, name: '已完成', itemStyle: { color: '#85ce61' } },
      { value: stats.value.cancelledCount, name: '已取消', itemStyle: { color: '#909399' } },
    ].filter(d => d.value > 0),
  }],
}))

const priorityBarOption = computed(() => {
  const ps = stats.value.priorityStats
  return {
    tooltip: { trigger: 'axis' },
    xAxis: { type: 'category', data: ['低', '中', '高', '紧急'] },
    yAxis: { type: 'value' },
    series: [{
      type: 'bar',
      data: [
        { value: ps.LOW || 0, itemStyle: { color: '#67c23a' } },
        { value: ps.MEDIUM || 0, itemStyle: { color: '#e6a23c' } },
        { value: ps.HIGH || 0, itemStyle: { color: '#f56c6c' } },
        { value: ps.URGENT || 0, itemStyle: { color: '#e040fb' } },
      ],
      barWidth: '50%',
      itemStyle: { borderRadius: [4, 4, 0, 0] },
    }],
  }
})

const trendLineOption = computed(() => ({
  tooltip: { trigger: 'axis' },
  xAxis: { type: 'category', data: Object.keys(stats.value.recentTaskTrend) },
  yAxis: { type: 'value', minInterval: 1 },
  series: [{
    type: 'line',
    data: Object.values(stats.value.recentTaskTrend),
    smooth: true,
    areaStyle: { color: 'rgba(64,158,255,0.2)' },
    lineStyle: { color: '#409eff' },
    itemStyle: { color: '#409eff' },
  }],
}))

const completionRateOption = computed(() => {
  const rates = stats.value.internCompletionRate
  const names = Object.keys(rates)
  const values = Object.values(rates).map(v => Math.round(v * 100))
  return {
    tooltip: { trigger: 'axis', formatter: (params) => `${params[0].name}: ${params[0].value}%` },
    xAxis: { type: 'category', data: names },
    yAxis: { type: 'value', max: 100, axisLabel: { formatter: '{value}%' } },
    series: [{
      type: 'bar',
      data: values.map(v => ({
        value: v,
        itemStyle: { color: v >= 80 ? '#67c23a' : v >= 50 ? '#e6a23c' : '#f56c6c' },
      })),
      barWidth: '40%',
      itemStyle: { borderRadius: [4, 4, 0, 0] },
    }],
  }
})

onMounted(() => {
  fetchDashboard()
})
</script>
