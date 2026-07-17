<template>
  <div class="card-list" ref="content">
    <a-list
      :grid="{gutter: 24, lg: 3, md: 2, sm: 1, xs: 1}"
      :dataSource="dataSource"
    >
      <a-list-item slot="renderItem" slot-scope="item">
        <a-card :hoverable="true" @click="joinExam(item.id)" class="exam-card">
          <div class="card-gradient-bar"></div>
          <a-card-meta>
            <div style="margin-bottom: 3px; font-weight: 600; font-size: 16px;" slot="title">{{ item.title }}</div>
            <a-avatar class="card-avatar" slot="avatar" :src="item.avatar | imgSrcFilter" size="large" />
            <div class="meta-content" slot="description">{{ item.content }}</div>
          </a-card-meta>
          <template class="ant-card-actions" slot="actions">
            <a>满分：{{ item.score }}分</a>
            <a>限时：{{ item.elapse }}分钟</a>
          </template>
        </a-card>
      </a-list-item>
    </a-list>
  </div>
</template>

<script>
import { getExamCardList } from '../../api/exam'

export default {
  name: 'ExamCardList',
  data () {
    return {
      description: '您可以随意点击下面的考试卡片开始一场属于您的考试',
      extraImage: 'https://gw.alipayobjects.com/zos/rmsportal/RzwpdLnhmvDJToTdfDPe.png',
      dataSource: []
    }
  },
  methods: {
    joinExam (id) {
      const routeUrl = this.$router.resolve({
        path: `/exam/${id}`
      })
      window.open(routeUrl.href, '_blank')
    }
  },
  mounted () {
    // 从后端数据获取考试列表，适配前端卡片
    getExamCardList().then(res => {
      console.log(res)
      if (res.code === 0) {
        this.dataSource = res.data
      } else {
        this.$notification.error({
          message: '获取考试列表失败',
          description: res.msg
        })
      }
    }).catch(err => {
      // 失败就弹出警告消息
      this.$notification.error({
        message: '获取考试列表失败',
        description: err.message
      })
    })
  }
}
</script>

<style lang="less" scoped>
.card-list { padding: 4px; }
.exam-card { position: relative; overflow: hidden; }
.card-gradient-bar {
  position: absolute; top: 0; left: 0; right: 0; height: 4px;
  background: var(--gradient-primary, linear-gradient(135deg, #667eea, #764ba2));
}
.card-avatar {
  width: 48px; height: 48px; border-radius: 12px;
  background: linear-gradient(135deg, #667eea, #764ba2);
  display: flex; align-items: center; justify-content: center;
}
.meta-content {
  overflow: hidden; text-overflow: ellipsis;
  display: -webkit-box; height: 60px;
  -webkit-line-clamp: 3; -webkit-box-orient: vertical;
  color: var(--text-secondary, #64748b);
}
.ant-card-actions {
  background: transparent;
  li { text-align: center; color: var(--text-secondary, #64748b); width: 50%;
    &:not(:last-child) { border-right: 1px solid var(--border-color, #e8e8e8); }
    a { color: var(--text-secondary, #64748b); &:hover { color: var(--primary, #6366f1); } }
  }
}
</style>
