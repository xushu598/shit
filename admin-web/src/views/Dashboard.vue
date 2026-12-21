<template>
  <div class="dashboard">
    <!-- 概览卡片 -->
    <el-row :gutter="16">
      <el-col :span="4" v-for="card in overviewCards" :key="card.label">
        <el-card shadow="hover" class="stat-card">
          <div class="stat">
            <div class="stat-icon" :style="{ background: card.color }">
              <el-icon :size="24" color="#fff"><component :is="card.icon" /></el-icon>
            </div>
            <div>
              <div class="stat-value">{{ card.value }}</div>
              <div class="stat-label">{{ card.label }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 图表区 -->
    <el-row :gutter="16">
      <el-col :span="12">
        <el-card shadow="never" class="chart-card">
          <template #header>项目按分类分布</template>
          <div ref="categoryChartRef" class="chart"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="never" class="chart-card">
          <template #header>项目按级别分布</template>
          <div ref="levelChartRef" class="chart"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="16">
      <el-col :span="24">
        <el-card shadow="never" class="chart-card">
          <template #header>项目按地域分布</template>
          <div ref="regionChartRef" class="chart"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 积分榜 -->
    <el-card shadow="never" class="chart-card">
      <template #header>用户积分榜 TOP10</template>
      <el-table :data="pointsRank" stripe>
        <el-table-column type="index" label="排名" width="80" />
        <el-table-column prop="name" label="用户" />
        <el-table-column prop="points" label="积分" width="140">
          <template #default="{ row }">
            <el-tag type="warning">{{ row.points }}</el-tag>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onBeforeUnmount } from 'vue'
import * as echarts from 'echarts'
import { getDashboard } from '@/api/stats'

const data = ref(null)
const categoryChartRef = ref()
const levelChartRef = ref()
const regionChartRef = ref()
const charts = []

const overviewCards = computed(() => {
  const o = data.value?.overview || {}
  const defs = [
    { key: 'project', label: '非遗项目', color: '#a9362d', icon: 'Collection' },
    { key: 'inheritor', label: '传承人', color: '#67c23a', icon: 'User' },
    { key: 'route', label: '主题路线', color: '#e6a23c', icon: 'Share' },
    { key: 'badge', label: '数字徽章', color: '#f56c6c', icon: 'Location' },
    { key: 'question', label: '题库', color: '#9254de', icon: 'EditPen' },
    { key: 'user', label: '用户', color: '#13c2c2', icon: 'UserFilled' }
  ]
  return defs.map((d) => ({ ...d, value: o[d.key] ?? 0 }))
})

const pointsRank = computed(() => data.value?.pointsRank || [])

function pieOption(items, name) {
  return {
    tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
    legend: { bottom: 0, type: 'scroll' },
    series: [
      {
        name,
        type: 'pie',
        radius: ['35%', '65%'],
        center: ['50%', '45%'],
        data: items,
        label: { formatter: '{b}: {c}' },
        emphasis: {
          itemStyle: { shadowBlur: 10, shadowOffsetX: 0, shadowColor: 'rgba(0,0,0,0.3)' }
        }
      }
    ]
  }
}

function barOption(items, name) {
  return {
    tooltip: { trigger: 'axis' },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: { type: 'category', data: items.map((i) => i.name), axisLabel: { rotate: 30 } },
    yAxis: { type: 'value' },
    series: [
      {
        name,
        type: 'bar',
        data: items.map((i) => i.value),
        barMaxWidth: 40,
        itemStyle: { color: '#b98a3c' }
      }
    ]
  }
}

function initChart(ref, option) {
  const chart = echarts.init(ref)
  chart.setOption(option)
  charts.push(chart)
  return chart
}

function handleResize() {
  charts.forEach((c) => c.resize())
}

async function load() {
  const res = await getDashboard()
  data.value = res

  if (res.projectByCategory.length) initChart(categoryChartRef.value, pieOption(res.projectByCategory, '分类'))
  if (res.projectByLevel.length) initChart(levelChartRef.value, pieOption(res.projectByLevel, '级别'))
  if (res.projectByRegion.length) initChart(regionChartRef.value, barOption(res.projectByRegion, '地域'))
}

onMounted(() => {
  load()
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  charts.forEach((c) => c.dispose())
})
</script>

<style lang="scss" scoped>
.stat-card {
  margin-bottom: 16px;

  .stat {
    display: flex;
    align-items: center;
    gap: 12px;

    .stat-icon {
      width: 48px;
      height: 48px;
      border-radius: 8px;
      display: flex;
      align-items: center;
      justify-content: center;
      flex-shrink: 0;
    }

    .stat-value {
      font-size: 24px;
      font-weight: 700;
      color: #303133;
    }

    .stat-label {
      font-size: 13px;
      color: #909399;
    }
  }
}

.chart-card {
  margin-bottom: 16px;
}

.chart {
  width: 100%;
  height: 320px;
}
</style>
