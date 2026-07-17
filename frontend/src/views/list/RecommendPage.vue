<template>
  <a-card :bordered="false" class="recommend-page">
    <div class="page-header">
      <h2>🎯 智能推荐</h2>
      <a-button type="primary" icon="reload" @click="loadData" :loading="loading">刷新推荐</a-button>
    </div>

    <a-row :gutter="16">
      <!-- 推荐题目 -->
      <a-col :span="15">
        <a-card title="为你推荐" :bordered="false" :loading="loading">
          <a-list :data-source="questions" item-layout="vertical">
            <a-list-item slot="renderItem" slot-scope="item">
              <a-list-item-meta>
                <template slot="title">
                  <a-tag color="orange">{{ getCategoryName(item.categoryId) }}</a-tag>
                  {{ item.questionName || '题目' }}
                </template>
                <template slot="description">
                  <div class="question-desc">{{ item.questionDescription }}</div>
                  <a-alert :message="item.reason" type="info" show-icon style="margin-top: 8px" />
                </template>
              </a-list-item-meta>
            </a-list-item>
          </a-list>
        </a-card>
      </a-col>

      <!-- 学习路径 -->
      <a-col :span="9">
        <a-card title="学习路径建议" :bordered="false" :loading="loading">
          <div v-if="path.studyPath && path.studyPath.length > 0" class="study-path">
            <a-steps direction="vertical" size="small" :current="999">
              <a-step
                v-for="(step, index) in path.studyPath"
                :key="index"
                :title="step.categoryName"
                :description="`错题数: ${step.wrongCount} | 掌握度: ${(step.avgMastery || 0).toFixed(1)}/2`"
              >
                <a-icon type="book" slot="icon" />
              </a-step>
            </a-steps>
          </div>
          <a-empty v-else description="暂无学习路径数据，多做题目后会生成个性化推荐" />
        </a-card>
      </a-col>
    </a-row>
  </a-card>
</template>

<script>
import { getRecommendQuestions, getRecommendPath } from '@/api/recommend'

const categoryNames = {
  1: '英语', 2: '高数', 3: '大物', 4: '线代', 5: '程序设计',
  11: '言语理解与表达', 12: '判断推理', 13: '图形推理', 14: '数量关系', 15: '资料分析'
}

export default {
  name: 'RecommendPage',
  data () {
    return {
      loading: false,
      questions: [],
      path: {}
    }
  },
  mounted () {
    this.loadData()
  },
  methods: {
    loadData () {
      this.loading = true
      const userId = this.$store.getters.userId || 'a1b661031adf4a8f969f1869d479fe74'

      getRecommendQuestions(userId, 10).then(res => {
        if (res.code === 0) {
          this.questions = res.data || []
        }
      })

      getRecommendPath(userId).then(res => {
        if (res.code === 0) {
          this.path = res.data || {}
        }
      }).finally(() => {
        this.loading = false
      })
    },
    getCategoryName (id) {
      return categoryNames[id] || '未知'
    }
  }
}
</script>

<style lang="less" scoped>
.recommend-page {
  .page-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 16px;

    h2 { margin: 0; color: #1B3A5C; }
  }

  .question-desc {
    color: #666;
    line-height: 1.6;
    max-height: 60px;
    overflow: hidden;
    text-overflow: ellipsis;
  }

  .study-path {
    .ant-steps {
      .ant-steps-item-title {
        font-size: 14px;
      }
    }
  }
}
</style>
