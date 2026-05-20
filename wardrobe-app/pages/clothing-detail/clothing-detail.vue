<template>
	<view class="page-container">
		<view class="detail-img-wrap">
			<image class="detail-img" :src="getImageUrl(clothing.imageUrl)" mode="aspectFit"></image>
		</view>

		<view class="detail-content">
			<view class="detail-header">
				<text class="detail-name">{{ clothing.name || '衣物详情' }}</text>
				<text class="detail-type tag tag-primary">{{ clothing.type }}</text>
			</view>

			<view class="detail-info card">
				<view class="info-row">
					<text class="info-label">颜色</text>
					<text class="info-value">{{ clothing.color || '未设置' }}</text>
				</view>
				<view class="divider"></view>
				<view class="info-row">
					<text class="info-label">适用季节</text>
					<text class="info-value">{{ clothing.season || '未设置' }}</text>
				</view>
				<view class="divider"></view>
				<view class="info-row">
					<text class="info-label">标签</text>
					<text class="info-value">{{ clothing.tags || '未设置' }}</text>
				</view>
				<view class="divider"></view>
				<view class="info-row">
					<text class="info-label">添加时间</text>
					<text class="info-value">{{ formatTime(clothing.createTime) }}</text>
				</view>
			</view>

			<view class="detail-remark card" v-if="clothing.remark">
				<view class="card-title">备注</view>
				<text class="remark-text">{{ clothing.remark }}</text>
			</view>

			<view class="action-buttons">
				<view class="btn-primary" @tap="editClothing" style="margin-bottom: 20rpx;">编辑信息</view>
				<view class="btn-outline" style="color: #E17055; border-color: #E17055;" @tap="deleteClothing">删除衣物</view>
			</view>
		</view>
	</view>
</template>

<script>
import { getClothingDetail, deleteClothing, updateClothing } from '../../api/index.js'
import config from '../../utils/config.js'

export default {
	data() {
		return {
			clothingId: '',
			clothing: {},
			loading: false
		}
	},
	onLoad(options) {
		if (options.id) {
			this.clothingId = options.id
			this.loadClothingDetail()
		}
	},
	methods: {
		getImageUrl(url) {
			if (!url) return '/static/default-clothing.png'
			if (url.startsWith('/upload/')) {
				return config.BASE_URL + url
			}
			return url
		},
		formatTime(time) {
			if (!time) return '未知'
			// 后端返回的可能是 "2026-03-16T20:30:00" 或者数组格式
			if (typeof time === 'string') {
				return time.replace('T', ' ').substring(0, 16)
			}
			if (Array.isArray(time)) {
				// MyBatis-Plus 的 LocalDateTime 序列化为数组 [year,month,day,hour,minute,second]
				const [y, m, d, h = 0, min = 0] = time
				return `${y}-${String(m).padStart(2,'0')}-${String(d).padStart(2,'0')} ${String(h).padStart(2,'0')}:${String(min).padStart(2,'0')}`
			}
			return '未知'
		},
		async loadClothingDetail() {
			if (this.loading) return

			this.loading = true
			try {
				const res = await getClothingDetail(this.clothingId)
				this.clothing = res.data
			} catch (e) {
				console.error('加载衣物详情失败：', e)
				uni.showToast({
					title: '加载失败',
					icon: 'none'
				})
			} finally {
				this.loading = false
			}
		},
		editClothing() {
			// 跳转到编辑页面，传递衣物ID
			uni.navigateTo({
				url: `/pages/edit-clothing/edit-clothing?id=${this.clothingId}`
			})
		},
		deleteClothing() {
			uni.showModal({
				title: '确认删除',
				content: '确定要删除这件衣物吗？',
				confirmColor: '#E17055',
				success: async (res) => {
					if (res.confirm) {
						try {
							uni.showLoading({ title: '删除中...' })
							await deleteClothing(this.clothingId)
							uni.hideLoading()
							uni.showToast({ title: '已删除', icon: 'success' })
							setTimeout(() => {
								uni.navigateBack()
							}, 1500)
						} catch (e) {
							uni.hideLoading()
							uni.showToast({
								title: e.message || '删除失败',
								icon: 'none'
							})
						}
					}
				}
			})
		}
	}
}
</script>

<style scoped>
.detail-img-wrap {
	background: #FFFFFF;
	padding: 24rpx;
}

.detail-img {
	width: 100%;
	height: 500rpx;
	border-radius: 16rpx;
	background: #F5F6FA;
}

.detail-content {
	padding: 24rpx 32rpx;
}

.detail-header {
	display: flex;
	align-items: center;
	justify-content: space-between;
	margin-bottom: 24rpx;
}

.detail-name {
	font-size: 38rpx;
	font-weight: 700;
	color: #2D3436;
}

.info-row {
	display: flex;
	justify-content: space-between;
	align-items: center;
	padding: 8rpx 0;
}

.info-label {
	font-size: 28rpx;
	color: #636E72;
}

.info-value {
	font-size: 28rpx;
	color: #2D3436;
	font-weight: 500;
}

.remark-text {
	font-size: 28rpx;
	color: #636E72;
	line-height: 1.8;
}

.action-buttons {
	margin-top: 40rpx;
}
</style>
