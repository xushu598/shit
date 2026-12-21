<template>
  <div>
    <el-card shadow="never">
      <div class="toolbar">
        <el-button type="primary" :icon="Plus" @click="openDialog()">新增路线</el-button>
      </div>
      <el-table :data="list" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="code" label="路线编码" width="140" />
        <el-table-column prop="name" label="路线名称" min-width="200" />
        <el-table-column prop="theme" label="主题" min-width="180" />
        <el-table-column label="推荐" width="90">
          <template #default="{ row }">
            <el-tag :type="row.isFeatured === 1 ? 'warning' : 'info'">
              {{ row.isFeatured === 1 ? '推荐' : '普通' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'">
              {{ row.status === 1 ? '已发布' : '草稿' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openDetail(row)">配置</el-button>
            <el-button link type="primary" @click="openDialog(row)">编辑</el-button>
            <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑路线' : '新增路线'" width="640px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="路线编码" prop="code">
          <el-input v-model="form.code" />
        </el-form-item>
        <el-form-item label="路线名称" prop="name">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="主题">
          <el-input v-model="form.theme" />
        </el-form-item>
        <el-form-item label="所属地域">
          <el-input-number v-model="form.regionId" :min="1" />
        </el-form-item>
        <el-form-item label="路线介绍">
          <el-input v-model="form.description" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sort" :min="0" />
        </el-form-item>
        <el-form-item label="推荐">
          <el-switch v-model="form.isFeatured" :active-value="1" :inactive-value="0" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">已发布</el-radio>
            <el-radio :value="0">草稿</el-radio>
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
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { listRoutes, saveRoute, deleteRoute } from '@/api/route'

const loading = ref(false)
const saving = ref(false)
const router = useRouter()
const list = ref([])
const dialogVisible = ref(false)
const formRef = ref()

const emptyForm = () => ({
  id: null,
  code: '',
  name: '',
  theme: '',
  regionId: 1,
  description: '',
  isFeatured: 0,
  status: 1,
  sort: 0
})

const form = reactive(emptyForm())
const rules = {
  code: [{ required: true, message: '请输入路线编码', trigger: 'blur' }],
  name: [{ required: true, message: '请输入路线名称', trigger: 'blur' }]
}

async function load() {
  loading.value = true
  try {
    list.value = await listRoutes()
  } finally {
    loading.value = false
  }
}

function openDialog(row) {
  Object.assign(form, row ? { ...row } : emptyForm())
  dialogVisible.value = true
}

function openDetail(row) {
  router.push(`/route/${row.id}`)
}

async function handleSave() {
  await formRef.value.validate()
  saving.value = true
  try {
    await saveRoute(form)
    ElMessage.success('保存成功')
    dialogVisible.value = false
    load()
  } finally {
    saving.value = false
  }
}

async function handleDelete(row) {
  await ElMessageBox.confirm(`确定删除「${row.name}」吗？`, '提示', { type: 'warning' })
  await deleteRoute(row.id)
  ElMessage.success('删除成功')
  load()
}

onMounted(load)
</script>

<style lang="scss" scoped>
.toolbar {
  margin-bottom: 16px;
}
</style>
