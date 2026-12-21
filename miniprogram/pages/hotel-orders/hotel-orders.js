const { get, post } = require('../../utils/request')

Page({
  data: {
    orders: [],
    loading: false,
    needLogin: false
  },

  onShow() {
    this.loadOrders()
  },

  loadOrders() {
    this.setData({ loading: true, needLogin: false })
    get('/hotel-orders/mine').then((data) => {
      this.setData({ orders: data || [], loading: false })
    }).catch((err) => {
      this.setData({ loading: false })
      if (err && err.code === 401) {
        this.setData({ needLogin: true })
      }
    })
  },

  cancel(e) {
    const id = e.currentTarget.dataset.id
    post(`/hotel-orders/${id}/cancel`, {}).then(() => {
      wx.showToast({ title: '已取消', icon: 'none' })
      this.loadOrders()
    }).catch(() => {})
  },

  goLogin() {
    wx.navigateTo({ url: '/pages/login/login' })
  },

  goHotels() {
    wx.navigateTo({ url: '/pages/hotels/hotels' })
  }
})
