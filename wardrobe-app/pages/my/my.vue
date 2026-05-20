<template>
	<view class="page-container">
		<!-- 用户信息头部 -->
		<view class="profile-header gradient-bg">
			<view class="profile-info">
				<image class="profile-avatar" :src="avatarFullUrl" mode="aspectFill" @tap="changeAvatar"></image>
				<view class="profile-detail">
					<text class="profile-name">{{ userInfo.nickname || userInfo.username || '未登录' }}</text>
					<text class="profile-id" v-if="userInfo.phone">{{ userInfo.phone }}</text>
					<text class="profile-login" v-else-if="!userInfo.nickname && !userInfo.username" @tap="goLogin">点击登录 ></text>
				</view>
			</view>
		</view>

		<!-- 数据统计 -->
		<view class="stats-bar">
			<view class="stats-item">
				<text class="stats-num">{{ stats.clothes || 0 }}</text>
				<text class="stats-label">衣物数</text>
			</view>
			<view class="stats-divider"></view>
			<view class="stats-item">
				<text class="stats-num">{{ stats.outfits || 0 }}</text>
				<text class="stats-label">搭配数</text>
			</view>
			<view class="stats-divider"></view>
			<view class="stats-item">
				<text class="stats-num">{{ stats.days || 0 }}</text>
				<text class="stats-label">使用天数</text>
			</view>
		</view>

		<!-- 功能菜单 -->
		<view class="menu-section">
			<view class="menu-group card">
				<view class="menu-item" @tap="goPage('/pages/wardrobe/wardrobe')">
					<text class="menu-icon">👔</text>
					<text class="menu-text">我的衣橱</text>
					<text class="menu-arrow">></text>
				</view>
				<view class="menu-divider"></view>
				<view class="menu-item" @tap="goPage('/pages/weather/weather')">
					<text class="menu-icon">🌤️</text>
					<text class="menu-text">天气穿搭</text>
					<text class="menu-arrow">></text>
				</view>
				<view class="menu-divider"></view>
				<view class="menu-item" @tap="goPage('/pages/saved-outfits/saved-outfits')">
					<text class="menu-icon">✨</text>
					<text class="menu-text">搭配方案</text>
					<text class="menu-arrow">></text>
				</view>
			</view>

			<view class="menu-group card">
				<view class="menu-item" @tap="goPage('/pages/preferences/preferences')">
					<text class="menu-icon">⚙️</text>
					<text class="menu-text">偏好设置</text>
					<text class="menu-arrow">></text>
				</view>
				<view class="menu-divider"></view>
				<view class="menu-item" @tap="showNotification">
					<text class="menu-icon">🔔</text>
					<text class="menu-text">消息通知</text>
					<text class="menu-arrow">></text>
				</view>
				<view class="menu-divider"></view>
				<view class="menu-item" @tap="goPage('/pages/feedback/feedback')">
					<text class="menu-icon">💬</text>
					<text class="menu-text">意见反馈</text>
					<text class="menu-arrow">></text>
				</view>
			</view>

			<view class="menu-group card">
				<view class="menu-item">
					<text class="menu-icon">📖</text>
					<text class="menu-text">使用帮助</text>
					<text class="menu-arrow">></text>
				</view>
				<view class="menu-divider"></view>
				<view class="menu-item">
					<text class="menu-icon">ℹ️</text>
					<text class="menu-text">关于我们</text>
					<text class="menu-arrow">></text>
				</view>
			</view>
		</view>

		<!-- 退出登录 -->
		<view class="logout-section" v-if="userInfo.nickname || userInfo.username">
			<view class="btn-outline" @tap="handleLogout">退出登录</view>
		</view>
	</view>
</template>

<script>
import config from '../../utils/config.js'
import { uploadAvatar, getWardrobeStats, getOutfitCount } from '../../api/index.js'

export default {
	data() {
		return {
			userInfo: {},
			stats: {
				clothes: 0,
				outfits: 0,
				days: 0
			}
		}
	},
	onShow() {
		this.loadUserInfo()
		this.loadStats()
	},
	computed: {
		avatarFullUrl() {
			const avatar = this.userInfo.avatar
			if (!avatar || avatar.includes('default')) return '/static/default-avatar.png'
			if (avatar.startsWith('/upload/')) return config.BASE_URL + avatar
			if (avatar.startsWith('http')) return avatar
			return '/static/default-avatar.png'
		}
	},
	methods: {
		loadUserInfo() {
			const info = uni.getStorageSync('userInfo')
			if (info) {
				this.userInfo = JSON.parse(info)
				// 计算使用天数
				if (this.userInfo.createTime) {
					const created = new Date(this.userInfo.createTime)
					const now = new Date()
					this.stats.days = Math.max(1, Math.ceil((now - created) / (1000 * 60 * 60 * 24)))
				}
			}
		},
		async loadStats() {
			try {
				const [clothRes, outfitRes] = await Promise.all([
					getWardrobeStats(),
					getOutfitCount()
				])
				if (clothRes.data) this.stats.clothes = clothRes.data.total || 0
				if (outfitRes.data) this.stats.outfits = typeof outfitRes.data === 'number' ? outfitRes.data : (outfitRes.data.count || 0)
			} catch (e) {
				console.error('加载统计失败', e)
			}
		},
		showNotification() {
			uni.navigateTo({ url: '/pages/notification/notification' })
		},
		changeAvatar() {
			if (!this.userInfo.nickname && !this.userInfo.username) {
				return this.goLogin()
			}
			uni.chooseImage({
				count: 1,
				sizeType: ['compressed'],
				sourceType: ['album', 'camera'],
				success: async (res) => {
					const filePath = res.tempFilePaths[0]
					uni.showLoading({ title: '上传中...' })
					try {
						const uploadRes = await uploadAvatar(filePath)
						if (uploadRes.data && uploadRes.data.avatar) {
							this.userInfo.avatar = uploadRes.data.avatar
							// 更新本地存储
							uni.setStorageSync('userInfo', JSON.stringify(this.userInfo))
							uni.showToast({ title: '头像已更新', icon: 'success' })
						}
					} catch (e) {
						uni.showToast({ title: '上传失败', icon: 'none' })
					} finally {
						uni.hideLoading()
					}
				}
			})
		},
		goLogin() {
			uni.navigateTo({ url: '/pages/login/login' })
		},
		goPage(url) {
			if (url.includes('wardrobe')) {
				uni.switchTab({ url })
			} else {
				uni.navigateTo({ url })
			}
		},
		handleLogout() {
			uni.showModal({
				title: '提示',
				content: '确定要退出登录吗？',
				success: (res) => {
					if (res.confirm) {
						uni.removeStorageSync('token')
						uni.removeStorageSync('userInfo')
						this.userInfo = {}
						uni.showToast({ title: '已退出登录', icon: 'success' })
					}
				}
			})
		}
	}
}
</script>

<style scoped>
.profile-header {
	padding: 60rpx 32rpx 48rpx;
	border-radius: 0 0 32rpx 32rpx;
}

.profile-info {
	display: flex;
	align-items: center;
}

.profile-avatar {
	width: 120rpx;
	height: 120rpx;
	border-radius: 50%;
	border: 4rpx solid rgba(255, 255, 255, 0.5);
	margin-right: 24rpx;
	background: rgba(255, 255, 255, 0.2);
}

.profile-name {
	font-size: 36rpx;
	font-weight: 700;
	color: #FFFFFF;
	display: block;
}

.profile-id {
	font-size: 24rpx;
	color: rgba(255, 255, 255, 0.7);
	margin-top: 6rpx;
	display: block;
}

.profile-login {
	font-size: 26rpx;
	color: rgba(255, 255, 255, 0.9);
	margin-top: 6rpx;
	display: block;
}

/* 统计 */
.stats-bar {
	display: flex;
	align-items: center;
	background: #FFFFFF;
	margin: -24rpx 32rpx 0;
	border-radius: 16rpx;
	padding: 28rpx 0;
	box-shadow: 0 4rpx 20rpx rgba(0, 0, 0, 0.08);
	position: relative;
	z-index: 1;
}

.stats-item {
	flex: 1;
	text-align: center;
}

.stats-num {
	font-size: 36rpx;
	font-weight: 700;
	color: #6C5CE7;
	display: block;
}

.stats-label {
	font-size: 22rpx;
	color: #B2BEC3;
	margin-top: 4rpx;
	display: block;
}

.stats-divider {
	width: 1rpx;
	height: 48rpx;
	background: #E8E8ED;
}

/* 菜单 */
.menu-section {
	padding: 24rpx 32rpx 0;
}

.menu-group {
	padding: 0;
	overflow: hidden;
}

.menu-item {
	display: flex;
	align-items: center;
	padding: 28rpx 24rpx;
}

.menu-icon {
	font-size: 36rpx;
	margin-right: 20rpx;
}

.menu-text {
	flex: 1;
	font-size: 28rpx;
	color: #2D3436;
}

.menu-arrow {
	font-size: 28rpx;
	color: #B2BEC3;
}

.menu-divider {
	height: 1rpx;
	background: #F5F6FA;
	margin: 0 24rpx;
}

/* 退出 */
.logout-section {
	padding: 40rpx 32rpx;
}
</style>
