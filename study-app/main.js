import App from './App'

// #ifndef VUE3
import Vue from 'vue'
import './uni.promisify.adaptor'
import uView from 'uview-ui'

Vue.use(uView)
Vue.config.productionTip = false

// uView 配置
uni.$u.setConfig({
	props: {
		// 修改radio组件的size参数的默认值，相当于执行 uni.$u.props.radio.size = 30
		radio: {
			size: 32
		}
		// 其他组件属性配置
		// ......
	}
})

App.mpType = 'app'
const app = new Vue({
  ...App
})
app.$mount()
// #endif

// #ifdef VUE3
import { createSSRApp } from 'vue'
import uView from 'uview-ui'

export function createApp() {
  const app = createSSRApp(App)
  app.use(uView)
  
  // uView 配置
  uni.$u.setConfig({
  	props: {
  		radio: {
  			size: 32
  		}
  	}
  })
  
  return {
    app
  }
}
// #endif