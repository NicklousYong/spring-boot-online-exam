<template>
  <a-card :bordered="false" class="checkin-page">
    <div class="page-header">
      <h2>📅 每日打卡</h2>
      <a-button icon="reload" @click="loadData" :loading="loading">刷新</a-button>
    </div>

    <!-- 顶部统计卡片 -->
    <a-row :gutter="16" class="stats-row">
      <a-col :span="6">
        <a-card :bordered="false" class="stat-card stat-today">
          <a-statistic title="今日状态" :value="status.checkedToday ? '已打卡' : '未打卡'"
                       :value-style="{ color: status.checkedToday ? '#52c41a' : '#ff4d4f' }" />
          <div class="stat-sub">今日学习 {{ status.todayMinutes || 0 }} 分钟</div>
        </a-card>
      </a-col>
      <a-col :span="6">
        <a-card :bordered="false" class="stat-card stat-streak">
          <a-statistic title="连续打卡" :value="status.streak || 0" suffix="天"
                       :value-style="{ color: '#faad14' }" />
          <div class="stat-sub">坚持下去！</div>
        </a-card>
      </a-col>
      <a-col :span="6">
        <a-card :bordered="false" class="stat-card stat-days">
          <a-statistic title="累计打卡" :value="status.totalDays || 0" suffix="天" />
          <div class="stat-sub">总学习时长</div>
        </a-card>
      </a-col>
      <a-col :span="6">
        <a-card :bordered="false" class="stat-card stat-minutes">
          <a-statistic title="累计学习" :value="status.totalMinutes || 0" suffix="分钟"
                       :value-style="{ color: '#1890ff' }" />
          <div class="stat-sub">约 {{ ((status.totalMinutes || 0) / 60).toFixed(1) }} 小时</div>
        </a-card>
      </a-col>
    </a-row>

    <a-row :gutter="16" style="margin-top: 16px">
      <!-- 打卡操作 -->
      <a-col :span="10">
        <a-card title="今日打卡" :bordered="false">
          <a-form-model :label-col="{ span: 6 }" :wrapper-col="{ span: 16 }">
            <a-form-model-item label="学习时长">
              <a-input-number v-model="form.studyMinutes" :min="0" :max="1440" :step="5" style="width: 100%">
                <template slot="addonAfter">分钟</template>
              </a-input-number>
            </a-form-model-item>
            <a-form-model-item label="学习心得">
              <a-textarea v-model="form.note" :rows="4" placeholder="今天学了什么？记录一下吧（可选）" />
            </a-form-model-item>
            <a-form-model-item :wrapper-col="{ span: 16, offset: 6 }">
              <a-button type="primary" size="large" block :loading="submitting" @click="doCheckIn">
                {{ status.checkedToday ? '更新今日打卡' : '立即打卡' }}
              </a-button>
            </a-form-model-item>
          </a-form-model>
        </a-card>
      </a-col>

      <!-- 学习日历 -->
      <a-col :span="14">
        <a-card title="学习日历" :bordered="false">
          <a-calendar :value="calendarValue" @panelChange="onPanelChange">
            <template slot="dateCellRender" slot-scope="date">
              <div v-if="getCheckIn(date)" class="checkin-cell">
                <a-badge status="success" :text="`${getCheckIn(date).studyMinutes}分钟`" />
              </div>
            </template>
          </a-calendar>
        </a-card>
      </a-col>
    </a-row>
  </a-card>
</template>

<script>
import { checkInToday, getCheckInStatus, getCheckInCalendar } from '@/api/checkin'
import moment from 'moment'

export default {
  name: 'CheckInPage',
  data () {
    return {
      loading: false,
      submitting: false,
      status: {},
      calendarValue: moment(),
      checkInMap: {},
      form: {
        studyMinutes: 30,
        note: ''
      }
    }
  },
  mounted () {
    this.loadData()
  },
  methods: {
    loadData () {
      this.loading = true
      const userId = this.$store.getters.userId || 'a1b661031adf4a8f969f1869d479fe74'
      getCheckInStatus(userId).then(res => {
        if (res.code === 0) {
          this.status = res.data || {}
        }
      }).finally(() => {
        this.loading = false
      })
      this.loadCalendar()
    },
    loadCalendar () {
      const userId = this.$store.getters.userId || 'a1b661031adf4a8f969f1869d479fe74'
      const start = this.calendarValue.clone().startOf('month').format('YYYY-MM-DD')
      const end = this.calendarValue.clone().endOf('month').format('YYYY-MM-DD')
      getCheckInCalendar(userId, start, end).then(res => {
        if (res.code === 0) {
          const map = {}
          ;(res.data || []).forEach(item => {
            const d = moment(item.date).format('YYYY-MM-DD')
            map[d] = item
          })
          this.checkInMap = map
        }
      })
    },
    onPanelChange (date) {
      this.calendarValue = date
      this.loadCalendar()
    },
    getCheckIn (date) {
      const key = date.format('YYYY-MM-DD')
      return this.checkInMap[key]
    },
    doCheckIn () {
      if (this.form.studyMinutes <= 0) {
        this.$message.warning('请输入学习时长')
        return
      }
      this.submitting = true
      const userId = this.$store.getters.userId || 'a1b661031adf4a8f969f1869d479fe74'
      checkInToday({
        userId,
        studyMinutes: this.form.studyMinutes,
        note: this.form.note || null
      }).then(res => {
        if (res.code === 0) {
          this.$message.success(res.msg || '打卡成功')
          this.form.note = ''
          this.loadData()
        } else {
          this.$message.error(res.msg || '打卡失败')
        }
      }).finally(() => {
        this.submitting = false
      })
    }
  }
}
</script>

<style lang="less" scoped>
.checkin-page {
  min-height: calc(100vh - 180px);
}
.page-header {
  display: flex; justify-content: space-between; align-items: center;
  margin-bottom: 16px;
  h2 { margin: 0; color: #1B3A5C; }
}
.stats-row {
  .stat-card {
    text-align: center;
    border-radius: 8px;
    .stat-sub { color: #888; font-size: 12px; margin-top: 8px; }
  }
}
.checkin-cell {
  text-align: center;
  font-size: 12px;
}
</style>
