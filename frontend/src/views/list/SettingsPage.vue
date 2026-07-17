<template>
  <div class="settings-page">
    <div class="page-header">
      <h2>系统设置</h2>
    </div>
    <a-card title="主题设置" :bordered="false">
      <a-row :gutter="24">
        <a-col :span="12">
          <div class="theme-preview" :class="theme">
            <div class="preview-header"></div>
            <div class="preview-sidebar"></div>
            <div class="preview-content">
              <div class="preview-card"></div>
              <div class="preview-card"></div>
            </div>
          </div>
        </a-col>
        <a-col :span="12">
          <a-descriptions :column="1">
            <a-descriptions-item label="当前主题">
              <span>{{ theme === 'dark' ? '深色模式' : '浅色模式' }}</span>
            </a-descriptions-item>
          </a-descriptions>
          <a-space style="margin-top: 16px">
            <a-button type="primary" @click="toggleTheme">
              {{ theme === 'dark' ? '切换到浅色模式' : '切换到深色模式' }}
            </a-button>
          </a-space>
          <a-alert message="切换主题后需要刷新页面生效" type="info" style="margin-top: 16px" />
        </a-col>
      </a-row>
    </a-card>
    <a-card title="快捷键操作" :bordered="false" style="margin-top: 16px">
      <a-table :data-source="shortcuts" :pagination="false">
        <a-table-column title="快捷键" data-index="key" />
        <a-table-column title="功能" data-index="desc" />
      </a-table>
      <a-alert message="快捷键仅在考试页面生效" type="info" style="margin-top: 16px" />
    </a-card>
  </div>
</template>

<script>
export default {
  name: 'SettingsPage',
  data () {
    return {
      theme: 'light',
      shortcuts: [
        { key: 'Ctrl + N', desc: '下一题' },
        { key: 'Ctrl + P', desc: '上一题' },
        { key: 'Ctrl + M', desc: '标记题目' },
        { key: 'Ctrl + Enter', desc: '提交考试' }
      ]
    }
  },
  mounted () {
    this.theme = localStorage.getItem('exam-theme') || 'light'
    this.applyTheme()
  },
  methods: {
    toggleTheme () {
      this.theme = this.theme === 'dark' ? 'light' : 'dark'
      localStorage.setItem('exam-theme', this.theme)
      this.applyTheme()
      this.$message.success('主题已切换，请刷新页面')
    },
    applyTheme () {
      if (this.theme === 'dark') {
        document.documentElement.classList.add('dark-theme')
      } else {
        document.documentElement.classList.remove('dark-theme')
      }
    }
  }
}
</script>

<style lang="less" scoped>
.settings-page { min-height: calc(100vh - 180px); padding: 4px; }
.page-header {
  margin-bottom: 16px;
  h2 { margin: 0; }
}
.theme-preview {
  height: 200px; border-radius: 16px; overflow: hidden; position: relative;
  border: 1px solid #e2e8f0; background: #f0f2f5;
  &.dark { background: #0f0f1a; border-color: #334155;
    .preview-header { background: #1e1e2e; } .preview-sidebar { background: #1e1e2e; }
    .preview-card { background: #1e1e2e; }
  }
}
.preview-header { height: 32px; background: #fff; box-shadow: 0 1px 4px rgba(0,0,0,0.06); }
.preview-sidebar { position: absolute; left: 0; top: 32px; bottom: 0; width: 60px; background: #fff; }
.preview-content { position: absolute; left: 60px; top: 32px; right: 0; bottom: 0; padding: 12px; display: flex; gap: 8px; }
.preview-card { flex: 1; background: #fff; border-radius: 8px; box-shadow: 0 2px 8px rgba(0,0,0,0.04); }
</style>
