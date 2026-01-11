<template>
  <div id="app">
    <!-- 管理员后台使用独立布局 -->
    <template v-if="$route.meta.adminLayout">
      <router-view />
    </template>
    
    <!-- 其他页面使用带导航的布局 -->
    <template v-else>
      <div class="app-layout">
        <NavigationMenu v-if="!['Login', 'Register'].includes($route.name)" />
        <div
          class="main-content"
          :class="{ 'full-width': ['Login', 'Register'].includes($route.name) }"
        >
          <router-view />
        </div>
      </div>
    </template>
  </div>
</template>
<script setup>
import NavigationMenu from '@/components/NavigationMenu.vue'
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

body {
  font-family: 'Helvetica Neue', Helvetica, 'PingFang SC', 'Hiragino Sans GB', 'Microsoft YaHei', '微软雅黑', Arial, sans-serif;
  background-color: #f5f5f5;
}

#app {
  min-height: 100vh;
}

.app-layout {
  display: flex;
  min-height: 100vh;
}

.main-content {
  flex: 1;
  margin-left: 250px;
  min-height: 100vh;
  transition: margin-left 0.3s;
}

.main-content.full-width {
  margin-left: 0;
}

.page-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.card-container {
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  padding: 20px;
  margin-bottom: 20px;
}

.text-center {
  text-align: center;
}

.mb-20 {
  margin-bottom: 20px;
}

.mt-20 {
  margin-top: 20px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .main-content {
    margin-left: 64px;
  }
  
  .page-container {
    padding: 10px;
  }
}
</style>