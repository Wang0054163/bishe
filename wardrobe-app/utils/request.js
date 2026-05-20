/**
 * API请求封装
 * 统一管理后端接口调用
 */

import config from './config.js'

// 后端服务地址（根据环境自动选择）
const BASE_URL = config.BASE_URL

/**
 * 封装uni.request
 * @param {Object} options - 请求选项
 * @param {string} options.url - 请求路径
 * @param {string} options.method - 请求方法
 * @param {Object} options.data - 请求数据
 * @param {boolean} options.needToken - 是否需要token
 */
const request = (options) => {
	return new Promise((resolve, reject) => {
		// 获取token
		const token = uni.getStorageSync('token')
		
		// 请求头
		const header = {
			'Content-Type': 'application/json',
			...options.header
		}
		
		// 如果需要token且token存在
		if (options.needToken !== false && token) {
			header['Authorization'] = `Bearer ${token}`
		}
		
		uni.request({
			url: BASE_URL + options.url,
			method: options.method || 'GET',
			data: options.data || {},
			header: header,
			timeout: 10000,
			success: (res) => {
				if (res.statusCode === 200) {
					// 正常响应
					const data = res.data
					if (data.code === 200 || data.code === 0) {
						resolve(data)
					} else if (data.code === 401) {
						// token失效，跳转登录
						uni.removeStorageSync('token')
						uni.removeStorageSync('userInfo')
						uni.navigateTo({
							url: '/pages/login/login'
						})
						reject(new Error('登录已过期，请重新登录'))
					} else {
						uni.showToast({
							title: data.msg || '请求失败',
							icon: 'none'
						})
						reject(new Error(data.msg || '请求失败'))
					}
				} else {
					uni.showToast({
						title: '网络请求错误',
						icon: 'none'
					})
					reject(new Error('网络请求错误'))
				}
			},
			fail: (err) => {
				uni.showToast({
					title: '网络连接失败',
					icon: 'none'
				})
				reject(err)
			}
		})
	})
}

// GET请求
const get = (url, data = {}) => {
	return request({ url, method: 'GET', data })
}

// POST请求
const post = (url, data = {}) => {
	return request({ url, method: 'POST', data })
}

// PUT请求
const put = (url, data = {}) => {
	return request({ url, method: 'PUT', data })
}

// DELETE请求
const del = (url, data = {}) => {
	return request({ url, method: 'DELETE', data })
}

/**
 * 上传文件（用于衣物图片上传）
 * @param {string} filePath - 文件路径
 * @param {string} url - 上传接口地址
 */
const uploadFile = (filePath, url = '/api/clothing/upload') => {
	return new Promise((resolve, reject) => {
		const token = uni.getStorageSync('token')
		uni.uploadFile({
			url: BASE_URL + url,
			filePath: filePath,
			name: 'file',
			header: {
				'Authorization': token ? `Bearer ${token}` : ''
			},
			success: (res) => {
				if (res.statusCode === 200) {
					const data = JSON.parse(res.data)
					resolve(data)
				} else {
					reject(new Error('上传失败'))
				}
			},
			fail: (err) => {
				reject(err)
			}
		})
	})
}

export default {
	request,
	get,
	post,
	put,
	del,
	uploadFile,
	BASE_URL
}
