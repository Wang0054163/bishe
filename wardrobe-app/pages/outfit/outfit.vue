<template>
	<view class="page-container">
		<!-- 顶部标题区 -->
		<view class="header gradient-bg">
			<text class="header-title">AI 智能穿搭</text>
			<text class="header-desc">基于通义千问大模型，为你提供个性化穿搭建议</text>
		</view>

		<!-- 穿搭模式选择 -->
		<view class="mode-section">
			<view class="mode-card" @tap="goWeather">
				<text class="mode-icon">🌤️</text>
				<view class="mode-info">
					<text class="mode-title">天气穿搭</text>
					<text class="mode-desc">根据实时天气推荐穿搭</text>
				</view>
				<text class="mode-arrow">›</text>
			</view>
			<view class="mode-card" :class="{ active: activeMode === 'occasion' }" @tap="switchMode('occasion')">
				<text class="mode-icon">💼</text>
				<view class="mode-info">
					<text class="mode-title">场合推荐</text>
					<text class="mode-desc">根据场合推荐合适搭配</text>
				</view>
			</view>
			<view class="mode-card" :class="{ active: activeMode === 'style' }" @tap="switchMode('style')">
				<text class="mode-icon">✨</text>
				<view class="mode-info">
					<text class="mode-title">风格搭配</text>
					<text class="mode-desc">根据你的风格喜好推荐</text>
				</view>
			</view>
		</view>

		<!-- 场合选择 -->
		<view class="option-section" v-if="activeMode === 'occasion'">
			<view class="section-header"><text class="section-title">选择场合</text></view>
			<view class="option-grid">
				<view class="option-item" :class="{ selected: selectedOccasion === item }"
					v-for="item in occasions" :key="item" @tap="selectedOccasion = item">
					{{ item }}
				</view>
			</view>
		</view>

		<!-- 风格选择 -->
		<view class="option-section" v-if="activeMode === 'style'">
			<view class="section-header"><text class="section-title">选择风格</text></view>
			<view class="option-grid">
				<view class="option-item" :class="{ selected: selectedStyle === item }"
					v-for="item in styles" :key="item" @tap="selectedStyle = item">
					{{ item }}
				</view>
			</view>
		</view>

		<!-- 环境与温度设置 -->
		<view class="env-section" v-if="activeMode === 'occasion' || activeMode === 'style'">
			<!-- 室内/室外 -->
			<view class="env-row">
				<text class="env-label">🏠 活动环境</text>
				<view class="env-toggle">
					<view class="toggle-item" :class="{ active: envType === 'indoor' }" @tap="envType = 'indoor'">
						<text>室内</text>
					</view>
					<view class="toggle-item" :class="{ active: envType === 'outdoor' }" @tap="envType = 'outdoor'">
						<text>室外</text>
					</view>
				</view>
			</view>
			<!-- 是否考虑温度 -->
			<view class="env-row">
				<text class="env-label">🌡️ 需要考虑温度吗？</text>
				<switch :checked="considerTemp" @change="onTempToggle" color="#6C5CE7" />
			</view>
			<!-- 温度信息展示 -->
			<view class="temp-info" v-if="considerTemp && weatherData.temp">
				<text class="temp-text">📍 {{ weatherData.city || '当前' }}：{{ weatherData.temp }}°C {{ weatherData.text || '' }}，体感{{ weatherData.feelsLike || weatherData.temp }}°C</text>
			</view>
			<view class="temp-info loading-temp" v-else-if="considerTemp && loadingWeather">
				<text class="temp-text">🔄 正在获取天气...</text>
			</view>
		</view>

		<!-- 用户想法输入 -->
		<view class="section" v-if="activeMode === 'occasion' || activeMode === 'style'">
			<view class="user-input-box card">
				<textarea class="user-input" v-model="userInput"
					placeholder="说说你的想法（选填）如：想搭配今天新买的白衬衫、想要显瘦的搭配..."
					:maxlength="100" />
			</view>
		</view>

		<!-- 获取推荐按钮 -->
		<view class="action-section" v-if="activeMode === 'occasion' || activeMode === 'style'">
			<view class="btn-primary" @tap="getRecommendation">
				{{ loading ? '✨ AI分析中...' : '🤖 获取AI穿搭推荐' }}
			</view>
		</view>

		<!-- ==================== AI推荐结果 ==================== -->
		<view class="result-section" v-if="recommendationData">
			<view class="section-header">
				<text class="section-title">AI推荐方案</text>
				<text class="section-sub" v-if="recommendationData.outfitName">{{ recommendationData.outfitName }}</text>
			</view>

			<!-- 推荐的衣物图片展示 -->
			<view class="outfit-images" v-if="recommendationData.clothingItems && recommendationData.clothingItems.length > 0">
				<scroll-view scroll-x class="images-scroll">
					<view class="image-item" v-for="item in recommendationData.clothingItems" :key="item.id">
						<image class="clothing-thumb" :src="getImageUrl(item.imageUrl)" mode="aspectFill"></image>
						<text class="clothing-name">{{ item.name }}</text>
						<text class="clothing-type-tag">{{ getShortType(item.type) }}</text>
					</view>
				</scroll-view>
			</view>

			<!-- 搭配描述 -->
			<view class="result-card card">
				<text class="result-label">推荐穿搭</text>
				<text class="result-text">{{ recommendationData.description }}</text>
				<view class="result-reason" v-if="recommendationData.reason">
					<text class="reason-label">💡 搭配理由</text>
					<text class="reason-text">{{ recommendationData.reason }}</text>
				</view>
			</view>

			<!-- 操作按钮 -->
			<view class="result-actions">
				<view class="action-btn save-btn" @tap="saveCurrentOutfit">
					<text>💾 保存搭配</text>
				</view>
				<view class="action-btn regenerate-btn" @tap="regenerateOutfit">
					<text>🔄 换一套</text>
				</view>
			</view>
		</view>

		<!-- ==================== 最近穿搭 ==================== -->
		<view class="history-section" v-if="historyList.length > 0">
			<view class="section-header">
				<text class="section-title">最近穿搭</text>
			</view>
			<view class="history-item card" v-for="(item, index) in recentHistory" :key="item.id || index" @tap="toggleHistoryDetail(index)">
				<view class="history-header">
					<view class="history-left">
						<text class="history-name">{{ item.name || '穿搭方案' }}</text>
						<text class="history-mode tag tag-primary">{{ item.occasion || item.style || '日常' }}</text>
					</view>
					<text class="history-date">{{ formatTime(item.createTime) }}</text>
				</view>
				<text class="history-desc">{{ item.description }}</text>

				<!-- 展开详情 -->
				<view v-if="expandedHistory === index" class="history-detail">
					<view class="history-reason" v-if="item.reason">
						<text class="reason-text">{{ item.reason }}</text>
					</view>
				</view>
			</view>
		</view>
	</view>
</template>

<script>
import { getOutfitRecommend, saveOutfit, getOutfitHistory, deleteOutfit } from '../../api/index.js'
import config from '../../utils/config.js'

export default {
	data() {
		return {
			activeMode: '',
			loading: false,
			recommendationData: null,
			selectedOccasion: '',
			selectedStyle: '',
			userInput: '',
			previousDescriptions: [],
			expandedHistory: -1,
			envType: 'outdoor',
			considerTemp: false,
			loadingWeather: false,
			weatherData: {},
			occasions: ['日常上班', '商务会议', '约会', '运动健身', '休闲逛街', '聚会派对', '旅行出游'],
			styles: ['简约', '韩系', '日系', '学院风', '街头', '复古', '甜美', '商务'],
			historyList: []
		}
	},
	computed: {
		recentHistory() {
			return this.historyList.slice(0, 3)
		}
	},
	onShow() {
		this.loadHistory()
	},
	methods: {
		goWeather() {
			uni.navigateTo({ url: '/pages/weather/weather' })
		},
		switchMode(mode) {
			this.activeMode = mode
			this.recommendationData = null
			this.previousDescriptions = []
			this.considerTemp = false
			this.envType = 'outdoor'
		},
		onTempToggle(e) {
			this.considerTemp = e.detail.value
			if (this.considerTemp && !this.weatherData.temp) {
				this.fetchWeather()
			}
		},
		async fetchWeather() {
			this.loadingWeather = true
			try {
				const http = require('../../utils/request.js').default
				// 先尝试GPS
				uni.getLocation({
					type: 'gcj02',
					success: async (res) => {
						try {
							const weatherRes = await http.get('/api/weather/location', { longitude: res.longitude, latitude: res.latitude })
							if (weatherRes.data) this.weatherData = weatherRes.data
						} catch (e) {
							await this.fetchWeatherByCity()
						} finally {
							this.loadingWeather = false
						}
					},
					fail: async () => {
						await this.fetchWeatherByCity()
						this.loadingWeather = false
					}
				})
			} catch (e) {
				this.loadingWeather = false
			}
		},
		async fetchWeatherByCity() {
			try {
				const { getWeather } = require('../../api/index.js')
				const res = await getWeather({ city: '北京' })
				if (res.data) this.weatherData = res.data
			} catch (e) { console.error(e) }
		},
		getImageUrl(url) {
			if (!url) return '/static/default-clothing.png'
			if (url.startsWith('/upload/')) return config.BASE_URL + url
			return url
		},
		getShortType(type) {
			if (!type) return ''
			if (type.includes('>')) return type.split('>').pop().trim()
			if (type.includes('-')) return type.split('-').pop().trim()
			return type
		},
		formatTime(time) {
			if (!time) return ''
			if (typeof time === 'string') return time.replace('T', ' ').substring(0, 16)
			if (Array.isArray(time)) {
				const [y, m, d, h = 0, min = 0] = time
				return `${y}-${String(m).padStart(2,'0')}-${String(d).padStart(2,'0')} ${String(h).padStart(2,'0')}:${String(min).padStart(2,'0')}`
			}
			return ''
		},
		async getRecommendation() {
			if (this.loading) return
			if (this.activeMode === 'occasion' && !this.selectedOccasion) {
				return uni.showToast({ title: '请选择场合', icon: 'none' })
			}
			if (this.activeMode === 'style' && !this.selectedStyle) {
				return uni.showToast({ title: '请选择风格', icon: 'none' })
			}

			this.loading = true
			this.recommendationData = null

			try {
				// 构建options，包含场合/风格 + 环境 + 温度
				let optionStr = this.activeMode === 'occasion' ? this.selectedOccasion :
								this.activeMode === 'style' ? this.selectedStyle : ''
				optionStr += `，活动环境：${this.envType === 'indoor' ? '室内（有空调/暖气，温度舒适）' : '室外'}`
				if (this.considerTemp && this.weatherData.temp) {
					optionStr += `，当前室外温度${this.weatherData.temp}°C，体感${this.weatherData.feelsLike || this.weatherData.temp}°C，${this.weatherData.text || ''}`
					if (this.envType === 'indoor') {
						optionStr += '（室内有空调暖气，但出门需要考虑保暖/防晒）'
					}
				} else if (!this.considerTemp) {
					optionStr += '，用户不需要考虑温度，请忽略温度因素'
				}

				// 读取用户偏好
				const prefStr = uni.getStorageSync('userPreferences')
				const preferences = prefStr ? JSON.parse(prefStr) : null

				const res = await getOutfitRecommend({
					mode: this.activeMode,
					options: optionStr,
					userInput: this.userInput || null,
					preferences: preferences,
					excludeDesc: this.previousDescriptions.length > 0 ? this.previousDescriptions.join('；') : null
				})
				this.recommendationData = res.data
				if (res.data && res.data.description) {
					this.previousDescriptions.push(res.data.description)
				}
			} catch (e) {
				console.error('获取推荐失败：', e)
				uni.showToast({ title: e.message || '获取推荐失败', icon: 'none' })
			} finally {
				this.loading = false
			}
		},
		regenerateOutfit() {
			this.getRecommendation()
		},
		async saveCurrentOutfit() {
			if (!this.recommendationData) return

			try {
				uni.showLoading({ title: '保存中...' })
				const data = {
					name: this.recommendationData.outfitName || 'AI推荐搭配',
					description: this.recommendationData.description,
					occasion: this.activeMode === 'occasion' ? this.selectedOccasion : '',
					style: this.activeMode === 'style' ? this.selectedStyle : '',
					items: this.recommendationData.clothingIds ? JSON.stringify(this.recommendationData.clothingIds) : '[]',
					reason: this.recommendationData.reason || ''
				}
				await saveOutfit(data)
				uni.hideLoading()
				uni.showToast({ title: '搭配已保存', icon: 'success' })
				this.loadHistory()
			} catch (e) {
				uni.hideLoading()
				uni.showToast({ title: '保存失败', icon: 'none' })
			}
		},
		async loadHistory() {
			try {
				const res = await getOutfitHistory()
				this.historyList = res.data || []
			} catch (e) {
				console.error('加载历史失败', e)
			}
		},
		toggleHistoryDetail(index) {
			this.expandedHistory = this.expandedHistory === index ? -1 : index
		},
		async deleteHistoryItem(item, index) {
			uni.showModal({
				title: '确认删除',
				content: '确定要删除这条穿搭记录吗？',
				confirmColor: '#E17055',
				success: async (res) => {
					if (res.confirm) {
						try {
							await deleteOutfit(item.id)
							this.historyList.splice(index, 1)
							this.expandedHistory = -1
							uni.showToast({ title: '已删除', icon: 'success' })
						} catch (e) {
							uni.showToast({ title: '删除失败', icon: 'none' })
						}
					}
				}
			})
		}
	}
}
</script>

<style scoped>
.header { padding: 48rpx 32rpx 40rpx; border-radius: 0 0 32rpx 32rpx; }
.header-title { font-size: 40rpx; font-weight: 700; color: #FFF; display: block; }
.header-desc { font-size: 24rpx; color: rgba(255,255,255,0.8); margin-top: 8rpx; display: block; }

.mode-section { padding: 24rpx 32rpx; display: flex; flex-direction: column; gap: 16rpx; }
.mode-card {
	display: flex; align-items: center; background: #FFF;
	padding: 28rpx 24rpx; border-radius: 16rpx;
	border: 2rpx solid transparent; box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.04); transition: all 0.3s;
}
.mode-card.active { border-color: #6C5CE7; background: rgba(108,92,231,0.04); box-shadow: 0 4rpx 20rpx rgba(108,92,231,0.15); }
.mode-icon { font-size: 48rpx; margin-right: 20rpx; }
.mode-info { flex: 1; }
.mode-title { font-size: 30rpx; font-weight: 600; color: #2D3436; display: block; }
.mode-desc { font-size: 24rpx; color: #B2BEC3; margin-top: 4rpx; display: block; }
.mode-arrow { font-size: 40rpx; color: #B2BEC3; }

.option-section { padding: 0 32rpx; }
.section { padding: 0 32rpx; margin-top: 16rpx; }
.section-header { margin-bottom: 16rpx; }
.section-title { font-size: 30rpx; font-weight: 600; color: #2D3436; }
.section-sub { font-size: 24rpx; color: #6C5CE7; margin-left: 16rpx; }
.option-grid { display: flex; flex-wrap: wrap; gap: 16rpx; }
.option-item {
	padding: 16rpx 32rpx; background: #F5F6FA; border-radius: 999rpx;
	font-size: 26rpx; color: #636E72; border: 2rpx solid transparent; transition: all 0.3s;
}
.option-item.selected { background: rgba(108,92,231,0.1); color: #6C5CE7; border-color: #6C5CE7; }

/* 环境与温度 */
.env-section { padding: 16rpx 32rpx; }
.env-row { display: flex; align-items: center; justify-content: space-between; padding: 16rpx 24rpx; background: #FFF; border-radius: 12rpx; margin-bottom: 12rpx; box-shadow: 0 2rpx 8rpx rgba(0,0,0,0.03); }
.env-label { font-size: 28rpx; color: #2D3436; font-weight: 500; }
.env-toggle { display: flex; gap: 0; background: #F5F6FA; border-radius: 999rpx; overflow: hidden; }
.toggle-item { padding: 12rpx 32rpx; font-size: 26rpx; color: #636E72; transition: all 0.3s; }
.toggle-item.active { background: #6C5CE7; color: #FFF; border-radius: 999rpx; }
.temp-info { padding: 16rpx 24rpx; background: rgba(108,92,231,0.06); border-radius: 12rpx; margin-bottom: 12rpx; }
.temp-text { font-size: 24rpx; color: #6C5CE7; }
.loading-temp { background: rgba(108,92,231,0.04); }

.user-input-box { padding: 0 !important; }
.user-input { width: 100%; height: 120rpx; font-size: 26rpx; padding: 16rpx 20rpx; box-sizing: border-box; line-height: 1.6; color: #2D3436; }

.action-section { padding: 32rpx; }

/* ===== 推荐结果 ===== */
.result-section { padding: 0 32rpx 24rpx; }
.outfit-images { margin-bottom: 20rpx; }
.images-scroll { white-space: nowrap; }
.image-item { display: inline-flex; flex-direction: column; align-items: center; width: 200rpx; margin-right: 20rpx; }
.clothing-thumb { width: 180rpx; height: 180rpx; border-radius: 16rpx; background: #F5F6FA; border: 2rpx solid #EAEAEA; }
.clothing-name { font-size: 22rpx; color: #2D3436; margin-top: 8rpx; max-width: 180rpx; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.clothing-type-tag { font-size: 20rpx; color: #6C5CE7; background: rgba(108,92,231,0.08); padding: 2rpx 12rpx; border-radius: 999rpx; margin-top: 4rpx; }

.result-card { margin-bottom: 20rpx; }
.result-label { font-size: 24rpx; color: #B2BEC3; display: block; margin-bottom: 8rpx; }
.result-text { font-size: 28rpx; color: #2D3436; line-height: 1.8; white-space: pre-wrap; }
.result-reason { margin-top: 20rpx; padding-top: 20rpx; border-top: 1rpx solid #F0F0F0; }
.reason-label { font-size: 24rpx; color: #6C5CE7; display: block; margin-bottom: 8rpx; font-weight: 600; }
.reason-text { font-size: 26rpx; color: #636E72; line-height: 1.8; }

.result-actions { display: flex; gap: 20rpx; }
.action-btn { flex: 1; text-align: center; padding: 24rpx 0; border-radius: 16rpx; font-size: 28rpx; font-weight: 600; transition: all 0.3s; }
.save-btn { background: #6C5CE7; color: #FFF; }
.regenerate-btn { background: #F5F6FA; color: #636E72; border: 2rpx solid #E0E0E0; }

/* ===== 历史穿搭 ===== */
.history-section { padding: 24rpx 32rpx; }
.history-item { margin-bottom: 16rpx; }
.history-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 12rpx; }
.history-left { display: flex; align-items: center; gap: 12rpx; }
.history-name { font-size: 28rpx; font-weight: 600; color: #2D3436; }
.history-date { font-size: 24rpx; color: #B2BEC3; }
.history-desc { font-size: 26rpx; color: #636E72; line-height: 1.6; }
.history-detail { margin-top: 20rpx; padding-top: 20rpx; border-top: 1rpx solid #F0F0F0; }
.history-reason { margin-bottom: 16rpx; }
.history-actions { display: flex; gap: 16rpx; justify-content: flex-end; }
.action-btn-sm { padding: 12rpx 28rpx; border-radius: 999rpx; font-size: 24rpx; }
.delete-btn { background: rgba(225,112,85,0.1); color: #E17055; }
</style>
