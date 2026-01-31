<template>
  <div
    class="book-list-container"
    :class="{ 'is-recommendation': viewMode === 'recommendation' }"
  >
    <div class="page-container">
      <div class="page-header">
        <div class="page-header-left">
          <h1>图书</h1>
          <div class="page-header-subtitle">
            {{ viewMode === 'recommendation' ? '为你精选推荐' : '筛选/搜索/排序查看全部图书' }}
          </div>
        </div>
        <div class="header-switch-slot">
          <div class="floating-mode-switch floating-mode-switch--header">
            <el-button
              class="floating-mode-btn floating-mode-btn--guess"
              :class="viewMode === 'list' ? 'is-top' : 'is-bottom'"
              @click="setViewMode('recommendation')"
            >
              猜你喜欢
            </el-button>
            <el-button
              class="floating-mode-btn floating-mode-btn--more"
              :class="viewMode === 'recommendation' ? 'is-top' : 'is-bottom'"
              @click="setViewMode('list')"
            >
              更多图书
            </el-button>
          </div>
        </div>
      </div>

      <div
        v-if="viewMode === 'recommendation'"
        class="recommendation-art"
      >
        <div class="poster-header">
          <div class="poster-header-top">
            <div class="poster-header-text">
              <div class="poster-title">
                为你推荐的好书
              </div>
              <div class="poster-subtitle">
                {{ recommendationSubtitle }}
              </div>
            </div>
            <el-button
              type="success"
              class="poster-refresh-btn"
              :loading="recommendationLoading"
              @click="refreshRecommendations"
            >
              <el-icon><Refresh /></el-icon>
              换一批
            </el-button>
          </div>
          <div class="poster-tags">
            <el-tag
              v-for="tag in recommendationTags"
              :key="tag"
              effect="dark"
              type="info"
              class="poster-tag"
            >
              {{ tag }}
            </el-tag>
          </div>
        </div>

        <div class="poster-list">
          <div
            v-for="(book, index) in recommendedBooks"
            :key="book.id"
            class="poster-item"
          >
            <div class="poster-main">
              <div class="poster-text">
                <div class="poster-number">
                  {{ index + 1 }}、{{ book.title }}
                </div>
                <div class="poster-meta">
                  <span class="poster-author">作者：{{ book.author }}</span>
                  <span class="poster-age">{{ book.ageRange || '' }}</span>
                  <span class="poster-category">{{ book.categoryName || '' }}</span>
                </div>
                <div class="poster-content">
                  {{ book.description || book.reason || '暂无简介，点击查看看看更多内容～' }}
                </div>
                <div class="poster-actions">
                  <el-button
                    type="primary"
                    @click="goToBookDetail(book.id)"
                  >
                    点击查看
                  </el-button>
                </div>
              </div>

              <div class="poster-cover">
                <img
                  :src="book.coverImage || '/default-book.jpg'"
                  :alt="book.title"
                >
              </div>
            </div>
          </div>
        </div>
      </div>

      <div
        v-else
        class="filter-section"
      >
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
          @change="searchBooks"
        >
          <el-option
            v-if="userStore.isLoggedIn"
            label="为你推荐"
            value="recommendation"
          />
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
        v-if="viewMode === 'list'"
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
            <el-tooltip
              placement="top"
              effect="dark"
            >
              <template #content>
                <div class="reco-tooltip">
                  <div class="reco-tooltip-title">
                    推荐值构成
                  </div>
                  <div
                    v-if="getRecoTopContributions(book).length"
                    class="reco-tooltip-list"
                  >
                    <div
                      v-for="item in getRecoTopContributions(book)"
                      :key="item.signal"
                      class="reco-tooltip-item"
                    >
                      <span class="reco-tooltip-label">{{ formatRecoSignal(item.signal) }}</span>
                      <span class="reco-tooltip-value">{{ formatRecoContribution(item.contribution) }}</span>
                    </div>
                  </div>
                  <div
                    v-else
                    class="reco-tooltip-empty"
                  >
                    暂无明细
                  </div>
                </div>
              </template>
              <div class="book-rating">
                推荐值 {{ formatRecoScore(book.recommendationScore) }}
              </div>
            </el-tooltip>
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
        v-if="viewMode === 'list' && total > 0"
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
        v-if="viewMode === 'list' && !loading && books.length === 0"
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
import { Search, Refresh } from '@element-plus/icons-vue'
import { getBookList, getBookDetail } from '@/api/book'
import { getBookRecommendations, recordBehavior } from '@/api/userBehavior'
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
const viewMode = ref('recommendation')

const recommendationSubtitle = ref('基于你最近的搜索、浏览、收藏、评论与下单行为')
const recommendationTags = ref([])
const recommendationLoading = ref(false)
const allRecommendedBooks = ref([])
const recommendedBooks = ref([
  {
    id: 4,
    title: '神奇校车',
    author: '乔安娜·柯尔',
    ageRange: '6-8岁',
    categoryName: '科普百科',
    coverImage: 'https://img2.baidu.com/it/u=1918048323,3284083841&fm=253&fmt=auto&app=138&f=JPEG?w=500&h=717',
    description: '卷毛老师带着学生们乘坐神奇校车，进行各种奇妙的科学探险，让孩子们在轻松愉快的阅读中学习科学知识。'
  },
  {
    id: 8,
    title: '昆虫记',
    author: '让-亨利·法布尔',
    ageRange: '9-12岁',
    categoryName: '科普百科',
    coverImage: '/images/kunchongji.jpg',
    description: '法国昆虫学家法布尔对昆虫世界的详细观察记录，生动有趣，是科普经典。'
  },
  {
    id: 3,
    title: '窗边的小豆豆',
    author: '黑柳彻子',
    ageRange: '6-8岁',
    categoryName: '教育学习',
    coverImage: 'https://img2.baidu.com/it/u=614372611,2111334735&fm=253&fmt=auto&app=138&f=JPEG?w=500&h=708',
    description: '作者黑柳彻子上小学时的一段真实经历，讲述了小豆豆在巴学园的快乐学习生活。'
  },
  {
    id: 5,
    title: '猜猜我有多爱你',
    author: '山姆·麦克布雷尼',
    ageRange: '3-5岁',
    categoryName: '绘本漫画',
    coverImage: 'https://img0.baidu.com/it/u=2420282054,3627933386&fm=253&fmt=auto&app=138&f=JPEG?w=500&h=606',
    description: '大兔子和小兔子关于爱的对话，温馨感人，是亲子共读的经典绘本。'
  }
])

const pickRandomUnique = (list, count) => {
  const arr = Array.isArray(list) ? [...list] : []
  const result = []
  const safeCount = Math.max(0, Math.min(count || 0, arr.length))
  for (let i = 0; i < safeCount; i++) {
    const idx = Math.floor(Math.random() * arr.length)
    result.push(arr[idx])
    arr.splice(idx, 1)
  }
  return result
}

const applyRecommendationSample = () => {
  const sorted = Array.isArray(allRecommendedBooks.value) ? allRecommendedBooks.value : []
  if (sorted.length === 0) return
  const pickCount = Math.min(4, sorted.length)
  const topHalfSize = Math.max(1, Math.ceil(sorted.length / 2))
  const candidateSize = Math.min(sorted.length, Math.max(topHalfSize, pickCount))
  const candidates = sorted.slice(0, candidateSize)
  const picked = pickRandomUnique(candidates, pickCount)
  recommendedBooks.value = picked

  recommendationTags.value = picked
    .map((item) => item.reason)
    .filter((v) => typeof v === 'string' && v.trim().length > 0)
    .slice(0, 4)
}

const enrichRecommendedDescriptions = async (rows) => {
  const targets = (Array.isArray(rows) ? rows : [])
    .filter(item => item && item.id != null && !item.description)
    .slice(0, 8)

  if (targets.length === 0) return

  const detailPairs = await Promise.all(
    targets.map(async (item) => {
      try {
        const resp = await getBookDetail(item.id)
        if (resp?.code === 200 && resp.data) {
          return [String(item.id), resp.data]
        }
      } catch (error) {
        console.error('加载图书详情失败:', error)
      }
      return [String(item.id), null]
    })
  )

  const detailMap = new Map(detailPairs.filter((pair) => pair && pair[1]))
  if (detailMap.size === 0) return

  recommendedBooks.value = recommendedBooks.value.map((book) => {
    const detail = book?.id != null ? detailMap.get(String(book.id)) : null
    if (!detail) return book
    return {
      ...book,
      title: detail.title ?? book.title,
      author: detail.author ?? book.author,
      ageRange: detail.ageRange ?? book.ageRange,
      categoryName: detail.categoryName ?? book.categoryName,
      coverImage: detail.coverImage ?? book.coverImage,
      description: detail.description ?? book.description,
      price: detail.price ?? book.price
    }
  })
}

const loadRecommendedBooks = async () => {
  recommendationLoading.value = true
  try {
    const userId = userStore.userInfo?.id || 1
    const response = await getBookRecommendations(userId)
    if (response.code !== 200) return

    const items = Array.isArray(response.data) ? response.data : []
    if (items.length === 0) return

    const mapped = items.map((item) => ({
      id: item.bookId ?? item.id,
      title: item.title,
      author: item.author,
      ageRange: item.ageRange,
      categoryName: item.categoryName,
      coverImage: item.coverImage,
      description: item.description,
      reason: item.reason,
      score: item.score
    })).filter((item) => item.id != null)

    mapped.sort((a, b) => Number(b?.score ?? 0) - Number(a?.score ?? 0))
    allRecommendedBooks.value = mapped
    applyRecommendationSample()

    await enrichRecommendedDescriptions(recommendedBooks.value)
  } catch (error) {
    console.error('加载推荐图书失败:', error)
  } finally {
    recommendationLoading.value = false
  }
}

const refreshRecommendations = async () => {
  if (Array.isArray(allRecommendedBooks.value) && allRecommendedBooks.value.length > 0) {
    applyRecommendationSample()
    await enrichRecommendedDescriptions(recommendedBooks.value)
    return
  }
  await loadRecommendedBooks()
}

const setViewMode = (mode) => {
  if (mode !== 'recommendation' && mode !== 'list') return
  if (viewMode.value === mode) return
  viewMode.value = mode
  handleViewModeChange(mode)
}

const switchToList = (preset = {}) => {
  viewMode.value = 'list'
  if (preset.keyword !== undefined) searchKeyword.value = preset.keyword
  if (preset.categoryId !== undefined) selectedCategory.value = preset.categoryId
  if (preset.ageRange !== undefined) selectedAgeRange.value = preset.ageRange
  currentPage.value = 1
  loadBooks()
}

const handleViewModeChange = (mode) => {
  if (mode === 'list') {
    if (books.value.length === 0) {
      switchToList()
    }
    return
  }

  if (mode === 'recommendation') {
    if (recommendedBooks.value.length === 0) {
      loadRecommendedBooks()
    }
  }
}

const loadBooks = async () => {
  loading.value = true
  
  try {
    const userId = userStore.userInfo?.id
    const params = {
      current: currentPage.value,
      size: pageSize.value,
      keyword: searchKeyword.value || undefined,
      categoryId: selectedCategory.value || undefined,
      ageRange: selectedAgeRange.value || undefined,
      sortBy: sortBy.value,
      status: 1,
      userId: userStore.isLoggedIn ? userId : undefined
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

const handleSizeChange = (size) => {
  pageSize.value = size
  currentPage.value = 1
  loadBooks()
}

const handleCurrentChange = (page) => {
  currentPage.value = page
  loadBooks()
}

const getMockRecommendationScore = (book) => {
  const idNumber = Number(book?.id)
  const seed = Number.isFinite(idNumber) ? idNumber : String(book?.title || '').length
  const raw = (seed * 37 + 13) % 20
  return 0.75 + raw / 100
}

const recoSignalLabels = {
  SEARCH: '搜索',
  VIEW: '点击',
  COLLECT: '收藏',
  PURCHASE: '订单',
  COMMENT: '评论',
  RECOMMENDER: '推荐者推荐',
  AGE: '年龄匹配'
}

const formatRecoSignal = (signal) => {
  return recoSignalLabels[signal] || signal || '未知'
}

const formatRecoScore = (score) => {
  const num = Number(score)
  if (!Number.isFinite(num)) return '--'
  return num.toFixed(2)
}

const formatRecoContribution = (value) => {
  const num = Number(value)
  if (!Number.isFinite(num)) return '--'
  return `${Math.round(num * 100)}%`
}

const getRecoTopContributions = (book) => {
  const items = Array.isArray(book?.recommendationContributions) ? book.recommendationContributions : []
  return items
    .filter((item) => item && Number(item.weight) > 0 && Number(item.contribution) > 0)
    .slice(0, 4)
}

const goToBookDetail = async (bookId) => {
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
  if (viewMode.value === 'recommendation') {
    loadRecommendedBooks()
  }
  if (viewMode.value === 'list') {
    loadBooks()
  }
})
</script>

<style scoped>
.book-list-container {
  min-height: 100vh;
  background: #f5f5f5;
  padding: 20px 0;
}

.book-list-container.is-recommendation {
  background:
    radial-gradient(800px 420px at 15% 10%, rgba(255, 207, 223, 0.85) 0%, rgba(255, 207, 223, 0) 55%),
    radial-gradient(900px 520px at 85% 0%, rgba(199, 233, 255, 0.9) 0%, rgba(199, 233, 255, 0) 58%),
    radial-gradient(900px 520px at 60% 105%, rgba(216, 255, 214, 0.88) 0%, rgba(216, 255, 214, 0) 60%),
    radial-gradient(1100px 800px at 40% 50%, rgba(255, 255, 255, 0.78) 0%, rgba(255, 255, 255, 0.35) 55%, rgba(245, 245, 245, 1) 100%);
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30px;
  gap: 16px;
}

.header-switch-slot {
  flex: 0 0 auto;
  display: flex;
  align-items: center;
  justify-content: flex-end;
}

.floating-mode-switch--header {
  position: relative;
  right: auto;
  bottom: auto;
  width: 132px;
  height: 92px;
  z-index: auto;
  pointer-events: none;
}

.floating-mode-switch--header .floating-mode-btn {
  pointer-events: auto;
}

.page-header-left {
  display: flex;
  flex-direction: column;
  gap: 6px;
  min-width: 240px;
}

.floating-mode-switch {
  position: relative;
  right: auto;
  bottom: auto;
  width: 132px;
  height: 92px;
  z-index: 1100;
  pointer-events: none;
}

.floating-mode-btn {
  position: absolute;
  right: 0;
  width: 132px;
  height: 48px;
  border-radius: 999px;
  border: none;
  font-weight: 900;
  letter-spacing: 0.6px;
  box-shadow: 0 18px 34px rgba(15, 23, 42, 0.16);
  pointer-events: auto;
  transition: transform 220ms cubic-bezier(0.2, 0.9, 0.2, 1), filter 220ms, opacity 220ms;
  overflow: hidden;
}

.floating-mode-btn.is-top {
  transform: translate(6px, -8px);
  z-index: 2;
}

.floating-mode-btn.is-bottom {
  transform: translate(-6px, 8px) scale(0.985);
  z-index: 1;
  opacity: 0.92;
  filter: saturate(0.92);
}

.floating-mode-btn:hover {
  transform: translate(7px, -9px) scale(1.02);
}

.floating-mode-btn.is-bottom:hover {
  transform: translate(-7px, 7px) scale(1);
}

.floating-mode-btn--guess {
  color: rgba(30, 41, 59, 0.92);
  background: linear-gradient(135deg, rgba(255, 204, 236, 0.98), rgba(255, 237, 204, 0.98));
}

.floating-mode-btn--more {
  color: rgba(255, 255, 255, 0.95);
  background: linear-gradient(135deg, rgba(99, 102, 241, 0.98), rgba(56, 189, 248, 0.98));
}

.floating-mode-btn::after {
  content: '';
  position: absolute;
  inset: -40px;
  border-radius: 999px;
  background: radial-gradient(circle, rgba(255, 255, 255, 0.55) 0%, rgba(255, 255, 255, 0.18) 30%, rgba(255, 255, 255, 0) 62%);
  transform: scale(0);
  opacity: 0;
  pointer-events: none;
}

.floating-mode-btn::before {
  content: '';
  position: absolute;
  top: -40%;
  left: -60%;
  width: 55%;
  height: 180%;
  background: linear-gradient(120deg, rgba(255, 255, 255, 0) 0%, rgba(255, 255, 255, 0.55) 45%, rgba(255, 255, 255, 0) 80%);
  transform: skewX(-20deg) translateX(0);
  opacity: 0;
  pointer-events: none;
  mix-blend-mode: overlay;
}

.floating-mode-btn.is-top::after {
  animation: floatingRipple 1.6s ease-out infinite;
}

 .floating-mode-btn.is-top::before {
  animation: floatingShine 2.4s ease-in-out infinite;
}

@keyframes floatingRipple {
  0% {
    transform: scale(0.05);
    opacity: 0;
  }
  25% {
    opacity: 0.55;
  }
  100% {
    transform: scale(1);
    opacity: 0;
  }
}

@keyframes floatingShine {
  0% {
    transform: skewX(-20deg) translateX(-140%);
    opacity: 0;
  }
  18% {
    opacity: 0.75;
  }
  42% {
    transform: skewX(-20deg) translateX(320%);
    opacity: 0;
  }
  100% {
    transform: skewX(-20deg) translateX(320%);
    opacity: 0;
  }
}

.page-header h1 {
  color: #333;
  font-size: 2rem;
}

.page-header-subtitle {
  color: rgba(51, 51, 51, 0.68);
  font-size: 13px;
  letter-spacing: 0.3px;
}

.mode-toggle {
  flex: 0 0 auto;
}

.mode-toggle :deep(.el-radio-button__inner) {
  padding: 10px 18px;
  font-weight: 700;
  letter-spacing: 0.4px;
  border: 1px solid rgba(148, 163, 184, 0.55);
  background: rgba(255, 255, 255, 0.82);
  transition: background-color 0.2s, border-color 0.2s, color 0.2s;
}

.mode-toggle :deep(.el-radio-button__original-radio:checked + .el-radio-button__inner) {
  background: linear-gradient(90deg, rgba(59, 130, 246, 0.95), rgba(37, 99, 235, 0.95));
  border-color: rgba(37, 99, 235, 0.9);
  color: #fff;
  box-shadow: 0 10px 22px rgba(37, 99, 235, 0.22);
}

.mode-toggle :deep(.el-radio-button__inner):hover {
  border-color: rgba(37, 99, 235, 0.8);
}

.recommendation-art {
  position: relative;
  margin: 0 -20px 20px;
  padding: 26px 20px 36px;
  border-radius: 0;
  box-shadow: none;
  background: transparent;
  overflow: hidden;
}

.recommendation-art::before {
  content: '';
  position: absolute;
  inset: -80px -60px;
  background:
    radial-gradient(28px 28px at 16% 22%, rgba(255, 255, 255, 0.55) 0%, rgba(255, 255, 255, 0) 65%),
    radial-gradient(34px 34px at 28% 14%, rgba(255, 255, 255, 0.45) 0%, rgba(255, 255, 255, 0) 65%),
    radial-gradient(26px 26px at 44% 18%, rgba(255, 255, 255, 0.5) 0%, rgba(255, 255, 255, 0) 65%),
    radial-gradient(30px 30px at 70% 16%, rgba(255, 255, 255, 0.46) 0%, rgba(255, 255, 255, 0) 65%),
    radial-gradient(24px 24px at 86% 24%, rgba(255, 255, 255, 0.5) 0%, rgba(255, 255, 255, 0) 65%),
    radial-gradient(1200px 680px at 12% 12%, rgba(255, 214, 229, 0.7) 0%, rgba(255, 214, 229, 0) 55%),
    radial-gradient(1200px 680px at 88% 0%, rgba(204, 238, 255, 0.72) 0%, rgba(204, 238, 255, 0) 58%),
    radial-gradient(1200px 680px at 60% 108%, rgba(214, 255, 213, 0.68) 0%, rgba(214, 255, 213, 0) 58%),
    linear-gradient(180deg, rgba(255, 255, 255, 0.55), rgba(255, 255, 255, 0.2));
  filter: blur(0.2px);
  pointer-events: none;
}

.poster-header {
  position: relative;
  display: flex;
  flex-direction: column;
  gap: 10px;
  padding: 10px 6px 18px;
  margin-bottom: 18px;
}

.poster-header-top {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 14px;
}

.poster-header-text {
  display: flex;
  flex-direction: column;
  gap: 8px;
  min-width: 0;
}

.poster-refresh-btn {
  border-radius: 999px;
  padding: 10px 18px;
  box-shadow: 0 14px 30px rgba(18, 18, 18, 0.12);
  border: none;
  background: linear-gradient(135deg, rgba(34, 197, 94, 0.98), rgba(16, 185, 129, 0.98));
  color: rgba(255, 255, 255, 0.96);
}

.poster-refresh-btn:hover {
  background: linear-gradient(135deg, rgba(22, 163, 74, 0.98), rgba(5, 150, 105, 0.98));
}

.poster-refresh-btn:active {
  transform: translateY(1px);
}

.poster-refresh-btn :deep(.el-icon) {
  margin-right: 6px;
}

.poster-header::after {
  content: '';
  position: absolute;
  left: 6px;
  right: 6px;
  bottom: 0;
  height: 10px;
  border-radius: 999px;
  background: linear-gradient(90deg, rgba(255, 184, 210, 0.75), rgba(194, 233, 255, 0.75), rgba(209, 255, 208, 0.75));
  opacity: 0.9;
}

.poster-title {
  font-size: 22px;
  font-weight: 900;
  letter-spacing: 1px;
  color: rgba(51, 51, 51, 0.92);
}

.poster-subtitle {
  font-size: 13px;
  color: rgba(51, 51, 51, 0.7);
}

.poster-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.poster-tag {
  border-radius: 999px;
  font-weight: 600;
}

.poster-list {
  display: flex;
  flex-direction: column;
  gap: 22px;
}

.poster-item {
  background: transparent;
  border-radius: 0;
  overflow: visible;
  border: none;
  box-shadow: none;
}

.poster-main {
  position: relative;
  display: grid;
  grid-template-columns: 1fr 240px;
  gap: 16px;
  align-items: stretch;
  padding: 18px 18px 20px;
  border-radius: 26px;
  background: rgba(255, 255, 255, 0.5);
  backdrop-filter: blur(10px);
  box-shadow: 0 16px 44px rgba(18, 18, 18, 0.08);
  overflow: visible;
}

.poster-main::before {
  content: '';
  position: absolute;
  inset: 10px;
  border-radius: 22px;
  background: radial-gradient(900px 300px at 10% 0%, rgba(255, 220, 233, 0.55) 0%, rgba(255, 220, 233, 0) 60%),
    radial-gradient(900px 300px at 80% 10%, rgba(205, 240, 255, 0.55) 0%, rgba(205, 240, 255, 0) 60%),
    radial-gradient(900px 300px at 50% 110%, rgba(214, 255, 213, 0.5) 0%, rgba(214, 255, 213, 0) 60%);
  opacity: 0.9;
  pointer-events: none;
}

.poster-text {
  display: flex;
  flex-direction: column;
  gap: 10px;
  min-width: 0;
  position: relative;
  z-index: 1;
}

.poster-number {
  font-size: 18px;
  font-weight: 900;
  color: rgba(36, 36, 36, 0.92);
  line-height: 1.2;
  word-break: break-word;
}

.poster-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  color: rgba(36, 36, 36, 0.68);
  font-size: 13px;
}

.poster-age,
.poster-category {
  padding: 2px 8px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.55);
  color: rgba(36, 36, 36, 0.72);
}

.poster-content {
  font-size: 14px;
  color: rgba(36, 36, 36, 0.78);
  background: rgba(255, 255, 255, 0.55);
  padding: 12px 14px;
  border-radius: 18px;
  line-height: 1.7;
  box-shadow: 0 10px 26px rgba(18, 18, 18, 0.06);
  min-height: 72px;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.poster-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  align-items: center;
  position: relative;
  z-index: 1;
}

.poster-actions :deep(.el-button) {
  border-radius: 999px;
  padding: 10px 18px;
  box-shadow: 0 10px 24px rgba(18, 18, 18, 0.12);
  border: none;
}

.poster-actions :deep(.el-button--primary) {
  background: linear-gradient(135deg, #ff7ab6, #6dc8ff);
}

.poster-actions :deep(.el-button--primary:hover) {
  background: linear-gradient(135deg, #ff66ad, #56bcff);
}

.poster-cover {
  position: relative;
  z-index: 2;
  width: 240px;
  height: 280px;
  justify-self: end;
  align-self: center;
  border-radius: 22px;
  overflow: hidden;
  background: rgba(255, 255, 255, 0.65);
  transform: translate(18px, -20px) rotate(2deg);
  box-shadow: 0 26px 56px rgba(18, 18, 18, 0.18);
}

.poster-cover::before {
  content: '';
  position: absolute;
  inset: -10px;
  border-radius: 28px;
  background: radial-gradient(120px 80px at 30% 20%, rgba(255, 255, 255, 0.85) 0%, rgba(255, 255, 255, 0) 70%);
  pointer-events: none;
}

.poster-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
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
  cursor: help;
}

.reco-tooltip {
  min-width: 160px;
}

.reco-tooltip-title {
  font-weight: 800;
  margin-bottom: 8px;
}

.reco-tooltip-list {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.reco-tooltip-item {
  display: flex;
  justify-content: space-between;
  gap: 12px;
}

.reco-tooltip-label {
  opacity: 0.9;
}

.reco-tooltip-value {
  font-weight: 800;
}

.reco-tooltip-empty {
  opacity: 0.75;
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

  .header-actions {
    justify-content: flex-start;
  }

  .poster-main {
    grid-template-columns: 1fr;
  }
  
  .poster-cover {
    height: 220px;
    width: 100%;
    transform: none;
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
