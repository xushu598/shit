const { get, post } = require('../../utils/request')
const app = getApp()

Page({
  data: {
    loggedIn: false,
    userInfo: null,
    level: 1
  },

  onShow() {
    this.checkLogin()
  },

  checkLogin() {
    const token = wx.getStorageSync('token')
    if (!token) {
      this.setData({ loggedIn: false, userInfo: null })
      return
    }
    this.setData({ loggedIn: true })
    this.loadUserInfo()
  },

  loadUserInfo() {
    get('/auth/me').then((data) => {
      const points = data.points || 0
      this.setData({ userInfo: data, level: Math.floor(points / 50) + 1 })
    }).catch(() => {
      if (!wx.getStorageSync('token')) {
        this.setData({ loggedIn: false, userInfo: null })
      }
    })
  },

  goLogin() {
    wx.navigateTo({ url: '/pages/login/login' })
  },

  goRegister() {
    wx.showModal({
      title: '注册',
      editable: true,
      placeholderText: '用户名',
      success: (res) => {
        if (!res.confirm || !res.content) return
        const username = res.content
        // 简化：注册后默认密码，这里引导用户输入密码
        wx.showModal({
          title: '设置密码',
          editable: true,
          placeholderText: '密码',
          success: (res2) => {
            if (!res2.confirm || !res2.content) return
            post('/auth/register', { username, password: res2.content, nickname: username })
              .then(() => {
                wx.showToast({ title: '注册成功，请登录', icon: 'success' })
              }).catch(() => {})
          }
        })
      }
    })
  },

  logout() {
    wx.removeStorageSync('token')
    app.globalData.token = ''
    app.globalData.userInfo = null
    this.setData({ loggedIn: false, userInfo: null })
    wx.showToast({ title: '已退出登录', icon: 'none' })
  },

  openQuiz() {
    wx.navigateTo({ url: '/pages/quiz/quiz' })
  },

  openGraph() {
    wx.navigateTo({ url: '/pages/graph/graph' })
  },

  openRoutes() {
    wx.switchTab({ url: '/pages/routes/routes' })
  },

  openBadges() {
    wx.switchTab({ url: '/pages/badges/badges' })
  },

  openHotels() {
    wx.navigateTo({ url: '/pages/hotels/hotels' })
  },

  openFeedback() {
    wx.navigateTo({ url: '/pages/feedback/feedback' })
  }
})
