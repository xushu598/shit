const { get } = require('../../utils/request')

Page({
  data: {
    categories: [],
    nodes: [],
    links: [],
    filteredNodes: [],
    displayLinks: [],
    activeCategory: '0',
    categoryNames: ['非遗项目', '传承人', '地域', '分类'],
    categoryColors: ['#a9362d', '#3f6b5f', '#b98a3c', '#6b4f3a'],
    loading: false
  },

  onLoad() {
    this.loadGraph()
  },

  loadGraph() {
    this.setData({ loading: true })
    get('/graph').then((data) => {
      const fallbackNames = ['非遗项目', '传承人', '地域', '分类']
      const categoryNames = (data.categories || []).length
        ? data.categories.map((item) => item.name || '节点')
        : fallbackNames
      const nodes = data.nodes || []
      const links = data.links || []
      const nodeMap = nodes.reduce((map, node) => {
        map[node.id] = node.name
        return map
      }, {})
      const importantLinks = links.filter((link) => link.value !== '分类' && link.value !== '地域')
      const displayLinks = importantLinks.map((link) => ({
        ...link,
        sourceName: nodeMap[link.source] || link.source,
        targetName: nodeMap[link.target] || link.target
      }))
      this.setData({
        categories: data.categories || [],
        nodes,
        links,
        filteredNodes: nodes.filter((item) => String(item.category) === '0'),
        displayLinks,
        activeCategory: '0',
        categoryNames,
        loading: false
      })
    }).catch(() => {
      this.setData({ loading: false })
    })
  },

  selectCategory(e) {
    const category = e.currentTarget.dataset.category
    const filteredNodes = category === 'all'
      ? this.data.nodes
      : this.data.nodes.filter((item) => String(item.category) === String(category))
    this.setData({
      activeCategory: category,
      filteredNodes
    })
  },

  // 非遗项目节点进入详情，其他节点提示名称与类型
  onNodeTap(e) {
    const { id, name } = e.currentTarget.dataset
    if (id && id.indexOf('heritage_') === 0) {
      const projectId = id.replace('heritage_', '')
      wx.navigateTo({ url: `/pages/project-detail/project-detail?id=${projectId}` })
      return
    }
    wx.showToast({ title: name, icon: 'none' })
  },

  onLinkTap(e) {
    const { sourceName, targetName, value } = e.currentTarget.dataset
    wx.showToast({
      title: `${sourceName} - ${targetName}`,
      icon: 'none',
      duration: 2500
    })
  }
})
