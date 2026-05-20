<template>
	<view class="page-container">
		<!-- 拍照/选择图片 -->
		<view class="upload-section" @tap="chooseImage">
			<view class="upload-area" v-if="!imageUrl">
				<text class="upload-icon">📷</text>
				<text class="upload-text">拍照或从相册选择衣物</text>
				<text class="upload-hint">AI将自动识别衣物类型和颜色</text>
			</view>
			<view class="preview-area" v-else>
				<image class="preview-img" :src="imageUrl" mode="aspectFit"></image>
				<view class="re-upload-btn" @tap.stop="chooseImage">重新选择</view>
			</view>
		</view>

		<!-- AI识别结果 -->
		<view class="ai-result card" v-if="aiResult">
			<view class="card-title">🤖 AI识别结果</view>
			<view class="result-tags">
				<text class="tag tag-primary" v-if="aiResult.type">{{ aiResult.type }}</text>
				<text class="tag tag-success" v-if="aiResult.color">{{ aiResult.color }}</text>
				<text class="tag tag-warning" v-if="aiResult.material">{{ aiResult.material }}</text>
				<text class="tag tag-info" v-if="aiResult.season">{{ aiResult.season }}</text>
			</view>
		</view>

		<!-- 衣物信息表单 -->
		<view class="form-section">
			<view class="input-group">
				<text class="input-label">衣物名称</text>
				<input class="input-field-lg" v-model="form.name" placeholder="如：白色圆领T恤" />
			</view>

			<!-- 多列联动选择器 -->
			<view class="input-group">
				<text class="input-label">衣物类型</text>
				<picker mode="multiSelector"
					:range="pickerColumns"
					:value="pickerIndex"
					@columnchange="onColumnChange"
					@change="onPickerChange">
					<view class="input-field-lg picker-field" :class="{ 'has-value': form.type }">
						{{ typeDisplayText }}
					</view>
				</picker>
			</view>

			<view class="input-group">
				<text class="input-label">颜色</text>
				<input class="input-field-lg" v-model="form.color" placeholder="如：白色、浅蓝色" />
			</view>
			<view class="input-group">
				<text class="input-label">适用季节</text>
				<view class="season-options">
					<view
						class="season-item"
						:class="{ active: form.seasons.includes(item) }"
						v-for="item in seasonOptions"
						:key="item"
						@tap="toggleSeason(item)"
					>
						{{ item }}
					</view>
				</view>
			</view>
			<view class="input-group">
				<text class="input-label">标签（选填）</text>
				<input class="input-field-lg" v-model="form.tags" placeholder="如：休闲、通勤、约会" />
			</view>
			<view class="input-group">
				<text class="input-label">备注（选填）</text>
				<textarea class="input-field-lg textarea-field" v-model="form.remark" placeholder="添加备注信息..." />
			</view>
		</view>

		<!-- 提交按钮 -->
		<view class="submit-section">
			<view class="btn-primary" @tap="handleSubmit">
				{{ loading ? '保存中...' : '保存衣物' }}
			</view>
		</view>
	</view>
</template>

<script>
import { addClothing, uploadClothingImage, aiRecognizeClothing } from '../../api/index.js'
import { clothingCategories } from '../../utils/clothing-types.js'

export default {
	data() {
		return {
			loading: false,
			imageUrl: '',
			aiResult: null,
			selectedCategory: '',
			pickerIndex: [0, 0],
			form: {
				name: '',
				type: '',
				color: '',
				seasons: [],
				tags: '',
				remark: ''
			},
			categories: Object.keys(clothingCategories),
			subCategories: clothingCategories,
			seasonOptions: ['春', '夏', '秋', '冬']
		}
	},
	computed: {
		pickerColumns() {
			const cat = this.categories[this.pickerIndex[0]] || this.categories[0]
			return [this.categories, this.subCategories[cat] || []]
		},
		typeDisplayText() {
			if (this.form.type) {
				const cat = this.categories[this.pickerIndex[0]]
				return cat + ' > ' + this.form.type
			}
			return '请选择衣物类型'
		}
	},
	methods: {
		chooseImage() {
			uni.chooseImage({
				count: 1,
				sizeType: ['compressed'],
				sourceType: ['album', 'camera'],
				success: (res) => {
					this.imageUrl = res.tempFilePaths[0]
					this.doAiRecognize()
				}
			})
		},
		async doAiRecognize() {
			uni.showLoading({ title: 'AI识别中...' })
			try {
				const uploadRes = await uploadClothingImage(this.imageUrl)
				const recognizeRes = await aiRecognizeClothing({
					imageUrl: uploadRes.data.url
				})

				if (recognizeRes.data) {
					const data = recognizeRes.data
					this.aiResult = {
						type: data.type || '',
						color: data.color || '',
						material: data.material || '',
						season: data.season || ''
					}
					if (data.name) this.form.name = data.name
					if (data.color) this.form.color = data.color
					if (data.tags) this.form.tags = data.tags
					if (data.type) {
						this.form.type = data.type
						this.autoMatchCategory(data.type)
					}
					if (data.season) {
						const seasons = data.season.split(',').map(s => s.trim())
						this.form.seasons = seasons.filter(s => this.seasonOptions.includes(s))
					}
				}
				uni.hideLoading()
				uni.showToast({ title: 'AI识别完成', icon: 'success' })
			} catch (e) {
				uni.hideLoading()
				uni.showToast({ title: 'AI识别失败，请手动填写', icon: 'none' })
				console.error('AI识别失败：', e)
			}
		},
		autoMatchCategory(type) {
			for (let i = 0; i < this.categories.length; i++) {
				const cat = this.categories[i]
				const subs = this.subCategories[cat]
				const subIdx = subs.indexOf(type)
				if (subIdx > -1) {
					this.pickerIndex = [i, subIdx]
					this.selectedCategory = cat
					return
				}
			}
		},
		onColumnChange(e) {
			if (e.detail.column === 0) {
				this.pickerIndex = [e.detail.value, 0]
			} else {
				this.pickerIndex = [this.pickerIndex[0], e.detail.value]
			}
		},
		onPickerChange(e) {
			const vals = e.detail.value
			const cat = this.categories[vals[0]]
			const subs = this.subCategories[cat]
			if (subs && subs[vals[1]]) {
				this.form.type = subs[vals[1]]
				this.selectedCategory = cat
				this.pickerIndex = [vals[0], vals[1]]
			}
		},
		toggleSeason(season) {
			const index = this.form.seasons.indexOf(season)
			if (index > -1) {
				this.form.seasons.splice(index, 1)
			} else {
				this.form.seasons.push(season)
			}
		},
		async handleSubmit() {
			if (!this.imageUrl) {
				return uni.showToast({ title: '请先拍照或选择图片', icon: 'none' })
			}
			if (!this.form.name) {
				return uni.showToast({ title: '请输入衣物名称', icon: 'none' })
			}
			if (!this.form.type) {
				return uni.showToast({ title: '请选择衣物类型', icon: 'none' })
			}
			this.loading = true
			try {
				uni.showLoading({ title: '上传中...' })
				const uploadRes = await uploadClothingImage(this.imageUrl)
				const imageUrl = uploadRes.data.url
				const fullType = this.selectedCategory ? (this.selectedCategory + ' > ' + this.form.type) : this.form.type
				const clothingData = {
					name: this.form.name,
					type: fullType,
					color: this.form.color,
					season: this.form.seasons.join(','),
					imageUrl: imageUrl,
					tags: this.form.tags,
					description: this.form.remark
				}
				await addClothing(clothingData)
				uni.hideLoading()
				uni.showToast({ title: '添加成功', icon: 'success' })
				setTimeout(() => { uni.navigateBack() }, 1500)
			} catch (e) {
				uni.hideLoading()
				uni.showToast({ title: e.message || '添加失败', icon: 'none' })
			} finally {
				this.loading = false
			}
		}
	}
}
</script>

<style scoped>
.upload-section { margin: 24rpx 32rpx; }
.upload-area {
	display: flex; flex-direction: column; align-items: center; justify-content: center;
	height: 360rpx; background: #FFFFFF; border: 3rpx dashed #D0D0D8; border-radius: 20rpx;
}
.upload-icon { font-size: 80rpx; margin-bottom: 16rpx; }
.upload-text { font-size: 30rpx; color: #636E72; font-weight: 600; }
.upload-hint { font-size: 24rpx; color: #B2BEC3; margin-top: 8rpx; }
.preview-area { position: relative; border-radius: 20rpx; overflow: hidden; }
.preview-img { width: 100%; height: 400rpx; background: #E8E8ED; }
.re-upload-btn {
	position: absolute; bottom: 20rpx; right: 20rpx;
	background: rgba(0,0,0,0.6); color: #FFF; padding: 10rpx 24rpx; border-radius: 999rpx; font-size: 24rpx;
}
.ai-result { margin: 0 32rpx; }
.result-tags { display: flex; flex-wrap: wrap; gap: 12rpx; }
.tag-info { background: rgba(0,123,255,0.1); color: #007BFF; }
.form-section { padding: 0 32rpx; }
.input-field-lg {
	width: 100%; height: 88rpx; font-size: 30rpx; padding: 0 20rpx;
	border-bottom: 2rpx solid #E8E8E8; box-sizing: border-box; color: #2D3436; line-height: 88rpx;
}
.picker-field { color: #B2BEC3; }
.picker-field.has-value { color: #2D3436; }
.season-options { display: flex; gap: 16rpx; }
.season-item {
	flex: 1; text-align: center; padding: 18rpx 0; background: #F5F6FA;
	border-radius: 12rpx; font-size: 26rpx; color: #636E72;
	border: 2rpx solid transparent; transition: all 0.3s;
}
.season-item.active { background: rgba(108,92,231,0.1); color: #6C5CE7; border-color: #6C5CE7; }
.textarea-field { height: 180rpx; line-height: 1.6; padding-top: 20rpx; }
.submit-section { padding: 40rpx 32rpx; }
</style>
