<template>
  <div class="rank-page">
    <div class="page-header">
      <h2>模考排行</h2>
      <a-space>
        <a-input-number v-model="examId" placeholder="考试ID" style="width: 120px" />
        <a-button type="primary" @click="loadExamRank">查看排名</a-button>
        <a-button @click="loadLeaderboard">总排行榜</a-button>
      </a-space>
    </div>

    <!-- 个人排名 -->
    <a-row :gutter="16">
      <a-col :span="8">
        <a-card title="我的排名" :bordered="false">
          <div v-if="myRank">
            <a-statistic title="当前排名" :value="myRank.rank" :value-style="{ color: '#faad14', fontSize: '36px' }" />
            <a-statistic title="最新分数" :value="myRank.score" :value-style="{ color: '#52c41a' }" />
            <div style="margin-top: 12px; color: #888">{{ myRank.createTime }}</div>
          </div>
          <a-empty v-else description="暂无排名" />
        </a-card>
      </a-col>

      <!-- 排名趋势 -->
      <a-col :span="16">
        <a-card title="排名趋势" :bordered="false">
          <div v-if="trend.length" class="trend-chart">
            <svg :viewBox="`0 0 500 200`" class="trend-svg">
              <line x1="50" y1="150" x2="450" y2="150" stroke="#e2e8f0" />
              <line x1="50" y1="30" x2="50" y2="150" stroke="#e2e8f0" />
              <polyline
                :points="trendPoints"
                fill="none"
                stroke="#6366f1"
                stroke-width="2"
              />
              <circle
                v-for="(p, i) in trendPointsArr"
                :key="i"
                :cx="p.x"
                :cy="p.y"
                r="4"
                fill="#6366f1"
              />
              <text
                v-for="(item, i) in trend"
                :key="'lb-'+i"
                :x="50 + i * (400 / Math.max(trend.length - 1, 1))"
                :y="170"
                text-anchor="middle"
                font-size="10"
                fill="#888"
              >{{ item.date }}</text>
            </svg>
          </div>
          <a-empty v-else description="暂无趋势数据" />
        </a-card>
      </a-col>
    </a-row>

    <!-- 总排行榜 -->
    <a-card title="排行榜" :bordered="false" style="margin-top: 16px">
      <a-table :data-source="leaderboard" :pagination="{ pageSize: 10 }">
        <a-table-column title="排名" data-index="rank">
          <template slot-scope="text">
            <a-tag v-if="text === 1" color="gold">🥇</a-tag>
            <a-tag v-else-if="text === 2" color="orange">🥈</a-tag>
            <a-tag v-else-if="text === 3" color="cyan">🥉</a-tag>
            <span v-else>{{ text }}</span>
          </template>
        </a-table-column>
        <a-table-column title="用户名" data-index="username" />
        <a-table-column title="最高分" data-index="maxScore" />
      </a-table>
    </a-card>

    <!-- 考试排名 -->
    <a-card v-if="examRank.length" :title="'考试 #' + examId + ' 排名'" :bordered="false" style="margin-top: 16px">
      <a-table :data-source="examRank">
        <a-table-column title="排名" data-index="rank">
          <template slot-scope="text">
            <a-tag v-if="text === 1" color="gold">🥇</a-tag>
            <a-tag v-else-if="text === 2" color="orange">🥈</a-tag>
            <a-tag v-else-if="text === 3" color="cyan">🥉</a-tag>
            <span v-else>{{ text }}</span>
          </template>
        </a-table-column>
        <a-table-column title="用户名" data-index="username" />
        <a-table-column title="分数" data-index="score" />
      </a-table>
    </a-card>
  </div>
</template>

<script>
import { getCurrentRank, getLeaderboard, getExamRank, getRankTrend } from '@/api/rank'

export default {
  name: 'RankPage',
  data () {
    return {
      examId: null,
      myRank: null,
      leaderboard: [],
      examRank: [],
      trend: []
    }
  },
  computed: {
    trendPointsArr () {
      if (!this.trend.length) return []
      const maxScore = Math.max(...this.trend.map(t => t.score), 100)
      const minScore = Math.min(...this.trend.map(t => t.score), 0)
      const range = maxScore - minScore || 1
      return this.trend.map((item, i) => ({
        x: 50 + i * (400 / Math.max(this.trend.length - 1, 1)),
        y: 150 - ((item.score - minScore) / range) * 120
      }))
    },
    trendPoints () {
      return this.trendPointsArr.map(p => `${p.x},${p.y}`).join(' ')
    }
  },
  mounted () {
    this.loadMyRank()
    this.loadLeaderboard()
    this.loadTrend()
  },
  methods: {
    loadMyRank () {
      const userId = this.$store.getters.userId || 'a1b661031adf4a8f969f1869d479fe74'
      getCurrentRank(userId).then(res => {
        if (res.code === 0) this.myRank = res.data
      })
    },
    loadLeaderboard () {
      getLeaderboard(20).then(res => {
        if (res.code === 0) this.leaderboard = res.data || []
      })
    },
    loadExamRank () {
      if (!this.examId) {
        this.$message.warning('请输入考试ID')
        return
      }
      getExamRank(this.examId).then(res => {
        if (res.code === 0) this.examRank = res.data || []
      })
    },
    loadTrend () {
      const userId = this.$store.getters.userId || 'a1b661031adf4a8f969f1869d479fe74'
      getRankTrend(userId).then(res => {
        if (res.code === 0) this.trend = res.data || []
      })
    }
  }
}
</script>

<style lang="less" scoped>
.rank-page { min-height: calc(100vh - 180px); padding: 4px; }
.page-header {
  display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px;
  h2 { margin: 0; }
}
.trend-chart { display: flex; justify-content: center;
  .trend-svg { width: 100%; height: 200px; }
}
</style>
