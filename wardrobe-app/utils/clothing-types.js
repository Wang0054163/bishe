/**
 * 服装分类大全 - 统一管理所有衣物类型
 * 大类 → 具体款式
 */
export const clothingCategories = {
	// ===== 上装 =====
	'上装-T恤': [
		'圆领T恤', 'V领T恤', 'Polo衫', '落肩/Oversize T恤',
		'短款露脐T恤', '长袖T恤', '条纹T恤', '短袖T恤'
	],
	'上装-衬衫': [
		'正装衬衫', '休闲衬衫', '格子衬衫', '条纹衬衫',
		'法式衬衫', '雪纺衫', '真丝衬衫', '牛仔衬衫',
		'泡泡袖衬衫', '灯芯绒衬衫'
	],
	'上装-针织/毛衣': [
		'针织开衫', 'V领开衫', '圆领毛衣', 'V领毛衣',
		'高领毛衣', '半高领毛衣', '马海毛毛衣', '镂空针织衫',
		'小香风针织衫', '针织坎肩'
	],
	'上装-卫衣': [
		'连帽卫衣', '圆领卫衣', '拉链卫衣', '半拉链卫衣',
		'短款卫衣'
	],
	'上装-背心/吊带': [
		'吊带背心', '宽肩背心', '挂脖背心', '抹胸',
		'工字背心', '束腰','马甲'
	],

	// ===== 下装（裤子 + 短裙） =====
	'下装-牛仔裤': [
		'直筒牛仔裤', '微喇牛仔裤', '阔腿牛仔裤',
		'紧身牛仔裤', '老爹牛仔裤', '拖地牛仔裤',
		'背带牛仔裤'
	],
	'下装-休闲裤': [
		'束脚运动裤', '阔腿运动裤', '抽绳休闲裤',
		'工装裤', '降落伞裤', '棉麻裤', '灯笼裤',
		'背带休闲裤'
	],
	'下装-正装裤': [
		'西装直筒裤', '烟管裤', '微喇西裤', '打褶西裤', '背带西裤'
	],
	'下装-短裤': [
		'牛仔短裤', '运动短裤', '骑行裤', '百慕大短裤',
		'热裤', '五分裤', '七分裤', '背带短裤'
	],
	'下装-短裙': [
		'A字短裙', '百褶短裙', '包臀短裙', '牛仔短裙',
		'运动短裙', '网球裙', '皮裙', '蕾丝裙', '雪纺裙'
	],
	'下装-半身裙': [
		'A字裙', '百褶裙', '包臀裙', '直筒裙', '伞裙',
		'鱼尾裙', '蛋糕裙', '雪纺裙', '碎花裙',
		'蕾丝裙', '中长裙', '长裙', '皮裙'
	],
	// ===== 裙装（连衣裙  + 礼服） =====
	'裙装-连衣裙': [
		'吊带裙', '衬衫裙', '茶歇裙', '背心裙', '针织裙',
		'T恤裙', 'Lo裙', 'JK制服裙', '马面裙',
		'旗袍', '新中式连衣裙', '汉服'
	],
	'裙装-礼服': [
		'晚礼服', '敬酒服', '伴娘服', '小礼服', '婚纱'
	],

	// ===== 套装 =====
	'套装': [
		'西装套装', '运动套装', '小香风套装',
		'工装连体裤', '牛仔背带裤', '背带裙', '连体短裤'
	],

	// ===== 外套 =====
	'外套-春秋薄款': [
		'休闲西装', '正装西装', '短款西装',
		'双排扣风衣', '短款风衣', '牛仔外套',
		'机车皮衣', '飞行员夹克', '棒球服',
		'小香风外套', '工装夹克', '冲锋衣', '防晒服', '披肩','羊毛外套'
	],
	'外套-冬季厚款': [
		'羊毛大衣', '羊绒大衣', '牛角扣大衣',
		'长款羽绒服', '短款面包服', '轻薄羽绒服', '派克大衣',
		'羊羔毛外套', '皮毛一体外套', '泰迪熊大衣', '环保皮草',
		'棉袄', '棉服'
	],

	// ===== 袜子 =====
	'袜子': [
		'短袜', '中筒袜', '长筒袜', '过膝袜',
		'连裤袜', '丝袜', '光腿神器', '加绒打底袜',
		'运动袜', '羊毛袜', '蕾丝袜', '船袜'
	],

	// ===== 鞋靴 =====
	'鞋靴': [
		'皮鞋', '休闲鞋', '帆布鞋', '运动鞋', '凉鞋',
		'高跟鞋', '平底鞋', '马丁靴', '雪地靴',
		'短靴', '长靴', '工装靴', '拖鞋',
		'乐福鞋', '单鞋', '穆勒鞋'
	],

	// ===== 包袋 =====
	'包袋': [
		'手提包', '单肩包', '斜挎包', '双肩背包',
		'钱包', '卡包', '腰包', '托特包', '链条包'
	],

	// ===== 配饰 =====
	'配饰': [
		'手表', '项链', '手链', '耳环', '戒指', '发饰',
		'围巾', '丝巾', '帽子', '腰带', '领带', '墨镜',
		'胸针', '袖扣', '披肩'
	]
}

/**
 * 获取所有具体款式的扁平列表（用于AI prompt）
 */
export function getAllTypes() {
	const types = []
	Object.values(clothingCategories).forEach(items => {
		items.forEach(item => {
			if (!types.includes(item)) types.push(item)
		})
	})
	return types
}

/**
 * 根据衣物的详细类型映射到筛选大类
 * 返回: '上装','下装','裙装','套装','外套','袜子','鞋子','包袋','配饰','其他'
 */
export function getCategoryGroup(type) {
	if (!type) return '其他'
	const t = type.toLowerCase()

	// ① 裙装（仅连衣裙和礼服 - 独立穿着的整体裙）
	if (t.includes('裙装') || t.includes('连衣裙') || t.includes('吊带裙') || t.includes('礼服') || t.includes('婚纱') || t.includes('旗袍') || t.includes('汉服') || t.includes('茶歇裙') || t.includes('衬衫裙') || t.includes('背心裙') || t.includes('针织裙') || t.includes('t恤裙') || t.includes('lo裙') || t.includes('jk制服裙') || t.includes('马面裙')) return '裙装'
	// ② 下装（裤子 + 短裙 + 半身裙）
	if (t.includes('下装') || t.includes('裤') || t.includes('短裙') || t.includes('网球裙') || t.includes('半身裙')) return '下装'
	// 其他裙类（非连衣裙）也归下装
	if (t.includes('裙') && !t.includes('裙装')) return '下装'
	// ③ 套装（不含背带裤，背带裤在下装）
	if (t.includes('套装') || t.includes('连体')) return '套装'
	// ④ 外套（含披肩）
	if (t.includes('外套') || t.includes('大衣') || t.includes('羽绒') || t.includes('风衣') || t.includes('夹克') || t.includes('皮衣') || t.includes('棒球服') || t.includes('冲锋衣') || t.includes('防晒服') || t.includes('棉袄') || t.includes('棉服') || t.includes('披肩')) return '外套'
	// ⑤ 上装（到这里已排除裙和裤）
	if (t.includes('上装') || t.includes('t恤') || t.includes('polo') || t.includes('衬衫') || t.includes('卫衣') || t.includes('毛衣') || t.includes('针织') || t.includes('背心') || t.includes('吊带') || t.includes('短袖') || t.includes('长袖') || t.includes('坎肩') || t.includes('雪纺衫') || t.includes('束腰')) return '上装'
	// ⑥ 袜子
	if (t.includes('袜') || t.includes('丝袜') || t.includes('光腿神器') || t.includes('连裤袜') || t.includes('打底袜')) return '袜子'
	// ⑦ 鞋
	if (t.includes('鞋') || t.includes('靴') || t.includes('拖鞋') || t.includes('凉鞋')) return '鞋子'
	// ⑧ 包袋
	if (t.includes('包') || t.includes('钱包') || t.includes('卡包')) return '包袋'
	// ⑨ 配饰
	if (t.includes('配饰') || t.includes('手表') || t.includes('项链') || t.includes('耳环') || t.includes('戒指') || t.includes('围巾') || t.includes('帽子') || t.includes('腰带') || t.includes('墨镜') || t.includes('领带') || t.includes('丝巾') || t.includes('发饰')) return '配饰'

	// 兜底：在clothingCategories中反向查找
	for (const [catKey, items] of Object.entries(clothingCategories)) {
		if (items.includes(type)) {
			if (catKey.includes('上装')) return '上装'
			if (catKey.includes('下装')) return '下装'
			if (catKey.includes('裙装')) return '裙装'
			if (catKey.includes('套装')) return '套装'
			if (catKey.includes('外套')) return '外套'
			if (catKey.includes('袜')) return '袜子'
			if (catKey.includes('鞋')) return '鞋子'
			if (catKey.includes('包')) return '包袋'
			if (catKey.includes('配饰')) return '配饰'
		}
	}

	return '其他'
}
