import { createPinia } from 'pinia'
import persist from 'pinia-plugin-persistedstate'

const pinia = createPinia()
pinia.use(persist)

export default pinia

// 导入其他模块
export * from './modules/user.js'
export * from './modules/order.js'
export * from './modules/record.js'
