<template>
  <div class="ai-assistant-container">
    <div class="ai-header">
      <h1><i class="el-icon-chat-dot-round"></i> AI 美食助手</h1>
      <p>智能推荐美食、解答烹饪问题、生成菜谱建议</p>
    </div>

    <div class="chat-container">
      <div class="chat-messages" ref="chatMessages">
        <div v-if="messages.length === 0" class="welcome-message">
          <div class="welcome-icon">🍳</div>
          <h2>您好!我是 AI 美食助手</h2>
          <p>我可以帮您:</p>
          <div class="feature-list">
            <el-tag type="success">推荐美食</el-tag>
            <el-tag type="warning">解答烹饪问题</el-tag>
            <el-tag type="danger">生成菜谱</el-tag>
            <el-tag type="info">营养建议</el-tag>
          </div>
          <div class="quick-questions">
            <p>快速提问:</p>
            <el-button size="small" @click="askQuestion('推荐一道适合晚餐的家常菜')">推荐晚餐</el-button>
            <el-button size="small" @click="askQuestion('如何做红烧肉?')">红烧肉做法</el-button>
            <el-button size="small" @click="askQuestion('有什么低卡路里的健康食谱?')">健康食谱</el-button>
          </div>
        </div>

        <div v-for="(message, index) in messages" :key="index" :class="['message', message.role]">
          <div class="message-avatar">
            <el-avatar v-if="message.role === 'user'" :src="userAvatar" :size="40">
              {{ userName.charAt(0) }}
            </el-avatar>
            <div v-else class="ai-avatar">🤖</div>
          </div>
          <div class="message-content">
            <div class="message-header">
              <span class="message-name">{{ message.role === 'user' ? userName : 'AI 助手' }}</span>
              <span class="message-time">{{ message.time }}</span>
            </div>
            <div class="message-text" v-html="formatMessage(message.content)"></div>
          </div>
        </div>

        <div v-if="loading" class="message assistant">
          <div class="message-avatar">
            <div class="ai-avatar">🤖</div>
          </div>
          <div class="message-content">
            <div class="typing-indicator">
              <span></span>
              <span></span>
              <span></span>
            </div>
          </div>
        </div>
      </div>

      <div class="chat-input">
        <el-input
          v-model="inputMessage"
          type="textarea"
          :rows="3"
          placeholder="输入您的问题,例如: 如何做宫保鸡丁?"
          @keydown.enter.ctrl="sendMessage"
          :disabled="loading">
        </el-input>
        <div class="input-actions">
          <el-button @click="clearChat" icon="el-icon-delete" size="small">清空对话</el-button>
          <el-button type="primary" @click="sendMessage" :loading="loading" icon="el-icon-s-promotion">
            发送 (Ctrl+Enter)
          </el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { mapGetters } from 'vuex'
import axios from 'axios'

export default {
  name: 'AIAssistant',
  data() {
    return {
      messages: [],
      inputMessage: '',
      loading: false
    }
  },
  computed: {
    ...mapGetters(['userInfo']),
    userName() {
      return (this.userInfo && this.userInfo.username) || '用户'
    },
    userAvatar() {
      return (this.userInfo && this.userInfo.avatar) || ''
    }
  },
  methods: {
    // 发送消息
    async sendMessage() {
      if (!this.inputMessage.trim() || this.loading) return

      const userMessage = this.inputMessage.trim()
      this.inputMessage = ''

      // 添加用户消息
      this.messages.push({
        role: 'user',
        content: userMessage,
        time: this.getCurrentTime()
      })

      this.scrollToBottom()
      this.loading = true

      try {
        // 调用后端API
        const response = await axios.post('/api/ai/chat', {
          message: userMessage,
          history: this.messages.slice(-10) // 只发送最近10条消息作为上下文
        })

        if (response.data && response.data.code === 200) {
          // 添加AI回复
          this.messages.push({
            role: 'assistant',
            content: response.data.data.reply,
            time: this.getCurrentTime()
          })
        } else {
          throw new Error((response.data && response.data.message) || '请求失败')
        }
      } catch (error) {
        this.$message.error('AI 助手暂时无法回复,请稍后重试')
        // 添加错误提示消息
        this.messages.push({
          role: 'assistant',
          content: '抱歉,我暂时无法回复您的问题。请稍后再试,或者换个问题问我。',
          time: this.getCurrentTime()
        })
      } finally {
        this.loading = false
        this.scrollToBottom()
      }
    },

    // 快速提问
    askQuestion(question) {
      this.inputMessage = question
      this.sendMessage()
    },

    // 清空对话
    clearChat() {
      this.$confirm('确定要清空所有对话记录吗?', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.messages = []
        this.$message.success('对话已清空')
      }).catch(() => {})
    },

    // 格式化消息(支持Markdown)
    formatMessage(content) {
      if (!content) return ''
      
      // 简单的Markdown格式化
      let formatted = content
        // 代码块
        .replace(/```(\w+)?\n([\s\S]*?)```/g, '<pre><code>$2</code></pre>')
        // 粗体
        .replace(/\*\*(.*?)\*\*/g, '<strong>$1</strong>')
        // 斜体
        .replace(/\*(.*?)\*/g, '<em>$1</em>')
        // 换行
        .replace(/\n/g, '<br>')
        // 列表
        .replace(/^- (.*?)$/gm, '<li>$1</li>')
        // 数字列表
        .replace(/^\d+\. (.*?)$/gm, '<li>$1</li>')

      // 包装列表
      if (formatted.includes('<li>')) {
        formatted = formatted.replace(/(<li>.*?<\/li>)/g, '<ul>$1</ul>')
      }

      return formatted
    },

    // 获取当前时间
    getCurrentTime() {
      const now = new Date()
      return `${now.getHours().toString().padStart(2, '0')}:${now.getMinutes().toString().padStart(2, '0')}`
    },

    // 滚动到底部
    scrollToBottom() {
      this.$nextTick(() => {
        const container = this.$refs.chatMessages
        if (container) {
          container.scrollTop = container.scrollHeight
        }
      })
    }
  }
}
</script>

<style scoped>
.ai-assistant-container {
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 20px;
}

.ai-header {
  text-align: center;
  color: white;
  margin-bottom: 20px;
}

.ai-header h1 {
  font-size: 32px;
  margin-bottom: 10px;
}

.ai-header p {
  font-size: 16px;
  opacity: 0.9;
}

.chat-container {
  max-width: 900px;
  margin: 0 auto;
  background: white;
  border-radius: 12px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.1);
  overflow: hidden;
  display: flex;
  flex-direction: column;
  height: calc(100vh - 200px);
}

.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
}

.chat-messages::-webkit-scrollbar {
  width: 6px;
}

.chat-messages::-webkit-scrollbar-thumb {
  background: #dcdfe6;
  border-radius: 3px;
}

.welcome-message {
  text-align: center;
  padding: 60px 20px;
  color: #606266;
}

.welcome-icon {
  font-size: 64px;
  margin-bottom: 20px;
}

.welcome-message h2 {
  font-size: 24px;
  margin-bottom: 10px;
  color: #303133;
}

.feature-list {
  margin: 20px 0;
}

.feature-list .el-tag {
  margin: 5px;
}

.quick-questions {
  margin-top: 30px;
}

.quick-questions p {
  margin-bottom: 10px;
  font-weight: bold;
}

.quick-questions .el-button {
  margin: 5px;
}

.message {
  display: flex;
  margin-bottom: 20px;
  animation: fadeIn 0.3s;
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.message.user {
  flex-direction: row-reverse;
}

.message-avatar {
  flex-shrink: 0;
  margin: 0 10px;
}

.ai-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
}

.message-content {
  max-width: 70%;
  background: #f5f7fa;
  padding: 12px 16px;
  border-radius: 12px;
}

.message.user .message-content {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.message-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 5px;
  font-size: 12px;
  opacity: 0.8;
}

.message.user .message-header {
  color: rgba(255, 255, 255, 0.9);
}

.message-name {
  font-weight: bold;
}

.message-time {
  font-size: 11px;
}

.message-text {
  line-height: 1.6;
  word-wrap: break-word;
}

.message-text >>> pre {
  background: #282c34;
  color: #abb2bf;
  padding: 10px;
  border-radius: 4px;
  overflow-x: auto;
  margin: 10px 0;
}

.message-text >>> code {
  font-family: 'Courier New', monospace;
}

.message-text >>> ul {
  margin: 10px 0;
  padding-left: 20px;
}

.message-text >>> li {
  margin: 5px 0;
}

.typing-indicator {
  display: flex;
  gap: 4px;
  padding: 10px 0;
}

.typing-indicator span {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #909399;
  animation: typing 1.4s infinite;
}

.typing-indicator span:nth-child(2) {
  animation-delay: 0.2s;
}

.typing-indicator span:nth-child(3) {
  animation-delay: 0.4s;
}

@keyframes typing {
  0%, 60%, 100% {
    transform: translateY(0);
    opacity: 0.5;
  }
  30% {
    transform: translateY(-10px);
    opacity: 1;
  }
}

.chat-input {
  border-top: 1px solid #ebeef5;
  padding: 20px;
  background: #fafafa;
}

.input-actions {
  display: flex;
  justify-content: space-between;
  margin-top: 10px;
}

@media (max-width: 768px) {
  .chat-container {
    height: calc(100vh - 150px);
  }

  .message-content {
    max-width: 85%;
  }

  .welcome-message {
    padding: 40px 10px;
  }
}
</style>
