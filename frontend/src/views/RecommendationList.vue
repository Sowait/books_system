<template>
  <div class="recommendation-list">
    <div class="page-header">
      <h1>推荐书单</h1>
      <div class="header-actions">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索书单标题或描述"
          style="width: 300px"
          @keyup.enter="handleSearch"
        >
          <template #append>
            <el-button @click="handleSearch">
              <el-icon><Search /></el-icon>
            </el-button>
          </template>
        </el-input>
      </div>
    </div>

    <div class="tabs-container">
      <el-tabs
        v-model="activeTab"
        @tab-click="handleTabClick"
      >
        <el-tab-pane
          label="全部"
          name="all"
        >
          <div class="tab-content">
            <div
              v-if="loading"
              class="loading"
            >
              <el-skeleton
                :rows="5"
                animated
              />
            </div>
            <div
              v-else-if="allRecommendations.length === 0"
              class="empty"
            >
              <el-empty description="暂无推荐书单" />
            </div>
            <div
              v-else
              class="recommendation-grid"
            >
              <div
                v-for="item in allRecommendations"
                :key="item.id"
                class="recommendation-card"
                @click="viewDetail(item.id)"
              >
                <div class="card-cover">
                  <img
                    :src="item.coverImage || '/default-booklist.jpg'"
                    :alt="item.title"
                  >
                  <div class="card-overlay">
                    <el-button
                      type="primary"
                      size="small"
                    >
                      查看详情
                    </el-button>
                  </div>
                </div>
                <div class="card-content">
                  <h3 class="card-title">
                    {{ item.title }}
                  </h3>
                  <p class="card-description">
                    {{ item.description }}
                  </p>
                  <div class="card-meta">
                    <span class="creator">{{ item.creatorName }}</span>
                    <div class="stats">
                      <span><el-icon><View /></el-icon> {{ item.viewCount || 0 }}</span>
                      <span><el-icon><Star /></el-icon> {{ item.likeCount || 0 }}</span>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </el-tab-pane>
        
        <el-tab-pane
          label="猜你喜欢"
          name="personalized"
        >
          <div class="tab-content">
            <div
              v-if="personalizedLoading"
              class="loading"
            >
              <el-skeleton
                :rows="5"
                animated
              />
            </div>
            <div
              v-else-if="personalizedRecommendations.length === 0"
              class="empty"
            >
              <el-empty description="暂无个性化推荐" />
            </div>
            <div
              v-else
              class="book-grid"
            >
              <div
                v-for="item in personalizedRecommendations"
                :key="item.bookId"
                class="book-card"
                @click="viewBookDetail(item.bookId)"
              >
                <div class="book-cover">
                  <img
                    :src="item.coverImage || '/default-book.jpg'"
                    :alt="item.title || '推荐图书'"
                  >
                  <div class="recommendation-reason">
                    {{ item.reason || '基于您的阅读偏好推荐' }}
                  </div>
                </div>
                <div class="book-info">
                  <h4 class="book-title">
                    {{ item.title }}
                  </h4>
                  <p class="book-author">
                    {{ item.author }}
                  </p>
                  <div class="book-price">
                    <span class="price">¥{{ item.price || '0.00' }}</span>
                  </div>
                  <div class="recommendation-score">
                    推荐度: {{ (item.score * 100).toFixed(0) }}%
                  </div>
                  <el-button
                    type="primary"
                    size="small"
                  >
                    查看详情
                  </el-button>
                </div>
              </div>
            </div>
          </div>
        </el-tab-pane>
      </el-tabs>
    </div>

    <!-- 分页组件（仅"全部"页签显示） -->
    <div
      v-if="activeTab === 'all'"
      class="pagination-container"
    >
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :page-sizes="[12, 24, 48]"
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Search, View, Star } from '@element-plus/icons-vue'
import { 
  getRecommendationLists, 
  getPersonalizedRecommendations
} from '@/api/recommendation'
import { getBookRecommendations } from '@/api/userBehavior'
import { useUserStore } from '@/store/user'

const router = useRouter()
const userStore = useUserStore()

// 响应式数据
const activeTab = ref('all')
const loading = ref(false)
const personalizedLoading = ref(false)
const hotLoading = ref(false)

// 全部推荐相关数据
const allRecommendations = ref([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(12)
const searchKeyword = ref('')

// 个性化推荐相关数据
const personalizedRecommendations = ref([])


// 加载全部推荐书单
const loadAllRecommendations = async () => {
  loading.value = true
  try {
    // 推荐列表必须传status=1来获取上架的书单
    const response = await getRecommendationLists(
      currentPage.value, 
      pageSize.value, 
      searchKeyword.value || undefined, 
      null, 
      1, // 推荐列表必须传status=1
      false // 普通用户模式
    )
    
    console.log('全部推荐API响应:', response)
    
    if (response.code === 200) {
      allRecommendations.value = response.data.records || []
      total.value = response.data.total || 0
    } else {
      ElMessage.error(response.message || '加载推荐列表失败')
    }
  } catch (error) {
    console.error('加载推荐列表失败:', error)
    ElMessage.error('加载推荐列表失败')
  } finally {
    loading.value = false
  }
}

// 加载个性化推荐
const loadPersonalizedRecommendations = async () => {
  personalizedLoading.value = true
  try {
    // 使用当前用户ID
    const userId = userStore.userInfo?.id || 1
    console.log('加载个性化图书推荐，用户ID:', userId)
    
    const response = await getBookRecommendations(userId)
    
    console.log('个性化图书推荐API响应:', response)
    
    if (response.code === 200) {
      personalizedRecommendations.value = response.data || []
    } else {
      ElMessage.error(response.message || '加载个性化推荐失败')
    }
  } catch (error) {
    console.error('加载个性化推荐失败:', error)
    ElMessage.error('加载个性化推荐失败')
  } finally {
    personalizedLoading.value = false
  }
}


// 页签点击处理（使用tab-click事件）
const handleTabClick = (tab) => {
  console.log('点击页签:', tab.props.name)
  
  // 根据不同页签加载相应数据
  switch (tab.props.name) {
    case 'all':
      if (allRecommendations.value.length === 0) {
        loadAllRecommendations()
      }
      break
    case 'personalized':
      if (personalizedRecommendations.value.length === 0) {
        loadPersonalizedRecommendations()
      }
      break
  }
}

// 搜索处理
const handleSearch = () => {
  currentPage.value = 1
  if (activeTab.value === 'all') {
    loadAllRecommendations()
  }
}

// 分页处理
const handleSizeChange = (size) => {
  pageSize.value = size
  currentPage.value = 1
  loadAllRecommendations()
}

const handleCurrentChange = (page) => {
  currentPage.value = page
  loadAllRecommendations()
}

// 查看详情
const viewDetail = (id) => {
  router.push(`/recommendation/${id}`)
}

// 查看图书详情
const viewBookDetail = (bookId) => {
  router.push(`/books/${bookId}`)
}

// 监听activeTab变化，确保切换时加载数据
watch(activeTab, (newTab) => {
  console.log('activeTab变化:', newTab)
  
  // 根据不同页签加载相应数据
  switch (newTab) {
    case 'all':
      if (allRecommendations.value.length === 0) {
        loadAllRecommendations()
      }
      break
    case 'personalized':
      if (personalizedRecommendations.value.length === 0) {
        loadPersonalizedRecommendations()
      }
      break
  }
})

// 初始化
onMounted(() => {
  // 默认加载全部推荐
  loadAllRecommendations()
  
  // 也可以预加载其他页签数据（可选）
  // setTimeout(() => {
  //   loadPersonalizedRecommendations()
  //   loadHotRecommendations()
  // }, 500)
})
</script>

<style scoped>
.recommendation-list {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30px;
}

.page-header h1 {
  color: #333;
  font-size: 28px;
  margin: 0;
}

.header-actions {
  display: flex;
  gap: 15px;
  align-items: center;
}

.tabs-container {
  margin-bottom: 20px;
}

.tab-content {
  min-height: 400px;
  margin-top: 20px;
}

.loading {
  padding: 20px;
}

.empty {
  padding: 60px 20px;
  text-align: center;
}

.recommendation-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 20px;
  margin-bottom: 30px;
}

.recommendation-card {
  background: white;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  transition: all 0.3s ease;
  cursor: pointer;
}

.recommendation-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.15);
}

.card-cover {
  position: relative;
  height: 200px;
  overflow: hidden;
}

.card-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s ease;
}

.recommendation-card:hover .card-cover img {
  transform: scale(1.05);
}

.card-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.3);
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity 0.3s ease;
}

.recommendation-card:hover .card-overlay {
  opacity: 1;
}

.card-content {
  padding: 16px;
}

.card-title {
  font-size: 18px;
  font-weight: 600;
  color: #333;
  margin: 0 0 8px 0;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.card-description {
  color: #666;
  font-size: 14px;
  line-height: 1.5;
  margin: 0 0 12px 0;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.card-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 12px;
  color: #999;
}

.creator {
  font-weight: 500;
}

.stats {
  display: flex;
  gap: 12px;
  align-items: center;
}

.stats span {
  display: flex;
  align-items: center;
  gap: 4px;
}

.pagination-container {
  display: flex;
  justify-content: center;
  margin-top: 30px;
}

@media (max-width: 768px) {
  .recommendation-list {
    padding: 15px;
  }
  
  .page-header {
    flex-direction: column;
    gap: 15px;
    align-items: stretch;
  }
  
  .header-actions {
    justify-content: center;
  }
  
  .header-actions .el-input {
    width: 100% !important;
  }
  
  .recommendation-grid {
    grid-template-columns: repeat(auto-fill, minmax(250px, 1fr));
    gap: 15px;
  }
}

/* 页签样式调整 */
:deep(.el-tabs__header) {
  margin-bottom: 0;
}

:deep(.el-tabs__nav-wrap::after) {
  height: 1px;
}

:deep(.el-tabs__item) {
  font-size: 16px;
  padding: 0 20px;
}

/* 图书网格样式 */
.book-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 20px;
  margin-bottom: 30px;
}

.book-card {
  background: white;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  transition: transform 0.3s ease, box-shadow 0.3s ease;
  cursor: pointer;
}

.book-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.15);
}

.book-cover {
  position: relative;
  height: 150px;
  overflow: hidden;
}

.book-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.recommendation-reason {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  background: rgba(0, 0, 0, 0.7);
  color: white;
  padding: 8px 12px;
  font-size: 12px;
  line-height: 1.4;
}

.book-info {
  padding: 12px;
  text-align: center;
}

.book-title {
  font-size: 16px;
  font-weight: 600;
  color: #333;
  margin: 0 0 8px 0;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  min-height: 44px;
}

.book-author {
  font-size: 14px;
  color: #666;
  margin: 0 0 8px 0;
  line-height: 1.3;
  display: -webkit-box;
  -webkit-line-clamp: 1;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.book-price {
  margin-bottom: 8px;
}

.price {
  font-size: 16px;
  color: #f56c6c;
  font-weight: 600;
}

.recommendation-score {
  font-size: 12px;
  color: #409eff;
  font-weight: 500;
  margin-bottom: 8px;
}
</style>