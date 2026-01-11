<template>
  <div class="parent-management-page">
    <div class="page-container">
      <div class="page-header">
        <h1>家长管理</h1>
        <el-breadcrumb separator="/">
          <el-breadcrumb-item :to="{ path: '/' }">
            首页
          </el-breadcrumb-item>
          <el-breadcrumb-item>家长管理</el-breadcrumb-item>
        </el-breadcrumb>
      </div>

      <ParentManagement />
    </div>
  </div>
</template>

<script setup>
import ParentManagement from '@/components/ParentManagement.vue'
</script>

<style scoped>
.parent-management-page {
  min-height: 100vh;
  background: #f5f5f5;
  padding: 20px 0;
}

.page-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
}

.page-header {
  background: white;
  padding: 20px;
  border-radius: 8px;
  margin-bottom: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.page-header h1 {
  color: #333;
  margin-bottom: 10px;
  font-size: 24px;
}
</style>