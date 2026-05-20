<template>
	<view class="page-container">
		<!-- 搜索栏 -->
		<view class="search-bar">
			<view class="search-input-wrap">
				<text class="search-icon">🔍</text>
				<input class="search-input" placeholder="搜索衣物名称、类型..." v-model="searchKey" @confirm="onSearch" />
			</view>
			<view class="filter-btn" @tap="showFilter = !showFilter">
				<text>筛选</text>
			</view>
		</view>

		<!-- 分类标签 -->
		<scroll-view scroll-x class="category-scroll">
			<view class="category-list">
				<view class="category-tag" :class="{ active: activeCategory === '' }" @tap="selectCategory('')">
					全部
				</view>
				<view class="category-tag" :class="{ active: activeCategory === item }"
					v-for="item in categories" :key="item" @tap="selectCategory(item)">
					{{ item }}
				</view>
			</view>
		</scroll-view>

		<!-- 筛选面板 -->
		<view class="filter-panel" v-if="showFilter">
			<view class="filter-section">
				<text class="filter-label">季节</text>
				<view class="filter-options">
					<view class="filter-option" :class="{ active: filterSeason === '' }" @tap="filterSeason = ''">全部</view>
					<view class="filter-option" :class="{ active: filterSeason === s }" v-for="s in seasons" :key="s" @tap="filterSeason = s">{{ s }}</view>
				</view>
			</view>
			<view class="filter-section">
				<text class="filter-label">颜色</text>
				<view class="filter-options">
					<view class="filter-option" :class="{ active: filterColor === '' }" @tap="filterColor = ''">全部</view>
					<view class="filter-option" :class="{ active: filterColor === c }" v-for="c in colorOptions" :key="c" @tap="filterColor = c">{{ c }}</view>
				</view>
			</view>
		</view>

		<!-- 衣物列表 -->
		<view class="clothing-grid" v-if="filteredList.length > 0">
			<view class="clothing-item" v-for="item in filteredList" :key="item.id" @tap="goDetail(item.id)">
				<view class="clothing-img-wrap">
					<image class="clothing-img" :src="getImageUrl(item.imageUrl)" mode="aspectFill"></image>
					<view class="clothing-type-tag">{{ getShortType(item.type) }}</view>
				</view>
				<view class="clothing-info">
					<text class="clothing-name text-ellipsis">{{ item.name }}</text>
					<view class="clothing-tags">
						<text class="tag tag-primary" v-if="item.color">{{ item.color }}</text>
						<text class="tag tag-success" v-if="item.season">{{ item.season }}</text>
					</view>
				</view>
			</view>
		</view>

		<!-- 空状态 -->
		<view class="empty-state" v-if="filteredList.length === 0 && !loading">
			<text class="empty-icon">👕</text>
			<text class="empty-text" v-if="activeCategory || searchKey || filterSeason || filterColor">未找到符合条件的衣物</text>
			<text class="empty-text" v-else>衣橱空空如也</text>
			<text class="empty-sub">{{ activeCategory ? '试试切换其他分类' : '快来添加你的第一件衣物吧！' }}</text>
			<view class="btn-primary btn-small" style="margin-top: 32rpx;" @tap="goAddClothing" v-if="!activeCategory">
				拍照添加
			</view>
		</view>

		<!-- 添加按钮 -->
		<view class="fab-btn" @tap="goAddClothing">
			<text class="fab-icon">+</text>
		</view>
	</view>
</template>

<script>
import { getClothingList } from '../../api/index.js'
import { getCategoryGroup } from '../../utils/clothing-types.js'
import config from '../../utils/config.js'

export default {
	data() {
		return {
			searchKey: '',
			activeCategory: '',
			showFilter: false,
			filterSeason: '',
			filterColor: '',
			categories: ['上装', '下装', '裙装', '套装', '外套', '袜子', '鞋子', '包袋', '配饰'],
			seasons: ['春', '夏', '秋', '冬'],
			colorOptions: ['黑色', '白色', '灰色', '红色', '蓝色', '绿色', '黄色', '棕色', '紫色', '粉色'],
			clothingList: [],
			loading: false
		}
	},
	computed: {
		filteredList() {
			let list = this.clothingList
			// 按大类筛选
			if (this.activeCategory) {
				list = list.filter(item => getCategoryGroup(item.type) === this.activeCategory)
			}
			// 按季节筛选
			if (this.filterSeason) {
				list = list.filter(item =>
					item.season && item.season.includes(this.filterSeason)
				)
			}
			// 按颜色筛选
			if (this.filterColor) {
				list = list.filter(item =>
					item.color && item.color.includes(this.filterColor)
				)
			}
			// 搜索关键字
			if (this.searchKey) {
				const key = this.searchKey.toLowerCase()
				list = list.filter(item =>
					(item.name && item.name.toLowerCase().includes(key)) ||
					(item.type && item.type.toLowerCase().includes(key)) ||
					(item.color && item.color.toLowerCase().includes(key))
				)
			}
			return list
		}
	},
	onShow() {
		this.loadClothingList()
	},
	methods: {
		getImageUrl(url) {
			if (!url) return '/static/default-clothing.png'
			if (url.startsWith('/upload/')) return config.BASE_URL + url
			return url
		},
		/**
		 * 获取简短的类型名称（显示在图片左上角标签上）
		 * 如 "裙装-半身裙 > 长裙" → "长裙"，"外套-春秋薄款 > 飞行员夹克" → "飞行员夹克"
		 */
		getShortType(type) {
			if (!type) return ''
			// 优先取 > 后面的
			if (type.includes('>')) {
				return type.split('>').pop().trim()
			}
			// 取 - 后面的
			if (type.includes('-')) {
				return type.split('-').pop().trim()
			}
			return type
		},
		async loadClothingList() {
			if (this.loading) return
			this.loading = true
			try {
				const res = await getClothingList({ page: 1, pageSize: 100 })
				this.clothingList = res.data.list || []
			} catch (e) {
				console.error('加载衣物列表失败：', e)
				uni.showToast({ title: '加载失败', icon: 'none' })
			} finally {
				this.loading = false
			}
		},
		selectCategory(category) {
			this.activeCategory = category
		},
		onSearch() {
			// 搜索触发 (computed自动过滤)
		},
		goDetail(id) {
			uni.navigateTo({ url: `/pages/clothing-detail/clothing-detail?id=${id}` })
		},
		goAddClothing() {
			uni.navigateTo({ url: '/pages/add-clothing/add-clothing' })
		}
	}
}
</script>

<style scoped>
.search-bar { display: flex; align-items: center; padding: 16rpx 32rpx; background: #FFF; gap: 16rpx; }
.search-input-wrap { flex: 1; display: flex; align-items: center; background: #F5F6FA; border-radius: 999rpx; padding: 16rpx 24rpx; }
.search-icon { margin-right: 12rpx; font-size: 28rpx; }
.search-input { flex: 1; font-size: 26rpx; color: #2D3436; }
.filter-btn { padding: 16rpx 24rpx; background: rgba(108,92,231,0.1); border-radius: 999rpx; color: #6C5CE7; font-size: 26rpx; }

.category-scroll { background: #FFF; padding: 16rpx 0; white-space: nowrap; border-bottom: 1rpx solid #F0F0F0; }
.category-list { display: inline-flex; padding: 0 32rpx; gap: 16rpx; }
.category-tag { padding: 12rpx 32rpx; border-radius: 999rpx; font-size: 26rpx; color: #636E72; background: #F5F6FA; white-space: nowrap; transition: all 0.3s; }
.category-tag.active { background: #6C5CE7; color: #FFF; }

/* 筛选面板 */
.filter-panel { background: #FFF; padding: 20rpx 32rpx; border-bottom: 1rpx solid #F0F0F0; }
.filter-section { margin-bottom: 16rpx; }
.filter-section:last-child { margin-bottom: 0; }
.filter-label { font-size: 24rpx; color: #636E72; display: block; margin-bottom: 12rpx; font-weight: 600; }
.filter-options { display: flex; flex-wrap: wrap; gap: 12rpx; }
.filter-option { padding: 8rpx 24rpx; border-radius: 999rpx; font-size: 22rpx; color: #636E72; background: #F5F6FA; }
.filter-option.active { background: rgba(108,92,231,0.15); color: #6C5CE7; }

/* 衣物网格 */
.clothing-grid { display: flex; flex-wrap: wrap; padding: 24rpx 32rpx; gap: 20rpx; }
.clothing-item { width: calc(50% - 10rpx); background: #FFF; border-radius: 16rpx; overflow: hidden; box-shadow: 0 4rpx 16rpx rgba(0,0,0,0.05); }
.clothing-img-wrap { position: relative; width: 100%; height: 280rpx; }
.clothing-img { width: 100%; height: 100%; background: #E8E8ED; }
.clothing-type-tag { position: absolute; top: 12rpx; left: 12rpx; padding: 4rpx 16rpx; background: rgba(108,92,231,0.85); color: #FFF; font-size: 20rpx; border-radius: 999rpx; }
.clothing-info { padding: 16rpx; }
.clothing-name { font-size: 28rpx; font-weight: 600; color: #2D3436; display: block; margin-bottom: 8rpx; }
.clothing-tags { display: flex; flex-wrap: wrap; }
.empty-sub { font-size: 24rpx; color: #B2BEC3; margin-top: 8rpx; }

/* 悬浮添加按钮 */
.fab-btn { position: fixed; right: 40rpx; bottom: 200rpx; width: 100rpx; height: 100rpx; border-radius: 50%; background: linear-gradient(135deg, #6C5CE7, #A29BFE); display: flex; align-items: center; justify-content: center; box-shadow: 0 8rpx 30rpx rgba(108,92,231,0.4); z-index: 99; }
.fab-icon { font-size: 52rpx; color: #FFF; font-weight: 300; line-height: 1; }
</style>
