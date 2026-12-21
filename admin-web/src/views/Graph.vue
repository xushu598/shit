<template>
  <div class="graph-page">
    <el-card shadow="never" class="toolbar-card">
      <div class="toolbar">
        <span class="legend">
          <span v-for="(c, i) in categories" :key="i" class="legend-item">
            <span class="dot" :style="{ background: colors[i] }"></span>{{ c }}
          </span>
        </span>
        <el-button :icon="Refresh" @click="load">刷新</el-button>
      </div>
    </el-card>

    <el-card shadow="never">
      <div ref="chartRef" class="chart"></div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount } from 'vue'
import * as echarts from 'echarts'
import { Refresh } from '@element-plus/icons-vue'
import { getGraph } from '@/api/graph'

const chartRef = ref()
const categories = ref([])
const colors = ['#a9362d', '#3f6b5f', '#b98a3c', '#6b4f3a']
let chart = null

async function load() {
  const data = await getGraph()
  categories.value = data.categories.map((c) => c.name)

  const option = {
    title: {
      text: '滁州非遗数字图谱',
      left: 'center',
      textStyle: { fontSize: 18, color: '#201a17', fontFamily: 'Noto Serif SC, Songti SC, serif' }
    },
    tooltip: {
      formatter: (params) => {
        if (params.dataType === 'edge') {
          return `${params.data.sourceName || ''} → ${params.data.targetName || ''}<br/>${params.data.value || ''}`
        }
        return params.data.name
      }
    },
    legend: [{ data: categories.value.map((c) => c), top: 30 }],
    series: [
      {
        type: 'graph',
        layout: 'force',
        data: data.nodes,
        links: data.links,
        categories: data.categories,
        roam: true,
        draggable: true,
        label: {
          show: true,
          position: 'right',
          fontSize: 12
        },
        force: {
          repulsion: 300,
          edgeLength: [80, 180],
          gravity: 0.08
        },
        lineStyle: {
          color: 'source',
          curveness: 0.1
        },
        emphasis: {
          focus: 'adjacency',
          lineStyle: { width: 3 }
        }
      }
    ]
  }

  // 补充边的显示名（ECharts 需要 sourceName/targetName 在节点上映射）
  option.series[0].links = data.links.map((l) => {
    const sn = data.nodes.find((n) => n.id === l.source)
    const tn = data.nodes.find((n) => n.id === l.target)
    return { ...l, sourceName: sn?.name, targetName: tn?.name }
  })

  chart.setOption(option, true)
}

function handleResize() {
  chart && chart.resize()
}

onMounted(() => {
  chart = echarts.init(chartRef.value)
  load()
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  chart && chart.dispose()
})
</script>

<style lang="scss" scoped>
.toolbar-card {
  margin-bottom: 16px;

  .toolbar {
    display: flex;
    align-items: center;
    justify-content: space-between;

    .legend {
      display: flex;
      gap: 20px;

      .legend-item {
        display: flex;
        align-items: center;
        gap: 6px;
        font-size: 14px;
        color: #606266;

        .dot {
          width: 12px;
          height: 12px;
          border-radius: 50%;
          display: inline-block;
        }
      }
    }
  }
}

.chart {
  width: 100%;
  height: calc(100vh - 220px);
  min-height: 500px;
}
</style>
