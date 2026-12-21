<template>
  <div>
    <!-- 筛选栏 -->
    <el-card shadow="never" class="filter-card">
      <el-form inline>
        <el-form-item label="项目名称">
          <el-input v-model="query.name" placeholder="输入名称" clearable style="width: 180px" @keyup.enter="load" />
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="query.categoryId" placeholder="全部" clearable style="width: 160px">
            <el-option v-for="c in categoryList" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="地域">
          <el-select v-model="query.regionId" placeholder="全部" clearable style="width: 160px">
            <el-option v-for="r in regionList" :key="r.id" :label="r.name" :value="r.id" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="load">查询</el-button>
          <el-button :icon="Refresh" @click="reset">重置</el-button>
          <el-button type="success" :icon="Plus" @click="openDialog()">新增项目</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 表格 -->
    <el-card shadow="never">
      <el-table :data="list" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="name" label="项目名称" min-width="180" />
        <el-table-column prop="categoryName" label="分类" width="140" />
        <el-table-column prop="regionName" label="地域" width="120" />
        <el-table-column prop="level" label="级别" width="100" />
        <el-table-column prop="batch" label="批次" width="120" />
        <el-table-column prop="protectionUnit" label="保护单位" min-width="160" />
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'">
              {{ row.status === 1 ? '上架' : '下架' }}
            </el-tag>
          </template>
        </el-table-column>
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

    <!-- 新增/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑项目' : '新增项目'" width="600px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="项目名称" prop="name">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="分类" prop="categoryId">
          <el-select v-model="form.categoryId" placeholder="选择分类" style="width: 100%">
            <el-option v-for="c in categoryList" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="地域" prop="regionId">
          <el-select v-model="form.regionId" placeholder="选择地域" style="width: 100%">
            <el-option v-for="r in regionList" :key="r.id" :label="r.name" :value="r.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="级别">
          <el-select v-model="form.level" placeholder="选择级别" style="width: 100%">
            <el-option label="国家级" value="国家级" />
            <el-option label="省级" value="省级" />
            <el-option label="市级" value="市级" />
            <el-option label="县级" value="县级" />
          </el-select>
        </el-form-item>
        <el-form-item label="批次">
          <el-input v-model="form.batch" />
        </el-form-item>
        <el-form-item label="保护单位">
          <el-input v-model="form.protectionUnit" />
        </el-form-item>
        <el-form-item label="封面图">
          <el-input v-model="form.coverImage" placeholder="图片URL" />
        </el-form-item>
        <el-form-item label="简介">
          <el-input v-model="form.description" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">上架</el-radio>
            <el-radio :value="0">下架</el-radio>
          </el-radio-group>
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
import { pageProject, saveProject, deleteProject, categoryTree, regionTree } from '@/api/heritage'

const loading = ref(false)
const saving = ref(false)
const list = ref([])
const total = ref(0)
const categoryList = ref([])
const regionList = ref([])

const query = reactive({ current: 1, size: 10, name: '', categoryId: null, regionId: null })

const dialogVisible = ref(false)
const formRef = ref()
const form = reactive({
  id: null, name: '', categoryId: null, regionId: null, level: '',
  batch: '', protectionUnit: '', coverImage: '', description: '', status: 1
})

const rules = {
  name: [{ required: true, message: '请输入项目名称', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择分类', trigger: 'change' }],
  regionId: [{ required: true, message: '请选择地域', trigger: 'change' }]
}

async function load() {
  loading.value = true
  try {
    const data = await pageProject(query)
    list.value = (data.records || []).slice().sort((a, b) => (a.id || 0) - (b.id || 0))
    total.value = data.total
  } finally {
    loading.value = false
  }
}

function reset() {
  query.name = ''
  query.categoryId = null
  query.regionId = null
  query.current = 1
  load()
}

async function loadOptions() {
  const [cat, reg] = await Promise.all([categoryTree(), regionTree()])
  categoryList.value = flatten(cat)
  regionList.value = flatten(reg)
}

// 树形转扁平（便于下拉选择）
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
      id: null, name: '', categoryId: null, regionId: null, level: '',
      batch: '', protectionUnit: '', coverImage: '', description: '', status: 1
    })
  }
  dialogVisible.value = true
}

async function handleSave() {
  await formRef.value.validate()
  saving.value = true
  try {
    await saveProject(form)
    ElMessage.success('保存成功')
    dialogVisible.value = false
    load()
  } finally {
    saving.value = false
  }
}

async function handleDelete(row) {
  await ElMessageBox.confirm(`确定删除「${row.name}」吗？`, '提示', { type: 'warning' })
  await deleteProject(row.id)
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
