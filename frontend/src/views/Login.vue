<template>
  <div class="login-container">
    <div class="login-content">
      <div class="login-header">
        <div class="app-title">美食世界</div>
        <div class="app-subtitle">探索舌尖上的美味</div>
      </div>
      
      <el-form ref="loginForm" :model="loginForm" :rules="rules" class="login-form">
        <el-form-item prop="username">
          <el-input 
            v-model="loginForm.username" 
            placeholder="用户名" 
            prefix-icon="el-icon-user"
            @keyup.enter.native="handleLogin" />
        </el-form-item>
        
        <el-form-item prop="password">
          <el-input 
            v-model="loginForm.password" 
            type="password" 
            placeholder="密码" 
            prefix-icon="el-icon-lock"
            @keyup.enter.native="handleLogin" />
        </el-form-item>
        
        <el-form-item>
          <el-button 
            :loading="loading" 
            type="primary" 
            class="login-button" 
            @click="handleLogin">
            登录
          </el-button>
        </el-form-item>
        
        <div class="login-options">
          <el-checkbox v-model="rememberMe">记住我</el-checkbox>
          <router-link class="register-link" to="/register">
            还没有账号？立即注册
          </router-link>
        </div>

        <div class="admin-login-section">
          <el-divider>管理员登录</el-divider>
          <el-button 
            :loading="adminLoading" 
            size="small"
            @click="createAndLoginAdmin">
            创建并登录管理员账号
          </el-button>
          <p v-if="adminMessage" class="admin-message">{{adminMessage}}</p>
        </div>
      </el-form>
    </div>
    
    <div class="login-bg"></div>
  </div>
</template>

<script>
export default {
  name: 'Login',
  data() {
    return {
      loginForm: {
        username: '',
        password: ''
      },
      rules: {
        username: [
          { required: true, message: '请输入用户名', trigger: 'change' }
        ],
        password: [
          { required: true, message: '请输入密码', trigger: 'change' },
          { min: 6, message: '密码不能少于6个字符', trigger: 'change' }
        ]
      },
      loading: false,
      rememberMe: false,
      adminLoading: false,
      adminMessage: ''
    }
  },
  methods: {
    handleLogin() {
      this.$refs.loginForm.validate(valid => {
        if (valid) {
          this.loading = true
          
          // 在登录之前，先记录一下当前状态
          
          // 构建标准的登录请求数据格式
          const loginData = {
            username: this.loginForm.username,
            password: this.loginForm.password
          };
          
          // 使用store中的登录action
          this.$store.dispatch('login', loginData)
            .then(() => {
              this.loading = false
              
              // 获取登录后的用户信息
              const userInfo = this.$store.getters.userInfo;
              
              // 检查管理员状态
              const isAdmin = userInfo && userInfo.administrator;
              
              // 决定跳转路径
              const targetPath = isAdmin ? '/admin' : '/';
              
              // 显示成功消息
              this.$message({
                message: (isAdmin ? '管理员' : '普通用户') + '登录成功',
                type: 'success',
                duration: 1500,
                onClose: () => {
                  // 消息关闭后再跳转
                  
                  // 使用window.location跳转
                  window.location.href = targetPath;
                }
              });
            })
            .catch((error) => {
              this.loading = false;
              
              let errorMsg = '登录失败';
              if (error.response) {
                if (error.response.data) {
                  errorMsg += ': ' + (error.response.data.message || error.response.data.error || '服务器返回错误');
                } else {
                  errorMsg += `: 服务器返回 ${error.response.status}`;
                }
              } else if (error.message) {
                errorMsg += ': ' + error.message;
              }
              
              this.$message.error(errorMsg);
            });
        } else {
          return false;
        }
      });
    },
    createAndLoginAdmin() {
      this.adminLoading = true
      this.$store.dispatch('createAndLoginAdmin')
        .then(() => {
          this.adminLoading = false
          this.$message({
            message: '管理员账号创建成功，已登录',
            type: 'success'
          })
        })
        .catch(error => {
          this.adminLoading = false
          this.adminMessage = error.response && error.response.data && error.response.data.message || '创建管理员账号时出错'
        })
    }
  }
}
</script>

<style scoped>
.login-container {
  height: 100vh;
  display: flex;
  overflow: hidden;
}

.login-content {
  width: 40%;
  padding: 80px;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.login-header {
  margin-bottom: 50px;
  text-align: center;
}

.app-title {
  font-size: 36px;
  font-weight: bold;
  color: #ff6b6b;
  margin-bottom: 10px;
}

.app-subtitle {
  font-size: 18px;
  color: #666;
}

.login-form {
  width: 100%;
  max-width: 350px;
  margin: 0 auto;
}

.login-button {
  width: 100%;
  margin-top: 20px;
  font-size: 16px;
  background-color: #ff6b6b;
  border-color: #ff6b6b;
}

.login-button:hover,
.login-button:focus {
  background-color: #ff8585;
  border-color: #ff8585;
}

.login-options {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 15px;
}

.register-link {
  color: #ff6b6b;
  text-decoration: none;
}

.register-link:hover {
  text-decoration: underline;
}

.login-bg {
  flex: 1;
  background: url('https://images.unsplash.com/photo-1504674900247-0877df9cc836?ixlib=rb-1.2.1&auto=format&fit=crop&w=1350&q=80') center center no-repeat;
  background-size: cover;
}

.admin-login-section {
  margin-top: 20px;
  text-align: center;
}

.admin-message {
  margin-top: 10px;
  color: #ff6b6b;
}

@media (max-width: 768px) {
  .login-container {
    flex-direction: column;
  }
  
  .login-content {
    width: 100%;
    padding: 40px 20px;
    order: 2;
  }
  
  .login-bg {
    height: 40vh;
    order: 1;
  }
}
</style> 