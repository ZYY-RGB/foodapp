<template>
  <div class="recipe-detail-container">
    <el-card v-if="loading">
      <div class="loading-container">
        <el-skeleton :rows="10" animated />
      </div>
    </el-card>

    <el-card v-else-if="recipe" class="recipe-card">
      <div class="recipe-header">
        <div class="recipe-title">
          <h1>{{ recipe.name }}</h1>
          <div class="recipe-rating">
            <el-rate
              v-model="recipe.rating"
              disabled
              show-score
              text-color="#ff9900"
              score-template="{value}"
            />
            <span class="cook-time"><i class="el-icon-time"></i> {{ recipe.cook_time }}</span>
          </div>
        </div>
        <div class="recipe-actions">
          <el-button type="primary" @click="addToFavorites"><i class="el-icon-star-off"></i> 收藏</el-button>
          <el-button type="success" @click="printRecipe"><i class="el-icon-printer"></i> 打印</el-button>
        </div>
      </div>

      <div class="recipe-banner">
        <img :src="getImageUrl(recipe.image_url)" alt="recipe.name" class="recipe-image" />
        <div class="recipe-brief">
          <div class="recipe-category">
            <el-tag size="medium">{{ recipe.category }}</el-tag>
          </div>
          <p class="recipe-description">{{ recipe.description }}</p>
          <div class="recipe-price">
            <span class="price-label">价格:</span>
            <span class="price-value">¥{{ recipe.price }}</span>
          </div>
        </div>
      </div>

      <el-divider content-position="center">食材配料</el-divider>
      
      <div class="recipe-ingredients">
        <el-row :gutter="20">
          <el-col :span="8" v-for="(ingredient, index) in ingredients" :key="index">
            <div class="ingredient-item">
              <span class="ingredient-name">{{ ingredient.name }}:</span>
              <span class="ingredient-amount">{{ ingredient.amount }}</span>
            </div>
          </el-col>
        </el-row>
      </div>

      <el-divider content-position="center">烹饪步骤</el-divider>
      
      <div class="recipe-steps">
        <el-steps direction="vertical" :active="cookingSteps.length">
          <el-step 
            v-for="(step, index) in cookingSteps" 
            :key="index"
            :title="`步骤 ${index + 1}`"
            :description="step"
          />
        </el-steps>
      </div>

      <el-divider content-position="center">营养信息</el-divider>
      
      <div class="recipe-nutrition">
        <el-row :gutter="20">
          <el-col :span="6" v-for="(item, index) in nutritionInfo" :key="index">
            <div class="nutrition-item">
              <div class="nutrition-value">{{ item.value }}</div>
              <div class="nutrition-name">{{ item.name }}</div>
            </div>
          </el-col>
        </el-row>
      </div>

      <el-divider content-position="center">用户评价</el-divider>
      
      <div class="recipe-reviews">
        <div v-if="reviews.length === 0" class="no-reviews">
          暂无评价，快来发表第一个评价吧！
        </div>
        <div v-else>
          <div v-for="(review, index) in reviews" :key="index" class="review-item">
            <div class="review-avatar">
              <el-avatar :size="50" :src="review.userAvatar">{{ review.userName.charAt(0) }}</el-avatar>
            </div>
            <div class="review-content">
              <div class="review-header">
                <span class="review-name">{{ review.userName }}</span>
                <span class="review-date">{{ review.date }}</span>
              </div>
              <div class="review-rating">
                <el-rate v-model="review.rating" disabled />
              </div>
              <div class="review-text">
                {{ review.comment }}
              </div>
            </div>
          </div>
        </div>

        <div class="add-review">
          <h3>发表评价</h3>
          <div class="review-form">
            <div class="review-rating-input">
              <span>您的评分:</span>
              <el-rate v-model="userReview.rating" />
            </div>
            <el-input
              type="textarea"
              :rows="3"
              placeholder="请分享您的烹饪体验和建议..."
              v-model="userReview.comment"
            />
            <el-button type="primary" @click="submitReview" :disabled="!userReview.comment || userReview.rating === 0">提交评价</el-button>
          </div>
        </div>
      </div>

      <div class="recipe-recommendations">
        <h3>相关推荐</h3>
        <el-row :gutter="20">
          <el-col :span="8" v-for="(item, index) in relatedRecipes" :key="index">
            <el-card shadow="hover" class="recommendation-card" @click.native="goToRecipe(item.id)">
              <img :src="getImageUrl(item.image_url)" class="recommendation-image" />
              <div class="recommendation-info">
                <div class="recommendation-name">{{ item.name }}</div>
                <div class="recommendation-category">
                  <el-tag size="mini">{{ item.category }}</el-tag>
                </div>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </div>
    </el-card>

    <el-card v-else class="error-card">
      <div class="error-message">
        <i class="el-icon-warning-outline"></i>
        <p>抱歉，未找到该菜谱信息</p>
        <el-button type="primary" @click="$router.push('/food')">返回菜谱列表</el-button>
      </div>
    </el-card>
  </div>
</template>

<script>
import axios from 'axios'

export default {
  name: 'RecipeDetail',
  data() {
    return {
      recipeId: null,
      recipe: null,
      loading: true,
      // 默认数据结构调整为与API返回格式一致
      ingredients: [],
      cookingSteps: [],
      nutritionInfo: [],
      reviews: [],
      userReview: {
        rating: 0,
        comment: ''
      },
      relatedRecipes: [],
      // 默认图片映射
      defaultImages: {
        '下载.jpg': require('@/assets/下载.jpg'),
        '下载1.jpg': require('@/assets/下载1.jpg'),
        '下载2.jpg': require('@/assets/下载2.jpg')
      },
      // API请求状态追踪
      apiStatus: {
        recipe: false,
        ingredients: false,
        steps: false,
        nutrition: false,
        related: false
      }
    }
  },
  created() {
    this.recipeId = this.$route.params.id
    
    if (!this.recipeId) {
      this.$message.error('未找到菜谱信息')
      // 延迟返回列表页，让用户看到错误信息
      setTimeout(() => this.$router.push('/food'), 1500)
      return
    }
    
    this.fetchRecipeDetail()
  },
  methods: {
    async fetchRecipeDetail() {
      try {
        this.loading = true
        this.apiStatus.recipe = false
        
        // 获取菜谱基本信息
        const response = await axios.get(`/api/food/${this.recipeId}`)
        
        if (response.data && response.data.id) {
          this.recipe = response.data
          // 确保 rating 是数字类型
          if (this.recipe.rating) {
            this.recipe.rating = Number(this.recipe.rating)
          }
          this.apiStatus.recipe = true
          
          // 获取菜谱详细信息（食材、步骤、营养信息）
          // 添加重试逻辑，最多重试一次
          const fetchWithRetry = async (url) => {
            try {
              return await axios.get(url);
            } catch (error) {
              await new Promise(resolve => setTimeout(resolve, 1000));
              return await axios.get(url);
            }
          };
          
          // 获取食材列表
          try {
            const ingredientsResponse = await fetchWithRetry(`/api/recipe/${this.recipeId}/ingredients`);
            if (ingredientsResponse.data && Array.isArray(ingredientsResponse.data) && ingredientsResponse.data.length > 0) {
              this.ingredients = ingredientsResponse.data;
              this.apiStatus.ingredients = true;
            }
          } catch (error) {
            // 忽略错误，使用默认数据
          }
          
          // 获取烹饪步骤
          try {
            const stepsResponse = await fetchWithRetry(`/api/recipe/${this.recipeId}/steps`);
            if (stepsResponse.data && Array.isArray(stepsResponse.data) && stepsResponse.data.length > 0) {
              // 如果返回的是对象数组，提取description字段
              if (typeof stepsResponse.data[0] === 'object') {
                this.cookingSteps = stepsResponse.data.map(step => step.description);
              } else {
                this.cookingSteps = stepsResponse.data;
              }
              this.apiStatus.steps = true;
            }
          } catch (error) {
            // 忽略错误，使用默认数据
          }
          
          // 获取营养信息
          try {
            const nutritionResponse = await fetchWithRetry(`/api/recipe/${this.recipeId}/nutrition`);
            if (nutritionResponse.data && Array.isArray(nutritionResponse.data) && nutritionResponse.data.length > 0) {
              this.nutritionInfo = nutritionResponse.data;
              this.apiStatus.nutrition = true;
            }
          } catch (error) {
            // 忽略错误，使用默认数据
          }
          
          // 如果某些API数据获取失败，则使用默认数据补充
          if (!this.apiStatus.ingredients || !this.apiStatus.steps || !this.apiStatus.nutrition) {
            this.complementWithDefaultData();
          }
          
          // 从recipe中获取菜谱分类，用于加载相关推荐
          const category = this.recipe.category;
          if (category) {
            this.loadRelatedByCategory(category);
          } else {
            this.fetchRelatedRecipes();
          }
        } else {
          this.$message.warning('获取菜谱详情失败，将显示默认数据');
          this.loadDefaultData();
        }
      } catch (error) {
        this.handleApiError('recipe', error);
        this.loadDefaultData();
      } finally {
        // 至少等待500ms，避免闪烁
        setTimeout(() => {
          this.checkDataLoadingComplete();
        }, 500);
      }
      
      // 获取评价列表
      this.fetchReviews();
    },
    
    // 获取评价列表
    fetchReviews() {
      axios.get(`/api/recipe/${this.recipeId}/reviews`)
        .then(res => {
          if (res.data && res.data.code === 200 && res.data.data) {
            this.reviews = res.data.data.map(review => ({
              userName: review.userName || '匿名用户',
              userAvatar: review.userAvatar || '',
              rating: Number(review.rating), // 确保是数字类型
              comment: review.comment,
              date: review.createTime ? review.createTime.split('T')[0] : new Date().toISOString().split('T')[0]
            }));
          }
        })
        .catch(() => {
          // 忽略错误,使用空列表
          this.reviews = [];
        });
    },
    
    // 使用默认数据补充缺失的信息
    complementWithDefaultData() {
      
      // 如果没有食材数据，使用默认食材
      if (!this.apiStatus.ingredients || this.ingredients.length === 0) {
        this.ingredients = [
          { name: '猪五花肉', amount: '500g' },
          { name: '生姜', amount: '3片' },
          { name: '大蒜', amount: '2瓣' },
          { name: '八角', amount: '2个' },
          { name: '桂皮', amount: '1小块' },
          { name: '干辣椒', amount: '2个' },
          { name: '酱油', amount: '3勺' },
          { name: '料酒', amount: '2勺' },
          { name: '白糖', amount: '1勺' }
        ]
        this.apiStatus.ingredients = true
      }
      
      // 如果没有步骤数据，使用默认步骤
      if (!this.apiStatus.steps || this.cookingSteps.length === 0) {
        this.cookingSteps = [
          '将五花肉切成大小均匀的块，放入冷水锅中焯水，去除血水和杂质。',
          '热锅凉油，放入八角、桂皮等香料爆香。',
          '放入焯水后的肉块，转大火煸炒至肉块表面金黄。',
          '加入适量酱油、料酒、白糖，翻炒均匀。',
          '加入没过肉块的开水，大火烧开后转小火，盖上锅盖焖煮40分钟。',
          '待汤汁收浓，撒上葱花即可出锅。'
        ]
        this.apiStatus.steps = true
      }
      
      // 如果没有营养信息，使用默认营养信息
      if (!this.apiStatus.nutrition || this.nutritionInfo.length === 0) {
        this.nutritionInfo = [
          { name: '热量', value: '298 kcal' },
          { name: '蛋白质', value: '12g' },
          { name: '脂肪', value: '24g' },
          { name: '碳水化合物', value: '8g' }
        ]
        this.apiStatus.nutrition = true
      }
    },
    
    // 通过分类获取相关菜谱
    async loadRelatedByCategory(category) {
      try {
        this.apiStatus.related = false
        const response = await axios.get(`/api/food/category/${encodeURIComponent(category)}?pageSize=3`)
        
        if (response.data && Array.isArray(response.data) && response.data.length > 0) {
          // 过滤掉当前正在查看的菜谱
          this.relatedRecipes = response.data
            .filter(item => String(item.id) !== String(this.recipeId))
            .slice(0, 3)
          
          this.apiStatus.related = true
        } else {
          this.fetchRelatedRecipes() // 回退到普通推荐
        }
      } catch (error) {
        this.handleApiError('related', error)
        this.fetchRelatedRecipes() // 回退到普通推荐
      }
    },
    
    async fetchRelatedRecipes() {
      try {
        this.apiStatus.related = false
        const response = await axios.get('/api/food/list?pageSize=4')
        
        if (response.data && Array.isArray(response.data) && response.data.length > 0) {
          // 过滤掉当前正在查看的菜谱
          this.relatedRecipes = response.data
            .filter(item => String(item.id) !== String(this.recipeId))
            .slice(0, 3)
          
          this.apiStatus.related = true
        } else {
          // 加载默认推荐数据
          this.loadDefaultRelatedRecipes()
        }
      } catch (error) {
        this.handleApiError('related', error)
        // 加载默认推荐数据
        this.loadDefaultRelatedRecipes()
      }
    },
    
    // 加载默认推荐数据
    loadDefaultRelatedRecipes() {
      this.relatedRecipes = [
        {
          id: 2,
          name: '麻婆豆腐',
          image_url: '下载1.jpg',
          category: '川菜'
        },
        {
          id: 3,
          name: '宫保鸡丁',
          image_url: '下载2.jpg',
          category: '川菜'
        },
        {
          id: 4,
          name: '糖醋排骨',
          image_url: '下载.jpg',
          category: '湘菜'
        }
      ]
    },
    addToFavorites() {
      this.$message({
        message: '收藏功能正在开发中，敬请期待',
        type: 'info'
      })
    },
    printRecipe() {
      window.print()
    },
    submitReview() {
      if (!this.userReview.comment || this.userReview.rating === 0) {
        this.$message.warning('请填写评论内容并给出评分')
        return
      }
      
      // 检查用户是否登录
      const userInfo = this.$store.getters.userInfo
      if (!userInfo || !userInfo.id) {
        this.$message.warning('请先登录后再发表评价')
        this.$router.push('/login')
        return
      }
      
      // 调用API提交用户评价
      axios.post(`/api/recipe/${this.recipeId}/reviews`, {
        userId: userInfo.id,
        rating: this.userReview.rating,
        comment: this.userReview.comment
      })
        .then(res => {
          if (res.data && res.data.code === 200) {
            this.$message.success('评价提交成功')
            
            // 添加新评价到列表
            const newReview = {
              userName: userInfo.username || '匿名用户',
              userAvatar: userInfo.avatar || '',
              rating: this.userReview.rating,
              comment: this.userReview.comment,
              date: new Date().toISOString().split('T')[0]
            }
            
            if (!this.reviews) {
              this.reviews = []
            }
            this.reviews.unshift(newReview)
            
            // 清空表单
            this.userReview = { rating: 0, comment: '' }
            
            // 更新菜谱的平均评分
            this.updateRecipeRating()
          } else {
            this.$message.error(res.data.message || '评价提交失败')
          }
        })
        .catch(() => {
          this.$message.error('评价提交失败，请稍后重试')
        })
    },
    
    // 更新菜谱的平均评分
    updateRecipeRating() {
      if (this.reviews && this.reviews.length > 0) {
        const totalRating = this.reviews.reduce((sum, review) => sum + Number(review.rating), 0)
        this.recipe.rating = Number((totalRating / this.reviews.length).toFixed(1))
      }
    },
    goToRecipe(id) {
      if (!id && id !== 0) {
        this.$message.error('菜谱数据不完整，无法查看详情')
        return
      }
      
      // 转换为字符串以确保路由参数一致
      const recipeId = String(id)
      
      // 如果是当前正在查看的菜谱，不执行跳转
      if (recipeId === this.recipeId) {
        return
      }
      
      // 使用路由名称进行导航，而不是URL路径
      this.$router.push({
        name: 'RecipeDetail',
        params: { id: recipeId }
      }).catch(err => {
        // 处理可能的导航重复错误
        if (err.name !== 'NavigationDuplicated') {
          this.$message.error('页面跳转失败，请稍后重试')
        }
      })
    },
    // 添加处理图片路径的方法
    getImageUrl(imagePath) {
      if (!imagePath) {
        return this.defaultImages['下载.jpg'] // 默认图片
      }
      
      // 如果是完整URL，直接返回
      if (imagePath.startsWith('http')) {
        return imagePath
      }
      
      // 提取文件名
      const fileName = imagePath.split('/').pop()
      
      // 检查是否有对应的本地资源
      if (this.defaultImages[fileName]) {
        return this.defaultImages[fileName]
      }
      
      // 如果文件名不存在于defaultImages中，使用默认图片
      return this.defaultImages['下载.jpg']
    },
    // 处理API错误
    handleApiError(apiName, error) {
      
      // 检查是否为网络错误
      if (error.message && error.message.includes('Network Error')) {
        this.$message.error('网络连接失败，请检查您的网络连接或稍后重试')
      } 
      // 检查是否为后端API错误
      else if (error.response) {
        const status = error.response.status
        if (status === 404) {
          this.$message.error('未找到请求的资源')
        } else if (status === 500) {
          this.$message.error('服务器内部错误，请稍后重试')
        } else {
          this.$message.error(`请求失败 (${status})`)
        }
      } else {
        this.$message.error('请求失败，请稍后重试')
      }
      
      // 更新API状态
      if (Object.prototype.hasOwnProperty.call(this.apiStatus, apiName)) {
        this.apiStatus[apiName] = false
      }
    },
    
    // 检查所有必要数据是否已加载完成
    checkDataLoadingComplete() {
      // 至少需要基本信息加载完成
      if (this.apiStatus.recipe) {
        this.loading = false
      }
    },
    // 加载默认数据
    loadDefaultData() {
      this.recipe = {
        id: this.recipeId,
        name: '红烧肉',
        description: '经典家常菜，肥而不腻，色泽红亮，口感醇厚。采用传统工艺制作，保留了食材的原汁原味，同时入味且香气四溢。',
        price: 38.00,
        image_url: '下载.jpg',
        category: '川菜',
        cook_time: '45分钟',
        rating: 4.5,
        status: 1
      }
      
      // 重置为默认食材、步骤和营养信息
      this.ingredients = [
        { name: '猪五花肉', amount: '500g' },
        { name: '生姜', amount: '3片' },
        { name: '大蒜', amount: '2瓣' },
        { name: '八角', amount: '2个' },
        { name: '桂皮', amount: '1小块' },
        { name: '干辣椒', amount: '2个' },
        { name: '酱油', amount: '3勺' },
        { name: '料酒', amount: '2勺' },
        { name: '白糖', amount: '1勺' }
      ]
      
      this.cookingSteps = [
        '将五花肉切成大小均匀的块，放入冷水锅中焯水，去除血水和杂质。',
        '热锅凉油，放入八角、桂皮等香料爆香。',
        '放入焯水后的肉块，转大火煸炒至肉块表面金黄。',
        '加入适量酱油、料酒、白糖，翻炒均匀。',
        '加入没过肉块的开水，大火烧开后转小火，盖上锅盖焖煮40分钟。',
        '待汤汁收浓，撒上葱花即可出锅。'
      ]
      
      this.nutritionInfo = [
        { name: '热量', value: '298 kcal' },
        { name: '蛋白质', value: '12g' },
        { name: '脂肪', value: '24g' },
        { name: '碳水化合物', value: '8g' }
      ]
      
      // 加载默认推荐数据
      this.loadDefaultRelatedRecipes()
      
      // 更新API状态
      this.apiStatus.recipe = true
      this.loading = false
    }
  },
  watch: {
    // 监听路由参数变化，当ID变化时重新加载数据
    '$route.params.id': function(newId, oldId) {
      if (newId !== oldId) {
        this.recipeId = newId
        this.recipe = null
        this.loading = true
        this.fetchRecipeDetail()
        this.fetchRelatedRecipes()
      }
    }
  }
}
</script>

<style scoped>
.recipe-detail-container {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
}

.recipe-card {
  margin-bottom: 20px;
}

.loading-container {
  padding: 20px;
}

.recipe-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 20px;
}

.recipe-title h1 {
  margin: 0 0 10px 0;
  font-size: 28px;
  color: #303133;
}

.recipe-rating {
  display: flex;
  align-items: center;
}

.cook-time {
  margin-left: 15px;
  color: #606266;
}

.recipe-banner {
  display: flex;
  margin-bottom: 30px;
}

.recipe-image {
  width: 50%;
  height: 300px;
  object-fit: cover;
  border-radius: 4px;
}

.recipe-brief {
  width: 50%;
  padding-left: 20px;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}

.recipe-category {
  margin-bottom: 15px;
}

.recipe-description {
  flex-grow: 1;
  line-height: 1.6;
  color: #606266;
}

.recipe-price {
  font-size: 18px;
  margin-top: 20px;
}

.price-label {
  color: #909399;
}

.price-value {
  color: #f56c6c;
  font-weight: bold;
  margin-left: 5px;
}

.recipe-ingredients {
  margin-bottom: 30px;
}

.ingredient-item {
  background-color: #f5f7fa;
  padding: 10px;
  border-radius: 4px;
  margin-bottom: 10px;
}

.ingredient-name {
  color: #303133;
  font-weight: bold;
}

.ingredient-amount {
  color: #606266;
  float: right;
}

.recipe-steps {
  margin-bottom: 30px;
}

.recipe-nutrition {
  margin-bottom: 30px;
}

.nutrition-item {
  text-align: center;
  background-color: #f5f7fa;
  padding: 15px 10px;
  border-radius: 4px;
}

.nutrition-value {
  font-size: 18px;
  font-weight: bold;
  color: #409EFF;
  margin-bottom: 5px;
}

.nutrition-name {
  color: #606266;
}

.recipe-reviews {
  margin-bottom: 30px;
}

.no-reviews {
  text-align: center;
  color: #909399;
  padding: 20px;
}

.review-item {
  display: flex;
  padding: 15px 0;
  border-bottom: 1px solid #EBEEF5;
}

.review-avatar {
  margin-right: 15px;
}

.review-content {
  flex-grow: 1;
}

.review-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 5px;
}

.review-name {
  font-weight: bold;
  color: #303133;
}

.review-date {
  color: #909399;
  font-size: 12px;
}

.review-rating {
  margin-bottom: 10px;
}

.review-text {
  color: #606266;
  line-height: 1.6;
}

.add-review {
  margin-top: 30px;
  background-color: #f5f7fa;
  padding: 20px;
  border-radius: 4px;
}

.add-review h3 {
  margin-top: 0;
  margin-bottom: 15px;
  color: #303133;
}

.review-rating-input {
  display: flex;
  align-items: center;
  margin-bottom: 15px;
}

.review-rating-input span {
  margin-right: 10px;
  color: #606266;
}

.review-form {
  margin-top: 15px;
}

.review-form .el-button {
  margin-top: 15px;
}

.recipe-recommendations {
  margin-top: 40px;
}

.recipe-recommendations h3 {
  margin-bottom: 20px;
  color: #303133;
}

.recommendation-card {
  cursor: pointer;
  transition: transform 0.3s;
}

.recommendation-card:hover {
  transform: translateY(-5px);
}

.recommendation-image {
  width: 100%;
  height: 150px;
  object-fit: cover;
}

.recommendation-info {
  padding: 10px 0;
}

.recommendation-name {
  font-weight: bold;
  margin-bottom: 5px;
}

.recommendation-category {
  margin-top: 5px;
}

.error-card {
  text-align: center;
  padding: 40px;
}

.error-message i {
  font-size: 48px;
  color: #F56C6C;
  margin-bottom: 20px;
}

.error-message p {
  font-size: 18px;
  color: #606266;
  margin-bottom: 20px;
}

@media print {
  .recipe-actions, 
  .recipe-reviews, 
  .recipe-recommendations, 
  .add-review {
    display: none;
  }
}

@media (max-width: 768px) {
  .recipe-banner {
    flex-direction: column;
  }
  
  .recipe-image,
  .recipe-brief {
    width: 100%;
  }
  
  .recipe-brief {
    padding-left: 0;
    padding-top: 20px;
  }

  .recipe-header {
    flex-direction: column;
  }

  .recipe-actions {
    margin-top: 15px;
    width: 100%;
    display: flex;
    justify-content: space-between;
  }
}
</style> 