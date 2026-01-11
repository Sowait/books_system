<template>
  <div
    class="child-orders"
    :class="{ embedded }"
  >
    <div
      v-if="!embedded"
      class="page-header"
    >
      <h2>子账户订单列表</h2>
      <el-button
        type="primary"
        plain
        @click="goBack"
      >
        返回
      </el-button>
    </div>

    <div
      v-if="childInfo"
      class="child-info"
    >
      <el-tag
        size="large"
        effect="dark"
      >
        {{ childInfo.username }}
      </el-tag>
      <span class="age-range">{{ childInfo.ageRange }}</span>
    </div>

    <div class="order-content">
      <div
        v-loading="loading"
        class="order-list"
      >
        <div
          v-if="orders.length === 0"
          class="empty-state"
        >
          <el-empty description="暂无订单" />
        </div>

        <div
          v-else
          class="order-items"
        >
          <el-card
            v-for="order in orders"
            :key="order.id"
            class="order-card"
            shadow="hover"
          >
            <div class="order-header">
              <div class="order-info">
                <span class="order-no">订单号：{{ order.orderNo }}</span>
                <span class="order-time">{{ formatDate(order.createdAt) }}</span>
              </div>
              <div class="order-status">
                <el-tag
                  :type="getOrderStatusType(order.status)"
                  effect="light"
                >
                  {{ getOrderStatusText(order.status) }}
                </el-tag>
              </div>
            </div>

            <div class="order-body">
              <div class="order-products">
                <div
                  v-for="item in order.orderItems"
                  :key="item.id"
                  class="product-item"
                >
                  <div class="product-image">
                    <img
                      :src="item.coverImage || '/default-book.jpg'"
                      :alt="item.bookTitle"
                    >
                  </div>
                  <div class="product-info">
                    <h4 class="product-title">
                      {{ item.bookTitle }}
                    </h4>
                    <p class="product-author">
                      作者：{{ item.bookAuthor }}
                    </p>
                    <p class="product-price">
                      ¥{{ item.price }}
                    </p>
                  </div>
                  <div class="product-quantity">
                    × {{ item.quantity }}
                  </div>
                </div>
              </div>

              <div class="order-summary">
                <div class="total-info">
                  <span class="total-amount">合计：¥{{ order.totalAmount }}</span>
                </div>
              </div>
            </div>

            <div class="order-footer">
              <div class="order-actions">
                <el-button
                  type="primary"
                  text
                  size="small"
                  @click="viewOrderDetail(order)"
                />
              </div>
            </div>
          </el-card>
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
import { getOrdersByUserId } from '@/api/order'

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
const orders = ref([])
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

// 加载订单列表
const loadOrders = async () => {
  if (!resolvedChildId.value) {
    ElMessage.error('缺少子账户ID')
    return
  }
  
  loading.value = true
  try {
    const response = await getOrdersByUserId(resolvedChildId.value)
    if (response.code === 200) {
      orders.value = response.data || []
    } else {
      ElMessage.error(response.message || '加载订单列表失败')
    }
  } catch (error) {
    console.error('加载订单列表失败:', error)
    ElMessage.error('加载订单列表失败')
  } finally {
    loading.value = false
  }
}

// 获取订单状态类型
const getOrderStatusType = (status) => {
  const types = {
    'PENDING': 'warning',
    'PAID': 'success',
    'CANCELLED': 'danger',
    'COMPLETED': 'success'
  }
  return types[status] || 'info'
}

// 获取订单状态文字
const getOrderStatusText = (status) => {
  const texts = {
    'PENDING': '待支付',
    'PAID': '已支付',
    'CANCELLED': '已取消',
    'COMPLETED': '已完成'
  }
  return texts[status] || status
}

// 格式化日期
const formatDate = (date) => {
  if (!date) return '-'
  return new Date(date).toLocaleString()
}

// 返回
const goBack = () => {
  router.back()
}

watch(resolvedChildId, () => {
  loadChildInfo()
  loadOrders()
}, { immediate: true })
</script>

<style scoped>
.child-orders {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
  background: #fafafa;
  min-height: 100vh;
}
.child-orders.embedded {
  max-width: none;
  margin: 0;
  padding: 0;
  min-height: auto;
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
  color: #1f1f1f;
  margin: 0;
  font-weight: 600;
}

.child-info {
  margin-bottom: 20px;
  padding: 15px;
  background: #f5f7ff;
  border-radius: 8px;
  display: flex;
  align-items: center;
  gap: 15px;
}

.age-range {
  color: #666;
  font-size: 14px;
}

.order-list {
  min-height: 400px;
}

.empty-state {
  padding: 80px 20px;
  text-align: center;
}

.order-items {
  display: grid;
  grid-template-columns: 1fr;
  gap: 20px;
}

.order-card {
  border-radius: 12px;
  overflow: hidden;
}
.order-card :deep(.el-card__body) {
  padding: 18px;
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  padding-bottom: 10px;
  border-bottom: 1px solid #f0f0f0;
}

.order-no {
  color: #555;
  font-size: 15px;
  font-weight: 500;
}

.order-items-list {
  margin-bottom: 15px;
}

.order-item-row {
  display: flex;
  align-items: center;
  gap: 15px;
  padding: 10px 0;
}

.order-item-row img {
  width: 60px;
  height: 85px;
  object-fit: cover;
  border-radius: 4px;
}

.item-info {
  flex: 1;
}

.item-info h4 {
  margin: 0 0 5px 0;
  font-size: 16px;
  color: #1f1f1f;
  font-weight: 600;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.item-info p {
  margin: 0;
  color: #999;
  font-size: 13px;
}

.item-price {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 5px;
  min-width: 100px;
}

.item-price span:first-child {
  font-weight: 700;
  color: #f56c6c;
  font-size: 16px;
}

.item-price span:last-child {
  color: #999;
  font-size: 13px;
}

.order-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 10px;
  border-top: 1px solid #f0f0f0;
}

.order-time {
  color: #999;
  font-size: 13px;
}

.order-total {
  font-size: 14px;
  color: #666;
}

.total-price {
  font-weight: 700;
  color: #f56c6c;
  font-size: 18px;
  margin-left: 5px;
}

.order-products {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
  gap: 16px;
}

.product-item {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 12px;
  border: 1px solid #eee;
  border-radius: 10px;
  background: #fff;
  transition: box-shadow .2s ease, transform .2s ease;
}
.product-item:hover {
  box-shadow: 0 8px 24px rgba(0,0,0,0.08);
  transform: translateY(-2px);
}
.product-image img {
  width: 72px;
  height: 96px;
  border-radius: 8px;
  object-fit: cover;
}
.product-info {
  flex: 1;
}
.product-title {
  margin: 0;
  font-size: 15px;
  color: #1f1f1f;
  font-weight: 600;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
.product-author {
  margin-top: 4px;
  color: #8c8c8c;
  font-size: 13px;
}
.product-price {
  margin-top: 6px;
  color: #f56c6c;
  font-weight: 700;
}
.product-quantity {
  font-weight: 700;
  color: #666;
}
.order-summary {
  margin-top: 12px;
}
.total-info {
  text-align: right;
}
.total-amount {
  font-size: 16px;
  font-weight: 700;
  color: #3a7afe;
}
</style>
