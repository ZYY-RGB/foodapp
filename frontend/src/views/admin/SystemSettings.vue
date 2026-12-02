<template>
  <div class="system-settings">
    <!-- 页面标题 -->
    <div class="page-header">
      <h1>系统设置</h1>
      <p>系统信息监控、配置管理和运维操作</p>
    </div>
    
    <!-- 系统信息 -->
    <el-card shadow="hover" class="section-card">
      <div slot="header" class="card-header">
        <span><i class="el-icon-monitor"></i> 系统信息</span>
        <el-button size="small" type="primary" @click="loadSystemInfo" :loading="loading.systemInfo">
          <i class="el-icon-refresh"></i> 刷新
        </el-button>
      </div>
      
      <el-row :gutter="20" v-if="systemInfo">
        <el-col :span="8">
          <div class="info-item">
            <div class="info-label">系统版本</div>
            <div class="info-value">{{ systemInfo.version }}</div>
          </div>
        </el-col>
        <el-col :span="8">
          <div class="info-item">
            <div class="info-label">服务器名称</div>
            <div class="info-value">{{ systemInfo.serverName }}</div>
          </div>
        </el-col>
        <el-col :span="8">
          <div class="info-item">
            <div class="info-label">运行时间</div>
            <div class="info-value">{{ formatUptime(systemInfo.uptime) }}</div>
          </div>
        </el-col>
      </el-row>
      
      <el-row :gutter="20" style="margin-top: 20px;">
        <el-col :span="8">
          <div class="info-item">
            <div class="info-label">内存使用</div>
            <div class="info-value">
              {{ formatMemory(systemInfo.usedMemory) }} / {{ formatMemory(systemInfo.totalMemory) }}
              <el-progress 
                :percentage="getMemoryPercentage()" 
                :color="getMemoryColor()"
                style="margin-top: 5px;"
              ></el-progress>
            </div>
          </div>
        </el-col>
        <el-col :span="8">
          <div class="info-item">
            <div class="info-label">操作系统</div>
            <div class="info-value">{{ systemInfo.osName }} {{ systemInfo.osVersion }}</div>
          </div>
        </el-col>
        <el-col :span="8">
          <div class="info-item">
            <div class="info-label">Java版本</div>
            <div class="info-value">{{ systemInfo.javaVersion }}</div>
          </div>
        </el-col>
      </el-row>
    </el-card>

    <!-- 系统配置 -->
    <el-card shadow="hover" class="section-card">
      <div slot="header" class="card-header">
        <span><i class="el-icon-setting"></i> 系统配置</span>
        <el-button size="small" type="success" @click="loadConfigs" :loading="loading.configs">
          <i class="el-icon-refresh"></i> 刷新配置
        </el-button>
      </div>
      
      <el-tabs v-model="selectedCategory" @tab-click="handleTabClick">
        <el-tab-pane 
          v-for="category in configCategories" 
          :key="category"
          :label="getCategoryName(category)" 
          :name="category"
        >
          <el-table :data="filteredConfigs" style="width: 100%">
            <el-table-column prop="configKey" label="配置键" width="200"></el-table-column>
            <el-table-column prop="description" label="配置描述" min-width="200"></el-table-column>
            <el-table-column label="配置值" min-width="200">
              <template slot-scope="scope">
                <el-input 
                  v-model="scope.row.configValue" 
                  @change="updateConfig(scope.row.configKey, scope.row.configValue)"
                  size="small"
                ></el-input>
              </template>
            </el-table-column>
            <el-table-column prop="updateTime" label="更新时间" width="180"></el-table-column>
          </el-table>
        </el-tab-pane>
      </el-tabs>
    </el-card>

    <!-- 系统操作 -->
    <el-card shadow="hover" class="section-card">
      <div slot="header" class="card-header">
        <span><i class="el-icon-s-tools"></i> 系统操作</span>
      </div>
      
      <el-row :gutter="20">
        <el-col :span="6">
          <el-button 
            type="warning" 
            size="medium" 
            @click="clearCache" 
            :loading="loading.clearCache"
            style="width: 100%;"
          >
            <i class="el-icon-delete"></i> 清理缓存
          </el-button>
        </el-col>
        <el-col :span="6">
          <el-button 
            type="info" 
            size="medium" 
            @click="backupDatabase" 
            :loading="loading.backup"
            style="width: 100%;"
          >
            <i class="el-icon-download"></i> 数据库备份
          </el-button>
        </el-col>
        <el-col :span="6">
          <el-button 
            type="success" 
            size="medium" 
            @click="checkHealth" 
            :loading="loading.health"
            style="width: 100%;"
          >
            <i class="el-icon-circle-check"></i> 健康检查
          </el-button>
        </el-col>
        <el-col :span="6">
          <el-button 
            type="primary" 
            size="medium" 
            @click="getStatistics" 
            :loading="loading.statistics"
            style="width: 100%;"
          >
            <i class="el-icon-data-analysis"></i> 系统统计
          </el-button>
        </el-col>
      </el-row>
    </el-card>

    <!-- 系统日志 -->
    <el-card shadow="hover" class="section-card">
      <div slot="header" class="card-header">
        <span><i class="el-icon-document"></i> 系统日志</span>
        <div class="log-filters">
          <el-select v-model="logLevel" placeholder="日志级别" size="small" @change="loadLogs" clearable>
            <el-option label="DEBUG" value="DEBUG"></el-option>
            <el-option label="INFO" value="INFO"></el-option>
            <el-option label="WARN" value="WARN"></el-option>
            <el-option label="ERROR" value="ERROR"></el-option>
          </el-select>
          <el-select v-model="logModule" placeholder="模块" size="small" @change="loadLogs" clearable style="margin-left: 10px;">
            <el-option label="SYSTEM" value="SYSTEM"></el-option>
            <el-option label="USER" value="USER"></el-option>
            <el-option label="FOOD" value="FOOD"></el-option>
          </el-select>
          <el-button size="small" type="primary" @click="loadLogs" :loading="loading.logs" style="margin-left: 10px;">
            <i class="el-icon-refresh"></i> 刷新
          </el-button>
        </div>
      </div>
      
      <el-table :data="logs" style="width: 100%" max-height="400">
        <el-table-column prop="createTime" label="时间" width="180">
          <template slot-scope="scope">
            {{ formatDate(scope.row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="level" label="级别" width="80">
          <template slot-scope="scope">
            <el-tag :type="getLogLevelType(scope.row.level)" size="mini">
              {{ scope.row.level }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="module" label="模块" width="100">
          <template slot-scope="scope">
            <el-tag size="mini">{{ scope.row.module }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="message" label="消息" min-width="300"></el-table-column>
        <el-table-column prop="username" label="用户" width="100"></el-table-column>
        <el-table-column prop="ipAddress" label="IP地址" width="120"></el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script>
import axios from 'axios'

export default {
  name: 'SystemSettings',
  data() {
    return {
      systemInfo: null,
      configs: [],
      logs: [],
      selectedCategory: 'GENERAL',
      logLevel: '',
      logModule: '',
      configCategories: ['GENERAL', 'UPLOAD', 'CACHE', 'SECURITY', 'EMAIL'],
      loading: {
        systemInfo: false,
        configs: false,
        logs: false,
        clearCache: false,
        backup: false,
        health: false,
        statistics: false
      }
    }
  },
  computed: {
    filteredConfigs() {
      return this.configs.filter(config => 
        !this.selectedCategory || config.category === this.selectedCategory
      )
    }
  },
  mounted() {
    this.loadSystemInfo()
    this.loadConfigs()
    this.loadLogs()
  },
  methods: {
    async loadSystemInfo() {
      this.loading.systemInfo = true
      try {
        const response = await axios.get('/api/system/info')
        this.systemInfo = response.data.data
        this.$message.success('系统信息刷新成功')
      } catch (error) {
        this.$message.error('加载系统信息失败')
      } finally {
        this.loading.systemInfo = false
      }
    },
    
    async loadConfigs() {
      this.loading.configs = true
      try {
        const response = await axios.get('/api/system/configs')
        this.configs = response.data.data
        this.$message.success('配置信息刷新成功')
      } catch (error) {
        this.$message.error('加载系统配置失败')
      } finally {
        this.loading.configs = false
      }
    },
    
    async loadLogs() {
      this.loading.logs = true
      try {
        const params = {}
        if (this.logLevel) params.level = this.logLevel
        if (this.logModule) params.module = this.logModule
        params.limit = 50
        
        const response = await axios.get('/api/system/logs', { params })
        this.logs = response.data.data
        this.$message.success('日志刷新成功')
      } catch (error) {
        this.$message.error('加载系统日志失败')
      } finally {
        this.loading.logs = false
      }
    },
    
    async updateConfig(configKey, configValue) {
      try {
        await axios.put('/api/system/config', null, {
          params: { configKey, configValue }
        })
        this.$message.success('配置更新成功')
      } catch (error) {
        this.$message.error('更新配置失败')
      }
    },
    
    async clearCache() {
      this.loading.clearCache = true
      try {
        await axios.post('/api/system/cache/clear')
        this.$message.success('缓存清理成功')
      } catch (error) {
        this.$message.error('清理缓存失败')
      } finally {
        this.loading.clearCache = false
      }
    },
    
    async backupDatabase() {
      this.loading.backup = true
      try {
        const response = await axios.post('/api/system/database/backup')
        this.$message.success('数据库备份成功: ' + response.data.data)
      } catch (error) {
        this.$message.error('数据库备份失败')
      } finally {
        this.loading.backup = false
      }
    },
    
    async checkHealth() {
      this.loading.health = true
      try {
        const response = await axios.get('/api/system/health')
        const health = response.data.data
        
        this.$alert(`
          <div style="text-align: left;">
            <p><strong>系统状态:</strong> ${health.status}</p>
            <p><strong>数据库:</strong> ${health.database}</p>
            <p><strong>内存:</strong> ${health.memory} (${health.memoryUsage})</p>
            <p><strong>磁盘:</strong> ${health.disk} (${health.diskUsage})</p>
          </div>
        `, '系统健康检查', {
          dangerouslyUseHTMLString: true,
          type: health.status === 'UP' ? 'success' : 'warning'
        })
      } catch (error) {
        this.$message.error('健康检查失败')
      } finally {
        this.loading.health = false
      }
    },
    
    async getStatistics() {
      this.loading.statistics = true
      try {
        const response = await axios.get('/api/system/statistics')
        const stats = response.data.data
        
        this.$alert(`
          <div style="text-align: left;">
            <p><strong>用户总数:</strong> ${stats.totalUsers}</p>
            <p><strong>活跃用户:</strong> ${stats.activeUsers}</p>
            <p><strong>帖子总数:</strong> ${stats.totalPosts}</p>
            <p><strong>菜谱总数:</strong> ${stats.totalRecipes}</p>
            <p><strong>美食总数:</strong> ${stats.totalFoods}</p>
            <p><strong>日志总数:</strong> ${stats.totalLogs}</p>
          </div>
        `, '系统统计信息', {
          dangerouslyUseHTMLString: true,
          type: 'info'
        })
      } catch (error) {
        this.$message.error('获取统计信息失败')
      } finally {
        this.loading.statistics = false
      }
    },
    
    handleTabClick(tab) {
      this.selectedCategory = tab.name
    },
    
    getCategoryName(category) {
      const names = {
        'GENERAL': '常规设置',
        'UPLOAD': '上传设置',
        'CACHE': '缓存设置',
        'SECURITY': '安全设置',
        'EMAIL': '邮件设置'
      }
      return names[category] || category
    },
    
    getLogLevelType(level) {
      const types = {
        'DEBUG': '',
        'INFO': 'info',
        'WARN': 'warning',
        'ERROR': 'danger'
      }
      return types[level] || ''
    },
    
    getMemoryPercentage() {
      if (!this.systemInfo || !this.systemInfo.totalMemory || !this.systemInfo.usedMemory) {
        return 0
      }
      return Math.round((this.systemInfo.usedMemory / this.systemInfo.totalMemory) * 100)
    },
    
    getMemoryColor() {
      const percentage = this.getMemoryPercentage()
      if (percentage < 60) return '#67C23A'
      if (percentage < 80) return '#E6A23C'
      return '#F56C6C'
    },
    
    formatUptime(uptime) {
      if (!uptime) return '未知'
      const hours = Math.floor(uptime / (1000 * 60 * 60))
      const minutes = Math.floor((uptime % (1000 * 60 * 60)) / (1000 * 60))
      return `${hours}小时${minutes}分钟`
    },
    
    formatMemory(bytes) {
      if (!bytes) return '0 B'
      const sizes = ['B', 'KB', 'MB', 'GB']
      const i = Math.floor(Math.log(bytes) / Math.log(1024))
      return Math.round(bytes / Math.pow(1024, i) * 100) / 100 + ' ' + sizes[i]
    },
    
    formatDate(dateString) {
      if (!dateString) return ''
      return new Date(dateString).toLocaleString()
    }
  }
}
</script>

<style scoped>
.system-settings {
  padding: 0;
}

.page-header {
  margin-bottom: 20px;
  padding: 20px 0;
  border-bottom: 1px solid #e4e7ed;
}

.page-header h1 {
  margin: 0 0 8px 0;
  color: #303133;
  font-size: 24px;
  font-weight: 500;
}

.page-header p {
  margin: 0;
  color: #909399;
  font-size: 14px;
}

.section-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-weight: 500;
  color: #303133;
}

.card-header i {
  margin-right: 8px;
  color: #409eff;
}

.info-item {
  padding: 15px;
  background: #f8f9fa;
  border-radius: 6px;
  border: 1px solid #e4e7ed;
}

.info-label {
  font-size: 12px;
  color: #909399;
  margin-bottom: 8px;
  font-weight: 500;
}

.info-value {
  font-size: 16px;
  color: #303133;
  font-weight: 600;
}

.log-filters {
  display: flex;
  align-items: center;
}

/* Element UI 表格样式覆盖 */
.el-table {
  font-size: 14px;
}

.el-table th {
  background-color: #fafafa;
  color: #606266;
  font-weight: 500;
}

.el-table td {
  padding: 12px 0;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .system-settings {
    padding: 0 10px;
  }
  
  .page-header {
    padding: 15px 0;
  }
  
  .page-header h1 {
    font-size: 20px;
  }
  
  .card-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }
  
  .log-filters {
    flex-direction: column;
    align-items: stretch;
    gap: 10px;
  }
  
  .log-filters .el-select,
  .log-filters .el-button {
    width: 100%;
  }
}

/* 加载状态样式 */
.el-button.is-loading {
  pointer-events: none;
}

/* 进度条样式 */
.el-progress {
  margin-top: 5px;
}

.el-progress-bar__outer {
  height: 8px;
  border-radius: 4px;
}

.el-progress-bar__inner {
  border-radius: 4px;
}

/* 标签样式 */
.el-tag {
  border-radius: 4px;
}

/* 表格行高亮 */
.el-table__row:hover {
  background-color: #f5f7fa;
}

/* 卡片阴影效果 */
.el-card.is-hover-shadow:hover {
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.1);
}

/* 按钮组样式 */
.el-row .el-col {
  margin-bottom: 10px;
}

.el-row .el-col:last-child {
  margin-bottom: 0;
}

/* 标签页样式 */
.el-tabs__header {
  margin-bottom: 20px;
}

.el-tabs__item {
  font-weight: 500;
}

.el-tabs__item.is-active {
  color: #409eff;
  font-weight: 600;
}

/* 输入框样式 */
.el-input__inner {
  border-radius: 4px;
}

.el-input__inner:focus {
  border-color: #409eff;
  box-shadow: 0 0 0 2px rgba(64, 158, 255, 0.2);
}

/* 选择器样式 */
.el-select .el-input__inner {
  cursor: pointer;
}

/* 消息提示样式 */
.el-message {
  min-width: 300px;
}

/* 对话框样式 */
.el-message-box {
  border-radius: 8px;
}

.el-message-box__header {
  padding: 20px 20px 10px;
}

.el-message-box__content {
  padding: 10px 20px;
}

.el-message-box__btns {
  padding: 10px 20px 20px;
}
</style>
