<template>
  <a-card :bordered="false" class="ai-chat-container">
    <div class="chat-header">
      <h2>AI 学习助手</h2>
      <a-form layout="inline" class="category-selector">
        <a-form-item label="选择技能">
          <a-select
            v-model="selectedSkillName"
            placeholder="选择AI技能"
            style="width: 200px"
            allowClear
          >
            <a-select-option v-for="item in skillList" :key="item.name" :value="item.name">
              {{ item.displayName }}
            </a-select-option>
          </a-select>
        </a-form-item>
        <a-form-item label="学科分类">
          <a-select
            v-model="selectedCategoryId"
            placeholder="选择学科（可选）"
            style="width: 200px"
            allowClear
          >
            <a-select-option v-for="item in categoryList" :key="item.id" :value="item.id">
              {{ item.name }}
            </a-select-option>
          </a-select>
        </a-form-item>
      </a-form>
    </div>

    <div class="chat-messages" ref="chatMessages">
      <div
        v-for="(msg, index) in messages"
        :key="index"
        :class="['message-item', msg.role === 'user' ? 'user-message' : 'ai-message']"
      >
        <div class="message-avatar">
          <a-avatar :style="{ backgroundColor: msg.role === 'user' ? '#1890ff' : '#52c41a' }">
            {{ msg.role === 'user' ? '我' : 'AI' }}
          </a-avatar>
        </div>
        <div class="message-content">
          <div class="message-bubble">
            <div v-if="msg.role === 'ai' && msg.loading" class="loading-dots">
              <span></span>
              <span></span>
              <span></span>
            </div>
            <div v-else class="message-text" v-html="formatMessage(msg.content)"></div>
          </div>
        </div>
      </div>
    </div>

    <div class="chat-input-area">
      <a-textarea
        v-model="inputMessage"
        placeholder="输入你的问题，按 Enter 发送，Shift+Enter 换行"
        :rows="3"
        :disabled="isLoading"
        @pressEnter="handleSend"
      />
      <div class="input-actions">
        <a-button
          type="primary"
          icon="send"
          :loading="isLoading"
          :disabled="!inputMessage.trim() || isLoading"
          @click="handleSend"
        >
          发送
        </a-button>
        <a-button
          icon="delete"
          :disabled="messages.length === 0 || isLoading"
          @click="handleClear"
        >
          清空对话
        </a-button>
      </div>
    </div>
  </a-card>
</template>

<script>
import { aiChat, aiChatWithKnowledge, getAiSkills } from '@/api/ai'
import { getQuestionSelection } from '@/api/exam'

export default {
  name: 'AIChat',
  data () {
    return {
      messages: [],
      inputMessage: '',
      isLoading: false,
      selectedCategoryId: null,
      selectedSkillName: null,
      categoryList: [],
      skillList: []
    }
  },
  created () {
    this.loadSkills()
    this.loadCategories()
    this.addWelcomeMessage()
  },
  methods: {
    loadSkills () {
      getAiSkills().then(res => {
        if (res.code === 0) {
          this.skillList = res.data || []
        }
      }).catch(() => {
        console.error('加载技能列表失败')
      })
    },
    loadCategories () {
      getQuestionSelection().then(res => {
        if (res.code === 0) {
          this.categoryList = res.data.questionCategoryList || []
        }
      })
    },
    addWelcomeMessage () {
      this.messages.push({
        role: 'ai',
        content: '你好！我是你的AI学习助手，可以帮你解答各种知识点问题。你可以选择AI技能和学科分类，让我更有针对性地回答你的问题。有什么想了解的吗？'
      })
    },
    formatMessage (text) {
      if (!text) return ''
      return text
        .replace(/\n/g, '<br/>')
        .replace(/\*\*(.*?)\*\*/g, '<strong>$1</strong>')
        .replace(/### (.*?)(<br\/>|$)/g, '<h3>$1</h3>')
        .replace(/## (.*?)(<br\/>|$)/g, '<h2>$1</h2>')
        .replace(/# (.*?)(<br\/>|$)/g, '<h1>$1</h1>')
    },
    handleSend (e) {
      if (e && e.shiftKey) return
      const message = this.inputMessage.trim()
      if (!message || this.isLoading) return

      this.messages.push({
        role: 'user',
        content: message
      })

      this.inputMessage = ''
      this.isLoading = true

      const loadingMsg = {
        role: 'ai',
        content: '',
        loading: true
      }
      this.messages.push(loadingMsg)

      this.$nextTick(() => {
        this.scrollToBottom()
      })

      const requestParams = { question: message }
      if (this.selectedSkillName) {
        requestParams.skillName = this.selectedSkillName
      }

      const apiCall = this.selectedCategoryId
        ? aiChatWithKnowledge({ ...requestParams, categoryId: this.selectedCategoryId })
        : aiChat(requestParams)

      apiCall.then(res => {
        loadingMsg.loading = false
        if (res.code === 0) {
          loadingMsg.content = res.data
        } else {
          loadingMsg.content = '抱歉，回答失败：' + (res.msg || '未知错误')
        }
        this.isLoading = false
        this.$nextTick(() => {
          this.scrollToBottom()
        })
      }).catch(err => {
        loadingMsg.loading = false
        console.error('AI对话错误详情:', err)
        let errorMsg = '网络错误，请稍后再试。'
        if (err && err.message) {
          if (err.message.includes('timeout')) {
            errorMsg = '请求超时，AI思考时间较长，请稍后重试。'
          } else if (err.message.includes('Network Error')) {
            errorMsg = '网络连接失败，请检查后端服务是否启动。'
          } else {
            errorMsg = '错误：' + err.message
          }
        }
        if (err && err.response && err.response.status) {
          errorMsg += '（状态码：' + err.response.status + '）'
        }
        loadingMsg.content = '抱歉，' + errorMsg
        this.isLoading = false
        this.$nextTick(() => {
          this.scrollToBottom()
        })
      })
    },
    handleClear () {
      this.$confirm({
        title: '确认清空对话？',
        content: '清空后将无法恢复聊天记录',
        onOk: () => {
          this.messages = []
          this.addWelcomeMessage()
        }
      })
    },
    scrollToBottom () {
      const container = this.$refs.chatMessages
      if (container) {
        container.scrollTop = container.scrollHeight
      }
    }
  }
}
</script>

<style lang="less" scoped>
.ai-chat-container {
  height: calc(100vh - 200px);
  display: flex;
  flex-direction: column;
}

.chat-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  padding-bottom: 16px;
  border-bottom: 1px solid #e8e8e8;

  h2 {
    margin: 0;
    color: #1890ff;
  }

  .category-selector {
    margin-bottom: 0;
  }
}

.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 16px;
  background: #f5f5f5;
  border-radius: 4px;
  margin-bottom: 16px;
}

.message-item {
  display: flex;
  margin-bottom: 16px;

  &.user-message {
    flex-direction: row-reverse;

    .message-content {
      align-items: flex-end;
    }

    .message-bubble {
      background: #1890ff;
      color: white;
    }
  }

  &.ai-message {
    .message-bubble {
      background: white;
      color: #333;
    }
  }
}

.message-avatar {
  flex-shrink: 0;
  margin: 0 12px;
}

.message-content {
  display: flex;
  flex-direction: column;
  max-width: 70%;
}

.message-bubble {
  padding: 12px 16px;
  border-radius: 8px;
  word-wrap: break-word;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
}

.message-text {
  line-height: 1.6;

  :deep(h1) {
    font-size: 20px;
    margin: 12px 0 8px;
  }

  :deep(h2) {
    font-size: 18px;
    margin: 10px 0 6px;
  }

  :deep(h3) {
    font-size: 16px;
    margin: 8px 0 4px;
  }

  :deep(strong) {
    font-weight: 600;
  }
}

.loading-dots {
  display: flex;
  gap: 4px;
  padding: 8px 0;

  span {
    width: 8px;
    height: 8px;
    border-radius: 50%;
    background: #ccc;
    animation: bounce 1.4s infinite ease-in-out both;

    &:nth-child(1) {
      animation-delay: -0.32s;
    }

    &:nth-child(2) {
      animation-delay: -0.16s;
    }
  }
}

@keyframes bounce {
  0%, 80%, 100% {
    transform: scale(0);
  }
  40% {
    transform: scale(1);
  }
}

.chat-input-area {
  .input-actions {
    display: flex;
    justify-content: flex-end;
    gap: 12px;
    margin-top: 12px;
  }
}
</style>
