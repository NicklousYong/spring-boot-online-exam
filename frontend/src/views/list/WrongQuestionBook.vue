<template>
  <a-card :bordered="false">
    <div class="table-page-search-wrapper">
      <a-form layout="inline">
        <a-form-item label="学科分类">
          <a-select
            v-model="queryParam.categoryId"
            placeholder="请选择学科分类"
            style="width: 200px"
            @change="loadData"
            allowClear
          >
            <a-select-option v-for="item in categoryList" :key="item.id" :value="item.id">
              {{ item.name }}
            </a-select-option>
          </a-select>
        </a-form-item>
        <a-form-item>
          <a-button type="primary" icon="file-add" @click="handleGenerateExam" :disabled="dataSource.length === 0">
            生成错题试卷
          </a-button>
        </a-form-item>
      </a-form>
    </div>

    <a-alert
      message="错题说明"
      description="系统自动收集您所有考试中答错的题目，可按学科筛选，并生成错题试卷进行针对性练习。"
      type="info"
      show-icon
      style="margin-bottom: 16px"
    />

    <a-table
      :columns="columns"
      :data-source="dataSource"
      :loading="loading"
      :pagination="false"
      rowKey="id"
    >
      <template slot="name" slot-scope="text">
        <span v-html="text"></span>
      </template>
      <template slot="type" slot-scope="text">
        <a-tag :color="getTypeColor(text)">{{ text }}</a-tag>
      </template>
      <template slot="category" slot-scope="text">
        {{ text }}
      </template>
      <template slot="tags" slot-scope="tags">
        <a-tag v-for="tag in tags" :key="tag.id" color="blue">{{ tag.name }}</a-tag>
        <span v-if="!tags || tags.length === 0" style="color: #999">无标签</span>
      </template>
      <template slot="action" slot-scope="text, record">
        <a @click="handleView(record)">查看详情</a>
      </template>
    </a-table>

    <a-modal
      title="生成错题试卷"
      :visible="generateVisible"
      :confirm-loading="generateLoading"
      @ok="handleGenerateOk"
      @cancel="generateVisible = false"
      okText="生成"
      cancelText="取消"
    >
      <a-form :form="generateForm" :label-col="{ span: 6 }" :wrapper-col="{ span: 18 }">
        <a-form-item label="试卷名称">
          <a-input
            v-decorator="['examName', { rules: [{ required: true, message: '请输入试卷名称' }] }]"
            placeholder="请输入试卷名称"
          />
        </a-form-item>
        <a-form-item label="题目数量">
          <a-input-number
            v-decorator="['questionCount', { rules: [{ required: true, message: '请输入题目数量' }] }]"
            :min="1"
            :max="dataSource.length"
            style="width: 100%"
            placeholder="请输入题目数量"
          />
          <span style="color: #999; font-size: 12px">当前错题共 {{ dataSource.length }} 道</span>
        </a-form-item>
      </a-form>
    </a-modal>

    <a-modal
      title="题目详情"
      :visible="detailVisible"
      :footer="null"
      @cancel="detailVisible = false"
      width="700px"
    >
      <div v-if="currentQuestion">
        <h3 style="margin-bottom: 16px">
          <a-tag :color="getTypeColor(currentQuestion.type)">{{ currentQuestion.type }}</a-tag>
          <span v-html="currentQuestion.name"></span>
        </h3>
        <div style="margin-bottom: 16px">
          <strong>知识点标签：</strong>
          <a-tag v-for="tag in currentQuestion.tags" :key="tag.id" color="blue">{{ tag.name }}</a-tag>
          <span v-if="!currentQuestion.tags || currentQuestion.tags.length === 0" style="color: #999">无标签</span>
        </div>
        <div v-if="currentQuestion.description" style="margin-bottom: 16px">
          <strong>题目描述：</strong>
          <p v-html="currentQuestion.description"></p>
        </div>
        <div>
          <strong>选项：</strong>
          <div v-for="(option, index) in currentQuestion.options" :key="option.questionOptionId" style="padding: 8px 0">
            <span>{{ String.fromCharCode(65 + index) }}. </span>
            <span v-html="option.questionOptionContent"></span>
            <a-tag v-if="option.answer" color="green" style="margin-left: 8px">正确答案</a-tag>
          </div>
        </div>
      </div>
    </a-modal>
  </a-card>
</template>

<script>
import { getWrongQuestionList, generateWrongExam } from '@/api/tag'
import { getQuestionSelection } from '@/api/exam'

export default {
  name: 'WrongQuestionBook',
  data () {
    return {
      loading: false,
      dataSource: [],
      categoryList: [],
      queryParam: {
        categoryId: null
      },
      columns: [
        {
          title: '题目',
          dataIndex: 'name',
          key: 'name',
          scopedSlots: { customRender: 'name' }
        },
        {
          title: '题型',
          dataIndex: 'type',
          key: 'type',
          width: '100px',
          scopedSlots: { customRender: 'type' }
        },
        {
          title: '学科',
          dataIndex: 'category',
          key: 'category',
          width: '120px',
          scopedSlots: { customRender: 'category' }
        },
        {
          title: '知识点标签',
          dataIndex: 'tags',
          key: 'tags',
          scopedSlots: { customRender: 'tags' }
        },
        {
          title: '操作',
          key: 'action',
          width: '120px',
          scopedSlots: { customRender: 'action' }
        }
      ],
      generateVisible: false,
      generateLoading: false,
      generateForm: this.$form.createForm(this),
      detailVisible: false,
      currentQuestion: null
    }
  },
  created () {
    this.loadCategories()
    this.loadData()
  },
  methods: {
    loadCategories () {
      getQuestionSelection().then(res => {
        if (res.code === 0) {
          this.categoryList = res.data.questionCategoryList || []
        }
      })
    },
    loadData () {
      this.loading = true
      getWrongQuestionList(this.queryParam.categoryId).then(res => {
        if (res.code === 0) {
          this.dataSource = res.data || []
        }
        this.loading = false
      }).catch(() => {
        this.loading = false
      })
    },
    getTypeColor (type) {
      const colorMap = {
        '单选题': 'blue',
        '多选题': 'purple',
        '判断题': 'green'
      }
      return colorMap[type] || 'default'
    },
    handleView (record) {
      this.currentQuestion = record
      this.detailVisible = true
    },
    handleGenerateExam () {
      if (this.dataSource.length === 0) {
        this.$message.warning('没有错题，无法生成试卷')
        return
      }
      this.generateForm.resetFields()
      this.$nextTick(() => {
        this.generateForm.setFieldsValue({
          examName: '错题练习 - ' + new Date().toLocaleDateString(),
          questionCount: Math.min(this.dataSource.length, 10)
        })
      })
      this.generateVisible = true
    },
    handleGenerateOk () {
      this.generateForm.validateFields((err, values) => {
        if (!err) {
          this.generateLoading = true
          const params = {
            examName: values.examName,
            questionCount: values.questionCount
          }
          if (this.queryParam.categoryId) {
            params.categoryId = this.queryParam.categoryId
          }
          generateWrongExam(params).then(res => {
            this.generateLoading = false
            if (res.code === 0) {
              this.$message.success('错题试卷生成成功！')
              this.generateVisible = false
              this.$router.push(`/exam/${res.data.examId}`)
            } else {
              this.$message.error(res.message || '生成失败')
            }
          }).catch(() => {
            this.generateLoading = false
          })
        }
      })
    }
  }
}
</script>

<style lang="less" scoped>
.table-page-search-wrapper {
  margin-bottom: 16px;
}
</style>
