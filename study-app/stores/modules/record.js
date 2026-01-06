import { defineStore } from 'pinia'
import { ref } from 'vue'

// 定义 store
export const useRecordStore = defineStore(
  'record',
  () => {
    // 记录信息
    const recordInfo = ref(null)

    // 保存记录信息
    const setRecordInfo = (data) => {
      recordInfo.value = data
    }

    // 清理记录信息
    const clearRecordInfo = () => {
      recordInfo.value = null
    }

    // 最后 return
    return {
      recordInfo,
      setRecordInfo,
      clearRecordInfo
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
