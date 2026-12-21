<template>
  <div>
    <el-card shadow="never" class="route-head">
      <div class="head-left">
        <div class="route-title">{{ routeInfo.name || '路线配置' }}</div>
        <div class="route-meta">
          <span>{{ routeInfo.code }}</span>
          <span v-if="routeInfo.theme">{{ routeInfo.theme }}</span>
        </div>
      </div>
      <el-button @click="router.back()">返回</el-button>
    </el-card>

    <el-tabs v-model="activeTab" class="tabs">
      <el-tab-pane label="路线点位" name="stops">
        <el-card shadow="never">
          <div class="toolbar">
            <el-button type="primary" :icon="Plus" @click="openStop()">新增点位</el-button>
          </div>
          <el-table :data="stops" v-loading="loadingStops" stripe>
            <el-table-column prop="stopOrder" label="顺序" width="70" />
            <el-table-column prop="name" label="点位名称" min-width="160" />
            <el-table-column prop="address" label="地址" min-width="200" />
            <el-table-column prop="locationPrecision" label="精度" width="100" />
            <el-table-column prop="projectId" label="项目ID" width="90" />
            <el-table-column label="可完成" width="90">
              <template #default="{ row }">
                <el-tag :type="row.completable === 1 ? 'success' : 'info'">
                  {{ row.completable === 1 ? '是' : '否' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="160" fixed="right">
              <template #default="{ row }">
                <el-button link type="primary" @click="openStop(row)">编辑</el-button>
                <el-button link type="danger" @click="removeStop(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-tab-pane>

      <el-tab-pane label="路线任务" name="tasks">
        <el-card shadow="never">
          <div class="toolbar">
            <el-button type="primary" :icon="Plus" @click="openTask()">新增任务</el-button>
          </div>
          <el-table :data="tasks" v-loading="loadingTasks" stripe>
            <el-table-column prop="id" label="ID" width="70" />
            <el-table-column prop="stopId" label="点位ID" width="90" />
            <el-table-column prop="title" label="任务标题" min-width="180" />
            <el-table-column prop="taskType" label="类型" width="90" />
            <el-table-column label="必做" width="80">
              <template #default="{ row }">
                {{ row.required === 1 ? '是' : '否' }}
              </template>
            </el-table-column>
            <el-table-column prop="sort" label="排序" width="80" />
            <el-table-column label="操作" width="160" fixed="right">
              <template #default="{ row }">
                <el-button link type="primary" @click="openTask(row)">编辑</el-button>
                <el-button link type="danger" @click="removeTask(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-tab-pane>

      <el-tab-pane label="资料来源" name="sources">
        <el-card shadow="never">
          <div class="toolbar">
            <el-button type="primary" :icon="Plus" @click="openSource()">新增来源</el-button>
          </div>
          <el-table :data="sources" v-loading="loadingSources" stripe>
            <el-table-column prop="id" label="ID" width="70" />
            <el-table-column prop="bizType" label="关联类型" width="120" />
            <el-table-column prop="bizId" label="关联ID" width="90" />
            <el-table-column prop="title" label="来源标题" min-width="220" />
            <el-table-column prop="publisher" label="发布单位" min-width="150" />
            <el-table-column prop="confidence" label="可信度" width="100" />
            <el-table-column label="操作" width="160" fixed="right">
              <template #default="{ row }">
                <el-button link type="primary" @click="openSource(row)">编辑</el-button>
                <el-button link type="danger" @click="removeSource(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-tab-pane>
    </el-tabs>

    <el-dialog v-model="stopVisible" :title="stopForm.id ? '编辑点位' : '新增点位'" width="640px">
      <el-form :model="stopForm" label-width="100px">
        <el-form-item label="点位名称"><el-input v-model="stopForm.name" /></el-form-item>
        <el-form-item label="顺序"><el-input-number v-model="stopForm.stopOrder" :min="1" /></el-form-item>
        <el-form-item label="地址"><el-input v-model="stopForm.address" /></el-form-item>
        <el-form-item label="经度"><el-input-number v-model="stopForm.longitude" :precision="6" /></el-form-item>
        <el-form-item label="纬度"><el-input-number v-model="stopForm.latitude" :precision="6" /></el-form-item>
        <el-form-item label="坐标来源"><el-input v-model="stopForm.coordinateSource" /></el-form-item>
        <el-form-item label="精度">
          <el-select v-model="stopForm.locationPrecision">
            <el-option label="POI" value="poi" />
            <el-option label="近似" value="approximate" />
            <el-option label="县域" value="county" />
            <el-option label="未核验" value="unverified" />
          </el-select>
        </el-form-item>
        <el-form-item label="关联项目">
          <el-select v-model="stopForm.projectId" filterable style="width: 100%">
            <el-option v-for="p in projects" :key="p.id" :label="p.name" :value="p.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="介绍"><el-input v-model="stopForm.description" type="textarea" :rows="2" /></el-form-item>
        <el-form-item label="来源地址"><el-input v-model="stopForm.sourceUrl" /></el-form-item>
        <el-form-item label="可完成"><el-switch v-model="stopForm.completable" :active-value="1" :inactive-value="0" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="stopVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="saveStopForm">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="taskVisible" :title="taskForm.id ? '编辑任务' : '新增任务'" width="620px">
      <el-form :model="taskForm" label-width="100px">
        <el-form-item label="所属点位">
          <el-input-number v-model="taskForm.stopId" :min="1" />
        </el-form-item>
        <el-form-item label="任务标题"><el-input v-model="taskForm.title" /></el-form-item>
        <el-form-item label="任务类型">
          <el-select v-model="taskForm.taskType">
            <el-option label="阅读" value="READ" />
            <el-option label="问答" value="QUIZ" />
            <el-option label="扫码" value="SCAN" />
          </el-select>
        </el-form-item>
        <el-form-item label="任务说明"><el-input v-model="taskForm.content" type="textarea" :rows="3" /></el-form-item>
        <el-form-item label="选项JSON"><el-input v-model="taskForm.options" type="textarea" :rows="2" /></el-form-item>
        <el-form-item label="答案"><el-input v-model="taskForm.answer" /></el-form-item>
        <el-form-item label="必做"><el-switch v-model="taskForm.required" :active-value="1" :inactive-value="0" /></el-form-item>
        <el-form-item label="排序"><el-input-number v-model="taskForm.sort" :min="0" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="taskVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="saveTaskForm">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="sourceVisible" :title="sourceForm.id ? '编辑来源' : '新增来源'" width="640px">
      <el-form :model="sourceForm" label-width="100px">
        <el-form-item label="关联类型">
          <el-select v-model="sourceForm.bizType">
            <el-option label="项目" value="project" />
            <el-option label="传承人" value="inheritor" />
            <el-option label="路线" value="route" />
            <el-option label="点位" value="route_stop" />
          </el-select>
        </el-form-item>
        <el-form-item label="关联ID"><el-input-number v-model="sourceForm.bizId" :min="1" /></el-form-item>
        <el-form-item label="来源标题"><el-input v-model="sourceForm.title" /></el-form-item>
        <el-form-item label="来源网址"><el-input v-model="sourceForm.url" /></el-form-item>
        <el-form-item label="发布单位"><el-input v-model="sourceForm.publisher" /></el-form-item>
        <el-form-item label="发布时间"><el-input v-model="sourceForm.publishDate" /></el-form-item>
        <el-form-item label="访问日期"><el-date-picker v-model="sourceForm.accessDate" value-format="YYYY-MM-DD" type="date" /></el-form-item>
        <el-form-item label="可信度">
          <el-select v-model="sourceForm.confidence">
            <el-option label="官方" value="official" />
            <el-option label="媒体" value="media" />
            <el-option label="地图" value="map" />
            <el-option label="未核验" value="unverified" />
          </el-select>
        </el-form-item>
        <el-form-item label="媒体授权">
          <el-select v-model="sourceForm.licenseStatus">
            <el-option label="已授权" value="authorized" />
            <el-option label="公共领域" value="public_domain" />
            <el-option label="未核验" value="unverified" />
            <el-option label="不适用" value="not_required" />
          </el-select>
        </el-form-item>
        <el-form-item label="归档路径"><el-input v-model="sourceForm.capturePath" /></el-form-item>
        <el-form-item label="备注"><el-input v-model="sourceForm.remark" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="sourceVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="saveSourceForm">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import {
  listStops, saveStop, deleteStop,
  listTasks, saveTask, deleteTask,
  listSources, saveSource, deleteSource,
  getRoute
} from '@/api/route'
import { pageProject } from '@/api/heritage'

const route = useRoute()
const router = useRouter()
const routeId = Number(route.params.id)

const routeInfo = reactive({ id: routeId, name: '', code: '', theme: '' })
const activeTab = ref('stops')
const saving = ref(false)

const stops = ref([])
const tasks = ref([])
const sources = ref([])
const projects = ref([])
const loadingStops = ref(false)
const loadingTasks = ref(false)
const loadingSources = ref(false)

const stopVisible = ref(false)
const taskVisible = ref(false)
const sourceVisible = ref(false)

const emptyStop = () => ({
  id: null, routeId, stopOrder: 1, name: '', address: '',
  longitude: null, latitude: null, coordinateSource: '',
  locationPrecision: 'approximate', projectId: null, description: '',
  sourceUrl: '', completable: 1, status: 1
})
const emptyTask = () => ({
  id: null, routeId, stopId: null, title: '', taskType: 'READ',
  content: '', options: '', answer: '', required: 1, sort: 0, status: 1
})
const emptySource = () => ({
  id: null, bizType: 'route', bizId: routeId, title: '', url: '',
  publisher: '', publishDate: '', accessDate: '', confidence: 'unverified',
  licenseStatus: 'unverified', capturePath: '', remark: ''
})

const stopForm = reactive(emptyStop())
const taskForm = reactive(emptyTask())
const sourceForm = reactive(emptySource())

async function loadStops() {
  loadingStops.value = true
  try {
    stops.value = await listStops(routeId)
  } finally {
    loadingStops.value = false
  }
}

async function loadTasks() {
  loadingTasks.value = true
  try {
    tasks.value = await listTasks(routeId)
  } finally {
    loadingTasks.value = false
  }
}

async function loadSources() {
  loadingSources.value = true
  try {
    sources.value = await listSources({ bizType: 'route', bizId: routeId })
  } finally {
    loadingSources.value = false
  }
}

async function loadProjects() {
  const data = await pageProject({ current: 1, size: 500 })
  projects.value = data.records
}

async function loadRouteInfo() {
  const data = await getRoute(routeId)
  Object.assign(routeInfo, data)
}

function openStop(row) {
  Object.assign(stopForm, row ? { ...row, routeId } : emptyStop())
  stopVisible.value = true
}

function openTask(row) {
  Object.assign(taskForm, row ? { ...row, routeId } : emptyTask())
  taskVisible.value = true
}

function openSource(row) {
  Object.assign(sourceForm, row ? { ...row } : emptySource())
  sourceVisible.value = true
}

async function saveStopForm() {
  saving.value = true
  try {
    await saveStop(stopForm)
    ElMessage.success('保存成功')
    stopVisible.value = false
    loadStops()
  } finally {
    saving.value = false
  }
}

async function saveTaskForm() {
  saving.value = true
  try {
    await saveTask(taskForm)
    ElMessage.success('保存成功')
    taskVisible.value = false
    loadTasks()
  } finally {
    saving.value = false
  }
}

async function saveSourceForm() {
  saving.value = true
  try {
    await saveSource(sourceForm)
    ElMessage.success('保存成功')
    sourceVisible.value = false
    loadSources()
  } finally {
    saving.value = false
  }
}

async function removeStop(row) {
  await ElMessageBox.confirm(`确定删除「${row.name}」吗？`, '提示', { type: 'warning' })
  await deleteStop(row.id)
  ElMessage.success('删除成功')
  loadStops()
}

async function removeTask(row) {
  await ElMessageBox.confirm(`确定删除「${row.title}」吗？`, '提示', { type: 'warning' })
  await deleteTask(row.id)
  ElMessage.success('删除成功')
  loadTasks()
}

async function removeSource(row) {
  await ElMessageBox.confirm(`确定删除「${row.title}」吗？`, '提示', { type: 'warning' })
  await deleteSource(row.id)
  ElMessage.success('删除成功')
  loadSources()
}

onMounted(() => {
  loadRouteInfo()
  loadStops()
  loadTasks()
  loadSources()
  loadProjects()
})
</script>

<style lang="scss" scoped>
.route-head {
  margin-bottom: 16px;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.route-title {
  font-size: 20px;
  font-weight: 600;
  color: #303133;
}

.route-meta {
  margin-top: 6px;
  color: #909399;
  display: flex;
  gap: 16px;
}

.toolbar {
  margin-bottom: 16px;
}
</style>
