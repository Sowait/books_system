<template>
  <div class="register-container">
    <div class="register-card">
      <div class="register-header">
        <h2>用户注册</h2>
        <p>加入我们，开启阅读之旅</p>
      </div>
      
      <el-form
        ref="registerFormRef"
        :model="registerForm"
        :rules="registerRules"
        class="register-form"
        size="large"
      >
        <el-form-item prop="username">
          <el-input
            v-model="registerForm.username"
            placeholder="请输入用户名"
            prefix-icon="User"
          />
        </el-form-item>
        
        <el-form-item prop="email">
          <el-input
            v-model="registerForm.email"
            placeholder="请输入邮箱"
            prefix-icon="Message"
          />
        </el-form-item>
        
        <el-form-item prop="phone">
          <el-input
            v-model="registerForm.phone"
            placeholder="请输入手机号"
            prefix-icon="Phone"
          />
        </el-form-item>
        
        <el-form-item prop="role">
          <el-select
            v-model="registerForm.role"
            placeholder="请选择角色"
            style="width: 100%"
          >
            <el-option
              label="儿童用户"
              value="CHILD"
            />
            <el-option
              label="家长"
              value="PARENT"
            />
            <el-option
              label="推荐者"
              value="RECOMMENDER"
            />
          </el-select>
        </el-form-item>
        
        <el-form-item
          v-if="registerForm.role === 'CHILD'"
          prop="ageRange"
        >
          <el-select
            v-model="registerForm.ageRange"
            placeholder="请选择年龄段"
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
          v-else-if="registerForm.role === 'PARENT'"
          prop="ageRange"
        >
          <el-select
            v-model="registerForm.ageRange"
            placeholder="请选择年龄段"
            style="width: 100%"
          >
            <el-option
              label="25-30岁"
              value="25-30"
            />
            <el-option
              label="30-40岁"
              value="30-40"
            />
            <el-option
              label="35-45岁"
              value="35-45"
            />
            <el-option
              label="40-50岁"
              value="40-50"
            />
          </el-select>
        </el-form-item>
        
        <el-form-item prop="password">
          <el-input
            v-model="registerForm.password"
            type="password"
            placeholder="请输入密码"
            prefix-icon="Lock"
            show-password
          />
        </el-form-item>
        
        <el-form-item prop="confirmPassword">
          <el-input
            v-model="registerForm.confirmPassword"
            type="password"
            placeholder="请确认密码"
            prefix-icon="Lock"
            show-password
          />
        </el-form-item>
        
        <el-form-item>
          <el-button
            type="primary"
            class="register-button"
            :loading="loading"
            @click="handleRegister"
          >
            注册
          </el-button>
        </el-form-item>
        
        <div class="register-footer">
          <span>已有账号？</span>
          <router-link
            to="/login"
            class="login-link"
          >
            立即登录
          </router-link>
        </div>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/store/user'
import { checkUsername as checkUsernameApi, checkEmail as checkEmailApi } from '@/api/user'

const router = useRouter()
const userStore = useUserStore()

const registerFormRef = ref()
const loading = ref(false)

const registerForm = reactive({
  username: '',
  email: '',
  phone: '',
  role: '',
  ageRange: '',
  password: '',
  confirmPassword: ''
})

const validateConfirmPassword = (rule, value, callback) => {
  if (value !== registerForm.password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const registerRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度在 3 到 20 个字符', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ],
  phone: [
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号格式', trigger: 'blur' }
  ],
  role: [
    { required: true, message: '请选择角色', trigger: 'change' }
  ],
  ageRange: [
    { required: true, message: '请选择年龄段', trigger: 'change' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度在 6 到 20 个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ]
}

const checkUsernameAvailability = async () => {
  if (!registerForm.username || registerForm.username.length < 3) return true
  
  try {
    const response = await checkUsername(registerForm.username)
    console.log('用户名检查响应:', response)
    // 检查响应格式
    if (response && response.code === 200) {
      return response.data
    } else {
      return false
    }
  } catch (error) {
    console.error('用户名检查失败:', error)
    return false // 出错时假设不可用，避免重复注册
  }
}

const checkEmailAvailability = async () => {
  if (!registerForm.email || !registerForm.email.includes('@')) return true
  
  try {
    const response = await checkEmail(registerForm.email)
    console.log('邮箱检查响应:', response)
    // 检查响应格式
    if (response && response.code === 200) {
      return response.data
    } else {
      return false
    }
  } catch (error) {
    console.error('邮箱检查失败:', error)
    return false // 出错时假设不可用，避免重复注册
  }
}

const checkUsername = async () => {
  if (!registerForm.username || registerForm.username.length < 3) return
  
  try {
    const isAvailable = await checkUsernameAvailability()
    if (!isAvailable) {
      ElMessage.warning('用户名已存在')
    }
  } catch (error) {
    console.error('用户名验证失败:', error)
  }
}

const checkEmail = async () => {
  if (!registerForm.email || !registerForm.email.includes('@')) return
  
  try {
    const isAvailable = await checkEmailAvailability()
    if (!isAvailable) {
      ElMessage.warning('邮箱已存在')
    }
  } catch (error) {
    console.error('邮箱验证失败:', error)
  }
}

const handleRegister = async () => {
  if (!registerFormRef.value) return
  
  try {
    await registerFormRef.value.validate()
    
    loading.value = true
    
    const { confirmPassword, ...registerData } = registerForm
    const result = await userStore.registerUser(registerData)
    
    if (result.success) {
      ElMessage.success('注册成功，请登录')
      router.push('/login')
    } else {
      ElMessage.error(result.message || '注册失败')
    }
  } catch (error) {
    console.error('注册失败:', error)
    ElMessage.error('注册失败，请重试')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.register-container {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 20px 0;
}

.register-card {
  width: 450px;
  padding: 40px;
  background: white;
  border-radius: 12px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.1);
}

.register-header {
  text-align: center;
  margin-bottom: 30px;
}

.register-header h2 {
  color: #333;
  margin-bottom: 8px;
  font-size: 24px;
}

.register-header p {
  color: #666;
  font-size: 14px;
}

.register-form {
  width: 100%;
}

.register-button {
  width: 100%;
  height: 45px;
  font-size: 16px;
}

.register-footer {
  text-align: center;
  margin-top: 20px;
  font-size: 14px;
  color: #666;
}

.login-link {
  color: #409eff;
  text-decoration: none;
  margin-left: 5px;
}

.login-link:hover {
  text-decoration: underline;
}

@media (max-width: 768px) {
  .register-card {
    width: 90%;
    padding: 30px 20px;
  }
}
</style>