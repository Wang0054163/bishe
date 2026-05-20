<template>
	<view class="page-container">
		<!-- 顶部切换 -->
		<view class="tab-bar">
			<view class="tab-item" :class="{ active: activeTab === 'all' }" @tap="activeTab = 'all'">
				<text>全部方案</text>
			</view>
			<view class="tab-item" :class="{ active: activeTab === 'favorites' }" @tap="activeTab = 'favorites'">
				<text>⭐ 收藏</text>
			</view>
		</view>

		<!-- 方案列表 -->
		<view class="outfit-list" v-if="displayList.length > 0">
			<view class="outfit-card card" v-for="(item, index) in displayList" :key="item.id">
				<!-- 头部：名称+时间 -->
				<view class="card-header">
					<view class="card-left">
						<text class="outfit-name">{{ item.name || 'AI搭配方案' }}</text>
						<text class="outfit-tag" v-if="item.occasion">{{ item.occasion }}</text>
					</view>
					<text class="outfit-time">{{ formatTime(item.createTime) }}</text>
				</view>

				<!-- 描述 -->
				<text class="outfit-desc">{{ item.description }}</text>

				<!-- 搭配理由 -->
				<view class="outfit-reason" v-if="item.reason">
					<text class="reason-text">💡 {{ item.reason }}</text>
				</view>

				<!-- 操作按钮 -->
				<view class="card-actions">
					<view class="action-btn" :class="{ 'fav-active': item.favorite === 1 }" @tap="toggleFavorite(item)">
						<text>{{ item.favorite === 1 ? '⭐' : '☆' }} {{ item.favorite === 1 ? '已收藏' : '收藏' }}</text>
					</view>
					<view class="action-btn edit-btn" @tap="editOutfitName(item)">
						<text>✏️ 编辑</text>
					</view>
					<view class="action-btn delete-btn" @tap="deleteItem(item, index)">
						<text>🗑️ 删除</text>
					</view>
				</view>
			</view>
		</view>

		<!-- 空状态 -->
		<view class="empty-state" v-else>
			<text class="empty-icon">📋</text>
			<text class="empty-text">{{ activeTab === 'favorites' ? '暂无收藏的搭配方案' : '暂无保存的搭配方案' }}</text>
			<text class="empty-hint">去天气穿搭或AI穿搭页面生成搭配并保存吧</text>
		</view>
	</view>
</template>

<script>
import { getOutfitHistory, getOutfitFavorites, toggleOutfitFavorite, updateOutfit, deleteOutfit } from '../../api/index.js'

export default {
	data() {
		return {
			activeTab: 'all',
			allList: [],
			favoritesList: []
		}
	},
	computed: {
		displayList() {
			return this.activeTab === 'favorites' ? this.favoritesList : this.allList
		}
	},
	onShow() {
		this.loadData()
	},
	watch: {
		activeTab(val) {
			if (val === 'favorites' && this.favoritesList.length === 0) {
				this.loadFavorites()
			}
		}
	},
	methods: {
		async loadData() {
			try {
				const res = await getOutfitHistory()
				this.allList = res.data || []
				this.favoritesList = this.allList.filter(i => i.favorite === 1)
			} catch (e) {
				console.error('加载搭配方案失败', e)
			}
		},
		async loadFavorites() {
			try {
				const res = await getOutfitFavorites()
				this.favoritesList = res.data || []
			} catch (e) {
				console.error('加载收藏失败', e)
			}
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
		async toggleFavorite(item) {
			try {
				const res = await toggleOutfitFavorite(item.id)
				item.favorite = res.data.favorite
				if (item.favorite === 0) {
					this.favoritesList = this.favoritesList.filter(i => i.id !== item.id)
				} else if (!this.favoritesList.find(i => i.id === item.id)) {
					this.favoritesList.unshift(item)
				}
				uni.showToast({ title: item.favorite === 1 ? '已收藏' : '已取消收藏', icon: 'success' })
			} catch (e) {
				uni.showToast({ title: '操作失败', icon: 'none' })
			}
		},
		editOutfitName(item) {
			uni.showModal({
				title: '编辑方案名称',
				editable: true,
				placeholderText: '请输入新名称',
				content: item.name || '',
				confirmColor: '#6C5CE7',
				success: async (res) => {
					if (res.confirm && res.content && res.content.trim()) {
						try {
							await updateOutfit({ id: item.id, name: res.content.trim() })
							item.name = res.content.trim()
							uni.showToast({ title: '更新成功', icon: 'success' })
						} catch (e) {
							uni.showToast({ title: '更新失败', icon: 'none' })
						}
					}
				}
			})
		},
		async deleteItem(item, index) {
			uni.showModal({
				title: '确认删除',
				content: '确定删除这个搭配方案吗？',
				confirmColor: '#E17055',
				success: async (res) => {
					if (res.confirm) {
						try {
							await deleteOutfit(item.id)
							this.allList = this.allList.filter(i => i.id !== item.id)
							this.favoritesList = this.favoritesList.filter(i => i.id !== item.id)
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
.tab-bar {
	display: flex; background: #FFF; padding: 0 32rpx;
	border-bottom: 2rpx solid #F0F0F0; margin-bottom: 16rpx;
}
.tab-item {
	flex: 1; text-align: center; padding: 24rpx 0;
	font-size: 28rpx; color: #636E72; position: relative; font-weight: 500;
}
.tab-item.active {
	color: #6C5CE7; font-weight: 700;
}
.tab-item.active::after {
	content: ''; position: absolute; bottom: 0; left: 30%; right: 30%;
	height: 4rpx; background: #6C5CE7; border-radius: 999rpx;
}

.outfit-list { padding: 0 32rpx; }
.outfit-card { margin-bottom: 20rpx; }
.card-header { display: flex; justify-content: space-between; align-items: flex-start; margin-bottom: 12rpx; }
.card-left { display: flex; align-items: center; gap: 12rpx; flex: 1; }
.outfit-name { font-size: 30rpx; font-weight: 700; color: #2D3436; }
.outfit-tag {
	font-size: 20rpx; color: #6C5CE7; background: rgba(108,92,231,0.08);
	padding: 4rpx 16rpx; border-radius: 999rpx;
}
.outfit-time { font-size: 22rpx; color: #B2BEC3; white-space: nowrap; }
.outfit-desc { font-size: 26rpx; color: #636E72; line-height: 1.7; margin-bottom: 12rpx; }
.outfit-reason { padding: 16rpx; background: #F8F8FF; border-radius: 12rpx; margin-bottom: 16rpx; }
.reason-text { font-size: 24rpx; color: #636E72; line-height: 1.6; }

.card-actions { display: flex; gap: 16rpx; border-top: 1rpx solid #F0F0F0; padding-top: 16rpx; }
.action-btn {
	padding: 10rpx 20rpx; border-radius: 999rpx; font-size: 24rpx;
	color: #636E72; background: #F5F6FA; transition: all 0.3s;
}
.action-btn.fav-active { background: rgba(255,193,7,0.15); color: #F39C12; }
.edit-btn { color: #6C5CE7; }
.delete-btn { color: #E17055; }

.empty-state { display: flex; flex-direction: column; align-items: center; padding: 120rpx 32rpx; }
.empty-icon { font-size: 80rpx; margin-bottom: 16rpx; }
.empty-text { font-size: 30rpx; color: #636E72; font-weight: 600; }
.empty-hint { font-size: 24rpx; color: #B2BEC3; margin-top: 8rpx; }
</style>
