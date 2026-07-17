<template>
  <div class="answer-card">
    <div class="card-header">
      <span class="card-title">答题卡</span>
      <a-tooltip title="已答 / 总数">
        <a-tag color="blue">{{ answeredCount }} / {{ questions.length }}</a-tag>
      </a-tooltip>
    </div>

    <!-- 进度条 -->
    <div class="progress-wrapper">
      <a-progress :percent="progressPercent" size="small" :format="() => `${answeredCount}/${questions.length}`" />
    </div>

    <!-- 题号网格 -->
    <div class="question-grid">
      <div
        v-for="(q, idx) in questions"
        :key="q.questionId || idx"
        class="grid-cell"
        :class="getCellClass(idx)"
        @click="onCellClick(idx)"
      >
        <span class="cell-num">{{ idx + 1 }}</span>
        <a-icon v-if="markedSet.has(idx)" type="flag" class="cell-flag" />
      </div>
    </div>

    <!-- 图例 -->
    <div class="legend">
      <div class="legend-item">
        <span class="legend-dot dot-current"></span>当前题
      </div>
      <div class="legend-item">
        <span class="legend-dot dot-answered"></span>已答
      </div>
      <div class="legend-item">
        <span class="legend-dot dot-unanswered"></span>未答
      </div>
      <div class="legend-item">
        <span class="legend-dot dot-marked"></span>已标记
      </div>
    </div>

    <!-- 操作按钮 -->
    <div class="card-actions">
      <a-button size="small" @click="markCurrent" :type="markedSet.has(currentIndex) ? 'danger' : 'default'">
        <a-icon type="flag" />
        {{ markedSet.has(currentIndex) ? '取消标记' : '标记此题' }}
      </a-button>
      <a-button size="small" type="primary" ghost @click="$emit('submit')">
        <a-icon type="check" />提交
      </a-button>
    </div>
  </div>
</template>

<script>
/**
 * 答题卡组件
 * 使用方式：<AnswerCard :questions="questions" :answers="answers" :current-index="currentIndex" :marked="marked"
 *                      @jump="onJump" @mark="onMark" @submit="onSubmit" />
 * - questions: 题目数组
 * - answers: 已答题目下标集合（Set 或 Array）
 * - currentIndex: 当前题号下标
 * - marked: 已标记题目下标集合（Set 或 Array）
 * 事件：
 * - jump(idx): 点击题号跳转
 * - mark(idx): 标记/取消标记
 * - submit(): 提交考试
 */
export default {
  name: 'AnswerCard',
  props: {
    questions: {
      type: Array,
      default: () => []
    },
    answers: {
      type: [Set, Array],
      default: () => new Set()
    },
    currentIndex: {
      type: Number,
      default: 0
    },
    marked: {
      type: [Set, Array],
      default: () => new Set()
    }
  },
  computed: {
    answeredSet () {
      return this.answers instanceof Set ? this.answers : new Set(this.answers)
    },
    markedSet () {
      return this.marked instanceof Set ? this.marked : new Set(this.marked)
    },
    answeredCount () {
      return this.answeredSet.size
    },
    progressPercent () {
      return this.questions.length > 0
        ? Math.round(this.answeredCount / this.questions.length * 100)
        : 0
    }
  },
  methods: {
    getCellClass (idx) {
      const classes = []
      if (idx === this.currentIndex) classes.push('current')
      if (this.answeredSet.has(idx)) classes.push('answered')
      else classes.push('unanswered')
      if (this.markedSet.has(idx)) classes.push('marked')
      return classes
    },
    onCellClick (idx) {
      this.$emit('jump', idx)
    },
    markCurrent () {
      this.$emit('mark', this.currentIndex)
    }
  }
}
</script>

<style lang="less" scoped>
.answer-card {
  padding: 16px;
  background: #fff;
  border-radius: 8px;
  border: 1px solid #e8e8e8;
}
.card-header {
  display: flex; justify-content: space-between; align-items: center;
  margin-bottom: 12px;
  .card-title { font-weight: 600; color: #1B3A5C; font-size: 15px; }
}
.progress-wrapper { margin-bottom: 16px; }
.question-grid {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 8px;
  margin-bottom: 16px;
  .grid-cell {
    position: relative;
    aspect-ratio: 1;
    display: flex; align-items: center; justify-content: center;
    border: 1px solid #d9d9d9; border-radius: 4px;
    cursor: pointer; transition: all 0.2s;
    font-size: 14px; color: #333;
    &:hover { transform: scale(1.08); border-color: #1890ff; }
    &.current { border-color: #1890ff; border-width: 2px; box-shadow: 0 0 4px rgba(24,144,255,0.3); }
    &.answered { background: #52c41a; color: #fff; border-color: #52c41a; }
    &.unanswered { background: #fafafa; color: #999; }
    &.marked {
      background: #faad14; color: #fff; border-color: #faad14;
      &.answered { background: #fa8c16; border-color: #fa8c16; }
    }
    .cell-flag { position: absolute; top: 2px; right: 2px; font-size: 10px; }
  }
}
.legend {
  display: flex; flex-wrap: wrap; gap: 12px;
  margin-bottom: 16px; padding: 8px; background: #fafafa; border-radius: 4px;
  .legend-item { font-size: 12px; color: #666; display: flex; align-items: center; }
  .legend-dot { display: inline-block; width: 12px; height: 12px; border-radius: 2px; margin-right: 4px; border: 1px solid #d9d9d9; }
  .dot-current { background: #fff; border-color: #1890ff; border-width: 2px; }
  .dot-answered { background: #52c41a; border-color: #52c41a; }
  .dot-unanswered { background: #fafafa; }
  .dot-marked { background: #faad14; border-color: #faad14; }
}
.card-actions {
  display: flex; gap: 8px;
  button { flex: 1; }
}
</style>
