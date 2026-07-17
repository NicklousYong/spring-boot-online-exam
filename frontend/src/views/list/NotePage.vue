<template>
  <a-card :bordered="false" class="note-page">
    <div class="page-header">
      <h2>📝 学习笔记</h2>
      <a-space>
        <a-input-search
          v-model="keyword"
          placeholder="搜索笔记标题/内容"
          style="width: 280px"
          @search="handleSearch"
          allowClear
          @change="onSearchClear"
        />
        <a-select v-model="filterType" style="width: 140px" placeholder="笔记类型" allowClear @change="loadList">
          <a-select-option :value="1">题目笔记</a-select-option>
          <a-select-option :value="2">知识点笔记</a-select-option>
          <a-select-option :value="3">自由笔记</a-select-option>
        </a-select>
        <a-button type="primary" icon="plus" @click="openCreate">新建笔记</a-button>
      </a-space>
    </div>

    <a-list
      :data-source="notes"
      :loading="loading"
      item-layout="vertical"
      class="note-list"
    >
      <a-list-item slot="renderItem" slot-scope="item">
        <a-list-item-meta>
          <template slot="title">
            <a-tag :color="getTypeColor(item.type)">{{ getTypeText(item.type) }}</a-tag>
            <span class="note-title">{{ item.title }}</span>
          </template>
          <template slot="description">
            <span>更新时间：{{ formatTime(item.updateTime) }}</span>
            <span v-if="item.targetId" style="margin-left: 16px">关联ID：{{ item.targetId }}</span>
          </template>
          <a-icon slot="avatar" type="file-text" :style="{ fontSize: '24px', color: '#1890ff' }" />
        </a-list-item-meta>
        <div class="note-content">{{ item.content || '(无内容)' }}</div>
        <template slot="actions">
          <a @click="openEdit(item)">编辑</a>
          <a style="color: #ff4d4f" @click="removeNote(item)">删除</a>
        </template>
      </a-list-item>
    </a-list>

    <a-empty v-if="!loading && !notes.length" description="暂无笔记，点击右上角新建" />

    <!-- 编辑/新建弹窗 -->
    <a-modal
      v-model="showModal"
      :title="editingId ? '编辑笔记' : '新建笔记'"
      width="700px"
      @ok="handleSave"
      :confirmLoading="saving"
    >
      <a-form-model :label-col="{ span: 4 }" :wrapper-col="{ span: 18 }">
        <a-form-model-item label="笔记类型">
          <a-radio-group v-model="form.type">
            <a-radio :value="1">题目笔记</a-radio>
            <a-radio :value="2">知识点笔记</a-radio>
            <a-radio :value="3">自由笔记</a-radio>
          </a-radio-group>
        </a-form-model-item>
        <a-form-model-item v-if="form.type !== 3" label="关联ID">
          <a-input v-model="form.targetId" placeholder="题目ID 或 知识点ID" />
        </a-form-model-item>
        <a-form-model-item label="标题">
          <a-input v-model="form.title" placeholder="请输入笔记标题" />
        </a-form-model-item>
        <a-form-model-item label="内容">
          <a-textarea
            v-model="form.content"
            :rows="8"
            placeholder="支持纯文本记录。可使用 Markdown 风格书写：## 标题、- 列表、**加粗** 等"
          />
        </a-form-model-item>
      </a-form-model>
    </a-modal>
  </a-card>
</template>

<script>
import { getNoteList, createNote, updateNote, deleteNote, searchNotes } from '@/api/note'

export default {
  name: 'NotePage',
  data () {
    return {
      loading: false,
      saving: false,
      notes: [],
      keyword: '',
      filterType: undefined,
      showModal: false,
      editingId: null,
      form: {
        type: 3,
        targetId: '',
        title: '',
        content: ''
      }
    }
  },
  mounted () {
    this.loadList()
  },
  methods: {
    loadList () {
      this.loading = true
      const userId = this.$store.getters.userId || 'a1b661031adf4a8f969f1869d479fe74'
      getNoteList(userId, this.filterType).then(res => {
        if (res.code === 0) {
          this.notes = res.data || []
        }
      }).finally(() => {
        this.loading = false
      })
    },
    handleSearch () {
      if (!this.keyword || !this.keyword.trim()) {
        this.loadList()
        return
      }
      this.loading = true
      const userId = this.$store.getters.userId || 'a1b661031adf4a8f969f1869d479fe74'
      searchNotes(userId, this.keyword.trim()).then(res => {
        if (res.code === 0) {
          this.notes = res.data || []
        }
      }).finally(() => {
        this.loading = false
      })
    },
    onSearchClear (e) {
      if (!e.target.value) this.loadList()
    },
    openCreate () {
      this.editingId = null
      this.form = { type: 3, targetId: '', title: '', content: '' }
      this.showModal = true
    },
    openEdit (item) {
      this.editingId = item.id
      this.form = {
        type: item.type,
        targetId: item.targetId || '',
        title: item.title,
        content: item.content
      }
      this.showModal = true
    },
    handleSave () {
      if (!this.form.title || !this.form.title.trim()) {
        this.$message.warning('请输入标题')
        return
      }
      this.saving = true
      const userId = this.$store.getters.userId || 'a1b661031adf4a8f969f1869d479fe74'
      const payload = {
        userId,
        type: this.form.type,
        targetId: this.form.targetId || null,
        title: this.form.title,
        content: this.form.content
      }
      const action = this.editingId
        ? updateNote(this.editingId, { title: payload.title, content: payload.content })
        : createNote(payload)
      action.then(res => {
        if (res.code === 0) {
          this.$message.success(this.editingId ? '更新成功' : '创建成功')
          this.showModal = false
          this.loadList()
        } else {
          this.$message.error(res.msg || '保存失败')
        }
      }).finally(() => {
        this.saving = false
      })
    },
    removeNote (item) {
      this.$confirm({
        title: '确认删除',
        content: `确定要删除笔记 "${item.title}" 吗？`,
        onOk: () => {
          deleteNote(item.id).then(res => {
            if (res.code === 0) {
              this.$message.success('已删除')
              this.loadList()
            } else {
              this.$message.error('删除失败')
            }
          })
        }
      })
    },
    getTypeText (t) {
      const map = { 1: '题目笔记', 2: '知识点笔记', 3: '自由笔记' }
      return map[t] || '未知'
    },
    getTypeColor (t) {
      const map = { 1: 'blue', 2: 'green', 3: 'purple' }
      return map[t] || 'default'
    },
    formatTime (t) {
      if (!t) return '-'
      return typeof t === 'string' ? t.replace('T', ' ').substring(0, 19) : String(t)
    }
  }
}
</script>

<style lang="less" scoped>
.note-page {
  min-height: calc(100vh - 180px);
}
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  h2 { margin: 0; color: #1B3A5C; }
}
.note-list {
  .note-title {
    font-weight: 600;
    margin-left: 8px;
    color: #1B3A5C;
  }
  .note-content {
    padding: 12px 0;
    color: #333;
    line-height: 1.8;
    white-space: pre-wrap;
    background: #fafafa;
    padding: 12px;
    border-radius: 4px;
    margin-top: 8px;
  }
}
</style>
