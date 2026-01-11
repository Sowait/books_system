<template>
  <div class="test-page">
    <h1>图书列表测试页面</h1>
    <p>如果你能看到这个页面，说明路由是正常的</p>
    
    <div class="test-content">
      <el-button
        type="primary"
        @click="showMessage"
      >
        测试按钮
      </el-button>
      <div class="test-books">
        <div
          v-for="book in testBooks"
          :key="book.id"
          class="book-item"
        >
          {{ book.title }} - {{ book.author }}
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'

const showMessage = () => {
  ElMessage.success('页面和组件都正常工作！')
}

const testBooks = ref([
  { id: 1, title: '小王子', author: '圣埃克苏佩里' },
  { id: 2, title: '哈利波特', author: 'J.K.罗琳' },
  { id: 3, title: '海底两万里', author: '儒勒·凡尔纳' }
])
</script>

<style scoped>
.test-page {
  padding: 20px;
  background: white;
  min-height: 100vh;
}

.test-content {
  margin-top: 20px;
}

.book-item {
  padding: 10px;
  margin: 5px 0;
  background: #f5f5f5;
  border-radius: 4px;
}
</style>