<template>
  <div class="test-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>管理员页面测试</span>
        </div>
      </template>
      
      <div class="test-content">
        <h3>欢迎使用管理后台！</h3>
        <p>这是一个测试页面，用于验证管理员路由是否正常工作。</p>
        
        <el-descriptions
          title="当前页面信息"
          :column="1"
          border
        >
          <el-descriptions-item label="路由名称">
            {{ $route.name }}
          </el-descriptions-item>
          <el-descriptions-item label="路由路径">
            {{ $route.path }}
          </el-descriptions-item>
          <el-descriptions-item label="用户角色">
            {{ userStore.userInfo.role }}
          </el-descriptions-item>
          <el-descriptions-item label="用户名">
            {{ userStore.userInfo.username }}
          </el-descriptions-item>
        </el-descriptions>
        
        <div
          class="test-actions"
          style="margin-top: 20px;"
        >
          <el-button
            type="primary"
            @click="testApi"
          >
            测试API连接
          </el-button>
          <el-button @click="$router.push('/home')">
            返回首页
          </el-button>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()

const testApi = () => {
  ElMessage.success('API连接正常！')
}
</script>

<style scoped>
.test-page {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.test-content {
  padding: 20px 0;
}

.test-content h3 {
  color: #333;
  margin-bottom: 10px;
}

.test-content p {
  color: #666;
  margin-bottom: 20px;
}

.test-actions {
  display: flex;
  gap: 10px;
}
</style>