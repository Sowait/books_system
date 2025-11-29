import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { login, register, getUserInfo } from '@/api/user'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const userInfo = ref(JSON.parse(localStorage.getItem('userInfo') || '{}'))
  const userRole = ref(localStorage.getItem('userRole') || '')

  const isLoggedIn = computed(() => !!token.value)
  const isAdmin = computed(() => userRole.value === 'ADMIN')
  const isRecommender = computed(() => userRole.value === 'RECOMMENDER')
  const isParent = computed(() => userRole.value === 'PARENT')
  const isChild = computed(() => userRole.value === 'CHILD')

  const setToken = (newToken) => {
    token.value = newToken
    localStorage.setItem('token', newToken)
  }

  const setUserInfo = (info) => {
    userInfo.value = info
    localStorage.setItem('userInfo', JSON.stringify(info))
  }

  const setUserRole = (role) => {
    userRole.value = role
    localStorage.setItem('userRole', role)
  }

  const clearUserData = () => {
    token.value = ''
    userInfo.value = {}
    userRole.value = ''
    localStorage.removeItem('token')
    localStorage.removeItem('userInfo')
    localStorage.removeItem('userRole')
  }

  const loginUser = async (loginData) => {
    try {
      console.log('开始登录...', loginData)
      const response = await login(loginData)
      console.log('登录响应:', response)
      
      if (response.code === 200) {
        setToken(response.data)
        console.log('Token已设置:', response.data)
        
        try {
          // 获取用户信息
          const userResponse = await getUserInfo()
          console.log('用户信息响应:', userResponse)
          
          if (userResponse.code === 200) {
            setUserInfo(userResponse.data)
            setUserRole(userResponse.data.role)
            console.log('用户信息已设置:', userResponse.data)
          } else {
            console.warn('获取用户信息失败:', userResponse.message)
            // 即使获取用户信息失败，也允许登录成功
          }
        } catch (userError) {
          console.error('获取用户信息异常:', userError)
          // 即使获取用户信息异常，也允许登录成功
        }
        
        return { success: true }
      } else {
        console.error('登录失败:', response.message)
        return { success: false, message: response.message }
      }
    } catch (error) {
      console.error('登录异常:', error)
      return { success: false, message: '登录失败' }
    }
  }

  const registerUser = async (registerData) => {
    try {
      const response = await register(registerData)
      if (response.code === 200) {
        return { success: true }
      } else {
        return { success: false, message: response.message }
      }
    } catch (error) {
      return { success: false, message: '注册失败' }
    }
  }

  const logout = () => {
    clearUserData()
  }

  return {
    token,
    userInfo,
    userRole,
    isLoggedIn,
    isAdmin,
    isRecommender,
    isParent,
    isChild,
    setToken,
    setUserInfo,
    setUserRole,
    clearUserData,
    loginUser,
    registerUser,
    logout
  }
})
