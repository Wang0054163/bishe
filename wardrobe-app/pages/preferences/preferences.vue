<template>
	<view class="page-container">
		<view class="header gradient-bg">
			<text class="header-title">偏好设置</text>
			<text class="header-desc">设置你的穿搭偏好，AI会根据偏好为你推荐</text>
		</view>

		<!-- 喜欢的颜色 -->
		<view class="pref-section">
			<view class="section-header">
				<text class="section-title">🎨 喜欢的颜色</text>
				<text class="section-hint">可多选</text>
			</view>
			<view class="option-grid">
				<view class="color-item" :class="{ selected: selectedColors.includes(c.name) }"
					v-for="c in colorOptions" :key="c.name" @tap="toggleColor(c.name)">
					<view class="color-dot" :style="{ background: c.hex }"></view>
					<text class="color-name">{{ c.name }}</text>
				</view>
			</view>
		</view>

		<!-- 喜欢的面料 -->
		<view class="pref-section">
			<view class="section-header">
				<text class="section-title">🧵 喜欢的面料</text>
				<text class="section-hint">可多选</text>
			</view>
			<view class="tag-grid">
				<view class="tag-item" :class="{ selected: selectedFabrics.includes(f) }"
					v-for="f in fabricOptions" :key="f" @tap="toggleFabric(f)">
					{{ f }}
				</view>
			</view>
		</view>

		<!-- 喜欢的风格 -->
		<view class="pref-section">
			<view class="section-header">
				<text class="section-title">✨ 喜欢的风格</text>
				<text class="section-hint">可多选</text>
			</view>
			<view class="tag-grid">
				<view class="tag-item" :class="{ selected: selectedStyles.includes(s) }"
					v-for="s in styleOptions" :key="s" @tap="toggleStyle(s)">
					{{ s }}
				</view>
			</view>
		</view>

		<!-- 其他偏好 -->
		<view class="pref-section">
			<view class="section-header">
				<text class="section-title">💡 其他偏好</text>
			</view>
			<view class="switch-group">
				<view class="switch-row">
					<text class="switch-label">更喜欢穿新衣服</text>
					<switch :checked="preferNew" @change="preferNew = $event.detail.value" color="#6C5CE7" />
				</view>
				<view class="switch-row">
					<text class="switch-label">喜欢层次感搭配</text>
					<switch :checked="preferLayering" @change="preferLayering = $event.detail.value" color="#6C5CE7" />
				</view>
				<view class="switch-row">
					<text class="switch-label">注重舒适度优先</text>
					<switch :checked="preferComfort" @change="preferComfort = $event.detail.value" color="#6C5CE7" />
				</view>
			</view>
		</view>

		<!-- 保存按钮 -->
		<view class="save-section">
			<view class="btn-primary" @tap="savePreferences">💾 保存偏好设置</view>
		</view>
	</view>
</template>

<script>
export default {
	data() {
		return {
			selectedColors: [],
			selectedFabrics: [],
			selectedStyles: [],
			preferNew: false,
			preferLayering: false,
			preferComfort: false,
			colorOptions: [
				{ name: '黑色', hex: '#2D3436' },
				{ name: '白色', hex: '#FAFAFA' },
				{ name: '灰色', hex: '#B2BEC3' },
				{ name: '米色', hex: '#DFD3C3' },
				{ name: '棕色', hex: '#8D6E63' },
				{ name: '卡其', hex: '#C8B88A' },
				{ name: '藏青', hex: '#2C3E50' },
				{ name: '蓝色', hex: '#3498DB' },
				{ name: '红色', hex: '#E74C3C' },
				{ name: '粉色', hex: '#FD79A8' },
				{ name: '绿色', hex: '#00B894' },
				{ name: '紫色', hex: '#6C5CE7' },
				{ name: '橙色', hex: '#E17055' },
				{ name: '黄色', hex: '#FDCB6E' }
			],
			fabricOptions: ['纯棉', '亚麻', '真丝', '雪纺', '牛仔', '针织', '羊毛', '皮革', '涤纶', '尼龙', '天鹅绒', '灯芯绒'],
			styleOptions: ['简约', '韩系', '日系', '学院风', '街头', '复古', '甜美', '商务', '运动', '法式', '优雅', '中性']
		}
	},
	onLoad() {
		this.loadPreferences()
	},
	methods: {
		toggleColor(name) {
			const idx = this.selectedColors.indexOf(name)
			if (idx > -1) this.selectedColors.splice(idx, 1)
			else this.selectedColors.push(name)
		},
		toggleFabric(f) {
			const idx = this.selectedFabrics.indexOf(f)
			if (idx > -1) this.selectedFabrics.splice(idx, 1)
			else this.selectedFabrics.push(f)
		},
		toggleStyle(s) {
			const idx = this.selectedStyles.indexOf(s)
			if (idx > -1) this.selectedStyles.splice(idx, 1)
			else this.selectedStyles.push(s)
		},
		loadPreferences() {
			const saved = uni.getStorageSync('userPreferences')
			if (saved) {
				const prefs = JSON.parse(saved)
				this.selectedColors = prefs.colors || []
				this.selectedFabrics = prefs.fabrics || []
				this.selectedStyles = prefs.styles || []
				this.preferNew = prefs.preferNew || false
				this.preferLayering = prefs.preferLayering || false
				this.preferComfort = prefs.preferComfort || false
			}
		},
		savePreferences() {
			const prefs = {
				colors: this.selectedColors,
				fabrics: this.selectedFabrics,
				styles: this.selectedStyles,
				preferNew: this.preferNew,
				preferLayering: this.preferLayering,
				preferComfort: this.preferComfort
			}
			uni.setStorageSync('userPreferences', JSON.stringify(prefs))
			uni.showToast({ title: '偏好已保存', icon: 'success' })
			setTimeout(() => uni.navigateBack(), 800)
		}
	}
}
</script>

<style scoped>
.header { padding: 48rpx 32rpx 40rpx; border-radius: 0 0 32rpx 32rpx; }
.header-title { font-size: 40rpx; font-weight: 700; color: #FFF; display: block; }
.header-desc { font-size: 24rpx; color: rgba(255,255,255,0.8); margin-top: 8rpx; display: block; }

.pref-section { padding: 24rpx 32rpx; }
.section-header { display: flex; align-items: center; justify-content: space-between; margin-bottom: 16rpx; }
.section-title { font-size: 30rpx; font-weight: 600; color: #2D3436; }
.section-hint { font-size: 22rpx; color: #B2BEC3; }

.option-grid { display: flex; flex-wrap: wrap; gap: 16rpx; }
.color-item {
	display: flex; align-items: center; gap: 8rpx;
	padding: 12rpx 20rpx; background: #FFF; border-radius: 999rpx;
	border: 2rpx solid #E8E8E8; transition: all 0.3s;
}
.color-item.selected { border-color: #6C5CE7; background: rgba(108,92,231,0.06); }
.color-dot { width: 28rpx; height: 28rpx; border-radius: 50%; border: 2rpx solid rgba(0,0,0,0.1); }
.color-name { font-size: 24rpx; color: #2D3436; }

.tag-grid { display: flex; flex-wrap: wrap; gap: 16rpx; }
.tag-item {
	padding: 14rpx 28rpx; background: #F5F6FA; border-radius: 999rpx;
	font-size: 26rpx; color: #636E72; border: 2rpx solid transparent; transition: all 0.3s;
}
.tag-item.selected { background: rgba(108,92,231,0.1); color: #6C5CE7; border-color: #6C5CE7; }

.switch-group { background: #FFF; border-radius: 16rpx; overflow: hidden; box-shadow: 0 2rpx 8rpx rgba(0,0,0,0.03); }
.switch-row {
	display: flex; align-items: center; justify-content: space-between;
	padding: 24rpx; border-bottom: 1rpx solid #F5F6FA;
}
.switch-row:last-child { border-bottom: none; }
.switch-label { font-size: 28rpx; color: #2D3436; }

.save-section { padding: 32rpx; }
</style>
