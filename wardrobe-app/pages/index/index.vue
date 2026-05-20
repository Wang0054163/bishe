<template>
	<view class="page-container">
		<!-- 顶部欢迎区域 -->
		<view class="header gradient-bg">
			<view class="header-content">
				<view class="greeting">
					<text class="greeting-text">{{ greetingText }}</text>
					<text class="username">{{ userInfo.nickname || '时尚达人' }}</text>
				</view>
				<view class="weather-brief" @tap="goWeather">
					<text class="weather-icon">{{ weatherIcon }}</text>
					<view class="weather-info">
						<text class="weather-temp">{{ weather.temp || '--' }}°C</text>
						<text class="weather-desc">{{ weather.text || '获取中...' }}</text>
					</view>
				</view>
			</view>
		</view>

		<!-- 功能入口 -->
		<view class="section">
			<view class="quick-actions">
				<view class="action-item" @tap="goAddClothing">
					<view class="action-icon" style="background: rgba(108, 92, 231, 0.1);">
						<text>📷</text>
					</view>
					<text class="action-text">拍照添加</text>
				</view>
				<view class="action-item" @tap="goWardrobe">
					<view class="action-icon" style="background: rgba(0, 184, 148, 0.1);">
						<text>👔</text>
					</view>
					<text class="action-text">我的衣橱</text>
				</view>
				<view class="action-item" @tap="goWeather">
					<view class="action-icon" style="background: rgba(116, 185, 255, 0.1);">
						<text>🌤️</text>
					</view>
					<text class="action-text">天气穿搭</text>
				</view>
				<view class="action-item" @tap="goOutfit">
					<view class="action-icon" style="background: rgba(253, 203, 110, 0.15);">
						<text>✨</text>
					</view>
					<text class="action-text">AI推荐</text>
				</view>
			</view>
		</view>

		<!-- 今日穿搭推荐 -->
		<view class="section">
			<view class="section-header">
				<text class="section-title">今日穿搭推荐</text>
				<text class="section-more" @tap="goWeather">查看更多 ></text>
			</view>
			<view class="recommend-card card" v-if="todayOutfit" @tap="goWeather">
				<view class="recommend-content">
					<text class="recommend-text">{{ todayOutfit }}</text>
					<text style="font-size:22rpx;color:#B2BEC3;margin-top:8rpx;display:block;">点击查看详情 ></text>
				</view>
			</view>
			<view class="recommend-card card" v-else>
				<view class="empty-recommend">
					<text class="empty-icon">👗</text>
					<text class="empty-text">点击获取今日AI穿搭推荐</text>
					<view class="btn-primary btn-small" style="margin-top: 20rpx;" @tap="getRecommend">
						获取推荐
					</view>
				</view>
			</view>
		</view>

		<!-- 衣橱概览 -->
		<view class="section">
			<view class="section-header">
				<text class="section-title">衣橱概览</text>
				<text class="section-more" @tap="goWardrobe">管理衣橱 ></text>
			</view>
			<view class="stats-row">
				<view class="stat-card card" @tap="goWardrobe">
					<text class="stat-number">{{ stats.total || 0 }}</text>
					<text class="stat-label">衣物总数</text>
				</view>
				<view class="stat-card card" @tap="goSavedOutfits">
					<text class="stat-number">{{ stats.outfits || 0 }}</text>
					<text class="stat-label">搭配方案</text>
				</view>
			</view>
		</view>

		<!-- 最近添加 -->
		<view class="section" v-if="recentClothes.length > 0">
			<view class="section-header">
				<text class="section-title">最近添加</text>
			</view>
			<scroll-view scroll-x class="recent-scroll">
				<view class="recent-item" v-for="item in recentClothes" :key="item.id" @tap="goClothingDetail(item.id)">
					<image class="recent-img" :src="item.imageUrl" mode="aspectFill"></image>
					<text class="recent-name text-ellipsis">{{ item.name }}</text>
				</view>
			</scroll-view>
		</view>
	</view>
</template>

<script>
import { getClothingList, getWeather, getWeatherOutfit, getWardrobeStats, getOutfitCount } from '../../api/index.js'

export default {
	data() {
		return {
			userInfo: {},
			weather: {},
			weatherIcon: '☀️',
			todayOutfit: '',
			stats: {
				total: 0,
				outfits: 0
			},
			recentClothes: []
		}
	},
	computed: {
		greetingText() {
			const hour = new Date().getHours()
			if (hour < 6) return '夜深了'
			if (hour < 9) return '早上好'
			if (hour < 12) return '上午好'
			if (hour < 14) return '中午好'
			if (hour < 18) return '下午好'
			return '晚上好'
		}
	},
	onShow() {
		this.loadUserInfo()
		this.loadWeather()
		this.loadStats()
		this.loadRecentClothes()
		this.loadOutfitCount()
		this.checkNewNotification()
	},
	methods: {
		loadUserInfo() {
			const info = uni.getStorageSync('userInfo')
			if (info) {
				this.userInfo = JSON.parse(info)
			}
		},
		async loadWeather() {
		// 优先GPS定位获取天气
		uni.getLocation({
			type: 'gcj02',
			success: async (res) => {
				console.log('首页GPS定位成功:', res.longitude, res.latitude)
				try {
					const http = require('../../utils/request.js').default
					const weatherRes = await http.get('/api/weather/location', {
						longitude: res.longitude,
						latitude: res.latitude
					})
					if (weatherRes.data) {
						this.weather = weatherRes.data
						this.updateWeatherIcon(weatherRes.data.text)
					}
				} catch (e) {
					console.error('GPS天气失败，使用默认城市', e)
					this.loadWeatherByCity('北京')
				}
			},
			fail: () => {
				console.log('首页GPS定位失败，使用默认城市')
				this.loadWeatherByCity('北京')
			}
		})

		// 同时加载AI穿搭推荐
		try {
			const res = await getWeatherOutfit({})
			if (res.data && res.data.description) {
				this.todayOutfit = res.data.description
			}
		} catch (e) {
			console.error('加载天气推荐失败：', e)
		}
	},
	async loadWeatherByCity(city) {
		try {
			const res = await getWeather({ city: city })
			if (res.data) {
				this.weather = res.data
				this.updateWeatherIcon(res.data.text)
			}
		} catch (e) {
			console.error('天气获取失败', e)
		}
	},
	updateWeatherIcon(text) {
		if (!text) return
		if (text.includes('晴')) this.weatherIcon = '☀️'
		else if (text.includes('云')) this.weatherIcon = '⛅'
		else if (text.includes('阴')) this.weatherIcon = '☁️'
		else if (text.includes('雨')) this.weatherIcon = '🌧️'
		else if (text.includes('雪')) this.weatherIcon = '🌨️'
		else this.weatherIcon = '🌤️'
	},
		async loadStats() {
			try {
				const res = await getWardrobeStats()
				if (res.data) {
					this.stats.total = res.data.total || 0
				}
			} catch (e) {
				console.error('加载统计数据失败：', e)
			}
		},
		async loadOutfitCount() {
			try {
				const res = await getOutfitCount()
				if (res.data !== undefined && res.data !== null) {
					this.stats.outfits = typeof res.data === 'number' ? res.data : (res.data.count || 0)
				}
			} catch (e) {
				console.error('加载搭配数量失败：', e)
			}
		},
		async loadRecentClothes() {
			try {
				const res = await getClothingList({ page: 1, pageSize: 5 })
				if (res.data && res.data.list) {
					// 处理图片URL
					this.recentClothes = res.data.list.map(item => ({
						...item,
						imageUrl: this.getImageUrl(item.imageUrl)
					}))
				}
			} catch (e) {
				console.error('加载最近衣物失败：', e)
			}
		},
		getImageUrl(url) {
			const config = require('../../utils/config.js').default
			if (!url) return '/static/default-clothing.png'
			if (url.startsWith('/upload/')) {
				return config.BASE_URL + url
			}
			return url
		},
		async checkNewNotification() {
			try {
				const token = uni.getStorageSync('token')
				if (!token) return
				const http = require('../../utils/request.js').default
				const res = await http.get('/api/notification/latest')
				if (res.data && res.data.id) {
					const lastSeen = uni.getStorageSync('lastSeenNotifId')
					if (lastSeen != res.data.id) {
						uni.showModal({
							title: res.data.title || '🔔 系统通知',
							content: res.data.content,
							showCancel: false,
							confirmText: '知道了',
							success: () => {
								uni.setStorageSync('lastSeenNotifId', res.data.id)
							}
						})
					}
				}
			} catch (e) {}
		},
		getRecommend() {
			uni.navigateTo({ url: '/pages/weather/weather' })
		},
		goAddClothing() {
			uni.navigateTo({ url: '/pages/add-clothing/add-clothing' })
		},
		goWardrobe() {
			uni.switchTab({ url: '/pages/wardrobe/wardrobe' })
		},
		goWeather() {
			uni.navigateTo({ url: '/pages/weather/weather' })
		},
		goOutfit() {
			uni.switchTab({ url: '/pages/outfit/outfit' })
		},
		goClothingDetail(id) {
			uni.navigateTo({ url: `/pages/clothing-detail/clothing-detail?id=${id}` })
		},
		goSavedOutfits() {
			uni.navigateTo({ url: '/pages/saved-outfits/saved-outfits' })
		},
		async loadOutfitCount() {
			try {
				const res = await getOutfitCount()
				if (res.data && res.data.count !== undefined) {
					this.stats.outfits = res.data.count
				}
			} catch (e) {
				console.error('加载搭配数量失败', e)
			}
		}
	}
}
</script>

<style scoped>
.header {
	padding: 60rpx 32rpx 48rpx;
	border-radius: 0 0 32rpx 32rpx;
}

.header-content {
	display: flex;
	justify-content: space-between;
	align-items: center;
}

.greeting-text {
	font-size: 28rpx;
	color: rgba(255, 255, 255, 0.8);
	display: block;
}

.username {
	font-size: 40rpx;
	font-weight: 700;
	color: #FFFFFF;
	margin-top: 8rpx;
	display: block;
}

.weather-brief {
	display: flex;
	align-items: center;
	background: rgba(255, 255, 255, 0.2);
	padding: 16rpx 24rpx;
	border-radius: 20rpx;
	backdrop-filter: blur(10px);
}

.weather-icon {
	font-size: 40rpx;
	margin-right: 12rpx;
}

.weather-temp {
	font-size: 32rpx;
	font-weight: 600;
	color: #FFFFFF;
	display: block;
}

.weather-desc {
	font-size: 22rpx;
	color: rgba(255, 255, 255, 0.8);
	display: block;
}

.section {
	padding: 24rpx 32rpx 0;
}

.section-header {
	display: flex;
	justify-content: space-between;
	align-items: center;
	margin-bottom: 20rpx;
}

.section-title {
	font-size: 32rpx;
	font-weight: 700;
	color: #2D3436;
}

.section-more {
	font-size: 24rpx;
	color: #6C5CE7;
}

/* 快捷入口 */
.quick-actions {
	display: flex;
	justify-content: space-between;
	background: #FFFFFF;
	border-radius: 20rpx;
	padding: 32rpx 24rpx;
	box-shadow: 0 4rpx 20rpx rgba(0, 0, 0, 0.05);
}

.action-item {
	display: flex;
	flex-direction: column;
	align-items: center;
}

.action-icon {
	width: 96rpx;
	height: 96rpx;
	border-radius: 24rpx;
	display: flex;
	align-items: center;
	justify-content: center;
	font-size: 44rpx;
	margin-bottom: 12rpx;
}

.action-text {
	font-size: 24rpx;
	color: #636E72;
}

/* 推荐卡片 */
.recommend-content {
	padding: 8rpx;
}

.recommend-text {
	font-size: 28rpx;
	color: #636E72;
	line-height: 1.8;
}

.empty-recommend {
	display: flex;
	flex-direction: column;
	align-items: center;
	padding: 32rpx 0;
}

.empty-recommend .empty-icon {
	font-size: 80rpx;
	margin-bottom: 16rpx;
}

.empty-recommend .empty-text {
	font-size: 26rpx;
	color: #B2BEC3;
}

/* 统计 */
.stats-row {
	display: flex;
	gap: 20rpx;
}

.stat-card {
	flex: 1;
	text-align: center;
	padding: 28rpx 16rpx;
}

.stat-number {
	font-size: 44rpx;
	font-weight: 700;
	color: #6C5CE7;
	display: block;
}

.stat-label {
	font-size: 22rpx;
	color: #B2BEC3;
	margin-top: 8rpx;
	display: block;
}

/* 最近添加 */
.recent-scroll {
	white-space: nowrap;
	padding-bottom: 16rpx;
}

.recent-item {
	display: inline-block;
	width: 180rpx;
	margin-right: 20rpx;
}

.recent-img {
	width: 180rpx;
	height: 200rpx;
	border-radius: 16rpx;
	background: #E8E8ED;
}

.recent-name {
	font-size: 24rpx;
	color: #636E72;
	display: block;
	margin-top: 8rpx;
	text-align: center;
}
</style>
