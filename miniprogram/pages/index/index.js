const { get } = require('../../utils/request')

Page({
  data: {
    categories: [],
    displayCategories: [],
    projects: [],
    activeCategory: null,
    searchName: '',
    page: 1,
    size: 10,
    total: 0,
    loading: false,
    finished: false,
    errorMsg: ''
  },

  onLoad() {
    this.loadCategories()
    this.loadProjects()
  },

  onPullDownRefresh() {
    this.setData({ page: 1, finished: false, projects: [], searchName: '', activeCategory: null })
    this.loadCategories()
    this.loadProjects()
    wx.stopPullDownRefresh()
  },

  onReachBottom() {
    this.loadProjects()
  },

  loadCategories() {
    get('/heritage/category/tree').then((data) => {
      const displayCategories = [{ id: null, name: '全部' }]
        .concat(this.flattenCategories(data || []))
      this.setData({ categories: data, displayCategories })
    }).catch(() => {})
  },

  flattenCategories(list) {
    return (list || []).reduce((result, item) => {
      result.push(item)
      if (item.children && item.children.length) {
        result = result.concat(this.flattenCategories(item.children))
      }
      return result
    }, [])
  },

  loadProjects() {
    if (this.data.loading || this.data.finished) return
    this.setData({ loading: true })

    const params = {
      current: this.data.page,
      size: this.data.size
    }
    if (this.data.searchName) {
      params.name = this.data.searchName
    }
    if (this.data.activeCategory) {
      params.categoryId = this.data.activeCategory
    }

    get('/heritage/project/page', params).then((data) => {
      const records = data.records || []
      const projects = this.data.page === 1 ? records : this.data.projects.concat(records)
      this.setData({
        projects,
        total: data.total,
        page: this.data.page + 1,
        finished: projects.length >= data.total,
      loading: false,
      errorMsg: ''
      })
    }).catch((err) => {
      this.setData({
        loading: false,
        errorMsg: (err && err.message) || '项目加载失败'
      })
    })
  },

  reloadProjects() {
    this.setData({ page: 1, finished: false, projects: [], errorMsg: '' })
    this.loadProjects()
  },

  onSelectCategory(e) {
    const id = e.currentTarget.dataset.id || null
    this.setData({
      activeCategory: id,
      page: 1,
      finished: false,
      projects: []
    })
    this.loadProjects()
  },

  onSearchInput(e) {
    this.setData({ searchName: e.detail.value })
  },

  onSearchConfirm() {
    this.setData({ page: 1, finished: false, projects: [] })
    this.loadProjects()
  },

  onClearSearch() {
    this.setData({ searchName: '', page: 1, finished: false, projects: [] })
    this.loadProjects()
  },

  onProjectTap(e) {
    const id = e.currentTarget.dataset.id
    wx.navigateTo({ url: `/pages/project-detail/project-detail?id=${id}` })
  },

  openRoutes() {
    wx.switchTab({ url: '/pages/routes/routes' })
  },

  openBadges() {
    wx.switchTab({ url: '/pages/badges/badges' })
  },

  openQuiz() {
    wx.navigateTo({ url: '/pages/quiz/quiz' })
  },

  openHotels() {
    wx.navigateTo({ url: '/pages/hotels/hotels' })
  },

  openGraph() {
    wx.navigateTo({ url: '/pages/graph/graph' })
  },

  onShareAppMessage() {
    return {
      title: '滁州非遗数字导览',
      path: '/pages/index/index'
    }
  }
})
