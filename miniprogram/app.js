const { DEFAULT_BASE_URL } = require('./utils/config')

App({
  globalData: {
    // 后端接口基础地址
    baseUrl: DEFAULT_BASE_URL,
    userInfo: null,
    token: ''
  },

  onLaunch() {
    const token = wx.getStorageSync('token')
    if (token) {
      this.globalData.token = token
    }

    // 统一使用 utils/config.js 中的后端地址，避免旧缓存覆盖导致真机请求 127.0.0.1。
  }
})
