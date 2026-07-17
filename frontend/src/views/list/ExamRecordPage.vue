<template>
  <a-card :bordered="false" class="exam-record-page">
    <div class="page-header">
      <h2>📋 考试记录与成绩分析</h2>
    </div>

    <!-- 考试记录列表 -->
    <a-table
      :columns="columns"
      :dataSource="records"
      :loading="loading"
      rowKey="id"
    >
      <template slot="score" slot-scope="text">
        <a-tag :color="getScoreColor(text)">{{ text.toFixed(1) }}分</a-tag>
      </template>
      <template slot="status" slot-scope="text">
        <a-tag :color="text === 1 ? 'green' : 'orange'">{{ text === 1 ? '已提交' : '进行中' }}</a-tag>
      </template>
      <template slot="totalTime" slot-scope="text">
        {{ Math.floor(text / 60) }}分{{ text % 60 }}秒
      </template>
      <template slot="action" slot-scope="text, record">
        <a @click="viewDetail(record)">查看详情</a>
      </template>
    </a-table>

    <!-- 成绩详情弹窗 -->
    <a-modal
      title="考试详情"
      :visible="detailVisible"
      @cancel="detailVisible = false"
      width="800px"
      :footer="null"
    >
      <div v-if="detail" class="detail-content">
        <a-row :gutter="16" class="score-overview">
          <a-col :span="6">
            <a-statistic title="得分" :value="detail.record.score" :precision="1" suffix="分" />
          </a-col>
          <a-col :span="6">
            <a-statistic title="正确数" :value="detail.record.correctCount" suffix="题" />
          </a-col>
          <a-col :span="6">
            <a-statistic title="错误数" :value="detail.record.wrongCount" suffix="题" />
          </a-col>
          <a-col :span="6">
            <a-statistic title="耗时" :value="Math.floor(detail.record.totalTime / 60)" suffix="分钟" />
          </a-col>
        </a-row>

        <a-divider>答题详情</a-divider>

        <a-list :data-source="detail.answers" item-layout="vertical">
          <a-list-item slot="renderItem" slot-scope="item">
            <a-list-item-meta>
              <template slot="title">
                <a-tag :color="item.isCorrect ? 'green' : 'red'">{{ item.isCorrect ? '正确' : '错误' }}</a-tag>
                题目 {{ item.questionId }}
              </template>
              <template slot="description">
                <p><strong>题目：</strong>{{ item.questionContent }}</p>
                <p><strong>你的答案：</strong><span :style="{ color: item.isCorrect ? '#52c41a' : '#ff4d4f' }">{{ item.userAnswer || '未作答' }}</span></p>
                <p v-if="!item.isCorrect"><strong>正确答案：</strong><span style="color: #52c41a">{{ item.correctAnswer }}</span></p>
                <p><strong>耗时：</strong>{{ item.answerTime }}秒</p>
              </template>
            </a-list-item-meta>
          </a-list-item>
        </a-list>
      </div>
    </a-modal>
  </a-card>
</template>

<script>
import { getExamRecords, getExamDetail } from '@/api/examRecord'

export default {
  name: 'ExamRecordPage',
  data () {
    return {
      records: [],
      loading: false,
      detailVisible: false,
      detail: null,
      columns: [
        { title: '考试ID', dataIndex: 'examId', key: 'examId' },
        { title: '得分', dataIndex: 'score', key: 'score', scopedSlots: { customRender: 'score' } },
        { title: '正确数', dataIndex: 'correctCount', key: 'correctCount' },
        { title: '错误数', dataIndex: 'wrongCount', key: 'wrongCount' },
        { title: '耗时', dataIndex: 'totalTime', key: 'totalTime', scopedSlots: { customRender: 'totalTime' } },
        { title: '状态', dataIndex: 'status', key: 'status', scopedSlots: { customRender: 'status' } },
        { title: '提交时间', dataIndex: 'submitTime', key: 'submitTime' },
        { title: '操作', key: 'action', scopedSlots: { customRender: 'action' } }
      ]
    }
  },
  mounted () {
    this.loadRecords()
  },
  methods: {
    loadRecords () {
      this.loading = true
      const userId = this.$store.getters.userId || 'a1b661031adf4a8f969f1869d479fe74'
      getExamRecords(userId).then(res => {
        if (res.code === 0) {
          this.records = res.data || []
        }
      }).finally(() => {
        this.loading = false
      })
    },
    viewDetail (record) {
      getExamDetail(record.id).then(res => {
        if (res.code === 0) {
          this.detail = res.data
          this.detailVisible = true
        }
      })
    },
    getScoreColor (score) {
      if (score >= 90) return 'green'
      if (score >= 60) return 'blue'
      return 'red'
    }
  }
}
</script>

<style lang="less" scoped>
.exam-record-page {
  .page-header {
    margin-bottom: 16px;
    h2 { margin: 0; color: #1B3A5C; }
  }

  .score-overview {
    text-align: center;
    margin-bottom: 16px;
  }

  .detail-content {
    .ant-list-item-meta-description p {
      margin: 4px 0;
    }
  }
}
</style>
