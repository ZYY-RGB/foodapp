<template>
  <div class="favorites-container">
    <el-card class="favorites-card">
      <div slot="header" class="favorites-header">
        <h2>我的收藏</h2>
        <div class="header-actions">
          <el-input
            placeholder="搜索收藏的美食"
            prefix-icon="el-icon-search"
            v-model="searchQuery"
            clearable
            @clear="resetSearch"
            @input="searchFavorites"
            class="search-input">
          </el-input>
          <el-radio-group v-model="viewMode" size="small">
            <el-radio-button label="grid">
              <i class="el-icon-s-grid"></i>
            </el-radio-button>
            <el-radio-button label="list">
              <i class="el-icon-menu"></i>
            </el-radio-button>
          </el-radio-group>
        </div>
      </div>
      
      <div v-if="loading" class="loading-container">
        <el-skeleton :rows="3" animated />
        <el-skeleton :rows="3" animated />
      </div>
      
      <div v-else-if="filteredFavorites.length === 0" class="empty-favorites">
        <i class="el-icon-star-off empty-icon"></i>
        <p v-if="searchQuery">没有找到与"{{ searchQuery }}"相关的收藏</p>
        <p v-else>您还没有收藏任何美食</p>
        <el-button type="primary" @click="goToDiscover">去发现美食</el-button>
      </div>
      
      <div v-else>
        <!-- 网格视图 -->
        <div v-if="viewMode === 'grid'" class="favorites-grid">
          <el-card 
            v-for="(item, index) in filteredFavorites" 
            :key="index"
            class="favorite-item"
            shadow="hover"
            @click.native="viewFoodDetail(item)">
            <div class="favorite-image-container">
              <img :src="item.image" class="favorite-image" @error="handleImageError($event, item)">
              <div class="favorite-overlay">
                <el-button type="text" class="view-button" @click.stop="viewFoodDetail(item)">
                  查看详情
                </el-button>
              </div>
            </div>
            <div class="favorite-info">
              <h3>{{ item.name }}</h3>
              <p class="description">{{ item.description }}</p>
              <div class="favorite-footer">
                <el-rate v-model="item.rating" disabled text-color="#ff9900"></el-rate>
                <div class="favorite-actions">
                  <el-tooltip content="移除收藏" placement="top">
                    <el-button 
                      type="text" 
                      icon="el-icon-delete" 
                      class="delete-btn"
                      @click.stop="confirmRemoveFavorite(item)">
                    </el-button>
                  </el-tooltip>
                </div>
              </div>
            </div>
          </el-card>
        </div>
        
        <!-- 列表视图 -->
        <div v-else class="favorites-list">
          <el-table
            :data="filteredFavorites"
            style="width: 100%"
            @row-click="viewFoodDetail">
            <el-table-column width="80">
              <template slot-scope="scope">
                <el-avatar :size="50" :src="scope.row.image" @error="handleImageError($event, scope.row)"></el-avatar>
              </template>
            </el-table-column>
            <el-table-column prop="name" label="名称"></el-table-column>
            <el-table-column label="评分" width="120">
              <template slot-scope="scope">
                <el-rate v-model="scope.row.rating" disabled text-color="#ff9900"></el-rate>
              </template>
            </el-table-column>
            <el-table-column prop="collectedAt" label="收藏时间" width="180"></el-table-column>
            <el-table-column label="操作" width="120">
              <template slot-scope="scope">
                <el-button 
                  type="text" 
                  size="small" 
                  @click.stop="confirmRemoveFavorite(scope.row)">
                  <i class="el-icon-delete"></i> 取消收藏
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>
        
        <div class="pagination-container" v-if="totalItems > pageSize">
          <el-pagination
            @current-change="handleCurrentChange"
            :current-page.sync="currentPage"
            :page-size="pageSize"
            layout="prev, pager, next, jumper"
            :total="totalItems">
          </el-pagination>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script>
import { mapGetters } from 'vuex'

export default {
  name: 'UserFavorites',
  data() {
    return {
      loading: true,
      favorites: [],
      defaultImage: require('@/assets/下载.jpg'),
      searchQuery: '',
      viewMode: 'grid',
      currentPage: 1,
      pageSize: 12,
      totalItems: 0
    }
  },
  computed: {
    ...mapGetters(['userInfo', 'token']),
    filteredFavorites() {
      if (!this.searchQuery) {
        return this.favorites;
      }
      
      const query = this.searchQuery.toLowerCase();
      return this.favorites.filter(item => 
        item.name.toLowerCase().includes(query) || 
        (item.description && item.description.toLowerCase().includes(query))
      );
    }
  },
  created() {
    this.fetchFavorites();
  },
  methods: {
    fetchFavorites() {
      this.loading = true;
      
      // 模拟异步获取收藏数据
      setTimeout(() => {
        // 模拟数据，实际开发中应通过API获取
        this.favorites = [
          {
            id: 1,
            name: '红烧肉',
            description: '经典家常菜，肥而不腻，色泽红亮，口感醇厚',
            image: '/assets/下载.jpg',
            rating: 4.8,
            collectedAt: '2023-10-15'
          },
          {
            id: 2,
            name: '麻婆豆腐',
            description: '麻辣鲜香，下饭神器',
            image: '/assets/下载1.jpg',
            rating: 4.5,
            collectedAt: '2023-10-10'
          },
          {
            id: 3,
            name: '宫保鸡丁',
            description: '鲜香辣爽，口感丰富',
            image: '/assets/下载2.jpg',
            rating: 4.3,
            collectedAt: '2023-09-30'
          }
        ];
        
        this.totalItems = this.favorites.length;
        this.loading = false;
      }, 800);
    },
    viewFoodDetail(item) {
      if (!item || !item.id) {
        this.$message.error('菜谱数据不完整，无法查看详情');
        return;
      }
      
      this.$router.push({
        name: 'RecipeDetail',
        params: { id: String(item.id) }
      }).catch(err => {
        if (err.name !== 'NavigationDuplicated') {
          this.$message.error('页面跳转失败，请稍后重试');
        }
      });
    },
    handleImageError(event) {
      event.target.src = this.defaultImage;
    },
    confirmRemoveFavorite(item) {
      this.$confirm(`确认取消收藏"${item.name}"吗？`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.removeFavorite(item);
      }).catch(() => {});
    },
    removeFavorite(item) {
      // 实际开发中应调用API删除收藏
      this.$message({
        type: 'info',
        message: '取消收藏功能即将上线，敬请期待！'
      });
      
      // 模拟删除成功
      const index = this.favorites.findIndex(f => f.id === item.id);
      if (index !== -1) {
        this.favorites.splice(index, 1);
        this.totalItems = this.favorites.length;
      }
    },
    searchFavorites() {
      // 在实际应用中，可以使用防抖函数优化搜索
    },
    resetSearch() {
      this.searchQuery = '';
      // 重置搜索后可能需要重新获取数据
    },
    handleCurrentChange(page) {
      this.currentPage = page;
      // 在实际应用中，这里应该重新加载对应页的数据
    },
    goToDiscover() {
      this.$router.push({ path: '/discover' }).catch(err => {
        if (err.name !== 'NavigationDuplicated') {
          // 忽略非重复导航错误
        }
      });
    }
  }
}
</script>

<style scoped>
.favorites-container {
  max-width: 1100px;
  margin: 40px auto;
  padding: 0 20px;
  background: linear-gradient(135deg, #f5f7fa 0%, #f1f4f8 100%);
  min-height: calc(100vh - 200px);
}

.favorites-card {
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  overflow: hidden;
}

.favorites-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: linear-gradient(135deg, #ff6b6b 0%, #ff8e8e 100%);
  color: white;
  padding: 15px 20px;
  margin: -20px -20px 20px;
  flex-wrap: wrap;
  gap: 10px;
  border-radius: 8px 8px 0 0;
}

.favorites-header h2 {
  margin: 0;
  font-size: 22px;
  font-weight: 600;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 15px;
}

.search-input {
  width: 240px;
}

.loading-container {
  padding: 20px;
}

.empty-favorites {
  text-align: center;
  padding: 80px 20px;
  color: #909399;
}

.empty-icon {
  font-size: 60px;
  color: #dcdfe6;
  margin-bottom: 20px;
}

.empty-favorites p {
  font-size: 18px;
  margin-bottom: 30px;
}

.favorites-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  grid-gap: 30px;
  padding: 10px;
}

.favorite-item {
  cursor: pointer;
  transition: all 0.3s;
  border: none;
}

.favorite-item:hover {
  transform: translateY(-5px);
  box-shadow: 0 10px 25px rgba(0,0,0,0.1) !important;
}

.favorite-image-container {
  position: relative;
  height: 200px;
  overflow: hidden;
}

.favorite-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s;
}

.favorite-item:hover .favorite-image {
  transform: scale(1.05);
}

.favorite-overlay {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity 0.3s;
}

.favorite-item:hover .favorite-overlay {
  opacity: 1;
}

.view-button {
  color: white;
  font-size: 16px;
  padding: 8px 20px;
  border: 2px solid white;
  border-radius: 30px;
  background: rgba(255, 107, 107, 0.7);
  transition: all 0.3s;
}

.view-button:hover {
  background: rgba(255, 107, 107, 1);
  transform: scale(1.05);
}

.favorite-info {
  padding: 15px;
}

.favorite-info h3 {
  margin: 0 0 10px;
  font-size: 18px;
  color: #303133;
}

.description {
  color: #606266;
  margin-bottom: 15px;
  font-size: 14px;
  line-height: 1.4;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  height: 40px;
}

.favorite-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 10px;
  padding-top: 10px;
  border-top: 1px solid #f0f0f0;
}

.favorite-actions {
  display: flex;
  align-items: center;
}

.delete-btn {
  color: #909399;
  padding: 2px;
}

.delete-btn:hover {
  color: #f56c6c;
}

.favorites-list {
  padding: 10px;
}

.pagination-container {
  text-align: center;
  padding: 30px 0 15px;
}

@media (max-width: 768px) {
  .favorites-header {
    flex-direction: column;
    align-items: flex-start;
  }
  
  .header-actions {
    width: 100%;
    margin-top: 15px;
  }
  
  .search-input {
    width: 100%;
  }
  
  .favorites-grid {
    grid-template-columns: repeat(auto-fill, minmax(250px, 1fr));
    grid-gap: 20px;
  }
}
</style> 