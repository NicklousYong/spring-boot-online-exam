<template>
  <a-card :bordered="false" class="wrong-question-page">
    <div class="page-header">
      <h2>📝 错题本</h2>
      <a-select v-model="masteryFilter" style="width: 160px">
        <a-select-option :value="-1">全部掌握程度</a-select-option>
        <a-select-option :value="0">未掌握</a-select-option>
        <a-select-option :value="1">部分掌握</a-select-option>
        <a-select-option :value="2">已掌握</a-select-option>
      </a-select>
    </div>

    <a-row :gutter="16" class="wrong-layout">
      <a-col :span="8" class="wrong-list">
        <a-card title="错题列表" :bordered="false">
          <a-list :data-source="wrongList" :loading="loading">
            <a-list-item
              slot="renderItem"
              slot-scope="item"
              :class="{ active: selectedWrong && selectedWrong.wrongId === item.wrongId }"
              @click="selectWrong(item)"
            >
              <a-list-item-meta :title="truncateText(item.questionContent, 50)" :description="getMasteryText(item.masteryLevel)">
                <a-avatar slot="avatar" :icon="getMasteryIcon(item.masteryLevel)" :style="getMasteryColor(item.masteryLevel)" />
              </a-list-item-meta>
              <span class="wrong-count">错{{ item.wrongCount }}次</span>
            </a-list-item>
          </a-list>
        </a-card>
      </a-col>

      <a-col :span="16" class="wrong-detail">
        <a-card :bordered="false">
          <div v-if="!selectedWrong" class="empty-state">
            <a-empty description="请选择一道错题查看详情" />
          </div>
          <div v-else class="detail-wrapper">
            <div class="detail-header">
              <div class="mastery-badge">
                <a-tag :color="getMasteryTagColor(selectedWrong.masteryLevel)">
                  {{ getMasteryText(selectedWrong.masteryLevel) }}
                </a-tag>
                <span style="margin-left: 12px">错误次数：{{ selectedWrong.wrongCount }}</span>
              </div>
              <a-button-group>
                <a-button @click="updateSelectedMastery(0)">标记未掌握</a-button>
                <a-button @click="updateSelectedMastery(1)">标记部分掌握</a-button>
                <a-button type="primary" @click="updateSelectedMastery(2)">标记已掌握</a-button>
                <a-button danger @click="removeSelected">移除</a-button>
              </a-button-group>
            </div>

            <div class="question-content">
              <h3>题目</h3>
              <p>{{ selectedWrong.questionContent }}</p>
            </div>

            <div class="answer-content">
              <h3>答案</h3>
              <p>{{ selectedWrong.answer }}</p>
            </div>

            <div class="note-section">
              <a-input
                v-model="noteText"
                placeholder="添加笔记（记录解题思路、易错点等）"
                :rows="3"
                type="textarea"
                @blur="saveNote"
              />
            </div>
          </div>
        </a-card>
      </a-col>
    </a-row>
  </a-card>
</template>

<script>
import { getWrongList, updateMastery, removeWrong } from '@/api/wrong'

export default {
  name: 'WrongQuestion',
  data () {
    return {
      wrongList: [],
      selectedWrong: null,
      masteryFilter: -1,
      loading: false,
      noteText: ''
    }
  },
  created () {
    this.loadWrongList()
  },
  watch: {
    masteryFilter () {
      this.loadWrongList()
    }
  },
  methods: {
    loadWrongList () {
      this.loading = true
      const userId = this.$store.getters.userId || 'a1b661031adf4a8f969f1869d479fe74'
      getWrongList(userId).then(res => {
        if (res.code === 0) {
          let list = res.data || []
          if (this.masteryFilter >= 0) {
            list = list.filter(item => item.masteryLevel === this.masteryFilter)
          }
          this.wrongList = list
        }
      }).finally(() => {
        this.loading = false
      })
    },
    selectWrong (item) {
      this.selectedWrong = item
      this.noteText = item.note || ''
    },
    getMasteryText (level) {
      const map = { 0: '未掌握', 1: '部分掌握', 2: '已掌握' }
      return map[level] || '未知'
    },
    getMasteryIcon (level) {
      const map = { 0: 'close-circle', 1: 'exclamation-circle', 2: 'check-circle' }
      return map[level] || 'question-circle'
    },
    getMasteryColor (level) {
      const map = {
        0: { backgroundColor: '#ff4d4f' },
        1: { backgroundColor: '#faad14' },
        2: { backgroundColor: '#52c41a' }
      }
      return map[level] || {}
    },
    getMasteryTagColor (level) {
      const map = { 0: 'red', 1: 'orange', 2: 'green' }
      return map[level] || 'default'
    },
    truncateText (text, maxLength) {
      if (!text) return '无题目内容'
      return text.length > maxLength ? text.substring(0, maxLength) + '...' : text
    },
    updateSelectedMastery (level) {
      if (!this.selectedWrong) return
      updateMastery(this.selectedWrong.wrongId, level).then(res => {
        if (res.code === 0) {
          this.$message.success('更新成功')
          this.selectedWrong.masteryLevel = level
          this.loadWrongList()
        } else {
          this.$message.error('更新失败')
        }
      })
    },
    removeSelected () {
      if (!this.selectedWrong) return
      this.$confirm({
        title: '确认移除',
        content: '确定要从错题本中移除这道题吗？',
        onOk: () => {
          const userId = this.$store.getters.userId || 'a1b661031adf4a8f969f1869d479fe74'
          removeWrong(userId, this.selectedWrong.questionId).then(res => {
            if (res.code === 0) {
              this.$message.success('移除成功')
              this.selectedWrong = null
              this.loadWrongList()
            } else {
              this.$message.error('移除失败')
            }
          })
        }
      })
    },
    saveNote () {
      if (!this.selectedWrong) return
      this.selectedWrong.note = this.noteText
    }
  }
}
</script>

<style lang="less" scoped>
.wrong-question-page {
  height: calc(100vh - 180px);
  display: flex;
  flex-direction: column;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;

  h2 {
    margin: 0;
    color: #1B3A5C;
  }
}

.wrong-layout {
  flex: 1;
  overflow: hidden;

  .wrong-list {
    height: 100%;
    overflow-y: auto;

    .ant-list-item {
      cursor: pointer;
      transition: all 0.3s;
      position: relative;

      &:hover {
        background: #f0f5ff;
      }

      &.active {
        background: #e6f7ff;
        border-left: 3px solid #1890ff;
      }

      .wrong-count {
        position: absolute;
        right: 16px;
        color: #ff4d4f;
        font-size: 12px;
      }
    }
  }

  .wrong-detail {
    height: 100%;
  }
}

.empty-state {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 100%;
  min-height: 400px;
}

.detail-wrapper {
  height: 100%;
  display: flex;
  flex-direction: column;
}

.detail-header {
  padding: 16px;
  border-bottom: 1px solid #e8e8e8;
  display: flex;
  justify-content: space-between;
  align-items: center;

  .mastery-badge {
    display: flex;
    align-items: center;
  }
}

.question-content, .answer-content {
  padding: 16px;
  border-bottom: 1px solid #f0f0f0;

  h3 {
    margin: 0 0 12px;
    color: #1B3A5C;
    font-size: 16px;
  }

  p {
    margin: 0;
    line-height: 1.8;
    color: #333;
  }
}

.note-section {
  flex: 1;
  padding: 16px;
}
</style>
