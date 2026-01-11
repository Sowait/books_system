<template>
  <div class="home-container">
    <div class="hero-section">
      <div class="hero-content">
        <h1>少儿图书推荐系统</h1>
        <p>为孩子们精选优质图书，培养阅读兴趣，开启智慧之旅</p>
        <div class="hero-buttons">
          <el-button
            type="primary"
            size="large"
            @click="goToBooks"
          >
            <el-icon><Reading /></el-icon>
            浏览图书
          </el-button>
          <el-button
            v-if="!userStore.isLoggedIn"
            size="large"
            @click="goToLogin"
          >
            <el-icon><User /></el-icon>
            立即登录
          </el-button>
          <el-button
            v-else
            size="large"
            @click="goToPersonal"
          >
            <el-icon><User /></el-icon>
            个人中心
          </el-button>
        </div>
      </div>
    </div>

    <div class="features-section">
      <div class="page-container">
        <h2 class="section-title">
          系统特色
        </h2>
        <div class="features-grid">
          <div class="feature-card">
            <div class="feature-icon">
              <el-icon size="48">
                <Star />
              </el-icon>
            </div>
            <h3>智能推荐</h3>
            <p>基于用户行为和年龄段的个性化图书推荐</p>
          </div>
          
          <div class="feature-card">
            <div class="feature-icon">
              <el-icon size="48">
                <User />
              </el-icon>
            </div>
            <h3>安全可靠</h3>
            <p>专业审核的图书内容，家长放心选择</p>
          </div>
          
          <div class="feature-card">
            <div class="feature-icon">
              <el-icon size="48">
                <ChatDotRound />
              </el-icon>
            </div>
            <h3>互动交流</h3>
            <p>评论分享，与其他小读者一起成长</p>
          </div>
          
          <div class="feature-card">
            <div class="feature-icon">
              <el-icon size="48">
                <TrendCharts />
              </el-icon>
            </div>
            <h3>成长记录</h3>
            <p>记录阅读历程，见证孩子的成长轨迹</p>
          </div>
        </div>
      </div>
    </div>

    <div class="stats-section">
      <div class="page-container">
        <div class="stats-grid">
          <div class="stat-item">
            <div class="stat-number">
              1000+
            </div>
            <div class="stat-label">
              精选图书
            </div>
          </div>
          <div class="stat-item">
            <div class="stat-number">
              50+
            </div>
            <div class="stat-label">
              专业推荐者
            </div>
          </div>
          <div class="stat-item">
            <div class="stat-number">
              10000+
            </div>
            <div class="stat-label">
              活跃用户
            </div>
          </div>
          <div class="stat-item">
            <div class="stat-number">
              4.8
            </div>
            <div class="stat-label">
              用户评分
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { Reading, User, Star, ChatDotRound, TrendCharts } from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()

const goToBooks = () => {
  router.push('/books')
}

const goToLogin = () => {
  router.push('/login')
}

const goToPersonal = () => {
  router.push('/personal')
}
</script>

<style scoped>
.home-container {
  min-height: 100vh;
}

.hero-section {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  min-height: 60vh;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  text-align: center;
}

.hero-content {
  max-width: 800px;
  padding: 0 20px;
}

.hero-content h1 {
  font-size: 3.5rem;
  margin-bottom: 20px;
  font-weight: 700;
}

.hero-content p {
  font-size: 1.2rem;
  margin-bottom: 40px;
  opacity: 0.9;
}

.hero-buttons {
  display: flex;
  gap: 20px;
  justify-content: center;
  flex-wrap: wrap;
}

.hero-buttons .el-button {
  height: 50px;
  padding: 0 30px;
  font-size: 16px;
}

.features-section {
  padding: 80px 0;
  background: white;
}

.section-title {
  text-align: center;
  font-size: 2.5rem;
  margin-bottom: 60px;
  color: #333;
}

.features-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 40px;
}

.feature-card {
  text-align: center;
  padding: 30px;
  border-radius: 12px;
  transition: transform 0.3s ease, box-shadow 0.3s ease;
}

.feature-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 12px 24px rgba(0, 0, 0, 0.1);
}

.feature-icon {
  color: #667eea;
  margin-bottom: 20px;
}

.feature-card h3 {
  font-size: 1.5rem;
  margin-bottom: 15px;
  color: #333;
}

.feature-card p {
  color: #666;
  line-height: 1.6;
}

.stats-section {
  background: #f8f9fa;
  padding: 60px 0;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 40px;
  text-align: center;
}

.stat-item {
  padding: 20px;
}

.stat-number {
  font-size: 3rem;
  font-weight: 700;
  color: #667eea;
  margin-bottom: 10px;
}

.stat-label {
  font-size: 1.1rem;
  color: #666;
}

@media (max-width: 768px) {
  .hero-content h1 {
    font-size: 2.5rem;
  }
  
  .hero-content p {
    font-size: 1rem;
  }
  
  .hero-buttons {
    flex-direction: column;
    align-items: center;
  }
  
  .hero-buttons .el-button {
    width: 200px;
  }
  
  .section-title {
    font-size: 2rem;
  }
  
  .stat-number {
    font-size: 2rem;
  }
}
</style>