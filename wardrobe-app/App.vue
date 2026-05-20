<script>
	export default {
		onLaunch: function() {
			console.log('App Launch')
			// 检查登录状态，未登录则跳转登录页
			const token = uni.getStorageSync('token')
			if (!token) {
				console.log('用户未登录，跳转登录页')
				uni.redirectTo({ url: '/pages/login/login' })
			}
		},
		onShow: function() {
			console.log('App Show')
		},
		onHide: function() {
			console.log('App Hide')
		}
	}
</script>

<style>
	/* 全局样式 */
	@import './common/style.css';
	
	page {
		background-color: #F5F6FA;
		font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', 'PingFang SC', 
					 'Hiragino Sans GB', 'Microsoft YaHei', sans-serif;
		font-size: 28rpx;
		color: #333333;
		box-sizing: border-box;
	}
	
	/* 隐藏滚动条 */
	::-webkit-scrollbar {
		display: none;
	}
</style>
