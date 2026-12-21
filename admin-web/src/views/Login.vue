<template>
  <div class="login-page">
    <div class="login-card">
      <h1 class="title">滁州非遗数字图谱</h1>
      <p class="subtitle">Web 管理后台</p>
      <el-form ref="formRef" :model="form" :rules="rules" @keyup.enter="handleLogin">
        <el-form-item prop="username">
          <el-input v-model="form.username" placeholder="用户名" :prefix-icon="User" size="large" />
        </el-form-item>
        <el-form-item prop="password">
          <el-input
            v-model="form.password"
            type="password"
            placeholder="密码"
            :prefix-icon="Lock"
            size="large"
            show-password
          />
        </el-form-item>
        <el-button type="primary" size="large" class="login-btn" :loading="loading" @click="handleLogin">
          登录
        </el-button>
      </el-form>
      <p class="tip">
        默认账号：admin / admin123
        <a class="register-link" @click="dialogVisible = true">没有账号？注册</a>
      </p>
    </div>

    <!-- 注册弹窗 -->
    <el-dialog v-model="dialogVisible" title="注册新账号" width="400px" append-to-body>
      <el-form ref="regFormRef" :model="regForm" :rules="regRules" label-width="80px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="regForm.username" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="regForm.password" type="password" placeholder="请输入密码" show-password />
        </el-form-item>
        <el-form-item label="昵称">
          <el-input v-model="regForm.nickname" placeholder="选填" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="registering" @click="handleRegister">注册</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import { register } from '@/api/auth'

const router = useRouter()
const userStore = useUserStore()
const formRef = ref()
const loading = ref(false)

const form = reactive({
  username: 'admin',
  password: 'admin123'
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

async function handleLogin() {
  await formRef.value.validate()
  loading.value = true
  try {
    await userStore.login(form)
    ElMessage.success('登录成功')
    router.push('/dashboard')
  } catch (e) {
    // 错误提示已在拦截器统一处理
  } finally {
    loading.value = false
  }
}

// ---------- 注册 ----------
const dialogVisible = ref(false)
const registering = ref(false)
const regFormRef = ref()
const regForm = reactive({
  username: '',
  password: '',
  nickname: ''
})

const regRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

async function handleRegister() {
  await regFormRef.value.validate()
  registering.value = true
  try {
    await register(regForm)
    ElMessage.success('注册成功，请登录')
    dialogVisible.value = false
    // 回填登录表单
    form.username = regForm.username
    form.password = ''
  } catch (e) {
    // 错误提示已在拦截器统一处理
  } finally {
    registering.value = false
  }
}
</script>

<style lang="scss" scoped>
.login-page {
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background:
    linear-gradient(135deg, rgba(169, 54, 45, 0.94), rgba(32, 26, 23, 0.96)),
    repeating-linear-gradient(45deg, rgba(185, 138, 60, 0.12) 0 2px, transparent 2px 14px);
}

.login-card {
  width: 380px;
  padding: 40px 36px;
  background: #fbf8f1;
  border: 1px solid #e2d7c3;
  border-radius: 8px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.2);

  .title {
    font-size: 22px;
    text-align: center;
    color: #201a17;
    font-family: 'Noto Serif SC', 'Songti SC', serif;
    margin-bottom: 8px;
  }

  .subtitle {
    text-align: center;
    color: #8b7a67;
    margin-bottom: 28px;
  }

  .login-btn {
    width: 100%;
    margin-top: 8px;
  }

  .tip {
    margin-top: 16px;
    text-align: center;
    font-size: 12px;
    color: #c0c4cc;

    .register-link {
      color: #a9362d;
      cursor: pointer;
      margin-left: 8px;
    }
  }
}
</style>
