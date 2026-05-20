<template>
	<view class="page-container">
		<!-- 天气信息卡片 -->
		<view class="weather-card gradient-bg">
			<view class="weather-main">
				<text class="weather-temp">{{ weather.temp || '--' }}°</text>
				<view class="weather-detail">
					<text class="weather-text">{{ weather.text || '获取中...' }}</text>
					<text class="weather-location" @tap="getGPSLocation">📍 {{ weather.city || '定位中...' }}</text>
				</view>
			</view>
			<view class="weather-extra">
				<view class="extra-item"><text class="extra-label">湿度</text><text class="extra-value">{{ weather.humidity || '--' }}%</text></view>
				<view class="extra-item"><text class="extra-label">风力</text><text class="extra-value">{{ weather.windScale || '--' }}级</text></view>
				<view class="extra-item"><text class="extra-label">体感</text><text class="extra-value">{{ weather.feelsLike || '--' }}°</text></view>
			</view>
		</view>

		<!-- 日期选择器 -->
		<view class="date-section">
			<scroll-view scroll-x class="date-scroll">
				<view class="date-item" :class="{ active: selectedDate === index }"
					v-for="(item, index) in dateOptions" :key="index" @tap="selectDate(index)">
					<text class="date-label">{{ item.label }}</text>
					<text class="date-temp" v-if="item.temp">{{ item.temp }}</text>
					<text class="date-weather" v-if="item.weather">{{ item.weather }}</text>
				</view>
			</scroll-view>
		</view>

		<!-- 用户想法输入 -->
		<view class="section">
			<view class="user-input-box card">
				<textarea class="user-input" v-model="userInput"
					placeholder="说说你的想法（选填）如：今天想穿得帅气一点、想要休闲风... /今天想穿的漂亮一点..."
					:maxlength="100" />
			</view>
		</view>

		<!-- AI穿搭建议 -->
		<view class="section">
			<view class="section-header">
				<text class="section-title">🤖 {{ dateOptions[selectedDate] ? dateOptions[selectedDate].label : '今天' }}的穿搭建议</text>
			</view>

			<view v-if="outfitData">
				<!-- 衣物图片 -->
				<view class="outfit-images" v-if="outfitData.clothingItems && outfitData.clothingItems.length > 0">
					<scroll-view scroll-x class="images-scroll">
						<view class="image-item" v-for="item in outfitData.clothingItems" :key="item.id">
							<image class="clothing-thumb" :src="getImageUrl(item.imageUrl)" mode="aspectFill"></image>
							<text class="clothing-name">{{ item.name }}</text>
							<text class="clothing-type-tag">{{ item.type }}</text>
						</view>
					</scroll-view>
				</view>

				<view class="result-card card">
					<text class="outfit-name" v-if="outfitData.outfitName">{{ outfitData.outfitName }}</text>
					<text class="result-text">{{ outfitData.description }}</text>
					<view class="result-reason" v-if="outfitData.reason">
						<text class="reason-label">💡 搭配理由</text>
						<text class="reason-text">{{ outfitData.reason }}</text>
					</view>
				</view>

				<view class="result-actions">
					<view class="action-btn save-btn" @tap="saveCurrentOutfit"><text>💾 保存搭配</text></view>
					<view class="action-btn regenerate-btn" @tap="regenerateOutfit"><text>🔄 重新生成</text></view>
				</view>
			</view>

			<view class="card" v-else>
				<view class="btn-primary" @tap="getAiAdvice">
					{{ loading ? '✨ AI分析中...' : '获取穿搭建议' }}
				</view>
			</view>
		</view>

		<!-- 未来天气 -->
		<view class="section">
			<view class="section-header"><text class="section-title">未来天气</text></view>
			<view class="forecast-list card">
				<view class="forecast-item" v-for="(item, index) in forecast" :key="index">
					<text class="forecast-date">{{ item.date }}</text>
					<text class="forecast-icon">{{ item.icon }}</text>
					<text class="forecast-temp">{{ item.tempMin }}° ~ {{ item.tempMax }}°</text>
				</view>
			</view>
		</view>
	</view>
</template>

<script>
import { getWeather, getWeatherForecast, getOutfitRecommend, saveOutfit } from '../../api/index.js'
import http from '../../utils/request.js'
import config from '../../utils/config.js'

export default {
	data() {
		return {
			loading: false,
			weather: {},
			outfitData: null,
			forecast: [],
			selectedDate: 0,
			userInput: '',
			previousDescriptions: [],
			dateOptions: [
				{ label: '今天', temp: '', weather: '' },
				{ label: '明天', temp: '', weather: '' },
				{ label: '后天', temp: '', weather: '' },
				{ label: '大后天', temp: '', weather: '' }
			]
		}
	},
	onLoad() {
		this.getGPSLocation()
	},
	methods: {
		getImageUrl(url) {
			if (!url) return '/static/default-clothing.png'
			if (url.startsWith('/upload/')) return config.BASE_URL + url
			return url
		},
		getGPSLocation() {
			uni.getLocation({
				type: 'gcj02',
				success: async (res) => {
					try {
						const weatherRes = await http.get('/api/weather/location', { longitude: res.longitude, latitude: res.latitude })
						if (weatherRes.data) {
							this.weather = weatherRes.data
							this.loadForecast(weatherRes.data.city)
						}
					} catch (e) {
						this.loadWeatherByCity('北京')
					}
				},
				fail: () => {
					this.loadWeatherByCity('北京')
					uni.showToast({ title: '定位失败，已切换默认城市', icon: 'none' })
				}
			})
		},
		async loadWeatherByCity(city) {
			try {
				const res = await getWeather({ city })
				if (res.data) this.weather = res.data
			} catch (e) { console.error(e) }
			this.loadForecast(city)
		},
		async loadForecast(city) {
			try {
				const res = await getWeatherForecast({ city: city || '北京' })
				if (res.data && Array.isArray(res.data)) {
					this.forecast = res.data
					const dayLabels = ['今天', '明天', '后天', '大后天']
					this.dateOptions = res.data.map((f, i) => ({
						label: dayLabels[i] || f.date,
						temp: `${f.tempMin}°~${f.tempMax}°`,
						weather: f.icon || ''
					}))
					if (this.dateOptions.length === 0) {
						this.dateOptions = [{ label: '今天', temp: '', weather: '' }]
					}
				}
			} catch (e) { console.error(e) }
		},
		selectDate(index) {
			this.selectedDate = index
			this.outfitData = null
			this.previousDescriptions = []
		},
		async getAiAdvice() {
			if (this.loading) return
			this.loading = true
			this.outfitData = null

			try {
				const dateInfo = this.dateOptions[this.selectedDate]
				let options = null
				if (this.selectedDate === 0 && this.weather.temp) {
					// 今天：发送实时天气信息
					options = `当前温度${this.weather.temp}°C，体感${this.weather.feelsLike || this.weather.temp}°C，湿度${this.weather.humidity || '--'}%，${this.weather.text || ''}`
				} else if (this.selectedDate > 0 && dateInfo) {
					// 未来几天
					options = `${dateInfo.label}天气：${dateInfo.temp} ${dateInfo.weather}`
				}

				// 读取用户偏好
				const prefStr = uni.getStorageSync('userPreferences')
				const preferences = prefStr ? JSON.parse(prefStr) : null

				const res = await getOutfitRecommend({
					mode: 'weather',
					options: options,
					userInput: this.userInput || null,
					preferences: preferences,
					excludeDesc: this.previousDescriptions.length > 0 ? this.previousDescriptions.join('；') : null
				})
				this.outfitData = res.data
				// 记录已生成的搭配描述
				if (res.data && res.data.description) {
					this.previousDescriptions.push(res.data.description)
				}
			} catch (e) {
				uni.showToast({ title: '获取建议失败', icon: 'none' })
			} finally {
				this.loading = false
			}
		},
		regenerateOutfit() {
			this.getAiAdvice()
		},
		async saveCurrentOutfit() {
			if (!this.outfitData) return
			try {
				uni.showLoading({ title: '保存中...' })
				await saveOutfit({
					name: this.outfitData.outfitName || 'AI天气穿搭',
					description: this.outfitData.description,
					occasion: this.dateOptions[this.selectedDate]?.label || '日常',
					items: this.outfitData.clothingIds ? JSON.stringify(this.outfitData.clothingIds) : '[]',
					reason: this.outfitData.reason || ''
				})
				uni.hideLoading()
				uni.showToast({ title: '搭配已保存', icon: 'success' })
			} catch (e) {
				uni.hideLoading()
				uni.showToast({ title: '保存失败', icon: 'none' })
			}
		}
	}
}
</script>

<style scoped>
.weather-card { margin: 24rpx 32rpx; border-radius: 24rpx; padding: 40rpx 32rpx; }
.weather-main { display: flex; align-items: center; margin-bottom: 32rpx; }
.weather-temp { font-size: 96rpx; font-weight: 200; color: #FFF; margin-right: 24rpx; line-height: 1; }
.weather-text { font-size: 32rpx; color: #FFF; font-weight: 600; display: block; }
.weather-location { font-size: 24rpx; color: rgba(255,255,255,0.8); margin-top: 6rpx; display: block; }
.weather-extra { display: flex; justify-content: space-around; background: rgba(255,255,255,0.15); border-radius: 16rpx; padding: 20rpx 0; }
.extra-item { text-align: center; }
.extra-label { font-size: 22rpx; color: rgba(255,255,255,0.7); display: block; }
.extra-value { font-size: 28rpx; color: #FFF; font-weight: 600; margin-top: 4rpx; display: block; }

.date-section { padding: 0 32rpx; margin-bottom: 16rpx; }
.date-scroll { white-space: nowrap; }
.date-item {
	display: inline-flex; flex-direction: column; align-items: center; justify-content: center;
	width: 150rpx; height: 140rpx; margin-right: 16rpx; border-radius: 20rpx;
	background: #FFF; border: 2rpx solid #EAEAEA; transition: all 0.3s;
}
.date-item.active {
	background: linear-gradient(135deg, #6C5CE7, #a855f7);
	border-color: #6C5CE7; box-shadow: 0 4rpx 20rpx rgba(108,92,231,0.3);
}
.date-label { font-size: 26rpx; font-weight: 600; color: #2D3436; }
.date-item.active .date-label { color: #FFF; }
.date-temp { font-size: 20rpx; color: #636E72; margin-top: 4rpx; }
.date-item.active .date-temp { color: rgba(255,255,255,0.8); }
.date-weather { font-size: 24rpx; margin-top: 2rpx; }

/* 用户输入 */
.user-input-box { padding: 0 !important; }
.user-input { width: 100%; height: 120rpx; font-size: 26rpx; padding: 16rpx 20rpx; box-sizing: border-box; line-height: 1.6; color: #2D3436; }

.section { padding: 0 32rpx; margin-bottom: 24rpx; }
.section-header { margin-bottom: 16rpx; }
.section-title { font-size: 30rpx; font-weight: 600; color: #2D3436; }

.outfit-images { margin-bottom: 20rpx; }
.images-scroll { white-space: nowrap; }
.image-item { display: inline-flex; flex-direction: column; align-items: center; width: 200rpx; margin-right: 20rpx; }
.clothing-thumb { width: 180rpx; height: 180rpx; border-radius: 16rpx; background: #F5F6FA; border: 2rpx solid #EAEAEA; }
.clothing-name { font-size: 22rpx; color: #2D3436; margin-top: 8rpx; max-width: 180rpx; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.clothing-type-tag { font-size: 20rpx; color: #6C5CE7; background: rgba(108,92,231,0.08); padding: 2rpx 12rpx; border-radius: 999rpx; margin-top: 4rpx; }

.result-card { margin-bottom: 20rpx; }
.outfit-name { font-size: 30rpx; font-weight: 700; color: #6C5CE7; display: block; margin-bottom: 12rpx; }
.result-text { font-size: 28rpx; color: #2D3436; line-height: 1.8; white-space: pre-wrap; }
.result-reason { margin-top: 20rpx; padding-top: 20rpx; border-top: 1rpx solid #F0F0F0; }
.reason-label { font-size: 24rpx; color: #6C5CE7; display: block; margin-bottom: 8rpx; font-weight: 600; }
.reason-text { font-size: 26rpx; color: #636E72; line-height: 1.8; }

.result-actions { display: flex; gap: 20rpx; margin-bottom: 24rpx; }
.action-btn { flex: 1; text-align: center; padding: 24rpx 0; border-radius: 16rpx; font-size: 28rpx; font-weight: 600; }
.save-btn { background: #6C5CE7; color: #FFF; }
.regenerate-btn { background: #F5F6FA; color: #636E72; border: 2rpx solid #E0E0E0; }

.forecast-list { padding: 0; }
.forecast-item { display: flex; align-items: center; justify-content: space-between; padding: 24rpx; border-bottom: 1rpx solid #F5F6FA; }
.forecast-item:last-child { border-bottom: none; }
.forecast-date { font-size: 28rpx; color: #636E72; width: 120rpx; }
.forecast-icon { font-size: 36rpx; }
.forecast-temp { font-size: 28rpx; color: #2D3436; font-weight: 500; }
</style>
