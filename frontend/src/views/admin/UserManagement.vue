<template>
  <div class="user-management">
    <div class="page-header">
      <div>
        <h2>用户管理</h2>
        <p class="page-description">管理平台用户，包括查看、编辑用户信息和设置管理员权限</p>
      </div>
      <el-button type="primary" icon="el-icon-plus" @click="handleAddUser">
        添加用户
      </el-button>
    </div>
    
    <!-- 调试面板 -->
    <el-collapse v-if="showDebugPanel">
      <el-collapse-item title="数据库调试面板" name="1">
        <div class="debug-panel">
          <el-alert
            v-if="apiError"
            :title="`API错误`"
            type="error"
            :closable="false"
            show-icon>
            <div style="white-space: pre-line">{{ apiError }}</div>
          </el-alert>
          
          <el-alert
            v-if="apiWarning"
            :title="`警告`"
            type="warning"
            :closable="false"
            show-icon>
            <div style="white-space: pre-line">{{ apiWarning }}</div>
          </el-alert>
          
          <div class="debug-actions">
            <el-button type="primary" @click="checkDatabase" size="small">检查数据库</el-button>
            <el-button type="warning" @click="executeSqlScript" size="small">执行SQL脚本</el-button>
            <el-button type="info" @click="testCustomEndpoint" size="small">测试自定义端点</el-button>
          </div>
          
          <div class="custom-api-test" v-if="showCustomApiTest">
            <h4>API端点测试工具</h4>
            <el-form :inline="true">
              <el-form-item label="API路径">
                <el-select v-model="customApiPath" placeholder="选择API路径" style="width: 220px;">
                  <el-option label="/api/admin/user/list" value="/api/admin/user/list"></el-option>
                  <el-option label="/api/user/list" value="/api/user/list"></el-option>
                  <el-option label="/api/admin/user/check-db" value="/api/admin/user/check-db"></el-option>
                  <el-option label="/api/user/check-db" value="/api/user/check-db"></el-option>
                  <el-option label="/api/system/init-db" value="/api/system/init-db"></el-option>
                  <el-option label="自定义路径" value="custom"></el-option>
                </el-select>
              </el-form-item>
              <el-form-item v-if="customApiPath === 'custom'">
                <el-input v-model="customApiPathInput" placeholder="输入API路径" style="width: 200px;"></el-input>
              </el-form-item>
              <el-form-item label="方法">
                <el-select v-model="customApiMethod" placeholder="选择方法">
                  <el-option label="GET" value="get"></el-option>
                  <el-option label="POST" value="post"></el-option>
                </el-select>
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="executeCustomApiTest">执行测试</el-button>
              </el-form-item>
            </el-form>
            
            <div v-if="customApiResult" class="api-result">
              <h4>API测试结果</h4>
              <pre>{{ customApiResult }}</pre>
            </div>
          </div>
          
          <div v-if="dbInfo" class="db-info">
            <h4>数据库信息</h4>
            <ul>
              <li>连接状态: <span :class="dbInfo.dbConnected ? 'success' : 'error'">{{ dbInfo.dbConnected ? '正常' : '失败' }}</span></li>
              <li>用户表: <span :class="dbInfo.userTableExists ? 'success' : 'error'">{{ dbInfo.userTableExists ? '存在' : '不存在' }}</span></li>
              <li v-if="dbInfo.userTableExists">记录数量: {{ dbInfo.userCount }}</li>
              <li>administrators列: <span :class="dbInfo.hasAdministratorsColumn ? 'success' : 'error'">{{ dbInfo.hasAdministratorsColumn ? '存在' : '不存在' }}</span></li>
              <li v-if="dbInfo.hasAdministratorsColumn">类型: {{ dbInfo.administratorsType }}</li>
            </ul>
            
            <div v-if="dbInfo.sampleUsers && dbInfo.sampleUsers.length > 0">
              <h4>样本数据:</h4>
              <pre>{{ JSON.stringify(dbInfo.sampleUsers, null, 2) }}</pre>
            </div>
          </div>
        </div>
      </el-collapse-item>
    </el-collapse>
    
    <el-card class="filter-container">
      <el-form :inline="true" :model="filterForm" class="filter-form">
        <el-form-item label="用户名">
          <el-input v-model="filterForm.username" placeholder="请输入用户名" clearable @keyup.enter.native="handleSearch"></el-input>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="filterForm.status" placeholder="请选择状态" clearable>
            <el-option label="激活" :value="1"></el-option>
            <el-option label="未激活" :value="0"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="角色">
          <el-select v-model="filterForm.role" placeholder="请选择角色" clearable>
            <el-option label="管理员" value="管理员"></el-option>
            <el-option label="普通用户" value="普通用户"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="el-icon-search" @click="handleSearch">搜索</el-button>
          <el-button plain @click="resetFilter">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>
    
    <el-card class="table-container">
      <div slot="header" class="table-header">
        <span>用户列表</span>
        <div class="header-operations">
          <el-button size="small" type="primary" plain icon="el-icon-refresh" @click="fetchUserList">刷新</el-button>
          <el-button size="small" type="success" plain icon="el-icon-user" @click="reloadCurrentUser">重新获取权限</el-button>
          <el-button size="small" type="info" plain icon="el-icon-s-tools" @click="testApi">测试API</el-button>
          <el-button size="small" type="warning" plain icon="el-icon-connection" @click="initDatabase">初始化数据库</el-button>
          <el-button size="small" type="danger" plain icon="el-icon-delete" @click="batchDelete" :disabled="selection.length === 0">批量删除</el-button>
          <el-button size="small" type="danger" plain icon="el-icon-refresh-right" @click="handleServerRestart">重启服务</el-button>
        </div>
      </div>
      
      <el-table
        v-loading="loading"
        :data="userList"
        border
        style="width: 100%"
        @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55"></el-table-column>
        <el-table-column prop="id" label="ID" width="60" sortable></el-table-column>
        <el-table-column label="头像" width="80">
          <template slot-scope="scope">
            <el-avatar :size="40" :src="scope.row.avatar ? scope.row.avatar : 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'"></el-avatar>
          </template>
        </el-table-column>
        <el-table-column prop="username" label="用户名" width="120" sortable></el-table-column>
        <el-table-column prop="email" label="邮箱" width="180"></el-table-column>
        <el-table-column prop="phone" label="电话" width="140"></el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template slot-scope="scope">
            <el-tag :type="scope.row.status === 1 ? 'success' : 'info'">
              {{ scope.row.status === 1 ? '激活' : '未激活' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="administrators" label="角色" width="120">
          <template slot-scope="scope">
            <el-tag :type="scope.row.administrators === '管理员' ? 'warning' : 'primary'">
              {{ scope.row.administrators || '普通用户' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="注册时间" width="170">
          <template slot-scope="scope">
            {{ scope.row.createTime ? scope.row.createTime : '-' }}
          </template>
        </el-table-column>
        <el-table-column label="操作" fixed="right" width="250">
          <template slot-scope="scope">
            <el-button size="mini" type="primary" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button 
              size="mini" 
              :type="scope.row.administrators === '管理员' ? 'danger' : 'warning'" 
              @click="toggleAdminStatus(scope.row)">
              {{ scope.row.administrators === '管理员' ? '取消管理员' : '设为管理员' }}
            </el-button>
            <el-button size="mini" type="danger" @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <div class="pagination-container">
        <el-pagination
          background
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
          :current-page="pagination.currentPage"
          :page-sizes="[10, 20, 30, 50]"
          :page-size="pagination.pageSize"
          layout="total, sizes, prev, pager, next, jumper"
          :total="pagination.total">
        </el-pagination>
      </div>
    </el-card>
    
    <!-- 添加/编辑用户对话框 -->
    <el-dialog :title="dialogTitle" :visible.sync="dialogVisible" width="500px">
      <el-form ref="userForm" :model="userForm" :rules="userRules" label-width="100px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="userForm.username" placeholder="请输入用户名"></el-input>
        </el-form-item>
        <el-form-item label="密码" prop="password" v-if="dialogType === 'add'">
          <el-input v-model="userForm.password" type="password" placeholder="请输入密码"></el-input>
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="userForm.email" placeholder="请输入邮箱"></el-input>
        </el-form-item>
        <el-form-item label="电话" prop="phone">
          <el-input v-model="userForm.phone" placeholder="请输入电话号码"></el-input>
        </el-form-item>
        <el-form-item label="状态">
          <el-switch
            v-model="userForm.status"
            :active-value="1"
            :inactive-value="0"
            active-text="激活"
            inactive-text="未激活">
          </el-switch>
        </el-form-item>
        <el-form-item label="角色">
          <el-radio-group v-model="userForm.administrators">
            <el-radio label="普通用户">普通用户</el-radio>
            <el-radio label="管理员">管理员</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="submitUserForm">确 定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
export default {
  name: 'UserManagement',
  data() {
    return {
      // 表格数据
      userList: [],
      loading: false,
      selection: [],
      
      // 调试信息
      showDebugPanel: true, // 默认显示调试面板
      apiError: null,
      apiWarning: null,
      dbInfo: null,
      
      // 筛选表单
      filterForm: {
        username: '',
        status: '',
        role: ''
      },
      
      // 分页
      pagination: {
        currentPage: 1,
        pageSize: 10,
        total: 0
      },
      
      // 对话框
      dialogVisible: false,
      dialogType: 'add', // add或edit
      
      // 表单
      userForm: {
        id: null,
        username: '',
        password: '',
        email: '',
        phone: '',
        avatar: '',
        status: 1,
        administrators: '普通用户'
      },
      
      // 表单验证规则
      userRules: {
        username: [
          { required: true, message: '请输入用户名', trigger: 'blur' },
          { min: 3, max: 20, message: '长度在 3 到 20 个字符', trigger: 'blur' }
        ],
        password: [
          { required: true, message: '请输入密码', trigger: 'blur' },
          { min: 6, max: 20, message: '长度在 6 到 20 个字符', trigger: 'blur' }
        ],
        email: [
          { required: true, message: '请输入邮箱', trigger: 'blur' },
          { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
        ],
        phone: [
          { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号码', trigger: 'blur' }
        ]
      },
      
      // 自定义API测试
      showCustomApiTest: false,
      customApiPath: '',
      customApiPathInput: '',
      customApiMethod: 'get',
      customApiResult: null
    }
  },
  computed: {
    dialogTitle() {
      return this.dialogType === 'add' ? '添加用户' : '编辑用户'
    }
  },
  created() {
    this.fetchUserList()
    // 检查URL中是否有初始化标志
    if (this.$route.query.init === 'true') {
      this.initDatabase()
    }
  },
  methods: {
    // 获取用户列表
    fetchUserList() {
      this.loading = true
      
      // 显示请求信息
      const apiUrl = '/api/admin/user/list'
      
      // 调用后端API获取用户列表 - 使用新的API路径
      this.$http.get(apiUrl)
        .then(response => {
          
          if (response && response.data && response.data.code === 200) {
            const allUsers = response.data.data || []
            this.pagination.total = allUsers.length
            
            // 在前端进行分页
            const start = (this.pagination.currentPage - 1) * this.pagination.pageSize
            const end = start + this.pagination.pageSize
            this.userList = allUsers.slice(start, end)
            
            // 检查是否有administrators字段
            if (allUsers.length > 0) {
              if (allUsers[0] && typeof allUsers[0].administrators === 'undefined') {
                // 自动尝试初始化数据库
                this.initDatabase()
              }
            }
          } else {
            const errorMsg = response && response.data && response.data.msg ? response.data.msg : '获取用户列表失败'
            this.$message.error(errorMsg)
            this.userList = []
            this.pagination.total = 0
            
            // 显示额外的调试信息
            this.apiError = `API请求失败: ${errorMsg}`
            if (response) {
              this.apiError += `\n状态码: ${response.status}`
              if (response.data) {
                this.apiError += `\n响应数据: ${JSON.stringify(response.data)}`
              }
            }
            this.showDebugPanel = true
          }
        })
        .catch(error => {
          
          // 提供详细的错误信息
          let errorMessage = '获取用户列表失败: '
          if (error) {
            if (error.response) {
              // 服务器返回错误
              errorMessage += `服务器返回 ${error.response.status} ${error.response.statusText}`
            } else if (error.request) {
              // 请求发出但没收到响应
              errorMessage += '无法连接到服务器，请检查后端是否运行'
            } else {
              // 请求设置触发的错误
              errorMessage += error.message || '未知错误'
            }
          } else {
            errorMessage += '未知错误'
          }
          
          this.$message.error(errorMessage)
          this.userList = []
          this.pagination.total = 0
          
          // 显示额外的调试信息
          this.apiError = errorMessage
          if (error && error.response) {
            this.apiError += `\n状态码: ${error.response.status}`
            if (error.response.data) {
              this.apiError += `\n响应数据: ${JSON.stringify(error.response.data)}`
            }
          }
          this.showDebugPanel = true
          
          // 尝试使用普通用户接口作为备用
          this.tryFallbackApi()
        })
        .finally(() => {
          this.loading = false
        })
    },
    
    // 尝试备用API
    tryFallbackApi() {
      this.$http.get('/api/user/list')
        .then(response => {
          if (response && response.data && response.data.code === 200) {
            const allUsers = response.data.data || []
            this.$message.info(`备用API成功获取 ${allUsers.length} 条用户记录`)
            this.apiWarning = `主API失败但备用API成功。考虑修改前端代码使用 /api/user/list 而非 /api/admin/user/list`
          }
        })
        .catch(() => {
          this.apiWarning = '备用API也失败，后端服务可能未正确启动或存在CORS问题'
        })
    },
    
    // 选择改变
    handleSelectionChange(val) {
      this.selection = val
    },
    
    // 分页大小改变
    handleSizeChange(val) {
      this.pagination.pageSize = val
      
      // 重新计算分页
      const start = (this.pagination.currentPage - 1) * this.pagination.pageSize
      const end = start + this.pagination.pageSize
      
      // 从当前筛选结果中重新获取分页
      this.$http.get('/api/admin/user/list')
        .then(response => {
          if (response && response.data && response.data.code === 200) {
            let filteredData = response.data.data || []
            
            // 应用当前的筛选条件
            if (this.filterForm.username) {
              const searchText = this.filterForm.username.toLowerCase()
              filteredData = filteredData.filter(user => 
                user.username && user.username.toLowerCase().includes(searchText)
              )
            }
            
            if (this.filterForm.status !== '') {
              filteredData = filteredData.filter(user => 
                user.status === this.filterForm.status
              )
            }
            
            if (this.filterForm.role) {
              filteredData = filteredData.filter(user => 
                user.administrators === this.filterForm.role
              )
            }
            
            this.pagination.total = filteredData.length
            this.userList = filteredData.slice(start, end)
          }
        })
        .catch((error) => {
          this.$message.error('更新分页失败: ' + (error && error.message ? error.message : '请检查网络连接'))
        })
    },
    
    // 当前页改变
    handleCurrentChange(val) {
      this.pagination.currentPage = val
      
      // 重新计算分页
      const start = (this.pagination.currentPage - 1) * this.pagination.pageSize
      const end = start + this.pagination.pageSize
      
      // 从当前筛选结果中重新获取分页
      this.$http.get('/api/admin/user/list')
        .then(response => {
          if (response && response.data && response.data.code === 200) {
            let filteredData = response.data.data || []
            
            // 应用当前的筛选条件
            if (this.filterForm.username) {
              const searchText = this.filterForm.username.toLowerCase()
              filteredData = filteredData.filter(user => 
                user.username && user.username.toLowerCase().includes(searchText)
              )
            }
            
            if (this.filterForm.status !== '') {
              filteredData = filteredData.filter(user => 
                user.status === this.filterForm.status
              )
            }
            
            if (this.filterForm.role) {
              filteredData = filteredData.filter(user => 
                user.administrators === this.filterForm.role
              )
            }
            
            this.pagination.total = filteredData.length
            this.userList = filteredData.slice(start, end)
          }
        })
        .catch((error) => {
          this.$message.error('更新当前页失败: ' + (error && error.message ? error.message : '请检查网络连接'))
        })
    },
    
    // 搜索
    handleSearch() {
      this.pagination.currentPage = 1
      this.applyFilters()
    },
    
    // 重置筛选
    resetFilter() {
      this.filterForm = {
        username: '',
        status: '',
        role: ''
      }
      this.pagination.currentPage = 1
      this.applyFilters()
    },
    
    // 应用筛选条件
    applyFilters() {
      this.loading = true
      
      // 获取所有用户数据
      this.$http.get('/api/admin/user/list')
        .then(response => {
          if (response && response.data && response.data.code === 200) {
            let filteredData = response.data.data || []
            
            // 筛选数据
            if (this.filterForm.username) {
              const searchText = this.filterForm.username.toLowerCase()
              filteredData = filteredData.filter(user => 
                user.username && user.username.toLowerCase().includes(searchText)
              )
            }
            
            if (this.filterForm.status !== '') {
              filteredData = filteredData.filter(user => 
                user.status === this.filterForm.status
              )
            }
            
            if (this.filterForm.role) {
              filteredData = filteredData.filter(user => 
                user.administrators === this.filterForm.role
              )
            }
            
            // 更新总数
            this.pagination.total = filteredData.length
            
            // 应用分页
            const start = (this.pagination.currentPage - 1) * this.pagination.pageSize
            const end = start + this.pagination.pageSize
            this.userList = filteredData.slice(start, end)
            
          } else {
            const errorMsg = response && response.data && response.data.msg ? response.data.msg : '获取用户列表失败'
            this.$message.error(errorMsg)
            this.userList = []
            this.pagination.total = 0
          }
        })
        .catch((error) => {
          this.$message.error('获取用户列表失败: ' + (error && error.message ? error.message : '请检查网络连接'))
          this.userList = []
          this.pagination.total = 0
        })
        .finally(() => {
          this.loading = false
        })
    },
    
    // 添加用户
    handleAddUser() {
      this.dialogType = 'add'
      this.resetUserForm()
      this.dialogVisible = true
    },
    
    // 编辑用户
    handleEdit(row) {
      this.dialogType = 'edit'
      this.userForm = { ...row }
      this.userForm.password = '' // 不显示密码
      this.dialogVisible = true
    },
    
    // 切换管理员状态
    toggleAdminStatus(row) {
      const isAdmin = row.administrators === '管理员'
      const newStatus = isAdmin ? '普通用户' : '管理员'
      
      this.$confirm(`确定要将用户 "${row.username}" ${isAdmin ? '取消' : '设为'}管理员吗?`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        // 调用真实API设置管理员状态
        this.$http.put(`/api/admin/user/${row.id}/set-admin`, null, {
          params: { isAdmin: !isAdmin }
        }).then(response => {
          if (response.data.code === 200) {
            row.administrators = newStatus
            this.$message({
              type: 'success',
              message: response.data.data || `已${isAdmin ? '取消' : '设为'}管理员!`
            })
          } else {
            this.$message.error(response.data.msg || '操作失败')
          }
        }).catch(() => {
          this.$message.error('操作失败，请稍后重试')
        })
      }).catch(() => {})
    },
    
    // 删除用户
    handleDelete(row) {
      this.$confirm(`确定要删除用户 "${row.username}" 吗?`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        // 调用真实API删除用户
        this.$http.delete(`/api/admin/user/${row.id}`)
          .then(response => {
            if (response.data.code === 200) {
              this.$message({
                type: 'success',
                message: response.data.data || '删除成功!'
              })
              // 刷新列表
              this.fetchUserList()
            } else {
              this.$message.error(response.data.msg || '删除失败')
            }
          }).catch(() => {
            this.$message.error('删除失败，请稍后重试')
          })
      }).catch(() => {})
    },
    
    // 批量删除
    batchDelete() {
      if (this.selection.length === 0) {
        return
      }
      
      this.$confirm(`确定要删除选中的 ${this.selection.length} 个用户吗?`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        // 获取选中用户的ID列表
        const userIds = this.selection.map(user => user.id)
        
        // 调用真实API批量删除
        this.$http.delete('/api/admin/user/batch', { data: userIds })
          .then(response => {
            if (response.data.code === 200) {
              this.$message({
                type: 'success',
                message: response.data.data || '批量删除成功!'
              })
              this.fetchUserList()
            } else {
              this.$message.error(response.data.msg || '批量删除失败')
            }
          }).catch(() => {
            this.$message.error('批量删除失败，请稍后重试')
          })
      }).catch(() => {})
    },
    
    // 重置表单
    resetUserForm() {
      this.userForm = {
        id: null,
        username: '',
        password: '',
        email: '',
        phone: '',
        avatar: '',
        status: 1,
        administrators: '普通用户'
      }
      
      if (this.$refs.userForm) {
        this.$refs.userForm.resetFields()
      }
    },
    
    // 提交表单
    submitUserForm() {
      this.$refs.userForm.validate(valid => {
        if (valid) {
          if (this.dialogType === 'add') {
            // 创建用户
            this.$http.post('/api/user/register', {
              username: this.userForm.username,
              password: this.userForm.password,
              email: this.userForm.email,
              phone: this.userForm.phone,
              administrators: this.userForm.administrators,
              status: this.userForm.status
            }).then(response => {
              if (response.data.code === 200) {
                this.$message({
                  type: 'success',
                  message: '添加用户成功!'
                })
                this.dialogVisible = false
                this.fetchUserList()
              } else {
                this.$message.error(response.data.msg || '添加用户失败')
              }
            }).catch(() => {
              this.$message.error('添加用户失败，请稍后重试')
            })
          } else {
            // 更新用户
            const userData = { ...this.userForm }
            // 如果密码为空，删除密码字段，避免更新密码
            if (!userData.password) {
              delete userData.password
            }
            
            this.$http.put(`/api/user/${userData.id}`, userData)
              .then(response => {
                if (response.data.code === 200) {
                  this.$message({
                    type: 'success',
                    message: '更新用户成功!'
                  })
                  this.dialogVisible = false
                  this.fetchUserList()
                } else {
                  this.$message.error(response.data.msg || '更新用户失败')
                }
              }).catch(() => {
                this.$message.error('更新用户失败，请稍后重试')
              })
          }
        } else {
          return false
        }
      })
    },
    
    // 测试API连接
    testApi() {
      this.$message.info('测试API连接中...')
      
      // 直接测试用户列表API
      this.$http.get('/api/admin/user/list')
        .then(response => {
          
          if (response && response.data && response.data.code === 200) {
            this.$message({
              type: 'success',
              message: `API连接正常，总共有 ${response.data.data ? response.data.data.length : 0} 条用户记录`
            })
          } else {
            const errorMsg = response && response.data && response.data.msg ? response.data.msg : 'API测试失败'
            this.$message.error(errorMsg)
          }
        })
        .catch(error => {
          this.$message.error(`API连接失败: ${error && error.message ? error.message : '网络连接问题'}，状态码: ${error && error.response ? error.response.status : '未知'}`)
          
          // 测试备用路径
          this.$http.get('/api/admin/user/check-db')
            .then(() => {
              this.$message.info('备用API连接成功，但主API失败')
            })
            .catch(() => {
              this.$message.error('所有API都无法连接，请检查后端服务')
            })
        })
    },
    
    // 初始化数据库
    initDatabase() {
      this.$confirm('确定要初始化数据库吗？这将添加administrators字段(如果不存在)，并确保管理员权限正确设置', '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.loading = true
        
        this.$http.post('/api/system/init-db')
          .then(response => {
            
            if (response.data.code === 200) {
              this.$message.success('数据库初始化成功')
              
              const result = response.data.data
              let message = ''
              
              if (result.adminColumnExists) {
                message += 'administrators列已存在\n'
              } else if (result.addColumn) {
                message += 'administrators列添加成功\n'
              } else {
                message += `administrators列添加失败: ${result.addColumnError || '未知错误'}\n`
              }
              
              message += `数据库中有 ${result.userCount || 0} 条用户记录\n`
              
              if (result.updateAdmin) {
                message += `已将ID为1的用户设为管理员，影响了 ${result.updatedRows} 行`
              }
              
              this.$alert(message, '初始化结果', {
                confirmButtonText: '确定',
                callback: () => {
                  // 重新加载用户列表
                  this.fetchUserList()
                  
                  // 重新加载当前用户权限
                  this.reloadCurrentUser()
                }
              })
            } else {
              this.$message.error(response.data.msg || '数据库初始化失败')
              
              // 尝试修复路径问题
              setTimeout(() => {
                this.$http.post('/system/init-db')
                  .then(fallbackResponse => {
                    if (fallbackResponse.data.code === 200) {
                      this.$message.success('使用备用路径初始化数据库成功')
                      this.fetchUserList()
                    } else {
                      this.$message.error('所有初始化尝试均失败，请检查后端日志')
                    }
                  })
                  .catch(() => {
                    this.$message.error('备用路径也无法访问，请确认后端服务是否正常运行')
                  })
              }, 1000)
            }
          })
          .catch(() => {
            this.$message.error('数据库初始化失败，尝试使用备用路径...')
            
            // 尝试备用路径
            this.$http.post('/system/init-db')
              .then(fallbackResponse => {
                if (fallbackResponse.data.code === 200) {
                  this.$message.success('使用备用路径初始化数据库成功')
                  this.fetchUserList()
                } else {
                  this.$message.error('所有初始化尝试均失败，请检查后端日志')
                }
              })
              .catch(() => {
                this.$message.error('备用路径也无法访问，请确认后端服务是否正常运行')
              })
          })
          .finally(() => {
            this.loading = false
          })
      }).catch(() => {})
    },
    
    // 直接检查数据库连接
    checkDatabase() {
      this.apiError = null
      this.apiWarning = null
      this.dbInfo = null
      
      this.$http.get('/api/admin/user/check-db')
        .then(response => {
          
          if (response.data.code === 200) {
            this.dbInfo = response.data.data
            
            if (!this.dbInfo.userTableExists) {
              this.apiWarning = 'user表不存在，需要执行SQL初始化脚本'
            } else if (this.dbInfo.userCount === 0) {
              this.apiWarning = 'user表中没有数据，需要添加测试数据'
            } else if (!this.dbInfo.hasAdministratorsColumn) {
              this.apiWarning = 'administrators列不存在，需要执行SQL初始化脚本'
            }
            
            // 如果一切正常且有数据，但之前的请求仍然失败
            if (this.dbInfo.dbConnected && 
                this.dbInfo.userTableExists && 
                this.dbInfo.userCount > 0 && 
                this.dbInfo.hasAdministratorsColumn && 
                this.userList.length === 0) {
              this.apiWarning = '数据库正常但API没有返回数据，请检查Mapper和Service层实现'
            }
          } else {
            this.apiError = response.data.msg || 'API测试失败'
          }
        })
        .catch((error) => {
          this.apiError = `数据库检查失败: ${error.message || '未知错误'}`
        })
    },
    
    // 执行SQL脚本
    executeSqlScript() {
      this.$confirm('确定要执行SQL初始化脚本吗？这将创建user表和测试数据', '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.$http.post('/api/system/init-db')
          .then(response => {
            if (response.data.code === 200) {
              this.$message.success('SQL脚本执行成功')
              this.checkDatabase()
              this.fetchUserList()
            } else {
              this.$message.error(response.data.msg || 'SQL脚本执行失败')
            }
          })
          .catch((error) => {
            this.$message.error(`SQL脚本执行失败: ${error.message || '未知错误'}`)
          })
      }).catch(() => {})
    },
    
    // 重新加载当前用户信息
    reloadCurrentUser() {
      const userId = this.$store.getters.userInfo.id
      if (!userId) {
        this.$message.warning('请先登录')
        return
      }
      
      this.$http.get(`/api/user/info/${userId}`)
        .then(response => {
          if (response.data.code === 200) {
            const userInfo = response.data.data
            
            // 使用获取到的信息更新store
            this.$store.commit('SET_USER_INFO', {
              id: userInfo.id,
              username: userInfo.username,
              avatar: userInfo.avatar,
              administrator: userInfo.administrators === "管理员"
            })
            
            this.$message.success(`用户信息已更新，当前角色: ${userInfo.administrators || '普通用户'}`)
          } else {
            this.$message.error(response.data.msg || '获取用户信息失败')
          }
        })
        .catch(() => {
          this.$message.error('获取用户信息失败，请检查网络连接')
        })
    },
    
    // 模拟服务器重启
    handleServerRestart() {
      this.$confirm('确定要向后端发送重启信号吗？这可能会导致短暂的服务中断', '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.loading = true
        this.$message.info('正在向后端发送重启信号...')
        
        // 尝试访问/actuator/restart端点（如果配置了）
        this.$http.post('/actuator/restart', {})
          .then(() => {
            this.$message.success('重启信号已发送')
            // 等待服务器重启完成
            setTimeout(() => {
              this.fetchUserList()
              this.loading = false
            }, 5000)
          })
          .catch(() => {
            // 如果重启失败，只显示信息
            this.$message.info('重启操作不可用，但我们会刷新数据')
            this.fetchUserList()
            this.loading = false
          })
      }).catch(() => {})
    },
    
    // 测试自定义端点
    testCustomEndpoint() {
      this.showCustomApiTest = true
    },
    
    // 执行自定义API测试
    executeCustomApiTest() {
      this.loading = true
      this.customApiResult = null
      
      const apiUrl = this.customApiPath === 'custom' ? this.customApiPathInput : this.customApiPath
      const method = this.customApiMethod
      
      this.$http.request({
        url: apiUrl,
        method: method,
        data: this.customApiPath === 'custom' ? {} : null
      }).then(response => {
        
        if (response && response.data && response.data.code === 200) {
          this.customApiResult = response.data.data
          this.$message({
            type: 'success',
            message: `API测试成功，响应数据: ${this.customApiResult}`
          })
        } else {
          const errorMsg = response && response.data && response.data.msg ? response.data.msg : 'API测试失败'
          this.$message.error(errorMsg)
        }
      }).catch((error) => {
        this.$message.error(`API测试失败: ${error && error.message ? error.message : '网络连接问题'}，状态码: ${error && error.response ? error.response.status : '未知'}`)
      }).finally(() => {
        this.loading = false
      })
    }
  }
}
</script>

<style scoped>
.user-management {
  padding: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-header h2 {
  margin: 0;
  font-size: 24px;
  color: #303133;
}

.page-description {
  margin: 8px 0 0 0;
  font-size: 14px;
  color: #909399;
}

.filter-container {
  margin-bottom: 20px;
}

.filter-form {
  display: flex;
  flex-wrap: wrap;
}

.table-container {
  margin-bottom: 20px;
}

.table-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.pagination-container {
  margin-top: 20px;
  text-align: right;
}

.el-tag {
  text-align: center;
}

@media (max-width: 1200px) {
  .el-form-item {
    margin-right: 10px;
  }
}

@media (max-width: 768px) {
  .page-header {
    flex-direction: column;
    align-items: flex-start;
  }
  
  .page-header .el-button {
    margin-top: 15px;
  }
}

.debug-panel {
  padding: 10px;
  background: #f8f8f8;
  border-radius: 4px;
  margin-bottom: 15px;
}

.db-info {
  margin-top: 15px;
  padding: 10px;
  background: #fff;
  border-radius: 4px;
  border: 1px solid #eee;
}

.db-info h4 {
  margin-top: 10px;
  margin-bottom: 10px;
  color: #303133;
  font-weight: bold;
}

.db-info ul {
  padding-left: 20px;
  margin: 10px 0;
}

.db-info pre {
  background: #f5f5f5;
  padding: 10px;
  border-radius: 4px;
  overflow: auto;
  max-height: 200px;
}

.success {
  color: #67c23a;
  font-weight: bold;
}

.error {
  color: #f56c6c;
  font-weight: bold;
}

.debug-actions {
  margin: 10px 0;
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.custom-api-test {
  margin-top: 15px;
  padding: 10px;
  background: #f8f8f8;
  border-radius: 4px;
  border: 1px dashed #ccc;
}

.api-result {
  margin-top: 10px;
  border: 1px solid #eee;
  padding: 10px;
  background: #fff;
  border-radius: 4px;
}

.api-result pre {
  background: #f5f5f5;
  padding: 10px;
  border-radius: 4px;
  overflow: auto;
  max-height: 300px;
  font-family: monospace;
}
</style> 