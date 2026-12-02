<template>
  <div class="admin-container">
    <!-- 顶部导航栏 -->
    <el-header class="admin-header">
      <div class="logo">美食世界 · 管理后台</div>
      <div class="user-info">
        <el-dropdown trigger="click">
          <span class="user-dropdown">
            <el-avatar :size="28" :src="avatarUrl"></el-avatar>
            <span class="username">{{ userInfo.username }}</span>
            <i class="el-icon-arrow-down"></i>
          </span>
          <el-dropdown-menu slot="dropdown">
            <el-dropdown-item @click.native="goToSite">访问前台</el-dropdown-item>
            <el-dropdown-item divided @click.native="handleLogout">退出登录</el-dropdown-item>
          </el-dropdown-menu>
        </el-dropdown>
      </div>
    </el-header>
    
    <div class="admin-content">
      <!-- 侧边栏导航 -->
      <el-aside width="220px" class="admin-aside">
        <el-menu
          default-active="1"
          class="admin-menu"
          background-color="#304156"
          text-color="#bfcbd9"
          active-text-color="#409EFF"
          :router="true">
          
          <el-menu-item index="/admin">
            <i class="el-icon-s-home"></i>
            <span slot="title">控制台</span>
          </el-menu-item>
          
          <el-submenu index="2">
            <template slot="title">
              <i class="el-icon-dish"></i>
              <span>美食管理</span>
            </template>
            <el-menu-item index="/admin/food">
              <i class="el-icon-menu"></i>
              <span>美食列表</span>
            </el-menu-item>
            <el-menu-item index="/admin/food/add">
              <i class="el-icon-plus"></i>
              <span>添加美食</span>
            </el-menu-item>
            <el-menu-item index="/admin/food/category">
              <i class="el-icon-s-grid"></i>
              <span>美食分类</span>
            </el-menu-item>
          </el-submenu>
          
          <el-submenu index="3">
            <template slot="title">
              <i class="el-icon-notebook-1"></i>
              <span>菜谱管理</span>
            </template>
            <el-menu-item index="/admin/recipe">
              <i class="el-icon-menu"></i>
              <span>菜谱列表</span>
            </el-menu-item>
          </el-submenu>
          
          <el-submenu index="4">
            <template slot="title">
              <i class="el-icon-chat-dot-square"></i>
              <span>社区管理</span>
            </template>
            <el-menu-item index="/admin/community/posts">
              <i class="el-icon-document"></i>
              <span>帖子管理</span>
            </el-menu-item>
            <el-menu-item index="/admin/community/comments">
              <i class="el-icon-chat-line-square"></i>
              <span>评论管理</span>
            </el-menu-item>
            <el-menu-item index="/admin/community/tags">
              <i class="el-icon-collection-tag"></i>
              <span>标签管理</span>
            </el-menu-item>
          </el-submenu>
          
          <el-submenu index="5">
            <template slot="title">
              <i class="el-icon-s-custom"></i>
              <span>用户管理</span>
            </template>
            <el-menu-item index="/admin/user">
              <i class="el-icon-user"></i>
              <span>用户列表</span>
            </el-menu-item>
          </el-submenu>
          
          <el-menu-item index="/admin/settings">
            <i class="el-icon-setting"></i>
            <span slot="title">系统设置</span>
          </el-menu-item>
        </el-menu>
      </el-aside>
      
      <!-- 主要内容区域 -->
      <el-main class="admin-main">
        <router-view />
        
        <!-- 如果没有路由内容，显示控制台大盘 -->
        <div v-if="$route.path === '/admin'" class="dashboard">
          <el-row :gutter="20">
            <el-col :span="6">
              <el-card shadow="hover" class="stat-card">
                <div class="stat-icon"><i class="el-icon-dish"></i></div>
                <div class="stat-content">
                  <div class="stat-title">美食总数</div>
                  <div class="stat-value">{{ stats.foodCount }}</div>
                </div>
              </el-card>
            </el-col>
            
            <el-col :span="6">
              <el-card shadow="hover" class="stat-card">
                <div class="stat-icon"><i class="el-icon-user"></i></div>
                <div class="stat-content">
                  <div class="stat-title">用户总数</div>
                  <div class="stat-value">{{ stats.userCount }}</div>
                </div>
              </el-card>
            </el-col>
            
            <el-col :span="6">
              <el-card shadow="hover" class="stat-card">
                <div class="stat-icon"><i class="el-icon-view"></i></div>
                <div class="stat-content">
                  <div class="stat-title">今日访问</div>
                  <div class="stat-value">{{ stats.todayVisits }}</div>
                </div>
              </el-card>
            </el-col>
            
            <el-col :span="6">
              <el-card shadow="hover" class="stat-card">
                <div class="stat-icon"><i class="el-icon-star-on"></i></div>
                <div class="stat-content">
                  <div class="stat-title">总收藏数</div>
                  <div class="stat-value">{{ stats.favoriteCount }}</div>
                </div>
              </el-card>
            </el-col>
          </el-row>
          
          <el-row :gutter="20" class="chart-row">
            <el-col :span="12">
              <el-card shadow="hover" class="chart-card">
                <div slot="header" class="chart-header">
                  <span>近7天用户活跃度</span>
                </div>
                <div class="chart-placeholder">
                  <div v-if="chartData.userActivity.length === 0" class="chart-empty">
                    <i class="el-icon-data-line" style="font-size: 48px; color: #dcdfe6;"></i>
                    <p style="color: #909399; margin-top: 10px;">暂无数据</p>
                  </div>
                  <div v-else class="chart-data">
                    <div class="simple-bar-chart">
                      <div 
                        v-for="(item, index) in chartData.userActivity" 
                        :key="index" 
                        class="bar-item">
                        <div class="bar" :style="{height: (item.value / getMaxValue(chartData.userActivity) * 100) + '%'}"></div>
                        <div class="bar-label">{{ item.label || item.date }}</div>
                      </div>
                    </div>
                  </div>
                </div>
              </el-card>
            </el-col>
            
            <el-col :span="12">
              <el-card shadow="hover" class="chart-card">
                <div slot="header" class="chart-header">
                  <span>美食分类分布</span>
                </div>
                <div class="chart-placeholder">
                  <div v-if="chartData.categoryDistribution.length === 0" class="chart-empty">
                    <i class="el-icon-pie-chart" style="font-size: 48px; color: #dcdfe6;"></i>
                    <p style="color: #909399; margin-top: 10px;">暂无数据</p>
                  </div>
                  <div v-else class="chart-data">
                    <div class="simple-list">
                      <div 
                        v-for="(item, index) in chartData.categoryDistribution" 
                        :key="index" 
                        class="list-item">
                        <span class="category-name">{{ item.name || item.category }}</span>
                        <span class="category-count">{{ item.count || item.value }}</span>
                      </div>
                    </div>
                  </div>
                </div>
              </el-card>
            </el-col>
          </el-row>
          
          <el-card shadow="hover" class="recent-card">
            <div slot="header" class="recent-header">
              <span>最近添加的美食</span>
              <el-button type="text" @click="goToFoodManagement">查看全部</el-button>
            </div>
            <el-table :data="recentFoods" style="width: 100%">
              <el-table-column prop="id" label="ID" width="70"></el-table-column>
              <el-table-column label="图片" width="80">
                <template slot-scope="scope">
                  <el-image 
                    :src="getImageUrl(scope.row.image)" 
                    style="width: 50px; height: 50px"
                    fit="cover">
                    <div slot="error" class="image-error">
                      <i class="el-icon-picture-outline"></i>
                    </div>
                  </el-image>
                </template>
              </el-table-column>
              <el-table-column prop="name" label="美食名称"></el-table-column>
              <el-table-column prop="category" label="分类"></el-table-column>
              <el-table-column label="评分" width="120">
                <template slot-scope="scope">
                  <div>
                    <el-rate v-model="scope.row.rating" disabled show-score text-color="#ff9900"></el-rate>
                    <span style="font-size: 12px; color: #999;" v-if="typeof scope.row.rating !== 'undefined'">
                      {{scope.row.rating.toFixed(1)}}
                    </span>
                  </div>
                </template>
              </el-table-column>
              <el-table-column prop="createTime" label="添加时间"></el-table-column>
              <el-table-column label="操作" width="180">
                <template slot-scope="scope">
                  <el-button size="mini" type="text" @click="viewFood(scope.row)">预览</el-button>
                  <el-button size="mini" type="text" @click="editFood(scope.row)">编辑</el-button>
                  <el-button size="mini" type="text" class="danger-button" @click="deleteFood(scope.row)">删除</el-button>
                </template>
              </el-table-column>
            </el-table>
          </el-card>
        </div>
      </el-main>
    </div>
  </div>
</template>

<script>
import { mapGetters } from 'vuex'
import axios from 'axios'

export default {
  name: 'AdminHome',
  data() {
    return {
      recentFoods: [],
      
      // 统计数据
      stats: {
        foodCount: 0,
        userCount: 0,
        todayVisits: 0,
        favoriteCount: 0
      },
      
      // 图表数据
      chartData: {
        userActivity: [], // 近7天用户活跃度
        categoryDistribution: [] // 美食分类分布
      },
      
      // 图片映射
      imageMap: {
        '下载.jpg': require('@/assets/下载.jpg'),
        '下载1.jpg': require('@/assets/下载1.jpg'),
        '下载2.jpg': require('@/assets/下载2.jpg')
      }
    }
  },
  created() {
    this.fetchStats()
    this.fetchChartData()
    this.fetchRecentFoods()
  },
  computed: {
    ...mapGetters(['userInfo']),
    avatarUrl() {
      const defaultAvatar = 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png';
      
      if (!this.userInfo || !this.userInfo.avatar) {
        return defaultAvatar;
      }
      
      const avatar = this.userInfo.avatar;
      
      if (avatar.startsWith('http://') || avatar.startsWith('https://')) {
        return avatar;
      }
      
      if (avatar.startsWith('data:')) {
        return avatar;
      }
      
      const serverUrl = process.env.NODE_ENV === 'development' 
        ? 'http://localhost:8086' 
        : window.location.origin;
      
      if (avatar.startsWith('/')) {
        return `${serverUrl}${avatar}`;
      }
      
      return `${serverUrl}/uploads/${avatar}`;
    }
  },
  methods: {
    // 获取统计数据
    fetchStats() {
      // 获取美食总数
      axios.get('/api/food/list')
        .then(response => {
          if (response.data && Array.isArray(response.data)) {
            this.stats.foodCount = response.data.length;
          }
        })
        .catch(() => {
          this.stats.foodCount = 0;
        });
      
      // 获取用户总数
      axios.get('/api/admin/user/list')
        .then(response => {
          if (response.data && response.data.code === 200 && response.data.data) {
            this.stats.userCount = response.data.data.length;
          }
        })
        .catch(() => {
          this.stats.userCount = 0;
        });
      
      // 获取今日访问量 (尝试从系统统计API获取)
      axios.get('/api/system/stats/visits')
        .then(response => {
          if (response.data && response.data.code === 200 && response.data.data) {
            const data = response.data.data;
            this.stats.todayVisits = typeof data.todayVisits !== 'undefined' ? data.todayVisits : (typeof data.visits !== 'undefined' ? data.visits : 0);
          }
        })
        .catch(() => {
          // 如果API不存在,尝试其他可能的端点
          axios.get('/api/stats/today')
            .then(response => {
              if (response.data && response.data.code === 200 && response.data.data) {
                this.stats.todayVisits = response.data.data.visits || 0;
              } else if (response.data) {
                this.stats.todayVisits = response.data.visits || 0;
              }
            })
            .catch(() => {
              this.stats.todayVisits = 0;
            });
        });
      
      // 获取总收藏数 (尝试从收藏API获取)
      axios.get('/api/favorites/count')
        .then(response => {
          if (response.data && response.data.code === 200 && response.data.data) {
            // 确保提取的是数字,不是对象
            const data = response.data.data;
            this.stats.favoriteCount = typeof data.count !== 'undefined' ? data.count : (typeof data.total !== 'undefined' ? data.total : 0);
          }
        })
        .catch(() => {
          // 如果API不存在,尝试其他可能的端点
          axios.get('/api/user/favorites/total')
            .then(response => {
              if (response.data && response.data.code === 200 && response.data.data) {
                const data = response.data.data;
                this.stats.favoriteCount = typeof data.total !== 'undefined' ? data.total : (typeof data.count !== 'undefined' ? data.count : 0);
              } else if (response.data) {
                // 兼容直接返回数据的情况
                this.stats.favoriteCount = typeof response.data.total !== 'undefined' ? response.data.total : (typeof response.data.count !== 'undefined' ? response.data.count : 0);
              }
            })
            .catch(() => {
              this.stats.favoriteCount = 0;
            });
        });
    },
    
    // 获取图表数据
    fetchChartData() {
      // 从后端API获取美食分类分布
      axios.get('/api/food/category/stats')
        .then(response => {
          if (response.data && response.data.code === 200 && response.data.data) {
            this.chartData.categoryDistribution = response.data.data;
          } else if (response.data && Array.isArray(response.data)) {
            // 如果直接返回数组
            this.chartData.categoryDistribution = response.data;
          }
        })
        .catch(() => {
          // 如果后端API失败,尝试从美食列表中统计
          axios.get('/api/food/list')
            .then(response => {
              if (response.data && Array.isArray(response.data)) {
                // 统计每个分类的数量
                const categoryMap = {};
                response.data.forEach(food => {
                  const category = food.category || '未分类';
                  categoryMap[category] = (categoryMap[category] || 0) + 1;
                });
                
                // 转换为图表数据格式
                this.chartData.categoryDistribution = Object.keys(categoryMap).map(key => ({
                  name: key,
                  count: categoryMap[key]
                }));
              }
            })
            .catch(() => {
              this.chartData.categoryDistribution = [];
            });
        });
      
      // 获取近7天用户活跃度 - 从后端API获取
      axios.get('/api/stats/user-activity', {
        params: { days: 7 }
      })
        .then(response => {
          if (response.data && response.data.code === 200 && response.data.data) {
            this.chartData.userActivity = response.data.data;
          } else if (response.data && Array.isArray(response.data)) {
            // 如果直接返回数组
            this.chartData.userActivity = response.data;
          }
        })
        .catch(() => {
          // 如果API失败,显示提示
          this.$message.warning('获取用户活跃度数据失败,请检查后端服务');
          this.chartData.userActivity = [];
        });
    },
    
    // 获取图片URL (用于el-image的src属性)
    getImageUrl(filename) {
      if (!filename) {
        return this.imageMap['下载.jpg'];
      }
      
      // 处理数据库中/assets/开头的路径 
      if (filename.startsWith('/assets/')) {
        const assetName = filename.substring('/assets/'.length);
        
        // 使用预先加载的图片
        if (this.imageMap[assetName]) {
          return this.imageMap[assetName];
        }
      }
      
      // 检查是否是下载的图片文件名
      if (this.imageMap[filename]) {
        return this.imageMap[filename];
      }
      
      // 回退到默认图片
      return this.imageMap['下载.jpg'];
    },
    handleLogout() {
      this.$confirm('确定要退出登录吗?', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.$store.dispatch('logout')
        this.$router.push('/login')
        this.$message({
          type: 'success',
          message: '退出登录成功!'
        })
      }).catch(() => {})
    },
    goToSite() {
      this.$router.push('/')
    },
    goToFoodManagement() {
      this.$router.push('/admin/food')
    },
    viewFood(row) {
      this.$message({
        message: `预览${row.name}`,
        type: 'info'
      })
    },
    editFood(row) {
      this.$message({
        message: `编辑${row.name}`,
        type: 'info'
      })
    },
    deleteFood(row) {
      this.$confirm(`确定要删除${row.name}吗?`, '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.$message({
          type: 'success',
          message: `已删除${row.name}`
        })
      }).catch(() => {})
    },
    // 获取最近添加的美食
    fetchRecentFoods() {
      axios.get('/api/food/list', {
        params: {
          pageSize: 5,
          sort: 'time-desc'
        }
      })
      .then(response => {
        if (response.data && Array.isArray(response.data)) {
          // 获取食品基本数据
          let foodList = response.data.slice(0, 5);
          
          // 然后获取推荐食品数据(包含评分)
          axios.get('/api/recommended/list')
            .then(recResponse => {
              if (recResponse.data && Array.isArray(recResponse.data)) {
                // 构建食品ID到评分的映射
                const ratingMap = {};
                recResponse.data.forEach(item => {
                  // 尝试多种可能的字段名
                  const foodId = item.foodId || item.food_id || item.id;
                  const rating = item.rating || item.rate || item.score || 5;
                  
                  if (foodId) {
                    ratingMap[foodId] = rating;
                  }
                });
                
                // 合并食品数据和评分数据
                foodList = foodList.map(food => {
                  return {
                    ...food,
                    rating: ratingMap[food.id] || 4.5 // 使用默认值确保显示
                  };
                });
              }
              
              // 处理合并后的数据
              this.processRecentFoods(foodList);
            })
            .catch(() => {
              // 如果获取评分失败,使用默认评分
              foodList = foodList.map(food => {
                return {
                  ...food,
                  rating: food.rating || 4.5
                };
              });
              
              this.processRecentFoods(foodList);
            });
        } else {
          // 如果没有数据,显示空列表
          this.recentFoods = [];
        }
      })
      .catch(() => {
        // 如果API失败,显示空列表
        this.recentFoods = [];
        this.$message.warning('获取最近美食数据失败');
      })
    },
    
    // 处理合并数据
    processRecentFoods(foodList) {
      this.recentFoods = foodList.map(item => {
        return {
          ...item,
          // 使用后端返回的图片路径,如果没有则使用默认图片
          image: item.image || item.imageUrl || '下载.jpg',
          // 确保每个项有评分,如果没有则使用默认值
          rating: typeof item.rating !== 'undefined' && item.rating !== null ? item.rating : 4.5
        };
      });
    },
    
    // 获取数组中的最大值
    getMaxValue(data) {
      if (!data || data.length === 0) return 1;
      const values = data.map(item => item.value || item.count || 0);
      return Math.max(...values) || 1;
    }
  }
}
</script>

<style scoped>
.admin-container {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.admin-header {
  background-color: #fff;
  box-shadow: 0 1px 4px rgba(0, 21, 41, 0.08);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  position: fixed;
  width: 100%;
  z-index: 10;
  height: 60px;
}

.logo {
  color: #304156;
  font-size: 20px;
  font-weight: bold;
}

.user-dropdown {
  display: flex;
  align-items: center;
  cursor: pointer;
  padding: 5px 10px;
  border-radius: 4px;
  transition: background 0.3s;
}

.user-dropdown:hover {
  background: rgba(0, 0, 0, 0.05);
}

.username {
  margin: 0 8px;
  color: #606266;
}

.admin-content {
  display: flex;
  height: calc(100vh - 60px);
  margin-top: 60px;
}

.admin-aside {
  background-color: #304156;
  transition: width 0.28s;
  overflow-y: auto;
  height: 100%;
  position: fixed;
  left: 0;
  top: 60px;
  bottom: 0;
  z-index: 5;
}

.admin-menu {
  border-right: none;
  height: 100%;
}

.admin-main {
  padding: 20px;
  overflow-y: auto;
  margin-left: 220px;
  flex: 1;
}

.dashboard {
  margin-top: 10px;
}

.stat-card {
  margin-bottom: 20px;
  display: flex;
  align-items: center;
  padding: 15px;
}

.stat-icon {
  font-size: 36px;
  margin-right: 15px;
  color: #409EFF;
}

.stat-title {
  font-size: 14px;
  color: #909399;
  margin-bottom: 5px;
}

.stat-value {
  font-size: 24px;
  font-weight: bold;
  color: #303133;
}

.chart-row {
  margin-bottom: 20px;
}

.chart-card {
  margin-bottom: 20px;
  height: 300px;
}

.chart-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.chart-placeholder {
  height: 240px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.chart-empty {
  text-align: center;
}

.chart-data {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.simple-bar-chart {
  display: flex;
  align-items: flex-end;
  justify-content: space-around;
  width: 90%;
  height: 200px;
  padding: 10px;
}

.bar-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  margin: 0 5px;
}

.bar {
  width: 100%;
  background: linear-gradient(to top, #409EFF, #67C23A);
  border-radius: 4px 4px 0 0;
  min-height: 5px;
  transition: height 0.3s;
}

.bar-label {
  margin-top: 8px;
  font-size: 12px;
  color: #606266;
  text-align: center;
}

.simple-list {
  width: 90%;
  max-height: 200px;
  overflow-y: auto;
}

.list-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  border-bottom: 1px solid #EBEEF5;
}

.list-item:last-child {
  border-bottom: none;
}

.category-name {
  font-size: 14px;
  color: #606266;
}

.category-count {
  font-size: 16px;
  font-weight: bold;
  color: #409EFF;
}

.recent-card {
  margin-bottom: 20px;
}

.recent-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.danger-button {
  color: #F56C6C;
}

.danger-button:hover {
  color: #f78989;
}

.image-error {
  display: flex;
  justify-content: center;
  align-items: center;
  width: 100%;
  height: 100%;
  background-color: #f5f7fa;
  color: #909399;
  font-size: 20px;
}
</style> 