/**
 * 小程序环境配置
 */

// 获取本机局域网IP（需要根据实际情况修改）
// 方式1：在微信开发者工具中可以访问localhost
// 方式2：在真机上需要使用局域网IP
const getBaseUrl = () => {
	// #ifdef MP-WEIXIN
	// 微信小程序环境
	// 开发阶段：可以关闭域名校验（manifest.json中已设置 urlCheck: false）
	// 真机调试：需要使用局域网IP，例如：http://192.168.1.100:8081

	// 检测是否在开发者工具中
	const systemInfo = uni.getSystemInfoSync()
	// 如果是开发者工具，使用localhost
	if (systemInfo.platform === 'devtools') {
		return 'http://localhost:8081'
	}
	// 真机环境，需要使用实际IP（请修改为你的电脑IP）
	// 查看IP方法：终端输入 ipconfig (Windows) 或 ifconfig (Mac/Linux)
	return 'http://10.63.29.10:8081'  // 已自动配置为你的电脑IP
	// #endif

	// #ifdef H5
	// H5环境，使用代理
	return 'http://localhost:8081'
	// #endif

	// #ifdef APP-PLUS
	// App环境
	return 'http://localhost:8081'
	// #endif

	return 'http://localhost:8081'
}

export default {
	BASE_URL: getBaseUrl()
}
