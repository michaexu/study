import { defineStore } from 'pinia'
import { ref } from 'vue'

// 定义 store
export const useOrderStore = defineStore(
  'order',
  () => {
    // 货运单信息
    const orderInfo = ref(null)

    // 保存货运单信息
    const setOrderInfo = (data) => {
      orderInfo.value = data
    }

    // 清理货运单信息
    const clearOrderInfo = () => {
      orderInfo.value = null
    }

    // 最后 return
    return {
      orderInfo,
      setOrderInfo,
      clearOrderInfo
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
