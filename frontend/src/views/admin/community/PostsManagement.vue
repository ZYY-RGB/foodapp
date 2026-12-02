<template>
  <div class="posts-management">
    <el-card class="box-card">
      <div slot="header" class="clearfix">
        <span class="card-title">社区帖子管理</span>
        <el-button style="float: right; padding: 3px 0" type="text" @click="refreshData">刷新数据</el-button>
      </div>

      <!-- 搜索和筛选区域 -->
      <div class="filter-container">
        <el-input
          placeholder="搜索帖子标题或内容"
          v-model="searchQuery"
          class="search-input"
          clearable
          @keyup.enter.native="handleSearch"
          @clear="handleSearch">
          <el-button slot="append" icon="el-icon-search" @click="handleSearch"></el-button>
        </el-input>
        
        <el-select v-model="filterStatus" placeholder="帖子状态" clearable @change="handleSearch" class="filter-item">
          <el-option label="全部" value=""></el-option>
          <el-option label="正常" value="1"></el-option>
          <el-option label="已删除" value="0"></el-option>
        </el-select>
        
        <el-select v-model="filterTag" placeholder="帖子标签" clearable @change="handleSearch" class="filter-item">
          <el-option label="全部" value=""></el-option>
          <el-option v-for="tag in tagOptions" :key="tag.id" :label="tag.name" :value="tag.id"></el-option>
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
        :data="postsList"
        style="width: 100%"
        border
        row-key="id">
        <el-table-column prop="id" label="ID" width="60" sortable></el-table-column>
        <el-table-column prop="title" label="标题" min-width="200">
          <template slot-scope="scope">
            <el-tooltip :content="scope.row.title" placement="top" :disabled="scope.row.title.length < 20">
              <span>{{ scope.row.title | ellipsis(20) }}</span>
            </el-tooltip>
          </template>
        </el-table-column>
        <el-table-column label="内容" min-width="250">
          <template slot-scope="scope">
            <el-tooltip :content="scope.row.content" placement="top">
              <span>{{ scope.row.content | ellipsis(30) }}</span>
            </el-tooltip>
          </template>
        </el-table-column>
        <el-table-column label="作者" width="120">
          <template slot-scope="scope">
            <div class="author-info">
              <el-avatar :size="30" :src="scope.row.author.avatar || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'"></el-avatar>
              <span>{{ scope.row.author.username }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="标签" width="150">
          <template slot-scope="scope">
            <el-tag v-for="tag in scope.row.tags" :key="tag" size="mini" style="margin-right: 5px; margin-bottom: 5px;">{{ tag }}</el-tag>
            <span v-if="!scope.row.tags || scope.row.tags.length === 0">无标签</span>
          </template>
        </el-table-column>
        <el-table-column prop="view_count" label="浏览量" width="80" sortable></el-table-column>
        <el-table-column prop="like_count" label="点赞数" width="80" sortable></el-table-column>
        <el-table-column prop="comment_count" label="评论数" width="80" sortable></el-table-column>
        <el-table-column label="状态" width="80">
          <template slot-scope="scope">
            <el-tag :type="scope.row.status === 1 ? 'success' : 'danger'">
              {{ scope.row.status === 1 ? '正常' : '已删除' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="create_time" label="发布时间" width="160" sortable>
          <template slot-scope="scope">
            {{ scope.row.create_time | formatDate }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="250" fixed="right">
          <template slot-scope="scope">
            <div class="button-group">
              <el-button size="mini" type="primary" @click="viewPost(scope.row)" icon="el-icon-view">查看</el-button>
              <el-button 
                size="mini" 
                :type="scope.row.status === 1 ? 'warning' : 'success'" 
                @click="toggleStatus(scope.row)" 
                :icon="scope.row.status === 1 ? 'el-icon-close' : 'el-icon-check'">
                {{ scope.row.status === 1 ? '禁用' : '启用' }}
              </el-button>
              <el-button size="mini" type="danger" @click="deletePost(scope.row)" icon="el-icon-delete">删除</el-button>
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
    
    <!-- 帖子详情对话框 -->
    <el-dialog title="帖子详情" :visible.sync="dialogVisible" width="800px">
      <div v-if="currentPost" class="post-detail">
        <h2 class="post-title">{{ currentPost.title }}</h2>
        <div class="post-meta">
          <div class="author-info">
            <el-avatar :size="40" :src="currentPost.author.avatar || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'"></el-avatar>
            <div class="author-detail">
              <span class="author-name">{{ currentPost.author.username }}</span>
              <span class="post-time">{{ currentPost.create_time | formatDate }}</span>
            </div>
          </div>
          <div class="post-stats">
            <span><i class="el-icon-view"></i> {{ currentPost.view_count }}</span>
            <span><i class="el-icon-star-on"></i> {{ currentPost.like_count }}</span>
            <span><i class="el-icon-chat-line-square"></i> {{ currentPost.comment_count }}</span>
          </div>
        </div>
        
        <div class="post-content">{{ currentPost.content }}</div>
        
        <div class="post-images" v-if="currentPost.images && currentPost.images.length > 0">
          <el-image 
            v-for="(image, idx) in currentPost.images" 
            :key="idx"
            :src="getImageUrl(image)" 
            :preview-src-list="getPreviewList(currentPost.images)"
            fit="cover"
            class="post-image">
          </el-image>
        </div>
        
        <div class="post-tags" v-if="currentPost.tags && currentPost.tags.length > 0">
          <el-tag v-for="tag in currentPost.tags" :key="tag" size="small" effect="plain">{{ tag }}</el-tag>
        </div>
        
        <div class="comments-section" v-if="currentPost.comments && currentPost.comments.length > 0">
          <h3>评论列表</h3>
          <div class="comment-list">
            <div class="comment-item" v-for="comment in currentPost.comments" :key="comment.id">
              <el-avatar :size="32" :src="comment.author.avatar || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'"></el-avatar>
              <div class="comment-content">
                <div class="comment-author">{{ comment.author.username }}</div>
                <div class="comment-text">{{ comment.content }}</div>
                <div class="comment-footer">
                  <span class="comment-time">{{ comment.createdAt | formatDate }}</span>
                  <el-button type="text" size="mini" class="danger-button" @click="deleteComment(comment)">删除</el-button>
                </div>
              </div>
            </div>
          </div>
        </div>
        <div v-else class="no-comments">暂无评论</div>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { formatDate } from '@/utils/date'

export default {
  name: 'PostsManagement',
  data() {
    return {
      loading: false,
      postsList: [],
      currentPage: 1,
      pageSize: 10,
      total: 0,
      searchQuery: '',
      filterStatus: '',
      filterTag: '',
      dateRange: [],
      dialogVisible: false,
      currentPost: null,
      tagOptions: []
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
    this.fetchTags()
  },
  methods: {
    fetchData() {
      this.loading = true
      
      // 构建查询参数
      const params = {
        page: this.currentPage,
        pageSize: this.pageSize,
        query: this.searchQuery || undefined,
        status: this.filterStatus || undefined,
        tagId: this.filterTag || undefined,
        startDate: this.dateRange && this.dateRange[0] ? this.dateRange[0] : undefined,
        endDate: this.dateRange && this.dateRange[1] ? this.dateRange[1] : undefined
      }
      
      // 调用API获取帖子列表
      this.$http.get('/api/admin/community/posts', { params })
        .then(res => {
          console.log('获取社区帖子列表:', res)
          
          if (res.data && res.data.code === 200) {
            const data = res.data.data
            // 确保status是数字类型
            this.postsList = (data.items || []).map(item => ({
              ...item,
              status: typeof item.status === 'string' ? parseInt(item.status) : item.status
            }))
            this.total = data.total || 0
          } else {
            this.$message.error('获取帖子列表失败')
            this.mockPostsData() // 开发测试用
          }
          
          this.loading = false
        })
        .catch(err => {
          console.error('获取帖子列表失败:', err)
          this.loading = false
          this.$message.error('获取帖子列表失败，请稍后重试')
          
          // 模拟数据用于开发测试
          this.mockPostsData()
        })
    },
    
    fetchTags() {
      // 获取所有标签
      this.$http.get('/api/admin/community/tags')
        .then(res => {
          if (res.data && res.data.code === 200) {
            this.tagOptions = res.data.data || []
          } else {
            // 模拟数据
            this.tagOptions = [
              { id: 1, name: '家常菜' },
              { id: 2, name: '烘焙' },
              { id: 3, name: '川菜' },
              { id: 4, name: '粤菜' },
              { id: 5, name: '快手菜' },
              { id: 6, name: '素食' },
              { id: 11, name: '甜品' }
            ]
          }
        })
        .catch(() => {
          // 模拟数据
          this.tagOptions = [
            { id: 1, name: '家常菜' },
            { id: 2, name: '烘焙' },
            { id: 3, name: '川菜' },
            { id: 4, name: '粤菜' },
            { id: 5, name: '快手菜' },
            { id: 6, name: '素食' },
            { id: 11, name: '甜品' }
          ]
        })
    },
    
    // 模拟帖子数据（仅供开发测试使用）
    mockPostsData() {
      this.postsList = [
        {
          id: 1,
          title: '我的第一次面包制作经验',
          content: '今天第一次尝试自己做面包，虽然形状有点奇怪，但是味道还不错！想请教一下各位大神，怎样才能让面包更蓬松？',
          create_time: '2025-08-23 10:33:05',
          update_time: '2025-08-23 10:33:05',
          view_count: 56,
          like_count: 15,
          comment_count: 1,
          status: 1,
          tags: ['烘焙', '甜品', '新手'],
          author: {
            id: 1,
            username: '美食爱好者',
            avatar: 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'
          },
          images: [],
          comments: [
            {
              id: 1,
              content: '面包发酵时间要足够，烤箱预热也很重要！',
              createdAt: '2025-08-23 11:33:05',
              author: {
                id: 5,
                username: '烘焙达人',
                avatar: 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'
              }
            }
          ]
        },
        {
          id: 2,
          title: '分享一个超简单的红烧肉做法',
          content: '周末尝试了一个简化版的红烧肉做法，只需要5种食材就能完成，而且非常入味！有兴趣的朋友可以一起交流。\n\n需要的材料：\n- 五花肉500g\n- 生抽3勺\n- 老抽1勺\n- 冰糖少许\n- 八角一个\n\n做法：\n1. 将五花肉切成大小均匀的块。\n2. 冷水下锅，焯水去腥。\n3. 锅中放少量油，放入冰糖小火煮至融化呈金黄色。\n4. 放入焯好的五花肉翻炒上色。\n5. 加入生抽、老抽和八角，再加入没过肉的温水。\n6. 大火烧开后转小火慢炖1小时。\n7. 大火收汁即可。',
          create_time: '2025-08-22 12:33:05',
          update_time: '2025-08-22 12:33:05',
          view_count: 128,
          like_count: 41,
          comment_count: 2,
          status: 1,
          tags: ['家常菜', '川菜', '快手菜'],
          author: {
            id: 1,
            username: '美食爱好者',
            avatar: 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'
          },
          images: [],
          comments: [
            {
              id: 2,
              content: '看起来很美味！能分享具体的步骤吗？',
              createdAt: '2025-08-23 00:33:05',
              author: {
                id: 4,
                username: '美食探索者',
                avatar: 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'
              }
            },
            {
              id: 3,
              content: '我也想知道用了哪5种食材！',
              createdAt: '2025-08-23 06:33:05',
              author: {
                id: 5,
                username: '厨房新手',
                avatar: 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'
              }
            }
          ]
        }
      ]
      
      this.total = 2 // 模拟总帖子数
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
    
    // 查看帖子详情
    viewPost(post) {
      this.currentPost = post
      
      // 如果没有评论数据，尝试获取
      if (!post.comments || post.comments.length === 0) {
        this.$http.get(`/api/admin/community/posts/${post.id}/comments`)
          .then(res => {
            if (res.data && res.data.code === 200) {
              this.$set(this.currentPost, 'comments', res.data.data || [])
            }
          })
          .catch(err => {
            console.error('获取评论失败:', err)
          })
      }
      
      this.dialogVisible = true
    },
    
    // 切换帖子状态
    toggleStatus(post) {
      const newStatus = post.status === 1 ? 0 : 1
      const statusText = newStatus === 1 ? '启用' : '禁用'
      
      this.$confirm(`确定要${statusText}该帖子吗？`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        console.log(`准备${statusText}帖子，ID: ${post.id}, 当前状态: ${post.status}, 新状态: ${newStatus}`)
        
        // 将status作为URL参数发送
        this.$http.put(`/api/admin/community/posts/${post.id}/status?status=${newStatus}`)
          .then(res => {
            console.log('状态切换响应:', res)
            if (res.data && res.data.code === 200) {
              this.$message.success(`${statusText}成功`)
              // 立即更新本地状态
              this.$set(post, 'status', newStatus)
              // 强制刷新列表以确保数据同步
              this.fetchData()
            } else {
              const errorMsg = (res.data && res.data.message) || `${statusText}失败`
              this.$message.error(errorMsg)
            }
          })
          .catch(err => {
            console.error(`${statusText}帖子失败:`, err)
            console.error('错误详情:', err.response)
            this.$message.error(`${statusText}失败，请稍后重试`)
          })
      }).catch(() => {})
    },
    
    // 删除帖子
    deletePost(post) {
      this.$confirm('确定要永久删除该帖子吗？此操作不可恢复！', '警告', {
        confirmButtonText: '确定删除',
        cancelButtonText: '取消',
        type: 'error'
      }).then(() => {
        this.$http.delete(`/api/admin/community/posts/${post.id}`)
          .then(res => {
            if (res.data && res.data.code === 200) {
              this.$message.success('删除成功')
              this.fetchData() // 重新加载数据
            } else {
              this.$message.error('删除失败')
            }
          })
          .catch(err => {
            console.error('删除帖子失败:', err)
            this.$message.error('删除失败，请稍后重试')
          })
      }).catch(() => {})
    },
    
    // 删除评论
    deleteComment(comment) {
      this.$confirm('确定要删除该评论吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.$http.delete(`/api/admin/community/comments/${comment.id}`)
          .then(res => {
            if (res.data && res.data.code === 200) {
              this.$message.success('删除评论成功')
              
              // 从当前帖子的评论列表中移除
              if (this.currentPost && this.currentPost.comments) {
                const index = this.currentPost.comments.findIndex(c => c.id === comment.id)
                if (index !== -1) {
                  this.currentPost.comments.splice(index, 1)
                  
                  // 更新评论数
                  if (this.currentPost.comment_count > 0) {
                    this.currentPost.comment_count--
                  }
                }
              }
            } else {
              this.$message.error('删除评论失败')
            }
          })
          .catch(err => {
            console.error('删除评论失败:', err)
            this.$message.error('删除评论失败，请稍后重试')
          })
      }).catch(() => {})
    },
    
    // 获取图片URL
    getImageUrl(url) {
      if (!url) {
        return 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'
      }
      
      if (url.startsWith('http://') || url.startsWith('https://') || url.startsWith('data:')) {
        return url
      }
      
      const serverUrl = process.env.NODE_ENV === 'development' 
        ? 'http://localhost:8086' 
        : window.location.origin
        
      if (url.startsWith('/uploads/')) {
        return `${serverUrl}${url}`
      }
      
      return `${serverUrl}/uploads/${url}`
    },
    
    // 获取图片预览列表
    getPreviewList(images) {
      if (!images || !Array.isArray(images)) {
        return []
      }
      return images.map(image => this.getImageUrl(image))
    }
  }
}
</script>

<style scoped>
.posts-management {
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

.author-detail {
  margin-left: 10px;
  display: flex;
  flex-direction: column;
}

.author-name {
  font-weight: 600;
  font-size: 16px;
}

.post-time {
  font-size: 13px;
  color: #999;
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

.post-images {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-bottom: 20px;
}

.post-image {
  width: 120px;
  height: 120px;
  border-radius: 4px;
  object-fit: cover;
}

.post-tags {
  margin-bottom: 20px;
}

.post-tags .el-tag {
  margin-right: 8px;
  margin-bottom: 8px;
}

.comments-section {
  margin-top: 20px;
  padding-top: 15px;
  border-top: 1px solid #eee;
}

.comments-section h3 {
  margin-bottom: 15px;
  font-size: 18px;
  color: #333;
}

.comment-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.comment-item {
  display: flex;
  position: relative;
}

.comment-content {
  margin-left: 10px;
  flex: 1;
  background-color: #f9f9f9;
  border-radius: 8px;
  padding: 10px 15px;
  position: relative;
}

.comment-author {
  font-weight: 600;
  font-size: 14px;
  color: #333;
  margin-bottom: 5px;
}

.comment-text {
  font-size: 14px;
  color: #444;
  line-height: 1.5;
}

.comment-footer {
  display: flex;
  justify-content: space-between;
  margin-top: 5px;
  font-size: 12px;
}

.comment-time {
  color: #999;
}

.danger-button {
  color: #F56C6C;
}

.no-comments {
  color: #999;
  text-align: center;
  padding: 20px 0;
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