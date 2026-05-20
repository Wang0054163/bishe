/**
 * API接口统一管理
 */
import http from '../utils/request.js'

// ==================== 用户模块 ====================

/** 用户登录 */
export const login = (data) => http.post('/api/user/login', data)

/** 用户注册 */
export const register = (data) => http.post('/api/user/register', data)

/** 获取用户信息 */
export const getUserInfo = () => http.get('/api/user/info')

/** 更新用户信息 */
export const updateUserInfo = (data) => http.put('/api/user/info', data)

/** 修改密码 */
export const updatePassword = (data) => http.put('/api/user/password', data)

/** 上传头像 */
export const uploadAvatar = (filePath) => http.uploadFile(filePath, '/api/user/avatar')

// ==================== 衣物管理模块 ====================

/** 获取衣物列表 */
export const getClothingList = (params) => http.get('/api/clothing/list', params)

/** 获取衣物详情 */
export const getClothingDetail = (id) => http.get(`/api/clothing/${id}`)

/** 添加衣物 */
export const addClothing = (data) => http.post('/api/clothing/add', data)

/** 更新衣物信息 */
export const updateClothing = (data) => http.put('/api/clothing/update', data)

/** 删除衣物 */
export const deleteClothing = (id) => http.del(`/api/clothing/${id}`)

/** 上传衣物图片 */
export const uploadClothingImage = (filePath) => http.uploadFile(filePath, '/api/clothing/upload')

/** AI识别衣物 */
export const aiRecognizeClothing = (data) => http.post('/api/clothing/ai-recognize', data)

/** 获取衣橱统计 */
export const getWardrobeStats = () => http.get('/api/clothing/stats')

// ==================== 天气穿搭模块 ====================

/** 获取天气信息 */
export const getWeather = (params) => http.get('/api/weather/current', params)

/** 获取未来天气预报 */
export const getWeatherForecast = (params) => http.get('/api/weather/forecast', params)

/** 根据GPS经纬度获取天气 */
export const getWeatherByLocation = (params) => http.get('/api/weather/location', params)

/** 获取AI天气穿搭建议 */
export const getWeatherOutfit = (params) => http.get('/api/outfit/weather-recommend', params)

// ==================== AI搭配推荐模块 ====================

/** 获取AI搭配推荐 */
export const getOutfitRecommend = (data) => http.post('/api/outfit/recommend', data)

/** 获取穿搭历史 */
export const getOutfitHistory = (params) => http.get('/api/outfit/history', params)

/** 获取收藏的穿搭方案 */
export const getOutfitFavorites = () => http.get('/api/outfit/favorites')

/** 获取搭配方案数量 */
export const getOutfitCount = () => http.get('/api/outfit/count')

/** 保存穿搭方案 */
export const saveOutfit = (data) => http.post('/api/outfit/save', data)

/** 更新穿搭方案 */
export const updateOutfit = (data) => http.put('/api/outfit/update', data)

/** 收藏/取消收藏穿搭方案 */
export const toggleOutfitFavorite = (id) => http.put(`/api/outfit/favorite/${id}`)

/** 删除穿搭方案 */
export const deleteOutfit = (id) => http.del(`/api/outfit/${id}`)

// ==================== 反馈模块 ====================

/** 提交意见反馈 */
export const submitFeedback = (data) => http.post('/api/feedback/submit', data)
