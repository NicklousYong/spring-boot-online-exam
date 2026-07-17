<template>
  <a-card :bordered="false" class="favorite-page">
    <div class="page-header">
      <h2>⭐ 收藏题目</h2>
      <a-space>
        <a-select v-model="currentFolder" style="width: 160px" placeholder="选择收藏夹" allowClear @change="loadList">
          <a-select-option v-for="f in folders" :key="f" :value="f">{{ f }}</a-select-option>
        </a-select>
        <a-button type="primary" icon="reload" @click="loadData" :loading="loading">刷新</a-button>
      </a-space>
    </div>

    <a-row :gutter="16" class="favorite-layout">
      <a-col :span="8" class="favorite-list">
        <a-card title="收藏列表" :bordered="false" :loading="loading">
          <a-empty v-if="!favorites.length" description="暂无收藏题目" />
          <a-list v-else :data-source="favorites">
            <a-list-item
              slot="renderItem"
              slot-scope="item"
              :class="{ active: selected && selected.favoriteId === item.favoriteId }"
              @click="selectItem(item)"
            >
              <a-list-item-meta
                :title="truncateText(item.questionDescription || item.questionName, 40)"
                :description="item.folderName"
              >
                <a-icon slot="avatar" type="star" :style="{ color: '#faad14', fontSize: '20px' }" />
              </a-list-item-meta>
              <a-tag v-if="item.difficulty" :color="getDifficultyColor(item.difficulty)" style="margin-left: 8px">
                {{ getDifficultyText(item.difficulty) }}
              </a-tag>
            </a-list-item>
          </a-list>
        </a-card>
      </a-col>

      <a-col :span="16" class="favorite-detail">
        <a-card :bordered="false">
          <div v-if="!selected" class="empty-state">
            <a-empty description="请选择一道收藏题目查看详情" />
          </div>
          <div v-else class="detail-wrapper">
            <div class="detail-header">
              <a-space>
                <a-tag color="orange">{{ selected.folderName }}</a-tag>
                <a-tag v-if="selected.difficulty" :color="getDifficultyColor(selected.difficulty)">
                  {{ getDifficultyText(selected.difficulty) }}
                </a-tag>
              </a-space>
              <a-space>
                <a-button size="small" @click="showMoveModal = true">移动到</a-button>
                <a-button size="small" danger @click="removeSelected">取消收藏</a-button>
              </a-space>
            </div>

            <div class="question-content">
              <h3>题干</h3>
              <p>{{ selected.questionName }}</p>
            </div>

            <div class="question-content">
              <h3>题目描述</h3>
              <p>{{ selected.questionDescription || '无描述' }}</p>
            </div>

            <div class="meta-info">
              <span>收藏时间：{{ formatTime(selected.createTime) }}</span>
              <span>题目ID：{{ selected.questionId }}</span>
            </div>
          </div>
        </a-card>
      </a-col>
    </a-row>

    <!-- 移动收藏夹弹窗 -->
    <a-modal v-model="showMoveModal" title="移动到收藏夹" @ok="handleMove">
      <a-form-model>
        <a-form-model-item label="收藏夹名称">
          <a-select v-model="targetFolder" style="width: 100%" placeholder="选择或输入收藏夹">
            <a-select-option v-for="f in folders" :key="f" :value="f">{{ f }}</a-select-option>
          </a-select>
        </a-form-model-item>
      </a-form-model>
    </a-modal>
  </a-card>
</template>

<script>
import { getFavoriteList, getFavoriteFolders, removeFavorite, updateFavoriteFolder } from '@/api/favorite'

export default {
  name: 'FavoritePage',
  data () {
    return {
      loading: false,
      favorites: [],
      folders: ['默认'],
      currentFolder: undefined,
      selected: null,
      showMoveModal: false,
      targetFolder: '默认'
    }
  },
  mounted () {
    this.loadData()
  },
  methods: {
    loadData () {
      this.loading = true
      const userId = this.$store.getters.userId || 'a1b661031adf4a8f969f1869d479fe74'
      getFavoriteFolders(userId).then(res => {
        if (res.code === 0 && res.data && res.data.length) {
          this.folders = res.data
        }
      })
      this.loadList()
    },
    loadList () {
      this.loading = true
      const userId = this.$store.getters.userId || 'a1b661031adf4a8f969f1869d479fe74'
      getFavoriteList(userId, this.currentFolder).then(res => {
        if (res.code === 0) {
          this.favorites = res.data || []
        }
      }).finally(() => {
        this.loading = false
      })
    },
    selectItem (item) {
      this.selected = item
    },
    truncateText (text, len) {
      if (!text) return '无内容'
      return text.length > len ? text.substring(0, len) + '...' : text
    },
    getDifficultyText (d) {
      const map = { 1: '简单', 2: '中等', 3: '困难' }
      return map[d] || '未设置'
    },
    getDifficultyColor (d) {
      const map = { 1: 'green', 2: 'orange', 3: 'red' }
      return map[d] || 'default'
    },
    formatTime (t) {
      if (!t) return '-'
      return typeof t === 'string' ? t.replace('T', ' ').substring(0, 19) : String(t)
    },
    removeSelected () {
      if (!this.selected) return
      const fav = this.selected
      this.$confirm({
        title: '确认取消收藏',
        content: '确定要取消收藏这道题吗？',
        onOk: () => {
          removeFavorite(fav.favoriteId).then(res => {
            if (res.code === 0) {
              this.$message.success('已取消收藏')
              this.selected = null
              this.loadList()
            } else {
              this.$message.error('操作失败')
            }
          })
        }
      })
    },
    handleMove () {
      if (!this.selected || !this.targetFolder) {
        this.$message.warning('请选择收藏夹')
        return
      }
      updateFavoriteFolder(this.selected.favoriteId, this.targetFolder).then(res => {
        if (res.code === 0) {
          this.$message.success('已移动到：' + this.targetFolder)
          this.selected.folderName = this.targetFolder
          this.showMoveModal = false
          this.loadData()
        } else {
          this.$message.error('移动失败')
        }
      })
    }
  }
}
</script>

<style lang="less" scoped>
.favorite-page {
  min-height: calc(100vh - 180px);
}
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  h2 { margin: 0; color: #1B3A5C; }
}
.favorite-layout {
  .favorite-list {
    max-height: calc(100vh - 260px);
    overflow-y: auto;
    .ant-list-item {
      cursor: pointer;
      transition: all 0.3s;
      &:hover { background: #f0f5ff; }
      &.active { background: #e6f7ff; border-left: 3px solid #1890ff; }
    }
  }
}
.empty-state {
  display: flex; align-items: center; justify-content: center;
  height: 100%; min-height: 400px;
}
.detail-wrapper { padding: 8px 16px; }
.detail-header {
  display: flex; justify-content: space-between; align-items: center;
  padding-bottom: 12px; border-bottom: 1px solid #e8e8e8; margin-bottom: 16px;
}
.question-content {
  padding: 12px 0;
  border-bottom: 1px solid #f0f0f0;
  h3 { margin: 0 0 8px; color: #1B3A5C; font-size: 15px; }
  p { margin: 0; line-height: 1.8; color: #333; }
}
.meta-info {
  margin-top: 12px; color: #888; font-size: 12px;
  span { margin-right: 24px; }
}
</style>
