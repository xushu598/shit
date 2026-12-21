const { get } = require('../../utils/request')

Page({
  data: {
    badges: [],
    loading: false,
    needLogin: false
  },

  onShow() {
    this.loadBadges()
  },

  loadBadges() {
    this.setData({ loading: true, needLogin: false })
    get('/badges/mine').then((data) => {
      this.setData({ badges: data || [], loading: false })
    }).catch((err) => {
      this.setData({ loading: false })
      if (err && err.code === 401) {
        this.setData({ needLogin: true })
      }
    })
  },

  goLogin() {
    wx.navigateTo({ url: '/pages/login/login' })
  }
})
