<template>
	<view class="page-container">
		<view class="header gradient-bg">
			<text class="header-title">意见反馈</text>
			<text class="header-desc">你的每一条建议都是我们前进的动力</text>
		</view>

		<!-- 反馈类型 -->
		<view class="fb-section">
			<text class="section-title">反馈类型</text>
			<view class="type-grid">
				<view class="type-item" :class="{ active: form.type === 'suggestion' }" @tap="form.type = 'suggestion'">
					<text class="type-icon">💡</text>
					<text class="type-name">建议</text>
				</view>
				<view class="type-item" :class="{ active: form.type === 'bug' }" @tap="form.type = 'bug'">
					<text class="type-icon">🐛</text>
					<text class="type-name">问题</text>
				</view>
				<view class="type-item" :class="{ active: form.type === 'other' }" @tap="form.type = 'other'">
					<text class="type-icon">📝</text>
					<text class="type-name">其他</text>
				</view>
			</view>
		</view>

		<!-- 反馈内容 -->
		<view class="fb-section">
			<text class="section-title">反馈内容 <text style="color:#E17055;">*</text></text>
			<view class="textarea-box card">
				<textarea class="fb-textarea" v-model="form.content"
					placeholder="请详细描述你的建议或遇到的问题..."
					:maxlength="500" />
				<text class="char-count">{{ form.content.length }}/500</text>
			</view>
		</view>

		<!-- 联系方式 -->
		<view class="fb-section">
			<text class="section-title">联系方式（选填）</text>
			<view class="input-box card">
				<input class="fb-input" v-model="form.contact" placeholder="手机号或微信，方便我们回复你" />
			</view>
		</view>

		<!-- 提交 -->
		<view class="submit-section">
			<view class="btn-primary" @tap="submitFeedback">
				{{ loading ? '提交中...' : '📮 提交反馈' }}
			</view>
		</view>
	</view>
</template>

<script>
import http from '../../utils/request.js'

export default {
	data() {
		return {
			loading: false,
			form: {
				type: 'suggestion',
				content: '',
				contact: ''
			}
		}
	},
	methods: {
		async submitFeedback() {
			if (!this.form.content.trim()) {
				return uni.showToast({ title: '请输入反馈内容', icon: 'none' })
			}
			if (this.loading) return
			this.loading = true
			try {
				await http.post('/api/feedback/submit', this.form)
				uni.showModal({
					title: '🎉 提交成功',
					content: '感谢你的反馈！我们会认真阅读每一条意见。',
					showCancel: false,
					confirmText: '好的',
					success: () => uni.navigateBack()
				})
			} catch (e) {
				uni.showToast({ title: '提交失败', icon: 'none' })
			} finally {
				this.loading = false
			}
		}
	}
}
</script>

<style scoped>
.header { padding: 48rpx 32rpx 40rpx; border-radius: 0 0 32rpx 32rpx; }
.header-title { font-size: 40rpx; font-weight: 700; color: #FFF; display: block; }
.header-desc { font-size: 24rpx; color: rgba(255,255,255,0.8); margin-top: 8rpx; display: block; }

.fb-section { padding: 24rpx 32rpx 0; }
.section-title { font-size: 28rpx; font-weight: 600; color: #2D3436; margin-bottom: 16rpx; display: block; }

.type-grid { display: flex; gap: 20rpx; }
.type-item {
	flex: 1; display: flex; flex-direction: column; align-items: center;
	padding: 24rpx 0; background: #FFF; border-radius: 16rpx;
	border: 2rpx solid #E8E8E8; transition: all 0.3s;
}
.type-item.active { border-color: #6C5CE7; background: rgba(108,92,231,0.06); }
.type-icon { font-size: 48rpx; margin-bottom: 8rpx; }
.type-name { font-size: 24rpx; color: #636E72; }
.type-item.active .type-name { color: #6C5CE7; font-weight: 600; }

.textarea-box { padding: 0 !important; position: relative; }
.fb-textarea {
	width: 100%; min-height: 240rpx; font-size: 28rpx; padding: 20rpx;
	box-sizing: border-box; line-height: 1.6; color: #2D3436;
}
.char-count { position: absolute; bottom: 12rpx; right: 20rpx; font-size: 22rpx; color: #B2BEC3; }

.input-box { padding: 0 !important; }
.fb-input { width: 100%; height: 80rpx; font-size: 28rpx; padding: 0 20rpx; box-sizing: border-box; color: #2D3436; }

.submit-section { padding: 40rpx 32rpx; }
</style>
