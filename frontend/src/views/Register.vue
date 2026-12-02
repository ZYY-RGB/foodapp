<template>
  <div class="register-container">
    <div class="register-content">
      <div class="register-header">
        <div class="app-title">美食世界</div>
        <div class="app-subtitle">加入我们，开启美食之旅</div>
      </div>
      
      <el-form ref="registerForm" :model="registerForm" :rules="rules" class="register-form">
        <el-form-item prop="username">
          <el-input 
            v-model="registerForm.username" 
            placeholder="用户名" 
            prefix-icon="el-icon-user" />
        </el-form-item>
        
        <el-form-item prop="password">
          <el-input 
            v-model="registerForm.password" 
            type="password" 
            placeholder="密码" 
            prefix-icon="el-icon-lock" />
        </el-form-item>
        
        <el-form-item prop="confirmPassword">
          <el-input 
            v-model="registerForm.confirmPassword" 
            type="password" 
            placeholder="确认密码" 
            prefix-icon="el-icon-lock" />
        </el-form-item>
        
        <el-form-item prop="email">
          <el-input 
            v-model="registerForm.email" 
            placeholder="邮箱" 
            prefix-icon="el-icon-message" />
        </el-form-item>
        
        <el-form-item prop="phone">
          <el-input 
            v-model="registerForm.phone" 
            placeholder="手机号" 
            prefix-icon="el-icon-mobile-phone" />
        </el-form-item>
        
        <el-form-item>
          <el-button 
            :loading="loading" 
            type="primary" 
            class="register-button" 
            @click="handleRegister">
            注册
          </el-button>
        </el-form-item>
        
        <div class="login-link-container">
          <router-link class="login-link" to="/login">
            已有账号？立即登录
          </router-link>
        </div>
      </el-form>
    </div>
    
    <div class="register-bg"></div>
  </div>
</template>

<script>
export default {
  name: 'Register',
  data() {
    const validateConfirmPassword = (rule, value, callback) => {
      if (value !== this.registerForm.password) {
        callback(new Error('两次输入的密码不一致'))
      } else {
        callback()
      }
    }
    
    const validateUsername = (rule, value, callback) => {
      if (value === '') {
        callback(new Error('请输入用户名'))
      } else {
        this.$http.get(`/user/check/username?username=${encodeURIComponent(value)}`)
          .then(res => {
            if (res.data) {
              callback(new Error('该用户名已被注册'))
            } else {
              callback()
            }
          })
          .catch(() => {
            callback()
          })
      }
    }
    
    const validateEmail = (rule, value, callback) => {
      if (value === '') {
        callback()
      } else {
        const emailRegex = /^[a-zA-Z0-9_-]+@[a-zA-Z0-9_-]+(\.[a-zA-Z0-9_-]+)+$/
        if (!emailRegex.test(value)) {
          callback(new Error('邮箱格式不正确'))
          return
        }
        
        this.$http.get(`/user/check/email?email=${encodeURIComponent(value)}`)
          .then(res => {
            if (res.data) {
              callback(new Error('该邮箱已被注册'))
            } else {
              callback()
            }
          })
          .catch(() => {
            callback()
          })
      }
    }
    
    const validatePhone = (rule, value, callback) => {
      if (value === '') {
        callback()
      } else {
        const phoneRegex = /^1\d{10}$/
        if (!phoneRegex.test(value)) {
          callback(new Error('手机号格式不正确'))
          return
        }
        
        this.$http.get(`/user/check/phone?phone=${encodeURIComponent(value)}`)
          .then(res => {
            if (res.data) {
              callback(new Error('该手机号已被注册'))
            } else {
              callback()
            }
          })
          .catch(() => {
            callback()
          })
      }
    }
    
    return {
      registerForm: {
        username: '',
        password: '',
        confirmPassword: '',
        email: '',
        phone: ''
      },
      rules: {
        username: [
          { required: true, trigger: 'blur', validator: validateUsername }
        ],
        password: [
          { required: true, message: '请输入密码', trigger: 'blur' },
          { min: 6, message: '密码不能少于6个字符', trigger: 'blur' }
        ],
        confirmPassword: [
          { required: true, message: '请确认密码', trigger: 'blur' },
          { validator: validateConfirmPassword, trigger: 'blur' }
        ],
        email: [
          { validator: validateEmail, trigger: 'blur' }
        ],
        phone: [
          { validator: validatePhone, trigger: 'blur' }
        ]
      },
      loading: false
    }
  },
  methods: {
    handleRegister() {
      this.$refs.registerForm.validate(valid => {
        if (valid) {
          this.loading = true
          const { username, password, email, phone } = this.registerForm
          this.$store.dispatch('register', { username, password, email, phone })
            .then(() => {
              this.loading = false
              this.$message({
                message: '注册成功，请登录',
                type: 'success'
              })
              this.$router.push('/login')
            })
            .catch(() => {
              this.loading = false
            })
        } else {
          return false
        }
      })
    }
  }
}
</script>

<style scoped>
.register-container {
  height: 100vh;
  display: flex;
  overflow: hidden;
}

.register-content {
  width: 40%;
  padding: 50px;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.register-header {
  margin-bottom: 30px;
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

.register-form {
  width: 100%;
  max-width: 350px;
  margin: 0 auto;
}

.register-button {
  width: 100%;
  margin-top: 10px;
  font-size: 16px;
  background-color: #ff6b6b;
  border-color: #ff6b6b;
}

.register-button:hover,
.register-button:focus {
  background-color: #ff8585;
  border-color: #ff8585;
}

.login-link-container {
  text-align: center;
  margin-top: 15px;
}

.login-link {
  color: #ff6b6b;
  text-decoration: none;
}

.login-link:hover {
  text-decoration: underline;
}

.register-bg {
  flex: 1;
  background: url('https://images.unsplash.com/photo-1543353071-087092ec393a?ixlib=rb-1.2.1&auto=format&fit=crop&w=1350&q=80') center center no-repeat;
  background-size: cover;
}

@media (max-width: 768px) {
  .register-container {
    flex-direction: column;
  }
  
  .register-content {
    width: 100%;
    padding: 30px 20px;
    order: 2;
  }
  
  .register-bg {
    height: 30vh;
    order: 1;
  }
}
</style> 