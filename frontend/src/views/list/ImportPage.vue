<template>
  <div class="import-page">
    <div class="page-header">
      <h2>批量导入</h2>
    </div>

    <a-row :gutter="24">
      <a-col :span="12">
        <a-card title="导入题目" :bordered="false">
          <a-alert message="支持 JSON 和 CSV 两种格式" type="info" show-icon />
          <div style="margin-top: 16px">
            <a-upload
              :before-upload="handleJsonUpload"
              :show-upload-list="false"
              accept=".json"
            >
              <a-button type="primary">
                <a-icon type="upload" />上传 JSON 文件
              </a-button>
            </a-upload>
            <a-upload
              :before-upload="handleCsvUpload"
              :show-upload-list="false"
              accept=".csv"
            >
              <a-button style="margin-left: 8px">
                <a-icon type="upload" />上传 CSV 文件
              </a-button>
            </a-upload>
          </div>
          <a-divider />
          <a-button @click="showTemplate = true">查看导入模板</a-button>
        </a-card>
      </a-col>
      <a-col :span="12">
        <a-card title="导入结果" :bordered="false">
          <div v-if="importResult" class="result-stats">
            <a-statistic title="总数" :value="importResult.total" />
            <a-statistic title="成功" :value="importResult.success" :value-style="{ color: '#22c55e' }" />
            <a-statistic title="失败" :value="importResult.failed" :value-style="{ color: '#ef4444' }" />
          </div>
          <a-empty v-else description="暂无导入记录" />
        </a-card>
      </a-col>
    </a-row>

    <!-- 模板弹窗 -->
    <a-modal v-model="showTemplate" title="导入模板" width="700px">
      <a-tabs v-model="activeTab">
        <a-tab-pane key="csv" tab="CSV格式">
          <pre>{{ template.csv }}</pre>
          <a-button size="small" @click="copyText(template.csv)">复制示例</a-button>
        </a-tab-pane>
        <a-tab-pane key="json" tab="JSON格式">
          <pre>{{ template.json }}</pre>
          <a-button size="small" @click="copyText(template.json)">复制示例</a-button>
        </a-tab-pane>
        <a-tab-pane key="info" tab="字段说明">
          <a-descriptions :column="1">
            <a-descriptions-item label="题型ID">1-单选 2-多选 3-判断</a-descriptions-item>
            <a-descriptions-item label="学科ID">1-英语 2-高数 3-大物 4-线代 5-程序设计 11-言语理解与表达 12-判断推理 13-图形推理 14-数量关系 15-资料分析</a-descriptions-item>
            <a-descriptions-item label="难度">1-简单 2-中等 3-困难</a-descriptions-item>
          </a-descriptions>
        </a-tab-pane>
      </a-tabs>
    </a-modal>
  </div>
</template>

<script>
import { importJson, importCsv, getImportTemplate } from '@/api/import'

export default {
  name: 'ImportPage',
  data () {
    return {
      showTemplate: false,
      activeTab: 'csv',
      importResult: null,
      template: {
        csv: '题目名称,题目描述,题型ID,学科ID,正确答案选项ID,所有选项ID,难度,解析,考点,易错点\n示例题目1,这是一道单选题,1,1,A,A|B|C|D,2,这是解析,考点1,易错点1',
        json: '[{"questionName":"示例题目1","questionDescription":"题目描述","questionTypeId":1,"questionCategoryId":1,"questionAnswerOptionIds":"A","questionOptionIds":"A|B|C|D","difficulty":2}]'
      }
    }
  },
  mounted () {
    getImportTemplate().then(res => {
      if (res.code === 0 && res.data) {
        this.template.csv = res.data.csv_columns + '\n示例题目1,题目描述,1,1,A,A|B|C|D,2,解析,考点,易错点'
        this.template.json = res.data.json_example
      }
    })
  },
  methods: {
    handleJsonUpload (file) {
      importJson(file).then(res => {
        if (res.code === 0) {
          this.$message.success('JSON导入成功')
          this.importResult = res.data
        } else {
          this.$message.error(res.msg)
        }
      })
      return false
    },
    handleCsvUpload (file) {
      importCsv(file).then(res => {
        if (res.code === 0) {
          this.$message.success('CSV导入成功')
          this.importResult = res.data
        } else {
          this.$message.error(res.msg)
        }
      })
      return false
    },
    copyText (text) {
      navigator.clipboard.writeText(text).then(() => {
        this.$message.success('已复制')
      })
    }
  }
}
</script>

<style lang="less" scoped>
.import-page {
  min-height: calc(100vh - 180px);
  padding: 4px;
}
.result-stats {
  display: flex;
  gap: 32px;
  flex-wrap: wrap;
}
pre {
  background: rgba(99, 102, 241, 0.04);
  padding: 16px;
  border-radius: 12px;
  max-height: 300px;
  overflow-y: auto;
  font-size: 13px;
  line-height: 1.6;
}
</style>
