import { defineStore } from 'pinia'
import { ref } from 'vue'

// 定义 store
export const useUserStore = defineStore(
  'user',
  () => {
    // 用户信息
    const userInfo = ref(null)

    // token
    // const token = ref(null)

    // 保存用户信息
    const setUserInfo = (data) => {
      userInfo.value = data
      // 同时保存到本地存储
      if (data) {
        uni.setStorageSync('userInfo', data)
      }
    }
    
    // 更新学段信息
    const setEducationLevel = (level) => {
      if (userInfo.value) {
        userInfo.value.educationLevel = level
        uni.setStorageSync('userInfo', userInfo.value)
      }
    }
    
    // 获取学段信息
    const getEducationLevel = () => {
      if (userInfo.value && userInfo.value.educationLevel) {
        return userInfo.value.educationLevel
      }
      // 尝试从本地存储获取
      const storedUserInfo = uni.getStorageSync('userInfo')
      return storedUserInfo ? storedUserInfo.educationLevel : null
    }

    // 清理用户信息
    const clearUserInfo = () => {
      userInfo.value = null
    }

    // // 保存 token
    // const saveToken = (token) => {
    //   token.value = token
    // }

    // // 清理 token
    // const clearToken = () => {
    //   token.value = null
    // }

    // 最后 return
    return {
      userInfo,
      setUserInfo,
      clearUserInfo,
      setEducationLevel,
      getEducationLevel
      // saveToken,
      // clearToken
    }
  },
  // TODO 持久化
  {
    // web端写法
    // persist: true
    // uniapp写法
    persist: {
      storage: {
        getItem(key) {
          return uni.getStorageSync(key)
        },
        setItem(key, value) {
          uni.setStorageSync(key, value)
        }
      }
    }
  }
)
