<template>
  <a-card :bordered="false" class="mastery-page">
    <div class="page-header">
      <h2>🎯 知识点掌握度</h2>
      <a-button icon="reload" @click="loadData" :loading="loading">刷新</a-button>
    </div>

    <a-row :gutter="16">
      <!-- 概览列表 -->
      <a-col :span="14">
        <a-card title="各学科掌握情况" :bordered="false" :loading="loading">
          <a-empty v-if="!records.length" description="暂无掌握度数据，多答题后会自动统计" />
          <div v-else class="mastery-list">
            <div v-for="item in records" :key="item.categoryId" class="mastery-item">
              <div class="mastery-header">
                <span class="cat-name">{{ item.categoryName }}</span>
                <span class="mastery-rate" :style="{ color: getRateColor(item.masteryRate) }">
                  {{ (item.masteryRate || 0).toFixed(1) }}%
                </span>
              </div>
              <div class="mastery-bar">
                <div class="mastery-bar-inner"
                     :style="{ width: (item.masteryRate || 0) + '%', background: getRateGradient(item.masteryRate) }">
                </div>
              </div>
              <div class="mastery-meta">
                <span>答题 {{ item.totalCount || 0 }} 次</span>
                <span>正确 {{ item.correctCount || 0 }} 次</span>
                <a-tag :color="getRateTagColor(item.masteryRate)" size="small">
                  {{ getRateLevel(item.masteryRate) }}
                </a-tag>
              </div>
            </div>
          </div>
        </a-card>
      </a-col>

      <!-- 雷达图 -->
      <a-col :span="10">
        <a-card title="掌握度雷达图" :bordered="false" :loading="loading">
          <div v-if="radar.indicators && radar.indicators.length" class="radar-wrapper">
            <svg :viewBox="`0 0 ${size} ${size}`" class="radar-svg">
              <!-- 网格圆 -->
              <circle v-for="r in gridLevels" :key="r"
                      :cx="center" :cy="center" :r="r * maxRadius"
                      fill="none" stroke="#e8e8e8" stroke-width="1" />
              <!-- 轴线 -->
              <line v-for="(angle, i) in angles" :key="'line-'+i"
                    :x1="center" :y1="center"
                    :x2="center + maxRadius * Math.cos(angle - Math.PI/2)"
                    :y2="center + maxRadius * Math.sin(angle - Math.PI/2)"
                    stroke="#e8e8e8" stroke-width="1" />
              <!-- 数据多边形 -->
              <polygon
                :points="dataPoints"
                fill="rgba(24, 144, 255, 0.25)"
                stroke="#1890ff" stroke-width="2" />
              <!-- 数据点 -->
              <circle v-for="(p, i) in dataPointsArr" :key="'pt-'+i"
                      :cx="p.x" :cy="p.y" r="3" fill="#1890ff" />
              <!-- 标签 -->
              <text v-for="(label, i) in labels" :key="'lb-'+i"
                    :x="label.x" :y="label.y"
                    text-anchor="middle" dominant-baseline="middle"
                    font-size="12" fill="#1B3A5C">
                {{ radar.indicators[i] }}
              </text>
            </svg>
          </div>
          <a-empty v-else description="暂无数据" />
        </a-card>
      </a-col>
    </a-row>

    <!-- 热力图（按掌握度高低排序的色块） -->
    <a-card title="掌握度热力图" :bordered="false" style="margin-top: 16px" :loading="loading">
      <a-empty v-if="!records.length" description="暂无数据" />
      <div v-else class="heatmap">
        <div v-for="item in sortedRecords" :key="item.categoryId"
             class="heatmap-cell"
             :style="{ background: getHeatColor(item.masteryRate) }"
             :title="`${item.categoryName}: ${(item.masteryRate || 0).toFixed(1)}%`">
          <div class="heatmap-name">{{ item.categoryName }}</div>
          <div class="heatmap-rate">{{ (item.masteryRate || 0).toFixed(0) }}%</div>
        </div>
      </div>
    </a-card>
  </a-card>
</template>

<script>
import { getMasteryOverview, getMasteryRadar } from '@/api/mastery'

export default {
  name: 'MasteryPage',
  data () {
    return {
      loading: false,
      records: [],
      radar: {},
      size: 400,
      maxRadius: 140
    }
  },
  computed: {
    center () { return this.size / 2 },
    gridLevels () {
      return [0.2, 0.4, 0.6, 0.8, 1].map(r => r * this.maxRadius)
    },
    angles () {
      const n = (this.radar.indicators || []).length
      return Array.from({ length: n }, (_, i) => (i / n) * 2 * Math.PI)
    },
    dataPointsArr () {
      const values = this.radar.values || []
      return values.map((v, i) => {
        const angle = this.angles[i]
        const r = (v / 100) * this.maxRadius
        return {
          x: this.center + r * Math.cos(angle - Math.PI / 2),
          y: this.center + r * Math.sin(angle - Math.PI / 2)
        }
      })
    },
    dataPoints () {
      return this.dataPointsArr.map(p => `${p.x},${p.y}`).join(' ')
    },
    labels () {
      const n = (this.radar.indicators || []).length
      return Array.from({ length: n }, (_, i) => {
        const angle = (i / n) * 2 * Math.PI
        const r = this.maxRadius + 20
        return {
          x: this.center + r * Math.cos(angle - Math.PI / 2),
          y: this.center + r * Math.sin(angle - Math.PI / 2)
        }
      })
    },
    sortedRecords () {
      return [...this.records].sort((a, b) => (b.masteryRate || 0) - (a.masteryRate || 0))
    }
  },
  mounted () {
    this.loadData()
  },
  methods: {
    loadData () {
      this.loading = true
      const userId = this.$store.getters.userId || 'a1b661031adf4a8f969f1869d479fe74'
      getMasteryOverview(userId).then(res => {
        if (res.code === 0) {
          this.records = res.data || []
        }
      })
      getMasteryRadar(userId).then(res => {
        if (res.code === 0) {
          this.radar = res.data || {}
        }
      }).finally(() => {
        this.loading = false
      })
    },
    getRateColor (rate) {
      if (rate == null) return '#888'
      if (rate >= 75) return '#52c41a'
      if (rate >= 50) return '#faad14'
      return '#ff4d4f'
    },
    getRateGradient (rate) {
      if (rate == null) return '#d9d9d9'
      if (rate >= 75) return 'linear-gradient(90deg, #95de64, #52c41a)'
      if (rate >= 50) return 'linear-gradient(90deg, #ffd666, #faad14)'
      return 'linear-gradient(90deg, #ff7875, #ff4d4f)'
    },
    getRateTagColor (rate) {
      if (rate == null) return 'default'
      if (rate >= 75) return 'green'
      if (rate >= 50) return 'orange'
      return 'red'
    },
    getRateLevel (rate) {
      if (rate == null) return '未测试'
      if (rate >= 75) return '掌握良好'
      if (rate >= 50) return '基本掌握'
      if (rate >= 25) return '薄弱'
      return '亟需加强'
    },
    getHeatColor (rate) {
      if (rate == null) return '#f0f0f0'
      // 红→黄→绿 渐变
      if (rate >= 90) return '#52c41a'
      if (rate >= 75) return '#73d13d'
      if (rate >= 60) return '#a0d911'
      if (rate >= 50) return '#fadb14'
      if (rate >= 35) return '#faad14'
      if (rate >= 20) return '#fa8c16'
      return '#ff4d4f'
    }
  }
}
</script>

<style lang="less" scoped>
.mastery-page {
  min-height: calc(100vh - 180px);
}
.page-header {
  display: flex; justify-content: space-between; align-items: center;
  margin-bottom: 16px;
  h2 { margin: 0; color: #1B3A5C; }
}
.mastery-list {
  .mastery-item {
    padding: 12px 0;
    border-bottom: 1px solid #f0f0f0;
    &:last-child { border-bottom: none; }
  }
  .mastery-header {
    display: flex; justify-content: space-between; align-items: center;
    margin-bottom: 6px;
    .cat-name { font-weight: 600; color: #1B3A5C; }
    .mastery-rate { font-size: 18px; font-weight: 600; }
  }
  .mastery-bar {
    height: 12px; background: #f0f0f0; border-radius: 6px; overflow: hidden;
    .mastery-bar-inner {
      height: 100%; transition: width 0.5s; border-radius: 6px;
    }
  }
  .mastery-meta {
    margin-top: 6px; display: flex; align-items: center; gap: 12px;
    font-size: 12px; color: #888;
  }
}
.radar-wrapper {
  display: flex; justify-content: center;
  .radar-svg { width: 100%; max-width: 400px; height: auto; }
}
.heatmap {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(140px, 1fr));
  gap: 12px;
  .heatmap-cell {
    padding: 16px; border-radius: 8px; text-align: center; color: #fff;
    transition: transform 0.2s;
    &:hover { transform: scale(1.05); }
    .heatmap-name { font-size: 13px; opacity: 0.9; }
    .heatmap-rate { font-size: 22px; font-weight: 700; margin-top: 4px; }
  }
}
</style>
