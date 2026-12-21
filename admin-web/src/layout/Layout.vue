<template>
  <el-container class="layout">
    <!-- 侧边栏 -->
    <el-aside width="220px" class="aside">
      <div class="logo">
        <span class="logo-text">滁州非遗导览后台</span>
      </div>
      <el-menu
        :default-active="$route.path"
        router
        background-color="#201a17"
        text-color="#d8cbb8"
        active-text-color="#f4efe4"
      >
        <el-menu-item index="/dashboard">
          <el-icon><DataAnalysis /></el-icon>
          <span>数据看板</span>
        </el-menu-item>
        <el-sub-menu index="heritage">
          <template #title>
            <el-icon><Collection /></el-icon>
            <span>非遗数据管理</span>
          </template>
          <el-menu-item index="/heritage/project">非遗项目</el-menu-item>
          <el-menu-item index="/heritage/inheritor">传承人</el-menu-item>
          <el-menu-item index="/heritage/region">地域</el-menu-item>
          <el-menu-item index="/heritage/category">分类</el-menu-item>
        </el-sub-menu>
        <el-menu-item index="/route">
          <el-icon><Share /></el-icon>
          <span>主题路线</span>
        </el-menu-item>
        <el-menu-item index="/badge">
          <el-icon><Location /></el-icon>
          <span>数字徽章</span>
        </el-menu-item>
        <el-menu-item index="/quiz">
          <el-icon><Document /></el-icon>
          <span>题库管理</span>
        </el-menu-item>
        <el-menu-item index="/graph">
          <el-icon><Connection /></el-icon>
          <span>数字图谱</span>
        </el-menu-item>
        <el-menu-item index="/hotel">
          <el-icon><House /></el-icon>
          <span>住宿推荐</span>
        </el-menu-item>
        <el-menu-item index="/feedback">
          <el-icon><ChatLineSquare /></el-icon>
          <span>使用反馈</span>
        </el-menu-item>
        <el-menu-item index="/user">
          <el-icon><User /></el-icon>
          <span>用户管理</span>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <!-- 顶栏 -->
      <el-header class="header">
        <div class="header-title">{{ $route.meta.title || '' }}</div>
        <div class="header-right">
          <el-dropdown>
            <span class="user-info">
              <el-avatar :size="28">管</el-avatar>
              <span class="username">管理员</span>
              <el-icon><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="handleLogout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <!-- 主内容区 -->
      <el-main class="main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()

function handleLogout() {
  userStore.logout()
  router.push('/login')
}
</script>

<style lang="scss" scoped>
.layout {
  height: 100%;
}

.aside {
  background-color: #201a17;
  background-image:
    linear-gradient(135deg, rgba(185, 138, 60, 0.12), transparent 42%),
    linear-gradient(0deg, rgba(169, 54, 45, 0.10), transparent 46%);
  overflow-x: hidden;

  .logo {
    height: 60px;
    display: flex;
    align-items: center;
    justify-content: center;
    color: #f4efe4;
    font-family: 'Noto Serif SC', 'Songti SC', serif;
    font-size: 18px;
    font-weight: 700;
    letter-spacing: 0;
    border-bottom: 1px solid rgba(244, 239, 228, 0.14);
  }

  :deep(.el-menu) {
    border-right: none;
  }

  :deep(.el-menu-item.is-active) {
    background: linear-gradient(90deg, rgba(169, 54, 45, 0.88), rgba(169, 54, 45, 0.38));
    border-left: 3px solid #b98a3c;
  }

  :deep(.el-menu-item:hover),
  :deep(.el-sub-menu__title:hover) {
    background-color: rgba(244, 239, 228, 0.08);
  }
}

.header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: rgba(251, 248, 241, 0.96);
  border-bottom: 1px solid #e2d7c3;
  box-shadow: none;

  .header-title {
    font-size: 16px;
    font-weight: 700;
    font-family: 'Noto Serif SC', 'Songti SC', serif;
    color: #201a17;
  }

  .user-info {
    display: flex;
    align-items: center;
    gap: 8px;
    cursor: pointer;

    .username {
      font-size: 14px;
      color: #303133;
    }
  }
}

.main {
  padding: 16px;
  overflow-y: auto;
}
</style>
