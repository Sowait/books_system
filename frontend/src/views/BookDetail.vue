<template>
  <div class="book-detail-container">
    <div class="page-container">
      <!-- 页面标题和回退按钮 -->
      <div class="page-header">
        <el-button
          type="text"
          class="back-button"
          @click="goBack"
        >
          <el-icon><ArrowLeft /></el-icon>
          返回
        </el-button>
        <h1 class="page-title">
          图书详情
        </h1>
      </div>
      
      <div
        v-loading="loading"
        class="book-detail-content"
      >
        <div
          v-if="book"
          class="book-main-info"
        >
          <div class="book-cover-section">
            <img
              :src="book.coverImage || '/default-book.jpg'"
              :alt="book.title"
              class="book-cover"
            >
            <div class="book-actions">
              <el-button
                type="primary"
                size="large"
                @click="handleCollect"
              >
                <el-icon><Star /></el-icon>
                {{ isCollected ? '已收藏' : '收藏' }}
              </el-button>
              <el-button
                type="success"
                size="large"
                @click="handlePurchase"
              >
                <el-icon><Shop /></el-icon>
                立即购买
              </el-button>
            </div>
          </div>

          <div class="book-info-section">
            <h1 class="book-title">
              {{ book.title }}
            </h1>
            <h2
              v-if="book.subtitle"
              class="book-subtitle"
            >
              {{ book.subtitle }}
            </h2>
            
            <div class="book-meta">
              <div class="meta-item">
                <span class="label">作者：</span>
                <span class="value">{{ book.author }}</span>
              </div>
              <div class="meta-item">
                <span class="label">出版社：</span>
                <span class="value">{{ book.publisher }}</span>
              </div>
              <div class="meta-item">
                <span class="label">出版日期：</span>
                <span class="value">{{ formatDate(book.publishDate) }}</span>
              </div>
              <div class="meta-item">
                <span class="label">适龄范围：</span>
                <span class="value age-range">{{ book.ageRange }}</span>
              </div>
              <div class="meta-item">
                <span class="label">页数：</span>
                <span class="value">{{ book.pageCount }}页</span>
              </div>
              <div class="meta-item">
                <span class="label">语言：</span>
                <span class="value">{{ book.language }}</span>
              </div>
            </div>

            <div class="book-price-section">
              <div class="price">
                <span class="price-label">价格：</span>
                <span class="price-value">¥{{ book.price }}</span>
              </div>
            </div>

            <div class="book-description">
              <h3>图书简介</h3>
              <p>{{ book.description }}</p>
            </div>

            <div
              v-if="bookTags && bookTags.length > 0"
              class="book-tags"
            >
              <h3>标签</h3>
              <div class="tags-container">
                <el-tag
                  v-for="tag in bookTags"
                  :key="tag.id"
                  :type="getTagType(tag.tagType)"
                  class="tag-item"
                >
                  {{ tag.tagName }}
                </el-tag>
              </div>
            </div>
          </div>
        </div>

        <!-- 评论组件 -->
        <CommentList
          v-if="book"
          :book-id="book.id"
        />
      </div>

      <div
        v-if="!loading && !book"
        class="empty-state"
      >
        <el-empty description="图书不存在或已下架">
          <el-button
            type="primary"
            @click="$router.push('/books')"
          >
            返回图书列表
          </el-button>
        </el-empty>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Star, Shop, ArrowLeft } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'
import { getBookDetail } from '@/api/book'
import { addFavorite, removeFavorite, checkFavoriteStatus, recordBehavior } from '@/api/userBehavior'
import { createOrder } from '@/api/order'
import CommentList from '@/components/CommentList.vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const book = ref(null)
const bookTags = ref([])
const isCollected = ref(false)

// 阅读时长跟踪
let readingStartTime = null
let readingTimer = null
let totalReadingTime = 0

const recordViewBehavior = async () => {
  try {
    await recordBehavior({
      userId: userStore.userInfo.id,
      bookId: parseInt(route.params.id),
      behaviorType: 'VIEW',
      duration: null
    })
  } catch (error) {
    console.error('记录浏览行为失败:', error)
  }
}

const loadBookDetail = async () => {
  loading.value = true
  try {
    const bookId = route.params.id
    const response = await getBookDetail(bookId)
    
    if (response.code === 200) {
      book.value = response.data
      
      // 如果用户已登录，检查收藏状态
      if (userStore.isLoggedIn) {
        await checkFavoriteStatusInternal()
      }
    } else {
      book.value = null
    }
  } catch (error) {
    console.error('加载图书详情失败:', error)
    book.value = null
  } finally {
    loading.value = false
  }
}

const checkFavoriteStatusInternal = async () => {
  try {
    const response = await checkFavoriteStatus(userStore.userInfo.id, book.value.id)
    if (response.code === 200) {
      isCollected.value = response.data
    }
  } catch (error) {
    console.error('检查收藏状态失败:', error)
  }
}

const handleCollect = async () => {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  
  try {
    const userId = userStore.userInfo.id
    const bookId = book.value.id
    
    if (isCollected.value) {
      // 取消收藏
      const response = await removeFavorite(userId, bookId)
      if (response.code === 200) {
        isCollected.value = false
        ElMessage.success('取消收藏成功')
      } else {
        ElMessage.error(response.message || '取消收藏失败')
      }
    } else {
      // 添加收藏
      const response = await addFavorite(userId, bookId)
      if (response.code === 200) {
        isCollected.value = true
        ElMessage.success('收藏成功')
      } else {
        ElMessage.error(response.message || '收藏失败')
      }
    }
  } catch (error) {
    console.error('收藏操作失败:', error)
    ElMessage.error('操作失败，请稍后重试')
    // 恢复原始状态
    isCollected.value = !isCollected.value
  }
}

const handlePurchase = async () => {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  
  try {
    // 创建订单
    const order = {
      userId: userStore.userInfo.id,
      totalAmount: book.value.price,
      paymentMethod: 'ALIPAY', // 默认支付方式
      receiverName: userStore.userInfo.username,
      receiverPhone: userStore.userInfo.phone || '',
      receiverAddress: userStore.userInfo.address || '',
      orderItems: [{
        bookId: book.value.id,
        bookTitle: book.value.title,
        bookAuthor: book.value.author,
        coverImage: book.value.coverImage,
        price: book.value.price,
        quantity: 1
      }]
    }
    
    const response = await createOrder(order)
    
    if (response.code === 200) {
      // 记录购买行为
      try {
        await recordBehavior({
          userId: userStore.userInfo.id,
          bookId: book.value.id,
          behaviorType: 'PURCHASE',
          duration: null
        })
      } catch (behaviorError) {
        console.error('记录购买行为失败:', behaviorError)
      }
      
      ElMessage.success('订单创建成功！')
      // 可以跳转到订单详情页或订单列表页
      router.push('/orders')
    } else {
      ElMessage.error(response.message || '订单创建失败')
    }
  } catch (error) {
    console.error('订单创建失败:', error)
    ElMessage.error('订单创建失败，请稍后重试')
  }
}

const formatDate = (dateString) => {
  if (!dateString) return '未知'
  return new Date(dateString).toLocaleDateString('zh-CN')
}

const getTagType = (tagType) => {
  const typeMap = {
    'EDUCATION': 'success',
    'INTEREST': 'primary',
    'DIFFICULTY': 'warning'
  }
  return typeMap[tagType] || 'info'
}

const goBack = () => {
  router.back()
}

// 开始阅读计时
const startReadingTimer = () => {
  if (!userStore.isLoggedIn) return
  
  readingStartTime = Date.now()
  readingTimer = setInterval(() => {
    const duration = Math.floor((Date.now() - readingStartTime) / 1000)
    // 每30秒记录一次阅读行为
    if (duration > 0 && duration % 30 === 0) {
      recordReadingBehavior(duration)
    }
  }, 30000)
}

// 记录阅读行为
const recordReadingBehavior = async (duration) => {
  try {
    await recordBehavior({
      userId: userStore.userInfo.id,
      bookId: book.value.id,
      behaviorType: 'VIEW',
      duration: duration
    })
    totalReadingTime += duration
  } catch (error) {
    console.error('记录阅读行为失败:', error)
  }
}

// 停止阅读计时
const stopReadingTimer = () => {
  if (readingTimer) {
    clearInterval(readingTimer)
    if (readingStartTime && book.value) {
      const totalDuration = Math.floor((Date.now() - readingStartTime) / 1000)
      recordReadingBehavior(totalDuration)
    }
    readingStartTime = null
    readingTimer = null
  }
}

onMounted(() => {
  loadBookDetail()
  // 记录浏览行为
  if (userStore.isLoggedIn && route.params.id) {
    recordViewBehavior()
  }
  
  // 开始阅读计时
  startReadingTimer()
})

// 页面卸载时停止计时
onUnmounted(() => {
  stopReadingTimer()
})
</script>

<style scoped>
.book-detail-container {
  min-height: 100vh;
  background: #f5f5f5;
  padding: 20px 0;
}

.page-header {
  display: flex;
  align-items: center;
  margin-bottom: 20px;
  background: white;
  padding: 15px 20px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.back-button {
  margin-right: 15px;
  padding: 8px 16px;
  color: #409eff;
  font-size: 16px;
  display: flex;
  align-items: center;
  gap: 5px;
}

.back-button:hover {
  background: #ecf5ff;
}

.page-title {
  margin: 0;
  color: #333;
  font-size: 24px;
  font-weight: 500;
}

.book-detail-content {
  background: white;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.book-main-info {
  display: flex;
  padding: 40px;
  gap: 40px;
}

.book-cover-section {
  flex-shrink: 0;
}

.book-cover {
  width: 300px;
  height: 400px;
  object-fit: cover;
  border-radius: 8px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.15);
}

.book-actions {
  margin-top: 20px;
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.book-actions .el-button {
  width: 100%;
  height: 45px;
  font-size: 16px;
}

.book-info-section {
  flex: 1;
}

.book-title {
  font-size: 2.5rem;
  color: #333;
  margin-bottom: 10px;
  line-height: 1.2;
}

.book-subtitle {
  font-size: 1.2rem;
  color: #666;
  margin-bottom: 30px;
  font-weight: 400;
}

.book-meta {
  margin-bottom: 30px;
}

.meta-item {
  display: flex;
  align-items: center;
  margin-bottom: 12px;
}

.label {
  width: 80px;
  color: #666;
  font-weight: 500;
}

.value {
  color: #333;
  flex: 1;
}

.age-range {
  color: #409eff;
  background: #ecf5ff;
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 14px;
}

.book-price-section {
  margin-bottom: 30px;
  padding: 20px;
  background: #f8f9fa;
  border-radius: 8px;
}

.price {
  display: flex;
  align-items: center;
  font-size: 1.2rem;
}

.price-label {
  color: #666;
  margin-right: 10px;
}

.price-value {
  color: #f56c6c;
  font-size: 2rem;
  font-weight: 600;
}

.book-description {
  margin-bottom: 30px;
}

.book-description h3 {
  color: #333;
  margin-bottom: 15px;
  font-size: 1.3rem;
}

.book-description p {
  color: #666;
  line-height: 1.8;
  font-size: 16px;
}

.book-tags h3 {
  color: #333;
  margin-bottom: 15px;
  font-size: 1.3rem;
}

.tags-container {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.tag-item {
  margin: 0;
}

.empty-state {
  text-align: center;
  padding: 60px 20px;
}

@media (max-width: 768px) {
  .book-main-info {
    flex-direction: column;
    padding: 20px;
    gap: 20px;
  }
  
  .book-cover {
    width: 100%;
    max-width: 300px;
    height: auto;
    margin: 0 auto;
  }
  
  .book-title {
    font-size: 2rem;
  }
  
  .price-value {
    font-size: 1.5rem;
  }
}
</style>