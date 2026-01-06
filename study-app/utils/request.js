/**
 * 添加拦截器
 *    拦截 request 请求
 *    拦截 uploadFile 文件上传
 *
 * TODO:
 *    1.非 http 开头需要拼接地址
 *    2.设置请求超时时间
 *    3.添加请求头标识
 *    4.添加 token 请求头标识
 */

// import { useUserStore } from '../stores'

// 项目请求基地址
//export const baseURL = 'https://charge.jxltzhcdz.cn:19003'
//export const baseURL = 'https://charge.hlkyzhiguan.com:19003'
export const baseURL = 'https://study.hlkyzhiguan.com:19008' // 通过 Nginx 反向代理访问
//export const baseURL = 'http://127.0.0.1:8989' // 直接访问后端（需要开放8984端口）


// 添加拦截器
const requestInterceptor = {
	// 拦截前触发
	invoke(options) {
		// 1.非 http 开头需要拼接地址
		if (!options.url.startsWith('http')) {
			options.url = baseURL + options.url
		}
		// 2.设置请求超时时间,初始默认 60s
		options.timeout = 10000 // 10s
		// 3.添加请求头标识(可选,根据具体需求)
		const token = uni.getStorageSync('token') || '';
		options.header = {
			'content-type': 'application/json',
			'x-content-type-options': 'nosniff',
			'X-Requested-With': 'uni-app', // 通用
			'Authorization': 'Bearer ' + token, // 示例
			...options.header
			// ...其他自定义请求头
		}
		// 4.添加 token 请求头标识
		// const userStore = useUserStore()
		// const token = "";
		// if (token) {
		//   options.header.Authorization = token
		// }
	}
}

uni.addInterceptor('request', requestInterceptor)
uni.addInterceptor('uploadFile', requestInterceptor)

const saveTokens = (accessToken, refreshToken) => {
	uni.setStorageSync('token', accessToken);
	uni.setStorageSync('accessToken', accessToken);
	uni.setStorageSync('refreshToken', refreshToken);
};

//无感刷新
const refreshToken = () => {
	const refreshToken = uni.getStorageSync('refreshToken');
	if (!refreshToken) {
		// 如果没有 refreshToken，直接跳转到登录页
		uni.reLaunch({
			url: '/pages/login/index'
		});
		return;
	}

	// 使用 refreshToken 请求新的 accessToken
	uni.request({
		url: `/api/v1/auth/refresh-token?refreshToken=${refreshToken}`, // 假设这是刷新 token 的接口
		method: 'POST',
		// data: {
		//   refreshToken: refreshToken
		// },
		success: (res) => {
			if (res.data.code === '00000') {
				// 刷新成功，保存新的 token
				saveTokens(res.data.data.accessToken, res.data.data.refreshToken);
			} else {
				// 刷新失败，跳转登录页
				uni.reLaunch({
					url: '/pages/login/index'
				});
			}
		},
		fail: (err) => {
			console.error('刷新 token 失败', err);
			uni.reLaunch({
				url: '/pages/login/index'
			});
		}
	});
};

setInterval(() => {
	refreshToken();
}, 30 * 60 * 1000); // 每 30 分钟刷新一次

const isTokenExpired = (token) => {
	// 假设你的 accessToken 是 JWT 格式，解析它获取过期时间
	// const base64Url = token.split('.')[1];
	// const base64 = base64Url.replace(/-/g, '+').replace(/_/g, '/');
	// const jsonPayload = decodeURIComponent(atob(base64).split('').map(function(c) {
	// 	return '%' + ('00' + c.charCodeAt(0).toString(16)).slice(-2);
	// }).join(''));

	// const tokenData = JSON.parse(jsonPayload);
	// const currentTime = Math.floor(Date.now() / 1000);

	// return tokenData.exp < currentTime;

	const base64Url = token.split('.')[1];
	const base64 = base64Url.replace(/-/g, '+').replace(/_/g, '/');

	// 手动解码 base64
	const decodedPayload = base64Decode(base64);
	const tokenData = JSON.parse(decodedPayload);

	const currentTime = Math.floor(Date.now() / 1000);

	return tokenData.exp < currentTime;
};

const base64Decode = (base64) => {
	const chars = 'ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/=';
	let str = '';
	let buffer = 0;
	let padding = 0;

	// 将base64字符串转为原始字符串
	for (let i = 0; i < base64.length; i++) {
		const currentChar = base64.charAt(i);
		const value = chars.indexOf(currentChar);

		if (value === -1) break;

		buffer = (buffer << 6) | value;
		padding++;

		if (padding === 4) {
			str += String.fromCharCode((buffer >> 16) & 0xFF);
			str += String.fromCharCode((buffer >> 8) & 0xFF);
			str += String.fromCharCode(buffer & 0xFF);

			buffer = 0;
			padding = 0;
		}
	}

	if (padding) {
		const remaining = (buffer << (6 * (4 - padding))) & 0xFFFFFF;
		for (let i = 0; i < padding - 1; i++) {
			str += String.fromCharCode((remaining >> (8 * (2 - i))) & 0xFF);
		}
	}

	return str;
};

/**
 * 请求函数
 * @param UniApp.RequestOptions
 * @returns Promise
 *    1.返回 Promise 对象
 *    2.请求成功
 *      2.1 提取核心数据 res.data
 *      2.2 添加类型(可选,后续ts补齐)
 *    3.请求失败
 *      3.1 网络错误 -> 提示用户网络异常
 *      3.2 401错误 -> 清理用户信息, 跳转登录页
 *      3.3 其他错误 -> 根据后端错误信息轻提示
 */
export const request = (options) => {
	// 1.返回 Promise 对象
	return new Promise((resolve, reject) => {
		// 获取当前存储的 accessToken（优先使用 accessToken，如果没有则使用 token）
		let accessToken = uni.getStorageSync('accessToken') || uni.getStorageSync('token');

		// 检查 accessToken 是否有效（假设你有 token 过期时间或其他有效性检测方法）
		if (!accessToken || isTokenExpired(accessToken)) {
			// 如果 accessToken 无效，先尝试刷新 token
			refreshToken(); // 刷新 token 后继续执行请求
			accessToken = uni.getStorageSync('accessToken') || uni.getStorageSync('token'); // 刷新后重新获取新的 accessToken
		}

		uni.showLoading({
			title: '加载中',
			mask: true
		})


		// 如果是 GET 请求，则将 params 添加到 URL 中
		if (options.method && options.method.toUpperCase() === 'GET') {
			// 如果 options.params 存在，将它转换成查询字符串并附加到 URL 后面
			if (options.params) {
				const queryParts = [];
				Object.keys(options.params).forEach((key) => {
					const value = options.params[key];
					if (value === undefined || value === null || value === '') {
						return;
					}
					if (Array.isArray(value)) {
						value.forEach((item) => {
							if (item !== undefined && item !== null && item !== '') {
								queryParts.push(`${encodeURIComponent(key)}=${encodeURIComponent(item)}`);
							}
						});
					} else {
						queryParts.push(`${encodeURIComponent(key)}=${encodeURIComponent(value)}`);
					}
				});
				if (queryParts.length > 0) {
					const queryString = queryParts.join('&');
					options.url = options.url + (options.url.includes('?') ? '&' : '?') + queryString;
				}
			}
		}

		// 合并 options 中的 headers 和 data
		const requestData = {
			...options, // 这里会包括用户传入的所有选项
			header: {
				...options.header,
				Authorization: `Bearer ${accessToken}` // 在请求头中传递 token
			},
		};

		uni.request({
			...requestData,
			// 2.请求成功
			success: (res) => {
				console.log('请求响应:', res.statusCode, res.data);

				// 首先检查HTTP状态码
				if (res.statusCode === 401) {
					// HTTP 401 未授权 -> 清理用户信息, 跳转登录页
					console.log('401未授权，跳转登录页');
					uni.hideLoading();

					// 清理token
					uni.removeStorageSync('token');
					uni.removeStorageSync('accessToken');
					uni.removeStorageSync('refreshToken');

					// 跳转登录页
					uni.reLaunch({
						url: '/pages/login/index'
					});

					reject(res);
					return;
				}

				// 处理 502 Bad Gateway 错误
				if (res.statusCode === 502 || res.statusCode === 503 || res.statusCode === 504) {
					console.error('网关错误:', res.statusCode);
					uni.hideLoading();
					
					// 判断返回内容是否为 HTML（nginx 错误页面）
					const responseData = res.data;
					const isHtmlError = typeof responseData === 'string' && 
						(responseData.includes('<html>') || responseData.includes('Bad Gateway'));
					
					if (isHtmlError) {
						uni.showModal({
							title: '服务暂时不可用',
							content: '服务器正在维护中，请稍后再试',
							showCancel: false
						});
					} else {
						uni.showModal({
							title: '网络错误',
							content: `服务器连接失败(${res.statusCode})，请稍后重试`,
							showCancel: false
						});
					}
					
					reject(res);
					return;
				}

				// 检查响应数据格式（如果返回 HTML，说明可能是错误页面）
				if (typeof res.data === 'string' && res.data.includes('<html>')) {
					console.error('返回了HTML页面，可能是错误响应');
					uni.hideLoading();
					uni.showModal({
						title: '服务异常',
						content: '服务器返回了异常响应，请稍后重试',
						showCancel: false
					});
					reject(res);
					return;
				}

				// 对于 400 状态码，检查是否是业务错误（包含业务错误码）
				// 如果是业务错误，继续处理；否则按 HTTP 错误处理
				if (res.statusCode === 400 && res.data && typeof res.data === 'object' && res.data.code) {
					// 这是业务错误，继续下面的业务错误处理逻辑
					console.warn('业务错误:', res.data);
				} else if (res.statusCode < 200 || res.statusCode >= 300) {
					// 其他 HTTP 错误
					console.error('HTTP错误:', res.statusCode, res.data);
					uni.hideLoading();
					
					let errorMsg = `服务器返回错误(${res.statusCode})`;
					if (res.data && typeof res.data === 'object') {
						errorMsg = res.data.msg || res.data.message || res.data.error || errorMsg;
					}
					
					uni.showModal({
						title: '请求失败',
						content: errorMsg,
						showCancel: false
					});
					reject(res);
					return;
				}

				// 检查业务状态码
				if (res.data && res.data.code == '00000') {
					// 请求成功
					uni.hideLoading()
					resolve(res.data)
				} else if (res.data && (res.data.code === 401 || res.data.code == 'A0230' || res.data.code == 'A0301')) {
					// 业务层面的401错误
					console.log('业务401错误，跳转登录页');
					uni.hideLoading();

					// 清理token
					uni.removeStorageSync('token');
					uni.removeStorageSync('accessToken');
					uni.removeStorageSync('refreshToken');

					// 跳转登录页
					uni.reLaunch({
						url: '/pages/login/index'
					});

					reject(res);
				} else if (res.data && res.data.code) {
					// 其他业务错误 -> 根据后端错误信息轻提示
					const errorCode = res.data.code;
					let errorMsg = res.data.msg || res.data.message || '请求错误';
					
					// 对于 B0001 系统错误，提供更友好的提示
					if (errorCode === 'B0001' && !errorMsg) {
						errorMsg = '系统执行出错，请稍后重试';
					}
					
					console.error('业务错误:', errorCode, errorMsg, res.data);
					uni.hideLoading();
					uni.showToast({
						icon: 'none',
						title: errorMsg,
						duration: 2000
					});
					reject(res);
				} else {
					// 未知错误格式
					console.error('未知错误格式:', res);
					uni.hideLoading();
					uni.showToast({
						icon: 'none',
						title: '请求错误，请稍后重试',
						duration: 2000
					});
					reject(res);
				}
			},
			// 响应失败
			fail(err) {
				console.error('Request Fail Error:', err);
				uni.hideLoading()
				const fullUrl = options.url.startsWith('http') ? options.url : baseURL + options.url;
				uni.showModal({
					title: '网络错误',
					content: '请检查网络是否连接\n请求地址: ' + fullUrl,
					showCancel: false
				})
				reject(err)
			}
		})
	})
}