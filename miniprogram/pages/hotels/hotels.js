const { get, post, del } = require('../../utils/request')

Page({
  data: {
    hotels: [],
    loading: false,
    needLogin: false
  },

  onShow() {
    this.loadHotels()
  },

  loadHotels() {
    this.setData({ loading: true, needLogin: false })
    get('/hotels').then((data) => {
      this.setData({ hotels: data || [], loading: false })
    }).catch((err) => {
      this.setData({ loading: false })
      if (err && err.code === 401) {
        this.setData({ needLogin: true })
      }
    })
  },

  toggleSubscribe(e) {
    if (!wx.getStorageSync('token')) {
      this.setData({ needLogin: true })
      return
    }

    const { id, subscribed } = e.currentTarget.dataset
    const isSubscribed = subscribed === true || subscribed === 'true'
    const request = isSubscribed ? del(`/hotels/${id}/subscribe`) : post(`/hotels/${id}/subscribe`, {})
    request.then(() => {
      wx.showToast({
        title: isSubscribed ? '已取消订阅' : '订阅成功',
        icon: 'none'
      })
      this.loadHotels()
    }).catch(() => {})
  },

  goLogin() {
    wx.navigateTo({ url: '/pages/login/login' })
  }
})
