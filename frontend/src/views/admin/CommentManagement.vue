<template>
  <div class="comment-management">
    <div class="page-header">
      <h1>评论管理</h1>
      <div class="header-actions">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索评论内容或用户名"
          style="width: 300px"
          @keyup.enter="loadComments"
        >
          <template #append>
            <el-button @click="loadComments">
              <el-icon><Search /></el-icon>
            </el-button>
          </template>
        </el-input>
      </div>
    </div>

    <div class="comment-table">
      <el-table
        v-loading="loading"
        :data="comments"
        stripe
        style="width: 100%"
      >
        <el-table-column
          prop="id"
          label="ID"
          width="80"
        />
        <el-table-column
          prop="bookTitle"
          label="图书"
          min-width="150"
          show-overflow-tooltip
        />
        <el-table-column
          prop="username"
          label="用户"
          min-width="120"
        />
        <el-table-column
          prop="content"
          label="评论内容"
          min-width="200"
          show-overflow-tooltip
        />
        <el-table-column
          prop="rating"
          label="评分"
          width="120"
        >
          <template #default="{ row }">
            <el-rate
              :model-value="row.rating"
              disabled
              size="small"
            />
          </template>
        </el-table-column>
        <el-table-column
          prop="likeCount"
          label="点赞数"
          width="80"
        />
        <el-table-column
          prop="status"
          label="状态"
          width="80"
        >
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '正常' : '隐藏' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column
          prop="createdAt"
          label="评论时间"
          width="180"
        >
          <template #default="{ row }">
            {{ formatDate(row.createdAt) }}
          </template>
        </el-table-column>
        <el-table-column
          label="操作"
          width="150"
          fixed="right"
        >
          <template #default="{ row }">
            <el-button
              :type="row.status === 1 ? 'warning' : 'success'"
              size="small"
              @click="handleToggleStatus(row)"
            >
              {{ row.status === 1 ? '隐藏' : '显示' }}
            </el-button>
            <el-button
              type="danger"
              size="small"
              @click="handleDeleteComment(row)"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-container">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import { getManageComments, updateCommentStatus, deleteComment } from '@/api/comment'

const loading = ref(false)
const comments = ref([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(20)
const searchKeyword = ref('')

// 注释：现在使用真实API，不再需要模拟数据

const loadComments = async () => {
  loading.value = true
  try {
    const params = {
      current: currentPage.value,
      size: pageSize.value,
      keyword: searchKeyword.value || undefined
    }
    
    console.log('评论管理页面调用API参数:', params)
    
    const response = await getManageComments(params)
    
    console.log('评论管理页面API响应:', response)
    
    if (response.code === 200) {
      comments.value = response.data.records
      total.value = response.data.total
    } else {
      ElMessage.error(response.message || '加载评论列表失败')
    }
  } catch (error) {
    console.error('加载评论列表失败:', error)
    ElMessage.error('加载评论列表失败')
  } finally {
    loading.value = false
  }
}

const handleSizeChange = (size) => {
  pageSize.value = size
  currentPage.value = 1
  loadComments()
}

const handleCurrentChange = (page) => {
  currentPage.value = page
  loadComments()
}

const handleToggleStatus = async (comment) => {
  const action = comment.status === 1 ? '隐藏' : '显示'
  
  try {
    await ElMessageBox.confirm(
      `确定要${action}这条评论吗？`,
      '提示',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    const newStatus = comment.status === 1 ? 0 : 1
    const response = await updateCommentStatus(comment.id, newStatus)
    
    if (response.code === 200) {
      ElMessage.success(`评论${action}成功`)
      loadComments()
    } else {
      ElMessage.error(response.message || `${action}失败`)
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error(`${action}评论失败:`, error)
      ElMessage.error(`${action}失败`)
    }
  }
}

const handleDeleteComment = async (comment) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除这条评论吗？此操作不可恢复！`,
      '警告',
      {
        confirmButtonText: '确定删除',
        cancelButtonText: '取消',
        type: 'error'
      }
    )
    
    const response = await deleteComment(comment.id)
    
    if (response.code === 200) {
      ElMessage.success('评论删除成功')
      loadComments()
    } else {
      ElMessage.error(response.message || '删除失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除评论失败:', error)
      ElMessage.error('删除失败')
    }
  }
}

const formatDate = (dateString) => {
  if (!dateString) return '-'
  return new Date(dateString).toLocaleString('zh-CN')
}

onMounted(() => {
  loadComments()
})
</script>

<style scoped>
.comment-management {
  background: white;
  border-radius: 8px;
  padding: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-header h1 {
  color: #333;
  font-size: 24px;
  margin: 0;
}

.comment-table {
  margin-bottom: 20px;
}

.pagination-container {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}

@media (max-width: 768px) {
  .page-header {
    flex-direction: column;
    gap: 15px;
    align-items: stretch;
  }
  
  .header-actions .el-input {
    width: 100% !important;
  }
}
</style>