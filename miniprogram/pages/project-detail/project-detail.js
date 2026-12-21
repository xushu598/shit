const { get } = require('../../utils/request')

Page({
  data: {
    project: null,
    inheritors: [],
    sources: [],
    loadingInheritors: false
  },

  onLoad(options) {
    const id = options.id
    if (id) {
      this.loadDetail(id)
      this.loadInheritors(id)
      this.loadSources(id)
    }
  },

  loadDetail(id) {
    get(`/heritage/project/${id}`).then((data) => {
      this.setData({ project: data })
      wx.setNavigationBarTitle({ title: data.name })
    }).catch(() => {})
  },

  loadInheritors(id) {
    this.setData({ loadingInheritors: true })
    get('/heritage/inheritor/page', {
      current: 1,
      size: 50,
      projectId: id
    }).then((data) => {
      this.setData({ inheritors: data.records || [], loadingInheritors: false })
    }).catch(() => {
      this.setData({ loadingInheritors: false })
    })
  },

  loadSources(id) {
    get(`/heritage/project/${id}/sources`).then((data) => {
      this.setData({ sources: data || [] })
    }).catch(() => {})
  },

  copySource(e) {
    const url = e.currentTarget.dataset.url
    if (!url) return
    wx.setClipboardData({
      data: url,
      success: () => {
        wx.showToast({ title: '来源链接已复制', icon: 'none' })
      }
    })
  },

  onShareAppMessage() {
    const project = this.data.project
    return {
      title: project ? `滁州非遗 · ${project.name}` : '滁州非遗数字导览',
      path: `/pages/project-detail/project-detail?id=${project ? project.id : ''}`
    }
  }
})
