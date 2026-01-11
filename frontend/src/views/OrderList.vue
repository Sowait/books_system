<template>
  <div class="order-list-page">
    <div class="page-container">
      <div class="page-header">
        <h1>我的订单</h1>
        <el-breadcrumb separator="/">
          <el-breadcrumb-item :to="{ path: '/' }">
            首页
          </el-breadcrumb-item>
          <el-breadcrumb-item>我的订单</el-breadcrumb-item>
        </el-breadcrumb>
      </div>

      <!-- 订单状态筛选 -->
      <div class="status-tabs">
        <el-tabs
          v-model="activeStatus"
          @tab-change="handleStatusChange"
        >
          <el-tab-pane
            label="全部"
            name=""
          />
          <el-tab-pane
            label="待支付"
            name="0"
          />
          <el-tab-pane
            label="已支付"
            name="1"
          />
          <el-tab-pane
            label="已发货"
            name="2"
          />
          <el-tab-pane
            label="已完成"
            name="3"
          />
          <el-tab-pane
            label="已取消"
            name="4"
          />
        </el-tabs>
      </div>

      <!-- 订单列表 -->
      <div class="order-content">
        <div
          v-loading="loading"
          class="order-list"
        >
          <div
            v-if="orders.length === 0"
            class="empty-orders"
          >
            <el-empty description="暂无订单">
              <el-button
                type="primary"
                @click="$router.push('/books')"
              >
                去逛逛
              </el-button>
            </el-empty>
          </div>

          <div
            v-else
            class="order-items"
          >
            <div
              v-for="order in orders"
              :key="order.id"
              class="order-card"
            >
              <div class="order-header">
                <div class="order-info">
                  <span class="order-no">订单号：{{ order.orderNo }}</span>
                  <span class="order-time">{{ formatDateTime(order.createdAt) }}</span>
                </div>
                <div class="order-status">
                  <el-tag :type="getStatusType(order.status)">
                    {{ getStatusText(order.status) }}
                  </el-tag>
                </div>
              </div>

              <div class="order-body">
                <!-- 订单商品列表 -->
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
                  <div class="order-items-summary">
                    <div
                      v-for="(item, index) in order.orderItems.slice(0, 3)"
                      :key="item.id"
                      class="summary-item"
                    >
                      <span class="item-name">{{ item.bookTitle }}</span>
                      <span class="item-quantity">×{{ item.quantity }}</span>
                    </div>
                    <div
                      v-if="order.orderItems.length > 3"
                      class="more-items"
                    >
                      ...还有 {{ order.orderItems.length - 3 }} 件商品
                    </div>
                  </div>
                  <div class="total-info">
                    <span class="total-amount">合计：¥{{ order.totalAmount }}</span>
                  </div>
                </div>
              </div>

              <div class="order-footer">
                <div class="order-actions">
                  <el-button
                    type="text"
                    size="small"
                    @click="viewOrderDetail(order)"
                  >
                    查看详情
                  </el-button>
                  
                  <el-button
                    v-if="order.status === 0"
                    type="primary"
                    size="small"
                    @click="payOrder(order)"
                  >
                    立即支付
                  </el-button>
                  
                  <el-button
                    v-if="order.status === 0"
                    type="text"
                    size="small"
                    style="color: #f56c6c"
                    @click="cancelOrder(order)"
                  >
                    取消订单
                  </el-button>
                  
                  <el-button
                    v-if="order.status === 2"
                    type="primary"
                    size="small"
                    @click="confirmReceive(order)"
                  >
                    确认收货
                  </el-button>
                  
                  <el-button
                    v-if="order.status === 3"
                    type="text"
                    size="small"
                    @click="buyAgain(order)"
                  >
                    再次购买
                  </el-button>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 分页 -->
        <div
          v-if="orders.length > 0"
          class="pagination"
        >
          <el-pagination
            v-model:current-page="pagination.current"
            v-model:page-size="pagination.size"
            :total="pagination.total"
            :page-sizes="[10, 20, 50]"
            layout="total, sizes, prev, pager, next, jumper"
            @size-change="loadOrders"
            @current-change="loadOrders"
          />
        </div>
      </div>
    </div>

    <!-- 订单详情对话框 -->
    <el-dialog
      v-model="detailDialogVisible"
      title="订单详情"
      width="800px"
    >
      <div
        v-if="currentOrder"
        class="order-detail"
      >
        <el-descriptions
          :column="2"
          border
        >
          <el-descriptions-item label="订单号">
            {{ currentOrder.orderNo }}
          </el-descriptions-item>
          <el-descriptions-item label="订单状态">
            <el-tag :type="getStatusType(currentOrder.status)">
              {{ getStatusText(currentOrder.status) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="支付状态">
            <el-tag :type="getPaymentStatusType(currentOrder.paymentStatus)">
              {{ getPaymentStatusText(currentOrder.paymentStatus) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="支付方式">
            {{ currentOrder.paymentMethod || '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="订单金额">
            ¥{{ currentOrder.totalAmount }}
          </el-descriptions-item>
          <el-descriptions-item label="创建时间">
            {{ formatDateTime(currentOrder.createdAt) }}
          </el-descriptions-item>
          <el-descriptions-item label="收货人">
            {{ currentOrder.receiverName }}
          </el-descriptions-item>
          <el-descriptions-item label="联系电话">
            {{ currentOrder.receiverPhone }}
          </el-descriptions-item>
          <el-descriptions-item
            label="收货地址"
            :span="2"
          >
            {{ currentOrder.receiverAddress }}
          </el-descriptions-item>
        </el-descriptions>

        <!-- 订单商品列表 -->
        <div
          v-if="currentOrder.orderItems"
          class="order-items"
        >
          <h4>商品列表</h4>
          <el-table
            :data="currentOrder.orderItems"
            style="width: 100%"
          >
            <el-table-column
              prop="bookTitle"
              label="商品名称"
            />
            <el-table-column
              prop="bookAuthor"
              label="作者"
              width="120"
            />
            <el-table-column
              prop="price"
              label="单价"
              width="100"
            >
              <template #default="{ row }">
                ¥{{ row.price }}
              </template>
            </el-table-column>
            <el-table-column
              prop="quantity"
              label="数量"
              width="80"
            />
            <el-table-column
              label="小计"
              width="100"
            >
              <template #default="{ row }">
                ¥{{ (row.price * row.quantity).toFixed(2) }}
              </template>
            </el-table-column>
          </el-table>
        </div>
      </div>
    </el-dialog>

    <!-- 支付对话框 -->
    <el-dialog
      v-model="paymentDialogVisible"
      title="订单支付"
      width="600px"
      :close-on-click-modal="false"
    >
      <div
        v-if="currentPaymentOrder"
        class="payment-content"
      >
        <div class="order-summary">
          <h3>订单信息</h3>
          <div class="order-info-item">
            <span>订单号：</span>
            <span>{{ currentPaymentOrder.orderNo }}</span>
          </div>
          <div class="order-info-item">
            <span>商品数量：</span>
            <span>{{ getTotalQuantity(currentPaymentOrder) }} 件</span>
          </div>
          <div class="order-info-item total">
            <span>支付金额：</span>
            <span class="amount">¥{{ currentPaymentOrder.totalAmount }}</span>
          </div>
        </div>

        <div class="payment-methods">
          <h3>支付方式</h3>
          <el-radio-group
            v-model="selectedPaymentMethod"
            class="payment-radio-group"
          >
            <el-radio
              label="ALIPAY"
              class="payment-option"
            >
              <div class="payment-icon alipay-icon">
                支
              </div>
              <span>支付宝</span>
            </el-radio>
            <el-radio
              label="WECHAT"
              class="payment-option"
            >
              <div class="payment-icon wechat-icon">
                微
              </div>
              <span>微信支付</span>
            </el-radio>
            <el-radio
              label="BALANCE"
              class="payment-option"
            >
              <el-icon class="payment-icon">
                <Wallet />
              </el-icon>
              <span>余额支付</span>
            </el-radio>
          </el-radio-group>
        </div>

        <div class="payment-actions">
          <el-button @click="paymentDialogVisible = false">
            取消
          </el-button>
          <el-button 
            type="primary" 
            :loading="paymentLoading"
            size="large"
            @click="confirmPayment"
          >
            确认支付 ¥{{ currentPaymentOrder.totalAmount }}
          </el-button>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Wallet } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'
import { 
  getOrderList, 
  getOrderDetail, 
  payOrder as payOrderApi,
  cancelOrder as cancelOrderApi,
  completeOrder as completeOrderApi
} from '@/api/order'

const userStore = useUserStore()

const loading = ref(false)
const orders = ref([])
const activeStatus = ref('')
const detailDialogVisible = ref(false)
const currentOrder = ref(null)

// 支付相关
const paymentDialogVisible = ref(false)
const currentPaymentOrder = ref(null)
const selectedPaymentMethod = ref('ALIPAY')
const paymentLoading = ref(false)

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

// 加载订单列表
const loadOrders = async () => {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    return
  }
  
  loading.value = true
  try {
    const response = await getOrderList(
      userStore.userInfo.id,
      pagination.current,
      pagination.size,
      activeStatus.value
    )
    if (response.code === 200) {
      orders.value = response.data.records
      pagination.total = response.data.total
    }
  } catch (error) {
    console.error('加载订单失败:', error)
    ElMessage.error('加载订单失败')
  } finally {
    loading.value = false
  }
}

// 状态切换
const handleStatusChange = () => {
  pagination.current = 1
  loadOrders()
}

// 查看订单详情
const viewOrderDetail = async (order) => {
  try {
    const response = await getOrderDetail(order.id)
    if (response.code === 200) {
      currentOrder.value = response.data
      detailDialogVisible.value = true
    }
  } catch (error) {
    console.error('获取订单详情失败:', error)
    ElMessage.error('获取订单详情失败')
  }
}

// 支付订单
const payOrder = (order) => {
  currentPaymentOrder.value = order
  selectedPaymentMethod.value = 'ALIPAY'
  paymentDialogVisible.value = true
}

// 确认支付
const confirmPayment = async () => {
  if (!selectedPaymentMethod.value) {
    ElMessage.warning('请选择支付方式')
    return
  }
  
  paymentLoading.value = true
  try {
    const response = await payOrderApi(currentPaymentOrder.value.id, selectedPaymentMethod.value)
    if (response.code === 200) {
      ElMessage.success('支付成功！')
      paymentDialogVisible.value = false
      loadOrders() // 重新加载订单列表
    } else {
      ElMessage.error(response.message || '支付失败')
    }
  } catch (error) {
    console.error('支付失败:', error)
    ElMessage.error('支付失败，请稍后重试')
  } finally {
    paymentLoading.value = false
  }
}

// 取消订单
const cancelOrder = async (order) => {
  try {
    await ElMessageBox.confirm('确定要取消订单吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    const response = await cancelOrderApi(order.id)
    if (response.code === 200) {
      ElMessage.success('订单已取消')
      loadOrders()
    } else {
      ElMessage.error(response.message || '取消失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('取消订单失败:', error)
      ElMessage.error('取消订单失败')
    }
  }
}

// 确认收货
const confirmReceive = async (order) => {
  try {
    await ElMessageBox.confirm('确定要确认收货吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    const response = await completeOrderApi(order.id)
    if (response.code === 200) {
      ElMessage.success('订单已完成')
      loadOrders()
    } else {
      ElMessage.error(response.message || '操作失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('确认收货失败:', error)
      ElMessage.error('操作失败')
    }
  }
}

// 再次购买
const buyAgain = (order) => {
  // 这里可以实现再次购买逻辑
  ElMessage.info('再次购买功能开发中...')
}

// 获取商品总数量
const getTotalQuantity = (order) => {
  if (!order.orderItems) return 0
  return order.orderItems.reduce((sum, item) => sum + item.quantity, 0)
}

// 获取状态类型
const getStatusType = (status) => {
  const types = {
    0: 'warning',
    1: 'success',
    2: 'primary',
    3: 'info',
    4: 'danger'
  }
  return types[status] || 'info'
}

// 获取状态文本
const getStatusText = (status) => {
  const texts = {
    0: '待支付',
    1: '已支付',
    2: '已发货',
    3: '已完成',
    4: '已取消'
  }
  return texts[status] || '未知'
}

// 获取支付状态类型
const getPaymentStatusType = (status) => {
  return status === 1 ? 'success' : 'warning'
}

// 获取支付状态文本
const getPaymentStatusText = (status) => {
  return status === 1 ? '已支付' : '未支付'
}

// 格式化日期时间
const formatDateTime = (dateTime) => {
  if (!dateTime) return '-'
  return new Date(dateTime).toLocaleString()
}

onMounted(() => {
  loadOrders()
})
</script>

<style scoped>
.order-list-page {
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

.status-tabs {
  background: white;
  border-radius: 8px;
  margin-bottom: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.order-content {
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  overflow: hidden;
}

.empty-orders {
  padding: 60px 20px;
  text-align: center;
}

.order-list {
  padding: 20px;
}

.order-card {
  border: 1px solid #eee;
  border-radius: 8px;
  margin-bottom: 20px;
  overflow: hidden;
}

.order-card:last-child {
  margin-bottom: 0;
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px 20px;
  background: #f8f9fa;
  border-bottom: 1px solid #eee;
}

.order-info {
  display: flex;
  flex-direction: column;
  gap: 5px;
}

.order-no {
  font-weight: 500;
  color: #333;
}

.order-time {
  font-size: 12px;
  color: #666;
}

.order-body {
  padding: 20px;
}

.order-products {
  margin-bottom: 15px;
}

.product-item {
  display: flex;
  align-items: center;
  padding: 15px 0;
  border-bottom: 1px solid #f0f0f0;
}

.product-item:last-child {
  border-bottom: none;
}

.product-image {
  width: 80px;
  height: 100px;
  margin-right: 15px;
  flex-shrink: 0;
}

.product-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  border-radius: 4px;
  border: 1px solid #eee;
}

.product-info {
  flex: 1;
  margin-right: 20px;
}

.product-title {
  font-size: 16px;
  color: #333;
  margin-bottom: 8px;
  font-weight: 500;
}

.product-author {
  color: #666;
  font-size: 14px;
  margin-bottom: 8px;
}

.product-price {
  color: #f56c6c;
  font-size: 16px;
  font-weight: 600;
}

.product-quantity {
  color: #666;
  font-size: 14px;
}

.order-summary {
  text-align: right;
  padding-top: 15px;
  border-top: 1px solid #f0f0f0;
}

.order-items-summary {
  margin-bottom: 15px;
  text-align: left;
  background: #f8f9fa;
  padding: 12px 15px;
  border-radius: 6px;
  border: 1px solid #e4e7ed;
}

.summary-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
  font-size: 14px;
}

.summary-item:last-child {
  margin-bottom: 0;
}

.item-name {
  color: #333;
  font-weight: 500;
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.item-quantity {
  color: #666;
  font-weight: 600;
  margin-left: 10px;
}

.more-items {
  color: #909399;
  font-size: 13px;
  font-style: italic;
  text-align: center;
  padding: 8px 0 0 0;
  border-top: 1px dashed #e4e7ed;
  margin-top: 8px;
}

.total-info {
  display: flex;
  justify-content: flex-end;
  align-items: center;
  gap: 20px;
}

.total-amount {
  font-size: 18px;
  font-weight: 600;
  color: #f56c6c;
}

.order-footer {
  padding: 15px 20px;
  background: #f8f9fa;
  border-top: 1px solid #eee;
  text-align: right;
}

.order-actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}

.pagination {
  padding: 20px;
  text-align: right;
}

.order-detail {
  padding: 20px 0;
}

.order-items {
  margin-top: 20px;
}

.order-items h4 {
  color: #333;
  margin-bottom: 10px;
}

/* 支付对话框样式 */
.payment-content {
  padding: 20px 0;
}

.order-summary {
  margin-bottom: 30px;
  padding: 20px;
  background: #f8f9fa;
  border-radius: 8px;
}

.order-summary h3 {
  color: #333;
  margin-bottom: 15px;
  font-size: 16px;
}

.order-info-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
  color: #666;
}

.order-info-item.total {
  font-size: 18px;
  font-weight: 600;
  color: #333;
  border-top: 1px solid #e4e7ed;
  padding-top: 15px;
  margin-top: 15px;
}

.order-info-item .amount {
  color: #f56c6c;
  font-size: 24px;
  font-weight: 700;
}

.payment-methods {
  margin-bottom: 30px;
}

.payment-methods h3 {
  color: #333;
  margin-bottom: 15px;
  font-size: 16px;
}

.payment-radio-group {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.payment-option {
  display: flex;
  align-items: center;
  width: 100%;
  border: 1px solid #dcdfe6;
  border-radius: 8px;
  padding: 20px;
  min-height: 60px;
  transition: all 0.3s;
  cursor: pointer;
}

.payment-option :deep(.el-radio__label) {
  display: flex;
  align-items: center;
  gap: 12px;
  width: 100%;
}

.payment-option:hover {
  border-color: #409eff;
  background: #f0f9ff;
}

.payment-option.is-checked {
  border-color: #409eff;
  background: #f0f9ff;
}

.payment-option :deep(.el-radio__input) {
  margin-right: 12px;
}

.payment-item {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 16px;
  color: #333;
  flex: 1;
}

.payment-icon {
  width: 24px;
  height: 24px;
  object-fit: contain;
}

.alipay-icon, .wechat-icon {
  width: 24px;
  height: 24px;
  border-radius: 4px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: bold;
  font-size: 14px;
  color: white;
}

.alipay-icon {
  background: linear-gradient(135deg, #1677ff, #40a9ff);
}

.wechat-icon {
  background: linear-gradient(135deg, #07c160, #95de64);
}

.payment-actions {
  display: flex;
  justify-content: flex-end;
  gap: 15px;
  padding-top: 20px;
  border-top: 1px solid #e4e7ed;
}

@media (max-width: 768px) {
  .order-list-page {
    padding: 10px 0;
  }
  
  .page-container {
    padding: 0 10px;
  }
  
  .order-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }
  
  .product-item {
    flex-wrap: wrap;
    gap: 10px;
  }
  
  .product-image {
    width: 60px;
    height: 80px;
  }
  
  .product-info {
    width: 100%;
    margin-right: 0;
  }
  
  .total-info {
    flex-direction: column;
    align-items: flex-end;
    gap: 5px;
  }
  
  .order-actions {
    flex-wrap: wrap;
    justify-content: center;
  }
}
</style>