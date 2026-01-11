<template>
  <div class="book-management">
    <div class="page-header">
      <h1>图书管理</h1>
      <div class="header-actions">
        <el-button
          type="primary"
          @click="showCreateDialog = true"
        >
          <el-icon><Plus /></el-icon>
          添加图书
        </el-button>
        <el-input
          v-model="searchKeyword"
          placeholder="搜索图书名称或作者"
          style="width: 300px"
          @keyup.enter="loadBooks"
        >
          <template #append>
            <el-button @click="loadBooks">
              <el-icon><Search /></el-icon>
            </el-button>
          </template>
        </el-input>
      </div>
    </div>

    <div class="book-table">
      <el-table
        v-loading="loading"
        :data="books"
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
          label="书名"
          min-width="200"
          show-overflow-tooltip
        />
        <el-table-column
          prop="author"
          label="作者"
          min-width="120"
        />
        <el-table-column
          prop="publisher"
          label="出版社"
          min-width="150"
        />
        <el-table-column
          prop="price"
          label="价格"
          width="100"
        >
          <template #default="{ row }">
            ¥{{ row.price }}
          </template>
        </el-table-column>
        <el-table-column
          prop="ageRange"
          label="年龄段"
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
          width="250"
          fixed="right"
        >
          <template #default="{ row }">
            <el-button
              type="primary"
              size="small"
              @click="handleEditBook(row)"
            >
              编辑
            </el-button>
            <el-button
              v-if="row.status === 0"
              type="success"
              size="small"
              @click="handleApproveBook(row)"
            >
              审核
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
              @click="handleDeleteBook(row)"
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

    <!-- 创建/编辑图书对话框 -->
    <el-dialog
      v-model="showCreateDialog"
      :title="isEdit ? '编辑图书' : '添加图书'"
      width="600px"
      @close="resetBookForm"
    >
      <el-form
        ref="bookFormRef"
        :model="bookForm"
        :rules="bookRules"
        label-width="100px"
      >
        <el-form-item
          label="书名"
          prop="title"
        >
          <el-input v-model="bookForm.title" />
        </el-form-item>
        <el-form-item
          label="副标题"
          prop="subtitle"
        >
          <el-input v-model="bookForm.subtitle" />
        </el-form-item>
        <el-form-item
          label="作者"
          prop="author"
        >
          <el-input v-model="bookForm.author" />
        </el-form-item>
        <el-form-item
          label="出版社"
          prop="publisher"
        >
          <el-input v-model="bookForm.publisher" />
        </el-form-item>
        <el-form-item
          label="价格"
          prop="price"
        >
          <el-input-number
            v-model="bookForm.price"
            :precision="2"
            :min="0"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item
          label="页数"
          prop="pageCount"
        >
          <el-input-number
            v-model="bookForm.pageCount"
            :min="1"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item
          label="年龄段"
          prop="ageRange"
        >
          <el-select
            v-model="bookForm.ageRange"
            style="width: 100%"
          >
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
        </el-form-item>
        <el-form-item
          label="语言"
          prop="language"
        >
          <el-input
            v-model="bookForm.language"
            placeholder="如：中文、英文"
          />
        </el-form-item>
        <el-form-item
          label="封面图片"
          prop="coverImage"
        >
          <el-input
            v-model="bookForm.coverImage"
            placeholder="图片URL"
          />
        </el-form-item>
        <el-form-item
          label="图书描述"
          prop="description"
        >
          <el-input
            v-model="bookForm.description"
            type="textarea"
            :rows="4"
            placeholder="请输入图书描述..."
          />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="showCreateDialog = false">取消</el-button>
          <el-button
            type="primary"
            :loading="saveLoading"
            @click="handleSaveBook"
          >
            保存
          </el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search } from '@element-plus/icons-vue'
import { getBookList, createBook, updateBook, updateBookStatus, deleteBook } from '@/api/book'

const loading = ref(false)
const books = ref([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(20)
const searchKeyword = ref('')

const showCreateDialog = ref(false)
const isEdit = ref(false)
const saveLoading = ref(false)
const bookFormRef = ref()

const bookForm = reactive({
  id: null,
  title: '',
  subtitle: '',
  author: '',
  publisher: '',
  isbn: '',
  price: 0,
  pageCount: 0,
  ageRange: '',
  language: '',
  coverImage: '',
  description: ''
})

const bookRules = {
  title: [
    { required: true, message: '请输入书名', trigger: 'blur' }
  ],
  author: [
    { required: true, message: '请输入作者', trigger: 'blur' }
  ],
  price: [
    { required: true, message: '请输入价格', trigger: 'blur' }
  ],
  ageRange: [
    { required: true, message: '请选择年龄段', trigger: 'change' }
  ]
}

const loadBooks = async () => {
  loading.value = true
  try {
    const params = {
      current: currentPage.value,
      size: pageSize.value,
      keyword: searchKeyword.value || undefined
      // 注意：不传status参数，这样会显示所有状态的图书
    }
    
    console.log('图书管理页面调用API参数:', params)
    
    const response = await getBookList(params)
    
    console.log('图书管理页面API响应:', response)
    
    if (response.code === 200) {
      books.value = response.data.records
      total.value = response.data.total
    } else {
      ElMessage.error(response.message || '加载图书列表失败')
    }
  } catch (error) {
    console.error('加载图书列表失败:', error)
    ElMessage.error('加载图书列表失败')
  } finally {
    loading.value = false
  }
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

const handleEditBook = (book) => {
  Object.assign(bookForm, book)
  isEdit.value = true
  showCreateDialog.value = true
}

const handleSaveBook = async () => {
  if (!bookFormRef.value) return
  
  try {
    await bookFormRef.value.validate()
    
    saveLoading.value = true
    
    let response
    if (isEdit.value) {
      response = await updateBook(bookForm)
    } else {
      response = await createBook(bookForm)
    }
    
    if (response.code === 200) {
      ElMessage.success(isEdit.value ? '图书更新成功' : '图书创建成功')
      showCreateDialog.value = false
      loadBooks()
    } else {
      ElMessage.error(response.message || '保存失败')
    }
  } catch (error) {
    console.error('保存图书失败:', error)
    ElMessage.error('保存失败')
  } finally {
    saveLoading.value = false
  }
}

const handleApproveBook = async (book) => {
  try {
    await ElMessageBox.confirm(
      `确定要审核通过图书 "${book.title}" 吗？`,
      '提示',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    const response = await updateBookStatus(book.id, 1)
    
    if (response.code === 200) {
      ElMessage.success('图书审核通过')
      loadBooks()
    } else {
      ElMessage.error(response.message || '审核失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('审核图书失败:', error)
      ElMessage.error('审核失败')
    }
  }
}

const handleToggleStatus = async (book) => {
  const action = book.status === 1 ? '下架' : '上架'
  
  try {
    await ElMessageBox.confirm(
      `确定要${action}图书 "${book.title}" 吗？`,
      '提示',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    const newStatus = book.status === 1 ? 2 : 1
    const response = await updateBookStatus(book.id, newStatus)
    
    if (response.code === 200) {
      ElMessage.success(`图书${action}成功`)
      loadBooks()
    } else {
      ElMessage.error(response.message || `${action}失败`)
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error(`${action}图书失败:`, error)
      ElMessage.error(`${action}失败`)
    }
  }
}

const handleDeleteBook = async (book) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除图书 "${book.title}" 吗？此操作不可恢复！`,
      '警告',
      {
        confirmButtonText: '确定删除',
        cancelButtonText: '取消',
        type: 'error'
      }
    )
    
    const response = await deleteBook(book.id)
    
    if (response.code === 200) {
      ElMessage.success('图书删除成功')
      loadBooks()
    } else {
      ElMessage.error(response.message || '删除失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除图书失败:', error)
      ElMessage.error('删除失败')
    }
  }
}

const resetBookForm = () => {
  Object.assign(bookForm, {
    id: null,
    title: '',
    subtitle: '',
    author: '',
    publisher: '',
    isbn: '',
    price: 0,
    pageCount: 0,
    ageRange: '',
    language: '',
    coverImage: '',
    description: ''
  })
  isEdit.value = false
}

const getStatusText = (status) => {
  const statusMap = {
    0: '待审核',
    1: '已发布',
    2: '已下架'
  }
  return statusMap[status] || '未知'
}

const getStatusTagType = (status) => {
  const typeMap = {
    0: 'warning',
    1: 'success',
    2: 'info'
  }
  return typeMap[status] || 'info'
}

const formatDate = (dateString) => {
  if (!dateString) return '-'
  return new Date(dateString).toLocaleString('zh-CN')
}

onMounted(() => {
  loadBooks()
})
</script>

<style scoped>
.book-management {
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

.book-table {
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