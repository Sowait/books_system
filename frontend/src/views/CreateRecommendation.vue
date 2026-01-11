<template>
  <div class="create-recommendation-page">
    <div class="page-container">
      <div class="page-header">
        <h1>创建推荐书单</h1>
        <el-breadcrumb separator="/">
          <el-breadcrumb-item :to="{ path: '/' }">
            首页
          </el-breadcrumb-item>
          <el-breadcrumb-item :to="{ path: '/recommendation' }">
            推荐书单
          </el-breadcrumb-item>
          <el-breadcrumb-item>创建推荐</el-breadcrumb-item>
        </el-breadcrumb>
      </div>

      <div class="create-form-container">
        <el-form
          ref="recommendFormRef"
          v-loading="loading"
          :model="recommendForm"
          :rules="recommendRules"
          label-width="100px"
        >
          <!-- 基本信息 -->
          <div class="form-section">
            <h3>基本信息</h3>
            <el-form-item
              label="书单标题"
              prop="title"
            >
              <el-input
                v-model="recommendForm.title"
                placeholder="请输入书单标题"
                maxlength="50"
                show-word-limit
              />
            </el-form-item>

            <el-form-item
              label="书单描述"
              prop="description"
            >
              <el-input
                v-model="recommendForm.description"
                type="textarea"
                :rows="4"
                placeholder="请输入书单描述"
                maxlength="200"
                show-word-limit
              />
            </el-form-item>

            <el-form-item
              label="封面图片"
              prop="coverImage"
            >
              <el-input
                v-model="recommendForm.coverImage"
                placeholder="请输入封面图片URL"
              />
              <div
                v-if="recommendForm.coverImage"
                class="image-preview"
              >
                <img
                  :src="recommendForm.coverImage"
                  alt="封面预览"
                >
              </div>
            </el-form-item>

            <el-form-item
              label="推荐理由"
              prop="reason"
            >
              <el-input
                v-model="recommendForm.reason"
                type="textarea"
                :rows="4"
                placeholder="请详细说明推荐这些图书的理由"
                maxlength="500"
                show-word-limit
              />
            </el-form-item>

            <el-form-item
              label="标签"
              prop="tags"
            >
              <el-select
                v-model="recommendForm.tags"
                multiple
                filterable
                allow-create
                default-first-option
                placeholder="请选择或输入标签"
                style="width: 100%"
              >
                <el-option
                  v-for="tag in availableTags"
                  :key="tag"
                  :label="tag"
                  :value="tag"
                />
              </el-select>
            </el-form-item>
          </div>

          <!-- 选择图书 -->
          <div class="form-section">
            <h3>选择图书</h3>
            <div class="book-selector">
              <div class="search-section">
                <el-input
                  v-model="bookSearchKeyword"
                  placeholder="搜索图书名称或作者"
                  @keyup.enter="searchBooks"
                >
                  <template #append>
                    <el-button @click="searchBooks">
                      <el-icon><Search /></el-icon>
                    </el-button>
                  </template>
                </el-input>
                
                <el-select
                  v-model="selectedCategory"
                  placeholder="选择分类"
                  clearable
                  style="width: 150px; margin-left: 10px;"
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
                
                <el-button
                  type="primary"
                  style="margin-left: 10px;"
                  @click="searchBooks"
                >
                  搜索
                </el-button>
              </div>

              <div
                v-loading="booksLoading"
                class="book-search-results"
              >
                <div class="available-books">
                  <h4>可选图书</h4>
                  <div class="book-list">
                    <div 
                      v-for="book in availableBooks" 
                      :key="book.id"
                      class="book-item"
                      :class="{ 'selected': isBookSelected(book.id) }"
                      @click="toggleBookSelection(book)"
                    >
                      <img
                        :src="book.coverImage || '/default-book.jpg'"
                        :alt="book.title"
                        class="book-cover"
                      >
                      <div class="book-info">
                        <h5>{{ book.title }}</h5>
                        <p>{{ book.author }}</p>
                        <p>{{ book.ageRange }}</p>
                        <span class="price">¥{{ book.price }}</span>
                      </div>
                      <div class="book-actions">
                        <el-button
                          :type="isBookSelected(book.id) ? 'success' : 'primary'"
                          size="small"
                          @click.stop="toggleBookSelection(book)"
                        >
                          {{ isBookSelected(book.id) ? '已添加' : '添加' }}
                        </el-button>
                      </div>
                    </div>
                  </div>
                  
                  <div
                    v-if="!booksLoading && availableBooks.length === 0"
                    class="empty-books"
                  >
                    <el-empty description="暂无图书" />
                  </div>
                </div>
              </div>
            </div>
          </div>

          <!-- 已选图书 -->
          <div
            v-if="selectedBooks.length > 0"
            class="form-section"
          >
            <h3>已选图书 ({{ selectedBooks.length }})</h3>
            <div class="selected-books">
              <div 
                v-for="(book, index) in selectedBooks" 
                :key="book.id"
                class="selected-book-item"
              >
                <div class="book-rank">
                  {{ index + 1 }}
                </div>
                <img
                  :src="book.coverImage || '/default-book.jpg'"
                  :alt="book.title"
                  class="book-cover"
                >
                <div class="book-info">
                  <h5>{{ book.title }}</h5>
                  <p>{{ book.author }}</p>
                </div>
                <div class="book-actions">
                  <el-button
                    type="text"
                    size="small"
                    :disabled="index === 0"
                    @click="moveBookUp(index)"
                  >
                    <el-icon><ArrowUp /></el-icon>
                  </el-button>
                  <el-button
                    type="text"
                    size="small"
                    :disabled="index === selectedBooks.length - 1"
                    @click="moveBookDown(index)"
                  >
                    <el-icon><ArrowDown /></el-icon>
                  </el-button>
                  <el-button
                    type="danger"
                    size="small"
                    @click="removeBook(index)"
                  >
                    移除
                  </el-button>
                </div>
              </div>
            </div>
          </div>

          <!-- 提交按钮 -->
          <div class="form-actions">
            <el-button
              size="large"
              @click="$router.push('/recommendation')"
            >
              取消
            </el-button>
            <el-button
              type="primary"
              size="large"
              :loading="submitLoading"
              :disabled="selectedBooks.length === 0"
              @click="handleSubmit"
            >
              创建书单
            </el-button>
          </div>
        </el-form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Search, ArrowUp, ArrowDown } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'
import { createRecommendationList } from '@/api/recommendation'
import { getBookList } from '@/api/book'

const router = useRouter()
const userStore = useUserStore()

const recommendFormRef = ref()
const loading = ref(false)
const booksLoading = ref(false)
const submitLoading = ref(false)

const recommendForm = reactive({
  title: '',
  description: '',
  coverImage: '',
  reason: '',
  tags: []
})

const recommendRules = {
  title: [
    { required: true, message: '请输入书单标题', trigger: 'blur' },
    { min: 2, max: 50, message: '标题长度在 2 到 50 个字符', trigger: 'blur' }
  ],
  description: [
    { required: true, message: '请输入书单描述', trigger: 'blur' },
    { min: 10, max: 200, message: '描述长度在 10 到 200 个字符', trigger: 'blur' }
  ],
  reason: [
    { required: true, message: '请输入推荐理由', trigger: 'blur' },
    { min: 20, max: 500, message: '推荐理由长度在 20 到 500 个字符', trigger: 'blur' }
  ]
}

const availableTags = [
  '经典名著',
  '获奖作品',
  '启蒙读物',
  '科普知识',
  '成长故事',
  '亲子共读',
  '想象力',
  '情商培养'
]

const bookSearchKeyword = ref('')
const selectedCategory = ref('')
const availableBooks = ref([])
const selectedBooks = ref([])

// 搜索图书
const searchBooks = async () => {
  booksLoading.value = true
  try {
    const params = {
      current: 1,
      size: 50,
      keyword: bookSearchKeyword.value || undefined,
      categoryId: selectedCategory.value || undefined
    }
    
    const response = await getBookList(params)
    if (response.code === 200) {
      availableBooks.value = response.data.records.filter(book => 
        !isBookSelected(book.id)
      )
    }
  } catch (error) {
    console.error('搜索图书失败:', error)
    ElMessage.error('搜索图书失败')
  } finally {
    booksLoading.value = false
  }
}

// 检查图书是否已选中
const isBookSelected = (bookId) => {
  return selectedBooks.value.some(book => book.id === bookId)
}

// 切换图书选择状态
const toggleBookSelection = (book) => {
  if (isBookSelected(book.id)) {
    removeBookByIndex(selectedBooks.value.findIndex(b => b.id === book.id))
  } else {
    selectedBooks.value.push(book)
  }
}

// 移除图书
const removeBook = (index) => {
  selectedBooks.value.splice(index, 1)
}

const removeBookByIndex = (index) => {
  if (index >= 0) {
    selectedBooks.value.splice(index, 1)
  }
}

// 上移图书
const moveBookUp = (index) => {
  if (index > 0) {
    const book = selectedBooks.value.splice(index, 1)[0]
    selectedBooks.value.splice(index - 1, 0, book)
  }
}

// 下移图书
const moveBookDown = (index) => {
  if (index < selectedBooks.value.length - 1) {
    const book = selectedBooks.value.splice(index, 1)[0]
    selectedBooks.value.splice(index + 1, 0, book)
  }
}

// 提交表单
const handleSubmit = async () => {
  if (!recommendFormRef.value) return
  
  if (selectedBooks.value.length === 0) {
    ElMessage.warning('请至少选择一本图书')
    return
  }
  
  try {
    await recommendFormRef.value.validate()
    
    submitLoading.value = true
    
    const bookIds = selectedBooks.value.map(book => book.id)
    
    const data = {
      ...recommendForm,
      tags: recommendForm.tags.join(','),
      bookIds
    }
    
    const response = await createRecommendationList(data)
    
    if (response.code === 200) {
      ElMessage.success('创建成功')
      router.push('/recommendation')
    } else {
      ElMessage.error(response.message || '创建失败')
    }
  } catch (error) {
    console.error('创建推荐书单失败:', error)
    ElMessage.error('创建失败')
  } finally {
    submitLoading.value = false
  }
}

onMounted(() => {
  // 检查用户是否登录
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  
  // 检查用户是否有创建推荐的权限
  if (!userStore.isRecommender && !userStore.isAdmin) {
    ElMessage.warning('您没有创建推荐的权限')
    router.push('/recommendation')
    return
  }
  
  // 加载初始图书列表
  searchBooks()
})
</script>

<style scoped>
.create-recommendation-page {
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

.create-form-container {
  background: white;
  border-radius: 12px;
  padding: 30px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.form-section {
  margin-bottom: 40px;
  padding-bottom: 30px;
  border-bottom: 1px solid #f0f0f0;
}

.form-section:last-child {
  border-bottom: none;
}

.form-section h3 {
  color: #333;
  margin-bottom: 20px;
  font-size: 1.3rem;
  font-weight: 600;
}

.image-preview {
  margin-top: 10px;
}

.image-preview img {
  max-width: 200px;
  max-height: 150px;
  object-fit: cover;
  border-radius: 4px;
  border: 1px solid #ddd;
}

.book-selector {
  border: 1px solid #ddd;
  border-radius: 8px;
  overflow: hidden;
}

.search-section {
  padding: 15px;
  background: #f8f9fa;
  border-bottom: 1px solid #ddd;
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 10px;
}

.search-section .el-input {
  flex: 1;
  min-width: 200px;
}

.book-search-results {
  max-height: 400px;
  overflow-y: auto;
}

.available-books h4 {
  padding: 15px;
  margin: 0;
  background: #f8f9fa;
  border-bottom: 1px solid #eee;
  font-size: 14px;
  color: #666;
}

.book-list {
  padding: 15px;
}

.book-item {
  display: flex;
  align-items: center;
  padding: 12px;
  border: 1px solid #eee;
  border-radius: 6px;
  margin-bottom: 10px;
  cursor: pointer;
  transition: all 0.3s;
}

.book-item:hover {
  background: #f8f9fa;
  border-color: #409eff;
}

.book-item.selected {
  background: #ecf5ff;
  border-color: #409eff;
}

.book-cover {
  width: 60px;
  height: 80px;
  object-fit: cover;
  border-radius: 4px;
  margin-right: 12px;
  flex-shrink: 0;
}

.book-info {
  flex: 1;
  margin-right: 12px;
}

.book-info h5 {
  margin: 0 0 5px 0;
  color: #333;
  font-size: 14px;
  font-weight: 500;
}

.book-info p {
  margin: 0 0 3px 0;
  color: #666;
  font-size: 12px;
}

.price {
  color: #f56c6c;
  font-weight: 600;
  font-size: 14px;
}

.selected-books {
  max-height: 300px;
  overflow-y: auto;
}

.selected-book-item {
  display: flex;
  align-items: center;
  padding: 12px;
  border: 1px solid #eee;
  border-radius: 6px;
  margin-bottom: 10px;
  background: #f8f9fa;
}

.book-rank {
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
  margin-right: 12px;
  flex-shrink: 0;
}

.book-actions {
  display: flex;
  gap: 5px;
  flex-shrink: 0;
}

.empty-books {
  text-align: center;
  padding: 40px;
}

.form-actions {
  display: flex;
  justify-content: center;
  gap: 20px;
  margin-top: 40px;
}

.form-actions .el-button {
  padding: 12px 30px;
}

@media (max-width: 768px) {
  .create-recommendation-page {
    padding: 10px 0;
  }
  
  .page-container {
    padding: 0 10px;
  }
  
  .create-form-container {
    padding: 20px;
  }
  
  .search-section {
    flex-direction: column;
    align-items: stretch;
  }
  
  .search-section .el-input {
    margin-bottom: 10px;
  }
  
  .book-item,
  .selected-book-item {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }
  
  .book-info {
    width: 100%;
    margin-right: 0;
  }
  
  .book-actions {
    width: 100%;
    justify-content: flex-end;
  }
  
  .form-actions {
    flex-direction: column;
    align-items: stretch;
  }
}
</style>