<template>
  <div class="book-list-container">
    <div class="page-container">
      <div class="page-header">
        <h1>图书列表</h1>
      </div>

      <div class="filter-section">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索图书名称或作者"
          style="width: 300px"
          @keyup.enter="searchBooks"
        />

      

        <el-select
          v-model="selectedCategory"
          placeholder="选择分类"
          style="width: 150px"
        >
          <el-option
            label="全部分类"
            value=""
          />
          <el-option
            label="文学艺术"
            value="1"
          />
          <el-option
            label="科普百科"
            value="2"
          />
          <el-option
            label="教育学习"
            value="3"
          />
          <el-option
            label="生活益智"
            value="4"
          />
          <el-option
            label="绘本漫画"
            value="5"
          />
        </el-select>

        <el-select
          v-model="selectedAgeRange"
          placeholder="年龄段"
          style="width: 150px"
        >
          <el-option
            label="全部年龄"
            value=""
          />
          <el-option
            label="3-5岁"
            value="3-5"
          />
          <el-option
            label="6-8岁"
            value="6-8"
          />
          <el-option
            label="9-12岁"
            value="9-12"
          />
          <el-option
            label="13-15岁"
            value="13-15"
          />
        </el-select>

        <el-select
          v-model="sortBy"
          placeholder="排序方式"
          style="width: 150px"
        >
          <el-option
            label="最早发布"
            value="created_at"
          />
          <el-option
            label="价格从低到高"
            value="price_asc"
          />
          <el-option
            label="价格从高到低"
            value="price_desc"
          />
          <el-option
            label="评分最高"
            value="rating"
          />
        </el-select>

        <el-button
          type="default"
          class="search-button"
          @click="searchBooks"
        >
          <el-icon><Search /></el-icon>
          搜索
        </el-button>
        <el-button
          type="default"
          class="reset-button"
          @click="resetFilters"
        >
          <el-icon><Refresh /></el-icon>
          重置
        </el-button>
      </div>

      <div
        v-loading="loading"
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
            <div
              v-if="book.averageRating"
              class="book-rating"
            >
              <el-icon><Star /></el-icon>
              {{ book.averageRating.toFixed(1) }}
            </div>
          </div>
          <div class="book-info">
            <h3 class="book-title">
              {{ book.title }}
            </h3>
            <p class="book-author">
              {{ book.author }}
            </p>
            <p class="book-age-range">
              {{ book.ageRange }}
            </p>
            <div class="book-price">
              ¥{{ book.price }}
            </div>
          </div>
        </div>
      </div>

      <div
        v-if="total > 0"
        class="pagination-container"
      >
        <el-pagination
          :current-page="currentPage"
          :page-size="pageSize"
          :page-sizes="[12, 24, 48]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>

      <div
        v-if="!loading && books.length === 0"
        class="empty-state"
      >
        <el-empty description="暂无图书数据" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Search, Star, Refresh } from '@element-plus/icons-vue'
import { getBookList } from '@/api/book'
import { recordBehavior } from '@/api/userBehavior'
import CategorySelector from '@/components/CategorySelector.vue'
import { useUserStore } from '@/store/user'

const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const books = ref([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(12)
const searchKeyword = ref('')
const selectedCategory = ref('')
const selectedAgeRange = ref('')
const sortBy = ref('created_at')

const loadBooks = async () => {
  loading.value = true
  
  try {
    const params = {
      current: currentPage.value,
      size: pageSize.value,
      keyword: searchKeyword.value || undefined,
      categoryId: selectedCategory.value || undefined,
      ageRange: selectedAgeRange.value || undefined,
      sortBy: sortBy.value,
      status: 1 // 只显示已发布的图书
    }
    
    const response = await getBookList(params)
    
    if (response.code === 200) {
      books.value = response.data.records
      total.value = response.data.total
    } else {
      console.error('加载图书失败:', response.message)
    }
  } catch (error) {
    console.error('加载图书失败:', error)
  } finally {
    loading.value = false
  }
}

const searchBooks = () => {
  currentPage.value = 1
  loadBooks()
}

const handleCategoryChange = () => {
  currentPage.value = 1
  loadBooks()
}

const handleSizeChange = (size) => {
  pageSize.value = size
  currentPage.value = 1
  loadBooks()
}

const handleCurrentChange = (page) => {
  currentPage.value = page
  loadBooks()
}

const goToBookDetail = async (bookId) => {
  // 预记录浏览行为
  if (userStore.isLoggedIn) {
    try {
      await recordBehavior({
        userId: userStore.userInfo.id,
        bookId: bookId,
        behaviorType: 'VIEW',
        duration: null
      })
    } catch (error) {
      console.error('记录浏览行为失败:', error)
    }
  }
  router.push(`/books/${bookId}`)
}

const resetFilters = () => {
  searchKeyword.value = ''
  selectedCategory.value = ''
  selectedAgeRange.value = ''
  sortBy.value = 'created_at'
  currentPage.value = 1
  loadBooks()
}

onMounted(() => {
  loadBooks()
})
</script>

<style scoped>
.book-list-container {
  min-height: 100vh;
  background: #f5f5f5;
  padding: 20px 0;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30px;
}

.page-header h1 {
  color: #333;
  font-size: 2rem;
}

.filter-section {
  display: flex;
  gap: 15px;
  margin-bottom: 30px;
  flex-wrap: wrap;
  align-items: center;
}

.reset-button {
  color: #666;
  border-color: #dcdfe6;
}

.reset-button:hover {
  color: #409eff;
  border-color: #409eff;
  background: #ecf5ff;
}

.books-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 20px;
  margin-bottom: 40px;
}

.book-card {
  background: white;
  border-radius: 8px;
  overflow: hidden;
  cursor: pointer;
  transition: transform 0.3s ease, box-shadow 0.3s ease;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.book-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.15);
}

.book-cover {
  position: relative;
  width: 100%;
  height: 280px;
  overflow: hidden;
}

.book-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s ease;
}

.book-card:hover .book-cover img {
  transform: scale(1.05);
}

.book-rating {
  position: absolute;
  top: 10px;
  right: 10px;
  background: rgba(0, 0, 0, 0.7);
  color: white;
  padding: 4px 8px;
  border-radius: 4px;
  font-size: 12px;
  display: flex;
  align-items: center;
  gap: 4px;
}

.book-info {
  padding: 15px;
}

.book-title {
  font-size: 16px;
  font-weight: 600;
  color: #333;
  margin-bottom: 8px;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.book-author {
  color: #666;
  font-size: 14px;
  margin-bottom: 5px;
}

.book-age-range {
  color: #409eff;
  font-size: 12px;
  background: #ecf5ff;
  padding: 2px 6px;
  border-radius: 4px;
  display: inline-block;
  margin-bottom: 10px;
}

.book-price {
  color: #f56c6c;
  font-size: 18px;
  font-weight: 600;
}

.pagination-container {
  display: flex;
  justify-content: center;
  margin-top: 40px;
}

.empty-state {
  text-align: center;
  padding: 60px 0;
}

@media (max-width: 768px) {
  .page-header {
    flex-direction: column;
    gap: 20px;
    align-items: stretch;
  }
  
  .search-bar {
    width: 100%;
  }
  
  .search-bar .el-input {
    width: 100% !important;
  }
  
  .filter-section {
    justify-content: center;
  }
  
  .books-grid {
    grid-template-columns: repeat(auto-fill, minmax(150px, 1fr));
    gap: 15px;
  }
  
  .book-cover {
    height: 220px;
  }
}
</style>