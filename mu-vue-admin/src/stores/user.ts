import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { login, register } from '../api/user'

export const useUserStore = defineStore('user', () => {
  // 状态
  const token = ref(localStorage.getItem('token') || '')
  const userInfo = ref(JSON.parse(localStorage.getItem('userInfo') || '{}'))

  // 计算属性
  const isLoggedIn = computed(() => !!token.value)

  // 登录
  const userLogin = async (loginData: { userName: string; password: string }) => {
    try {
      const response = await login(loginData)
      if (response.code === 200) {
        token.value = response.data.token
        userInfo.value = response.data
        
        // 保存到本地存储
        localStorage.setItem('token', token.value)
        localStorage.setItem('userInfo', JSON.stringify(userInfo.value))
        
        return { success: true, message: '登录成功' }
      } else {
        return { success: false, message: response.message }
      }
    } catch (error) {
      return { success: false, message: '登录失败，请检查网络连接' }
    }
  }

  // 注册
  const userRegister = async (registerData: any) => {
    try {
      const response = await register(registerData)
      if (response.code === 200) {
        return { success: true, message: response.message }
      } else {
        return { success: false, message: response.message }
      }
    } catch (error) {
      return { success: false, message: '注册失败，请检查网络连接' }
    }
  }

  // 登出
  const logout = () => {
    token.value = ''
    userInfo.value = {}
    localStorage.removeItem('token')
    localStorage.removeItem('userInfo')
  }

  return {
    token,
    userInfo,
    isLoggedIn,
    userLogin,
    userRegister,
    logout
  }
})
