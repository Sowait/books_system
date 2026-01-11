<template>
  <div class="statistics-page">
    <div class="page-container">
      <div class="page-header">
        <h1>数据统计</h1>
        <el-breadcrumb separator="/">
          <el-breadcrumb-item :to="{ path: '/' }">
            首页
          </el-breadcrumb-item>
          <el-breadcrumb-item>数据统计</el-breadcrumb-item>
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
              @change="loadStatistics"
            />
          </el-form-item>
          <el-form-item>
            <el-button
              type="primary"
              @click="loadStatistics"
            >
              刷新数据
            </el-button>
          </el-form-item>
        </el-form>
      </div>

      <!-- 系统概览 -->
      <div class="overview-section">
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
      <div class="charts-section">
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
      <div class="tables-section">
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
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, nextTick } from 'vue'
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
  exportStatistics
} from '@/api/statistics'

const dateRange = ref([])
const activeTableTab = ref('popular-books')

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

// 图表实例
let salesChart = null
let userGrowthChart = null
let categoryChart = null
let roleChart = null
let readingTimeChart = null
let ageChart = null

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

// 导出数据
const exportData = async () => {
  try {
    const response = await exportStatistics('overview', dateRange.value?.[0], dateRange.value?.[1])
    if (response.code === 200) {
      ElMessage.success('导出成功')
      // 这里可以下载文件
      window.open(response.data)
    }
  } catch (error) {
    console.error('导出失败:', error)
    ElMessage.error('导出失败')
  }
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
  })
}

onMounted(() => {
  initCharts()
  loadStatistics()
  
  // 监听窗口大小变化，重新调整图表大小
  window.addEventListener('resize', () => {
    salesChart?.resize()
    userGrowthChart?.resize()
    categoryChart?.resize()
    roleChart?.resize()
    readingTimeChart?.resize()
    ageChart?.resize()
  })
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

@media (max-width: 768px) {
  .statistics-page {
    padding: 10px 0;
  }
  
  .page-container {
    padding: 0 10px;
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