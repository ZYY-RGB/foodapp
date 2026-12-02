<template>
  <div class="community-container">
    <div class="community-header">
      <h1 class="page-title">美食社区</h1>
      <p class="page-description">在这里分享您的烹饪经验、食谱创意和美食照片</p>
    </div>

    <div class="action-bar">
      <el-button type="primary" @click="showPostForm = true" class="post-button">
        <i class="el-icon-edit"></i> 发布新帖子
      </el-button>
      <div class="filter-options">
        <el-radio-group v-model="currentFilter" size="medium" @change="filterPosts">
          <el-radio-button label="all">全部帖子</el-radio-button>
          <el-radio-button label="popular">热门帖子</el-radio-button>
          <el-radio-button label="latest">最新帖子</el-radio-button>
        </el-radio-group>
      </div>
    </div>

    <!-- 发布新帖表单对话框 -->
    <el-dialog title="发布新帖子" :visible.sync="showPostForm" width="650px">
      <el-form :model="newPost" :rules="postRules" ref="postForm" label-width="80px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="newPost.title" placeholder="请输入帖子标题"></el-input>
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <el-input type="textarea" v-model="newPost.content" rows="6" placeholder="分享您的美食故事、心得或问题..."></el-input>
        </el-form-item>
        <el-form-item label="标签">
          <el-select v-model="newPost.tags" multiple placeholder="选择或输入标签" allow-create filterable default-first-option>
            <el-option v-for="tag in commonTags" :key="tag" :label="tag" :value="tag"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="图片">
          <el-upload
            action="#"
            list-type="picture-card"
            :auto-upload="false"
            :limit="4"
            :file-list="uploadFileList"
            :on-change="handleImageChange"
            :on-remove="handleImageRemove"
            accept="image/*">
            <i class="el-icon-plus"></i>
          </el-upload>
          <p class="upload-tip">提示：最多可上传4张图片</p>
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="showPostForm = false">取消</el-button>
        <el-button type="primary" @click="submitPost" :loading="submitting">发布</el-button>
      </span>
    </el-dialog>

    <!-- 帖子列表 -->
    <div v-if="loading" class="loading-container">
      <el-skeleton :rows="10" animated />
    </div>
    
    <div v-else-if="posts.length === 0" class="empty-state">
      <i class="el-icon-chat-dot-square empty-icon"></i>
      <h3>暂无帖子</h3>
      <p>成为第一个发帖的人吧！</p>
    </div>

    <transition-group v-else name="post-list" tag="div" class="post-list">
      <div class="post-item" v-for="post in posts" :key="post.id">
        <div class="post-author">
          <el-avatar :size="45" :src="getAvatarUrl(post.author)"></el-avatar>
          <div class="author-info">
            <div class="author-name">{{ post.author.username }}</div>
            <div class="post-time">{{ formatTime(post.createdAt) }}</div>
          </div>
          <el-dropdown v-if="post.author.id === userInfo.id" trigger="click" @command="handleCommand">
            <span class="el-dropdown-link">
              <i class="el-icon-more"></i>
            </span>
            <el-dropdown-menu slot="dropdown">
              <el-dropdown-item :command="{type: 'edit', post: post}">编辑</el-dropdown-item>
              <el-dropdown-item :command="{type: 'delete', post: post}">删除</el-dropdown-item>
            </el-dropdown-menu>
          </el-dropdown>
        </div>
        
        <h3 class="post-title" @click="viewPostDetail">{{ post.title }}</h3>
        
        <div class="post-content">{{ post.content }}</div>
        
        <div class="post-images" v-if="post.images && post.images.length > 0">
          <el-image 
            v-for="(image, idx) in post.images" 
            :key="idx"
            :src="getImageUrl(image)" 
            :preview-src-list="getPreviewList(post.images)"
            fit="cover"
            @error="handleImageError"
            class="post-image">
            <div slot="error" class="image-slot">
              <i class="el-icon-picture-outline"></i>
            </div>
          </el-image>
        </div>
        
        <div class="post-tags" v-if="post.tags && post.tags.length > 0">
          <el-tag v-for="tag in post.tags" :key="tag" size="small" effect="plain">{{ tag }}</el-tag>
        </div>
        
        <div class="post-actions">
          <div class="action-item" @click="likePost(post)">
            <i :class="[post.liked ? 'el-icon-star-on' : 'el-icon-star-off', post.liked ? 'liked' : '']"></i>
            <span>{{ post.likes || 0 }}</span>
          </div>
          <div class="action-item" @click="showCommentInput(post)">
            <i class="el-icon-chat-line-square"></i>
            <span>{{ post.comments ? post.comments.length : 0 }}</span>
          </div>
          <div class="action-item" @click="sharePost(post)">
            <i class="el-icon-share"></i>
            <span>分享</span>
          </div>
        </div>
        
        <!-- 评论部分 -->
        <div class="comments-section" v-if="post.showComments">
          <div class="comment-list">
            <div class="comment-item" v-for="comment in post.comments" :key="comment.id">
              <el-avatar :size="32" :src="getAvatarUrl(comment.author)"></el-avatar>
              <div class="comment-content">
                <div class="comment-author">{{ comment.author.username }}</div>
                <div class="comment-text">{{ comment.content }}</div>
                <div class="comment-footer">
                  <span class="comment-time">{{ formatTime(comment.createdAt) }}</span>
                  <span class="reply-btn" @click="replyToComment(post, comment)">回复</span>
                </div>
              </div>
            </div>
          </div>
          
          <div class="comment-input">
            <el-avatar :size="32" :src="getAvatarUrl(userInfo)"></el-avatar>
            <el-input
              v-model="commentText"
              placeholder="添加评论..."
              @keyup.enter.native="submitComment(post)">
              <el-button slot="append" icon="el-icon-s-promotion" @click="submitComment(post)"></el-button>
            </el-input>
          </div>
        </div>
      </div>
    </transition-group>
    
    <!-- 分页 -->
    <div class="pagination-container" v-if="total > pageSize">
      <el-pagination
        background
        @current-change="handlePageChange"
        :current-page="currentPage"
        :page-size="pageSize"
        layout="prev, pager, next"
        :total="total">
      </el-pagination>
    </div>
  </div>
</template>

<script>
import { mapGetters } from 'vuex'

export default {
  name: 'Community',
  data() {
    return {
      posts: [],
      loading: true,
      currentFilter: 'all',
      currentPage: 1,
      pageSize: 10,
      total: 0,
      showPostForm: false,
      submitting: false,
      commentText: '',
      uploadFileList: [], // 上传文件列表
      newPost: {
        title: '',
        content: '',
        tags: [],
        images: []
      },
      postRules: {
        title: [
          { required: true, message: '请输入帖子标题', trigger: 'blur' },
          { min: 3, max: 100, message: '标题长度应在3到100个字符之间', trigger: 'blur' }
        ],
        content: [
          { required: true, message: '请输入帖子内容', trigger: 'blur' },
          { min: 10, max: 2000, message: '内容长度应在10到2000个字符之间', trigger: 'blur' }
        ]
      },
      commonTags: ['家常菜', '烘焙', '川菜', '粤菜', '快手菜', '素食', '早餐', '午餐', '晚餐', '小吃', '甜品', '饮品']
    }
  },
  computed: {
    ...mapGetters(['userInfo'])
  },
  created() {
    this.fetchPosts();
  },
  methods: {
    fetchPosts() {
      this.loading = true;
      
      // 调用API获取帖子列表
      this.$http.get('/api/community/posts', {
        params: {
          page: this.currentPage,
          pageSize: this.pageSize,
          filter: this.currentFilter
        }
      })
        .then(res => {
          
          if (res.data && res.data.code === 200) {
            const data = res.data.data;
            this.posts = data.items || [];
            this.total = data.total || 0;
          } else {
            this.posts = [];
            this.total = 0;
            this.$message.error('获取帖子列表失败');
          }
          
          this.loading = false;
        })
        .catch(() => {
          this.loading = false;
          this.$message.error('获取帖子列表失败，请稍后重试');
          
          // 模拟数据用于开发测试
          this.mockPostsData();
        });
    },
    
    // 模拟帖子数据（仅供开发测试使用）
    mockPostsData() {
      this.posts = [
        {
          id: 1,
          title: '我的第一次面包制作经验',
          content: '今天第一次尝试自己做面包，虽然形状有点奇怪，但是味道还不错！想请教一下各位大神，怎样才能让面包更蓬松？',
          createdAt: new Date(Date.now() - 3600000 * 2),
          images: [
            'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'
          ],
          tags: ['烘焙', '面包', '新手'],
          author: {
            id: 1,
            username: '美食爱好者',
            avatar: 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'
          },
          likes: 15,
          liked: false,
          comments: [
            {
              id: 1,
              content: '面包发酵时间要足够，烤箱预热也很重要！',
              createdAt: new Date(Date.now() - 3600000),
              author: {
                id: 2,
                username: '烘焙达人',
                avatar: 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'
              }
            }
          ],
          showComments: false
        },
        {
          id: 2,
          title: '分享一个超简单的红烧肉做法',
          content: '周末尝试了一个简化版的红烧肉做法，只需要5种食材就能完成，而且非常入味！有兴趣的朋友可以一起交流。',
          createdAt: new Date(Date.now() - 3600000 * 24),
          images: [
            'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png',
            'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'
          ],
          tags: ['红烧肉', '家常菜', '快手菜'],
          author: {
            id: 3,
            username: '家常菜专家',
            avatar: 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'
          },
          likes: 42,
          liked: true,
          comments: [
            {
              id: 2,
              content: '看起来很美味！能分享具体的步骤吗？',
              createdAt: new Date(Date.now() - 3600000 * 12),
              author: {
                id: 4,
                username: '美食探索者',
                avatar: 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'
              }
            },
            {
              id: 3,
              content: '我也想知道用了哪5种食材！',
              createdAt: new Date(Date.now() - 3600000 * 6),
              author: {
                id: 5,
                username: '厨房新手',
                avatar: 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'
              }
            }
          ],
          showComments: false
        }
      ];
      
      this.total = 24; // 模拟总帖子数
    },
    
    formatTime(date) {
      if (!date) return '';
      
      const now = new Date();
      const diff = now - new Date(date);
      
      // 小于1小时
      if (diff < 3600000) {
        return `${Math.floor(diff / 60000)}分钟前`;
      }
      // 小于24小时
      else if (diff < 86400000) {
        return `${Math.floor(diff / 3600000)}小时前`;
      }
      // 小于30天
      else if (diff < 2592000000) {
        return `${Math.floor(diff / 86400000)}天前`;
      }
      else {
        const year = date.getFullYear();
        const month = String(date.getMonth() + 1).padStart(2, '0');
        const day = String(date.getDate()).padStart(2, '0');
        return `${year}-${month}-${day}`;
      }
    },
    
    handlePageChange(page) {
      this.currentPage = page;
      this.fetchPosts();
      // 回到顶部
      window.scrollTo(0, 0);
    },
    
    filterPosts(filter) {
      this.currentFilter = filter;
      this.currentPage = 1;
      this.fetchPosts();
    },
    
    showCommentInput(post) {
      // 切换评论区显示状态
      this.$set(post, 'showComments', !post.showComments);
      
      if (post.showComments && (!post.comments || post.comments.length === 0)) {
        // 获取评论数据
        this.$http.get(`/api/community/posts/${post.id}`)
          .then(res => {
            if (res.data && res.data.code === 200 && res.data.data) {
              // 设置评论
              this.$set(post, 'comments', res.data.data.comments || []);
            }
          })
          .catch(() => {
            this.$message.error('获取评论失败，请稍后重试');
          });
      }
    },
    
    submitComment(post) {
      if (!this.commentText.trim()) {
        this.$message({
          message: '评论内容不能为空',
          type: 'warning'
        });
        return;
      }
      
      // 调用API提交评论
      this.$http.post(`/api/community/posts/${post.id}/comments`, {
        content: this.commentText
      })
        .then(res => {
          
          if (res.data && res.data.code === 200) {
            this.$message({
              message: '评论发布成功',
              type: 'success'
            });
            
            // 刷新评论列表
            this.showCommentInput(post);
            
            // 清空评论框
            this.commentText = '';
          } else {
            this.$message.error(res.data.message || '评论失败');
          }
        })
        .catch(() => {
          this.$message.error('评论失败，请稍后重试');
        });
    },
    
    likePost(post) {
      // 切换点赞状态
      const isLiked = !post.liked;
      
      // 调用API
      this.$http.post(`/api/community/posts/${post.id}/like`, {
        liked: isLiked
      })
        .then(res => {
          
          if (res.data && res.data.code === 200) {
            // 更新UI
            this.$set(post, 'liked', isLiked);
            this.$set(post, 'likes', isLiked ? (post.likes + 1) : (post.likes - 1));
            
            this.$message({
              message: isLiked ? '点赞成功' : '已取消点赞',
              type: 'success'
            });
          } else {
            this.$message.error(res.data.message || '操作失败');
          }
        })
        .catch(() => {
          this.$message.error('操作失败，请稍后重试');
        });
    },
    
    sharePost() {
      // 实现分享功能
      this.$message({
        message: '分享功能正在开发中，敬请期待！',
        type: 'info'
      });
    },
    
    handleCommand({type, post}) {
      if (type === 'edit') {
        this.editPost(post);
      } else if (type === 'delete') {
        this.deletePost(post);
      }
    },
    
    editPost() {
      this.$message({
        message: '编辑功能正在开发中，敬请期待！',
        type: 'info'
      });
    },
    
    deletePost(post) {
      this.$confirm('确定要删除这篇帖子吗？此操作不可逆', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        // 调用API删除帖子
        this.$http.delete(`/api/community/posts/${post.id}`)
          .then(res => {
            
            if (res.data && res.data.code === 200) {
              // 从列表中移除
              const index = this.posts.findIndex(p => p.id === post.id);
              if (index !== -1) {
                this.posts.splice(index, 1);
              }
              
              this.$message({
                type: 'success',
                message: '删除成功!'
              });
            } else {
              this.$message.error(res.data.message || '删除失败');
            }
          })
          .catch(() => {
            this.$message.error('删除失败，请稍后重试');
          });
      }).catch(() => {});
    },
    
    replyToComment(post, comment) {
      this.commentText = `@${comment.author.username} `;
      // 聚焦到评论输入框
      this.$nextTick(() => {
        document.querySelector('.comment-input .el-input__inner').focus();
      });
    },
    
    // 处理图片上传
    handleImageChange(file) {
      const isLt2M = file.size / 1024 / 1024 < 2;
      
      if (!isLt2M) {
        this.$message.error('图片大小不能超过2MB!');
        // 从文件列表中移除
        const index = this.uploadFileList.findIndex(f => f.uid === file.uid);
        if (index !== -1) {
          this.uploadFileList.splice(index, 1);
        }
        return false;
      }
      
      // 添加到文件列表
      if (!this.uploadFileList.find(f => f.uid === file.uid)) {
        this.uploadFileList.push(file);
      }
      
      // 先生成本地预览
      const reader = new FileReader();
      reader.onload = (e) => {
        const previewUrl = e.target.result;
        // 设置预览URL
        file.url = previewUrl;
        
        // 更新文件列表中的URL
        const fileInList = this.uploadFileList.find(f => f.uid === file.uid);
        if (fileInList) {
          fileInList.url = previewUrl;
        }
      };
      reader.readAsDataURL(file.raw);
      
      // 上传图片到服务器
      const formData = new FormData();
      formData.append('file', file.raw);
      
      this.$http.post('/api/upload', formData, {
        headers: {
          'Content-Type': 'multipart/form-data'
        }
      })
        .then(res => {
          if (res.data && res.data.code === 200 && res.data.data) {
            // 添加上传成功的图片URL到列表
            const imageUrl = res.data.data.url;
            
            // 存储服务器返回的URL
            this.newPost.images.push(imageUrl);
            
            // 更新文件的URL为服务器URL
            const serverUrl = this.getImageUrl(imageUrl);
            file.url = serverUrl;
            
            // 更新文件列表中的URL
            const fileInList = this.uploadFileList.find(f => f.uid === file.uid);
            if (fileInList) {
              fileInList.url = serverUrl;
            }
            
            this.$message.success('图片上传成功');
          } else {
            this.$message.error(res.data.message || '上传失败');
            // 上传失败时,使用本地预览URL
            if (file.url) {
              this.newPost.images.push(file.url);
            }
          }
        })
        .catch(() => {
          // 上传失败时,使用本地预览URL
          if (file.url) {
            this.newPost.images.push(file.url);
          }
          this.$message.warning('图片将使用本地预览,发布后可能无法显示');
        });
      
      return true;
    },
    
    handleImageRemove(file) {
      // 从文件列表中移除
      const fileIndex = this.uploadFileList.findIndex(f => f.uid === file.uid);
      if (fileIndex !== -1) {
        this.uploadFileList.splice(fileIndex, 1);
      }
      
      // 从images数组中移除对应的URL
      const urlToRemove = file.url;
      const index = this.newPost.images.findIndex(img => 
        img === urlToRemove || this.getImageUrl(img) === urlToRemove
      );
      if (index !== -1) {
        this.newPost.images.splice(index, 1);
      }
    },

    handleImageError(e) {
      // 可以在这里处理图片加载失败的情况，例如显示一个默认图片或提示
      e.target.src = 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'; // 示例：替换为默认图片
    },
    
    submitPost() {
      this.$refs.postForm.validate((valid) => {
        if (valid) {
          this.submitting = true;
          
          // 获取当前登录用户信息
          const userInfo = this.userInfo;
          if (!userInfo || !userInfo.id) {
            this.$message.warning('请先登录后再发布帖子');
            this.$router.push('/login');
            this.submitting = false;
            return;
          }
          
          // 确保数据格式正确,包含用户ID
          const postData = {
            userId: userInfo.id,
            title: this.newPost.title,
            content: this.newPost.content,
            tags: this.newPost.tags || [],
            images: this.newPost.images || []
          };
          
          // 调用API发布帖子
          this.$http.post('/api/community/posts', postData)
            .then(res => {
              
              if (res.data && res.data.code === 200) {
                this.$message({
                  message: '帖子发布成功！',
                  type: 'success'
                });
                
                this.showPostForm = false;
                
                // 重置表单
                this.newPost = {
                  title: '',
                  content: '',
                  tags: [],
                  images: []
                };
                this.uploadFileList = []; // 清空文件列表
                
                // 重新获取帖子列表
                this.fetchPosts();
              } else {
                this.$message.error((res.data && res.data.message) || '发布失败');
              }
              
              this.submitting = false;
            })
            .catch(() => {
              this.$message.error('发布失败，请稍后重试');
              this.submitting = false;
            });
        }
      });
    },
    
    viewPostDetail() {
      // 查看帖子详情
      this.$message({
        message: '帖子详情功能正在开发中，敬请期待！',
        type: 'info'
      });
      
      // 在实际应用中，应该导航到帖子详情页
      // this.$router.push({
      //   name: 'PostDetail',
      //   params: { id: post.id }
      // });
    },

    getImageUrl(url) {
      // 确保URL是完整的，如果不是，则添加基础URL
      if (!url) {
        return 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png';
      }
      
      if (url.startsWith('http://') || url.startsWith('https://')) {
        return url;
      }
      
      // 处理数据URL格式（base64编码的图片）
      if (url.startsWith('data:')) {
        return url;
      }
      
      // 处理以/uploads/开头的URL
      if (url.startsWith('/uploads/')) {
        const serverUrl = process.env.NODE_ENV === 'development' 
          ? 'http://localhost:8086' 
          : window.location.origin;
        return `${serverUrl}${url}`;
      }
      
      // 处理不带前导斜杠的情况
      const serverUrl = process.env.NODE_ENV === 'development' 
        ? 'http://localhost:8086' 
        : window.location.origin;
      return `${serverUrl}/uploads/${url}`;
    },

    getPreviewList(images) {
      if (!images || !Array.isArray(images)) {
        return [];
      }
      const previewList = images.map(image => this.getImageUrl(image));
      return previewList;
    },

    getAvatarUrl(user) {
      // 默认头像
      const defaultAvatar = 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png';
      
      if (!user || !user.avatar) {
        return defaultAvatar;
      }
      
      const avatar = user.avatar;
      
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
  }
}
</script>

<style scoped>
.community-container {
  max-width: 1000px;
  margin: 0 auto;
  padding: 30px 20px;
  min-height: 100vh;
}

.community-header {
  text-align: center;
  margin-bottom: 40px;
}

.page-title {
  font-size: 36px;
  color: #ff6b6b;
  margin-bottom: 15px;
  font-weight: 700;
}

.page-description {
  font-size: 18px;
  color: #666;
  max-width: 600px;
  margin: 0 auto;
}

.action-bar {
  display: flex;
  justify-content: space-between;
  margin-bottom: 30px;
  align-items: center;
}

.post-button {
  background-color: #ff6b6b;
  border-color: #ff6b6b;
  font-size: 16px;
  padding: 10px 20px;
  border-radius: 25px;
}

.post-button:hover, .post-button:focus {
  background-color: #ff8585;
  border-color: #ff8585;
}

.filter-options {
  display: flex;
  align-items: center;
}

.post-list {
  margin-top: 20px;
}

.post-item {
  background-color: #fff;
  border-radius: 12px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
  padding: 25px;
  margin-bottom: 25px;
  position: relative;
}

.post-author {
  display: flex;
  align-items: center;
  margin-bottom: 15px;
}

.author-info {
  margin-left: 15px;
  flex: 1;
}

.author-name {
  font-weight: 600;
  font-size: 16px;
  color: #333;
}

.post-time {
  font-size: 13px;
  color: #999;
  margin-top: 2px;
}

.el-dropdown {
  position: absolute;
  top: 25px;
  right: 25px;
}

.el-dropdown-link {
  cursor: pointer;
  font-size: 18px;
  color: #999;
}

.post-title {
  font-size: 20px;
  margin: 0 0 15px;
  color: #333;
  cursor: pointer;
}

.post-title:hover {
  color: #ff6b6b;
}

.post-content {
  font-size: 16px;
  line-height: 1.6;
  color: #444;
  margin-bottom: 20px;
  white-space: pre-line;
}

.post-images {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-bottom: 20px;
}

/* 图片错误显示样式 */
.image-slot {
  display: flex;
  justify-content: center;
  align-items: center;
  width: 100%;
  height: 100%;
  background-color: #f5f7fa;
  color: #909399;
  font-size: 30px;
}

/* 帖子图片样式 */
.post-image {
  width: 120px;
  height: 120px;
  margin-right: 8px;
  margin-bottom: 8px;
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

.post-actions {
  display: flex;
  border-top: 1px solid #eee;
  padding-top: 15px;
}

.action-item {
  display: flex;
  align-items: center;
  margin-right: 30px;
  cursor: pointer;
  color: #666;
  font-size: 14px;
  transition: color 0.3s;
}

.action-item:hover {
  color: #ff6b6b;
}

.action-item i {
  font-size: 18px;
  margin-right: 5px;
}

.action-item i.liked {
  color: #ff6b6b;
}

.comments-section {
  margin-top: 20px;
  background-color: #f9f9f9;
  border-radius: 8px;
  padding: 15px;
}

.comment-list {
  margin-bottom: 15px;
}

.comment-item {
  display: flex;
  margin-bottom: 15px;
  position: relative;
}

.comment-content {
  margin-left: 10px;
  flex: 1;
  background-color: #fff;
  border-radius: 8px;
  padding: 10px 15px;
  position: relative;
}

.comment-content::before {
  content: '';
  position: absolute;
  left: -8px;
  top: 12px;
  width: 0;
  height: 0;
  border-top: 8px solid transparent;
  border-bottom: 8px solid transparent;
  border-right: 8px solid #fff;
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

.reply-btn {
  color: #ff6b6b;
  cursor: pointer;
}

.comment-input {
  display: flex;
  align-items: center;
  gap: 10px;
}

.comment-input .el-input {
  flex: 1;
}

.comment-input .el-button {
  background-color: #ff6b6b;
  border-color: #ff6b6b;
  color: white;
}

.empty-state {
  text-align: center;
  padding: 60px 0;
  color: #999;
}

.empty-icon {
  font-size: 60px;
  color: #ddd;
  margin-bottom: 20px;
}

.loading-container {
  margin: 30px 0;
}

.pagination-container {
  text-align: center;
  margin-top: 40px;
}

.upload-tip {
  color: #999;
  font-size: 12px;
  margin-top: 5px;
}

/* 列表动画 */
.post-list-enter-active, .post-list-leave-active {
  transition: all 0.5s;
}
.post-list-enter, .post-list-leave-to {
  opacity: 0;
  transform: translateY(30px);
}
</style> 