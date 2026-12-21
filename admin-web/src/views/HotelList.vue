<template>
  <div>
    <el-card shadow="never" class="filter-card">
      <el-form inline>
        <el-form-item label="住宿名称">
          <el-input v-model="query.name" placeholder="输入名称" clearable style="width: 180px" @keyup.enter="load" />
        </el-form-item>
        <el-form-item label="关联路线">
          <el-select v-model="query.routeId" placeholder="全部" clearable style="width: 180px">
            <el-option v-for="route in routes" :key="route.id" :label="route.name" :value="route.id" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="load">查询</el-button>
          <el-button type="success" :icon="Plus" @click="openDialog()">新增住宿</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never">
      <el-table :data="list" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="name" label="住宿名称" min-width="200" />
        <el-table-column prop="regionId" label="地域ID" width="90" />
        <el-table-column prop="routeId" label="路线ID" width="90" />
        <el-table-column prop="address" label="地址" min-width="220" />
        <el-table-column label="参考价" width="140">
          <template #default="{ row }">
            {{ row.priceMin || '-' }} - {{ row.priceMax || '-' }}
          </template>
        </el-table-column>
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
    </el-card>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑住宿' : '新增住宿'" width="620px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="住宿名称" prop="name">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="关联路线">
          <el-select v-model="form.routeId" clearable style="width: 100%">
            <el-option v-for="route in routes" :key="route.id" :label="route.name" :value="route.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="地域ID">
          <el-input-number v-model="form.regionId" :min="1" />
        </el-form-item>
        <el-form-item label="最近点位ID">
          <el-input-number v-model="form.stopId" :min="0" />
        </el-form-item>
        <el-form-item label="地址">
          <el-input v-model="form.address" />
        </el-form-item>
        <el-form-item label="最低参考价">
          <el-input-number v-model="form.priceMin" :min="0" :precision="2" />
        </el-form-item>
        <el-form-item label="最高参考价">
          <el-input-number v-model="form.priceMax" :min="0" :precision="2" />
        </el-form-item>
        <el-form-item label="联系电话">
          <el-input v-model="form.phone" />
        </el-form-item>
        <el-form-item label="推荐说明">
          <el-input v-model="form.description" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item label="来源链接">
          <el-input v-model="form.sourceUrl" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sort" :min="0" />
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
import { Search, Plus } from '@element-plus/icons-vue'
import { listHotels, saveHotel, deleteHotel } from '@/api/hotel'
import { listRoutes } from '@/api/route'

const loading = ref(false)
const saving = ref(false)
const list = ref([])
const routes = ref([])
const dialogVisible = ref(false)
const formRef = ref()
const query = reactive({ name: '', routeId: null })

const emptyForm = () => ({
  id: null,
  name: '',
  regionId: null,
  routeId: null,
  stopId: null,
  address: '',
  coverImage: '',
  priceMin: null,
  priceMax: null,
  phone: '',
  description: '',
  sourceUrl: '',
  status: 1,
  sort: 0
})

const form = reactive(emptyForm())
const rules = {
  name: [{ required: true, message: '请输入住宿名称', trigger: 'blur' }]
}

async function load() {
  loading.value = true
  try {
    list.value = await listHotels(query)
  } finally {
    loading.value = false
  }
}

async function loadRoutes() {
  routes.value = await listRoutes()
}

function openDialog(row) {
  Object.assign(form, row ? { ...row } : emptyForm())
  dialogVisible.value = true
}

async function handleSave() {
  await formRef.value.validate()
  saving.value = true
  try {
    await saveHotel(form)
    ElMessage.success('保存成功')
    dialogVisible.value = false
    load()
  } finally {
    saving.value = false
  }
}

async function handleDelete(row) {
  await ElMessageBox.confirm(`确定删除「${row.name}」吗？`, '提示', { type: 'warning' })
  await deleteHotel(row.id)
  ElMessage.success('删除成功')
  load()
}

onMounted(() => {
  loadRoutes()
  load()
})
</script>

<style lang="scss" scoped>
.filter-card {
  margin-bottom: 16px;
}
</style>
