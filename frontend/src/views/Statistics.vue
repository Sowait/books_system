<template>
  <div class="statistics-page">
    <div class="page-container">
      <div class="page-header">
        <h1>{{ isRecommendationAnalytics ? '推荐分析' : '数据统计' }}</h1>
        <el-breadcrumb separator="/">
          <el-breadcrumb-item :to="{ path: '/' }">
            首页
          </el-breadcrumb-item>
          <el-breadcrumb-item>{{ isRecommendationAnalytics ? '推荐分析' : '数据统计' }}</el-breadcrumb-item>
        </el-breadcrumb>
      </div>

      <!-- 时间范围选择 -->
      <div class="time-filter">
        <el-form inline>
          <el-form-item label="时间范围">
            <el-date-picker
              v-model="dateRange"
              type="daterange"
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              format="YYYY-MM-DD"
              value-format="YYYY-MM-DD"
              @change="loadData"
            />
          </el-form-item>
          <el-form-item
            v-if="isRecommendationAnalytics"
            label="用户"
          >
            <el-select
              v-model="selectedUserId"
              filterable
              remote
              clearable
              placeholder="搜索用户"
              :remote-method="searchUsers"
              :loading="userOptionsLoading"
              style="width: 260px"
              @change="loadData"
              @visible-change="handleUserSelectVisibleChange"
            >
              <el-option
                v-for="user in userOptions"
                :key="user.id"
                :label="formatUserLabel(user)"
                :value="user.id"
              />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button
              type="primary"
              @click="loadData"
            >
              刷新数据
            </el-button>
          </el-form-item>
        </el-form>
      </div>

      <!-- 系统概览 -->
      <div
        v-if="!isRecommendationAnalytics"
        class="overview-section"
      >
        <h2>系统概览</h2>
        <el-row :gutter="20">
          <el-col :span="6">
            <el-card class="overview-card">
              <el-statistic
                title="用户总数"
                :value="overview.totalUsers"
              />
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card class="overview-card">
              <el-statistic
                title="图书总数"
                :value="overview.totalBooks"
              />
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card class="overview-card">
              <el-statistic
                title="订单总数"
                :value="overview.totalOrders"
              />
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card class="overview-card">
              <el-statistic
                title="评论总数"
                :value="overview.totalComments"
              />
            </el-card>
          </el-col>
        </el-row>
        
        <el-row
          :gutter="20"
          style="margin-top: 20px;"
        >
          <el-col :span="8">
            <el-card class="overview-card">
              <el-statistic
                title="今日新增用户"
                :value="overview.todayNewUsers"
              />
            </el-card>
          </el-col>
          <el-col :span="8">
            <el-card class="overview-card">
              <el-statistic
                title="今日订单数"
                :value="overview.todayOrders"
              />
            </el-card>
          </el-col>
          <el-col :span="8">
            <el-card class="overview-card">
              <el-statistic
                title="今日销售额"
                :value="overview.todaySales"
                precision="2"
                prefix="¥"
              />
            </el-card>
          </el-col>
        </el-row>
      </div>

      <!-- 图表区域 -->
      <div
        v-if="!isRecommendationAnalytics"
        class="charts-section"
      >
        <el-row :gutter="20">
          <!-- 销售趋势图 -->
          <el-col :span="12">
            <el-card class="chart-card">
              <template #header>
                <div class="card-header">
                  <span>销售趋势</span>
                </div>
              </template>
              <div
                ref="salesChartRef"
                class="chart-container"
              />
            </el-card>
          </el-col>
          
          <!-- 用户增长图 -->
          <el-col :span="12">
            <el-card class="chart-card">
              <template #header>
                <div class="card-header">
                  <span>用户增长</span>
                </div>
              </template>
              <div
                ref="userGrowthChartRef"
                class="chart-container"
              />
            </el-card>
          </el-col>
        </el-row>

        <el-row
          :gutter="20"
          style="margin-top: 20px;"
        >
          <!-- 图书分类分布 -->
          <el-col :span="12">
            <el-card class="chart-card">
              <template #header>
                <div class="card-header">
                  <span>图书分类分布</span>
                </div>
              </template>
              <div
                ref="categoryChartRef"
                class="chart-container"
              />
            </el-card>
          </el-col>
          
          <!-- 用户角色分布 -->
          <el-col :span="12">
            <el-card class="chart-card">
              <template #header>
                <div class="card-header">
                  <span>用户角色分布</span>
                </div>
              </template>
              <div
                ref="roleChartRef"
                class="chart-container"
              />
            </el-card>
          </el-col>
        </el-row>

        <el-row
          :gutter="20"
          style="margin-top: 20px;"
        >
          <!-- 阅读时间分布 -->
          <el-col :span="12">
            <el-card class="chart-card">
              <template #header>
                <div class="card-header">
                  <span>阅读时间分布</span>
                </div>
              </template>
              <div
                ref="readingTimeChartRef"
                class="chart-container"
              />
            </el-card>
          </el-col>
          
          <!-- 年龄分布 -->
          <el-col :span="12">
            <el-card class="chart-card">
              <template #header>
                <div class="card-header">
                  <span>用户年龄分布</span>
                </div>
              </template>
              <div
                ref="ageChartRef"
                class="chart-container"
              />
            </el-card>
          </el-col>
        </el-row>
      </div>

      <!-- 详细统计表格 -->
      <div
        v-if="!isRecommendationAnalytics"
        class="tables-section"
      >
        <el-tabs v-model="activeTableTab">
          <el-tab-pane
            label="热门图书"
            name="popular-books"
          >
            <el-table
              :data="popularBooks"
              style="width: 100%"
            >
              <el-table-column
                prop="title"
                label="图书标题"
              />
              <el-table-column
                prop="viewCount"
                label="浏览次数"
              />
              <el-table-column
                prop="likeCount"
                label="点赞次数"
              />
            </el-table>
          </el-tab-pane>
          
          <el-tab-pane
            label="活跃用户"
            name="active-users"
          >
            <el-table
              :data="activeUsers"
              style="width: 100%"
            >
              <el-table-column
                prop="username"
                label="用户名"
              />
              <el-table-column
                prop="activityScore"
                label="活跃度评分"
              />
            </el-table>
          </el-tab-pane>
          
          <el-tab-pane
            label="家长子女统计"
            name="parent-child"
          >
            <el-descriptions
              :column="2"
              border
            >
              <el-descriptions-item label="家长数量">
                {{ parentChildStats.parentCount }}
              </el-descriptions-item>
              <el-descriptions-item label="子账户数量">
                {{ parentChildStats.childCount }}
              </el-descriptions-item>
              <el-descriptions-item label="平均每个家长的子账户数">
                {{ parentChildStats.averageChildrenPerParent }}
              </el-descriptions-item>
            </el-descriptions>
          </el-tab-pane>
        </el-tabs>
      </div>

      <div
        v-else
        class="recommendation-analytics"
      >
        <div class="reco-hero">
          <div class="reco-hero-left">
            <div class="reco-hero-title">
              推荐分析看板
            </div>
            <div class="reco-hero-subtitle">
              覆盖搜索关键词、点击图书画像、分类/年龄段/作者分布，以及订单、收藏、评论转化
            </div>
            <div class="reco-hero-tags">
              <el-tag
                effect="dark"
                type="primary"
              >
                搜索
              </el-tag>
              <el-tag
                effect="dark"
                type="success"
              >
                点击
              </el-tag>
              <el-tag
                effect="dark"
                type="warning"
              >
                收藏
              </el-tag>
              <el-tag
                effect="dark"
                type="danger"
              >
                订单
              </el-tag>
              <el-tag effect="dark">
                评论
              </el-tag>
              <el-tag
                v-if="selectedUser"
                effect="plain"
                type="info"
              >
                {{ formatUserLabel(selectedUser) }}
              </el-tag>
            </div>
          </div>
          <div class="reco-hero-stats">
            <div class="reco-stat">
              <div class="reco-stat-label">
                搜索次数
              </div>
              <div class="reco-stat-value">
                {{ recoOverview.searches }}
              </div>
            </div>
            <div class="reco-stat">
              <div class="reco-stat-label">
                点击次数
              </div>
              <div class="reco-stat-value">
                {{ recoOverview.clicks }}
              </div>
            </div>
            <div class="reco-stat">
              <div class="reco-stat-label">
                订单数
              </div>
              <div class="reco-stat-value">
                {{ recoOverview.orders }}
              </div>
            </div>
            <div class="reco-stat">
              <div class="reco-stat-label">
                点击率
              </div>
              <div class="reco-stat-value">
                {{ recoOverview.ctr.toFixed(2) }}%
              </div>
            </div>
          </div>
        </div>

        <el-row
          :gutter="20"
          class="reco-row"
        >
          <el-col :span="12">
            <el-card class="reco-card">
              <template #header>
                <div class="reco-card-header">
                  <span>推荐逻辑权重</span>
                  <el-tag type="success">
                    实时
                  </el-tag>
                </div>
              </template>
              <div
                v-if="recoSignals.length"
                class="reco-weight-grid"
              >
                <div
                  v-for="item in recoSignals"
                  :key="item.signal"
                  class="reco-weight-item"
                >
                  <div class="reco-weight-title">
                    <div class="reco-weight-name">
                      {{ item.signal }}
                    </div>
                    <div class="reco-weight-value">
                      {{ item.weight }}
                    </div>
                  </div>
                  <el-progress
                    :percentage="item.percentage"
                    :stroke-width="10"
                    :show-text="false"
                  />
                  <div class="reco-weight-note">
                    {{ item.note }}
                  </div>
                </div>
              </div>
              <el-empty
                v-else
                description="暂无权重配置"
              />
            </el-card>
          </el-col>

          <el-col :span="12">
            <el-card class="reco-card">
              <template #header>
                <div class="reco-card-header">
                  <span>高频关键词</span>
                  <div class="reco-keyword-toggle">
                    <el-button
                      size="small"
                      :type="recoKeywordMode === 'POSITIVE' ? 'primary' : 'default'"
                      @click="setRecoKeywordMode('POSITIVE')"
                    >
                      正向
                    </el-button>
                    <el-button
                      size="small"
                      :type="recoKeywordMode === 'NEGATIVE' ? 'primary' : 'default'"
                      @click="setRecoKeywordMode('NEGATIVE')"
                    >
                      反向
                    </el-button>
                  </div>
                </div>
              </template>
              <div class="reco-keyword-cloud">
                <div
                  v-if="recoCloudWords.length"
                  class="reco-keyword-cloud-inner"
                >
                  <button
                    v-for="word in recoCloudWords"
                    :key="word.text"
                    class="reco-keyword"
                    :class="{ active: selectedKeyword === word.text }"
                    :style="{
                      left: word.left,
                      top: word.top,
                      fontSize: word.fontSize,
                      color: word.color,
                      opacity: word.opacity,
                      transform: word.transform
                    }"
                    @click="selectedKeyword = word.text"
                  >
                    {{ word.text }}
                  </button>
                </div>
                <div
                  v-else
                  class="reco-keyword-cloud-inner"
                >
                  <el-empty description="暂无关键词数据" />
                </div>
                <div class="reco-keyword-hint">
                  点击词语可高亮
                </div>
              </div>
            </el-card>
          </el-col>
        </el-row>

        <el-row
          :gutter="20"
          class="reco-row"
        >
          <el-col :span="8">
            <el-card class="reco-card reco-card-fixed">
              <template #header>
                <div class="reco-card-header">
                  <span>用户搜索关键词</span>
                  <el-tag
                    v-if="selectedKeyword"
                    type="primary"
                  >
                    {{ selectedKeyword }}
                  </el-tag>
                </div>
              </template>
              <el-table
                :data="recoSearchKeywords"
                height="330"
                class="reco-table"
                :row-class-name="keywordRowClassName"
                empty-text="暂无数据"
              >
                <el-table-column
                  prop="keyword"
                  label="关键词"
                />
                <el-table-column
                  prop="count"
                  label="次数"
                  width="90"
                />
                <el-table-column
                  prop="source"
                  label="来源"
                  width="110"
                />
              </el-table>
            </el-card>
          </el-col>

          <el-col :span="8">
            <el-card class="reco-card reco-card-fixed">
              <template #header>
                <div class="reco-card-header">
                  <span>点击图书画像</span>
                </div>
              </template>
              <div class="reco-mini-charts">
                <div class="reco-mini-chart">
                  <div class="reco-mini-title">
                    分类分布
                  </div>
                  <div
                    ref="recoCategoryChartRef"
                    class="reco-mini-container"
                  />
                </div>
                <div class="reco-mini-chart">
                  <div class="reco-mini-title">
                    年龄段分布
                  </div>
                  <div
                    ref="recoAgeChartRef"
                    class="reco-mini-container"
                  />
                </div>
              </div>
            </el-card>
          </el-col>

          <el-col :span="8">
            <el-card class="reco-card reco-card-fixed">
              <template #header>
                <div class="reco-card-header">
                  <span>作者热度</span>
                </div>
              </template>
              <div
                ref="recoAuthorChartRef"
                class="reco-author-container"
              />
            </el-card>
          </el-col>
        </el-row>

        <el-card class="reco-card reco-table-card">
          <template #header>
            <div class="reco-card-header">
              <span>行为明细</span>
            </div>
          </template>
          <el-tabs v-model="activeRecoTab">
            <el-tab-pane
              label="点击"
              name="clicks"
            >
              <el-table
                :data="recoClickedBooks"
                class="reco-table"
              >
                <el-table-column
                  prop="title"
                  label="图书"
                  min-width="180"
                />
                <el-table-column
                  prop="author"
                  label="作者"
                  width="120"
                />
                <el-table-column
                  prop="category"
                  label="分类"
                  width="110"
                />
                <el-table-column
                  prop="ageRange"
                  label="年龄段"
                  width="110"
                />
                <el-table-column
                  prop="clicks"
                  label="点击"
                  width="90"
                />
                <el-table-column
                  prop="favorites"
                  label="收藏"
                  width="90"
                />
                <el-table-column
                  prop="orders"
                  label="订单"
                  width="90"
                />
                <el-table-column
                  prop="comments"
                  label="评论"
                  width="90"
                />
              </el-table>
            </el-tab-pane>

            <el-tab-pane
              label="订单"
              name="orders"
            >
              <el-table
                :data="recoOrders"
                class="reco-table"
              >
                <el-table-column
                  prop="title"
                  label="图书"
                  min-width="180"
                />
                <el-table-column
                  prop="author"
                  label="作者"
                  width="120"
                />
                <el-table-column
                  prop="category"
                  label="分类"
                  width="110"
                />
                <el-table-column
                  prop="ageRange"
                  label="年龄段"
                  width="110"
                />
                <el-table-column
                  prop="orderCount"
                  label="订单数"
                  width="100"
                />
                <el-table-column
                  prop="amount"
                  label="成交额"
                  width="110"
                />
              </el-table>
            </el-tab-pane>

            <el-tab-pane
              label="收藏"
              name="favorites"
            >
              <el-table
                :data="recoFavorites"
                class="reco-table"
              >
                <el-table-column
                  prop="title"
                  label="图书"
                  min-width="180"
                />
                <el-table-column
                  prop="author"
                  label="作者"
                  width="120"
                />
                <el-table-column
                  prop="category"
                  label="分类"
                  width="110"
                />
                <el-table-column
                  prop="ageRange"
                  label="年龄段"
                  width="110"
                />
                <el-table-column
                  prop="favoriteCount"
                  label="收藏数"
                  width="100"
                />
                <el-table-column
                  prop="remark"
                  label="偏好标签"
                />
              </el-table>
            </el-tab-pane>

            <el-tab-pane
              label="评论"
              name="comments"
            >
              <el-table
                :data="recoComments"
                class="reco-table"
              >
                <el-table-column
                  prop="title"
                  label="图书"
                  min-width="180"
                />
                <el-table-column
                  prop="author"
                  label="作者"
                  width="120"
                />
                <el-table-column
                  prop="category"
                  label="分类"
                  width="110"
                />
                <el-table-column
                  prop="ageRange"
                  label="年龄段"
                  width="110"
                />
                <el-table-column
                  prop="commentCount"
                  label="评论数"
                  width="100"
                />
                <el-table-column
                  prop="topKeyword"
                  label="高频词"
                  width="110"
                />
              </el-table>
            </el-tab-pane>
          </el-tabs>
        </el-card>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onBeforeUnmount, nextTick, watch } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import {
  getSystemOverview,
  getSalesTrend,
  getUserGrowth,
  getCategoryStatistics,
  getUserStatistics,
  getReadingTimeDistribution,
  getAgeDistribution,
  getPopularBooks,
  getActiveUsers,
  getParentChildStatistics,
  getRecoWeights,
  getRecoOverview,
  getRecoTopKeywords,
  getRecoSentimentTop,
  getRecoBookStats,
} from '@/api/statistics'
import { getUserPage, getById } from '@/api/user'
import { useUserStore } from '@/store/user'

const route = useRoute()
const userStore = useUserStore()
const isRecommendationAnalytics = computed(() => route.meta.analytics === 'recommendation')

const dateRange = ref([])
const activeTableTab = ref('popular-books')
const activeRecoTab = ref('clicks')

const overview = reactive({
  totalUsers: 0,
  totalBooks: 0,
  totalOrders: 0,
  totalComments: 0,
  todayNewUsers: 0,
  todayOrders: 0,
  todaySales: 0
})

const popularBooks = ref([])
const activeUsers = ref([])
const parentChildStats = reactive({
  parentCount: 0,
  childCount: 0,
  averageChildrenPerParent: 0
})

// 图表引用
const salesChartRef = ref()
const userGrowthChartRef = ref()
const categoryChartRef = ref()
const roleChartRef = ref()
const readingTimeChartRef = ref()
const ageChartRef = ref()
const recoCategoryChartRef = ref()
const recoAgeChartRef = ref()
const recoAuthorChartRef = ref()

// 图表实例
let salesChart = null
let userGrowthChart = null
let categoryChart = null
let roleChart = null
let readingTimeChart = null
let ageChart = null
let recoCategoryChart = null
let recoAgeChart = null
let recoAuthorChart = null

// 加载统计数据
const loadStatistics = async () => {
  try {
    // 加载系统概览
    const overviewResponse = await getSystemOverview()
    if (overviewResponse.code === 200) {
      Object.assign(overview, overviewResponse.data)
    }

    // 加载销售趋势
    const salesResponse = await getSalesTrend(dateRange.value?.[0], dateRange.value?.[1])
    if (salesResponse.code === 200) {
      renderSalesChart(salesResponse.data.trend)
    }

    // 加载用户增长
    const userGrowthResponse = await getUserGrowth(dateRange.value?.[0], dateRange.value?.[1])
    if (userGrowthResponse.code === 200) {
      renderUserGrowthChart(userGrowthResponse.data.growth)
    }

    // 加载分类统计
    const categoryResponse = await getCategoryStatistics()
    if (categoryResponse.code === 200) {
      renderCategoryChart(categoryResponse.data.bookCountByCategory)
    }

    // 加载用户统计
    const userStatsResponse = await getUserStatistics(dateRange.value?.[0], dateRange.value?.[1])
    if (userStatsResponse.code === 200) {
      renderRoleChart(userStatsResponse.data.roleStats)
    }

    // 加载阅读时间分布
    const readingTimeResponse = await getReadingTimeDistribution(dateRange.value?.[0], dateRange.value?.[1])
    if (readingTimeResponse.code === 200) {
      renderReadingTimeChart(readingTimeResponse.data.distribution)
    }

    // 加载年龄分布
    const ageResponse = await getAgeDistribution()
    if (ageResponse.code === 200) {
      renderAgeChart(ageResponse.data.distribution)
    }

    // 加载热门图书
    const popularBooksResponse = await getPopularBooks(7, 10)
    if (popularBooksResponse.code === 200) {
      popularBooks.value = popularBooksResponse.data.books
    }

    // 加载活跃用户
    const activeUsersResponse = await getActiveUsers(7, 10)
    if (activeUsersResponse.code === 200) {
      activeUsers.value = activeUsersResponse.data.users
    }

    // 加载家长子女统计
    const parentChildResponse = await getParentChildStatistics()
    if (parentChildResponse.code === 200) {
      Object.assign(parentChildStats, parentChildResponse.data)
    }

  } catch (error) {
    console.error('加载统计数据失败:', error)
    ElMessage.error('加载统计数据失败')
  }
}

const recoKeywordMode = ref('POSITIVE')
const selectedKeyword = ref('')
const selectedUserId = ref(null)
const selectedUser = ref(null)
const userOptions = ref([])
const userOptionsLoading = ref(false)

const recoOverview = reactive({
  searches: 0,
  clicks: 0,
  favorites: 0,
  orders: 0,
  comments: 0,
  ctr: 0
})

const recoSignals = ref([])
const recoSearchKeywords = ref([])
const recoClickedBooks = ref([])
const recoOrders = ref([])
const recoFavorites = ref([])
const recoComments = ref([])
const recoKeywordBuckets = reactive({
  POSITIVE: [],
  NEGATIVE: []
})

const recoSignalMeta = {
  SEARCH: { label: '搜索', note: '意图明确，适合冷启动与召回' },
  VIEW: { label: '点击', note: '兴趣信号，覆盖面大但噪声偏高' },
  COLLECT: { label: '收藏', note: '长期偏好，稳定性强' },
  PURCHASE: { label: '订单', note: '最强转化信号，影响最终排序' },
  COMMENT: { label: '评论', note: '口碑反馈，辅助质量判断' },
  RECOMMENDER: { label: '推荐者推荐', note: '人工推荐信号，提升可信度与主题聚合' },
  AGE: { label: '年龄匹配', note: '用户年龄段与图书适龄范围匹配' }
}

const formatWeight = (raw) => {
  const num = Number(raw ?? 0)
  if (!Number.isFinite(num)) return 0
  if (num > 1.5) return num / 100
  return num
}

const formatKeywordTypeLabel = (type) => {
  if (type === 'SEARCH') return '搜索'
  if (type === 'AUTHOR') return '作者'
  if (type === 'BOOK_TAG') return '标签'
  if (type === 'TITLE') return '书名'
  if (type === 'COMMENT') return '评论'
  if (type === 'VIEW') return '点击'
  if (type === 'COLLECT') return '收藏'
  if (type === 'PURCHASE') return '订单'
  return type || '其他'
}

const formatUserLabel = (user) => {
  if (!user) return ''
  const username = user.username || `用户${user.id}`
  const ageRange = user.ageRange ? ` / ${user.ageRange}` : ''
  return `${username}（${user.id}）${ageRange}`
}

const handleUserSelectVisibleChange = (visible) => {
  if (!visible) return
  if (userOptions.value.length > 0) return
  searchUsers('')
}

let userSearchSeq = 0
const searchUsers = async (keyword) => {
  const seq = ++userSearchSeq
  userOptionsLoading.value = true
  try {
    const response = await getUserPage({ current: 1, size: 20, keyword: keyword || undefined })
    if (seq !== userSearchSeq) return
    if (response.code === 200) {
      userOptions.value = response.data?.records || []
      return
    }
    userOptions.value = []
  } catch (error) {
    if (seq !== userSearchSeq) return
    userOptions.value = []
  } finally {
    if (seq === userSearchSeq) {
      userOptionsLoading.value = false
    }
  }
}

const setRecoKeywordMode = (mode) => {
  recoKeywordMode.value = mode
  selectedKeyword.value = ''
}

const recoCloudWords = computed(() => buildKeywordCloud(
  recoKeywordBuckets[recoKeywordMode.value] || []
))

const mergeKeywordCounts = (items) => {
  const map = new Map()
  for (const item of items || []) {
    const text = item?.text || ''
    const value = Number(item?.value || 0)
    if (!text) continue
    if (!Number.isFinite(value) || value <= 0) continue
    map.set(text, (map.get(text) || 0) + value)
  }
  const merged = Array.from(map.entries()).map(([text, value]) => ({ text, value }))
  merged.sort((a, b) => (b.value || 0) - (a.value || 0))
  return merged
}

const keywordRowClassName = ({ row }) => {
  if (!selectedKeyword.value) return ''
  return row.keyword === selectedKeyword.value ? 'reco-row-active' : ''
}

const loadUserRecommendationAnalytics = async (userId) => {
  selectedUser.value = null

  if (userId) {
    try {
      const userResponse = await getById(userId)
      if (userResponse.code === 200) {
        selectedUser.value = userResponse.data
      }
    } catch (error) {
      selectedUser.value = null
    }
  }

  recoOverview.searches = 0
  recoOverview.clicks = 0
  recoOverview.favorites = 0
  recoOverview.orders = 0
  recoOverview.comments = 0
  recoOverview.ctr = 0

  recoSignals.value = []
  recoSearchKeywords.value = []
  recoKeywordBuckets.POSITIVE = []
  recoKeywordBuckets.NEGATIVE = []
  selectedKeyword.value = ''

  const startDate = dateRange.value?.[0]
  const endDate = dateRange.value?.[1]

  try {
    const [overviewResp, weightsResp, keywordsResp, sentimentResp] = await Promise.all([
      getRecoOverview(userId || undefined, startDate, endDate),
      getRecoWeights(),
      getRecoTopKeywords(userId || undefined, startDate, endDate, 20),
      getRecoSentimentTop(userId || undefined, startDate, endDate, 20),
    ])

    if (overviewResp?.code === 200 && overviewResp.data) {
      recoOverview.searches = Number(overviewResp.data.searches || 0)
      recoOverview.clicks = Number(overviewResp.data.clicks || 0)
      recoOverview.favorites = Number(overviewResp.data.favorites || 0)
      recoOverview.orders = Number(overviewResp.data.orders || 0)
      recoOverview.comments = Number(overviewResp.data.comments || 0)
      recoOverview.ctr = Number(overviewResp.data.ctr || 0)
    }

    if (weightsResp?.code === 200) {
      const rows = Array.isArray(weightsResp.data) ? weightsResp.data : []
      recoSignals.value = rows
        .filter(row => row && row.enabled !== 0)
        .map((row) => {
          const meta = recoSignalMeta[row.signal] || { label: row.signal || '未知', note: '' }
          const weight = formatWeight(row.weight)
          const percentage = Math.max(0, Math.min(100, Math.round(weight * 100)))
          return {
            signal: meta.label,
            weight: Number.isFinite(weight) ? Number(weight.toFixed(2)) : 0,
            percentage,
            note: meta.note
          }
        })
    }

    if (keywordsResp?.code === 200) {
      const list = Array.isArray(keywordsResp.data) ? keywordsResp.data : []
      const searchList = list.filter(item => item?.keywordType === 'SEARCH')
      recoSearchKeywords.value = searchList.slice(0, 12).map(item => ({
        keyword: item?.keyword || '',
        count: Number(item?.cnt || 0),
        source: formatKeywordTypeLabel(item?.keywordType)
      }))
      const positiveTypes = new Set(['SEARCH', 'AUTHOR', 'BOOK_TAG', 'TITLE'])
      const positiveCandidates = []
      for (const item of list) {
        const type = item?.keywordType
        if (!positiveTypes.has(type)) continue
        const text = item?.keyword || ''
        if (!text) continue
        positiveCandidates.push({ text, value: Number(item?.cnt || 0) })
      }

      const sentimentPositive = []
      const sentimentNegative = []
      if (sentimentResp?.code === 200) {
        const positiveList = Array.isArray(sentimentResp.data?.positive) ? sentimentResp.data.positive : []
        const negativeList = Array.isArray(sentimentResp.data?.negative) ? sentimentResp.data.negative : []
        for (const item of positiveList) {
          const text = item?.keyword || ''
          if (!text) continue
          sentimentPositive.push({ text, value: Number(item?.cnt || 0) })
        }
        for (const item of negativeList) {
          const text = item?.keyword || ''
          if (!text) continue
          sentimentNegative.push({ text, value: Number(item?.cnt || 0) })
        }
      }

      const mergedPositive = mergeKeywordCounts([...positiveCandidates, ...sentimentPositive])
      const mergedNegative = mergeKeywordCounts(sentimentNegative)
      recoKeywordBuckets.POSITIVE = mergedPositive.slice(0, 20)
      recoKeywordBuckets.NEGATIVE = mergedNegative.slice(0, 20)
    }
  } catch (error) {
    ElMessage.error('加载推荐分析数据失败')
    recoSignals.value = []
    recoSearchKeywords.value = []
    recoKeywordBuckets.POSITIVE = []
    recoKeywordBuckets.NEGATIVE = []
    recoClickedBooks.value = []
    recoOrders.value = []
    recoFavorites.value = []
    recoComments.value = []
    nextTick(() => {
      renderRecoCategoryChart([])
      renderRecoAgeChart([])
      renderRecoAuthorChart([])
    })
    return
  }

  const toNum = (value) => {
    const num = Number(value ?? 0)
    return Number.isFinite(num) ? num : 0
  }

  const formatAmount = (value) => {
    const num = Number(value)
    if (!Number.isFinite(num)) return '-'
    return `¥${num.toFixed(2)}`
  }

  try {
    const bookStatsResp = await getRecoBookStats(userId || undefined, startDate, endDate, 80)
    if (bookStatsResp?.code === 200) {
      const rows = Array.isArray(bookStatsResp.data) ? bookStatsResp.data : []
      const normalized = rows.map((row) => ({
        id: row?.bookId,
        title: row?.title || '',
        author: row?.author || '未知',
        category: row?.categoryName || '未知',
        ageRange: row?.ageRange || '未知',
        clicks: toNum(row?.clicks),
        favorites: toNum(row?.favorites),
        orders: toNum(row?.orders),
        comments: toNum(row?.comments),
        amount: row?.amount
      }))

      recoClickedBooks.value = normalized
        .filter(item => item && item.id && item.clicks > 0)
        .sort((a, b) => b.clicks - a.clicks)
        .slice(0, 12)

      recoOrders.value = normalized
        .filter(item => item && item.id && item.orders > 0)
        .sort((a, b) => b.orders - a.orders)
        .slice(0, 12)
        .map(item => ({
          id: item.id,
          title: item.title,
          author: item.author,
          category: item.category,
          ageRange: item.ageRange,
          orderCount: item.orders,
          amount: formatAmount(item.amount)
        }))

      recoFavorites.value = normalized
        .filter(item => item && item.id && item.favorites > 0)
        .sort((a, b) => b.favorites - a.favorites)
        .slice(0, 12)
        .map(item => ({
          id: item.id,
          title: item.title,
          author: item.author,
          category: item.category,
          ageRange: item.ageRange,
          favoriteCount: item.favorites,
          remark: ''
        }))

      recoComments.value = normalized
        .filter(item => item && item.id && item.comments > 0)
        .sort((a, b) => b.comments - a.comments)
        .slice(0, 12)
        .map(item => ({
          id: item.id,
          title: item.title,
          author: item.author,
          category: item.category,
          ageRange: item.ageRange,
          commentCount: item.comments,
          topKeyword: ''
        }))
    } else {
      recoClickedBooks.value = []
      recoOrders.value = []
      recoFavorites.value = []
      recoComments.value = []
    }
  } catch (error) {
    recoClickedBooks.value = []
    recoOrders.value = []
    recoFavorites.value = []
    recoComments.value = []
  }

  nextTick(() => {
    renderRecoCategoryChart(recoClickedBooks.value)
    renderRecoAgeChart(recoClickedBooks.value)
    renderRecoAuthorChart(recoClickedBooks.value)
  })
}

const loadRecommendationAnalytics = async () => {
  await loadUserRecommendationAnalytics(selectedUserId.value || null)
}

// 渲染销售趋势图
const renderSalesChart = (data) => {
  if (!salesChart) {
    salesChart = echarts.init(salesChartRef.value)
  }
  
  const option = {
    tooltip: {
      trigger: 'axis'
    },
    legend: {
      data: ['销售额', '订单数']
    },
    xAxis: {
      type: 'category',
      data: data.map(item => item.date)
    },
    yAxis: [
      {
        type: 'value',
        name: '销售额'
      },
      {
        type: 'value',
        name: '订单数'
      }
    ],
    series: [
      {
        name: '销售额',
        type: 'line',
        data: data.map(item => item.sales)
      },
      {
        name: '订单数',
        type: 'bar',
        yAxisIndex: 1,
        data: data.map(item => item.orderCount)
      }
    ]
  }
  
  salesChart.setOption(option)
}

// 渲染用户增长图
const renderUserGrowthChart = (data) => {
  if (!userGrowthChart) {
    userGrowthChart = echarts.init(userGrowthChartRef.value)
  }
  
  const option = {
    tooltip: {
      trigger: 'axis'
    },
    xAxis: {
      type: 'category',
      data: data.map(item => item.date)
    },
    yAxis: {
      type: 'value',
      name: '新增用户数'
    },
    series: [
      {
        name: '新增用户',
        type: 'bar',
        data: data.map(item => item.newUsers),
        itemStyle: {
          color: '#409EFF'
        }
      }
    ]
  }
  
  userGrowthChart.setOption(option)
}

// 渲染分类统计图
const renderCategoryChart = (data) => {
  if (!categoryChart) {
    categoryChart = echarts.init(categoryChartRef.value)
  }
  
  const option = {
    tooltip: {
      trigger: 'item'
    },
    series: [
      {
        name: '图书分类',
        type: 'pie',
        radius: '50%',
        data: Object.entries(data).map(([key, value]) => ({
          name: key,
          value: value
        }))
      }
    ]
  }
  
  categoryChart.setOption(option)
}

// 渲染角色分布图
const renderRoleChart = (data) => {
  if (!roleChart) {
    roleChart = echarts.init(roleChartRef.value)
  }
  
  const option = {
    tooltip: {
      trigger: 'item'
    },
    series: [
      {
        name: '用户角色',
        type: 'pie',
        radius: '50%',
        data: Object.entries(data).map(([key, value]) => ({
          name: key,
          value: value
        }))
      }
    ]
  }
  
  roleChart.setOption(option)
}

// 渲染阅读时间分布图
const renderReadingTimeChart = (data) => {
  if (!readingTimeChart) {
    readingTimeChart = echarts.init(readingTimeChartRef.value)
  }
  
  const option = {
    tooltip: {
      trigger: 'axis'
    },
    xAxis: {
      type: 'category',
      data: Object.keys(data)
    },
    yAxis: {
      type: 'value',
      name: '用户数'
    },
    series: [
      {
        name: '用户数',
        type: 'bar',
        data: Object.values(data),
        itemStyle: {
          color: '#67C23A'
        }
      }
    ]
  }
  
  readingTimeChart.setOption(option)
}

// 渲染年龄分布图
const renderAgeChart = (data) => {
  if (!ageChart) {
    ageChart = echarts.init(ageChartRef.value)
  }
  
  const option = {
    tooltip: {
      trigger: 'item'
    },
    series: [
      {
        name: '年龄分布',
        type: 'pie',
        radius: '50%',
        data: Object.entries(data).map(([key, value]) => ({
          name: key,
          value: value
        }))
      }
    ]
  }
  
  ageChart.setOption(option)
}

const buildKeywordCloud = (words) => {
  const palette = ['#1D39C4', '#2F54EB', '#597EF7', '#40A9FF', '#13C2C2', '#73D13D', '#9254DE', '#36CFC9']
  const placements = [
    { left: '50%', top: '52%', rotate: 0 },
    { left: '22%', top: '26%', rotate: -8 },
    { left: '78%', top: '24%', rotate: 8 },
    { left: '18%', top: '56%', rotate: 0 },
    { left: '82%', top: '58%', rotate: 0 },
    { left: '30%', top: '78%', rotate: -6 },
    { left: '70%', top: '78%', rotate: 6 },
    { left: '44%', top: '18%', rotate: 0 },
    { left: '56%', top: '20%', rotate: 0 },
    { left: '36%', top: '42%', rotate: -4 },
    { left: '64%', top: '42%', rotate: 4 },
    { left: '50%', top: '88%', rotate: 0 }
  ]

  const list = (words || []).slice().sort((a, b) => b.value - a.value).slice(0, placements.length)
  if (list.length === 0) return []

  const max = list[0].value
  const min = list[list.length - 1].value
  const range = Math.max(1, max - min)

  const fontSizeFor = (v, idx) => {
    const base = 14 + Math.round(((v - min) / range) * 30)
    return idx === 0 ? Math.max(44, base + 14) : base
  }

  return list.map((w, idx) => {
    const p = placements[idx]
    const opacity = 0.5 + ((w.value - min) / range) * 0.45
    return {
      text: w.text,
      left: p.left,
      top: p.top,
      fontSize: `${fontSizeFor(w.value, idx)}px`,
      color: palette[idx % palette.length],
      opacity: `${opacity}`,
      transform: `translate(-50%, -50%) rotate(${p.rotate}deg)`
    }
  })
}

const computeSumBy = (items, key, weightKey) => {
  const map = new Map()
  for (const item of items) {
    const name = item[key] || '其他'
    const weight = Number(item[weightKey] ?? 0)
    map.set(name, (map.get(name) || 0) + weight)
  }
  return Array.from(map.entries()).sort((a, b) => b[1] - a[1])
}

const renderRecoCategoryChart = (books) => {
  if (!recoCategoryChart && recoCategoryChartRef.value) {
    recoCategoryChart = echarts.init(recoCategoryChartRef.value)
  }
  if (!recoCategoryChart) return

  const pairs = computeSumBy(books, 'category', 'clicks').slice(0, 6)
  const categories = pairs.map(p => p[0]).reverse()
  const values = pairs.map(p => p[1]).reverse()

  const option = {
    grid: { left: 10, right: 10, top: 10, bottom: 10, containLabel: true },
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    xAxis: { type: 'value', axisLabel: { fontSize: 11 } },
    yAxis: { type: 'category', data: categories, axisLabel: { fontSize: 11 } },
    series: [
      {
        type: 'bar',
        data: values,
        barWidth: 12,
        itemStyle: {
          borderRadius: [6, 6, 6, 6],
          color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
            { offset: 0, color: '#3B82F6' },
            { offset: 1, color: '#60A5FA' }
          ])
        }
      }
    ]
  }

  recoCategoryChart.setOption(option)
}

const renderRecoAgeChart = (books) => {
  if (!recoAgeChart && recoAgeChartRef.value) {
    recoAgeChart = echarts.init(recoAgeChartRef.value)
  }
  if (!recoAgeChart) return

  const pairs = computeSumBy(books, 'ageRange', 'clicks').slice(0, 6)
  const ages = pairs.map(p => p[0])
  const values = pairs.map(p => p[1])

  const option = {
    grid: { left: 10, right: 10, top: 10, bottom: 10, containLabel: true },
    tooltip: { trigger: 'axis' },
    xAxis: { type: 'category', data: ages, axisLabel: { fontSize: 11 } },
    yAxis: { type: 'value', axisLabel: { fontSize: 11 } },
    series: [
      {
        type: 'bar',
        data: values,
        barWidth: 12,
        itemStyle: {
          borderRadius: [6, 6, 0, 0],
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#22C55E' },
            { offset: 1, color: '#86EFAC' }
          ])
        }
      }
    ]
  }

  recoAgeChart.setOption(option)
}

const renderRecoAuthorChart = (books) => {
  if (!recoAuthorChart && recoAuthorChartRef.value) {
    recoAuthorChart = echarts.init(recoAuthorChartRef.value)
  }
  if (!recoAuthorChart) return

  const pairs = computeSumBy(books, 'author', 'clicks').slice(0, 6)
  const authors = pairs.map(p => p[0]).reverse()
  const values = pairs.map(p => p[1]).reverse()

  const option = {
    grid: { left: 10, right: 10, top: 10, bottom: 10, containLabel: true },
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    xAxis: { type: 'value', axisLabel: { fontSize: 11 } },
    yAxis: { type: 'category', data: authors, axisLabel: { fontSize: 11 } },
    series: [
      {
        type: 'bar',
        data: values,
        barWidth: 12,
        itemStyle: {
          borderRadius: [6, 6, 6, 6],
          color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
            { offset: 0, color: '#A855F7' },
            { offset: 1, color: '#C4B5FD' }
          ])
        }
      }
    ]
  }

  recoAuthorChart.setOption(option)
}

const loadData = async () => {
  await nextTick()
  if (isRecommendationAnalytics.value) {
    await loadRecommendationAnalytics()
    await nextTick()
    handleResize()
    return
  }

  await loadStatistics()
  await nextTick()
  handleResize()
}

const disposeCharts = () => {
  salesChart?.dispose()
  userGrowthChart?.dispose()
  categoryChart?.dispose()
  roleChart?.dispose()
  readingTimeChart?.dispose()
  ageChart?.dispose()
  recoCategoryChart?.dispose()
  recoAgeChart?.dispose()
  recoAuthorChart?.dispose()

  salesChart = null
  userGrowthChart = null
  categoryChart = null
  roleChart = null
  readingTimeChart = null
  ageChart = null
  recoCategoryChart = null
  recoAgeChart = null
  recoAuthorChart = null
}

// 初始化图表
const initCharts = () => {
  nextTick(() => {
    if (salesChartRef.value) salesChart = echarts.init(salesChartRef.value)
    if (userGrowthChartRef.value) userGrowthChart = echarts.init(userGrowthChartRef.value)
    if (categoryChartRef.value) categoryChart = echarts.init(categoryChartRef.value)
    if (roleChartRef.value) roleChart = echarts.init(roleChartRef.value)
    if (readingTimeChartRef.value) readingTimeChart = echarts.init(readingTimeChartRef.value)
    if (ageChartRef.value) ageChart = echarts.init(ageChartRef.value)
    if (recoCategoryChartRef.value) recoCategoryChart = echarts.init(recoCategoryChartRef.value)
    if (recoAgeChartRef.value) recoAgeChart = echarts.init(recoAgeChartRef.value)
    if (recoAuthorChartRef.value) recoAuthorChart = echarts.init(recoAuthorChartRef.value)
  })
}

const handleResize = () => {
  salesChart?.resize()
  userGrowthChart?.resize()
  categoryChart?.resize()
  roleChart?.resize()
  readingTimeChart?.resize()
  ageChart?.resize()
  recoCategoryChart?.resize()
  recoAgeChart?.resize()
  recoAuthorChart?.resize()
}

onMounted(() => {
  initCharts()
  loadData()
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  disposeCharts()
  window.removeEventListener('resize', handleResize)
})

watch(() => route.fullPath, async () => {
  await nextTick()
  disposeCharts()
  initCharts()
  loadData()
})

watch(() => selectedUserId.value, () => {
  if (!isRecommendationAnalytics.value) return
  loadData()
})
</script>

<style scoped>
.statistics-page {
  min-height: 100vh;
  background: #f5f5f5;
  padding: 20px 0;
}

.page-container {
  max-width: 1400px;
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

.time-filter {
  background: white;
  padding: 20px;
  border-radius: 8px;
  margin-bottom: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.overview-section {
  background: white;
  padding: 20px;
  border-radius: 8px;
  margin-bottom: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.overview-section h2 {
  color: #333;
  margin-bottom: 20px;
  font-size: 18px;
}

.overview-card {
  text-align: center;
}

.charts-section {
  margin-bottom: 20px;
}

.chart-card {
  height: 400px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-weight: 500;
}

.chart-container {
  width: 100%;
  height: 320px;
}

.tables-section {
  background: white;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.recommendation-analytics {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.reco-hero {
  border-radius: 16px;
  padding: 20px 22px;
  background: radial-gradient(1200px 520px at 10% 0%, rgba(59, 130, 246, 0.35) 0%, rgba(99, 102, 241, 0.22) 45%, rgba(168, 85, 247, 0.18) 100%),
    linear-gradient(135deg, rgba(255, 255, 255, 0.92), rgba(255, 255, 255, 0.84));
  box-shadow: 0 18px 45px rgba(15, 23, 42, 0.12);
  border: 1px solid rgba(148, 163, 184, 0.22);
  display: flex;
  justify-content: space-between;
  gap: 16px;
}

.reco-hero-title {
  font-size: 20px;
  font-weight: 800;
  color: #0f172a;
  letter-spacing: 0.6px;
}

.reco-hero-subtitle {
  margin-top: 10px;
  color: rgba(15, 23, 42, 0.72);
  font-size: 13px;
  line-height: 1.5;
  max-width: 760px;
}

.reco-hero-tags {
  margin-top: 14px;
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.reco-hero-stats {
  display: grid;
  grid-template-columns: repeat(2, minmax(140px, 1fr));
  gap: 12px;
  align-content: start;
}

.reco-stat {
  border-radius: 14px;
  padding: 14px 14px;
  background: rgba(255, 255, 255, 0.88);
  border: 1px solid rgba(148, 163, 184, 0.24);
  box-shadow: 0 10px 24px rgba(15, 23, 42, 0.08);
}

.reco-stat-label {
  font-size: 12px;
  color: rgba(15, 23, 42, 0.62);
}

.reco-stat-value {
  margin-top: 6px;
  font-size: 22px;
  font-weight: 800;
  color: #0f172a;
}

.reco-row {
  margin-bottom: 0;
  align-items: stretch;
}

.reco-row :deep(.el-col) {
  display: flex;
}

.reco-row :deep(.el-col) .reco-card {
  width: 100%;
}

.reco-card {
  border-radius: 16px;
  overflow: hidden;
  border: 1px solid rgba(148, 163, 184, 0.22);
  box-shadow: 0 16px 40px rgba(15, 23, 42, 0.08);
}

.reco-card :deep(.el-card__header) {
  background: linear-gradient(180deg, rgba(248, 250, 252, 0.92), rgba(255, 255, 255, 0.88));
  border-bottom: 1px solid rgba(148, 163, 184, 0.18);
}

.reco-card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  font-weight: 700;
  color: #0f172a;
}

.reco-card-fixed :deep(.el-card__body) {
  padding-top: 14px;
}

.reco-weight-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 14px;
}

.reco-weight-item {
  border-radius: 14px;
  padding: 14px;
  background: rgba(248, 250, 252, 0.72);
  border: 1px solid rgba(148, 163, 184, 0.18);
}

.reco-weight-title {
  display: flex;
  justify-content: space-between;
  align-items: baseline;
  margin-bottom: 10px;
}

.reco-weight-name {
  font-size: 14px;
  font-weight: 800;
  color: #0f172a;
}

.reco-weight-value {
  font-size: 12px;
  color: rgba(15, 23, 42, 0.62);
}

.reco-weight-note {
  margin-top: 10px;
  font-size: 12px;
  color: rgba(15, 23, 42, 0.68);
  line-height: 1.45;
}

.reco-keyword-toggle {
  display: flex;
  gap: 8px;
}

.reco-keyword-cloud {
  flex: 1;
  min-height: 330px;
  position: relative;
  display: flex;
  flex-direction: column;
}

.reco-keyword-cloud-inner {
  position: relative;
  flex: 1;
  min-height: 290px;
  border-radius: 14px;
  background: radial-gradient(900px 360px at 15% 15%, rgba(59, 130, 246, 0.14) 0%, rgba(255, 255, 255, 0.6) 55%, rgba(99, 102, 241, 0.12) 100%);
  border: 1px solid rgba(148, 163, 184, 0.18);
  overflow: hidden;
}

.reco-keyword {
  position: absolute;
  border: none;
  padding: 0;
  background: transparent;
  font-weight: 800;
  cursor: pointer;
  text-shadow: 0 6px 18px rgba(15, 23, 42, 0.15);
  transition: transform 0.2s ease, opacity 0.2s ease, filter 0.2s ease;
  line-height: 1.05;
}

.reco-keyword:hover {
  filter: brightness(1.05);
  opacity: 1;
}

.reco-keyword.active {
  opacity: 1 !important;
  filter: saturate(1.2);
  transform: translate(-50%, -50%) scale(1.06);
}

.reco-keyword-hint {
  margin-top: 10px;
  font-size: 12px;
  color: rgba(15, 23, 42, 0.62);
}

.reco-mini-charts {
  display: grid;
  grid-template-columns: 1fr;
  gap: 12px;
}

.reco-mini-chart {
  border-radius: 14px;
  padding: 12px;
  background: rgba(248, 250, 252, 0.72);
  border: 1px solid rgba(148, 163, 184, 0.18);
}

.reco-mini-title {
  font-size: 12px;
  font-weight: 700;
  color: rgba(15, 23, 42, 0.72);
  margin-bottom: 8px;
}

.reco-mini-container {
  width: 100%;
  height: 120px;
}

.reco-author-container {
  width: 100%;
  height: 330px;
}

.reco-table-card :deep(.el-card__body) {
  padding-top: 8px;
}

.reco-table :deep(.reco-row-active td) {
  background: rgba(59, 130, 246, 0.08) !important;
}

@media (max-width: 768px) {
  .statistics-page {
    padding: 10px 0;
  }
  
  .page-container {
    padding: 0 10px;
  }

  .reco-hero {
    flex-direction: column;
  }

  .reco-hero-stats {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .reco-weight-grid {
    grid-template-columns: 1fr;
  }

  .reco-keyword-cloud {
    height: 280px;
  }

  .reco-keyword-cloud-inner {
    height: 240px;
  }

  .reco-author-container {
    height: 260px;
  }
  
  .chart-card {
    height: 300px;
    margin-bottom: 20px;
  }
  
  .chart-container {
    height: 220px;
  }
}
</style>
