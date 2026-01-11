<template>
  <div class="recommendation-management">
    <div class="page-header">
      <h1>书单管理</h1>
      <div class="header-actions">
        <el-button
          type="primary"
          @click="handleCreate"
        >
          <el-icon><Plus /></el-icon>
          创建书单
        </el-button>
        <el-select
          v-model="statusFilter"
          placeholder="筛选状态"
          style="width: 120px"
          clearable
          @change="loadRecommendations"
        >
          <el-option
            label="全部"
            :value="null"
          />
          <el-option
            label="上架"
            :value="1"
          />
          <el-option
            label="下架"
            :value="0"
          />
          <el-option
            label="已删除"
            :value="2"
          />
        </el-select>
        <el-input
          v-model="searchKeyword"
          placeholder="搜索书单标题或描述"
          style="width: 300px"
          @keyup.enter="loadRecommendations"
        >
          <template #append>
            <el-button @click="loadRecommendations">
              <el-icon><Search /></el-icon>
            </el-button>
          </template>
        </el-input>
      </div>
    </div>

    <div class="recommendation-table">
      <el-table
        v-loading="loading"
        :data="recommendations"
        stripe
        style="width: 100%"
      >
        <el-table-column
          prop="id"
          label="ID"
          width="80"
        />
        <el-table-column
          prop="title"
          label="书单标题"
          min-width="200"
          show-overflow-tooltip
        />
        <el-table-column
          prop="creatorName"
          label="创建者"
          min-width="120"
        />
        <el-table-column
          prop="viewCount"
          label="浏览量"
          width="100"
        />
        <el-table-column
          prop="likeCount"
          label="点赞数"
          width="100"
        />
        <el-table-column
          prop="status"
          label="状态"
          width="100"
        >
          <template #default="{ row }">
            <el-tag :type="getStatusTagType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column
          prop="createdAt"
          label="创建时间"
          width="180"
        >
          <template #default="{ row }">
            {{ formatDate(row.createdAt) }}
          </template>
        </el-table-column>
        <el-table-column
          label="操作"
          width="280"
          fixed="right"
        >
          <template #default="{ row }">
            <el-button
              type="info"
              size="small"
              @click="handleView(row)"
            >
              查看
            </el-button>
            <el-button
              type="primary"
              size="small"
              @click="handleEdit(row)"
            >
              编辑
            </el-button>
            <el-button
              :type="row.status === 1 ? 'warning' : 'success'"
              size="small"
              @click="handleToggleStatus(row)"
            >
              {{ row.status === 1 ? '下架' : '上架' }}
            </el-button>
            <el-button
              type="danger"
              size="small"
              @click="handleDelete(row)"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-container">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </div>

    <!-- 创建/编辑书单对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="800px"
      @close="resetForm"
    >
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="100px"
      >
        <el-form-item
          label="书单标题"
          prop="title"
        >
          <el-input
            v-model="form.title"
            placeholder="请输入书单标题"
          />
        </el-form-item>
        <el-form-item
          label="书单描述"
          prop="description"
        >
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="4"
            placeholder="请输入书单描述"
          />
        </el-form-item>
        <el-form-item
          label="封面图片"
          prop="coverImage"
        >
          <el-input
            v-model="form.coverImage"
            placeholder="请输入封面图片URL"
          />
        </el-form-item>
        <el-form-item
          label="状态"
          prop="status"
        >
          <el-radio-group v-model="form.status">
            <el-radio :label="1">
              上架
            </el-radio>
            <el-radio :label="0">
              下架
            </el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button
            type="primary"
            :loading="submitting"
            @click="handleSubmit"
          >
            {{ isEdit ? '更新' : '创建' }}
          </el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Plus } from '@element-plus/icons-vue'
import { useRouter } from 'vue-router'
import { 
  getRecommendationLists,
  createRecommendationList,
  updateRecommendationList,
  updateRecommendationStatus,
  deleteRecommendationList
} from '@/api/recommendation'

const router = useRouter()

const loading = ref(false)
const submitting = ref(false)
const recommendations = ref([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(20)
const searchKeyword = ref('')
const statusFilter = ref(null) // 状态筛选，可以为null表示全部

// 对话框相关
const dialogVisible = ref(false)
const dialogTitle = ref('')
const isEdit = ref(false)
const formRef = ref()

// 表单数据
const form = reactive({
  id: null,
  title: '',
  description: '',
  coverImage: '',
  status: 1
})

// 表单验证规则
const rules = {
  title: [
    { required: true, message: '请输入书单标题', trigger: 'blur' },
    { min: 1, max: 100, message: '标题长度在 1 到 100 个字符', trigger: 'blur' }
  ],
  description: [
    { required: true, message: '请输入书单描述', trigger: 'blur' },
    { min: 1, max: 500, message: '描述长度在 1 到 500 个字符', trigger: 'blur' }
  ]
}

const loadRecommendations = async () => {
  loading.value = true
  try {
    // 书单管理：不传status参数，让后端查询全部状态
    const response = await getRecommendationLists(
      currentPage.value,
      pageSize.value,
      searchKeyword.value || undefined,
      null,
      null, // 书单管理不传status，查询全部
      true  // 管理员模式
    )
    
    // 如果前端有状态筛选，过滤结果
    let filteredRecords = response.data.records
    if (statusFilter.value !== null) {
      filteredRecords = response.data.records.filter(item => item.status === statusFilter.value)
    }
    
    recommendations.value = filteredRecords
    total.value = statusFilter.value !== null ? filteredRecords.length : response.data.total
    
    console.log('书单管理页面API响应:', response)
    
    if (response.code !== 200) {
      ElMessage.error(response.message || '加载书单列表失败')
    }
  } catch (error) {
    console.error('加载书单列表失败:', error)
    ElMessage.error('加载书单列表失败')
  } finally {
    loading.value = false
  }
}

const handleSizeChange = (size) => {
  pageSize.value = size
  currentPage.value = 1
  loadRecommendations()
}

const handleCurrentChange = (page) => {
  currentPage.value = page
  loadRecommendations()
}

const handleCreate = () => {
  dialogTitle.value = '创建书单'
  isEdit.value = false
  dialogVisible.value = true
}

const handleEdit = (row) => {
  dialogTitle.value = '编辑书单'
  isEdit.value = true
  Object.assign(form, {
    id: row.id,
    title: row.title,
    description: row.description,
    coverImage: row.coverImage || '',
    status: row.status
  })
  dialogVisible.value = true
}

const handleView = (recommendation) => {
  router.push(`/recommendation/${recommendation.id}`)
}

const handleSubmit = async () => {
  if (!formRef.value) return
  
  try {
    await formRef.value.validate()
    submitting.value = true
    
    const response = isEdit.value 
      ? await updateRecommendationList(form.id, form)
      : await createRecommendationList(form)
    
    if (response.code === 200) {
      ElMessage.success(isEdit.value ? '更新成功' : '创建成功')
      dialogVisible.value = false
      loadRecommendations()
    } else {
      ElMessage.error(response.message || (isEdit.value ? '更新失败' : '创建失败'))
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('提交失败:', error)
      ElMessage.error('操作失败')
    }
  } finally {
    submitting.value = false
  }
}

const resetForm = () => {
  if (formRef.value) {
    formRef.value.resetFields()
  }
  Object.assign(form, {
    id: null,
    title: '',
    description: '',
    coverImage: '',
    status: 1
  })
}

const handleToggleStatus = async (recommendation) => {
  const action = recommendation.status === 1 ? '下架' : '上架'
  
  try {
    await ElMessageBox.confirm(
      `确定要${action}书单"${recommendation.title}"吗？`,
      '提示',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    const newStatus = recommendation.status === 1 ? 0 : 1
    const response = await updateRecommendationStatus(recommendation.id, newStatus)
    
    if (response.code === 200) {
      ElMessage.success(`书单${action}成功`)
      loadRecommendations()
    } else {
      ElMessage.error(response.message || `${action}失败`)
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error(`${action}书单失败:`, error)
      ElMessage.error(`${action}失败`)
    }
  }
}

const handleDelete = async (recommendation) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除书单"${recommendation.title}"吗？此操作不可恢复！`,
      '警告',
      {
        confirmButtonText: '确定删除',
        cancelButtonText: '取消',
        type: 'error'
      }
    )
    
    const response = await deleteRecommendationList(recommendation.id)
    
    if (response.code === 200) {
      ElMessage.success('书单删除成功')
      loadRecommendations()
    } else {
      ElMessage.error(response.message || '删除失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除书单失败:', error)
      ElMessage.error('删除失败')
    }
  }
}

const getStatusText = (status) => {
  const statusMap = {
    0: '已下架',
    1: '正常',
    2: '已删除'
  }
  return statusMap[status] || '未知'
}

const getStatusTagType = (status) => {
  const typeMap = {
    0: 'warning',
    1: 'success',
    2: 'danger'
  }
  return typeMap[status] || 'info'
}

const formatDate = (dateString) => {
  if (!dateString) return '-'
  return new Date(dateString).toLocaleString('zh-CN')
}

onMounted(() => {
  loadRecommendations()
})
</script>

<style scoped>
.recommendation-management {
  background: white;
  border-radius: 8px;
  padding: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-header h1 {
  color: #333;
  font-size: 24px;
  margin: 0;
}

.header-actions {
  display: flex;
  gap: 15px;
  align-items: center;
}

.recommendation-table {
  margin-bottom: 20px;
}

.pagination-container {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}

@media (max-width: 768px) {
  .page-header {
    flex-direction: column;
    gap: 15px;
    align-items: stretch;
  }
  
  .header-actions {
    flex-direction: column;
    gap: 10px;
  }
  
  .header-actions .el-input {
    width: 100% !important;
  }
}
</style>