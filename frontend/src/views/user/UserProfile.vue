<template>
  <div class="user-profile-container">
    <el-card class="profile-card">
      <div slot="header" class="profile-header">
        <h2>个人中心</h2>
      </div>
      
      <div class="user-info-section">
        <div class="avatar-container">
          <el-avatar :size="100" :src="avatarUrl"></el-avatar>
          <el-button type="text" class="change-avatar-btn" @click="handleChangeAvatar">
            <i class="el-icon-camera"></i> 更换头像
          </el-button>
        </div>
        
        <div class="user-details">
          <el-form :model="userForm" label-width="80px" :rules="rules" ref="userForm">
            <el-form-item label="用户名" prop="username">
              <el-input v-model="userForm.username" :disabled="!isEditing"></el-input>
            </el-form-item>
            
            <el-form-item label="昵称" prop="nickname">
              <el-input v-model="userForm.nickname" :disabled="!isEditing"></el-input>
            </el-form-item>
            
            <el-form-item label="邮箱" prop="email">
              <el-input v-model="userForm.email" :disabled="!isEditing"></el-input>
            </el-form-item>
            
            <el-form-item label="个人简介" prop="bio">
              <el-input type="textarea" v-model="userForm.bio" :rows="4" :disabled="!isEditing"></el-input>
            </el-form-item>
            
            <el-form-item>
              <el-button type="primary" v-if="!isEditing" @click="startEditing">编辑资料</el-button>
              <template v-else>
                <el-button type="success" @click="saveUserInfo">保存</el-button>
                <el-button @click="cancelEditing">取消</el-button>
              </template>
            </el-form-item>
          </el-form>
        </div>
      </div>
      
      <el-divider></el-divider>
      
      <div class="account-section">
        <h3>账号安全</h3>
        <el-button type="primary" plain @click="showChangePasswordDialog">修改密码</el-button>
      </div>
    </el-card>
    
    <!-- 修改密码对话框 -->
    <el-dialog title="修改密码" :visible.sync="passwordDialogVisible" width="400px">
      <el-form :model="passwordForm" label-width="100px" :rules="passwordRules" ref="passwordForm">
        <el-form-item label="当前密码" prop="currentPassword">
          <el-input type="password" v-model="passwordForm.currentPassword" show-password></el-input>
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input type="password" v-model="passwordForm.newPassword" show-password></el-input>
        </el-form-item>
        <el-form-item label="确认新密码" prop="confirmPassword">
          <el-input type="password" v-model="passwordForm.confirmPassword" show-password></el-input>
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="passwordDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="changePassword">确认修改</el-button>
      </div>
    </el-dialog>
    
    <!-- 更换头像对话框 -->
    <el-dialog title="更换头像" :visible.sync="avatarDialogVisible" width="400px">
      <div class="avatar-upload-container">
        <p>请选择一张图片作为您的新头像</p>
        <el-upload
          class="avatar-uploader"
          action="#"
          :http-request="uploadAvatar"
          :show-file-list="false"
          :before-upload="beforeAvatarUpload">
          <img v-if="avatarPreview" :src="avatarPreview" class="avatar-preview">
          <i v-else class="el-icon-plus avatar-uploader-icon"></i>
        </el-upload>
      </div>
      <div slot="footer">
        <el-button @click="avatarDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveAvatar" :disabled="!avatarFile">保存头像</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { mapGetters } from 'vuex'

export default {
  name: 'UserProfile',
  data() {
    const validateConfirmPassword = (rule, value, callback) => {
      if (value !== this.passwordForm.newPassword) {
        callback(new Error('两次输入的密码不一致'));
      } else {
        callback();
      }
    };
    
    return {
      isEditing: false,
      defaultAvatar: 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png',
      userForm: {
        username: '',
        nickname: '',
        email: '',
        bio: ''
      },
      originalUserForm: {},
      rules: {
        username: [
          { required: true, message: '请输入用户名', trigger: 'blur' },
          { min: 3, max: 20, message: '长度在 3 到 20 个字符', trigger: 'blur' }
        ],
        email: [
          { required: true, message: '请输入邮箱地址', trigger: 'blur' },
          { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
        ]
      },
      passwordDialogVisible: false,
      passwordForm: {
        currentPassword: '',
        newPassword: '',
        confirmPassword: ''
      },
      passwordRules: {
        currentPassword: [
          { required: true, message: '请输入当前密码', trigger: 'blur' }
        ],
        newPassword: [
          { required: true, message: '请输入新密码', trigger: 'blur' },
          { min: 6, message: '密码长度不能小于6个字符', trigger: 'blur' }
        ],
        confirmPassword: [
          { required: true, message: '请确认新密码', trigger: 'blur' },
          { validator: validateConfirmPassword, trigger: 'blur' }
        ]
      },
      avatarDialogVisible: false,
      avatarFile: null,
      avatarPreview: ''
    }
  },
  computed: {
    ...mapGetters(['userInfo', 'token']),
    userId() {
      return this.$route.params.id === 'me' ? this.userInfo.id : this.$route.params.id;
    },
    avatarUrl() {
      // 如果没有头像,返回默认头像
      if (!this.userInfo || !this.userInfo.avatar) {
        return this.defaultAvatar;
      }
      
      const avatar = this.userInfo.avatar;
      
      // 如果已经是完整URL
      if (avatar.startsWith('http://') || avatar.startsWith('https://')) {
        return avatar;
      }
      
      // 如果是data URL
      if (avatar.startsWith('data:')) {
        return avatar;
      }
      
      // 如果是相对路径,添加服务器地址
      const serverUrl = process.env.NODE_ENV === 'development' 
        ? 'http://localhost:8086' 
        : window.location.origin;
      
      if (avatar.startsWith('/')) {
        return `${serverUrl}${avatar}`;
      }
      
      return `${serverUrl}/uploads/${avatar}`;
    }
  },
  created() {
    this.fetchUserData();
  },
  methods: {
    fetchUserData() {
      // 使用现有的用户数据填充表单
      this.userForm = {
        username: this.userInfo.username || '',
        nickname: this.userInfo.nickname || this.userInfo.username || '',
        email: this.userInfo.email || '',
        bio: this.userInfo.bio || ''
      };
      // 保存原始数据，以便取消编辑时恢复
      this.originalUserForm = JSON.parse(JSON.stringify(this.userForm));
    },
    startEditing() {
      this.isEditing = true;
    },
    cancelEditing() {
      this.userForm = JSON.parse(JSON.stringify(this.originalUserForm));
      this.isEditing = false;
    },
    saveUserInfo() {
      this.$refs.userForm.validate((valid) => {
        if (valid) {
          // 调用API保存用户信息
          this.$http.put(`/api/user/${this.userInfo.id}`, {
            id: this.userInfo.id,
            username: this.userForm.username,
            nickname: this.userForm.nickname,
            email: this.userForm.email,
            bio: this.userForm.bio
          })
            .then(res => {
              if (res.data && res.data.code === 200) {
                this.$message.success('保存成功');
                
                // 更新 Vuex 中的用户信息
                this.$store.commit('SET_USER_INFO', {
                  ...this.userInfo,
                  username: this.userForm.username,
                  nickname: this.userForm.nickname,
                  email: this.userForm.email,
                  bio: this.userForm.bio
                });
                
                // 强制刷新
                this.$forceUpdate();
                
                this.isEditing = false;
                this.originalUserForm = JSON.parse(JSON.stringify(this.userForm));
              } else {
                this.$message.error(res.data.message || '保存失败');
              }
            })
            .catch(() => {
              this.$message.error('保存失败，请稍后重试');
            });
        } else {
          return false;
        }
      });
    },
    showChangePasswordDialog() {
      this.passwordForm = {
        currentPassword: '',
        newPassword: '',
        confirmPassword: ''
      };
      this.passwordDialogVisible = true;
    },
    changePassword() {
      this.$refs.passwordForm.validate((valid) => {
        if (valid) {
          // 调用API修改密码
          this.$http.put(`/api/user/${this.userInfo.id}/password`, {
            oldPassword: this.passwordForm.currentPassword,
            newPassword: this.passwordForm.newPassword
          })
            .then(res => {
              if (res.data && res.data.code === 200) {
                this.$message.success('密码修改成功，请重新登录');
                this.passwordDialogVisible = false;
                
                // 清空密码表单
                this.passwordForm = {
                  currentPassword: '',
                  newPassword: '',
                  confirmPassword: ''
                };
                
                // 延迟跳转到登录页
                setTimeout(() => {
                  this.$store.dispatch('logout');
                  this.$router.push('/login');
                }, 1500);
              } else {
                this.$message.error(res.data.message || '密码修改失败');
              }
            })
            .catch(() => {
              this.$message.error('密码修改失败，请稍后重试');
            });
        } else {
          return false;
        }
      });
    },
    handleChangeAvatar() {
      this.avatarFile = null;
      this.avatarPreview = '';
      this.avatarDialogVisible = true;
    },
    beforeAvatarUpload(file) {
      const isImage = file.type.startsWith('image/');
      const isLt2M = file.size / 1024 / 1024 < 2;

      if (!isImage) {
        this.$message.error('上传头像图片只能是图片格式!');
        return false;
      }
      if (!isLt2M) {
        this.$message.error('上传头像图片大小不能超过 2MB!');
        return false;
      }
      
      this.avatarFile = file;
      
      // 生成本地预览
      const reader = new FileReader();
      reader.onload = (e) => {
        this.avatarPreview = e.target.result;
      };
      reader.readAsDataURL(file);
      
      return false; // 阻止自动上传
    },
    uploadAvatar() {
      // 这是一个空函数，因为我们使用自定义上传
    },
    saveAvatar() {
      if (!this.avatarFile) {
        this.$message.warning('请先选择头像图片');
        return;
      }
      
      // 上传头像到服务器
      const formData = new FormData();
      formData.append('file', this.avatarFile);
      
      let uploadedAvatarUrl = '';
      
      this.$http.post('/api/upload', formData, {
        headers: {
          'Content-Type': 'multipart/form-data'
        }
      })
        .then(res => {
          if (res.data && res.data.code === 200 && res.data.data) {
            uploadedAvatarUrl = res.data.data.url;
            
            // 更新用户头像
            return this.$http.put(`/api/user/${this.userInfo.id}`, {
              id: this.userInfo.id,
              username: this.userInfo.username,
              avatar: uploadedAvatarUrl
            });
          } else {
            throw new Error(res.data.message || '上传失败');
          }
        })
        .then(res => {
          if (res.data && res.data.code === 200) {
            this.$message.success('头像更换成功');
            
            // 更新 Vuex 中的用户信息
            this.$store.commit('SET_USER_INFO', {
              ...this.userInfo,
              avatar: uploadedAvatarUrl
            });
            
            // 强制刷新页面数据
            this.$forceUpdate();
            
            this.avatarDialogVisible = false;
            this.avatarFile = null;
            this.avatarPreview = '';
          } else {
            throw new Error(res.data.message || '更新头像失败');
          }
        })
        .catch(err => {
          this.$message.error(err.message || '更换头像失败，请稍后重试');
        });
    }
  }
}
</script>

<style scoped>
.user-profile-container {
  max-width: 900px;
  margin: 40px auto;
  padding: 0 20px;
  background: linear-gradient(135deg, #f5f7fa 0%, #f1f4f8 100%);
  min-height: calc(100vh - 200px);
}

.profile-card {
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  overflow: hidden;
}

.profile-header {
  background: linear-gradient(135deg, #ff6b6b 0%, #ff8e8e 100%);
  color: white;
  padding: 15px 20px;
  margin: -20px -20px 20px;
  border-radius: 8px 8px 0 0;
}

.profile-header h2 {
  margin: 0;
  font-size: 22px;
  font-weight: 600;
}

.user-info-section {
  display: flex;
  flex-wrap: wrap;
  margin-bottom: 30px;
}

.avatar-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-right: 40px;
  margin-bottom: 20px;
}

.change-avatar-btn {
  margin-top: 10px;
  font-size: 14px;
}

.user-details {
  flex: 1;
  min-width: 300px;
}

.account-section {
  margin: 20px 0;
}

.account-section h3 {
  font-size: 18px;
  margin-bottom: 20px;
  color: #606266;
}

.avatar-uploader {
  display: flex;
  justify-content: center;
  align-items: center;
  margin-top: 20px;
}

.avatar-uploader .el-upload {
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
}

.avatar-uploader .el-upload:hover {
  border-color: #ff6b6b;
}

.avatar-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 150px;
  height: 150px;
  line-height: 150px;
  text-align: center;
}

.avatar-preview {
  width: 150px;
  height: 150px;
  display: block;
  object-fit: cover;
}

.avatar-upload-container {
  text-align: center;
}
</style> 