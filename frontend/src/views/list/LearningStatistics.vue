<template>
  <a-card :bordered="false" class="statistics-page">
    <div class="page-header">
      <h2>📊 学习进度追踪</h2>
    </div>

    <!-- 概览卡片 -->
    <a-row :gutter="16" class="overview-cards">
      <a-col :span="6">
        <a-card>
          <a-statistic title="累计学习天数" :value="stats.totalStudyDays" suffix="天">
            <template #prefix><a-icon type="calendar" /></template>
          </a-statistic>
        </a-card>
      </a-col>
      <a-col :span="6">
        <a-card>
          <a-statistic title="累计学习时长" :value="stats.totalStudyMinutes" suffix="分钟">
            <template #prefix><a-icon type="clock-circle" /></template>
          </a-statistic>
        </a-card>
      </a-col>
      <a-col :span="6">
        <a-card>
          <a-statistic title="累计答题数" :value="stats.totalQuestions" suffix="题">
            <template #prefix><a-icon type="file-done" /></template>
          </a-statistic>
        </a-card>
      </a-col>
      <a-col :span="6">
        <a-card>
          <a-statistic
            title="总正确率"
            :value="stats.totalQuestions > 0 ? (stats.totalCorrect / stats.totalQuestions * 100).toFixed(1) : 0"
            suffix="%"
          >
            <template #prefix><a-icon type="check-circle" /></template>
          </a-statistic>
        </a-card>
      </a-col>
    </a-row>

    <!-- 周报和图表 -->
    <a-row :gutter="16" style="margin-top: 16px">
      <a-col :span="14">
        <a-card title="近7天学习趋势" :bordered="false">
          <div class="trend-chart">
            <div v-for="(day, index) in trendData" :key="index" class="trend-bar-group">
              <div class="trend-bars">
                <div class="trend-bar bar-questions" :style="{ height: getBarHeight(day.questions, maxQuestions) }">
                  <span v-if="day.questions > 0" class="bar-label">{{ day.questions }}</span>
                </div>
                <div class="trend-bar bar-correct" :style="{ height: getBarHeight(day.correct, maxQuestions) }">
                  <span v-if="day.correct > 0" class="bar-label">{{ day.correct }}</span>
                </div>
              </div>
              <div class="trend-minutes" v-if="day.minutes > 0">{{ day.minutes }}m</div>
              <div class="trend-date">{{ day.date }}</div>
            </div>
          </div>
          <div class="chart-legend">
            <span class="legend-item"><span class="legend-color bar-questions-bg"></span>答题数</span>
            <span class="legend-item"><span class="legend-color bar-correct-bg"></span>正确数</span>
          </div>
        </a-card>
      </a-col>
      <a-col :span="10">
        <a-card title="本周学习概览" :bordered="false">
          <a-descriptions :column="1" bordered size="small">
            <a-descriptions-item label="学习天数">{{ weekly.studyDays || 0 }} 天</a-descriptions-item>
            <a-descriptions-item label="学习时长">{{ weekly.totalMinutes || 0 }} 分钟</a-descriptions-item>
            <a-descriptions-item label="答题数量">{{ weekly.totalQuestions || 0 }} 题</a-descriptions-item>
            <a-descriptions-item label="正确数量">{{ weekly.totalCorrect || 0 }} 题</a-descriptions-item>
            <a-descriptions-item label="正确率">{{ (weekly.accuracyRate || 0).toFixed(1) }}%</a-descriptions-item>
          </a-descriptions>
        </a-card>
      </a-col>
    </a-row>

    <!-- 学科统计 -->
    <a-row :gutter="16" style="margin-top: 16px">
      <a-col :span="24">
        <a-card title="各学科答题统计" :bordered="false">
          <a-table
            :columns="categoryColumns"
            :dataSource="categoryData"
            :pagination="false"
            rowKey="categoryId"
          >
            <template slot="accuracyRate" slot-scope="text, record">
              <a-progress
                :percent="record.totalQuestions > 0 ? parseFloat((record.correctCount / record.totalQuestions * 100).toFixed(1)) : 0"
                size="small"
                :format="percent => percent + '%'"
              />
            </template>
          </a-table>
        </a-card>
      </a-col>
    </a-row>
  </a-card>
</template>

<script>
import { getUserStatistics, getWeeklyReport, getCategoryStats } from '@/api/statistics'

const categoryNames = {
  1: '英语', 2: '高数', 3: '大物', 4: '线代', 5: '程序设计',
  11: '言语理解与表达', 12: '判断推理', 13: '图形推理', 14: '数量关系', 15: '资料分析'
}

export default {
  name: 'LearningStatistics',
  data () {
    return {
      stats: { totalStudyDays: 0, totalStudyMinutes: 0, totalQuestions: 0, totalCorrect: 0 },
      weekly: {},
      categoryData: [],
      trendData: [],
      maxQuestions: 1,
      categoryColumns: [
        { title: '学科', dataIndex: 'categoryName', key: 'categoryName' },
        { title: '答题数', dataIndex: 'totalQuestions', key: 'totalQuestions' },
        { title: '正确数', dataIndex: 'correctCount', key: 'correctCount' },
        { title: '学习时长(分钟)', dataIndex: 'studyMinutes', key: 'studyMinutes' },
        { title: '正确率', key: 'accuracyRate', scopedSlots: { customRender: 'accuracyRate' } }
      ]
    }
  },
  mounted () {
    this.loadData()
  },
  methods: {
    loadData () {
      const userId = this.$store.getters.userId || 'a1b661031adf4a8f969f1869d479fe74'

      getUserStatistics(userId).then(res => {
        if (res.code === 0 && res.data) {
          this.stats = res.data
        }
      })

      getWeeklyReport(userId).then(res => {
        if (res.code === 0 && res.data) {
          this.weekly = res.data
          this.buildTrendData(res.data.dailyRecords || [])
        }
      })

      getCategoryStats(userId).then(res => {
        if (res.code === 0 && res.data) {
          const categoryStats = res.data.categoryStats || {}
          this.categoryData = Object.keys(categoryStats).map(key => {
            const catId = parseInt(key)
            return {
              categoryId: catId,
              categoryName: categoryNames[catId] || '未知学科',
              ...categoryStats[key]
            }
          })
        }
      })
    },
    buildTrendData (records) {
      const now = new Date()
      this.trendData = []
      this.maxQuestions = 1

      for (let i = 6; i >= 0; i--) {
        const d = new Date(now)
        d.setDate(d.getDate() - i)
        const dateStr = `${d.getMonth() + 1}/${d.getDate()}`

        const record = records.find(r => {
          const rDate = new Date(r.date)
          return rDate.toDateString() === d.toDateString()
        })

        const questions = record ? record.totalQuestions : 0
        const correct = record ? record.correctCount : 0
        const minutes = record ? record.studyMinutes : 0

        if (questions > this.maxQuestions) this.maxQuestions = questions

        this.trendData.push({ date: dateStr, questions, correct, minutes })
      }
    },
    getBarHeight (value, max) {
      if (max <= 0 || value <= 0) return '0px'
      const percent = (value / max) * 100
      return `${percent}%`
    }
  }
}
</script>

<style lang="less" scoped>
.statistics-page {
  .page-header {
    margin-bottom: 16px;
    h2 { margin: 0; color: #1B3A5C; }
  }

  .overview-cards {
    .ant-card { text-align: center; }
  }

  .trend-chart {
    display: flex;
    align-items: flex-end;
    justify-content: space-around;
    height: 280px;
    padding: 20px 10px 0;
    border-bottom: 1px solid #e8e8e8;

    .trend-bar-group {
      display: flex;
      flex-direction: column;
      align-items: center;
      flex: 1;
      height: 100%;
      justify-content: flex-end;

      .trend-bars {
        display: flex;
        align-items: flex-end;
        gap: 4px;
        height: 220px;

        .trend-bar {
          width: 24px;
          min-height: 2px;
          border-radius: 4px 4px 0 0;
          position: relative;
          transition: height 0.5s ease;
          display: flex;
          align-items: flex-start;
          justify-content: center;

          .bar-label {
            font-size: 10px;
            color: #333;
            margin-top: -18px;
            white-space: nowrap;
          }

          &.bar-questions { background: #1890ff; }
          &.bar-correct { background: #52c41a; }
        }
      }

      .trend-minutes {
        font-size: 11px;
        color: #faad14;
        margin-top: 4px;
      }

      .trend-date {
        font-size: 12px;
        color: #999;
        margin-top: 4px;
      }
    }
  }

  .chart-legend {
    display: flex;
    justify-content: center;
    gap: 24px;
    margin-top: 12px;

    .legend-item {
      display: flex;
      align-items: center;
      font-size: 12px;
      color: #666;

      .legend-color {
        display: inline-block;
        width: 16px;
        height: 12px;
        border-radius: 2px;
        margin-right: 6px;

        &.bar-questions-bg { background: #1890ff; }
        &.bar-correct-bg { background: #52c41a; }
      }
    }
  }
}
</style>
