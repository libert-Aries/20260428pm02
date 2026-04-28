import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { userApi } from '@/api'

export interface User {
  id: number
  username: string
  realName: string
  phone: string
  email: string
  role: number
  status: number
}

export const useUserStore = defineStore('user', () => {
  const user = ref<User | null>(null)
  const token = ref<string | null>(null)

  const isLoggedIn = computed(() => !!user.value)
  const isAdmin = computed(() => user.value?.role === 1)

  const setUser = (userData: User, tokenData: string) => {
    user.value = userData
    token.value = tokenData
    localStorage.setItem('user', JSON.stringify(userData))
    localStorage.setItem('token', tokenData)
  }

  const logout = () => {
    user.value = null
    token.value = null
    localStorage.removeItem('user')
    localStorage.removeItem('token')
  }

  const initFromStorage = () => {
    const storedUser = localStorage.getItem('user')
    const storedToken = localStorage.getItem('token')
    if (storedUser && storedToken) {
      user.value = JSON.parse(storedUser)
      token.value = storedToken
    }
  }

  const login = async (username: string, password: string) => {
    const res = await userApi.login({ username, password })
    if (res.code === 200 && res.data) {
      setUser(res.data, 'token')
      return true
    }
    return false
  }

  const register = async (userData: Partial<User> & { password: string }) => {
    const res = await userApi.register(userData)
    return res.code === 200
  }

  return {
    user,
    token,
    isLoggedIn,
    isAdmin,
    setUser,
    logout,
    initFromStorage,
    login,
    register
  }
})