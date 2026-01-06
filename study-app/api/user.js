// import {
// 	request
// } from './requset.js'
// import { getRequest, postRequest } from '@/lib/smart-request';
import { request } from '@/utils/request.js'
// debng

// 微信小程序登录
export const wechatLogin = (data) => request({
	url: '/api/v1/auth/wx/miniapp/login',
	method: 'post',
	data,
})

// 传入code获取用户openid
export const getPhoneLogin = (data) => request({
	url: '/api/v1/auth/wx/miniapp/phone-login',
	method: 'post',
	// isJson: true,
	data,
})

// 手机号密码登录
export const authLogin = (param) => request({
	url: `/api/v1/auth/login?username=${param.username}&password=${param.password}`,
	method: 'post',
	// params:param,
})

// 传入code获取用户openid
export const getOpenid = (data) => request({
	url: '/api2/index/getopenid',
	method: 'post',
	// isJson: true,
	data,
})

// 微信支付
export const wxPay = (data) => request({
	url: '/api2/payment/wxPay2',
	method: 'post',
	// isJson: true,
	data,
})


// 获取用户信息
export const getUserInfo = (data) => request({
	url: '/api2/index/getUserInfo',
	method: 'post',
	// isJson: true,
	data,
})

// 保存邀请人id
export const setInviteId = (data) => request({
	url: '/api2/index/setInviteId',
	method: 'post',
	// isJson: true,
	data,
})

// 保存支付宝信息
export const saveAlipay = (data) => request({
	url: '/api2/index/saveAlipay',
	method: 'post',
	// isJson: true,
	data,
})
// 获取支付宝信息
export const getAlipay = (data) => request({
	url: '/api2/index/getAlipay',
	method: 'post',
	// isJson: true,
	data,
})
// 提现
export const cashOut = (data) => request({
	url: '/api2/payment2/cashOut',
	method: 'post',
	// isJson: true,
	data,
})

// 获取粉丝信息
export const getFanList = (data) => request({
	url: '/api2/index/getFanList',
	method: 'post',
	// isJson: true,
	data,
})
// 保存订单信息
export const saveOrderList = (data) => request({
	url: '/api2/index/saveOrderList',
	method: 'post',
	// isJson: true,
	data,
})

// 获取订单列表
export const getOrderList = (data) => request({
	url: '/api2/index/getOrderList',
	method: 'post',
	// isJson: true,
	data,
})
// 获取完成订单列表
export const getOrderCompleteList = (data) => request({
	url: '/api2/index/getOrderCompleteList',
	method: 'post',
	// isJson: true,
	data,
})
// 获取失效订单列表
export const getOrderInvalidList = (data) => request({
	url: '/api2/index/getOrderInvalidList',
	method: 'post',
	// isJson: true,
	data,
})
// 删除订单
export const deleteOrder = (data) => request({
	url: '/api2/index/deleteOrder',
	method: 'post',
	// isJson: true,
	data,
})


// 更改订单状态
export const updateStep = (data) => request({
	url: '/api2/index/updateStep',
	method: 'post',
	// isJson: true,
	data,
})


// 更改通道状态
export const updateFastBuy = (data) => request({
	url: '/api2/index/updateFastBuy',
	method: 'post',
	// isJson: true,
	data,
})


// 发起退款
export const refund = (data) => request({
	url: '/api2/payment/refund',
	method: 'post',
	// isJson: true,
	data,
})


// 获取轮播信息
export const getBannerList = (data) => request({
	url: '/api2/index2/getBannerList',
	method: 'post',
	// isJson: true,
	data,
})



