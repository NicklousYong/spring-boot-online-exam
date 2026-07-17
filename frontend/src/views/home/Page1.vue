<template>
  <div class="home-page page1">
    <div class="home-page-wrapper" id="page1-wrapper">
      <div class="page1-bg">Feature</div>
      <h2>What can <span>Online System</span> do for you </h2>
      <div class="title-line-wrapper page1-line"></div>
      <list :data-source="features" />
    </div>
  </div>
</template>

<script>
import List from './List'
const featuresCN = [
  {
    title: '智能组卷',
    content: '基于算法智能组卷，支持随机与策略组卷模式',
    src: 'https://gw.alipayobjects.com/zos/rmsportal/VriUmzNjDnjoFoFFZvuh.svg',
    color: '#667eea',
    shadowColor: 'rgba(102,126,234,.12)'
  },
  {
    title: '在线考试',
    content: '实时监考防作弊，支持多种题型自动判分',
    src: 'https://gw.alipayobjects.com/zos/rmsportal/smwQOoxCjXVbNAKMqvWk.svg',
    color: '#764ba2',
    shadowColor: 'rgba(118,75,162,.12)'
  },
  {
    title: '数据分析',
    content: '多维度考试数据分析，可视化成绩报表',
    src: 'https://gw.alipayobjects.com/zos/rmsportal/hBbIHzUsSbSxrhoRFYzi.svg',
    color: '#f5222d',
    shadowColor: 'rgba(245,34,45,.12)'
  },
  {
    title: '题库管理',
    content: '海量题库分类管理，支持批量导入导出',
    src: 'https://gw.alipayobjects.com/zos/rmsportal/BISfzKcCNCYFmTYcUygW.svg',
    color: '#13c2c2',
    shadowColor: 'rgba(19,194,194,.12)'
  },
  {
    title: '权限管理',
    content: '灵活的角色权限体系，精细化访问控制',
    src: 'https://gw.alipayobjects.com/zos/rmsportal/pbmKMSFpLurLALLNliUQ.svg',
    color: '#fa8c16',
    shadowColor: 'rgba(250,140,22,.12)'
  },
  {
    title: '响应式设计',
    content: '完美适配桌面与移动端，随时随地考试',
    src: 'https://gw.alipayobjects.com/zos/rmsportal/RpJIQitGbSCHwLMimybX.svg',
    color: '#52c41a',
    shadowColor: 'rgba(82,196,26,.12)'
  }
]

export default {
  name: 'Page1',
  components: {
    List
  },
  data () {
    return {
      features: featuresCN
    }
  },
  created () {
    this.updateFeatures()
  },
  methods: {
    updateFeatures () {
      const arr = featuresCN
      const newArr = [[], [], []]
      arr.forEach((item, index) => {
        newArr[Math.floor(index / 3)].push(item)
      })
      this.features = newArr
    }
  }
}
</script>
