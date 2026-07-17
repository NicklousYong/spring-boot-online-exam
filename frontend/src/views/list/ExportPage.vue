<template>
  <div class="export-page">
    <div class="page-header">
      <h2>导出功能</h2>
    </div>

    <a-row :gutter="24">
      <a-col :span="8">
        <a-card title="导出题目" :bordered="false">
          <a-select v-model="categoryId" placeholder="选择学科" allowClear style="width: 100%; margin-bottom: 12px">
            <a-select-option :value="1">英语</a-select-option>
            <a-select-option :value="2">高数</a-select-option>
            <a-select-option :value="3">大物</a-select-option>
            <a-select-option :value="4">线代</a-select-option>
            <a-select-option :value="5">程序设计</a-select-option>
          </a-select>
          <a-space>
            <a-button @click="exportQJson">导出 JSON</a-button>
            <a-button @click="exportQCsv">导出 CSV</a-button>
          </a-space>
        </a-card>
      </a-col>

      <a-col :span="8">
        <a-card title="导出错题本" :bordered="false">
          <a-space>
            <a-button @click="exportWJson">导出 JSON</a-button>
            <a-button @click="exportWCsv">导出 CSV</a-button>
          </a-space>
        </a-card>
      </a-col>

      <a-col :span="8">
        <a-card title="导出学习记录" :bordered="false">
          <a-space>
            <a-button @click="exportLJson">导出 JSON</a-button>
            <a-button @click="exportLCsv">导出 CSV</a-button>
          </a-space>
        </a-card>
      </a-col>
    </a-row>

    <a-card title="导出考试报告" :bordered="false" style="margin-top: 16px">
      <a-descriptions :column="2">
        <a-descriptions-item label="报告内容">错题数量、学习时长、答题统计、知识点掌握度</a-descriptions-item>
        <a-descriptions-item label="导出格式">JSON</a-descriptions-item>
      </a-descriptions>
      <a-button type="primary" style="margin-top: 12px" @click="exportReport">生成报告</a-button>
    </a-card>
  </div>
</template>

<script>
import { exportQuestionsJson, exportQuestionsCsv, exportWrongJson, exportWrongCsv, exportLearningJson, exportLearningCsv, exportExamReport, downloadFile } from '@/api/export'

export default {
  name: 'ExportPage',
  data () {
    return {
      categoryId: undefined
    }
  },
  methods: {
    exportQJson () {
      exportQuestionsJson(this.categoryId).then(res => {
        downloadFile(res.data, `questions_${this.categoryId || 'all'}.json`)
      })
    },
    exportQCsv () {
      exportQuestionsCsv(this.categoryId).then(res => {
        downloadFile(res.data, `questions_${this.categoryId || 'all'}.csv`)
      })
    },
    exportWJson () {
      const userId = this.$store.getters.userId || 'a1b661031adf4a8f969f1869d479fe74'
      exportWrongJson(userId).then(res => {
        downloadFile(res.data, 'wrong_questions.json')
      })
    },
    exportWCsv () {
      const userId = this.$store.getters.userId || 'a1b661031adf4a8f969f1869d479fe74'
      exportWrongCsv(userId).then(res => {
        downloadFile(res.data, 'wrong_questions.csv')
      })
    },
    exportLJson () {
      const userId = this.$store.getters.userId || 'a1b661031adf4a8f969f1869d479fe74'
      exportLearningJson(userId).then(res => {
        downloadFile(res.data, 'learning_records.json')
      })
    },
    exportLCsv () {
      const userId = this.$store.getters.userId || 'a1b661031adf4a8f969f1869d479fe74'
      exportLearningCsv(userId).then(res => {
        downloadFile(res.data, 'learning_records.csv')
      })
    },
    exportReport () {
      const userId = this.$store.getters.userId || 'a1b661031adf4a8f969f1869d479fe74'
      exportExamReport(userId).then(res => {
        downloadFile(res.data, 'exam_report.json')
      })
    }
  }
}
</script>

<style lang="less" scoped>
.export-page {
  min-height: calc(100vh - 180px);
  padding: 4px;
}
</style>
