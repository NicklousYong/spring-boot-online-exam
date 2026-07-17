<template>
  <div class="ai-enhance-page">
    <div class="page-header">
      <h2>AI 增强功能</h2>
      <a-alert message="AI功能依赖本地Ollama模型，请确保模型已启动" type="warning" show-icon />
    </div>

    <a-row :gutter="16">
      <a-col :span="12">
        <a-card title="AI错题分析" :bordered="false">
          <a-form-model :label-col="{ span: 6 }" :wrapper-col="{ span: 16 }">
            <a-form-model-item label="题目ID">
              <a-input v-model="analyzeForm.questionId" placeholder="输入题目ID" />
            </a-form-model-item>
            <a-form-model-item :wrapper-col="{ span: 16, offset: 6 }">
              <a-button type="primary" :loading="analyzing" @click="doAnalyze">分析错题</a-button>
            </a-form-model-item>
          </a-form-model>
          <a-divider />
          <div v-if="analyzeResult" class="result-content">
            <h4>分析结果</h4>
            <div v-html="formatMarkdown(analyzeResult.analysis)"></div>
          </div>
        </a-card>
      </a-col>

      <a-col :span="12">
        <a-card title="AI知识点总结" :bordered="false">
          <a-form-model :label-col="{ span: 6 }" :wrapper-col="{ span: 16 }">
            <a-form-model-item label="知识点ID">
              <a-input v-model="summarizeForm.knowledgeId" placeholder="输入知识点ID" />
            </a-form-model-item>
            <a-form-model-item :wrapper-col="{ span: 16, offset: 6 }">
              <a-button type="primary" :loading="summarizing" @click="doSummarize">总结知识点</a-button>
            </a-form-model-item>
          </a-form-model>
          <a-divider />
          <div v-if="summarizeResult" class="result-content">
            <h4>总结结果</h4>
            <div v-html="formatMarkdown(summarizeResult.summary)"></div>
          </div>
        </a-card>
      </a-col>
    </a-row>

    <a-row :gutter="16" style="margin-top: 16px">
      <a-col :span="12">
        <a-card title="AI试卷生成" :bordered="false">
          <a-form-model :label-col="{ span: 6 }" :wrapper-col="{ span: 16 }">
            <a-form-model-item label="试卷名称">
              <a-input v-model="generateForm.title" placeholder="模拟测试" />
            </a-form-model-item>
            <a-form-model-item label="题目数量">
              <a-input-number v-model="generateForm.questionCount" :min="5" :max="50" />
            </a-form-model-item>
            <a-form-model-item :wrapper-col="{ span: 16, offset: 6 }">
              <a-button type="primary" :loading="generating" @click="doGenerate">生成试卷</a-button>
            </a-form-model-item>
          </a-form-model>
          <a-divider />
          <div v-if="generateResult" class="result-content">
            <h4>生成结果</h4>
            <pre>{{ generateResult.generatedContent }}</pre>
          </div>
        </a-card>
      </a-col>

      <a-col :span="12">
        <a-card title="AI学习建议" :bordered="false">
          <a-button type="primary" :loading="advising" @click="doAdvice">获取学习建议</a-button>
          <a-divider />
          <div v-if="adviceResult" class="result-content">
            <h4>学习建议</h4>
            <div v-html="formatMarkdown(adviceResult.advice)"></div>
          </div>
        </a-card>
      </a-col>
    </a-row>
  </div>
</template>

<script>
import { analyzeWrong, summarizeKnowledge, generateExam, getLearningAdvice } from '@/api/ai'

export default {
  name: 'AIEnhancePage',
  data () {
    return {
      analyzing: false,
      summarizing: false,
      generating: false,
      advising: false,
      analyzeForm: { questionId: '' },
      summarizeForm: { knowledgeId: '' },
      generateForm: { title: '', questionCount: 10 },
      analyzeResult: null,
      summarizeResult: null,
      generateResult: null,
      adviceResult: null
    }
  },
  methods: {
    doAnalyze () {
      if (!this.analyzeForm.questionId) {
        this.$message.warning('请输入题目ID')
        return
      }
      this.analyzing = true
      const userId = this.$store.getters.userId || 'a1b661031adf4a8f969f1869d479fe74'
      analyzeWrong({ userId, questionId: this.analyzeForm.questionId }).then(res => {
        if (res.code === 0) {
          this.analyzeResult = res.data
        } else {
          this.$message.error(res.msg)
        }
      }).finally(() => { this.analyzing = false })
    },
    doSummarize () {
      if (!this.summarizeForm.knowledgeId) {
        this.$message.warning('请输入知识点ID')
        return
      }
      this.summarizing = true
      summarizeKnowledge({ knowledgeId: parseInt(this.summarizeForm.knowledgeId) }).then(res => {
        if (res.code === 0) {
          this.summarizeResult = res.data
        } else {
          this.$message.error(res.msg)
        }
      }).finally(() => { this.summarizing = false })
    },
    doGenerate () {
      this.generating = true
      generateExam({
        title: this.generateForm.title,
        questionCount: this.generateForm.questionCount
      }).then(res => {
        if (res.code === 0) {
          this.generateResult = res.data
        } else {
          this.$message.error(res.msg)
        }
      }).finally(() => { this.generating = false })
    },
    doAdvice () {
      this.advising = true
      const userId = this.$store.getters.userId || 'a1b661031adf4a8f969f1869d479fe74'
      getLearningAdvice(userId).then(res => {
        if (res.code === 0) {
          this.adviceResult = res.data
        } else {
          this.$message.error(res.msg)
        }
      }).finally(() => { this.advising = false })
    },
    formatMarkdown (text) {
      if (!text) return ''
      return text
        .replace(/## (.+)/g, '<h5>$1</h5>')
        .replace(/### (.+)/g, '<h6>$1</h6>')
        .replace(/\*\*(.+)\*\*/g, '<strong>$1</strong>')
        .replace(/\n/g, '<br>')
        .replace(/- (.+)/g, '<li>$1</li>')
        .replace(/(<li>.+<\/li>)/g, '<ul>$1</ul>')
    }
  }
}
</script>

<style lang="less" scoped>
.ai-enhance-page {
  min-height: calc(100vh - 180px);
  padding: 4px;
}
.result-content {
  max-height: 400px;
  overflow-y: auto;
  h4 {
    margin: 0 0 8px;
    font-weight: 600;
  }
  pre {
    background: rgba(99, 102, 241, 0.04);
    padding: 12px;
    border-radius: 12px;
    font-size: 13px;
    line-height: 1.6;
    overflow-x: auto;
  }
}
</style>
