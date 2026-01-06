import {
	request
} from './requset.js'
// debng


export const getCity = (data) => request({
	url: '/api/film/index/6214598156852',
	method: 'post',
	// isJson: true,
	data,
})

// 获取所有影片
export const getAllmovie = (data) => request({
	url: '/api/film/index/621458c86a46f',
	method: 'post',
	// isJson: true,
	data,
})

// 影片信息&某城市下的影片排期
export const getMovieSchedule = (data) => request({
	url: '/api/film/index/6229af3c0ab74',
	method: 'post',
	// isJson: true,
	data,
})

// 影片近期有排期的影院
export const recentMovie = (data) => request({
	url: '/api/film/index/622af9a878b0d',
	method: 'post',
	// isJson: true,
	data,
})

// 影院信息&影院排期的电影数据
export const cinemaSchedule = (data) => request({
	url: '/api/film/index/622b4ae2df618',
	method: 'post',
	// isJson: true,
	data,
})

// 影院的电影场次数据
export const cinemaPerformaceApi = (data) => request({
	url: '/api/film/index/622c07d7c7d8f',
	method: 'post',
	// isJson: true,
	data,
})

// 影院的电影场次座位数据
export const cinemaSeatApi = (data) => request({
	url: '/api/film/index/622c5b0915bee',
	method: 'post',
	// isJson: true,
	data,
})

// 锁座下单
export const lockSeatApi = (data) => request({
	url: '/api/film/index/622c5d0a77467',
	method: 'post',
	// isJson: true,
	data,
})

// 影院列表
export const cinemaListApi = (data) => request({
	url: '/api/film/index/6216f72d04def',
	method: 'post',
	// isJson: true,
	data,
})

// 确认下单
export const sureOrderApi = (data) => request({
	url: '/api/film/index/623a8fc6691fe',
	method: 'post',
	// isJson: true,
	data,
})

// 城市的行政区/县
export const districtCityApi = (data) => request({
	url: '/api/film/index/6216f72542aaf',
	method: 'post',
	// isJson: true,
	data,
})
// 查询订单详情
export const orderDetail = (data) => request({
	url: '/api/film/index/623829f7a2be4',
	method: 'post',
	// isJson: true,
	data,
})
