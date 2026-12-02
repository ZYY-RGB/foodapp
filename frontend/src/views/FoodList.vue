<template>
  <div class="food-list">
    <el-card class="box-card">
      <div slot="header" class="clearfix">
        <span>美食列表</span>
        <el-select v-model="selectedCategory" placeholder="选择分类" style="float: right; width: 120px">
          <el-option label="全部" value=""></el-option>
          <el-option label="热菜" value="热菜"></el-option>
          <el-option label="凉菜" value="凉菜"></el-option>
          <el-option label="主食" value="主食"></el-option>
        </el-select>
      </div>
      
      <el-row :gutter="20" v-if="filteredFoods.length > 0">
        <el-col :span="6" v-for="food in filteredFoods" :key="food.id">
          <el-card :body-style="{ padding: '0px' }" class="food-card" @click.native="goToRecipe(food.id)">
            <img :src="getImageUrl(food.image_url)" class="food-image" @error="handleImageError">
            <div style="padding: 14px;">
              <h3>{{ food.name }}</h3>
              <p class="description">{{ food.description }}</p>
              <div class="bottom">
                <span class="price">¥{{ food.price }}</span>
                <el-button type="text" class="button" @click.stop="goToRecipe(food.id)">查看详情</el-button>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
      <div v-else class="no-resource">
        暂无美食资源
      </div>
    </el-card>
  </div>
</template>

<script>
import axios from 'axios'

export default {
  name: 'FoodList',
  data() {
    return {
      foods: [],
      selectedCategory: '',
      loading: false,
      defaultImage: require('@/assets/下载.jpg')
    }
  },
  computed: {
    filteredFoods() {
      if (!this.selectedCategory) {
        return this.foods
      }
      return this.foods.filter(food => food.category === this.selectedCategory)
    }
  },
  methods: {
    handleImageError(event) {
      event.target.src = this.defaultImage;
    },
    async fetchFoods() {
      try {
        this.loading = true
        const response = await axios.get('/api/food/list')
        
        if (response.data && Array.isArray(response.data)) {
          this.foods = response.data;
        } else if (response.data && response.data.data && Array.isArray(response.data.data)) {
          this.foods = response.data.data;
        } else {
          // 添加一些测试数据，以防API没有返回数据
          this.foods = [
            {
              id: 1,
              name: '红烧肉',
              description: '经典家常菜，肥而不腻，色泽红亮，口感醇厚',
              image_url: '/assets/下载.jpg',
              price: 48.00,
              category: '热菜'
            },
            {
              id: 2,
              name: '麻婆豆腐',
              description: '麻辣鲜香，下饭神器',
              image_url: '/assets/下载1.jpg',
              price: 32.00,
              category: '热菜'
            },
            {
              id: 3,
              name: '凉拌黄瓜',
              description: '清爽可口，开胃消暑',
              image_url: '/assets/下载2.jpg',
              price: 18.00,
              category: '凉菜'
            },
            {
              id: 4,
              name: '扬州炒饭',
              description: '色香味俱佳，营养丰富的主食',
              image_url: '/assets/下载.jpg',
              price: 26.00,
              category: '主食'
            }
          ];
        }
      } catch (error) {
        this.$message.error('获取美食列表失败')
        
        // 出错时也提供测试数据
        this.foods = [
          {
            id: 1,
            name: '红烧肉',
            description: '经典家常菜，肥而不腻，色泽红亮，口感醇厚',
            image_url: '/assets/下载.jpg',
            price: 48.00,
            category: '热菜'
          },
          {
            id: 2,
            name: '麻婆豆腐',
            description: '麻辣鲜香，下饭神器',
            image_url: '/assets/下载1.jpg',
            price: 32.00,
            category: '热菜'
          }
        ];
      } finally {
        this.loading = false
      }
    },
    goToRecipe(id) {
      this.$router.push(`/recipe/${id}`)
    },
    getImageUrl(path) {
      if (!path) {
        // 返回默认图片
        return require('@/assets/下载.jpg');
      }
      
      // 如果是完整的URL路径，直接返回
      if (path.startsWith('http')) {
        return path;
      }
      
      // 提取文件名
      const fileName = typeof path === 'string' ? path.split('/').pop() : null;
      
      // 尝试加载本地图片
      try {
        // 根据文件名动态加载
        if (fileName === '下载.jpg') {
          return require('@/assets/下载.jpg');
        } else if (fileName === '下载1.jpg') {
          return require('@/assets/下载1.jpg');
        } else if (fileName === '下载2.jpg') {
          return require('@/assets/下载2.jpg');
        } else if (path.includes('assets/')) {
          // 尝试直接从assets加载
          try {
            return require('@/' + path);
          } catch (e) {
            return require('@/assets/下载.jpg');
          }
        } else {
          // 尝试直接加载
          try {
            return require(`@/assets/${path}`);
          } catch (e) {
            return require('@/assets/下载.jpg');
          }
        }
      } catch (e) {
        return require('@/assets/下载.jpg');
      }
    }
  },
  created() {
    this.fetchFoods()
  }
}
</script>

<style scoped>
.food-list {
  padding: 20px;
}

.food-card {
  margin-bottom: 20px;
  transition: all 0.3s;
  border-radius: 8px;
  overflow: hidden;
  border: none;
  box-shadow: 0 4px 12px rgba(0,0,0,0.08);
  cursor: pointer;
}

.food-card:hover {
  transform: translateY(-8px);
  box-shadow: 0 8px 20px rgba(0,0,0,0.12);
}

.food-image {
  width: 100%;
  height: 200px;
  object-fit: cover;
  display: block;
}

.description {
  color: #666;
  font-size: 14px;
  margin: 10px 0;
  height: 40px;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.bottom {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 10px;
}

.price {
  color: #f56c6c;
  font-size: 18px;
  font-weight: bold;
}

.button {
  padding: 0;
  min-height: auto;
}

.no-resource {
  text-align: center;
  color: #999;
  font-size: 18px;
  padding: 40px 0;
}
</style> 