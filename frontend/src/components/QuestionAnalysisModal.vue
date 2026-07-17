<template>
  <a-modal
    title="题目解析"
    :visible="visible"
    @cancel="$emit('close')"
    width="700px"
    :footer="null"
  >
    <a-spin :spinning="loading">
      <div v-if="analysis" class="analysis-content">
        <div class="section">
          <h3><a-icon type="file-text" /> 题目内容</h3>
          <p>{{ analysis.questionDescription || analysis.questionName }}</p>
        </div>

        <a-divider />

        <div class="section" v-if="analysis.analysis">
          <h3><a-icon type="bulb" /> 解析</h3>
          <p>{{ analysis.analysis }}</p>
        </div>

        <div class="section" v-if="analysis.solutionIdea">
          <h3><a-icon type="rocket" /> 解题思路</h3>
          <p>{{ analysis.solutionIdea }}</p>
        </div>

        <div class="section" v-if="analysis.keyPoints">
          <h3><a-icon type="tags" /> 考点</h3>
          <a-tag v-for="(point, index) in parseKeyPoints(analysis.keyPoints)" :key="index" color="blue">
            {{ point }}
          </a-tag>
        </div>

        <div class="section" v-if="analysis.easyMistakes">
          <h3><a-icon type="warning" /> 易错点</h3>
          <a-alert :message="analysis.easyMistakes" type="warning" show-icon />
        </div>

        <div v-if="!analysis.analysis && !analysis.solutionIdea && !analysis.keyPoints && !analysis.easyMistakes" class="empty-analysis">
          <a-empty description="暂无解析内容" />
        </div>
      </div>
    </a-spin>
  </a-modal>
</template>

<script>
import { getQuestionAnalysis } from '@/api/questionAnalysis'

export default {
  name: 'QuestionAnalysisModal',
  props: {
    visible: { type: Boolean, default: false },
    questionId: { type: String, default: '' }
  },
  data () {
    return {
      loading: false,
      analysis: null
    }
  },
  watch: {
    questionId (val) {
      if (val && this.visible) {
        this.loadAnalysis(val)
      }
    },
    visible (val) {
      if (val && this.questionId) {
        this.loadAnalysis(this.questionId)
      }
    }
  },
  methods: {
    loadAnalysis (questionId) {
      this.loading = true
      getQuestionAnalysis(questionId).then(res => {
        if (res.code === 0) {
          this.analysis = res.data
        }
      }).finally(() => {
        this.loading = false
      })
    },
    parseKeyPoints (text) {
      if (!text) return []
      return text.split(/[,，;；\n]/).map(s => s.trim()).filter(s => s.length > 0)
    }
  }
}
</script>

<style lang="less" scoped>
.analysis-content {
  .section {
    margin-bottom: 16px;

    h3 {
      margin: 0 0 8px;
      color: #1B3A5C;
      font-size: 15px;

      .anticon { margin-right: 6px; }
    }

    p {
      margin: 0;
      line-height: 1.8;
      color: #333;
    }
  }

  .empty-analysis {
    padding: 40px 0;
  }
}
</style>
