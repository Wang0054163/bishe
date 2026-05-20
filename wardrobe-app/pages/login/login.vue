<template>
	<view class="page-container">
		<view class="login-header">
			<text class="app-name">智能衣橱</text>
			<text class="app-desc">AI驱动的个性化服饰管理</text>
		</view>

		<view class="login-form">
			<view class="input-group">
				<text class="input-label">手机号 </text>
				<input class="input-field-lg" type="text" v-model="form.account" placeholder="请输入手机号" />
			</view>
			<view class="input-group">
				<text class="input-label">密码</text>
				<view class="password-wrap">
					<input class="input-field-lg password-input" :type="showPassword ? 'text' : 'password'" v-model="form.password" placeholder="请输入密码" />
					<text class="eye-icon" @tap="showPassword = !showPassword">{{ showPassword ? '🙈' : '👁️' }}</text>
				</view>
			</view>

			<view class="btn-primary login-btn" @tap="handleLogin">
				{{ loading ? '登录中...' : '登 录' }}
			</view>

			<view class="login-footer">
				<text class="footer-text" @tap="goRegister">还没有账号？立即注册</text>
			</view>
		</view>
	</view>
</template>

<script>
import { login } from '../../api/index.js'

export default {
	data() {
		return {
			loading: false,
			showPassword: false,
			form: {
				account: '',
				password: ''
			}
		}
	},
	methods: {
		async handleLogin() {
			if (!this.form.account) {
				return uni.showToast({ title: '请输入手机号', icon: 'none' })
			}
			if (!this.form.password) {
				return uni.showToast({ title: '请输入密码', icon: 'none' })
			}
			this.loading = true
			try {
				const loginData = {
					username: this.form.account,
					password: this.form.password
				}
				const res = await login(loginData)
				uni.setStorageSync('token', res.data.token)
				uni.setStorageSync('userInfo', JSON.stringify(res.data.userInfo))
				uni.showToast({ title: '登录成功', icon: 'success' })
				setTimeout(() => {
					uni.switchTab({ url: '/pages/index/index' })
				}, 1000)
			} catch (e) {
				console.error('登录失败', e)
			} finally {
				this.loading = false
			}
		},
		goRegister() {
			uni.navigateTo({ url: '/pages/register/register' })
		}
	}
}
</script>

<style scoped>
.login-header {
	padding: 120rpx 0 80rpx;
	text-align: center;
}

.app-name {
	font-size: 52rpx;
	font-weight: 700;
	background: linear-gradient(135deg, #6C5CE7, #A29BFE);
	-webkit-background-clip: text;
	-webkit-text-fill-color: transparent;
	display: block;
}

.app-desc {
	font-size: 26rpx;
	color: #B2BEC3;
	margin-top: 12rpx;
	display: block;
}

.login-form {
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

.login-btn {
	margin-top: 48rpx;
}

.login-footer {
	text-align: center;
	margin-top: 40rpx;
}

.footer-text {
	font-size: 26rpx;
	color: #6C5CE7;
}
</style>
