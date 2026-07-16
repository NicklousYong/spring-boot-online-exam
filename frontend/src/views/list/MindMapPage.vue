<template>
  <a-card :bordered="false" class="mindmap-page">
    <div class="page-header">
      <h2>🧠 思维导图</h2>
      <a-button type="primary" icon="plus" @click="showCreateModal = true">
        导入思维导图
      </a-button>
    </div>

    <a-row :gutter="16" class="mindmap-layout">
      <a-col :span="6" class="mindmap-list">
        <a-card title="思维导图列表" :bordered="false">
          <a-list :data-source="mindMapList" :loading="loading">
            <a-list-item
              slot="renderItem"
              slot-scope="item"
              :class="{ active: selectedMap && selectedMap.id === item.id }"
              @click="selectMindMap(item)"
            >
              <a-list-item-meta :title="item.name" :description="item.description">
                <a-avatar slot="avatar" icon="branches" style="background-color: #1890ff" />
              </a-list-item-meta>
            </a-list-item>
          </a-list>
        </a-card>
      </a-col>

      <a-col :span="18" class="mindmap-viewer">
        <a-card :bordered="false">
          <div v-if="!selectedMap" class="empty-state">
            <a-empty description="请选择一个思维导图或导入新的思维导图" />
          </div>
          <div v-else class="viewer-wrapper">
            <div class="viewer-header">
              <h3>{{ selectedMap.name }}</h3>
              <p>{{ selectedMap.description }}</p>
            </div>
            <MindMapViewer :data="mindMapData" />
          </div>
        </a-card>
      </a-col>
    </a-row>

    <a-modal
      title="导入思维导图"
      :visible="showCreateModal"
      @ok="handleCreate"
      @cancel="showCreateModal = false"
      :confirmLoading="createLoading"
      width="700px"
    >
      <a-form :form="form" layout="vertical">
        <a-form-item label="名称">
          <a-input
            v-decorator="['name', { rules: [{ required: true, message: '请输入思维导图名称' }] }]"
            placeholder="输入思维导图名称"
          />
        </a-form-item>
        <a-form-item label="描述">
          <a-textarea
            v-decorator="['description']"
            placeholder="输入描述（可选）"
            :rows="2"
          />
        </a-form-item>
        <a-form-item label="学科分类">
          <a-select
            v-decorator="['categoryId', { rules: [{ required: true, message: '请选择学科分类' }] }]"
            placeholder="选择学科分类"
          >
            <a-select-option v-for="cat in categories" :key="cat.id" :value="cat.id">
              {{ cat.name }}
            </a-select-option>
          </a-select>
        </a-form-item>
        <a-form-item label="思维导图数据 (JSON)">
          <a-textarea
            v-decorator="['jsonData', { rules: [{ required: true, message: '请输入JSON数据' }] }]"
            placeholder='{"label": "根节点", "children": [{"label": "子节点1"}]}'
            :rows="10"
          />
          <p class="form-tip">
            JSON格式：{"label": "节点名称", "children": [{"label": "子节点"}]}
          </p>
        </a-form-item>
      </a-form>
    </a-modal>
  </a-card>
</template>

<script>
import MindMapViewer from '@/components/MindMapViewer'
import { getMindMaps, createMindMap } from '@/api/mindmap'

export default {
  name: 'MindMapPage',
  components: { MindMapViewer },
  data () {
    return {
      mindMapList: [],
      selectedMap: null,
      mindMapData: null,
      loading: false,
      showCreateModal: false,
      createLoading: false,
      form: this.$form.createForm(this),
      categories: [
        { id: 1, name: '英语' },
        { id: 2, name: '高数' },
        { id: 3, name: '大物' },
        { id: 4, name: '线代' },
        { id: 5, name: '程序设计' },
        { id: 11, name: '言语理解与表达' },
        { id: 12, name: '判断推理' },
        { id: 13, name: '图形推理' },
        { id: 14, name: '数量关系' },
        { id: 15, name: '资料分析' }
      ]
    }
  },
  created () {
    this.loadMindMaps()
  },
  methods: {
    loadMindMaps () {
      this.loading = true
      getMindMaps().then(res => {
        if (res.code === 0) {
          this.mindMapList = res.data || []
        }
      }).finally(() => {
        this.loading = false
      })
    },
    selectMindMap (item) {
      this.selectedMap = item
      try {
        const nodes = JSON.parse(item.nodes || '{}')
        this.mindMapData = nodes
      } catch (e) {
        this.$message.error('思维导图数据格式错误')
        this.mindMapData = null
      }
    },
    handleCreate () {
      this.form.validateFields((err, values) => {
        if (err) return

        this.createLoading = true

        let jsonData
        try {
          jsonData = JSON.parse(values.jsonData)
        } catch (e) {
          this.$message.error('JSON格式错误，请检查输入')
          this.createLoading = false
          return
        }

        const mindMap = {
          name: values.name,
          description: values.description,
          categoryId: values.categoryId,
          nodes: JSON.stringify(jsonData),
          edges: '[]'
        }

        createMindMap(mindMap).then(res => {
          if (res.code === 0) {
            this.$message.success('导入成功')
            this.showCreateModal = false
            this.form.resetFields()
            this.loadMindMaps()
          } else {
            this.$message.error(res.msg || '导入失败')
          }
        }).catch(() => {
          this.$message.error('导入失败')
        }).finally(() => {
          this.createLoading = false
        })
      })
    }
  }
}
</script>

<style lang="less" scoped>
.mindmap-page {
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

.mindmap-layout {
  flex: 1;
  overflow: hidden;

  .mindmap-list {
    height: 100%;
    overflow-y: auto;

    .ant-list-item {
      cursor: pointer;
      transition: all 0.3s;

      &:hover {
        background: #f0f5ff;
      }

      &.active {
        background: #e6f7ff;
        border-left: 3px solid #1890ff;
      }
    }
  }

  .mindmap-viewer {
    height: 100%;

    .ant-card {
      height: 100%;

      .ant-card-body {
        height: 100%;
        padding: 0;
      }
    }
  }
}

.empty-state {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 100%;
  min-height: 400px;
}

.viewer-wrapper {
  height: 100%;
  display: flex;
  flex-direction: column;
}

.viewer-header {
  padding: 16px;
  border-bottom: 1px solid #e8e8e8;

  h3 {
    margin: 0 0 8px;
    color: #1B3A5C;
  }

  p {
    margin: 0;
    color: #999;
  }
}

.form-tip {
  color: #999;
  font-size: 12px;
  margin-top: 4px;
}
</style>
