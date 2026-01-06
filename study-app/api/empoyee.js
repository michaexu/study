import {
	request
} from './requset.js'

//家长端公告
export const getEmpoyeeList = (data) => request({
	url: '/oa/notice/employee/query',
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

//签到信息
export const schoolKq = (data) => request({
	url: '/schoolKq/queryPageJz',
	method: 'post',
	// isJson: true,
	data,
})

//家长回复点评
export const updateSchoolKq = (data) => request({
	url: '/schoolKq/update',
	method: 'post',
	// isJson: true,
	data,
})

//家长作业
export const schoolZyQueryPageJz = (data) => request({
	url: '/schoolZy/queryPageJz',
	method: 'post',
	// isJson: true,
	data,
})