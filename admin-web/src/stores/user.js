import { defineStore } from 'pinia'
import { ref } from 'vue'
import { login as loginApi, getMe } from '@/api/auth'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const userInfo = ref(null)

  async function login(form) {
    const data = await loginApi(form)
    token.value = data.token
    localStorage.setItem('token', data.token)
    userInfo.value = data
    return data
  }

  async function fetchUserInfo() {
    if (!token.value) return null
    userInfo.value = await getMe()
    return userInfo.value
  }

  function logout() {
    token.value = ''
    userInfo.value = null
    localStorage.removeItem('token')
  }

  return { token, userInfo, login, fetchUserInfo, logout }
})
