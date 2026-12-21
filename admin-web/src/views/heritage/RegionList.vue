<template>
  <div>
    <el-card shadow="never">
      <div class="toolbar">
        <el-button type="success" :icon="Plus" @click="openDialog()">新增地域</el-button>
      </div>
      <el-table :data="list" v-loading="loading" row-key="id" default-expand-all :tree-props="{ children: 'children' }">
        <el-table-column prop="name" label="地域名称" min-width="200" />
        <el-table-column prop="code" label="编码" width="140" />
        <el-table-column label="层级" width="100">
          <template #default="{ row }">{{ ['', '市', '区县', '乡镇'][row.level] }}</template>
        </el-table-column>
        <el-table-column prop="sort" label="排序" width="80" />
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openDialog(row)">编辑</el-button>
            <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑地域' : '新增地域'" width="500px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="名称" prop="name">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="编码">
          <el-input v-model="form.code" />
        </el-form-item>
        <el-form-item label="父地域">
          <el-select v-model="form.parentId" placeholder="无（顶级）" style="width: 100%">
            <el-option label="无（顶级）" :value="0" />
            <el-option v-for="r in flatList" :key="r.id" :label="r.name" :value="r.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="层级">
          <el-select v-model="form.level" style="width: 100%">
            <el-option label="市" :value="1" />
            <el-option label="区县" :value="2" />
            <el-option label="乡镇" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sort" :min="0" />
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
import { Plus } from '@element-plus/icons-vue'
import { regionTree, saveRegion, deleteRegion } from '@/api/heritage'

const loading = ref(false)
const saving = ref(false)
const list = ref([])
const flatList = ref([])

const dialogVisible = ref(false)
const formRef = ref()
const form = reactive({ id: null, name: '', code: '', parentId: 0, level: 1, sort: 0 })

const rules = {
  name: [{ required: true, message: '请输入名称', trigger: 'blur' }]
}

async function load() {
  loading.value = true
  try {
    const tree = await regionTree()
    list.value = tree
    flatList.value = flatten(tree)
  } finally {
    loading.value = false
  }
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
    Object.assign(form, { ...row, parentId: row.parentId || 0 })
  } else {
    Object.assign(form, { id: null, name: '', code: '', parentId: 0, level: 2, sort: 0 })
  }
  dialogVisible.value = true
}

async function handleSave() {
  await formRef.value.validate()
  saving.value = true
  try {
    await saveRegion(form)
    ElMessage.success('保存成功')
    dialogVisible.value = false
    load()
  } finally {
    saving.value = false
  }
}

async function handleDelete(row) {
  await ElMessageBox.confirm(`确定删除「${row.name}」吗？`, '提示', { type: 'warning' })
  await deleteRegion(row.id)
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
