const { post } = require('../../utils/request')
const app = getApp()

Page({
  data: {
    username: '',
    password: '',
    loading: false
  },

  onInput(e) {
    const { field } = e.currentTarget.dataset
    this.setData({ [field]: e.detail.value })
  },

  onLogin() {
    const { username, password } = this.data
    if (!username || !password) {
      wx.showToast({ title: '请输入用户名和密码', icon: 'none' })
      return
    }
    if (this.data.loading) return
    this.setData({ loading: true })

    post('/auth/login', { username, password }).then((data) => {
      app.globalData.token = data.token
      app.globalData.userInfo = data
      wx.setStorageSync('token', data.token)
      this.setData({ loading: false })
      wx.showToast({ title: '登录成功', icon: 'success' })
      setTimeout(() => {
        wx.navigateBack({
          delta: 1,
          fail: () => {
            wx.switchTab({ url: '/pages/profile/profile' })
          }
        })
      }, 500)
    }).catch(() => {
      this.setData({ loading: false })
    })
  },

  goRegister() {
    wx.switchTab({ url: '/pages/profile/profile' })
  }
})
