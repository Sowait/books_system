<template>
  <div class="parent-management">
    <div class="management-header">
      <h2>子女账户管理</h2>
      <el-button type="primary" @click="showAddDialog = true">
        添加子账户
      </el-button>
    </div>

    <!-- 子账户列表 -->
    <div class="children-list" v-loading="loading">
      <div v-if="children.length === 0" class="empty-children">
        <el-empty description="暂无子账户">
          <el-button type="primary" @click="showAddDialog = true">
            添加第一个子账户
          </el-button>
        </el-empty>
      </div>

      <div v-else class="children-cards">
        <div v-for="child in children" :key="child.id" class="child-card">
          <div class="child-avatar">
            <img :src="child.avatar || '/default-avatar.jpg'" :alt="child.username" />
          </div>
          
          <div class="child-info">
            <h4 class="child-name">{{ child.username }}</h4>
            <p class="child-age">年龄段：{{ child.ageRange || '未设置' }}</p>
            <p class="child-status">
              状态：
              <el-tag :type="child.status === 1 ? 'success' : 'danger'">
                {{ child.status === 1 ? '正常' : '禁用' }}
              </el-tag>
            </p>
            <p class="child-created">创建时间：{{ formatDate(child.createdAt) }}</p>
          </div>
          
          <div class="child-actions">
            <el-button type="text" size="small" @click="viewChildStats(child)">
              查看统计
            </el-button>
            <el-button type="text" size="small" @click="editChild(child)">
              编辑
            </el-button>
            <el-button type="text" size="small" @click="setReadingLimit(child)">
              阅读限制
            </el-button>
            <el-button 
              type="text" 
              size="small" 
              @click="toggleChildStatus(child)"
              :style="{ color: child.status === 1 ? '#f56c6c' : '#67c23a' }"
            >
              {{ child.status === 1 ? '禁用' : '启用' }}
            </el-button>
            <el-button 
              type="text" 
              size="small" 
              style="color: #f56c6c"
              @click="deleteChild(child)"
            >
              删除
            </el-button>
          </div>
        </div>
      </div>
    </div>

    <!-- 添加子账户对话框 -->
    <el-dialog
      v-model="showAddDialog"
      title="添加子账户"
      width="500px"
    >
      <el-form
        ref="addFormRef"
        :model="addForm"
        :rules="addFormRules"
        label-width="80px"
      >
        <el-form-item label="用户名" prop="username">
          <el-input v-model="addForm.username" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="addForm.email" placeholder="请输入邮箱（可选）" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="addForm.phone" placeholder="请输入手机号（可选）" />
        </el-form-item>
        <el-form-item label="年龄段" prop="ageRange">
          <el-select v-model="addForm.ageRange" placeholder="请选择年龄段">
            <el-option label="3-5岁" value="3-5" />
            <el-option label="6-8岁" value="6-8" />
            <el-option label="9-12岁" value="9-12" />
            <el-option label="13-15岁" value="13-15" />
          </el-select>
        </el-form-item>
      </el-form>
      
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="showAddDialog = false">取消</el-button>
          <el-button type="primary" @click="addChild" :loading="addLoading">
            确定
          </el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 编辑子账户对话框 -->
    <el-dialog
      v-model="showEditDialog"
      title="编辑子账户"
      width="500px"
    >
      <el-form
        ref="editFormRef"
        :model="editForm"
        :rules="editFormRules"
        label-width="80px"
      >
        <el-form-item label="用户名" prop="username">
          <el-input v-model="editForm.username" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="editForm.email" placeholder="请输入邮箱（可选）" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="editForm.phone" placeholder="请输入手机号（可选）" />
        </el-form-item>
        <el-form-item label="年龄段" prop="ageRange">
          <el-select v-model="editForm.ageRange" placeholder="请选择年龄段">
            <el-option label="3-5岁" value="3-5" />
            <el-option label="6-8岁" value="6-8" />
            <el-option label="9-12岁" value="9-12" />
            <el-option label="13-15岁" value="13-15" />
          </el-select>
        </el-form-item>
      </el-form>
      
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="showEditDialog = false">取消</el-button>
          <el-button type="primary" @click="updateChild" :loading="editLoading">
            确定
          </el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 子账户统计对话框 -->
    <el-dialog
      v-model="showStatsDialog"
      title="子账户统计"
      width="600px"
    >
      <div v-if="currentChildStats" class="child-stats">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="用户名">{{ currentChildStats.username }}</el-descriptions-item>
          <el-descriptions-item label="年龄段">{{ currentChildStats.ageRange || '未设置' }}</el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="currentChildStats.status === 1 ? 'success' : 'danger'">
              {{ currentChildStats.status === 1 ? '正常' : '禁用' }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="注册时间">{{ formatDate(currentChildStats.createdAt) }}</el-descriptions-item>
        </el-descriptions>
        
        <div class="stats-content" style="margin-top: 20px;">
          <h4>阅读统计</h4>
          <el-row :gutter="20">
            <el-col :span="8">
              <el-statistic title="阅读时长" :value="120" suffix="分钟" />
            </el-col>
            <el-col :span="8">
              <el-statistic title="收藏图书" :value="15" suffix="本" />
            </el-col>
            <el-col :span="8">
              <el-statistic title="发表评论" :value="8" suffix="条" />
            </el-col>
          </el-row>
        </div>
      </div>
    </el-dialog>

    <!-- 阅读限制对话框 -->
    <el-dialog
      v-model="showLimitDialog"
      title="设置阅读时长限制"
      width="400px"
    >
      <el-form :model="limitForm" label-width="100px">
        <el-form-item label="每日限制">
          <el-input-number
            v-model="limitForm.dailyLimit"
            :min="0"
            :max="480"
            :step="30"
            controls-position="right"
          />
          <span style="margin-left: 10px;">分钟</span>
        </el-form-item>
        <el-form-item label="启用限制">
          <el-switch v-model="limitForm.enabled" />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="showLimitDialog = false">取消</el-button>
          <el-button type="primary" @click="saveReadingLimit">
            确定
          </el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '@/store/user'
import { 
  getChildren, 
  addChild as addChildApi,
  updateChild as updateChildApi,
  deleteChild as deleteChildApi,
  updateChildStatus as updateChildStatusApi,
  getChildStats,
  setReadingTimeLimit
} from '@/api/user'

const userStore = useUserStore()

const loading = ref(false)
const children = ref([])
const showAddDialog = ref(false)
const showEditDialog = ref(false)
const showStatsDialog = ref(false)
const showLimitDialog = ref(false)
const addLoading = ref(false)
const editLoading = ref(false)
const currentChild = ref(null)
const currentChildStats = ref(null)

const addFormRef = ref()
const editFormRef = ref()

const addForm = reactive({
  username: '',
  email: '',
  phone: '',
  ageRange: ''
})

const editForm = reactive({
  id: null,
  username: '',
  email: '',
  phone: '',
  ageRange: ''
})

const limitForm = reactive({
  dailyLimit: 120,
  enabled: true
})

const addFormRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度在 3 到 20 个字符', trigger: 'blur' }
  ],
  ageRange: [
    { required: true, message: '请选择年龄段', trigger: 'change' }
  ]
}

const editFormRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度在 3 到 20 个字符', trigger: 'blur' }
  ],
  ageRange: [
    { required: true, message: '请选择年龄段', trigger: 'change' }
  ]
}

// 加载子账户列表
const loadChildren = async () => {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    return
  }
  
  loading.value = true
  try {
    const response = await getChildren(userStore.userInfo.id)
    if (response.code === 200) {
      children.value = response.data
    }
  } catch (error) {
    console.error('加载子账户失败:', error)
    ElMessage.error('加载子账户失败')
  } finally {
    loading.value = false
  }
}

// 添加子账户
const addChild = async () => {
  if (!addFormRef.value) return
  
  try {
    await addFormRef.value.validate()
    addLoading.value = true
    
    const childData = {
      ...addForm,
      parentId: userStore.userInfo.id
    }
    
    const response = await addChildApi(childData)
    if (response.code === 200) {
      ElMessage.success(`子账户创建成功，初始密码：${response.data}`)
      showAddDialog.value = false
      resetAddForm()
      await loadChildren()
    } else {
      ElMessage.error(response.message || '添加子账户失败')
    }
  } catch (error) {
    if (error !== 'validation failed') {
      console.error('添加子账户失败:', error)
      ElMessage.error('添加子账户失败')
    }
  } finally {
    addLoading.value = false
  }
}

// 编辑子账户
const editChild = (child) => {
  editForm.id = child.id
  editForm.username = child.username
  editForm.email = child.email
  editForm.phone = child.phone
  editForm.ageRange = child.ageRange
  showEditDialog.value = true
}

// 更新子账户
const updateChild = async () => {
  if (!editFormRef.value) return
  
  try {
    await editFormRef.value.validate()
    editLoading.value = true
    
    const response = await updateChildApi(editForm)
    if (response.code === 200) {
      ElMessage.success('子账户更新成功')
      showEditDialog.value = false
      await loadChildren()
    } else {
      ElMessage.error(response.message || '更新子账户失败')
    }
  } catch (error) {
    if (error !== 'validation failed') {
      console.error('更新子账户失败:', error)
      ElMessage.error('更新子账户失败')
    }
  } finally {
    editLoading.value = false
  }
}

// 删除子账户
const deleteChild = async (child) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除子账户 "${child.username}" 吗？此操作不可恢复。`,
      '提示',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    const response = await deleteChildApi(child.id)
    if (response.code === 200) {
      ElMessage.success('子账户删除成功')
      await loadChildren()
    } else {
      ElMessage.error(response.message || '删除子账户失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除子账户失败:', error)
      ElMessage.error('删除子账户失败')
    }
  }
}

// 切换子账户状态
const toggleChildStatus = async (child) => {
  const newStatus = child.status === 1 ? 0 : 1
  const action = newStatus === 1 ? '启用' : '禁用'
  
  try {
    await ElMessageBox.confirm(
      `确定要${action}子账户 "${child.username}" 吗？`,
      '提示',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    const response = await updateChildStatusApi(child.id, newStatus)
    if (response.code === 200) {
      ElMessage.success(`${action}成功`)
      await loadChildren()
    } else {
      ElMessage.error(response.message || `${action}失败`)
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error(`${action}子账户失败:`, error)
      ElMessage.error(`${action}子账户失败`)
    }
  }
}

// 查看子账户统计
const viewChildStats = async (child) => {
  try {
    const response = await getChildStats(child.id)
    if (response.code === 200) {
      currentChildStats.value = response.data
      showStatsDialog.value = true
    } else {
      ElMessage.error(response.message || '获取统计信息失败')
    }
  } catch (error) {
    console.error('获取统计信息失败:', error)
    ElMessage.error('获取统计信息失败')
  }
}

// 设置阅读限制
const setReadingLimit = (child) => {
  currentChild.value = child
  limitForm.dailyLimit = 120
  limitForm.enabled = true
  showLimitDialog.value = true
}

// 保存阅读限制
const saveReadingLimit = async () => {
  if (!currentChild.value) return
  
  try {
    const response = await setReadingTimeLimit(
      currentChild.value.id,
      limitForm.enabled ? limitForm.dailyLimit : 0
    )
    if (response.code === 200) {
      ElMessage.success('阅读限制设置成功')
      showLimitDialog.value = false
    } else {
      ElMessage.error(response.message || '设置失败')
    }
  } catch (error) {
    console.error('设置阅读限制失败:', error)
    ElMessage.error('设置阅读限制失败')
  }
}

// 重置添加表单
const resetAddForm = () => {
  addForm.username = ''
  addForm.email = ''
  addForm.phone = ''
  addForm.ageRange = ''
}

// 格式化日期
const formatDate = (date) => {
  if (!date) return '-'
  return new Date(date).toLocaleDateString()
}

onMounted(() => {
  loadChildren()
})
</script>

<style scoped>
.parent-management {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.management-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 1px solid #eee;
}

.management-header h2 {
  color: #333;
  margin: 0;
}

.children-list {
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  overflow: hidden;
}

.empty-children {
  padding: 60px 20px;
  text-align: center;
}

.children-cards {
  padding: 20px;
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(350px, 1fr));
  gap: 20px;
}

.child-card {
  display: flex;
  align-items: center;
  padding: 20px;
  border: 1px solid #eee;
  border-radius: 8px;
  background: white;
  transition: box-shadow 0.3s;
}

.child-card:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.child-avatar {
  width: 60px;
  height: 60px;
  margin-right: 15px;
  flex-shrink: 0;
}

.child-avatar img {
  width: 100%;
  height: 100%;
  border-radius: 50%;
  object-fit: cover;
  border: 2px solid #f0f0f0;
}

.child-info {
  flex: 1;
  margin-right: 15px;
}

.child-name {
  font-size: 16px;
  color: #333;
  margin-bottom: 8px;
  font-weight: 500;
}

.child-age,
.child-status,
.child-created {
  color: #666;
  font-size: 14px;
  margin-bottom: 4px;
}

.child-actions {
  display: flex;
  flex-direction: column;
  gap: 8px;
  align-items: flex-end;
}

.child-stats {
  padding: 20px 0;
}

.stats-content h4 {
  color: #333;
  margin-bottom: 15px;
}

@media (max-width: 768px) {
  .parent-management {
    padding: 10px;
  }
  
  .management-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 15px;
  }
  
  .children-cards {
    grid-template-columns: 1fr;
    gap: 15px;
    padding: 15px;
  }
  
  .child-card {
    flex-direction: column;
    text-align: center;
  }
  
  .child-avatar {
    margin-right: 0;
    margin-bottom: 15px;
  }
  
  .child-info {
    margin-right: 0;
    margin-bottom: 15px;
  }
  
  .child-actions {
    flex-direction: row;
    justify-content: center;
    align-items: center;
    flex-wrap: wrap;
  }
}
</style>