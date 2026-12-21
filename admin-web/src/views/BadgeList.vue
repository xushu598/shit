<template>
  <div>
    <el-card shadow="never">
      <div class="toolbar">
        <el-button type="primary" :icon="Plus" @click="openDialog()">新增徽章</el-button>
      </div>
      <el-table :data="list" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="code" label="徽章编码" width="140" />
        <el-table-column prop="name" label="徽章名称" min-width="160" />
        <el-table-column prop="description" label="说明" min-width="240" />
        <el-table-column prop="material" label="材质" width="110" />
        <el-table-column prop="designStyle" label="设计风格" width="130" />
        <el-table-column prop="rarity" label="稀有度" width="100" />
        <el-table-column label="限量" width="100">
          <template #default="{ row }">
            <el-tag :type="row.limited === 1 ? 'warning' : 'info'">
              {{ row.limited === 1 ? '限量' : '不限' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="发行进度" width="130">
          <template #default="{ row }">
            {{ row.issuedQuantity || 0 }} / {{ row.totalQuantity || '∞' }}
          </template>
        </el-table-column>
        <el-table-column prop="routeId" label="关联路线" width="110" />
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'">
              {{ row.status === 1 ? '启用' : '停用' }}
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
    </el-card>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑徽章' : '新增徽章'" width="560px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="徽章编码" prop="code">
          <el-input v-model="form.code" />
        </el-form-item>
        <el-form-item label="徽章名称" prop="name">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="说明">
          <el-input v-model="form.description" />
        </el-form-item>
        <el-form-item label="材质">
          <el-input v-model="form.material" />
        </el-form-item>
        <el-form-item label="设计风格">
          <el-input v-model="form.designStyle" />
        </el-form-item>
        <el-form-item label="设计说明">
          <el-input v-model="form.designDesc" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item label="稀有度">
          <el-select v-model="form.rarity" style="width: 100%">
            <el-option label="普通" value="普通" />
            <el-option label="限定" value="限定" />
            <el-option label="典藏" value="典藏" />
          </el-select>
        </el-form-item>
        <el-form-item label="关联路线">
          <el-input-number v-model="form.routeId" :min="1" />
        </el-form-item>
        <el-form-item label="解锁方式">
          <el-select v-model="form.unlockType">
            <el-option label="完成全部必做任务" value="ALL_REQUIRED" />
            <el-option label="达到任务数量" value="TASK_COUNT" />
          </el-select>
        </el-form-item>
        <el-form-item label="解锁阈值">
          <el-input-number v-model="form.unlockValue" :min="0" />
        </el-form-item>
        <el-form-item label="是否限量">
          <el-switch v-model="form.limited" :active-value="1" :inactive-value="0" />
        </el-form-item>
        <el-form-item label="发行总量">
          <el-input-number v-model="form.totalQuantity" :min="0" />
        </el-form-item>
        <el-form-item label="已发放量">
          <el-input-number v-model="form.issuedQuantity" :min="0" />
        </el-form-item>
        <el-form-item label="编号前缀">
          <el-input v-model="form.serialPrefix" placeholder="如 FY-DRUM-" />
        </el-form-item>
        <el-form-item label="开始时间">
          <el-date-picker v-model="form.startTime" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" />
        </el-form-item>
        <el-form-item label="结束时间">
          <el-date-picker v-model="form.endTime" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">启用</el-radio>
            <el-radio :value="0">停用</el-radio>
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
import { Plus } from '@element-plus/icons-vue'
import { listBadges, saveBadge, deleteBadge } from '@/api/route'

const loading = ref(false)
const saving = ref(false)
const list = ref([])
const dialogVisible = ref(false)
const formRef = ref()

const emptyForm = () => ({
  id: null,
  code: '',
  name: '',
  description: '',
  material: '',
  designStyle: '',
  designDesc: '',
  rarity: '普通',
  limited: 0,
  totalQuantity: 0,
  issuedQuantity: 0,
  serialPrefix: '',
  startTime: null,
  endTime: null,
  routeId: 1,
  unlockType: 'ALL_REQUIRED',
  unlockValue: 0,
  status: 1
})

const form = reactive(emptyForm())
const rules = {
  code: [{ required: true, message: '请输入徽章编码', trigger: 'blur' }],
  name: [{ required: true, message: '请输入徽章名称', trigger: 'blur' }]
}

async function load() {
  loading.value = true
  try {
    list.value = await listBadges()
  } finally {
    loading.value = false
  }
}

function openDialog(row) {
  Object.assign(form, row ? { ...row } : emptyForm())
  dialogVisible.value = true
}

async function handleSave() {
  await formRef.value.validate()
  saving.value = true
  try {
    await saveBadge(form)
    ElMessage.success('保存成功')
    dialogVisible.value = false
    load()
  } finally {
    saving.value = false
  }
}

async function handleDelete(row) {
  await ElMessageBox.confirm(`确定删除「${row.name}」吗？`, '提示', { type: 'warning' })
  await deleteBadge(row.id)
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
