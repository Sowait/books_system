<template>
  <div
    class="child-favorite"
    :class="{ embedded }"
  >
    <div
      v-if="!embedded"
      class="page-header"
    >
      <h2>子账户收藏列表</h2>
      <el-button @click="goBack">
        返回
      </el-button>
    </div>

    <div
      v-if="childInfo"
      class="child-info"
    >
      <el-tag size="large">
        {{ childInfo.username }}
      </el-tag>
      <span class="age-range">{{ childInfo.ageRange }}</span>
    </div>

    <div
      v-loading="loading"
      class="book-list"
    >
      <div
        v-if="books.length === 0"
        class="empty-state"
      >
        <el-empty description="暂无收藏图书" />
      </div>

      <div
        v-else
        class="book-grid"
      >
        <div
          v-for="book in books"
          :key="book.id"
          class="book-card"
        >
          <div class="book-cover">
            <img
              :src="book.coverImage || '/default-book.jpg'"
              :alt="book.title"
            >
          </div>
          <div class="book-info">
            <h4 class="book-title">
              {{ book.title }}
            </h4>
            <p class="book-author">
              {{ book.author }}
            </p>
            <p class="book-category">
              {{ book.category }}
            </p>
            <div class="book-actions">
              <el-button
                type="text"
                size="small"
                @click="viewBookDetail(book)"
              >
                查看详情
              </el-button>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getById } from '@/api/user'
import { getBooksByUserBehavior } from '@/api/book'

const props = defineProps({
  childId: {
    type: [String, Number],
    default: undefined
  },
  embedded: {
    type: Boolean,
    default: false
  }
})

const route = useRoute()
const router = useRouter()

const loading = ref(false)
const books = ref([])
const childInfo = ref(null)
const resolvedChildId = computed(() => props.childId ?? route.query.childId)

// 加载子账户信息
const loadChildInfo = async () => {
  if (!resolvedChildId.value) return
  
  try {
    const response = await getById(resolvedChildId.value)
    if (response.code === 200) {
      childInfo.value = response.data
    }
  } catch (error) {
    console.error('加载子账户信息失败:', error)
  }
}

// 加载收藏列表
const loadFavorites = async () => {
  if (!resolvedChildId.value) {
    ElMessage.error('缺少子账户ID')
    return
  }
  
  loading.value = true
  try {
    const response = await getBooksByUserBehavior(resolvedChildId.value, 'COLLECT')
    if (response.code === 200) {
      books.value = response.data || []
    } else {
      ElMessage.error(response.message || '加载收藏列表失败')
    }
  } catch (error) {
    console.error('加载收藏列表失败:', error)
    ElMessage.error('加载收藏列表失败')
  } finally {
    loading.value = false
  }
}

// 查看图书详情
const viewBookDetail = (book) => {
  router.push({
    path: `/books/${book.id}`
  })
}

// 返回
const goBack = () => {
  router.back()
}

watch(resolvedChildId, () => {
  loadChildInfo()
  loadFavorites()
}, { immediate: true })
</script>

<style scoped>
.child-favorite {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}
.child-favorite.embedded {
  max-width: none;
  margin: 0;
  padding: 0;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 1px solid #eee;
}

.page-header h2 {
  color: #333;
  margin: 0;
}

.child-info {
  margin-bottom: 20px;
  padding: 15px;
  background: #f5f7fa;
  border-radius: 8px;
  display: flex;
  align-items: center;
  gap: 15px;
}

.age-range {
  color: #666;
  font-size: 14px;
}

.book-list {
  min-height: 400px;
}

.empty-state {
  padding: 60px 20px;
  text-align: center;
}

.book-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 20px;
}

.book-card {
  display: flex;
  padding: 15px;
  border: 1px solid #eee;
  border-radius: 8px;
  background: white;
  transition: box-shadow 0.3s;
  cursor: pointer;
}

.book-card:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.book-cover {
  width: 100px;
  height: 140px;
  margin-right: 15px;
  flex-shrink: 0;
  border-radius: 4px;
  overflow: hidden;
}

.book-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.book-info {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.book-title {
  font-size: 16px;
  color: #333;
  margin-bottom: 8px;
  font-weight: 500;
  line-height: 1.4;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.book-author,
.book-category {
  color: #666;
  font-size: 14px;
  margin-bottom: 4px;
}

.book-actions {
  margin-top: auto;
}
</style>
