<template>
  <div class="tags-management">
    <el-card class="box-card">
      <div slot="header" class="clearfix">
        <span class="card-title">社区标签管理</span>
        <el-button style="float: right; padding: 3px 0" type="text" @click="refreshData">刷新数据</el-button>
      </div>

      <!-- 搜索和操作区域 -->
      <div class="filter-container">
        <el-input
          placeholder="搜索标签名称"
          v-model="searchQuery"
          class="search-input"
          clearable
          @keyup.enter.native="handleSearch"
          @clear="handleSearch">
          <el-button slot="append" icon="el-icon-search" @click="handleSearch"></el-button>
        </el-input>
        
        <el-select v-model="filterStatus" placeholder="标签状态" clearable @change="handleSearch" class="filter-item">
          <el-option label="全部" value=""></el-option>
          <el-option label="正常" value="1"></el-option>
          <el-option label="禁用" value="0"></el-option>
        </el-select>
        
        <el-button type="primary" icon="el-icon-plus" @click="showAddTagDialog">新增标签</el-button>
      </div>
      
      <!-- 数据表格 -->
      <el-table
        v-loading="loading"
        :data="tagsList"
        style="width: 100%"
        border
        row-key="id">
        <el-table-column prop="id" label="ID" width="80" sortable></el-table-column>
        <el-table-column prop="name" label="标签名称" min-width="150"></el-table-column>
        <el-table-column prop="use_count" label="使用次数" width="120" sortable></el-table-column>
        <el-table-column label="状态" width="100">
          <template slot-scope="scope">
            <el-tag :type="scope.row.status === 1 ? 'success' : 'danger'">
              {{ scope.row.status === 1 ? '正常' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="create_time" label="创建时间" width="180" sortable>
          <template slot-scope="scope">
            {{ scope.row.create_time | formatDate }}
          </template>
        </el-table-column>
        <el-table-column prop="update_time" label="更新时间" width="180" sortable>
          <template slot-scope="scope">
            {{ scope.row.update_time | formatDate }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="250" fixed="right">
          <template slot-scope="scope">
            <div class="button-group">
              <el-button size="mini" type="primary" @click="editTag(scope.row)" icon="el-icon-edit">编辑</el-button>
              <el-button 
                size="mini" 
                :type="scope.row.status === 1 ? 'warning' : 'success'" 
                @click="toggleStatus(scope.row)" 
                :icon="scope.row.status === 1 ? 'el-icon-close' : 'el-icon-check'">
                {{ scope.row.status === 1 ? '禁用' : '启用' }}
              </el-button>
              <el-button size="mini" type="danger" @click="deleteTag(scope.row)" icon="el-icon-delete">删除</el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>
      
      <!-- 分页 -->
      <div class="pagination-container">
        <el-pagination
          background
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
          :current-page="currentPage"
          :page-sizes="[10, 20, 30, 50]"
          :page-size="pageSize"
          layout="total, sizes, prev, pager, next, jumper"
          :total="total">
        </el-pagination>
      </div>
    </el-card>
    
    <!-- 添加/编辑标签对话框 -->
    <el-dialog :title="dialogType === 'add' ? '添加标签' : '编辑标签'" :visible.sync="dialogVisible" width="500px">
      <el-form :model="tagForm" :rules="tagRules" ref="tagForm" label-width="80px">
        <el-form-item label="标签名称" prop="name">
          <el-input v-model="tagForm.name" placeholder="请输入标签名称"></el-input>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="tagForm.status">
            <el-radio :label="1">正常</el-radio>
            <el-radio :label="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitTagForm" :loading="submitting">确定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { formatDate } from '@/utils/date'

export default {
  name: 'TagsManagement',
  data() {
    return {
      loading: false,
      tagsList: [],
      currentPage: 1,
      pageSize: 10,
      total: 0,
      searchQuery: '',
      filterStatus: '',
      dialogVisible: false,
      dialogType: 'add', // 'add' or 'edit'
      submitting: false,
      tagForm: {
        id: null,
        name: '',
        status: 1
      },
      tagRules: {
        name: [
          { required: true, message: '请输入标签名称', trigger: 'blur' },
          { min: 1, max: 50, message: '长度在 1 到 50 个字符', trigger: 'blur' }
        ],
        status: [
          { required: true, message: '请选择状态', trigger: 'change' }
        ]
      }
    }
  },
  filters: {
    formatDate(time) {
      if (!time) return ''
      return formatDate(new Date(time), 'yyyy-MM-dd HH:mm:ss')
    }
  },
  created() {
    this.fetchData()
  },
  methods: {
    fetchData() {
      this.loading = true
      
      // 构建查询参数
      const params = {
        page: this.currentPage,
        pageSize: this.pageSize,
        query: this.searchQuery || undefined,
        status: this.filterStatus || undefined
      }
      
      // 调用API获取标签列表
      this.$http.get('/api/admin/community/tags', { params })
        .then(res => {
          console.log('获取社区标签列表:', res)
          
          if (res.data && res.data.code === 200) {
            const data = res.data.data
            // 确保status是数字类型
            this.tagsList = (data.items || []).map(item => ({
              ...item,
              status: typeof item.status === 'string' ? parseInt(item.status) : item.status
            }))
            this.total = data.total || 0
          } else {
            this.$message.error('获取标签列表失败')
            this.mockTagsData() // 开发测试用
          }
          
          this.loading = false
        })
        .catch(err => {
          console.error('获取标签列表失败:', err)
          this.loading = false
          this.$message.error('获取标签列表失败，请稍后重试')
          
          // 模拟数据用于开发测试
          this.mockTagsData()
        })
    },
    
    // 模拟标签数据（仅供开发测试使用）
    mockTagsData() {
      this.tagsList = [
        { id: 1, name: '家常菜', use_count: 1, status: 1, create_time: '2025-08-23 12:33:05', update_time: '2025-08-23 12:33:05' },
        { id: 2, name: '烘焙', use_count: 1, status: 1, create_time: '2025-08-23 12:33:05', update_time: '2025-08-23 12:33:05' },
        { id: 3, name: '川菜', use_count: 1, status: 1, create_time: '2025-08-23 12:33:05', update_time: '2025-08-23 12:33:05' },
        { id: 4, name: '粤菜', use_count: 0, status: 1, create_time: '2025-08-23 12:33:05', update_time: '2025-08-23 12:33:05' },
        { id: 5, name: '快手菜', use_count: 1, status: 1, create_time: '2025-08-23 12:33:05', update_time: '2025-08-23 12:33:05' },
        { id: 6, name: '素食', use_count: 0, status: 1, create_time: '2025-08-23 12:33:05', update_time: '2025-08-23 12:33:05' },
        { id: 7, name: '早餐', use_count: 0, status: 1, create_time: '2025-08-23 12:33:05', update_time: '2025-08-23 12:33:05' },
        { id: 8, name: '午餐', use_count: 0, status: 1, create_time: '2025-08-23 12:33:05', update_time: '2025-08-23 12:33:05' },
        { id: 9, name: '晚餐', use_count: 0, status: 1, create_time: '2025-08-23 12:33:05', update_time: '2025-08-23 12:33:05' },
        { id: 10, name: '小吃', use_count: 0, status: 1, create_time: '2025-08-23 12:33:05', update_time: '2025-08-23 12:33:05' },
        { id: 11, name: '甜品', use_count: 1, status: 1, create_time: '2025-08-23 12:33:05', update_time: '2025-08-23 12:33:05' },
        { id: 12, name: '饮品', use_count: 0, status: 1, create_time: '2025-08-23 12:33:05', update_time: '2025-08-23 12:33:05' }
      ]
      
      this.total = 12 // 模拟总标签数
    },
    
    // 处理搜索
    handleSearch() {
      this.currentPage = 1
      this.fetchData()
    },
    
    // 刷新数据
    refreshData() {
      this.fetchData()
    },
    
    // 处理分页大小变化
    handleSizeChange(val) {
      this.pageSize = val
      this.fetchData()
    },
    
    // 处理页码变化
    handleCurrentChange(val) {
      this.currentPage = val
      this.fetchData()
    },
    
    // 显示添加标签对话框
    showAddTagDialog() {
      this.dialogType = 'add'
      this.tagForm = {
        id: null,
        name: '',
        status: 1
      }
      this.dialogVisible = true
      this.$nextTick(() => {
        this.$refs.tagForm && this.$refs.tagForm.clearValidate()
      })
    },
    
    // 显示编辑标签对话框
    editTag(tag) {
      this.dialogType = 'edit'
      this.tagForm = {
        id: tag.id,
        name: tag.name,
        status: tag.status
      }
      this.dialogVisible = true
      this.$nextTick(() => {
        this.$refs.tagForm && this.$refs.tagForm.clearValidate()
      })
    },
    
    // 提交标签表单
    submitTagForm() {
      this.$refs.tagForm.validate(valid => {
        if (valid) {
          this.submitting = true
          
          const isAdd = this.dialogType === 'add'
          const apiUrl = isAdd 
            ? '/api/admin/community/tags' 
            : `/api/admin/community/tags/${this.tagForm.id}`
          
          const method = isAdd ? 'post' : 'put'
          
          this.$http[method](apiUrl, this.tagForm)
            .then(res => {
              if (res.data && res.data.code === 200) {
                this.$message.success(isAdd ? '添加标签成功' : '更新标签成功')
                this.dialogVisible = false
                this.fetchData()
              } else {
                this.$message.error(isAdd ? '添加标签失败' : '更新标签失败')
              }
              this.submitting = false
            })
            .catch(err => {
              console.error(isAdd ? '添加标签失败:' : '更新标签失败:', err)
              this.$message.error(isAdd ? '添加标签失败，请稍后重试' : '更新标签失败，请稍后重试')
              this.submitting = false
              
              // 开发测试用
              if (isAdd) {
                this.tagsList.push({
                  id: this.tagsList.length + 1,
                  name: this.tagForm.name,
                  use_count: 0,
                  status: this.tagForm.status,
                  create_time: new Date().toISOString(),
                  update_time: new Date().toISOString()
                })
              } else {
                const index = this.tagsList.findIndex(t => t.id === this.tagForm.id)
                if (index !== -1) {
                  this.tagsList[index].name = this.tagForm.name
                  this.tagsList[index].status = this.tagForm.status
                  this.tagsList[index].update_time = new Date().toISOString()
                }
              }
              this.dialogVisible = false
            })
        }
      })
    },
    
    // 切换标签状态
    toggleStatus(tag) {
      const newStatus = tag.status === 1 ? 0 : 1
      const statusText = newStatus === 1 ? '启用' : '禁用'
      
      this.$confirm(`确定要${statusText}标签"${tag.name}"吗？`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        console.log(`准备${statusText}标签，ID: ${tag.id}, 当前状态: ${tag.status}, 新状态: ${newStatus}`)
        
        // 将status作为URL参数发送
        this.$http.put(`/api/admin/community/tags/${tag.id}/status?status=${newStatus}`)
          .then(res => {
            console.log('状态切换响应:', res)
            if (res.data && res.data.code === 200) {
              this.$message.success(`${statusText}成功`)
              // 立即更新本地状态
              this.$set(tag, 'status', newStatus)
              this.$set(tag, 'update_time', new Date().toISOString())
              // 强制刷新列表以确保数据同步
              this.fetchData()
            } else {
              const errorMsg = (res.data && res.data.message) || `${statusText}失败`
              this.$message.error(errorMsg)
            }
          })
          .catch(err => {
            console.error(`${statusText}标签失败:`, err)
            console.error('错误详情:', err.response)
            this.$message.error(`${statusText}失败，请稍后重试`)
          })
      }).catch(() => {})
    },
    
    // 删除标签
    deleteTag(tag) {
      // 如果标签已被使用，提示不能删除
      if (tag.use_count > 0) {
        this.$message.warning(`标签"${tag.name}"已被使用${tag.use_count}次，不能删除`)
        return
      }
      
      this.$confirm(`确定要删除标签"${tag.name}"吗？此操作不可恢复！`, '警告', {
        confirmButtonText: '确定删除',
        cancelButtonText: '取消',
        type: 'error'
      }).then(() => {
        this.$http.delete(`/api/admin/community/tags/${tag.id}`)
          .then(res => {
            if (res.data && res.data.code === 200) {
              this.$message.success('删除成功')
              this.fetchData() // 重新加载数据
            } else {
              this.$message.error('删除失败')
            }
          })
          .catch(err => {
            console.error('删除标签失败:', err)
            this.$message.error('删除失败，请稍后重试')
            
            // 开发测试用
            const index = this.tagsList.findIndex(t => t.id === tag.id)
            if (index !== -1) {
              this.tagsList.splice(index, 1)
              this.total--
            }
          })
      }).catch(() => {})
    }
  }
}
</script>

<style scoped>
.tags-management {
  padding: 20px;
}

.card-title {
  font-size: 18px;
  font-weight: bold;
}

.filter-container {
  margin-bottom: 20px;
  display: flex;
  flex-wrap: wrap;
  gap: 15px;
  align-items: center;
}

.search-input {
  width: 300px;
}

.filter-item {
  width: 150px;
}

.pagination-container {
  margin-top: 20px;
  text-align: right;
}

.button-group {
  display: flex;
  flex-wrap: wrap;
  gap: 5px;
}

.button-group .el-button {
  margin-left: 0;
  margin-right: 0;
}
</style> 