<template>
  <div class="admin-layout">
    <el-container>
      <el-aside
        width="250px"
        class="admin-sidebar"
      >
        <div class="admin-logo">
          <h2>管理后台</h2>
        </div>
        <el-menu
          :default-active="$route.path"
          router
          class="admin-menu"
        >
          <el-menu-item index="/admin/users">
            <el-icon><User /></el-icon>
            <span>用户管理</span>
          </el-menu-item>
          <el-menu-item index="/admin/books">
            <el-icon><Reading /></el-icon>
            <span>图书管理</span>
          </el-menu-item>
          <el-menu-item index="/admin/recommendations">
            <el-icon><Collection /></el-icon>
            <span>书单管理</span>
          </el-menu-item>
          <el-menu-item index="/admin/comments">
            <el-icon><ChatDotRound /></el-icon>
            <span>评论管理</span>
          </el-menu-item>
          <el-menu-item index="/admin/orders">
            <el-icon><ShoppingCart /></el-icon>
            <span>订单管理</span>
          </el-menu-item>
          <el-menu-item index="/statistics">
            <el-icon><TrendCharts /></el-icon>
            <span>数据统计</span>
          </el-menu-item>
          <el-menu-item index="/admin/recommendation-analytics">
            <el-icon><TrendCharts /></el-icon>
            <span>推荐分析</span>
          </el-menu-item>
          <el-menu-item index="/home">
            <el-icon><House /></el-icon>
            <span>返回首页</span>
          </el-menu-item>
        </el-menu>
      </el-aside>

      <el-container>
        <el-header class="admin-header">
          <div class="header-left">
            <el-breadcrumb separator="/">
              <el-breadcrumb-item :to="{ path: '/' }">
                首页
              </el-breadcrumb-item>
              <el-breadcrumb-item>管理后台</el-breadcrumb-item>
              <el-breadcrumb-item>{{ getCurrentPageTitle() }}</el-breadcrumb-item>
            </el-breadcrumb>
          </div>
          <div class="header-right">
            <el-dropdown @command="handleCommand">
              <span class="user-info">
                <el-avatar
                  :size="32"
                  :src="userStore.userInfo.avatar"
                />
                <span class="username">{{ userStore.userInfo.username }}</span>
                <el-icon><ArrowDown /></el-icon>
              </span>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="profile">
                    个人中心
                  </el-dropdown-item>
                  <el-dropdown-item
                    command="logout"
                    divided
                  >
                    退出登录
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </el-header>

        <el-main class="admin-main">
          <router-view />
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { User, Reading, ChatDotRound, ShoppingCart, ArrowDown, Collection, TrendCharts, House } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'

const router = useRouter()
const userStore = useUserStore()

const getCurrentPageTitle = () => {
  const routePath = router.currentRoute.value.path
  const titleMap = {
    '/admin/users': '用户管理',
    '/admin/books': '图书管理',
    '/admin/recommendations': '书单管理',
    '/admin/comments': '评论管理',
    '/admin/orders': '订单管理',
    '/statistics': '数据统计',
    '/admin/recommendation-analytics': '推荐分析'
  }
  return titleMap[routePath] || '管理后台'
}

const handleCommand = async (command) => {
  switch (command) {
    case 'profile':
      router.push('/personal')
      break
    case 'logout':
      try {
        await ElMessageBox.confirm(
          '确定要退出登录吗？',
          '提示',
          {
            confirmButtonText: '确定',
            cancelButtonText: '取消',
            type: 'warning'
          }
        )
        userStore.logout()
        ElMessage.success('已退出登录')
        router.push('/login')
      } catch (error) {
        // 用户取消操作
      }
      break
  }
}
</script>

<style scoped>
.admin-layout {
  min-height: 100vh;
}

.admin-sidebar {
  background: #304156;
  height: 100vh;
  position: fixed;
  left: 0;
  top: 0;
  z-index: 1000;
}

.admin-logo {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #263445;
  color: white;
  margin-bottom: 20px;
}

.admin-logo h2 {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
}

.admin-menu {
  border: none;
  background: #304156;
}

.admin-menu .el-menu-item {
  color: #bfcbd9;
  border-left: 3px solid transparent;
}

.admin-menu .el-menu-item:hover {
  background: #263445;
  color: #409eff;
}

.admin-menu .el-menu-item.is-active {
  background: #263445;
  color: #409eff;
  border-left-color: #409eff;
}

.admin-header {
  background: white;
  border-bottom: 1px solid #e4e7ed;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  margin-left: 250px;
}

.header-left {
  flex: 1;
}

.header-right {
  display: flex;
  align-items: center;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 8px 12px;
  border-radius: 4px;
  transition: background-color 0.3s;
}

.user-info:hover {
  background: #f5f7fa;
}

.username {
  color: #333;
  font-size: 14px;
}

.admin-main {
  background: #f0f2f5;
  padding: 20px;
  margin-left: 250px;
  min-height: calc(100vh - 60px);
}

@media (max-width: 768px) {
  .admin-sidebar {
    width: 200px;
  }
  
  .admin-header,
  .admin-main {
    margin-left: 200px;
  }
  
  .admin-logo h2 {
    font-size: 16px;
  }
  
  .username {
    display: none;
  }
}
</style>
