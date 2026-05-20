<template>
	<view class="page-container">
		<view class="register-header">
			<text class="app-name">创建账号</text>
			<text class="app-desc">开始你的智能穿搭之旅</text>
			<!-- 头像选择 -->
			<view class="avatar-picker" @tap="chooseAvatar">
				<image class="avatar-img" :src="avatarUrl || '/static/default-avatar.png'" mode="aspectFill"></image>
				<view class="avatar-badge">
					<text>📷</text>
				</view>
			</view>
			<text class="avatar-tip">点击添加头像</text>
		</view>

		<view class="register-form">
			<view class="input-group">
				<text class="input-label">手机号</text>
				<input class="input-field-lg" type="number" v-model="form.phone" placeholder="请输入手机号" maxlength="11" />
			</view>
			<view class="input-group">
				<text class="input-label">用户名</text>
				<input class="input-field-lg" type="text" v-model="form.nickname" placeholder="请输入用户名" />
			</view>
			<view class="input-group">
				<text class="input-label">密码</text>
				<view class="password-wrap">
					<input class="input-field-lg password-input" :type="showPassword ? 'text' : 'password'" v-model="form.password" placeholder="请设置密码（至少6位）" />
					<text class="eye-icon" @tap="showPassword = !showPassword">{{ showPassword ? '🙈' : '👁️' }}</text>
				</view>
			</view>
			<view class="input-group">
				<text class="input-label">确认密码</text>
				<view class="password-wrap">
					<input class="input-field-lg password-input" :type="showConfirmPassword ? 'text' : 'password'" v-model="form.confirmPassword" placeholder="请再次输入密码" />
					<text class="eye-icon" @tap="showConfirmPassword = !showConfirmPassword">{{ showConfirmPassword ? '🙈' : '👁️' }}</text>
				</view>
			</view>

			<view class="btn-primary register-btn" @tap="handleRegister">
				{{ loading ? '注册中...' : '注 册' }}
			</view>

			<view class="register-footer">
				<text class="footer-text" @tap="goLogin">已有账号？去登录</text>
			</view>
		</view>
	</view>
</template>

<script>
import { register } from '../../api/index.js'

export default {
	data() {
		return {
			loading: false,
			showPassword: false,
			showConfirmPassword: false,
			avatarUrl: '',
			avatarFile: '',
			form: {
				phone: '',
				nickname: '',
				password: '',
				confirmPassword: ''
			}
		}
	},
	methods: {
		async handleRegister() {
			if (!this.form.phone) {
				return uni.showToast({ title: '请输入手机号', icon: 'none' })
			}
			if (!/^1\d{10}$/.test(this.form.phone)) {
				return uni.showToast({ title: '请输入正确的手机号', icon: 'none' })
			}
			if (!this.form.nickname) {
				return uni.showToast({ title: '请输入用户名', icon: 'none' })
			}
			if (!this.form.password || this.form.password.length < 6) {
				return uni.showToast({ title: '密码至少6位', icon: 'none' })
			}
			if (this.form.password !== this.form.confirmPassword) {
				return uni.showToast({ title: '两次密码不一致', icon: 'none' })
			}
			this.loading = true
			try {
				const res = await register(this.form)
				// 注册成功，自动登录
				if (res.data && res.data.token) {
					uni.setStorageSync('token', res.data.token)
					uni.setStorageSync('userInfo', JSON.stringify(res.data.userInfo))
				}
				// 上传头像
				if (this.avatarFile && res.data && res.data.token) {
					try {
						const config = require('../../utils/config.js').default
						const uploadRes = await new Promise((resolve, reject) => {
							uni.uploadFile({
								url: config.BASE_URL + '/api/user/avatar',
								filePath: this.avatarFile,
								name: 'file',
								header: { 'Authorization': `Bearer ${res.data.token}` },
								success: (r) => resolve(JSON.parse(r.data)),
								fail: reject
							})
						})
						// 更新本地头像信息
						if (uploadRes.data && uploadRes.data.avatar) {
							const info = JSON.parse(uni.getStorageSync('userInfo'))
							info.avatar = uploadRes.data.avatar
							uni.setStorageSync('userInfo', JSON.stringify(info))
						}
					} catch (e) {
						console.error('头像上传失败，但注册已成功', e)
					}
				}
				uni.showToast({ title: '注册成功', icon: 'success' })
				setTimeout(() => {
					uni.switchTab({ url: '/pages/index/index' })
				}, 1000)
			} catch (e) {
				console.error('注册失败', e)
			} finally {
				this.loading = false
			}
		},
		chooseAvatar() {
			uni.chooseImage({
				count: 1,
				sizeType: ['compressed'],
				sourceType: ['album', 'camera'],
				success: (res) => {
					this.avatarUrl = res.tempFilePaths[0]
					this.avatarFile = res.tempFilePaths[0]
				}
			})
		},
		goLogin() {
			uni.navigateBack()
		}
	}
}
</script>

<style scoped>
.register-header {
	padding: 80rpx 0 60rpx;
	text-align: center;
}

.app-name {
	font-size: 44rpx;
	font-weight: 700;
	color: #2D3436;
	display: block;
}

.app-desc {
	font-size: 26rpx;
	color: #B2BEC3;
	margin-top: 12rpx;
	display: block;
}

.avatar-picker {
	position: relative;
	width: 160rpx;
	height: 160rpx;
	margin: 32rpx auto 0;
}
.avatar-img {
	width: 160rpx;
	height: 160rpx;
	border-radius: 50%;
	border: 4rpx solid #E0E0E0;
	background: #F5F6FA;
}
.avatar-badge {
	position: absolute;
	bottom: 0;
	right: 0;
	width: 48rpx;
	height: 48rpx;
	background: #6C5CE7;
	border-radius: 50%;
	display: flex;
	align-items: center;
	justify-content: center;
	font-size: 24rpx;
}
.avatar-tip {
	font-size: 22rpx;
	color: #B2BEC3;
	margin-top: 8rpx;
	display: block;
}

.register-form {
	padding: 0 48rpx;
}

.input-field-lg {
	width: 100%;
	height: 90rpx;
	font-size: 32rpx;
	padding: 0 20rpx;
	border-bottom: 2rpx solid #E8E8E8;
	box-sizing: border-box;
	color: #2D3436;
}

.password-wrap {
	display: flex;
	align-items: center;
	position: relative;
}

.password-input {
	flex: 1;
	padding-right: 80rpx;
}

.eye-icon {
	position: absolute;
	right: 10rpx;
	font-size: 40rpx;
	padding: 10rpx;
}

.register-btn {
	margin-top: 48rpx;
}

.register-footer {
	text-align: center;
	margin-top: 40rpx;
}

.footer-text {
	font-size: 26rpx;
	color: #6C5CE7;
}
</style>
