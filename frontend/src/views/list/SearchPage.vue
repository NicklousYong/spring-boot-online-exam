<template>
  <a-card :bordered="false" class="search-page">
    <div class="page-header">
      <h2>🔍 全局搜索</h2>
    </div>

    <!-- 搜索框 -->
    <div class="search-box">
      <a-input-search
        v-model="keyword"
        placeholder="搜索题目、知识点（支持模糊匹配）"
        enter-button="搜索"
        size="large"
        @search="doSearch"
        allowClear
      />
      <div class="search-options">
        <a-radio-group v-model="searchType" button-style="solid" @change="onTypeChange">
          <a-radio-button value="all">全部</a-radio-button>
          <a-radio-button value="question">题目</a-radio-button>
          <a-radio-button value="knowledge">知识点</a-radio-button>
        </a-radio-group>
        <a-checkbox v-model="exactMatch" @change="doSearch">精确匹配</a-checkbox>
      </div>
    </div>

    <!-- 筛选条件 -->
    <a-card v-if="searchType === 'question' || searchType === 'all'" :bordered="false" class="filter-card">
      <a-space>
        <span>筛选：</span>
        <a-select v-model="filter.categoryId" placeholder="学科" style="width: 160px" allowClear @change="doSearch">
          <a-select-option :value="1">英语</a-select-option>
          <a-select-option :value="2">高数</a-select-option>
          <a-select-option :value="3">大物</a-select-option>
          <a-select-option :value="4">线代</a-select-option>
          <a-select-option :value="5">程序设计</a-select-option>
          <a-select-option :value="11">言语理解与表达</a-select-option>
          <a-select-option :value="12">判断推理</a-select-option>
          <a-select-option :value="13">图形推理</a-select-option>
          <a-select-option :value="14">数量关系</a-select-option>
          <a-select-option :value="15">资料分析</a-select-option>
        </a-select>
        <a-select v-model="filter.typeId" placeholder="题型" style="width: 120px" allowClear @change="doSearch">
          <a-select-option :value="1">单选</a-select-option>
          <a-select-option :value="2">多选</a-select-option>
          <a-select-option :value="3">判断</a-select-option>
        </a-select>
        <a-select v-model="filter.difficulty" placeholder="难度" style="width: 120px" allowClear @change="doSearch">
          <a-select-option :value="1">简单</a-select-option>
          <a-select-option :value="2">中等</a-select-option>
          <a-select-option :value="3">困难</a-select-option>
        </a-select>
      </a-space>
    </a-card>

    <!-- 搜索结果 -->
    <div v-if="searched" class="search-results">
      <div v-if="searchType === 'all' || searchType === 'question'" class="result-section">
        <h3>📚 题目结果 <span class="result-count">({{ questions.length }} 条)</span></h3>
        <a-empty v-if="!questions.length" description="未找到相关题目" />
        <a-list :data-source="questions" item-layout="vertical" :loading="loading">
          <a-list-item slot="renderItem" slot-scope="item">
            <a-list-item-meta>
              <template slot="title">
                <a-tag color="blue">{{ getCategoryName(item.categoryId) }}</a-tag>
                <a-tag v-if="item.difficulty" :color="getDifficultyColor(item.difficulty)">
                  {{ getDifficultyText(item.difficulty) }}
                </a-tag>
                <span v-html="highlight(item.questionName, keyword)"></span>
              </template>
              <template slot="description">
                <div v-html="highlight(item.questionDescription, keyword)"></div>
              </template>
            </a-list-item-meta>
          </a-list-item>
        </a-list>
      </div>

      <div v-if="searchType === 'all' || searchType === 'knowledge'" class="result-section">
        <h3>📖 知识点结果 <span class="result-count">({{ knowledgePoints.length }} 条)</span></h3>
        <a-empty v-if="!knowledgePoints.length" description="未找到相关知识点" />
        <a-list :data-source="knowledgePoints" item-layout="vertical" :loading="loading">
          <a-list-item slot="renderItem" slot-scope="item">
            <a-list-item-meta>
              <template slot="title">
                <a-tag color="green">{{ getCategoryName(item.categoryId) }}</a-tag>
                <a-tag v-if="item.module" color="purple">{{ item.module }}</a-tag>
                <span v-html="highlight(item.title, keyword)"></span>
              </template>
              <template slot="description">
                <div v-html="highlight(item.contentPreview, keyword)"></div>
              </template>
            </a-list-item-meta>
          </a-list-item>
        </a-list>
      </div>
    </div>

    <a-empty v-else description="输入关键词开始搜索" style="margin-top: 60px" />
  </a-card>
</template>

<script>
import { searchQuestions, searchKnowledge, searchAll } from '@/api/search'

const categoryNames = {
  1: '英语', 2: '高数', 3: '大物', 4: '线代', 5: '程序设计',
  11: '言语理解与表达', 12: '判断推理', 13: '图形推理', 14: '数量关系', 15: '资料分析'
}

export default {
  name: 'SearchPage',
  data () {
    return {
      keyword: '',
      searchType: 'all',
      exactMatch: false,
      loading: false,
      searched: false,
      questions: [],
      knowledgePoints: [],
      filter: {
        categoryId: undefined,
        typeId: undefined,
        difficulty: undefined
      }
    }
  },
  methods: {
    doSearch () {
      if (!this.keyword || !this.keyword.trim()) {
        this.$message.warning('请输入搜索关键词')
        return
      }
      this.loading = true
      this.searched = true
      const kw = this.keyword.trim()

      if (this.searchType === 'all') {
        searchAll(kw).then(res => {
          if (res.code === 0 && res.data) {
            this.questions = res.data.questions || []
            this.knowledgePoints = res.data.knowledgePoints || []
          }
        }).finally(() => { this.loading = false })
      } else if (this.searchType === 'question') {
        searchQuestions({
          keyword: kw,
          categoryId: this.filter.categoryId,
          typeId: this.filter.typeId,
          difficulty: this.filter.difficulty,
          exact: this.exactMatch
        }).then(res => {
          if (res.code === 0) this.questions = res.data || []
        }).finally(() => { this.loading = false })
      } else {
        searchKnowledge({
          keyword: kw,
          categoryId: this.filter.categoryId
        }).then(res => {
          if (res.code === 0) this.knowledgePoints = res.data || []
        }).finally(() => { this.loading = false })
      }
    },
    onTypeChange () {
      this.questions = []
      this.knowledgePoints = []
      if (this.searched) this.doSearch()
    },
    getCategoryName (id) {
      return categoryNames[id] || '未知'
    },
    getDifficultyText (d) {
      const map = { 1: '简单', 2: '中等', 3: '困难' }
      return map[d] || '未设置'
    },
    getDifficultyColor (d) {
      const map = { 1: 'green', 2: 'orange', 3: 'red' }
      return map[d] || 'default'
    },
    highlight (text, kw) {
      if (!text || !kw) return text || ''
      const safe = kw.replace(/[.*+?^${}()|[\]\\]/g, '\\$&')
      return String(text).replace(new RegExp(safe, 'gi'), m =>
        `<mark style="background: #fff5b1; padding: 0 2px;">${m}</mark>`)
    }
  }
}
</script>

<style lang="less" scoped>
.search-page {
  min-height: calc(100vh - 180px);
}
.page-header {
  margin-bottom: 16px;
  h2 { margin: 0; color: #1B3A5C; }
}
.search-box {
  margin-bottom: 16px;
  .search-options {
    margin-top: 12px;
    display: flex; justify-content: space-between; align-items: center;
  }
}
.filter-card {
  margin-bottom: 16px;
  background: #fafafa;
  /deep/ .ant-card-body { padding: 12px 16px; }
}
.search-results {
  .result-section {
    margin-bottom: 24px;
    h3 {
      color: #1B3A5C; margin-bottom: 12px;
      .result-count { color: #888; font-size: 14px; font-weight: normal; }
    }
  }
}
</style>
