<template>
  <div class="favorite-container">
    <div class="favorite-header">
      <h2>我的收藏</h2>
      <div class="header-actions">
        <el-button 
          type="primary" 
          size="small"
          :disabled="selectedFavorites.length === 0"
          @click="batchRemove"
        >
          批量取消收藏
        </el-button>
      </div>
    </div>

    <div
      v-loading="loading"
      class="favorite-content"
    >
      <div
        v-if="favorites.length === 0"
        class="empty-favorites"
      >
        <el-empty description="暂无收藏">
          <el-button
            type="primary"
            @click="$router.push('/books')"
          >
            去收藏
          </el-button>
        </el-empty>
      </div>

      <div
        v-else
        class="favorite-items"
      >
        <div
          v-for="item in favorites"
          :key="item.id"
          class="favorite-item"
        >
          <el-checkbox 
            v-model="item.selected" 
            class="item-checkbox"
            @change="updateSelection"
          />
          
          <div class="item-image">
            <img
              :src="item.bookInfo?.coverImage || '/default-book.jpg'"
              :alt="item.bookInfo?.title"
            >
          </div>
          
          <div class="item-info">
            <h4 class="item-title">
              {{ item.bookInfo?.title }}
            </h4>
            <p class="item-author">
              作者：{{ item.bookInfo?.author }}
            </p>
            <p class="item-description">
              {{ item.bookInfo?.description }}
            </p>
            <div class="item-meta">
              <span class="item-price">¥{{ item.bookInfo?.price }}</span>
              <span class="item-category">{{ item.bookInfo?.categoryName }}</span>
            </div>
          </div>
          
          <div class="item-actions">
            <el-button 
              type="primary" 
              size="small"
              @click="viewBook(item)"
            >
              查看详情
            </el-button>
            <el-button 
              type="text" 
              size="small"
              class="remove-btn"
              @click="removeFavorite(item)"
            >
              取消收藏
            </el-button>
          </div>
        </div>
      </div>
    </div>

    <!-- 分页 -->
    <div
      v-if="favorites.length > 0"
      class="pagination"
    >
      <el-pagination
        v-model:current-page="pagination.current"
        v-model:page-size="pagination.size"
        :total="pagination.total"
        :page-sizes="[12, 24, 48]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="loadFavorites"
        @current-change="loadFavorites"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '@/store/user'
import { 
  getUserFavorites, 
  removeBehavior as removeFavoriteApi
} from '@/api/userBehavior'

const router = useRouter()
const userStore = useUserStore()

const favorites = ref([])
const loading = ref(false)
const selectedFavorites = ref([])

const pagination = reactive({
  current: 1,
  size: 12,
  total: 0
})

// 加载收藏列表
const loadFavorites = async () => {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    return
  }
  
  loading.value = true
  try {
    const response = await getUserFavorites(
      userStore.userInfo.id,
      pagination.current,
      pagination.size
    )
    if (response.code === 200) {
      favorites.value = response.data.records.map(item => ({
        ...item,
        selected: false,
        bookId: item.id, // 保留bookId字段用于取消收藏
        bookInfo: {
          id: item.id,
          title: item.title,
          author: item.author,
          description: item.description,
          price: item.price,
          categoryName: '文学艺术', // 暂时固定，可以从后端获取
          coverImage: item.coverImage
        }
      }))
      pagination.total = response.data.total
    }
  } catch (error) {
    console.error('加载收藏失败:', error)
    ElMessage.error('加载收藏失败')
  } finally {
    loading.value = false
  }
}

// 查看图书详情
const viewBook = (item) => {
  // 跳转到图书详情页
  router.push(`/books/${item.bookInfo.id}`)
}

// 取消收藏
const removeFavorite = async (item) => {
  try {
    await ElMessageBox.confirm('确定要取消收藏吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    const response = await removeFavoriteApi(
      userStore.userInfo.id,
      item.bookId,
      'COLLECT'
    )
    if (response.code === 200) {
      ElMessage.success('已取消收藏')
      await loadFavorites()
    } else {
      ElMessage.error(response.message || '取消收藏失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('取消收藏失败:', error)
      ElMessage.error('取消收藏失败')
    }
  }
}

// 批量取消收藏
const batchRemove = async () => {
  try {
    await ElMessageBox.confirm('确定要批量取消收藏吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    const selectedItems = favorites.value.filter(item => item.selected)
    let successCount = 0
    
    for (const item of selectedItems) {
      try {
        const response = await removeFavoriteApi(
          userStore.userInfo.id,
          item.bookId,
          'COLLECT'
        )
        if (response.code === 200) {
          successCount++
        }
      } catch (error) {
        console.error('取消收藏失败:', error)
      }
    }
    
    if (successCount > 0) {
      ElMessage.success(`成功取消 ${successCount} 个收藏`)
      await loadFavorites()
    } else {
      ElMessage.error('批量取消收藏失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('批量取消收藏失败:', error)
      ElMessage.error('批量取消收藏失败')
    }
  }
}

// 更新选择状态
const updateSelection = () => {
  selectedFavorites.value = favorites.value.filter(item => item.selected)
}

onMounted(() => {
  loadFavorites()
})
</script>

<style scoped>
.favorite-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.favorite-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 1px solid #eee;
}

.favorite-header h2 {
  color: #333;
  margin: 0;
}

.header-actions {
  display: flex;
  gap: 10px;
}

.favorite-content {
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  overflow: hidden;
}

.empty-favorites {
  padding: 60px 20px;
  text-align: center;
}

.favorite-items {
  padding: 20px;
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 20px;
}

.favorite-item {
  display: flex;
  flex-direction: column;
  border: 1px solid #eee;
  border-radius: 8px;
  padding: 15px;
  background: white;
  transition: box-shadow 0.3s;
  position: relative;
}

.favorite-item:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.item-checkbox {
  position: absolute;
  top: 10px;
  left: 10px;
  z-index: 1;
}

.item-image {
  width: 100%;
  height: 200px;
  margin-bottom: 15px;
  border-radius: 4px;
  overflow: hidden;
}

.item-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  border: 1px solid #eee;
}

.item-info {
  flex: 1;
  margin-bottom: 15px;
}

.item-title {
  font-size: 16px;
  color: #333;
  margin-bottom: 8px;
  font-weight: 500;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.item-author {
  color: #666;
  font-size: 14px;
  margin-bottom: 8px;
}

.item-description {
  color: #999;
  font-size: 12px;
  line-height: 1.4;
  margin-bottom: 10px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.item-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.item-price {
  color: #f56c6c;
  font-size: 16px;
  font-weight: 600;
}

.item-category {
  background: #f0f9ff;
  color: #1890ff;
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 12px;
}

.item-actions {
  display: flex;
  gap: 10px;
  justify-content: flex-end;
}

.remove-btn {
  color: #f56c6c;
}

.remove-btn:hover {
  color: #f78989;
}

.pagination {
  padding: 20px;
  text-align: right;
}

@media (max-width: 768px) {
  .favorite-container {
    padding: 10px;
  }
  
  .favorite-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 15px;
  }
  
  .favorite-items {
    grid-template-columns: 1fr;
    gap: 15px;
    padding: 15px;
  }
  
  .item-image {
    height: 150px;
  }
  
  .item-actions {
    flex-direction: column;
    gap: 8px;
  }
}
</style>