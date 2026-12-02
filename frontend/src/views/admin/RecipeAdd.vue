<template>
  <div class="recipe-add">
    <div class="page-header">
      <h2>添加菜谱</h2>
      <p class="page-description">创建新菜谱，包括基本信息、食材和烹饪步骤</p>
    </div>
    
    <el-steps :active="activeStep" finish-status="success" simple style="margin-bottom: 20px;">
      <el-step title="基本信息"></el-step>
      <el-step title="食材配料"></el-step>
      <el-step title="烹饪步骤"></el-step>
      <el-step title="营养信息"></el-step>
    </el-steps>
    
    <!-- 步骤1: 基本信息 -->
    <el-card v-if="activeStep === 0" class="form-container">
      <div slot="header">
        <span>菜谱基本信息</span>
      </div>
      
      <el-form ref="basicForm" :model="recipeForm" :rules="basicRules" label-width="100px">
        <el-form-item label="菜谱名称" prop="name">
          <el-input v-model="recipeForm.name" placeholder="请输入菜谱名称"></el-input>
        </el-form-item>
        <el-form-item label="分类" prop="category">
          <el-select v-model="recipeForm.category" placeholder="请选择分类" style="width: 100%;">
            <el-option v-for="item in categoryOptions" :key="item.value" :label="item.label" :value="item.value"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="烹饪时间" prop="cookTime">
          <el-input v-model="recipeForm.cookTime" placeholder="请输入烹饪时间，例如：45分钟"></el-input>
        </el-form-item>
        <el-form-item label="难度" prop="difficulty">
          <el-rate v-model="recipeForm.difficulty" :max="3" show-text :texts="['简单', '适中', '困难']"></el-rate>
        </el-form-item>
        <el-form-item label="菜谱描述" prop="description">
          <el-input type="textarea" v-model="recipeForm.description" :rows="4" placeholder="请输入菜谱描述"></el-input>
        </el-form-item>
        <el-form-item label="菜谱图片">
          <el-upload
            class="upload-container"
            action="/api/upload"
            :show-file-list="false"
            :on-success="handleUploadSuccess"
            :before-upload="beforeUpload">
            <img v-if="recipeForm.image_url" :src="getImageUrl(recipeForm.image_url)" class="preview-image">
            <i v-else class="el-icon-plus upload-icon"></i>
            <div class="upload-text">点击上传图片</div>
          </el-upload>
        </el-form-item>
      </el-form>
      
      <div class="form-actions">
        <el-button type="primary" @click="nextStep">下一步</el-button>
      </div>
    </el-card>
    
    <!-- 步骤2: 食材配料 -->
    <el-card v-if="activeStep === 1" class="form-container">
      <div slot="header" class="card-header">
        <span>食材配料</span>
        <el-button type="text" @click="addIngredient">添加食材</el-button>
      </div>
      
      <el-table :data="recipeForm.ingredients" border style="width: 100%">
        <el-table-column label="食材名称" width="180">
          <template slot-scope="scope">
            <el-select v-model="scope.row.ingredient_id" filterable placeholder="选择或搜索食材" style="width: 100%;">
              <el-option
                v-for="item in ingredientOptions"
                :key="item.id"
                :label="item.name"
                :value="item.id">
                <span>{{ item.name }}</span>
                <span style="float: right; color: #8492a6; font-size: 13px">{{ item.category }}</span>
              </el-option>
            </el-select>
          </template>
        </el-table-column>
        <el-table-column label="用量">
          <template slot-scope="scope">
            <el-input v-model="scope.row.amount" placeholder="例如：100g"></el-input>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100">
          <template slot-scope="scope">
            <el-button type="danger" icon="el-icon-delete" circle size="mini" @click="removeIngredient(scope.$index)"></el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <div class="form-actions">
        <el-button @click="prevStep">上一步</el-button>
        <el-button type="primary" @click="nextStep">下一步</el-button>
      </div>
    </el-card>
    
    <!-- 步骤3: 烹饪步骤 -->
    <el-card v-if="activeStep === 2" class="form-container">
      <div slot="header" class="card-header">
        <span>烹饪步骤</span>
        <el-button type="text" @click="addCookingStep">添加步骤</el-button>
      </div>
      
      <div v-for="(step, index) in recipeForm.cookingSteps" :key="index" class="cooking-step">
        <div class="step-header">
          <h3>步骤 {{ index + 1 }}</h3>
          <el-button type="danger" icon="el-icon-delete" circle size="mini" @click="removeCookingStep(index)"></el-button>
        </div>
        <el-input
          type="textarea"
          v-model="step.description"
          :rows="3"
          :placeholder="`请输入步骤${index + 1}的详细描述`">
        </el-input>
      </div>
      
      <div class="form-actions">
        <el-button @click="prevStep">上一步</el-button>
        <el-button type="primary" @click="nextStep">下一步</el-button>
      </div>
    </el-card>
    
    <!-- 步骤4: 营养信息 -->
    <el-card v-if="activeStep === 3" class="form-container">
      <div slot="header" class="card-header">
        <span>营养信息</span>
        <el-button type="text" @click="addNutrition">添加营养素</el-button>
      </div>
      
      <el-table :data="recipeForm.nutritionInfo" border style="width: 100%">
        <el-table-column label="营养素名称" width="180">
          <template slot-scope="scope">
            <el-select v-model="scope.row.name" placeholder="选择营养素" style="width: 100%;">
              <el-option
                v-for="item in nutritionOptions"
                :key="item.value"
                :label="item.label"
                :value="item.value">
              </el-option>
            </el-select>
          </template>
        </el-table-column>
        <el-table-column label="含量">
          <template slot-scope="scope">
            <el-input v-model="scope.row.value" placeholder="例如：100kcal"></el-input>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100">
          <template slot-scope="scope">
            <el-button type="danger" icon="el-icon-delete" circle size="mini" @click="removeNutrition(scope.$index)"></el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <div class="form-actions">
        <el-button @click="prevStep">上一步</el-button>
        <el-button type="primary" @click="submitRecipe">保存菜谱</el-button>
      </div>
    </el-card>
  </div>
</template>

<script>
// 暂时注释掉axios导入，因为在模拟数据状态下不需要使用它
// 当启用API调用时取消此注释
// import axios from 'axios'

export default {
  name: 'RecipeAdd',
  data() {
    return {
      activeStep: 0,
      
      // 菜谱表单
      recipeForm: {
        name: '',
        description: '',
        image_url: '',
        category: '',
        cookTime: '',
        difficulty: 1,
        ingredients: [],
        cookingSteps: [],
        nutritionInfo: []
      },
      
      // 基本信息验证规则
      basicRules: {
        name: [
          { required: true, message: '请输入菜谱名称', trigger: 'blur' },
          { min: 2, max: 30, message: '长度在 2 到 30 个字符', trigger: 'blur' }
        ],
        description: [
          { required: true, message: '请输入菜谱描述', trigger: 'blur' },
          { min: 10, max: 500, message: '长度在 10 到 500 个字符', trigger: 'blur' }
        ],
        cookTime: [
          { required: true, message: '请输入烹饪时间', trigger: 'blur' }
        ],
        category: [
          { required: true, message: '请选择菜谱分类', trigger: 'change' }
        ]
      },
      
      // 分类选项
      categoryOptions: [
        { value: '川菜', label: '川菜' },
        { value: '粤菜', label: '粤菜' },
        { value: '湘菜', label: '湘菜' },
        { value: '东北菜', label: '东北菜' },
        { value: '江浙菜', label: '江浙菜' },
        { value: '西北菜', label: '西北菜' },
        { value: '京菜', label: '京菜' },
        { value: '海鲜', label: '海鲜' },
        { value: '火锅', label: '火锅' },
        { value: '家常菜', label: '家常菜' }
      ],
      
      // 食材选项
      ingredientOptions: [],
      
      // 营养素选项
      nutritionOptions: [
        { value: '热量', label: '热量' },
        { value: '蛋白质', label: '蛋白质' },
        { value: '脂肪', label: '脂肪' },
        { value: '碳水化合物', label: '碳水化合物' },
        { value: '纤维素', label: '纤维素' },
        { value: '维生素A', label: '维生素A' },
        { value: '维生素C', label: '维生素C' },
        { value: '维生素E', label: '维生素E' },
        { value: '钙', label: '钙' },
        { value: '铁', label: '铁' },
        { value: '钠', label: '钠' }
      ],
      
      // 图片映射
      imageMap: {
        '下载.jpg': require('@/assets/下载.jpg'),
        '下载1.jpg': require('@/assets/下载1.jpg'),
        '下载2.jpg': require('@/assets/下载2.jpg')
      }
    }
  },
  created() {
    // 设置默认值
    this.recipeForm.category = this.categoryOptions[0].value;
    this.recipeForm.cookTime = '45分钟';
    
    // 获取食材列表
    this.fetchIngredients();
  },
  methods: {
    // 获取图片URL
    getImageUrl(url) {
      if (!url) return require('@/assets/下载.jpg');
      
      // 检查URL是否包含特定字符串
      if (url.includes('/assets/')) {
        // 从URL中提取文件名
        const fileName = url.split('/').pop();
        
        // 尝试从imageMap中获取资源
        if (this.imageMap[fileName]) {
          return this.imageMap[fileName];
        }
      }
      
      // 直接检查是否在imageMap中
      if (this.imageMap[url]) {
        return this.imageMap[url];
      }
      
      // 如果URL已经是完整路径
      if (url.startsWith('http') || url.startsWith('/api/')) {
        return url;
      }
      
      // 默认返回默认图片
      return require('@/assets/下载.jpg');
    },
    
    // 获取食材列表
    fetchIngredients() {
      // 直接使用模拟数据 (临时方案，解决接口404问题)
      console.log('使用模拟食材数据');
      this.ingredientOptions = [
        { id: 1, name: '猪肉', category: '肉类' },
        { id: 2, name: '生姜', category: '调料' },
        { id: 3, name: '大蒜', category: '调料' },
        { id: 4, name: '八角', category: '香料' },
        { id: 5, name: '桂皮', category: '香料' },
        { id: 6, name: '干辣椒', category: '调料' },
        { id: 7, name: '酱油', category: '调味品' },
        { id: 8, name: '料酒', category: '调味品' },
        { id: 9, name: '白糖', category: '调味品' },
        { id: 10, name: '豆腐', category: '豆制品' },
        { id: 11, name: '鸡肉', category: '肉类' },
        { id: 12, name: '牛肉', category: '肉类' },
        { id: 13, name: '青椒', category: '蔬菜' },
        { id: 14, name: '土豆', category: '蔬菜' },
        { id: 15, name: '洋葱', category: '蔬菜' },
        { id: 16, name: '胡萝卜', category: '蔬菜' }
      ];
      
      // 注意：等后端API准备好后，取消注释下面的代码
      /*
      axios.get('/api/ingredient/list')
        .then(response => {
          if (response.data && Array.isArray(response.data)) {
            this.ingredientOptions = response.data.map(item => ({
              id: item.id,
              name: item.name,
              category: item.category || '其他'
            }));
          } else if (response.data && Array.isArray(response.data.content)) {
            this.ingredientOptions = response.data.content.map(item => ({
              id: item.id,
              name: item.name,
              category: item.category || '其他'
            }));
          } else {
            // 使用备用模拟数据
            this.useBackupIngredientData();
          }
        })
        .catch(error => {
          console.error('获取食材列表失败:', error);
          this.useBackupIngredientData();
        });
      */
    },
    
    // 上传前检查
    beforeUpload(file) {
      const isImage = file.type === 'image/jpeg' || file.type === 'image/png' || file.type === 'image/jpg' || file.type === 'image/gif';
      const isLt2M = file.size / 1024 / 1024 < 2;
      
      if (!isImage) {
        this.$message.error('上传图片只能是 JPG/PNG/GIF 格式!');
      }
      if (!isLt2M) {
        this.$message.error('上传图片大小不能超过 2MB!');
      }
      return isImage && isLt2M;
    },
    
    // 上传成功回调
    handleUploadSuccess(res) {
      if (res.success) {
        this.recipeForm.image_url = res.data || res.url || '/assets/下载.jpg';
        this.$message.success('图片上传成功');
      } else {
        this.$message.error('上传图片失败: ' + (res.message || '未知错误'));
        this.recipeForm.image_url = '/assets/下载.jpg';
      }
    },
    
    // 下一步
    nextStep() {
      if (this.activeStep === 0) {
        // 验证基本信息表单
        this.$refs.basicForm.validate(valid => {
          if (valid) {
            this.activeStep++;
          } else {
            this.$message.warning('请完成所有必填项');
          }
        });
      } else {
        this.activeStep++;
      }
    },
    
    // 上一步
    prevStep() {
      this.activeStep--;
    },
    
    // 添加食材
    addIngredient() {
      this.recipeForm.ingredients.push({
        ingredient_id: '',
        amount: ''
      });
    },
    
    // 移除食材
    removeIngredient(index) {
      this.recipeForm.ingredients.splice(index, 1);
    },
    
    // 添加烹饪步骤
    addCookingStep() {
      this.recipeForm.cookingSteps.push({
        step_number: this.recipeForm.cookingSteps.length + 1,
        description: ''
      });
    },
    
    // 移除烹饪步骤
    removeCookingStep(index) {
      this.recipeForm.cookingSteps.splice(index, 1);
      
      // 重新编号
      this.recipeForm.cookingSteps.forEach((step, idx) => {
        step.step_number = idx + 1;
      });
    },
    
    // 添加营养信息
    addNutrition() {
      this.recipeForm.nutritionInfo.push({
        name: '',
        value: ''
      });
    },
    
    // 移除营养信息
    removeNutrition(index) {
      this.recipeForm.nutritionInfo.splice(index, 1);
    },
    
    // 提交菜谱
    submitRecipe() {
      // 显示加载状态
      const loading = this.$loading({
        lock: true,
        text: '正在保存菜谱...',
        spinner: 'el-icon-loading',
        background: 'rgba(0, 0, 0, 0.7)'
      });
      
      // 确保必要的字段都有值
      if (!this.recipeForm.image_url) {
        this.recipeForm.image_url = '/assets/下载.jpg';
      }
      
      // 模拟提交成功 (临时方案，解决接口404问题)
      setTimeout(() => {
        loading.close();
        this.$message.success('菜谱添加成功!');
        console.log('模拟提交菜谱数据:', this.recipeForm);
        
        // 跳转到菜谱管理页面
        this.$router.push('/admin/recipe');
      }, 1000);
      
      // 注意：等后端API准备好后，取消注释下面的代码
      /*
      // 调用API保存菜谱
      axios.post('/api/recipe/add/full', this.recipeForm)
        .then(() => {
          loading.close();
          this.$message.success('菜谱添加成功!');
          
          // 跳转到菜谱管理页面
          this.$router.push('/admin/recipe');
        })
        .catch(error => {
          loading.close();
          console.error('添加菜谱失败:', error);
          this.$message.error('添加菜谱失败: ' + (error.response && error.response.data && error.response.data.message || error.message));
        });
      */
    }
  }
}
</script>

<style scoped>
.recipe-add {
  padding: 20px;
}

.page-header {
  margin-bottom: 20px;
}

.page-header h2 {
  margin: 0;
  font-size: 24px;
  color: #303133;
}

.page-description {
  margin: 8px 0 0 0;
  font-size: 14px;
  color: #909399;
}

.form-container {
  margin-bottom: 20px;
}

.form-actions {
  margin-top: 20px;
  text-align: right;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.cooking-step {
  margin-bottom: 20px;
  padding: 15px;
  border: 1px solid #ebeef5;
  border-radius: 4px;
  background-color: #f9f9f9;
}

.step-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.step-header h3 {
  margin: 0;
  font-size: 16px;
  color: #303133;
}

.upload-container {
  width: 200px;
  height: 200px;
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
}

.upload-container:hover {
  border-color: #409EFF;
}

.preview-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.upload-icon {
  font-size: 28px;
  color: #8c939d;
}

.upload-text {
  margin-top: 8px;
  color: #606266;
  font-size: 14px;
}
</style> 