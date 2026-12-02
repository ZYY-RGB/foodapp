<template>
  <div id="app">
    <router-view />
    <!-- 调试面板，仅在开发模式下显示 -->
    <div v-if="showDebugPanel" class="debug-panel">
      <div class="debug-header" @click="toggleDebugContent">
        调试面板 <span>{{ showDebugContent ? '▼' : '▶' }}</span>
      </div>
      <div v-if="showDebugContent" class="debug-content">
        <h4>当前登录状态</h4>
        <pre>{{ userDebugInfo }}</pre>
        <div class="debug-actions">
          <button @click="checkPath">当前路径</button>
          <button @click="navigateToHome">跳转首页</button>
          <button @click="navigateToAdmin">跳转管理页</button>
          <button @click="clearAuth">清除授权</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { mapGetters } from 'vuex'

export default {
  name: 'App',
  data() {
    return {
      showDebugPanel: process.env.NODE_ENV !== 'production',
      showDebugContent: false
    }
  },
  computed: {
    ...mapGetters(['userInfo', 'token']),
    userDebugInfo() {
      return {
        isLoggedIn: !!this.token,
        token: this.token ? `${this.token.substring(0, 10)}...` : null,
        userInfo: this.userInfo,
        currentPath: this.$route.path
      }
    }
  },
  created() {
    // 如果是管理员但不在管理页，且当前不在登录/注册页，尝试自动跳转
    if (!!this.token && this.userInfo.administrator && 
        !this.$route.path.startsWith('/admin') && 
        this.$route.path !== '/login' && 
        this.$route.path !== '/register') {
      this.$router.push('/admin')
    }
  },
  methods: {
    toggleDebugContent() {
      this.showDebugContent = !this.showDebugContent
    },
    checkPath() {
      alert(`当前路径: ${this.$route.path}\n完整路由: ${JSON.stringify(this.$route)}`)
    },
    navigateToHome() {
      window.location.href = '/'
    },
    navigateToAdmin() {
      window.location.href = '/admin'
    },
    clearAuth() {
      this.$store.dispatch('logout')
      this.$message.success('已清除登录状态')
      window.location.reload()
    }
  }
}
</script>

<style>
html, body {
  margin: 0;
  padding: 0;
  height: 100%;
  font-family: 'Helvetica Neue', Helvetica, 'PingFang SC', 'Hiragino Sans GB', 'Microsoft YaHei', Arial, sans-serif;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
}

#app {
  height: 100%;
}

.debug-panel {
  position: fixed;
  bottom: 0;
  right: 0;
  background: rgba(0, 0, 0, 0.8);
  color: #33ff33;
  font-family: monospace;
  border-top-left-radius: 8px;
  z-index: 10000;
  width: 300px;
}

.debug-header {
  padding: 8px 12px;
  cursor: pointer;
  display: flex;
  justify-content: space-between;
}

.debug-content {
  padding: 10px;
  max-height: 300px;
  overflow: auto;
  border-top: 1px solid #444;
}

.debug-content pre {
  margin: 0;
  white-space: pre-wrap;
  font-size: 12px;
}

.debug-actions {
  margin-top: 10px;
  display: flex;
  flex-wrap: wrap;
  gap: 5px;
}

.debug-actions button {
  background: #333;
  color: #33ff33;
  border: 1px solid #555;
  padding: 4px 8px;
  border-radius: 4px;
  cursor: pointer;
}

.debug-actions button:hover {
  background: #444;
}
</style> 