<template>
  <a-card :bordered="false" class="difficulty-page">
    <div class="page-header">
      <h2>📊 难度分级</h2>
      <a-button icon="reload" @click="loadData" :loading="loading">刷新</a-button>
    </div>

    <!-- 难度分布统计 -->
    <a-row :gutter="16" class="dist-row">
      <a-col :span="6">
        <a-card :bordered="false" class="dist-card dist-easy">
          <a-statistic title="简单" :value="dist.easy || 0" suffix="题" :value-style="{ color: '#52c41a' }" />
        </a-card>
      </a-col>
      <a-col :span="6">
        <a-card :bordered="false" class="dist-card dist-medium">
          <a-statistic title="中等" :value="dist.medium || 0" suffix="题" :value-style="{ color: '#faad14' }" />
        </a-card>
      </a-col>
      <a-col :span="6">
        <a-card :bordered="false" class="dist-card dist-hard">
          <a-statistic title="困难" :value="dist.hard || 0" suffix="题" :value-style="{ color: '#ff4d4f' }" />
        </a-card>
      </a-col>
      <a-col :span="6">
        <a-card :bordered="false" class="dist-card dist-unset">
          <a-statistic title="未设置" :value="dist.unset || 0" suffix="题" />
        </a-card>
      </a-col>
    </a-row>

    <!-- 分布条形图 -->
    <a-card title="难度分布" :bordered="false" style="margin-top: 16px" :loading="loading">
      <div class="dist-bar-wrapper">
        <div class="dist-bar-row" v-for="item in distBars" :key="item.key">
          <div class="dist-bar-label">{{ item.name }}</div>
          <div class="dist-bar-track">
            <div class="dist-bar-fill" :style="{ width: item.percent + '%', background: item.color }"></div>
          </div>
          <div class="dist-bar-count">{{ item.count }} ({{ item.percent }}%)</div>
        </div>
      </div>
    </a-card>

    <a-row :gutter="16" style="margin-top: 16px">
      <!-- 按难度筛选题目 -->
      <a-col :span="16">
        <a-card title="题目列表" :bordered="false" :loading="loading">
          <a-space slot="extra">
            <a-select v-model="selectedDifficulty" style="width: 120px" @change="loadQuestions">
              <a-select-option :value="1">简单</a-select-option>
              <a-select-option :value="2">中等</a-select-option>
              <a-select-option :value="3">困难</a-select-option>
            </a-select>
            <a-select v-model="selectedCategory" style="width: 160px" placeholder="学科" allowClear @change="loadQuestions">
              <a-select-option v-for="(name, id) in categoryNames" :key="Number(id)" :value="Number(id)">{{ name }}</a-select-option>
            </a-select>
          </a-space>
          <a-list :data-source="questions" :pagination="{ pageSize: 8 }">
            <a-list-item slot="renderItem" slot-scope="item">
              <a-list-item-meta>
                <template slot="title">
                  <a-tag :color="getDifficultyColor(item.difficulty)">{{ getDifficultyText(item.difficulty) }}</a-tag>
                  <a-tag color="blue">{{ getCategoryName(item.categoryId) }}</a-tag>
                  {{ truncate(item.questionName, 60) }}
                </template>
                <template slot="description">{{ truncate(item.questionDescription, 100) }}</template>
              </a-list-item-meta>
              <template slot="actions">
                <a-select :value="item.difficulty" style="width: 100px" size="small"
                          @change="(v) => updateItemDifficulty(item, v)">
                  <a-select-option :value="1">简单</a-select-option>
                  <a-select-option :value="2">中等</a-select-option>
                  <a-select-option :value="3">困难</a-select-option>
                </a-select>
              </template>
            </a-list-item>
          </a-list>
        </a-card>
      </a-col>

      <!-- 自适应推荐 -->
      <a-col :span="8">
        <a-card title="自适应难度推荐" :bordered="false" :loading="loading">
          <p class="recommend-tip">根据您的正确率推荐合适难度的题目</p>
          <a-form-model :label-col="{ span: 8 }" :wrapper-col="{ span: 14 }">
            <a-form-model-item label="最近正确率">
              <a-input-number v-model="correctRate" :min="0" :max="100" :step="5" style="width: 100%">
                <template slot="addonAfter">%</template>
              </a-input-number>
            </a-form-model-item>
            <a-form-model-item label="推荐数量">
              <a-input-number v-model="recommendLimit" :min="1" :max="50" style="width: 100%" />
            </a-form-model-item>
            <a-form-model-item :wrapper-col="{ span: 14, offset: 8 }">
              <a-button type="primary" block @click="loadRecommend" :loading="recLoading">获取推荐</a-button>
            </a-form-model-item>
          </a-form-model>
          <a-divider />
          <a-alert v-if="recommendLevel" :message="`推荐难度：${recommendLevel}`" type="info" show-icon style="margin-bottom: 12px" />
          <a-list :data-source="recommendQuestions" size="small">
            <a-list-item slot="renderItem" slot-scope="item">
              <a-list-item-meta :title="truncate(item.questionName, 30)"
                                 :description="getDifficultyText(item.difficulty)" />
            </a-list-item>
          </a-list>
        </a-card>
      </a-col>
    </a-row>
  </a-card>
</template>

<script>
import { getDifficultyList, getDifficultyDistribution, updateDifficulty, recommendByLevel } from '@/api/difficulty'

const categoryNames = {
  1: '英语', 2: '高数', 3: '大物', 4: '线代', 5: '程序设计',
  11: '言语理解与表达', 12: '判断推理', 13: '图形推理', 14: '数量关系', 15: '资料分析'
}

export default {
  name: 'DifficultyPage',
  data () {
    return {
      loading: false,
      recLoading: false,
      dist: {},
      questions: [],
      selectedDifficulty: 2,
      selectedCategory: undefined,
      categoryNames,
      correctRate: 60,
      recommendLimit: 10,
      recommendQuestions: [],
      recommendLevel: ''
    }
  },
  computed: {
    distBars () {
      const total = this.dist.total || 0
      const items = [
        { key: 'easy', name: '简单', count: this.dist.easy || 0, color: '#52c41a' },
        { key: 'medium', name: '中等', count: this.dist.medium || 0, color: '#faad14' },
        { key: 'hard', name: '困难', count: this.dist.hard || 0, color: '#ff4d4f' },
        { key: 'unset', name: '未设置', count: this.dist.unset || 0, color: '#d9d9d9' }
      ]
      items.forEach(it => {
        it.percent = total > 0 ? Math.round(it.count / total * 100) : 0
      })
      return items
    }
  },
  mounted () {
    this.loadData()
  },
  methods: {
    loadData () {
      this.loading = true
      this.loadDist()
      this.loadQuestions()
    },
    loadDist () {
      getDifficultyDistribution(this.selectedCategory).then(res => {
        if (res.code === 0) this.dist = res.data || {}
      })
    },
    loadQuestions () {
      this.loading = true
      getDifficultyList(this.selectedDifficulty, this.selectedCategory).then(res => {
        if (res.code === 0) this.questions = res.data || []
      }).finally(() => { this.loading = false })
      this.loadDist()
    },
    updateItemDifficulty (item, difficulty) {
      updateDifficulty(item.questionId, difficulty).then(res => {
        if (res.code === 0) {
          this.$message.success('已更新难度')
          item.difficulty = difficulty
          this.loadDist()
        } else {
          this.$message.error('更新失败')
        }
      })
    },
    loadRecommend () {
      this.recLoading = true
      recommendByLevel(this.correctRate, this.selectedCategory, this.recommendLimit).then(res => {
        if (res.code === 0) {
          this.recommendQuestions = res.data || []
          this.recommendLevel = res.msg || ''
          this.$message.success(`推荐了 ${this.recommendQuestions.length} 道题目`)
        } else {
          this.$message.error('推荐失败')
        }
      }).finally(() => { this.recLoading = false })
    },
    getDifficultyText (d) {
      const map = { 1: '简单', 2: '中等', 3: '困难' }
      return map[d] || '未设置'
    },
    getDifficultyColor (d) {
      const map = { 1: 'green', 2: 'orange', 3: 'red' }
      return map[d] || 'default'
    },
    getCategoryName (id) {
      return categoryNames[id] || '未知'
    },
    truncate (text, len) {
      if (!text) return ''
      return text.length > len ? text.substring(0, len) + '...' : text
    }
  }
}
</script>

<style lang="less" scoped>
.difficulty-page {
  min-height: calc(100vh - 180px);
}
.page-header {
  display: flex; justify-content: space-between; align-items: center;
  margin-bottom: 16px;
  h2 { margin: 0; color: #1B3A5C; }
}
.dist-row {
  .dist-card {
    text-align: center; border-radius: 8px;
  }
}
.dist-bar-wrapper {
  .dist-bar-row {
    display: flex; align-items: center; margin-bottom: 12px;
  }
  .dist-bar-label { width: 60px; color: #1B3A5C; }
  .dist-bar-track {
    flex: 1; height: 20px; background: #f0f0f0; border-radius: 10px;
    margin: 0 12px; overflow: hidden;
  }
  .dist-bar-fill { height: 100%; transition: width 0.5s; border-radius: 10px; }
  .dist-bar-count { width: 100px; text-align: right; color: #666; font-size: 13px; }
}
.recommend-tip { color: #888; font-size: 13px; margin-bottom: 12px; }
</style>
