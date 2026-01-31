<template>
  <div class="navigation-menu">
    <div class="menu-header">
      <h2>少儿图书推荐系统</h2>
      <div
        v-if="userStore.isLoggedIn"
        class="user-info"
      >
        <el-avatar
          :size="32"
          :src="userStore.userInfo.avatar"
        />
        <span class="username">{{ userStore.userInfo.username }}</span>
        <el-tag
          :type="getRoleTagType(userStore.userInfo.role)"
          size="small"
        >
          {{ getRoleText(userStore.userInfo.role) }}
        </el-tag>
      </div>
    </div>

    <!-- 调试信息 -->
    <div
      v-if="userStore.isLoggedIn"
      style="padding: 10px; background: #f0f0f0; margin: 10px; border-radius: 4px; font-size: 12px;"
    >
      <div>Token: {{ userStore.token ? 'exists' : 'missing' }}</div>
      <div>User Role: {{ userStore.userRole }}</div>
      <div>Is Admin: {{ userStore.isAdmin }}</div>
    </div>

    <!-- 移除router属性，使用手动跳转 -->
    <el-menu
      :default-active="$route.path"
      class="main-menu"
      :collapse="isCollapsed"
    >
      <!-- 管理员专用 -->
      <template v-if="userStore.isAdmin">
        <!-- 管理员的所有功能都在同一层级 -->
        <el-menu-item @click="navigateTo('/home')">
          <el-icon><House /></el-icon>
          <span>首页</span>
        </el-menu-item>

        <el-menu-item @click="navigateTo('/books')">
          <el-icon><Reading /></el-icon>
          <span>图书列表</span>
        </el-menu-item>

        <el-menu-item @click="navigateTo('/recommendation')">
          <el-icon><Star /></el-icon>
          <span>推荐列表</span>
        </el-menu-item>

        <el-menu-item @click="navigateTo('/personal')">
          <el-icon><User /></el-icon>
          <span>个人中心</span>
        </el-menu-item>

        <el-menu-item @click="navigateTo('/orders')">
          <el-icon><ShoppingCart /></el-icon>
          <span>我的订单</span>
        </el-menu-item>

        <el-menu-item @click="navigateTo('/favorites')">
          <el-icon><Star /></el-icon>
          <span>我的收藏</span>
        </el-menu-item>

        <el-menu-item @click="navigateTo('/admin/users')">
          <el-icon><User /></el-icon>
          <span>用户管理</span>
        </el-menu-item>
        
        <el-menu-item @click="navigateTo('/admin/books')">
          <el-icon><Reading /></el-icon>
          <span>图书管理</span>
        </el-menu-item>
        
        <el-menu-item @click="navigateTo('/admin/recommendations')">
          <el-icon><Collection /></el-icon>
          <span>书单管理</span>
        </el-menu-item>
        
        <el-menu-item @click="navigateTo('/admin/comments')">
          <el-icon><ChatDotRound /></el-icon>
          <span>评论管理</span>
        </el-menu-item>
        
        <el-menu-item @click="navigateTo('/admin/orders')">
          <el-icon><ShoppingCart /></el-icon>
          <span>订单管理</span>
        </el-menu-item>

        <el-menu-item @click="navigateTo('/statistics')">
          <el-icon><TrendCharts /></el-icon>
          <span>数据统计</span>
        </el-menu-item>

        <el-menu-item @click="navigateTo('/admin/recommendation-analytics')">
          <el-icon><DataAnalysis /></el-icon>
          <span>推荐分析</span>
        </el-menu-item>
      </template>

      <!-- 非管理员用户菜单 -->
      <template v-else>
        <!-- 公共菜单项 -->
        <el-menu-item @click="navigateTo('/home')">
          <el-icon><House /></el-icon>
          <span>首页</span>
        </el-menu-item>

        <el-menu-item @click="navigateTo('/books')">
          <el-icon><Reading /></el-icon>
          <span>图书列表</span>
        </el-menu-item>

        <el-menu-item @click="navigateTo('/recommendation')">
          <el-icon><Star /></el-icon>
          <span>推荐列表</span>
        </el-menu-item>

        <!-- 需要登录的菜单项 -->
        <template v-if="userStore.isLoggedIn">
          <el-menu-item @click="navigateTo('/personal')">
            <el-icon><User /></el-icon>
            <span>个人中心</span>
          </el-menu-item>

          <el-menu-item @click="navigateTo('/orders')">
            <el-icon><ShoppingCart /></el-icon>
            <span>我的订单</span>
          </el-menu-item>

          <el-menu-item @click="navigateTo('/favorites')">
            <el-icon><Star /></el-icon>
            <span>我的收藏</span>
          </el-menu-item>

          <!-- 推荐者专用 -->
          <el-menu-item 
            v-if="userStore.isRecommender" 
            @click="navigateTo('/recommendation/create')"
          >
            <el-icon><EditPen /></el-icon>
            <span>创建推荐</span>
          </el-menu-item>

          <!-- 家长专用 -->
          <el-menu-item 
            v-if="userStore.isParent" 
            @click="navigateTo('/parent')"
          >
            <el-icon><UserFilled /></el-icon>
            <span>家长管理</span>
          </el-menu-item>
        </template>
      </template>

      <!-- 未登录时的登录菜单 -->
      <el-menu-item
        v-if="!userStore.isLoggedIn"
        @click="navigateTo('/login')"
      >
        <el-icon><Key /></el-icon>
        <span>登录</span>
      </el-menu-item>

      <el-menu-item
        v-if="!userStore.isLoggedIn"
        @click="navigateTo('/register')"
      >
        <el-icon><Plus /></el-icon>
        <span>注册</span>
      </el-menu-item>
    </el-menu>

    <!-- 操作按钮区 -->
    <div class="menu-actions">
      <el-button 
        v-if="userStore.isLoggedIn"
        type="danger" 
        size="small" 
        @click="handleLogout"
      >
        退出登录
      </el-button>
      
      <el-button 
        size="small" 
        @click="toggleCollapse"
      >
        {{ isCollapsed ? '展开' : '收起' }}
      </el-button>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '@/store/user'
import { 
  House, Reading, Star, User, ShoppingCart, 
  EditPen, UserFilled, Setting, ChatDotRound, 
  TrendCharts, Key, Plus, Collection, DataAnalysis
} from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()
const isCollapsed = ref(false)

const navigateTo = (path) => {
  console.log(`尝试导航到: ${path}`)
  console.log('当前用户权限:', {
    token: userStore.token,
    userRole: userStore.userRole,
    isAdmin: userStore.isAdmin,
    userInfo: userStore.userInfo
  })
  
  // 手动路由跳转
  router.push(path).then(() => {

  }).catch((error) => {
    console.error(`导航失败: ${path}`, error)
    ElMessage.error(`跳转失败: ${error.message || '未知错误'}`)
  })
}

const getRoleText = (role) => {
  const roleMap = {
    'CHILD': '儿童',
    'PARENT': '家长',
    'RECOMMENDER': '推荐者',
    'ADMIN': '管理员'
  }
  return roleMap[role] || role
}

const getRoleTagType = (role) => {
  const typeMap = {
    'CHILD': 'primary',
    'PARENT': 'success',
    'RECOMMENDER': 'warning',
    'ADMIN': 'danger'
  }
  return typeMap[role] || 'info'
}

const toggleCollapse = () => {
  isCollapsed.value = !isCollapsed.value
}

const handleLogout = async () => {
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
}
</script>

<style scoped>
.navigation-menu {
  height: 100vh;
  background: #fff;
  box-shadow: 2px 0 8px rgba(0, 0, 0, 0.1);
  display: flex;
  flex-direction: column;
  transition: width 0.3s;
}

.menu-header {
  padding: 20px;
  border-bottom: 1px solid #e4e7ed;
  text-align: center;
}

.menu-header h2 {
  color: #333;
  margin: 0 0 15px 0;
  font-size: 18px;
  font-weight: 600;
}

.user-info {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  flex-wrap: wrap;
}

.username {
  color: #666;
  font-size: 14px;
}

.main-menu {
  flex: 1;
  border: none;
  padding: 20px 0;
}

.main-menu .el-menu-item {
  margin: 5px 10px;
  border-radius: 8px;
  transition: all 0.3s;
  cursor: pointer;
}

.main-menu .el-menu-item:hover {
  background: #f0f9ff;
  color: #409eff;
}

.main-menu .el-menu-item.is-active {
  background: #e1f3ff;
  color: #409eff;
}

.main-menu .el-sub-menu .el-menu-item {
  margin: 3px 20px;
  font-size: 14px;
}

.menu-actions {
  padding: 20px;
  border-top: 1px solid #e4e7ed;
  display: flex;
  flex-direction: column;
  gap: 10px;
}

/* 折叠状态 */
.navigation-menu.el-menu--collapse {
  width: 64px;
}

.navigation-menu.el-menu--collapse .menu-header h2 {
  font-size: 14px;
}

.navigation-menu.el-menu--collapse .user-info {
  flex-direction: column;
}

.navigation-menu.el-menu--collapse .username {
  display: none;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .navigation-menu {
    position: fixed;
    left: 0;
    top: 0;
    z-index: 1000;
  }
  
  .menu-header h2 {
    font-size: 16px;
  }
  
  .user-info {
    gap: 5px;
  }
  
  .username {
    display: none;
  }
}
</style>
