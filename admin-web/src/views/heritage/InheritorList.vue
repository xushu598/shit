<template>
  <div>
    <el-card shadow="never" class="filter-card">
      <el-form inline>
        <el-form-item label="姓名">
          <el-input v-model="query.name" placeholder="输入姓名" clearable style="width: 180px" @keyup.enter="load" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="load">查询</el-button>
          <el-button :icon="Refresh" @click="reset">重置</el-button>
          <el-button type="success" :icon="Plus" @click="openDialog()">新增传承人</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never">
      <el-table :data="list" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="name" label="姓名" width="120" />
        <el-table-column label="性别" width="80">
          <template #default="{ row }">{{ ['未知', '男', '女'][row.gender] }}</template>
        </el-table-column>
        <el-table-column prop="birthYear" label="出生年份" width="100" />
        <el-table-column prop="level" label="级别" width="100" />
        <el-table-column prop="projectName" label="关联项目" min-width="180" />
        <el-table-column prop="regionName" label="地域" width="120" />
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openDialog(row)">编辑</el-button>
            <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        class="pagination"
        layout="total, sizes, prev, pager, next"
        :total="total"
        :page-sizes="[10, 20, 50]"
        v-model:current-page="query.current"
        v-model:page-size="query.size"
        @current-change="load"
        @size-change="load"
      />
    </el-card>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑传承人' : '新增传承人'" width="600px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="姓名" prop="name">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="性别">
          <el-radio-group v-model="form.gender">
            <el-radio :value="1">男</el-radio>
            <el-radio :value="2">女</el-radio>
            <el-radio :value="0">未知</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="出生年份">
          <el-input v-model="form.birthYear" placeholder="如 1965" />
        </el-form-item>
        <el-form-item label="级别">
          <el-select v-model="form.level" style="width: 100%">
            <el-option label="国家级" value="国家级" />
            <el-option label="省级" value="省级" />
            <el-option label="市级" value="市级" />
            <el-option label="县级" value="县级" />
          </el-select>
        </el-form-item>
        <el-form-item label="关联项目">
          <el-select v-model="form.heritageProjectId" filterable placeholder="选择项目" style="width: 100%">
            <el-option v-for="p in projectList" :key="p.id" :label="p.name" :value="p.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="地域">
          <el-select v-model="form.regionId" placeholder="选择地域" style="width: 100%">
            <el-option v-for="r in regionList" :key="r.id" :label="r.name" :value="r.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="照片">
          <el-input v-model="form.avatar" placeholder="图片URL" />
        </el-form-item>
        <el-form-item label="简介">
          <el-input v-model="form.biography" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus } from '@element-plus/icons-vue'
import { pageInheritor, saveInheritor, deleteInheritor, regionTree } from '@/api/heritage'
import { pageProject } from '@/api/heritage'

const loading = ref(false)
const saving = ref(false)
const list = ref([])
const total = ref(0)
const projectList = ref([])
const regionList = ref([])

const query = reactive({ current: 1, size: 10, name: '' })

const dialogVisible = ref(false)
const formRef = ref()
const form = reactive({
  id: null, name: '', gender: 1, birthYear: '', level: '',
  heritageProjectId: null, regionId: null, avatar: '', biography: ''
})

const rules = {
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }]
}

async function load() {
  loading.value = true
  try {
    const data = await pageInheritor(query)
    list.value = (data.records || []).slice().sort((a, b) => (a.id || 0) - (b.id || 0))
    total.value = data.total
  } finally {
    loading.value = false
  }
}

function reset() {
  query.name = ''
  query.current = 1
  load()
}

async function loadOptions() {
  const [proj, reg] = await Promise.all([
    pageProject({ current: 1, size: 500 }),
    regionTree()
  ])
  projectList.value = proj.records
  regionList.value = flatten(reg)
}

function flatten(tree) {
  const result = []
  const walk = (nodes, depth) => {
    nodes.forEach((n) => {
      result.push({ ...n, name: '　'.repeat(depth) + n.name })
      if (n.children) walk(n.children, depth + 1)
    })
  }
  walk(tree, 0)
  return result
}

function openDialog(row) {
  if (row) {
    Object.assign(form, row)
  } else {
    Object.assign(form, {
      id: null, name: '', gender: 1, birthYear: '', level: '',
      heritageProjectId: null, regionId: null, avatar: '', biography: ''
    })
  }
  dialogVisible.value = true
}

async function handleSave() {
  await formRef.value.validate()
  saving.value = true
  try {
    await saveInheritor(form)
    ElMessage.success('保存成功')
    dialogVisible.value = false
    load()
  } finally {
    saving.value = false
  }
}

async function handleDelete(row) {
  await ElMessageBox.confirm(`确定删除「${row.name}」吗？`, '提示', { type: 'warning' })
  await deleteInheritor(row.id)
  ElMessage.success('删除成功')
  load()
}

onMounted(() => {
  loadOptions()
  load()
})
</script>

<style lang="scss" scoped>
.filter-card {
  margin-bottom: 16px;
}

.pagination {
  margin-top: 16px;
  justify-content: flex-end;
}
</style>
