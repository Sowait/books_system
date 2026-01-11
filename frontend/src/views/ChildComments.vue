<template>
  <div
    class="child-comments"
    :class="{ embedded }"
  >
    <div
      v-if="!embedded"
      class="page-header"
    >
      <h2>子账户评论列表</h2>
      <el-button @click="goBack">
        返回
      </el-button>
    </div>

    <div
      v-if="childInfo"
      class="child-info"
    >
      <el-tag size="large">
        {{ childInfo.username }}
      </el-tag>
      <span class="age-range">{{ childInfo.ageRange }}</span>
    </div>

    <div
      v-loading="loading"
      class="comment-list"
    >
      <div
        v-if="comments.length === 0"
        class="empty-state"
      >
        <el-empty description="暂无评论" />
      </div>

      <div
        v-else
        class="comment-items"
      >
        <div
          v-for="comment in comments"
          :key="comment.id"
          class="comment-item"
        >
          <div class="book-info">
            <img
              :src="comment.bookCover || '/default-book.jpg'"
              :alt="comment.bookTitle"
            >
            <div>
              <h4>{{ comment.bookTitle }}</h4>
              <p>{{ comment.bookAuthor }}</p>
            </div>
          </div>
          <div class="comment-content">
            <div class="comment-rating">
              <el-rate
                v-model="comment.rating"
                disabled
                show-score
                text-color="#ff9900"
              />
            </div>
            <p class="comment-text">
              {{ comment.content }}
            </p>
            <div class="comment-meta">
              <span class="comment-time">{{ formatDate(comment.createdAt) }}</span>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getById } from '@/api/user'
import { getCommentsByUserId } from '@/api/comment'

const props = defineProps({
  childId: {
    type: [String, Number],
    default: undefined
  },
  embedded: {
    type: Boolean,
    default: false
  }
})

const route = useRoute()
const router = useRouter()

const loading = ref(false)
const comments = ref([])
const childInfo = ref(null)
const resolvedChildId = computed(() => props.childId ?? route.query.childId)

// 加载子账户信息
const loadChildInfo = async () => {
  if (!resolvedChildId.value) return
  
  try {
    const response = await getById(resolvedChildId.value)
    if (response.code === 200) {
      childInfo.value = response.data
    }
  } catch (error) {
    console.error('加载子账户信息失败:', error)
  }
}

// 加载评论列表
const loadComments = async () => {
  if (!resolvedChildId.value) {
    ElMessage.error('缺少子账户ID')
    return
  }
  
  loading.value = true
  try {
    const response = await getCommentsByUserId(resolvedChildId.value)
    if (response.code === 200) {
      comments.value = response.data || []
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

// 格式化日期
const formatDate = (date) => {
  if (!date) return '-'
  return new Date(date).toLocaleDateString()
}

// 返回
const goBack = () => {
  router.back()
}

watch(resolvedChildId, () => {
  loadChildInfo()
  loadComments()
}, { immediate: true })
</script>

<style scoped>
.child-comments {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}
.child-comments.embedded {
  max-width: none;
  margin: 0;
  padding: 0;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 1px solid #eee;
}

.page-header h2 {
  color: #333;
  margin: 0;
}

.child-info {
  margin-bottom: 20px;
  padding: 15px;
  background: #f5f7fa;
  border-radius: 8px;
  display: flex;
  align-items: center;
  gap: 15px;
}

.age-range {
  color: #666;
  font-size: 14px;
}

.comment-list {
  min-height: 400px;
}

.empty-state {
  padding: 60px 20px;
  text-align: center;
}

.comment-items {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.comment-item {
  padding: 20px;
  border: 1px solid #eee;
  border-radius: 8px;
  background: white;
  display: flex;
  gap: 20px;
}

.book-info {
  display: flex;
  gap: 15px;
  width: 300px;
  flex-shrink: 0;
}

.book-info img {
  width: 80px;
  height: 110px;
  object-fit: cover;
  border-radius: 4px;
}

.book-info h4 {
  margin: 0 0 8px 0;
  font-size: 16px;
  color: #333;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.book-info p {
  margin: 0;
  color: #666;
  font-size: 14px;
}

.comment-content {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.comment-rating {
  margin-bottom: 10px;
}

.comment-text {
  flex: 1;
  color: #333;
  line-height: 1.6;
  margin: 0 0 10px 0;
}

.comment-meta {
  color: #999;
  font-size: 13px;
  text-align: right;
}

.comment-time {
  color: #999;
}
</style>
