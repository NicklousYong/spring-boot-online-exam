<template>
  <div class="plan-page">
    <div class="page-header">
      <h2>学习计划</h2>
      <a-space>
        <a-select v-model="filterStatus" style="width: 120px" placeholder="状态" allowClear @change="loadList">
          <a-select-option :value="0">进行中</a-select-option>
          <a-select-option :value="1">已完成</a-select-option>
          <a-select-option :value="2">已取消</a-select-option>
        </a-select>
        <a-button type="primary" icon="plus" @click="openCreate">新建计划</a-button>
      </a-space>
    </div>

    <!-- 今日任务 -->
    <a-card title="今日任务" :bordered="false" style="margin-bottom: 16px">
      <a-list :data-source="todayTasks">
        <a-list-item slot="renderItem" slot-scope="item">
          <a-checkbox :checked="item.status === 1" @change="(e) => toggleTask(item.taskId, e.target.checked)">
            <span>{{ item.content }}</span>
          </a-checkbox>
          <a-tag size="small" color="blue">{{ item.planTitle }}</a-tag>
        </a-list-item>
      </a-list>
      <a-empty v-if="!todayTasks.length" description="今日暂无任务" />
    </a-card>

    <!-- 计划列表 -->
    <a-card title="计划列表" :bordered="false">
      <a-list :data-source="plans" :pagination="{ pageSize: 8 }">
        <a-list-item slot="renderItem" slot-scope="item">
          <a-list-item-meta>
            <template slot="title">
              <a-tag :color="getStatusColor(item.status)">{{ item.statusName }}</a-tag>
              <span>{{ item.title }}</span>
            </template>
            <template slot="description">
              {{ item.description }} | {{ item.startDate }} ~ {{ item.endDate }}
            </template>
          </a-list-item-meta>
          <a-progress :percent="item.progress" :show-info="false" style="width: 120px" />
          <span style="margin-left: 8px; color: #666">{{ item.completedTasks }}/{{ item.totalTasks }}</span>
          <template slot="actions">
            <a @click="openDetail(item)">详情</a>
            <a @click="openEdit(item)">编辑</a>
            <a style="color: #ff4d4f" @click="deletePlan(item)">删除</a>
          </template>
        </a-list-item>
      </a-list>
      <a-empty v-if="!plans.length" description="暂无学习计划" />
    </a-card>

    <!-- 创建/编辑弹窗 -->
    <a-modal v-model="showModal" :title="editingId ? '编辑计划' : '新建计划'" @ok="handleSave">
      <a-form-model :label-col="{ span: 6 }" :wrapper-col="{ span: 16 }">
        <a-form-model-item label="计划名称">
          <a-input v-model="form.title" placeholder="请输入计划名称" />
        </a-form-model-item>
        <a-form-model-item label="计划描述">
          <a-textarea v-model="form.description" :rows="3" />
        </a-form-model-item>
        <a-form-model-item label="开始日期">
          <a-date-picker v-model="form.startDate" />
        </a-form-model-item>
        <a-form-model-item label="结束日期">
          <a-date-picker v-model="form.endDate" />
        </a-form-model-item>
        <a-form-model-item label="计划状态">
          <a-radio-group v-model="form.status">
            <a-radio :value="0">进行中</a-radio>
            <a-radio :value="1">已完成</a-radio>
            <a-radio :value="2">已取消</a-radio>
          </a-radio-group>
        </a-form-model-item>
      </a-form-model>
    </a-modal>

    <!-- 详情弹窗 -->
    <a-modal v-model="showDetail" title="计划详情" width="700px">
      <div v-if="detail">
        <a-descriptions :column="2">
          <a-descriptions-item label="计划名称">{{ detail.title }}</a-descriptions-item>
          <a-descriptions-item label="状态"><a-tag :color="getStatusColor(detail.status)">{{ detail.statusName }}</a-tag></a-descriptions-item>
          <a-descriptions-item label="时间范围">{{ detail.startDate }} ~ {{ detail.endDate }}</a-descriptions-item>
          <a-descriptions-item label="任务进度">{{ detail.tasks.filter(t => t.status === 1).length }}/{{ detail.tasks.length }}</a-descriptions-item>
          <a-descriptions-item label="描述" :span="2">{{ detail.description || '-' }}</a-descriptions-item>
        </a-descriptions>
        <a-divider />
        <a-space style="margin-bottom: 12px">
          <a-button type="primary" size="small" @click="openAddTask">添加任务</a-button>
        </a-space>
        <a-list :data-source="detail.tasks">
          <a-list-item slot="renderItem" slot-scope="item">
            <a-checkbox :checked="item.status === 1" @change="(e) => toggleTask(item.id, e.target.checked)">
              {{ item.content }}
            </a-checkbox>
            <span style="margin-left: 12px; color: #999">{{ item.targetDate }}</span>
            <a-icon v-if="item.status === 0" type="delete" style="float: right; color: #999" @click="deleteTaskItem(item.id)" />
          </a-list-item>
        </a-list>
      </div>
    </a-modal>

    <!-- 添加任务弹窗 -->
    <a-modal v-model="showAddTask" title="添加任务" @ok="handleAddTask">
      <a-form-model :label-col="{ span: 6 }" :wrapper-col="{ span: 16 }">
        <a-form-model-item label="任务内容">
          <a-textarea v-model="taskForm.content" :rows="3" placeholder="请输入任务内容" />
        </a-form-model-item>
        <a-form-model-item label="目标日期">
          <a-date-picker v-model="taskForm.targetDate" />
        </a-form-model-item>
      </a-form-model>
    </a-modal>
  </div>
</template>

<script>
import { createPlan, getPlanList, getPlanDetail, updatePlan, deletePlan, addTask, updateTaskStatus, deleteTask, getTodayTasks } from '@/api/plan'

export default {
  name: 'PlanPage',
  data () {
    return {
      plans: [],
      todayTasks: [],
      filterStatus: undefined,
      showModal: false,
      showDetail: false,
      showAddTask: false,
      editingId: null,
      detail: null,
      form: {
        title: '',
        description: '',
        startDate: null,
        endDate: null,
        status: 0
      },
      taskForm: {
        content: '',
        targetDate: null
      }
    }
  },
  mounted () {
    this.loadList()
    this.loadTodayTasks()
  },
  methods: {
    loadList () {
      const userId = this.$store.getters.userId || 'a1b661031adf4a8f969f1869d479fe74'
      getPlanList(userId, this.filterStatus).then(res => {
        if (res.code === 0) this.plans = res.data || []
      })
    },
    loadTodayTasks () {
      const userId = this.$store.getters.userId || 'a1b661031adf4a8f969f1869d479fe74'
      getTodayTasks(userId).then(res => {
        if (res.code === 0) this.todayTasks = res.data || []
      })
    },
    openCreate () {
      this.editingId = null
      this.form = { title: '', description: '', startDate: null, endDate: null, status: 0 }
      this.showModal = true
    },
    openEdit (item) {
      this.editingId = item.id
      this.form = {
        title: item.title,
        description: item.description,
        startDate: item.startDate ? new Date(item.startDate) : null,
        endDate: item.endDate ? new Date(item.endDate) : null,
        status: item.status
      }
      this.showModal = true
    },
    handleSave () {
      if (!this.form.title) {
        this.$message.warning('请输入计划名称')
        return
      }
      const userId = this.$store.getters.userId || 'a1b661031adf4a8f969f1869d479fe74'
      const payload = {
        userId,
        title: this.form.title,
        description: this.form.description,
        startDate: this.form.startDate ? this.formatDate(this.form.startDate) : null,
        endDate: this.form.endDate ? this.formatDate(this.form.endDate) : null,
        status: this.form.status
      }
      const action = this.editingId ? updatePlan(this.editingId, payload) : createPlan(payload)
      action.then(res => {
        if (res.code === 0) {
          this.$message.success(this.editingId ? '更新成功' : '创建成功')
          this.showModal = false
          this.loadList()
        } else {
          this.$message.error(res.msg || '操作失败')
        }
      })
    },
    openDetail (item) {
      getPlanDetail(item.id).then(res => {
        if (res.code === 0) {
          this.detail = res.data
          this.showDetail = true
        }
      })
    },
    deletePlan (item) {
      this.$confirm({
        title: '确认删除',
        content: `确定要删除计划 "${item.title}" 吗？`,
        onOk: () => {
          deletePlan(item.id).then(res => {
            if (res.code === 0) {
              this.$message.success('已删除')
              this.loadList()
            }
          })
        }
      })
    },
    openAddTask () {
      this.taskForm = { content: '', targetDate: new Date() }
      this.showAddTask = true
    },
    handleAddTask () {
      if (!this.taskForm.content) {
        this.$message.warning('请输入任务内容')
        return
      }
      addTask({
        planId: this.detail.id,
        content: this.taskForm.content,
        targetDate: this.formatDate(this.taskForm.targetDate)
      }).then(res => {
        if (res.code === 0) {
          this.$message.success('添加成功')
          this.showAddTask = false
          this.openDetail({ id: this.detail.id })
        }
      })
    },
    toggleTask (taskId, checked) {
      updateTaskStatus(taskId, checked ? 1 : 0).then(res => {
        if (res.code === 0) {
          this.loadList()
          this.loadTodayTasks()
          if (this.detail) this.openDetail({ id: this.detail.id })
        }
      })
    },
    deleteTaskItem (taskId) {
      deleteTask(taskId).then(res => {
        if (res.code === 0) {
          this.$message.success('已删除')
          this.openDetail({ id: this.detail.id })
        }
      })
    },
    getStatusColor (s) {
      const map = { 0: 'blue', 1: 'green', 2: 'red' }
      return map[s] || 'default'
    },
    formatDate (date) {
      if (!date) return ''
      const d = new Date(date)
      return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`
    }
  }
}
</script>

<style lang="less" scoped>
.plan-page {
  min-height: calc(100vh - 180px);
  padding: 4px;
}
</style>
