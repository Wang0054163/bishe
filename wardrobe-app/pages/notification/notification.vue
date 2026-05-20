<template>
	<view class="page-container">
		<view class="header gradient-bg">
			<text class="header-title">消息通知</text>
			<text class="header-desc">系统公告与版本更新</text>
		</view>

		<view class="notif-list" v-if="list.length > 0">
			<view class="notif-item card" v-for="item in list" :key="item.id" @tap="showDetail(item)">
				<view class="notif-top">
					<text class="notif-type-tag" :class="item.type || 'notice'">{{ typeLabel(item.type) }}</text>
					<text class="notif-time">{{ formatTime(item.createTime) }}</text>
				</view>
				<text class="notif-title">{{ item.title }}</text>
				<text class="notif-preview">{{ item.content }}</text>
			</view>
		</view>

		<view class="empty-state" v-else>
			<text class="empty-icon">📭</text>
			<text class="empty-text">暂无通知</text>
		</view>
	</view>
</template>

<script>
import http from '../../utils/request.js'

export default {
	data() {
		return {
			list: []
		}
	},
	onLoad() {
		this.loadNotifications()
	},
	methods: {
		async loadNotifications() {
			try {
				const res = await http.get('/api/notification/list')
				this.list = res.data || []
			} catch (e) {
				console.error('加载通知失败', e)
			}
		},
		typeLabel(type) {
			const map = { update: '🔄 更新', notice: '📢 公告', activity: '🎉 活动' }
			return map[type] || '📢 公告'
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
		showDetail(item) {
			uni.showModal({
				title: item.title,
				content: item.content,
				showCancel: false,
				confirmText: '知道了'
			})
		}
	}
}
</script>

<style scoped>
.header { padding: 48rpx 32rpx 40rpx; border-radius: 0 0 32rpx 32rpx; }
.header-title { font-size: 40rpx; font-weight: 700; color: #FFF; display: block; }
.header-desc { font-size: 24rpx; color: rgba(255,255,255,0.8); margin-top: 8rpx; display: block; }

.notif-list { padding: 16rpx 32rpx; }
.notif-item { margin-bottom: 16rpx; padding: 24rpx !important; }
.notif-top { display: flex; justify-content: space-between; align-items: center; margin-bottom: 12rpx; }
.notif-type-tag {
	font-size: 22rpx; padding: 4rpx 16rpx; border-radius: 999rpx;
	background: rgba(108,92,231,0.1); color: #6C5CE7;
}
.notif-type-tag.update { background: rgba(0,184,148,0.1); color: #00B894; }
.notif-type-tag.activity { background: rgba(253,203,110,0.15); color: #E17055; }
.notif-time { font-size: 22rpx; color: #B2BEC3; }
.notif-title { font-size: 30rpx; font-weight: 600; color: #2D3436; display: block; margin-bottom: 8rpx; }
.notif-preview { font-size: 26rpx; color: #636E72; display: block; line-height: 1.5; }

.empty-state { display: flex; flex-direction: column; align-items: center; padding-top: 200rpx; }
.empty-icon { font-size: 100rpx; }
.empty-text { font-size: 28rpx; color: #B2BEC3; margin-top: 16rpx; }
</style>
