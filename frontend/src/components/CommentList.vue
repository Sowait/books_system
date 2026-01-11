<template>
  <div class="comment-list">
    <div class="comment-header">
      <h3>用户评论 ({{ total }})</h3>
      <el-button 
        v-if="userStore.isLoggedIn" 
        type="primary"
        @click="showCommentDialog = true"
      >
        发表评论
      </el-button>
    </div>

    <div
      v-if="stats.averageRating"
      class="comment-stats"
    >
      <div class="average-rating">
        <span class="rating-score">{{ stats.averageRating.toFixed(1) }}</span>
        <el-rate
          v-model="stats.averageRating"
          disabled
          show-score
          text-color="#ff9900"
        />
        <span class="rating-count">{{ stats.totalComments }}条评价</span>
      </div>
    </div>

    <div class="comments-container">
      <div 
        v-for="comment in comments" 
        :key="comment.id"
        class="comment-item"
      >
        <div class="comment-avatar">
          <el-avatar
            :size="40"
            :src="comment.userAvatar"
          >
            {{ comment.username?.charAt(0) }}
          </el-avatar>
        </div>
        <div class="comment-content">
          <div class="comment-meta">
            <span class="username">{{ comment.username }}</span>
            <span class="time">{{ formatTime(comment.createdAt) }}</span>
            <el-rate
              v-model="comment.rating"
              disabled
              size="small"
            />
          </div>
          <div class="comment-text">
            {{ comment.content }}
          </div>
          <div class="comment-actions">
            <el-button 
              type="text" 
              size="small"
              @click="likeComment(comment)"
            >
              <el-icon><Star /></el-icon>
              {{ comment.likeCount || 0 }}
            </el-button>
            <el-button 
              v-if="canEdit(comment)" 
              type="text"
              size="small"
              @click="editComment(comment)"
            >
              编辑
            </el-button>
            <el-button 
              v-if="canDelete(comment)" 
              type="text"
              size="small"
              @click="deleteComment(comment)"
            >
              删除
            </el-button>
          </div>
        </div>
      </div>
    </div>

    <div
      v-if="total > 0"
      class="pagination"
    >
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :page-sizes="[5, 10, 20]"
        :total="total"
        layout="total, sizes, prev, pager, next"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
    </div>

    <!-- 发表评论对话框 -->
    <el-dialog
      v-model="showCommentDialog"
      :title="editingComment ? '编辑评论' : '发表评论'"
      width="500px"
    >
      <el-form
        ref="commentFormRef"
        :model="commentForm"
        :rules="commentRules"
      >
        <el-form-item
          label="评分"
          prop="rating"
        >
          <el-rate v-model="commentForm.rating" />
        </el-form-item>
        <el-form-item
          label="评论内容"
          prop="content"
        >
          <el-input
            v-model="commentForm.content"
            type="textarea"
            :rows="4"
            placeholder="请输入您的评论..."
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showCommentDialog = false">
          取消
        </el-button>
        <el-button
          type="primary"
          @click="submitComment"
        >
          提交
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Star } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'
import { 
  getCommentList, 
  createComment, 
  updateComment, 
  deleteComment as deleteCommentApi,
  likeComment as likeCommentApi,
  getCommentStats
} from '@/api/comment'
import { recordBehavior } from '@/api/userBehavior'

const props = defineProps({
  bookId: {
    type: Number,
    required: true
  }
})

const userStore = useUserStore()

const comments = ref([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)
const loading = ref(false)
const showCommentDialog = ref(false)
const editingComment = ref(null)
const stats = ref({})

const commentForm = reactive({
  rating: 5,
  content: ''
})

const commentRules = {
  content: [
    { required: true, message: '请输入评论内容', trigger: 'blur' },
    { min: 10, message: '评论内容至少10个字符', trigger: 'blur' }
  ],
  rating: [
    { required: true, message: '请选择评分', trigger: 'change' }
  ]
}

const commentFormRef = ref()

// 加载评论列表
const loadComments = async () => {
  loading.value = true
  try {
    const response = await getCommentList(props.bookId, {
      current: currentPage.value,
      size: pageSize.value
    })
    
    if (response.code === 200) {
      comments.value = response.data.records
      total.value = response.data.total
    }
  } catch (error) {
    console.error('加载评论失败:', error)
  } finally {
    loading.value = false
  }
}

// 加载评论统计
const loadStats = async () => {
  try {
    const response = await getCommentStats()
    if (response.code === 200) {
      stats.value = response.data
    }
  } catch (error) {
    console.error('加载评论统计失败:', error)
  }
}

// 提交评论
const submitComment = async () => {
  if (!commentFormRef.value) return
  
  try {
    await commentFormRef.value.validate()
    
    const commentData = {
      bookId: props.bookId,
      userId: userStore.userInfo.id,
      content: commentForm.content,
      rating: commentForm.rating
    }
    
    let response
    if (editingComment.value) {
      commentData.id = editingComment.value.id
      response = await updateComment(commentData)
    } else {
      response = await createComment(commentData)
    }
    
    if (response.code === 200) {
      // 记录评价行为
      if (!editingComment.value) {
        try {
          await recordBehavior({
            userId: userStore.userInfo.id,
            bookId: props.bookId,
            behaviorType: 'RATE',
            rating: commentForm.rating,
            duration: null
          })
        } catch (behaviorError) {
          console.error('记录评价行为失败:', behaviorError)
        }
      }
      
      ElMessage.success(editingComment.value ? '评论更新成功' : '评论发表成功')
      showCommentDialog.value = false
      resetCommentForm()
      loadComments()
      loadStats()
    } else {
      ElMessage.error(response.message || '操作失败')
    }
  } catch (error) {
    console.error('提交评论失败:', error)
  }
}

// 编辑评论
const editComment = (comment) => {
  editingComment.value = comment
  commentForm.rating = comment.rating
  commentForm.content = comment.content
  showCommentDialog.value = true
}

// 删除评论
const deleteComment = async (comment) => {
  try {
    await ElMessageBox.confirm('确定要删除这条评论吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    const response = await deleteCommentApi(comment.id)
    if (response.code === 200) {
      ElMessage.success('评论删除成功')
      loadComments()
      loadStats()
    } else {
      ElMessage.error(response.message || '删除失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除评论失败:', error)
    }
  }
}

// 点赞评论
const likeComment = async (comment) => {
  try {
    const response = await likeCommentApi(comment.id)
    if (response.code === 200) {
      ElMessage.success('点赞成功')
      comment.likeCount = (comment.likeCount || 0) + 1
    } else {
      ElMessage.error(response.message || '点赞失败')
    }
  } catch (error) {
    console.error('点赞失败:', error)
  }
}

// 重置评论表单
const resetCommentForm = () => {
  editingComment.value = null
  commentForm.rating = 5
  commentForm.content = ''
  if (commentFormRef.value) {
    commentFormRef.value.resetFields()
  }
}

// 检查是否可以编辑评论
const canEdit = (comment) => {
  return userStore.isLoggedIn && comment.userId === userStore.userInfo.id
}

// 检查是否可以删除评论
const canDelete = (comment) => {
  return userStore.isLoggedIn && comment.userId === userStore.userInfo.id
}

// 格式化时间
const formatTime = (time) => {
  return new Date(time).toLocaleString()
}

// 分页处理
const handleSizeChange = (size) => {
  pageSize.value = size
  currentPage.value = 1
  loadComments()
}

const handleCurrentChange = (page) => {
  currentPage.value = page
  loadComments()
}

onMounted(() => {
  loadComments()
  loadStats()
})
</script>

<style scoped>
.comment-list {
  margin-top: 30px;
}

.comment-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.comment-header h3 {
  color: #333;
  font-size: 18px;
}

.comment-stats {
  background: #f8f9fa;
  padding: 20px;
  border-radius: 8px;
  margin-bottom: 20px;
}

.average-rating {
  display: flex;
  align-items: center;
  gap: 15px;
}

.rating-score {
  font-size: 24px;
  font-weight: bold;
  color: #ff9900;
}

.rating-count {
  color: #666;
  font-size: 14px;
}

.comments-container {
  margin-bottom: 20px;
}

.comment-item {
  display: flex;
  gap: 15px;
  padding: 20px 0;
  border-bottom: 1px solid #eee;
}

.comment-item:last-child {
  border-bottom: none;
}

.comment-content {
  flex: 1;
}

.comment-meta {
  display: flex;
  align-items: center;
  gap: 15px;
  margin-bottom: 10px;
}

.username {
  font-weight: 600;
  color: #333;
}

.time {
  color: #999;
  font-size: 12px;
}

.comment-text {
  color: #666;
  line-height: 1.6;
  margin-bottom: 10px;
}

.comment-actions {
  display: flex;
  gap: 10px;
}

.comment-actions .el-button {
  color: #999;
  font-size: 12px;
}

.comment-actions .el-button:hover {
  color: #409eff;
}

.pagination {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}
</style>