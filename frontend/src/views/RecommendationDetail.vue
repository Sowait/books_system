<template>
  <div class="recommendation-detail-page">
    <div class="page-container">
      <div class="page-header">
        <h1>{{ recommendation?.title || '推荐详情' }}</h1>
        <el-breadcrumb separator="/">
          <el-breadcrumb-item :to="{ path: '/' }">
            首页
          </el-breadcrumb-item>
          <el-breadcrumb-item :to="{ path: '/recommendation' }">
            推荐书单
          </el-breadcrumb-item>
          <el-breadcrumb-item>推荐详情</el-breadcrumb-item>
        </el-breadcrumb>
      </div>

      <div
        v-loading="loading"
        class="recommendation-content"
      >
        <div
          v-if="recommendation"
          class="recommendation-detail"
        >
          <!-- 推荐书单信息 -->
          <div class="recommendation-header">
            <div class="header-left">
              <img
                :src="recommendation.coverImage || '/default-booklist.jpg'"
                :alt="recommendation.title"
                class="cover-image"
              >
              <div class="basic-info">
                <h2 class="title">
                  {{ recommendation.title }}
                </h2>
                <p class="description">
                  {{ recommendation.description }}
                </p>
                
                <div class="meta-info">
                  <div class="creator-info">
                    <img
                      :src="recommendation.creatorAvatar || '/default-avatar.jpg'"
                      :alt="recommendation.creatorName"
                      class="creator-avatar"
                    >
                    <div>
                      <div class="creator-name">
                        {{ recommendation.creatorName }}
                      </div>
                      <div class="create-time">
                        {{ formatDate(recommendation.createdAt) }}
                      </div>
                    </div>
                  </div>
                  
                  <div class="stats-info">
                    <span class="stat-item">
                      <el-icon><View /></el-icon>
                      {{ recommendation.viewCount || 0 }} 浏览
                    </span>
                    <span class="stat-item">
                      <el-icon><Star /></el-icon>
                      {{ recommendation.likeCount || 0 }} 点赞
                    </span>
                    <span class="stat-item">
                      <el-icon><Collection /></el-icon>
                      {{ books.length }} 本图书
                    </span>
                  </div>
                </div>
                
                <div
                  v-if="recommendation.tags"
                  class="tags-section"
                >
                  <el-tag 
                    v-for="tag in recommendation.tags.split(',')" 
                    :key="tag" 
                    size="small" 
                    type="info"
                    class="tag-item"
                  >
                    {{ tag }}
                  </el-tag>
                </div>
              </div>
            </div>
            
            <div class="header-actions">
              <el-button
                type="primary"
                :loading="likeLoading"
                @click="handleLike"
              >
                <el-icon><Star /></el-icon>
                {{ recommendation.isLiked ? '已点赞' : '点赞' }}
              </el-button>
              <el-button @click="handleShare">
                <el-icon><Share /></el-icon>
                分享
              </el-button>
            </div>
          </div>

          <!-- 图书列表 -->
          <div class="books-section">
            <h3>书单中的图书</h3>
            <div
              v-loading="booksLoading"
              class="books-grid"
            >
              <div 
                v-for="book in books" 
                :key="book.id" 
                class="book-card"
                @click="goToBookDetail(book.id)"
              >
                <div class="book-cover">
                  <img
                    :src="book.coverImage || '/default-book.jpg'"
                    :alt="book.title"
                  >
                  <div class="book-number">
                    {{ book.sortOrder + 1 }}
                  </div>
                </div>
                <div class="book-info">
                  <h4 class="book-title">
                    {{ book.title }}
                  </h4>
                  <p class="book-author">
                    {{ book.author }}
                  </p>
                  <p class="book-description">
                    {{ book.description }}
                  </p>
                  <div class="book-meta">
                    <span class="age-range">{{ book.ageRange }}</span>
                    <span class="price">¥{{ book.price }}</span>
                  </div>
                </div>
              </div>
            </div>
            
            <div
              v-if="!booksLoading && books.length === 0"
              class="empty-books"
            >
              <el-empty description="暂无图书" />
            </div>
          </div>

          <!-- 推荐理由 -->
          <div
            v-if="recommendation.reason"
            class="reason-section"
          >
            <h3>推荐理由</h3>
            <div class="reason-content">
              {{ recommendation.reason }}
            </div>
          </div>
        </div>

        <div
          v-if="!loading && !recommendation"
          class="empty-state"
        >
          <el-empty description="推荐书单不存在或已删除">
            <el-button
              type="primary"
              @click="$router.push('/recommendation')"
            >
              返回推荐列表
            </el-button>
          </el-empty>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { View, Star, Collection, Share } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'
import { 
  getRecommendationList,
  getBooksInList,
  likeRecommendationList,
  incrementViewCount
} from '@/api/recommendation'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const booksLoading = ref(false)
const likeLoading = ref(false)
const recommendation = ref(null)
const books = ref([])

// 加载推荐详情
const loadRecommendationDetail = async () => {
  loading.value = true
  try {
    const id = route.params.id
    const response = await getRecommendationList(id)
    
    if (response.code === 200) {
      recommendation.value = response.data
      // 设置一些默认值
      recommendation.value.isLiked = false
      recommendation.value.viewCount = recommendation.value.viewCount || 0
      recommendation.value.likeCount = recommendation.value.likeCount || 0
      
      // 加载图书列表
      await loadBooks()
      
      // 增加浏览量
      await incrementViewCount(id)
    } else {
      recommendation.value = null
      ElMessage.error('推荐书单不存在')
    }
  } catch (error) {
    console.error('加载推荐详情失败:', error)
    recommendation.value = null
    ElMessage.error('加载失败')
  } finally {
    loading.value = false
  }
}

// 加载书单中的图书
const loadBooks = async () => {
  booksLoading.value = true
  try {
    const response = await getBooksInList(recommendation.value.id)
    if (response.code === 200) {
      books.value = response.data.map((book, index) => ({
        ...book,
        sortOrder: index
      }))
    }
  } catch (error) {
    console.error('加载图书列表失败:', error)
    ElMessage.error('加载图书列表失败')
  } finally {
    booksLoading.value = false
  }
}

// 点赞
const handleLike = async () => {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  
  likeLoading.value = true
  try {
    const response = await likeRecommendationList(recommendation.value.id)
    if (response.code === 200) {
      recommendation.value.isLiked = !recommendation.value.isLiked
      recommendation.value.likeCount += recommendation.value.isLiked ? 1 : -1
      ElMessage.success(recommendation.value.isLiked ? '点赞成功' : '取消点赞')
    }
  } catch (error) {
    console.error('点赞失败:', error)
    ElMessage.error('操作失败')
  } finally {
    likeLoading.value = false
  }
}

// 分享
const handleShare = () => {
  const url = window.location.href
  navigator.clipboard.writeText(url).then(() => {
    ElMessage.success('链接已复制到剪贴板')
  }).catch(() => {
    ElMessage.error('复制失败')
  })
}

// 跳转到图书详情
const goToBookDetail = (bookId) => {
  router.push(`/books/${bookId}`)
}

// 格式化日期
const formatDate = (dateString) => {
  if (!dateString) return ''
  return new Date(dateString).toLocaleDateString('zh-CN')
}

onMounted(() => {
  loadRecommendationDetail()
})
</script>

<style scoped>
.recommendation-detail-page {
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

.recommendation-content {
  background: white;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.recommendation-detail {
  padding: 30px;
}

.recommendation-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 40px;
  gap: 30px;
}

.header-left {
  display: flex;
  gap: 20px;
  flex: 1;
}

.cover-image {
  width: 200px;
  height: 250px;
  object-fit: cover;
  border-radius: 8px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
}

.basic-info {
  flex: 1;
}

.title {
  color: #333;
  margin-bottom: 15px;
  font-size: 2rem;
  font-weight: 600;
}

.description {
  color: #666;
  line-height: 1.6;
  margin-bottom: 20px;
  font-size: 16px;
}

.meta-info {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
}

.creator-info {
  display: flex;
  align-items: center;
  gap: 10px;
}

.creator-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  object-fit: cover;
}

.creator-name {
  color: #333;
  font-weight: 500;
  font-size: 14px;
}

.create-time {
  color: #666;
  font-size: 12px;
}

.stats-info {
  display: flex;
  gap: 20px;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 4px;
  color: #666;
  font-size: 14px;
}

.tags-section {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.tag-item {
  margin: 0;
}

.header-actions {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.books-section {
  margin-bottom: 40px;
}

.books-section h3 {
  color: #333;
  margin-bottom: 20px;
  font-size: 1.5rem;
}

.books-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 20px;
}

.book-card {
  display: flex;
  background: #f8f9fa;
  border-radius: 8px;
  padding: 15px;
  cursor: pointer;
  transition: all 0.3s;
  gap: 15px;
}

.book-card:hover {
  background: #e9ecef;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.book-cover {
  position: relative;
  flex-shrink: 0;
}

.book-cover img {
  width: 80px;
  height: 120px;
  object-fit: cover;
  border-radius: 4px;
}

.book-number {
  position: absolute;
  top: -8px;
  left: -8px;
  width: 24px;
  height: 24px;
  background: #409eff;
  color: white;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  font-weight: 600;
}

.book-info {
  flex: 1;
}

.book-title {
  color: #333;
  margin-bottom: 8px;
  font-size: 16px;
  font-weight: 500;
  line-height: 1.4;
}

.book-author {
  color: #666;
  margin-bottom: 8px;
  font-size: 14px;
}

.book-description {
  color: #666;
  line-height: 1.4;
  margin-bottom: 12px;
  font-size: 14px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.book-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.age-range {
  color: #409eff;
  background: #ecf5ff;
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 12px;
}

.price {
  color: #f56c6c;
  font-weight: 600;
  font-size: 16px;
}

.empty-books {
  text-align: center;
  padding: 40px;
}

.reason-section {
  margin-top: 40px;
  padding-top: 30px;
  border-top: 1px solid #eee;
}

.reason-section h3 {
  color: #333;
  margin-bottom: 15px;
  font-size: 1.5rem;
}

.reason-content {
  color: #666;
  line-height: 1.8;
  font-size: 16px;
  background: #f8f9fa;
  padding: 20px;
  border-radius: 8px;
}

.empty-state {
  text-align: center;
  padding: 60px 20px;
}

@media (max-width: 768px) {
  .recommendation-detail-page {
    padding: 10px 0;
  }
  
  .page-container {
    padding: 0 10px;
  }
  
  .recommendation-detail {
    padding: 20px;
  }
  
  .recommendation-header {
    flex-direction: column;
    gap: 20px;
  }
  
  .header-left {
    flex-direction: column;
    gap: 15px;
  }
  
  .cover-image {
    width: 100%;
    max-width: 300px;
    height: auto;
    margin: 0 auto;
  }
  
  .meta-info {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }
  
  .books-grid {
    grid-template-columns: 1fr;
    gap: 15px;
  }
  
  .book-card {
    padding: 12px;
  }
}
</style>