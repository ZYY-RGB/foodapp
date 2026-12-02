<template>
  <div class="home-container">
    <el-header class="header">
      <div class="logo">美食世界</div>
      <div class="menu">
        <el-menu 
          mode="horizontal" 
          background-color="transparent" 
          text-color="#fff" 
          active-text-color="#ffd04b"
          :router="true"
          :default-active="activeIndex">
          <el-menu-item index="/">首页</el-menu-item>
          <el-menu-item index="/food">菜谱</el-menu-item>
          <el-menu-item index="/discover">发现</el-menu-item>
          <el-menu-item index="/community">社区</el-menu-item>
          <el-menu-item index="/ai-assistant">AI助手</el-menu-item>
        </el-menu>
      </div>
      <div class="user-info">
        <el-dropdown trigger="click">
          <span class="user-dropdown">
            <el-avatar :size="32" :src="avatarUrl"></el-avatar>
            <span class="username">{{ userInfo.username }}</span>
            <i class="el-icon-arrow-down"></i>
          </span>
          <el-dropdown-menu slot="dropdown">
            <el-dropdown-item @click.native="handleProfileCenter">个人中心</el-dropdown-item>
            <el-dropdown-item @click.native="handleFavorites">我的收藏</el-dropdown-item>
            <el-dropdown-item divided @click.native="handleLogout">退出登录</el-dropdown-item>
          </el-dropdown-menu>
        </el-dropdown>
      </div>
    </el-header>
    
    <div class="banner">
      <div class="banner-content">
        <h1>探索美食，享受生活</h1>
        <p>在这里发现全球各地的特色美食、精选菜谱，与美食爱好者一起分享烹饪心得</p>
        <div class="search-container">
        <el-input
          placeholder="搜索美食、菜谱"
          prefix-icon="el-icon-search"
          v-model="searchInput"
            @keyup.enter.native="handleSearch"
          class="search-input">
            <el-button slot="append" icon="el-icon-search" @click="handleSearch"></el-button>
        </el-input>
          <div class="hot-searches" v-if="hotSearches.length > 0">
            <span class="hot-label">热门搜索：</span>
            <el-tag 
              v-for="(item, index) in hotSearches" 
              :key="index" 
              size="small" 
              @click="selectHotSearch(item)"
              effect="plain">
              {{ item }}
            </el-tag>
          </div>
        </div>
      </div>
    </div>
    
    <div class="content">
      <div v-if="isSearchActive" class="search-results-container">
        <div class="search-header">
          <h2 class="section-title">搜索结果: "{{ searchInput }}"</h2>
          <el-button type="text" @click="clearSearch" class="clear-search">
            <i class="el-icon-close"></i> 清除搜索
          </el-button>
        </div>
        
        <div v-if="loading" class="loading-container">
          <el-skeleton :rows="3" animated />
          <el-skeleton :rows="3" animated />
          <el-skeleton :rows="3" animated />
        </div>
        
        <div v-else-if="searchResults.length === 0 && isSearchActive" class="no-results">
          <i class="el-icon-warning-outline"></i>
          <p>没有找到与 "{{ searchInput }}" 相关的美食</p>
          <el-button type="primary" size="small" @click="clearSearch">查看全部美食</el-button>
        </div>
        
        <transition-group v-else name="fade" tag="div" class="food-grid">
          <el-card class="food-card" v-for="(item, index) in searchResults" :key="'search-'+index"
                   @click.native.stop="viewFoodDetail(item)">
            <div class="card-image-container">
              <img :src="getImageUrl(item.image)" class="food-image" @error="handleImageError($event, item)">
              <div class="card-overlay">
                <el-button type="text" class="view-button" @click.stop="viewFoodDetail(item)">查看详情</el-button>
              </div>
            </div>
            <div class="food-info">
              <h3>{{ item.name }}</h3>
              <p>{{ item.description }}</p>
              <div class="food-footer">
                <el-rate v-model="item.rating" disabled text-color="#ff9900"></el-rate>
                <span class="cook-time">{{ item.cookTime }}</span>
              </div>
            </div>
          </el-card>
        </transition-group>
      </div>
      
      <div v-if="!isSearchActive">
        <h2 class="section-title">今日推荐</h2>
        
        <transition-group v-if="!isSearchActive" name="fade" tag="div" class="food-grid">
          <el-card class="food-card" v-for="(item, index) in recommendedFoods" :key="index"
                   @click.native.stop="viewFoodDetail(item)">
            <div class="card-image-container">
              <img :src="getImageUrl(item.image)" class="food-image" @error="handleImageError($event, item)">
              <div class="card-overlay">
                <el-button type="text" class="view-button" @click.stop="viewFoodDetail(item)">查看详情</el-button>
              </div>
            </div>
            <div class="food-info">
              <h3>{{ item.name }}</h3>
              <p>{{ item.description }}</p>
              <div class="food-footer">
                <el-rate v-model="item.rating" disabled text-color="#ff9900"></el-rate>
                <span class="cook-time">{{ item.cookTime }}</span>
              </div>
            </div>
          </el-card>
        </transition-group>
      
      <div class="more-container">
          <el-button type="primary" class="more-button" @click="$router.push('/food')">查看更多美食 <i class="el-icon-arrow-right"></i></el-button>
        </div>
      </div>
    </div>
    
    <el-footer class="footer">
      <div class="footer-content">
        <div class="footer-section">
          <h3>美食世界</h3>
          <p>探索舌尖上的美味，记录生活中的幸福</p>
        </div>
        <div class="footer-section">
          <h3>关于我们</h3>
          <ul>
            <li>关于我们</li>
            <li>联系方式</li>
            <li>加入我们</li>
            <li>用户协议</li>
          </ul>
        </div>
        <div class="footer-section">
          <h3>关注我们</h3>
          <div class="social-icons">
            <i class="el-icon-s-platform"></i>
            <i class="el-icon-s-custom"></i>
            <i class="el-icon-s-promotion"></i>
            <i class="el-icon-s-marketing"></i>
          </div>
        </div>
      </div>
      <div class="copyright">
        © 2023 美食世界 版权所有
      </div>
    </el-footer>
  </div>
</template>

<script>
import { mapGetters } from 'vuex'

export default {
  name: 'Home',
  data() {
    return {
      activeIndex: '/',
      searchInput: '',
      recommendedFoods: [],
      defaultImage: require('@/assets/下载.jpg'),
      hotSearches: ['红烧肉', '糖醋排骨', '水煮鱼', '小龙虾', '麻婆豆腐'],
      searchResults: [],
      isSearchActive: false,
      loading: false
    }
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
  created() {
    // 设置当前活动菜单项
    this.activeIndex = this.$route.path;
    this.fetchRecommendedFoods();
  },
  methods: {
    clearSearch() {
      this.searchInput = '';
      this.searchResults = [];
      this.isSearchActive = false;
      
      // 重新获取推荐数据，确保有内容显示
      this.fetchRecommendedFoods();
    },
    selectHotSearch(term) {
      this.searchInput = term;
      this.handleSearch();
    },
    handleSearch() {
      if (!this.searchInput.trim()) {
        this.$message({
          message: '请输入搜索内容',
          type: 'warning'
        });
        return;
      }
      
      this.loading = true;
      this.isSearchActive = true;
      
      this.$http.get('/api/recommended/list')
        .then(res => {
          this.loading = false;
          
          let allFoods = [];
          if (res.data && Array.isArray(res.data.data)) {
            allFoods = res.data.data;
          } else if (Array.isArray(res.data)) {
            allFoods = res.data;
          } else if (typeof res.data === 'object' && res.data !== null) {
            allFoods = [res.data];
          }
          
          // 搜索并确保每个结果包含正确的ID字段
          this.searchResults = allFoods.filter(food => {
            if (!food) return false;
            
            const searchTerm = this.searchInput.toLowerCase();
            const nameMatch = food.name && food.name.toLowerCase().includes(searchTerm);
            const descMatch = food.description && food.description.toLowerCase().includes(searchTerm);
            
            return nameMatch || descMatch;
          }).map(item => ({
            id: item.id || item.foodId || 0,
            name: item.name || '未命名美食',
            description: item.description || '暂无描述',
            image: item.image || item.image_url || '',
            rating: item.rating || 0,
            cookTime: item.cookTime || item.cook_time || '未知时间'
          }));
          
          if (this.searchResults.length === 0) {
            this.$message({
              message: `没有找到与"${this.searchInput}"相关的美食`,
              type: 'info'
            });
          } else {
            this.$message({
              message: `找到 ${this.searchResults.length} 个相关结果`,
              type: 'success'
            });
          }
        })
        .catch(() => {
          this.loading = false;
          this.$message.error('搜索失败，请稍后重试');
        });
    },
    getImageUrl(path) {
      if (!path) {
        return this.defaultImage;
      }
      
      if (path.startsWith('http')) {
        return path;
      }
      
      // 提取文件名
      const fileName = typeof path === 'string' ? path.split('/').pop() : null;
      
      // 尝试加载本地图片
      try {
        // 根据文件名动态加载
        if (fileName === '下载.jpg') {
          return this.defaultImage;
        } else if (fileName === '下载1.jpg') {
          return require('@/assets/下载1.jpg');
        } else if (fileName === '下载2.jpg') {
          return require('@/assets/下载2.jpg');
        } else if (path.includes('assets/')) {
          // 尝试直接从assets加载
          try {
            return require('@/' + path);
          } catch (e) {
            return this.defaultImage;
          }
        } else {
          return this.defaultImage;
        }
      } catch (e) {
        return this.defaultImage;
      }
    },
    fetchRecommendedFoods() {
      this.$http.get('/api/recommended/list').then(res => {
        let data;
        if (res.data && res.data.data) {
          data = res.data.data;
        } else if (Array.isArray(res.data)) {
          data = res.data;
        } else if (res.data) {
          data = res.data;
        } else {
          data = [];
        }
        
        // 确保数据格式正确
        if (Array.isArray(data)) {
          this.recommendedFoods = data.map(item => {
            // 确保每个项目都有所需的字段，特别是id字段
            return {
              id: item.id || item.foodId || 0, // 尝试从多个可能的字段获取ID
              name: item.name || '未命名美食',
              description: item.description || '暂无描述',
              image: item.image || item.image_url || '',  // 确保兼容多种图片字段名
              rating: item.rating || 0,
              cookTime: item.cookTime || item.cook_time || '未知时间' // 兼容多种时间字段名
            };
          });
          
          // 添加测试数据，确保至少有几条数据显示
          if (this.recommendedFoods.length === 0) {
            this.recommendedFoods = [
              {
                id: 1,
                name: '红烧肉',
                description: '经典家常菜，肥而不腻，色泽红亮，口感醇厚。',
                image: '/assets/下载.jpg',
                rating: 4.5,
                cookTime: '45分钟'
              },
              {
                id: 2,
                name: '麻婆豆腐',
                description: '麻辣鲜香，下饭神器。',
                image: '/assets/下载1.jpg',
                rating: 4.6,
                cookTime: '30分钟'
              },
              {
                id: 3,
                name: '宫保鸡丁',
                description: '鲜香辣爽，口感丰富。',
                image: '/assets/下载2.jpg',
                rating: 4.8,
                cookTime: '25分钟'
              }
            ];
          }
        } else {
          this.recommendedFoods = [];
        }
      }).catch(() => {
        this.$message.error('获取推荐数据失败，请稍后重试');
        
        // 出错时也提供一些测试数据，确保UI正常显示
        this.recommendedFoods = [
          {
            id: 1,
            name: '红烧肉',
            description: '经典家常菜，肥而不腻，色泽红亮，口感醇厚。',
            image: '/assets/下载.jpg',
            rating: 4.5,
            cookTime: '45分钟'
          },
          {
            id: 2,
            name: '麻婆豆腐',
            description: '麻辣鲜香，下饭神器。',
            image: '/assets/下载1.jpg',
            rating: 4.6,
            cookTime: '30分钟'
          },
          {
            id: 3,
            name: '宫保鸡丁',
            description: '鲜香辣爽，口感丰富。',
            image: '/assets/下载2.jpg',
            rating: 4.8,
            cookTime: '25分钟'
          }
        ];
      });
    },
    handleProfileCenter() {
      // 导航到用户个人中心页面
      this.$router.push({
        name: 'UserProfile',
        params: { id: this.userInfo.id || 'me' }
      }).catch(err => {
        // 如果路由未定义，显示提示信息
        if (err.name === 'NavigationDuplicated') return;
        
        this.$message({
          type: 'info',
          message: '个人中心页面即将上线，敬请期待！'
        });
      });
    },
    handleFavorites() {
      // 导航到收藏页面
      this.$router.push({
        name: 'UserFavorites',
        params: { id: this.userInfo.id || 'me' }
      }).catch(err => {
        // 如果路由未定义，显示提示信息
        if (err.name === 'NavigationDuplicated') return;
        
        this.$message({
          type: 'info',
          message: '收藏功能即将上线，敬请期待！'
        });
      });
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
    handleImageError(event) {
      event.target.src = this.defaultImage;
    },
    viewFoodDetail(item) {
      if (!item) {
        this.$message.error('菜谱数据不完整，无法查看详情');
        return;
      }
      
      // 确保有ID，并尝试从多种可能的属性中获取ID
      const id = item.id || item.foodId || item.food_id;
      
      if (!id && id !== 0) {
        this.$message.error('菜谱数据不完整，无法查看详情');
        return;
      }
      
      // 转换为字符串以确保路由参数一致
      const recipeId = String(id);
      
      // 使用路由名称进行导航，而不是URL路径
      this.$router.push({
        name: 'RecipeDetail',
        params: { id: recipeId }
      }).catch(err => {
        // 处理可能的导航重复错误
        if (err.name !== 'NavigationDuplicated') {
          this.$message.error('页面跳转失败，请稍后重试');
        }
      });
    }
  }
}
</script>

<style scoped>
.home-container {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background-color: #f9f9f9;
}

.header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: linear-gradient(135deg, #ff6b6b 0%, #ff8e8e 100%);
  color: white;
  height: 64px;
  padding: 0 40px;
  box-shadow: 0 2px 10px rgba(0,0,0,0.1);
  position: sticky;
  top: 0;
  z-index: 10;
}

.logo {
  font-size: 26px;
  font-weight: bold;
  letter-spacing: 1px;
}

.menu {
  flex: 1;
  margin-left: 50px;
}

.el-menu {
  border: none;
  background: transparent;
}

.el-menu--horizontal > .el-menu-item {
  height: 64px;
  line-height: 64px;
  font-size: 16px;
  font-weight: 500;
}

.user-info {
  margin-left: 20px;
}

.user-dropdown {
  display: flex;
  align-items: center;
  cursor: pointer;
  color: #fff;
  padding: 5px 10px;
  border-radius: 20px;
  transition: background 0.3s;
}

.user-dropdown:hover {
  background: rgba(255,255,255,0.2);
}

.username {
  margin: 0 8px;
  font-weight: 500;
}

.banner {
  height: 450px;
  background: linear-gradient(rgba(0, 0, 0, 0.5), rgba(0, 0, 0, 0.3)), url('https://images.unsplash.com/photo-1543353071-873f17a7a088?ixlib=rb-1.2.1&auto=format&fit=crop&w=1350&q=80') center center no-repeat;
  background-size: cover;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  text-align: center;
  margin-bottom: 40px;
}

.banner-content {
  max-width: 850px;
  padding: 0 20px;
}

.banner h1 {
  font-size: 52px;
  margin-bottom: 20px;
  font-weight: 700;
  text-shadow: 0 2px 10px rgba(0,0,0,0.3);
}

.banner p {
  font-size: 20px;
  margin-bottom: 35px;
  line-height: 1.6;
  max-width: 700px;
  margin-left: auto;
  margin-right: auto;
}

.search-container {
  width: 100%;
  max-width: 600px;
  margin: 0 auto;
}

.search-input {
  width: 100%;
  max-width: 100%;
  box-shadow: 0 5px 15px rgba(0,0,0,0.2);
  border-radius: 8px;
  overflow: hidden;
}

.search-input .el-input__inner {
  height: 50px;
  font-size: 16px;
  padding-left: 20px;
}

.search-input .el-input-group__append {
  background-color: #ff6b6b;
  border-color: #ff6b6b;
  color: white;
  padding: 0 20px;
  font-size: 16px;
}

.search-input .el-input-group__append:hover {
  background-color: #ff8585;
}

.hot-searches {
  margin-top: 15px;
  text-align: center;
  color: rgba(255, 255, 255, 0.9);
}

.hot-label {
  font-size: 14px;
  margin-right: 10px;
}

.el-tag {
  margin: 5px;
  cursor: pointer;
  background-color: rgba(255, 255, 255, 0.2);
  border-color: rgba(255, 255, 255, 0.3);
  color: white;
}

.el-tag:hover {
  background-color: rgba(255, 255, 255, 0.3);
}

.content {
  padding: 20px 40px 60px;
  max-width: 1280px;
  margin: 0 auto;
}

.section-title {
  font-size: 32px;
  color: #333;
  margin-bottom: 40px;
  position: relative;
  padding-left: 20px;
  display: inline-block;
}

.section-title::before {
  content: '';
  position: absolute;
  left: 0;
  top: 15%;
  height: 70%;
  width: 6px;
  background-color: #ff6b6b;
  border-radius: 3px;
}

.food-card {
  margin-bottom: 30px;
  border-radius: 12px;
  overflow: hidden;
  transition: all 0.3s;
  border: none;
  box-shadow: 0 5px 15px rgba(0,0,0,0.08);
}

.food-card:hover {
  transform: translateY(-8px);
  box-shadow: 0 15px 30px rgba(0,0,0,0.12);
}

.food-image {
  width: 100%;
  height: 220px;
  object-fit: cover;
  transition: transform 0.5s;
}

.food-card:hover .food-image {
  transform: scale(1.05);
}

.food-info {
  padding: 20px;
  background: white;
}

.food-info h3 {
  margin: 0 0 12px 0;
  font-size: 22px;
  color: #333;
}

.food-info p {
  color: #666;
  font-size: 15px;
  line-height: 1.5;
  min-height: 70px;
  margin-bottom: 15px;
}

.food-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 15px;
  padding-top: 15px;
  border-top: 1px solid #f0f0f0;
}

.cook-time {
  color: #ff6b6b;
  font-size: 14px;
  font-weight: 500;
  display: flex;
  align-items: center;
}

.cook-time::before {
  content: "⏱";
  margin-right: 5px;
}

.more-container {
  text-align: center;
  margin-top: 40px;
}

.more-button {
  font-size: 17px;
  color: white;
  background-color: #ff6b6b;
  padding: 10px 25px;
  border-radius: 30px;
  transition: all 0.3s;
  border: none;
}

.more-button:hover {
  background-color: #ff8585;
  transform: translateY(-2px);
  box-shadow: 0 5px 15px rgba(255, 107, 107, 0.3);
}

.footer {
  background: linear-gradient(135deg, #2c3e50 0%, #1e2b3a 100%);
  color: #fff;
  padding: 60px 40px 30px;
  margin-top: auto;
  box-shadow: 0 -5px 15px rgba(0,0,0,0.1);
}

.footer-content {
  display: flex;
  flex-wrap: wrap;
  max-width: 1280px;
  margin: 0 auto;
}

.footer-section {
  flex: 1;
  min-width: 250px;
  margin-bottom: 30px;
  padding: 0 20px;
}

.footer-section h3 {
  margin-top: 0;
  margin-bottom: 20px;
  font-size: 20px;
  color: #ff8e8e;
  position: relative;
  padding-bottom: 10px;
  font-weight: 600;
  letter-spacing: 0.5px;
}

.footer-section h3::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 0;
  width: 40px;
  height: 3px;
  background: linear-gradient(90deg, #ff6b6b, #ff8e8e);
  border-radius: 3px;
}

.footer-section p {
  color: #bbb;
  line-height: 1.6;
  text-shadow: 0 1px 2px rgba(0,0,0,0.2);
  font-size: 15px;
  max-width: 90%;
}

.footer-section ul {
  list-style: none;
  padding: 0;
  margin: 0;
}

.footer-section ul li {
  margin-bottom: 14px;
  color: #bbb;
  cursor: pointer;
  transition: all 0.3s;
  display: flex;
  align-items: center;
  text-shadow: 0 1px 2px rgba(0,0,0,0.2);
}

.footer-section ul li::before {
  content: "›";
  margin-right: 10px;
  color: #ff8e8e;
  font-size: 18px;
  transition: all 0.3s;
}

.footer-section ul li:hover {
  color: #ffffff;
  transform: translateX(5px);
}

.footer-section ul li:hover::before {
  color: #ffffff;
}

.social-icons {
  display: flex;
}

.social-icons i {
  font-size: 24px;
  margin-right: 20px;
  cursor: pointer;
  transition: all 0.3s;
  width: 45px;
  height: 45px;
  background: rgba(255,255,255,0.1);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 4px 8px rgba(0,0,0,0.2);
  position: relative;
  overflow: hidden;
}

.social-icons i::before {
  position: relative;
  z-index: 2;
}

.social-icons i::after {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: linear-gradient(135deg, #ff6b6b, #ff8e8e);
  opacity: 0;
  transition: all 0.3s;
  z-index: 1;
}

.social-icons i:hover {
  color: #ffffff;
  transform: translateY(-5px);
  box-shadow: 0 8px 15px rgba(0,0,0,0.3);
}

.social-icons i:hover::after {
  opacity: 1;
}

.copyright {
  text-align: center;
  margin-top: 50px;
  padding-top: 25px;
  border-top: 1px solid rgba(255,255,255,0.1);
  color: #999;
  font-size: 14px;
  letter-spacing: 0.5px;
  position: relative;
}

.copyright::before {
  content: '';
  position: absolute;
  top: -1px;
  left: 50%;
  transform: translateX(-50%);
  width: 100px;
  height: 2px;
  background: linear-gradient(90deg, transparent, rgba(255, 107, 107, 0.5), transparent);
}

@media (max-width: 768px) {
  .header {
    padding: 0 20px;
  }
  
  .banner {
    height: 350px;
  }
  
  .banner h1 {
    font-size: 36px;
  }
  
  .banner p {
    font-size: 18px;
  }
  
  .search-input {
    width: 100%;
  }
  
  .content {
    padding: 20px;
  }
  
  .footer-section {
    flex: 0 0 100%;
    margin-bottom: 40px;
  }
}

.search-results-container {
  margin-bottom: 40px;
}

.search-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30px;
}

.clear-search {
  font-size: 14px;
  color: #999;
}

.clear-search:hover {
  color: #ff6b6b;
}

.loading-container {
  margin: 30px 0;
}

.no-results {
  text-align: center;
  padding: 60px 0;
  color: #999;
}

.no-results i {
  font-size: 48px;
  color: #ddd;
  margin-bottom: 20px;
}

.no-results p {
  font-size: 18px;
  margin-bottom: 20px;
}

.food-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  grid-gap: 30px;
    margin-bottom: 30px;
}

.card-image-container {
  position: relative;
  overflow: hidden;
}

.card-overlay {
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
  transition: opacity 0.3s ease;
}

.food-card:hover .card-overlay {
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

.fade-enter-active, .fade-leave-active {
  transition: all 0.5s;
}
.fade-enter, .fade-leave-to {
  opacity: 0;
  transform: translateY(30px);
}

@media (max-width: 1200px) {
  .food-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
  .food-grid {
    grid-template-columns: 1fr;
    grid-gap: 20px;
  }
}
</style> 