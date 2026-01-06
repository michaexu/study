// const baseURL = 'http://prod.film.lemengruanjian.com/dyp'
// export const baseURL = 'http://192.168.1.108:81'
export const baseURL = 'http://app.hlkyzhiguan.com:8983'
import store from '@/store/index.js'
let token = store.state.token;
export const request = (options, header) => {
	return new Promise((resolve, reject) => {
		uni.showLoading({
			title: '加载中',
			mask: true,
		})
		uni.request({
			url: baseURL + options.url, //接口地址：前缀+方法中传入的地址
			method: options.method || 'POST', //请求方法：传入的方法或者默认是“POST”
			// token: store.state.token,
			header: {
				// token,
				'x-access-token':token,
			},
			// php后端将token放入body体 请勿改动请求头
			// php后端将token放入body体 请勿改动请求头
			// php后端将token放入body体 请勿改动请求头
			data: {
				...options.data,
			},
			//传递参数：传入的参数或者默认传递空集合
			success: (res) => {
				uni.hideLoading()
				if (res.data.code == 200) {

					resolve(res.data)
				} else {
					resolve(res.data)
				}
			},
			// 这里的接口请求，如果出现问题就输出接口请求失败
			fail: (err) => {
				uni.hideLoading()
				reject(err)
			},
		})
	})
}
