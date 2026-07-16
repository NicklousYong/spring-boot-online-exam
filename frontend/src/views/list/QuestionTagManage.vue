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
          <a-button type="primary" icon="plus" @click="handleAdd">新增标签</a-button>
        </a-form-item>
      </a-form>
    </div>

    <div class="table-operator"></div>

    <a-table
      :columns="columns"
      :data-source="dataSource"
      :loading="loading"
      :pagination="false"
      rowKey="id"
    >
      <template slot="name" slot-scope="text">
        <a-tag color="blue">{{ text }}</a-tag>
      </template>
      <template slot="category" slot-scope="text">
        {{ getCategoryName(text) }}
      </template>
      <template slot="action" slot-scope="text, record">
        <a @click="handleEdit(record)">编辑</a>
        <a-divider type="vertical" />
        <a-popconfirm title="确定删除吗？" @confirm="handleDelete(record.id)">
          <a href="javascript:;">删除</a>
        </a-popconfirm>
      </template>
    </a-table>

    <a-modal
      :title="modalTitle"
      :visible="visible"
      :confirm-loading="confirmLoading"
      @ok="handleOk"
      @cancel="handleCancel"
      okText="确定"
      cancelText="取消"
    >
      <a-form :form="form" :label-col="{ span: 5 }" :wrapper-col="{ span: 19 }">
        <a-form-item label="标签名称">
          <a-input
            v-decorator="['questionTagName', { rules: [{ required: true, message: '请输入标签名称' }] }]"
            placeholder="请输入标签名称"
          />
        </a-form-item>
        <a-form-item label="所属学科">
          <a-select
            v-decorator="['questionCategoryId', { rules: [{ required: true, message: '请选择学科分类' }] }]"
            placeholder="请选择学科分类"
          >
            <a-select-option v-for="item in categoryList" :key="item.id" :value="item.id">
              {{ item.name }}
            </a-select-option>
          </a-select>
        </a-form-item>
        <a-form-item label="标签描述">
          <a-textarea
            v-decorator="['questionTagDescription']"
            placeholder="请输入标签描述"
            :rows="3"
          />
        </a-form-item>
      </a-form>
    </a-modal>
  </a-card>
</template>

<script>
import { getTagList, getTagListByCategory, createTag, updateTag, deleteTag } from '@/api/tag'
import { getQuestionSelection } from '@/api/exam'

export default {
  name: 'QuestionTagManage',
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
          title: '标签名称',
          dataIndex: 'name',
          key: 'name',
          scopedSlots: { customRender: 'name' }
        },
        {
          title: '所属学科',
          dataIndex: 'categoryId',
          key: 'categoryId',
          scopedSlots: { customRender: 'category' }
        },
        {
          title: '描述',
          dataIndex: 'description',
          key: 'description'
        },
        {
          title: '操作',
          key: 'action',
          scopedSlots: { customRender: 'action' },
          width: '180px'
        }
      ],
      visible: false,
      confirmLoading: false,
      modalTitle: '新增标签',
      form: this.$form.createForm(this),
      isEdit: false,
      currentId: null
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
      const promise = this.queryParam.categoryId
        ? getTagListByCategory(this.queryParam.categoryId)
        : getTagList()
      promise.then(res => {
        if (res.code === 0) {
          this.dataSource = res.data || []
        }
        this.loading = false
      }).catch(() => {
        this.loading = false
      })
    },
    getCategoryName (categoryId) {
      const item = this.categoryList.find(c => c.id === categoryId)
      return item ? item.name : '-'
    },
    handleAdd () {
      this.isEdit = false
      this.currentId = null
      this.modalTitle = '新增标签'
      this.form.resetFields()
      this.visible = true
    },
    handleEdit (record) {
      this.isEdit = true
      this.currentId = record.id
      this.modalTitle = '编辑标签'
      this.form.resetFields()
      this.$nextTick(() => {
        this.form.setFieldsValue({
          questionTagName: record.name,
          questionCategoryId: record.categoryId,
          questionTagDescription: record.description
        })
      })
      this.visible = true
    },
    handleDelete (id) {
      deleteTag(id).then(res => {
        if (res.code === 0) {
          this.$message.success('删除成功')
          this.loadData()
        } else {
          this.$message.error(res.message || '删除失败')
        }
      })
    },
    handleOk () {
      this.form.validateFields((err, values) => {
        if (!err) {
          this.confirmLoading = true
          const params = {
            questionTagName: values.questionTagName,
            questionCategoryId: values.questionCategoryId,
            questionTagDescription: values.questionTagDescription
          }
          if (this.isEdit) {
            params.id = this.currentId
            updateTag(params).then(res => {
              this.confirmLoading = false
              if (res.code === 0) {
                this.$message.success('更新成功')
                this.visible = false
                this.loadData()
              } else {
                this.$message.error(res.message || '更新失败')
              }
            }).catch(() => {
              this.confirmLoading = false
            })
          } else {
            createTag(params).then(res => {
              this.confirmLoading = false
              if (res.code === 0) {
                this.$message.success('创建成功')
                this.visible = false
                this.loadData()
              } else {
                this.$message.error(res.message || '创建失败')
              }
            }).catch(() => {
              this.confirmLoading = false
            })
          }
        }
      })
    },
    handleCancel () {
      this.visible = false
      this.form.resetFields()
    }
  }
}
</script>

<style lang="less" scoped>
.table-page-search-wrapper {
  margin-bottom: 16px;
}
</style>
