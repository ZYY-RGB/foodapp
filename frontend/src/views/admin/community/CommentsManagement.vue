<template>
  <div class="comments-management">
    <el-card class="box-card">
      <div slot="header" class="clearfix">
        <span class="card-title">社区评论管理</span>
        <el-button style="float: right; padding: 3px 0" type="text" @click="refreshData">刷新数据</el-button>
      </div>

      <!-- 搜索和筛选区域 -->
      <div class="filter-container">
        <el-input
          placeholder="搜索评论内容"
          v-model="searchQuery"
          class="search-input"
          clearable
          @keyup.enter.native="handleSearch"
          @clear="handleSearch">
          <el-button slot="append" icon="el-icon-search" @click="handleSearch"></el-button>
        </el-input>
        
        <el-select v-model="filterStatus" placeholder="评论状态" clearable @change="handleSearch" class="filter-item">
          <el-option label="全部" value=""></el-option>
          <el-option label="正常" value="1"></el-option>
          <el-option label="已删除" value="0"></el-option>
        </el-select>
        
        <el-date-picker
          v-model="dateRange"
          type="daterange"
          range-separator="至"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          value-format="yyyy-MM-dd"
          class="date-range"
          @change="handleSearch">
        </el-date-picker>
      </div>
      
      <!-- 数据表格 -->
      <el-table
        v-loading="loading"
        :data="commentsList"
        style="width: 100%"
        border
        row-key="id">
        <el-table-column prop="id" label="ID" width="60" sortable></el-table-column>
        <el-table-column label="评论内容" min-width="300">
          <template slot-scope="scope">
            <el-tooltip :content="scope.row.content" placement="top" :disabled="scope.row.content.length < 50">
              <span>{{ scope.row.content | ellipsis(50) }}</span>
            </el-tooltip>
          </template>
        </el-table-column>
        <el-table-column label="所属帖子" min-width="200">
          <template slot-scope="scope">
            <template v-if="scope.row.post">
              <el-tooltip :content="scope.row.post.title" placement="top" :disabled="!scope.row.post.title || scope.row.post.title.length < 20">
                <span class="post-link" @click="viewPost(scope.row.post)">{{ scope.row.post.title | ellipsis(20) }}</span>
              </el-tooltip>
            </template>
            <span v-else class="text-muted">帖子已删除</span>
          </template>
        </el-table-column>
        <el-table-column label="评论者" width="120">
          <template slot-scope="scope">
            <div class="author-info" v-if="scope.row.author">
              <el-avatar :size="30" :src="scope.row.author.avatar || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'"></el-avatar>
              <span>{{ scope.row.author.username }}</span>
            </div>
            <span v-else class="text-muted">未知用户</span>
          </template>
        </el-table-column>
        <el-table-column prop="like_count" label="点赞数" width="80" sortable></el-table-column>
        <el-table-column label="状态" width="80">
          <template slot-scope="scope">
            <el-tag :type="scope.row.status === 1 ? 'success' : 'danger'">
              {{ scope.row.status === 1 ? '正常' : '已删除' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="create_time" label="评论时间" width="160" sortable>
          <template slot-scope="scope">
            {{ scope.row.create_time | formatDate }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="230" fixed="right">
          <template slot-scope="scope">
            <div class="button-group">
              <el-button size="mini" type="primary" @click="viewComment(scope.row)" icon="el-icon-view">查看</el-button>
              <el-button size="mini" type="warning" @click="toggleStatus(scope.row)" :icon="scope.row.status === 1 ? 'el-icon-close' : 'el-icon-check'">
                {{ scope.row.status === 1 ? '禁用' : '启用' }}
              </el-button>
              <el-button size="mini" type="danger" @click="deleteComment(scope.row)" icon="el-icon-delete">删除</el-button>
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
    
    <!-- 评论详情对话框 -->
    <el-dialog title="评论详情" :visible.sync="dialogVisible" width="600px">
      <div v-if="currentComment" class="comment-detail">
        <div class="comment-meta">
          <div class="author-info" v-if="currentComment.author">
            <el-avatar :size="40" :src="currentComment.author.avatar || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'"></el-avatar>
            <div class="author-detail">
              <span class="author-name">{{ currentComment.author.username }}</span>
              <span class="comment-time">{{ currentComment.create_time | formatDate }}</span>
            </div>
          </div>
          <div v-else class="text-muted">未知用户</div>
        </div>
        
        <div class="comment-content">{{ currentComment.content }}</div>
        
        <div class="post-info" v-if="currentComment.post">
          <h4>所属帖子</h4>
          <div class="post-title">{{ currentComment.post.title }}</div>
          <div class="post-meta">
            <span v-if="currentComment.post.author">作者: {{ currentComment.post.author.username }}</span>
            <span>发布时间: {{ currentComment.post.create_time | formatDate }}</span>
          </div>
          <el-button size="small" type="primary" @click="viewPost(currentComment.post)">查看帖子</el-button>
        </div>
        <div v-else class="post-info">
          <h4>所属帖子</h4>
          <div class="text-muted">帖子已删除</div>
        </div>
        
        <div v-if="currentComment.parent_id" class="parent-comment">
          <h4>回复的评论</h4>
          <div class="parent-content">{{ currentComment.parent_content || '获取中...' }}</div>
          <div class="parent-author" v-if="currentComment.parent_author">
            <span>评论者: {{ currentComment.parent_author.username }}</span>
          </div>
        </div>
      </div>
    </el-dialog>
    
    <!-- 帖子详情对话框 -->
    <el-dialog title="帖子详情" :visible.sync="postDialogVisible" width="800px">
      <div v-if="currentPost" class="post-detail">
        <h2 class="post-title">{{ currentPost.title || '无标题' }}</h2>
        <div class="post-meta">
          <div class="author-info" v-if="currentPost.author">
            <el-avatar :size="40" :src="currentPost.author.avatar || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'"></el-avatar>
            <div class="author-detail">
              <span class="author-name">{{ currentPost.author.username }}</span>
              <span class="post-time">{{ currentPost.create_time | formatDate }}</span>
            </div>
          </div>
          <div v-else class="text-muted">未知作者</div>
          <div class="post-stats">
            <span><i class="el-icon-view"></i> {{ currentPost.view_count || 0 }}</span>
            <span><i class="el-icon-star-on"></i> {{ currentPost.like_count || 0 }}</span>
            <span><i class="el-icon-chat-line-square"></i> {{ currentPost.comment_count || 0 }}</span>
          </div>
        </div>
        
        <div class="post-content">{{ currentPost.content || '无内容' }}</div>
        
        <div class="post-tags" v-if="currentPost.tags && currentPost.tags.length > 0">
          <el-tag v-for="tag in currentPost.tags" :key="tag" size="small" effect="plain">{{ tag }}</el-tag>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { formatDate } from '@/utils/date'

export default {
  name: 'CommentsManagement',
  data() {
    return {
      loading: false,
      commentsList: [],
      currentPage: 1,
      pageSize: 10,
      total: 0,
      searchQuery: '',
      filterStatus: '',
      dateRange: [],
      dialogVisible: false,
      currentComment: null,
      postDialogVisible: false,
      currentPost: null
    }
  },
  filters: {
    formatDate(time) {
      if (!time) return ''
      return formatDate(new Date(time), 'yyyy-MM-dd HH:mm:ss')
    },
    ellipsis(value, limit) {
      if (!value) return ''
      if (value.length <= limit) return value
      return value.slice(0, limit) + '...'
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
        keyword: this.searchQuery || undefined,
        status: this.filterStatus === '' ? 'all' : (this.filterStatus === '1' ? 'normal' : 'deleted'),
        startDate: this.dateRange && this.dateRange[0] ? this.dateRange[0] : undefined,
        endDate: this.dateRange && this.dateRange[1] ? this.dateRange[1] : undefined
      }
      
      // 调用API获取评论列表
      this.$http.get('/api/admin/community/comments', { params })
        .then(res => {
          console.log('获取社区评论列表:', res)
          
          if (res.data && res.data.code === 200) {
            const data = res.data.data
            this.commentsList = data.items || data.list || []
            this.total = data.total || 0
            this.loading = false
          } else {
            this.$message.error('获取评论列表失败')
            this.loading = false
          }
        })
        .catch(err => {
          console.error('获取评论列表失败:', err)
          this.loading = false
          this.$message.error('获取评论列表失败，请稍后重试')
        })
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
    
    // 查看评论详情
    viewComment(comment) {
      console.log('查看评论:', comment)
      this.currentComment = comment
      
      // 如果是回复评论，尝试获取父评论信息
      if (comment.parent_id && (!comment.parent_content || !comment.parent_author)) {
        this.$http.get(`/api/admin/community/comments/${comment.parent_id}`)
          .then(res => {
            if (res.data && res.data.code === 200) {
              const parentComment = res.data.data
              this.$set(this.currentComment, 'parent_content', parentComment.content)
              this.$set(this.currentComment, 'parent_author', parentComment.author)
            }
          })
          .catch(err => {
            console.error('获取父评论失败:', err)
          })
      }
      
      this.dialogVisible = true
    },
    
    // 查看帖子详情
    viewPost(post) {
      // 如果是从评论详情点击查看帖子，先关闭评论详情对话框
      if (this.dialogVisible) {
        this.dialogVisible = false
      }
      
      // 获取完整的帖子信息
      this.$http.get(`/api/admin/community/posts/${post.id}`)
        .then(res => {
          if (res.data && res.data.code === 200) {
            this.currentPost = res.data.data
          } else {
            // 使用现有的简略信息
            this.currentPost = post
          }
          this.postDialogVisible = true
        })
        .catch(err => {
          console.error('获取帖子详情失败:', err)
          // 使用现有的简略信息
          this.currentPost = post
          this.postDialogVisible = true
        })
    },
    
    // 切换评论状态
    toggleStatus(comment) {
      console.log('切换状态:', comment)
      const newStatus = comment.status === 1 ? 0 : 1
      const statusText = newStatus === 1 ? '启用' : '禁用'
      
      this.$confirm(`确定要${statusText}该评论吗？`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        console.log(`准备${statusText}评论，ID: ${comment.id}, 新状态: ${newStatus}`)
        
        // 将status作为URL参数发送
        this.$http.put(`/api/admin/community/comments/${comment.id}/status?status=${newStatus}`)
          .then(res => {
            console.log('状态切换响应:', res)
            if (res.data && res.data.code === 200) {
              this.$message.success(`${statusText}成功`)
              comment.status = newStatus
              // 刷新列表以确保数据同步
              this.fetchData()
            } else {
              const errorMsg = (res.data && res.data.message) || `${statusText}失败`
              this.$message.error(errorMsg)
            }
          })
          .catch(err => {
            console.error(`${statusText}评论失败:`, err)
            console.error('错误详情:', err.response)
            this.$message.error(`${statusText}失败，请稍后重试`)
          })
      }).catch(() => {})
    },
    
    // 删除评论
    deleteComment(comment) {
      console.log('删除评论:', comment)
      this.$confirm('确定要永久删除该评论吗？此操作不可恢复！', '警告', {
        confirmButtonText: '确定删除',
        cancelButtonText: '取消',
        type: 'error'
      }).then(() => {
        this.$http.delete(`/api/admin/community/comments/${comment.id}`)
          .then(res => {
            if (res.data && res.data.code === 200) {
              this.$message.success('删除成功')
              this.fetchData() // 重新加载数据
            } else {
              this.$message.error('删除失败')
            }
          })
          .catch(err => {
            console.error('删除评论失败:', err)
            this.$message.error('删除失败，请稍后重试')
          })
      }).catch(() => {})
    }
  }
}
</script>

<style scoped>
.comments-management {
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
}

.search-input {
  width: 300px;
}

.filter-item {
  width: 150px;
}

.date-range {
  width: 350px;
}

.pagination-container {
  margin-top: 20px;
  text-align: right;
}

.author-info {
  display: flex;
  align-items: center;
}

.author-info span {
  margin-left: 8px;
}

.post-link {
  color: #409EFF;
  cursor: pointer;
}

.post-link:hover {
  text-decoration: underline;
}

/* 评论详情样式 */
.comment-detail {
  padding: 10px;
}

.comment-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.author-detail {
  margin-left: 10px;
  display: flex;
  flex-direction: column;
}

.author-name {
  font-weight: 600;
  font-size: 16px;
}

.comment-time {
  font-size: 13px;
  color: #999;
}

.comment-content {
  font-size: 16px;
  line-height: 1.8;
  padding: 15px;
  background-color: #f9f9f9;
  border-radius: 8px;
  margin-bottom: 20px;
}

.post-info {
  margin-top: 20px;
  padding: 15px;
  border: 1px solid #eee;
  border-radius: 8px;
}

.post-info h4 {
  margin-top: 0;
  margin-bottom: 10px;
  color: #333;
}

.post-title {
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 10px;
}

.post-meta {
  display: flex;
  justify-content: space-between;
  margin-bottom: 15px;
  font-size: 14px;
  color: #666;
}

.parent-comment {
  margin-top: 20px;
  padding: 15px;
  background-color: #f5f7fa;
  border-radius: 8px;
}

.parent-comment h4 {
  margin-top: 0;
  margin-bottom: 10px;
  color: #333;
}

.parent-content {
  font-size: 14px;
  color: #666;
  margin-bottom: 10px;
  padding: 10px;
  background-color: #fff;
  border-radius: 4px;
}

.parent-author {
  font-size: 13px;
  color: #999;
}

/* 帖子详情样式 */
.post-detail {
  padding: 10px;
}

.post-title {
  font-size: 22px;
  margin-bottom: 15px;
  color: #333;
}

.post-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 1px solid #eee;
}

.post-stats {
  display: flex;
  gap: 15px;
}

.post-stats span {
  color: #666;
}

.post-stats i {
  margin-right: 5px;
}

.post-content {
  font-size: 16px;
  line-height: 1.8;
  margin-bottom: 20px;
  white-space: pre-line;
}

.post-tags {
  margin-bottom: 20px;
}

.post-tags .el-tag {
  margin-right: 8px;
  margin-bottom: 8px;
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

.text-muted {
  color: #999;
  font-size: 13px;
}
</style> 