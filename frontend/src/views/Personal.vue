<template>
  <div class="personal-container">
    <div class="page-container">
      <div class="personal-header">
        <div class="user-avatar">
          <img
            :src="userStore.userInfo.avatar || '/default-avatar.jpg'"
            :alt="userStore.userInfo.username"
          >
        </div>
        <div class="user-info">
          <h2>{{ userStore.userInfo.username }}</h2>
          <p class="user-role">
            {{ getRoleText(userStore.userInfo.role) }}
          </p>
          <p class="user-email">
            {{ userStore.userInfo.email }}
          </p>
        </div>
        <div class="user-actions">
          <el-button
            type="primary"
            @click="showEditDialog = true"
          >
            <el-icon><Edit /></el-icon>
            编辑资料
          </el-button>
          <el-button @click="handleLogout">
            <el-icon><SwitchButton /></el-icon>
            退出登录
          </el-button>
        </div>
      </div>
      <div
        v-if="userStore.isAdmin"
        class="personal-content"
      >
        <div class="profile-section">
          <div class="section-header">
            <h3>个人信息</h3>
          </div>
          <div class="info-item">
            <label>用户名：</label>
            <span>{{ userStore.userInfo.username }}</span>
          </div>
          <div class="info-item">
            <label>邮箱：</label>
            <span>{{ userStore.userInfo.email || '未设置' }}</span>
          </div>
          <div class="info-item">
            <label>手机号：</label>
            <span>{{ userStore.userInfo.phone || '未设置' }}</span>
          </div>
          <div class="info-item">
            <label>角色：</label>
            <span>{{ getRoleText(userStore.userInfo.role) }}</span>
          </div>
          <div class="info-item">
            <label>注册时间：</label>
            <span>{{ formatDate(userStore.userInfo.createdAt) }}</span>
          </div>
        </div>
      </div>
      
      <div
        v-else
        class="personal-content"
      >
        <!-- 普通用户只显示个人信息 -->
        <div class="profile-section">
          <div class="info-item">
            <label>用户名：</label>
            <span>{{ userStore.userInfo.username }}</span>
          </div>
          <div class="info-item">
            <label>邮箱：</label>
            <span>{{ userStore.userInfo.email || '未设置' }}</span>
          </div>
          <div class="info-item">
            <label>手机号：</label>
            <span>{{ userStore.userInfo.phone || '未设置' }}</span>
          </div>
          <div class="info-item">
            <label>角色：</label>
            <span>{{ getRoleText(userStore.userInfo.role) }}</span>
          </div>
          <div
            v-if="userStore.userInfo.ageRange"
            class="info-item"
          >
            <label>年龄段：</label>
            <span>{{ userStore.userInfo.ageRange }}</span>
          </div>
          <div class="info-item">
            <label>注册时间：</label>
            <span>{{ formatDate(userStore.userInfo.createdAt) }}</span>
          </div>
        </div>
      </div>
    </div>

    <!-- 编辑资料对话框 -->
    <el-dialog
      v-model="showEditDialog"
      title="编辑个人资料"
      width="500px"
      @close="resetEditForm"
    >
      <el-form
        ref="editFormRef"
        :model="editForm"
        :rules="editRules"
        label-width="80px"
      >
        <el-form-item
          label="邮箱"
          prop="email"
        >
          <el-input
            v-model="editForm.email"
            placeholder="请输入邮箱"
          />
        </el-form-item>
        <el-form-item
          label="手机号"
          prop="phone"
        >
          <el-input
            v-model="editForm.phone"
            placeholder="请输入手机号"
          />
        </el-form-item>
        <el-form-item
          label="头像"
          prop="avatar"
        >
          <el-input
            v-model="editForm.avatar"
            placeholder="请输入头像URL"
          />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="showEditDialog = false">取消</el-button>
          <el-button
            type="primary"
            :loading="updateLoading"
            @click="handleUpdateProfile"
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
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Edit, SwitchButton } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'
import { updateUser } from '@/api/user'

const router = useRouter()
const userStore = useUserStore()

const activeTab = ref('profile')
const showEditDialog = ref(false)
const updateLoading = ref(false)
const editFormRef = ref()

const editForm = reactive({
  email: '',
  phone: '',
  avatar: ''
})

const editRules = {
  email: [
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ],
  phone: [
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号格式', trigger: 'blur' }
  ]
}

const getRoleText = (role) => {
  const roleMap = {
    'CHILD': '儿童用户',
    'PARENT': '家长',
    'RECOMMENDER': '推荐者',
    'ADMIN': '管理员'
  }
  return roleMap[role] || role
}

const formatDate = (dateString) => {
  if (!dateString) return '未知'
  return new Date(dateString).toLocaleDateString('zh-CN')
}

const resetEditForm = () => {
  editForm.email = userStore.userInfo.email || ''
  editForm.phone = userStore.userInfo.phone || ''
  editForm.avatar = userStore.userInfo.avatar || ''
}

const handleUpdateProfile = async () => {
  if (!editFormRef.value) return
  
  try {
    await editFormRef.value.validate()
    
    updateLoading.value = true
    
    const updateData = {
      id: userStore.userInfo.id,
      ...editForm
    }
    
    const response = await updateUser(updateData)
    
    if (response.code === 200) {
      // 更新本地用户信息
      const updatedUserInfo = { ...userStore.userInfo, ...editForm }
      userStore.setUserInfo(updatedUserInfo)
      
      ElMessage.success('个人资料更新成功')
      showEditDialog.value = false
    } else {
      ElMessage.error(response.message || '更新失败')
    }
  } catch (error) {
    console.error('更新个人资料失败:', error)
    ElMessage.error('更新失败，请重试')
  } finally {
    updateLoading.value = false
  }
}

const handleLogout = async () => {
  try {
    await ElMessageBox.confirm(
      '确定要退出登录吗？',
      '提示',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    userStore.logout()
    ElMessage.success('已退出登录')
    router.push('/login')
  } catch (error) {
    // 用户取消操作
  }
}

onMounted(() => {
  resetEditForm()
})
</script>

<style scoped>
.personal-container {
  min-height: 100vh;
  background: #f5f5f5;
  padding: 20px 0;
}

.personal-header {
  background: white;
  border-radius: 12px;
  padding: 30px;
  margin-bottom: 30px;
  display: flex;
  align-items: center;
  gap: 30px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.user-avatar {
  width: 100px;
  height: 100px;
  border-radius: 50%;
  overflow: hidden;
  border: 4px solid #f0f0f0;
}

.user-avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.user-info {
  flex: 1;
}

.user-info h2 {
  color: #333;
  margin-bottom: 8px;
  font-size: 24px;
}

.user-role {
  color: #409eff;
  font-weight: 500;
  margin-bottom: 5px;
}

.user-email {
  color: #666;
  font-size: 14px;
}

.user-actions {
  display: flex;
  gap: 15px;
}

.personal-content {
  background: white;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30px;
  padding-bottom: 15px;
  border-bottom: 2px solid #f0f0f0;
}

.section-header h3 {
  margin: 0;
  color: #333;
  font-size: 20px;
  font-weight: 600;
}

.profile-section {
  padding: 30px;
}

.info-item {
  display: flex;
  align-items: center;
  padding: 15px 0;
  border-bottom: 1px solid #f0f0f0;
}

.info-item:last-child {
  border-bottom: none;
}

.info-item label {
  width: 100px;
  color: #666;
  font-weight: 500;
}

.info-item span {
  color: #333;
  flex: 1;
}

.favorites-section,
.history-section,
.comments-section,
.orders-section,
.children-section,
.books-section {
  padding: 30px;
}

.section-description {
  text-align: center;
  margin-bottom: 30px;
}

.section-description p {
  color: #666;
  font-size: 16px;
}

@media (max-width: 768px) {
  .personal-header {
    flex-direction: column;
    text-align: center;
    gap: 20px;
  }
  
  .user-actions {
    justify-content: center;
  }
  
  .info-item {
    flex-direction: column;
    align-items: flex-start;
    gap: 8px;
  }
  
  .info-item label {
    width: auto;
  }
}
</style>