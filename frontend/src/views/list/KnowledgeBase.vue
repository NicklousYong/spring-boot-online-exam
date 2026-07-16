<template>
  <a-card :bordered="false" class="knowledge-container">
    <div class="knowledge-header">
      <h2>📚 考公知识库</h2>
      <a-form layout="inline" class="category-selector">
        <a-form-item label="选择学科">
          <a-select
            v-model="selectedCategoryId"
            placeholder="选择学科"
            style="width: 200px"
            @change="loadKnowledge"
          >
            <a-select-option v-for="item in kaogongCategories" :key="item.id" :value="item.id">
              {{ item.name }}
            </a-select-option>
          </a-select>
        </a-form-item>
      </a-form>
    </div>

    <div class="knowledge-content">
      <div class="knowledge-sidebar">
        <a-list
          v-for="point in knowledgeList"
          :key="point.id"
          :data-source="[point]"
          class="point-list"
        >
          <a-list-item
            :class="{ active: selectedPointId === point.id }"
            @click="selectPoint(point)"
          >
            <a-list-item-meta>
              <a-list-item-meta-title>{{ point.title }}</a-list-item-meta-title>
            </a-list-item-meta>
          </a-list-item>
        </a-list>
      </div>

      <div class="knowledge-detail">
        <a-empty v-if="!selectedPoint" description="请选择一个知识点查看详情" />
        <div v-else class="point-detail">
          <a-page-header
            :title="selectedPoint.title"
            :sub-title="getCategoryName(selectedPoint.categoryId)"
          />
          <div class="point-content" v-html="formatContent(selectedPoint.content)"></div>
        </div>
      </div>
    </div>
  </a-card>
</template>

<script>
import { getKnowledgeByCategory } from '@/api/knowledge'

export default {
  name: 'KnowledgeBase',
  data () {
    return {
      knowledgeList: [],
      selectedPoint: null,
      selectedPointId: null,
      selectedCategoryId: 15,
      kaogongCategories: [
        { id: 11, name: '言语理解与表达' },
        { id: 12, name: '判断推理' },
        { id: 13, name: '图形推理' },
        { id: 14, name: '数量关系' },
        { id: 15, name: '资料分析' }
      ]
    }
  },
  created () {
    this.loadKnowledge()
  },
  methods: {
    loadKnowledge () {
      if (!this.selectedCategoryId) return
      getKnowledgeByCategory(this.selectedCategoryId).then(res => {
        if (res.code === 0) {
          this.knowledgeList = res.data || []
          if (this.knowledgeList.length > 0) {
            this.selectPoint(this.knowledgeList[0])
          } else {
            this.selectedPoint = null
            this.selectedPointId = null
          }
        }
      })
    },
    selectPoint (point) {
      this.selectedPoint = point
      this.selectedPointId = point.id
    },
    getCategoryName (categoryId) {
      const category = this.kaogongCategories.find(c => c.id === categoryId)
      return category ? category.name : ''
    },
    formatContent (content) {
      if (!content) return ''
      return content
        .replace(/\n/g, '<br/>')
        .replace(/\*\*(.*?)\*\*/g, '<strong>$1</strong>')
        .replace(/【(.*?)】/g, '<span class="tag">$1</span>')
        .replace(/\| /g, '<span class="pipe">|</span> ')
    }
  }
}
</script>

<style lang="less" scoped>
.knowledge-container {
  height: calc(100vh - 200px);
  display: flex;
  flex-direction: column;
}

.knowledge-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  padding-bottom: 16px;
  border-bottom: 1px solid #e8e8e8;

  h2 {
    margin: 0;
    color: #1B3A5C;
  }

  .category-selector {
    margin-bottom: 0;
  }
}

.knowledge-content {
  flex: 1;
  display: flex;
  gap: 16px;
  overflow: hidden;
}

.knowledge-sidebar {
  width: 280px;
  border-right: 1px solid #e8e8e8;
  overflow-y: auto;

  .point-list {
    .ant-list-item {
      cursor: pointer;
      transition: all 0.3s;

      &:hover {
        background: #f0f5ff;
      }

      &.active {
        background: #e6f7ff;
        border-left: 3px solid #1890ff;

        .ant-list-item-meta-title {
          color: #1890ff;
          font-weight: 600;
        }
      }
    }
  }
}

.knowledge-detail {
  flex: 1;
  overflow-y: auto;
  padding: 16px;
  background: #fafafa;
  border-radius: 8px;
}

.point-detail {
  background: white;
  padding: 24px;
  border-radius: 8px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.06);
}

.point-content {
  line-height: 1.8;
  font-size: 15px;
  color: #333;

  :deep(.tag) {
    display: inline-block;
    padding: 2px 8px;
    background: #fffde7;
    border-left: 3px solid #e67e22;
    border-radius: 4px;
    font-size: 13px;
    color: #e67e22;
    margin-right: 4px;
    margin-bottom: 4px;
  }

  :deep(.pipe) {
    color: #999;
    font-weight: bold;
  }

  :deep(strong) {
    color: #c0392b;
    font-weight: 600;
  }

  :deep(br) {
    display: block;
    margin: 8px 0;
  }
}
</style>
