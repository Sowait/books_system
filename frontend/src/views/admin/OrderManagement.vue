<template>
  <div class="order-management">
    <div class="page-header">
      <h2>订单管理</h2>
      <div class="header-actions">
        <el-button
          type="primary"
          @click="exportOrders"
        >
          导出订单
        </el-button>
      </div>
    </div>

    <!-- 搜索和筛选 -->
    <div class="search-section">
      <el-form
        :model="searchForm"
        inline
      >
        <el-form-item label="关键词">
          <el-input
            v-model="searchForm.keyword"
            placeholder="订单号/收货人/电话"
            clearable
            style="width: 200px"
          />
        </el-form-item>
        <el-form-item label="订单状态">
          <el-select
            v-model="searchForm.status"
            placeholder="全部"
            clearable
            style="width: 120px"
          >
            <el-option
              label="待支付"
              value="0"
            />
            <el-option
              label="已支付"
              value="1"
            />
            <el-option
              label="已发货"
              value="2"
            />
            <el-option
              label="已完成"
              value="3"
            />
            <el-option
              label="已取消"
              value="4"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="支付状态">
          <el-select
            v-model="searchForm.paymentStatus"
            placeholder="全部"
            clearable
            style="width: 120px"
          >
            <el-option
              label="未支付"
              value="0"
            />
            <el-option
              label="已支付"
              value="1"
            />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button
            type="primary"
            @click="loadOrders"
          >
            搜索
          </el-button>
          <el-button @click="resetSearch">
            重置
          </el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 订单列表 -->
    <div class="order-table">
      <el-table
        v-loading="loading"
        :data="orders"
        style="width: 100%"
        @selection-change="handleSelectionChange"
      >
        <el-table-column
          type="selection"
          width="55"
        />
        <el-table-column
          prop="orderNo"
          label="订单号"
          width="180"
        />
        <el-table-column
          prop="receiverName"
          label="收货人"
          width="120"
        />
        <el-table-column
          prop="receiverPhone"
          label="联系电话"
          width="130"
        />
        <el-table-column
          prop="totalAmount"
          label="订单金额"
          width="100"
        >
          <template #default="{ row }">
            ¥{{ row.totalAmount }}
          </template>
        </el-table-column>
        <el-table-column
          prop="status"
          label="订单状态"
          width="100"
        >
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column
          prop="paymentStatus"
          label="支付状态"
          width="100"
        >
          <template #default="{ row }">
            <el-tag :type="getPaymentStatusType(row.paymentStatus)">
              {{ getPaymentStatusText(row.paymentStatus) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column
          prop="createdAt"
          label="创建时间"
          width="160"
        >
          <template #default="{ row }">
            {{ formatDateTime(row.createdAt) }}
          </template>
        </el-table-column>
        <el-table-column
          label="操作"
          width="200"
          fixed="right"
        >
          <template #default="{ row }">
            <el-button
              type="text"
              size="small"
              @click="viewOrder(row)"
            >
              查看
            </el-button>
            <el-button
              v-if="row.status === 1"
              type="text"
              size="small"
              @click="shipOrder(row)"
            >
              发货
            </el-button>
            <el-button
              v-if="row.status === 2"
              type="text"
              size="small"
              @click="completeOrder(row)"
            >
              完成
            </el-button>
            <el-button
              v-if="row.status <= 1"
              type="text"
              size="small"
              style="color: #f56c6c"
              @click="cancelOrder(row)"
            >
              取消
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination">
        <el-pagination
          v-model:current-page="pagination.current"
          v-model:page-size="pagination.size"
          :total="pagination.total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="loadOrders"
          @current-change="loadOrders"
        />
      </div>
    </div>

    <!-- 批量操作 -->
    <div
      v-if="selectedOrders.length > 0"
      class="batch-actions"
    >
      <span>已选择 {{ selectedOrders.length }} 个订单</span>
      <el-button
        type="danger"
        size="small"
        @click="batchCancel"
      >
        批量取消
      </el-button>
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
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  getManageOrders, 
  getOrderDetail, 
  shipOrder as shipOrderApi,
  completeOrder as completeOrderApi,
  cancelOrder as cancelOrderApi,
  batchCancelOrders,
  exportOrders as exportOrdersApi
} from '@/api/order'

const loading = ref(false)
const orders = ref([])
const selectedOrders = ref([])
const detailDialogVisible = ref(false)
const currentOrder = ref(null)

const searchForm = reactive({
  keyword: '',
  status: '',
  paymentStatus: ''
})

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

// 加载订单列表
const loadOrders = async () => {
  loading.value = true
  try {
    const response = await getManageOrders(
      pagination.current,
      pagination.size,
      searchForm.keyword,
      searchForm.status,
      searchForm.paymentStatus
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

// 重置搜索
const resetSearch = () => {
  searchForm.keyword = ''
  searchForm.status = ''
  searchForm.paymentStatus = ''
  pagination.current = 1
  loadOrders()
}

// 查看订单详情
const viewOrder = async (order) => {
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

// 发货
const shipOrder = async (order) => {
  try {
    await ElMessageBox.confirm('确定要发货吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    const response = await shipOrderApi(order.id)
    if (response.code === 200) {
      ElMessage.success('发货成功')
      loadOrders()
    } else {
      ElMessage.error(response.message || '发货失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('发货失败:', error)
      ElMessage.error('发货失败')
    }
  }
}

// 完成订单
const completeOrder = async (order) => {
  try {
    await ElMessageBox.confirm('确定要完成订单吗？', '提示', {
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
      console.error('完成订单失败:', error)
      ElMessage.error('操作失败')
    }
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

// 批量取消
const batchCancel = async () => {
  try {
    await ElMessageBox.confirm('确定要批量取消选中的订单吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    const orderIds = selectedOrders.value.map(order => order.id)
    const response = await batchCancelOrders(orderIds)
    if (response.code === 200) {
      ElMessage.success('批量取消成功')
      loadOrders()
    } else {
      ElMessage.error(response.message || '批量取消失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('批量取消失败:', error)
      ElMessage.error('批量取消失败')
    }
  }
}

// 导出订单
const exportOrders = async () => {
  try {
    const response = await exportOrdersApi(
      searchForm.startDate,
      searchForm.endDate,
      searchForm.status
    )
    if (response.code === 200) {
      ElMessage.success('导出成功')
      // 可以在这里处理下载链接
      window.open(response.data)
    } else {
      ElMessage.error(response.message || '导出失败')
    }
  } catch (error) {
    console.error('导出失败:', error)
    ElMessage.error('导出失败')
  }
}

// 选择变化
const handleSelectionChange = (selection) => {
  selectedOrders.value = selection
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
.order-management {
  padding: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-header h2 {
  color: #333;
  margin: 0;
}

.search-section {
  background: white;
  padding: 20px;
  border-radius: 8px;
  margin-bottom: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.order-table {
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  overflow: hidden;
}

.pagination {
  padding: 20px;
  text-align: right;
}

.batch-actions {
  position: fixed;
  bottom: 20px;
  left: 50%;
  transform: translateX(-50%);
  background: white;
  padding: 10px 20px;
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  display: flex;
  align-items: center;
  gap: 10px;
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
</style>