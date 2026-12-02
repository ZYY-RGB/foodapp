<template>
  <div class="recipe-management">
    <div class="page-header">
      <div>
        <h2>菜谱管理</h2>
        <p class="page-description">管理所有菜谱信息，包括添加、编辑、删除菜谱等操作</p>
      </div>
      <el-button type="primary" icon="el-icon-plus" @click="handleAddRecipe">
        添加菜谱
      </el-button>
    </div>
    
    <el-card class="filter-container">
      <el-form :inline="true" :model="filterForm" class="filter-form">
        <el-form-item label="菜谱名称">
          <el-input v-model="filterForm.name" placeholder="请输入菜谱名称" clearable></el-input>
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="filterForm.category" placeholder="请选择分类" clearable>
            <el-option v-for="item in categoryOptions" :key="item.value" :label="item.label" :value="item.value"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="排序方式">
          <el-select v-model="filterForm.sort" placeholder="请选择排序方式">
            <el-option label="添加时间 - 降序" value="time-desc"></el-option>
            <el-option label="添加时间 - 升序" value="time-asc"></el-option>
            <el-option label="评分 - 高到低" value="rate-desc"></el-option>
            <el-option label="评分 - 低到高" value="rate-asc"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="el-icon-search" @click="handleSearch">搜索</el-button>
          <el-button plain @click="resetFilter">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>
    
    <el-card class="table-container">
      <div slot="header" class="table-header">
        <span>菜谱列表</span>
        <div class="header-operations">
          <el-button size="small" type="primary" plain icon="el-icon-refresh" @click="fetchRecipeList">刷新</el-button>
          <el-button size="small" type="danger" plain icon="el-icon-delete" @click="batchDelete" :disabled="selection.length === 0">批量删除</el-button>
        </div>
      </div>
      
      <el-table
        v-loading="loading"
        :data="recipeList"
        border
        style="width: 100%"
        ref="recipeTable"
        @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55"></el-table-column>
        <el-table-column prop="id" label="ID" width="80"></el-table-column>
        <el-table-column label="菜谱图片" width="120">
          <template slot-scope="scope">
            <el-image 
              :src="getImageUrl(scope.row.image_url || scope.row.imageUrl)" 
              style="width: 80px; height: 80px"
              fit="cover">
              <div slot="error" class="image-error">
                <i class="el-icon-picture-outline"></i>
              </div>
            </el-image>
          </template>
        </el-table-column>
        <el-table-column prop="name" label="菜谱名称" min-width="150"></el-table-column>
        <el-table-column prop="category" label="分类" width="100"></el-table-column>
        <el-table-column label="评分" width="120">
          <template slot-scope="scope">
            <div>
              <el-rate v-model="scope.row.rating" disabled show-score text-color="#ff9900"></el-rate>
              <span style="font-size: 12px; color: #999;" v-if="typeof scope.row.rating !== 'undefined'">
                {{Number(scope.row.rating).toFixed(1)}}
              </span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="烹饪时间" width="120">
          <template slot-scope="scope">
            <span>{{ scope.row.cookTime || scope.row.cook_time || '未设置' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="添加时间" width="170">
          <template slot-scope="scope">
            <span>{{ formatDateTime(scope.row.createTime || scope.row.create_time) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="280" fixed="right">
          <template slot-scope="scope">
            <el-button size="mini" type="primary" @click="handleView(scope.row)">查看</el-button>
            <el-button size="mini" type="success" @click="handleIngredients(scope.row)">食材</el-button>
            <el-button size="mini" type="warning" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button size="mini" type="danger" @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <div class="pagination-container">
        <el-pagination
          background
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
          :current-page="pagination.currentPage"
          :page-sizes="[10, 20, 30, 50]"
          :page-size="pagination.pageSize"
          layout="total, sizes, prev, pager, next, jumper"
          :total="pagination.total">
        </el-pagination>
      </div>
    </el-card>
    
    <!-- 查看食材对话框 -->
    <el-dialog title="菜谱食材" :visible.sync="ingredientDialogVisible" width="600px">
      <el-table :data="recipeIngredients" border style="width: 100%">
        <el-table-column prop="name" label="食材名称" width="120"></el-table-column>
        <el-table-column prop="amount" label="用量"></el-table-column>
        <el-table-column prop="category" label="分类"></el-table-column>
      </el-table>
    </el-dialog>
    
    <!-- 添加/编辑菜谱对话框 -->
    <el-dialog :title="dialogTitle" :visible.sync="dialogVisible" width="600px">
      <el-form ref="recipeForm" :model="recipeForm" :rules="recipeRules" label-width="100px">
        <el-form-item label="菜谱名称" prop="name">
          <el-input v-model="recipeForm.name" placeholder="请输入菜谱名称"></el-input>
        </el-form-item>
        <el-form-item label="分类" prop="category">
          <el-select v-model="recipeForm.category" placeholder="请选择分类" style="width: 100%;">
            <el-option v-for="item in categoryOptions" :key="item.value" :label="item.label" :value="item.value"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="烹饪时间" prop="cookTime">
          <el-input v-model="recipeForm.cookTime" placeholder="请输入烹饪时间"></el-input>
        </el-form-item>
        <el-form-item label="评分" prop="rating">
          <el-rate v-model="recipeForm.rating" show-text></el-rate>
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
      <div slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="submitRecipeForm">确 定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import axios from 'axios'

export default {
  name: 'RecipeManagement',
  data() {
    return {
      // 表格数据
      recipeList: [],
      loading: false,
      selection: [],
      
      // 食材数据
      recipeIngredients: [],
      ingredientDialogVisible: false,
      
      // 筛选表单
      filterForm: {
        name: '',
        category: '',
        sort: 'time-desc'
      },
      
      // 分页
      pagination: {
        currentPage: 1,
        pageSize: 10,
        total: 0
      },
      
      // 对话框
      dialogVisible: false,
      dialogType: 'add', // add或edit
      
      // 表单
      recipeForm: {
        id: null,
        name: '',
        description: '',
        image_url: '',
        rating: 5,
        cookTime: '',
        category: ''
      },
      
      // 表单验证规则
      recipeRules: {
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
        ],
        rating: [
          { required: true, message: '请选择评分', trigger: 'change' }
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
      
      // 图片映射
      imageMap: {
        '下载.jpg': require('@/assets/下载.jpg'),
        '下载1.jpg': require('@/assets/下载1.jpg'),
        '下载2.jpg': require('@/assets/下载2.jpg')
      }
    }
  },
  computed: {
    dialogTitle() {
      return this.dialogType === 'add' ? '添加菜谱' : '编辑菜谱'
    }
  },
  created() {
    this.fetchRecipeList();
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
    
    // 格式化日期
    formatDateTime(dateString) {
      if (!dateString) return '';
      
      try {
        const date = new Date(dateString);
        if (!isNaN(date.getTime())) {
          return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')} ${String(date.getHours()).padStart(2, '0')}:${String(date.getMinutes()).padStart(2, '0')}:${String(date.getSeconds()).padStart(2, '0')}`;
        }
        
        // 如果已经是合适格式，直接返回
        return dateString;
      } catch (e) {
        return dateString || '';
      }
    },
    
    // 选择改变
    handleSelectionChange(val) {
      this.selection = val;
    },
    
    // 分页大小改变
    handleSizeChange(val) {
      this.pagination.pageSize = val;
      this.fetchRecipeList();
    },
    
    // 当前页改变
    handleCurrentChange(val) {
      this.pagination.currentPage = val;
      this.fetchRecipeList();
    },
    
    // 搜索
    handleSearch() {
      this.pagination.currentPage = 1;
      this.fetchRecipeList();
    },
    
    // 重置筛选
    resetFilter() {
      this.filterForm = {
        name: '',
        category: '',
        sort: 'time-desc'
      };
      this.pagination.currentPage = 1;
      this.fetchRecipeList();
    },
    
    // 添加菜谱
    handleAddRecipe() {
      this.dialogType = 'add';
      this.resetRecipeForm();
      
      // 设置默认值
      this.recipeForm.rating = 5;
      this.recipeForm.cookTime = '45分钟';
      this.recipeForm.category = this.categoryOptions[0].value;
      
      this.dialogVisible = true;
    },
    
    // 查看菜谱
    handleView(row) {
      this.$router.push(`/recipe/${row.id}`);
    },
    
    // 查看食材
    handleIngredients(row) {
      this.loading = true;
      
      // 获取菜谱的食材列表
      axios.get(`/api/food/recipe/${row.id}/ingredients`)
        .then(response => {
          this.recipeIngredients = response.data || [];
          this.ingredientDialogVisible = true;
        })
        .catch(() => {
          this.$message.error('获取食材信息失败');
        })
        .finally(() => {
          this.loading = false;
        });
    },
    
    // 编辑菜谱
    handleEdit(row) {
      this.dialogType = 'edit';
      this.recipeForm = { 
        id: row.id,
        name: row.name,
        description: row.description,
        image_url: row.image_url,
        rating: parseFloat(row.rating),
        cookTime: row.cookTime || row.cook_time,
        category: row.category
      };
      this.dialogVisible = true;
    },
    
    // 删除菜谱
    handleDelete(row) {
      this.$confirm(`确定要删除菜谱"${row.name}"吗?`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        // 显示加载状态
        const loading = this.$loading({
          lock: true,
          text: '正在删除...',
          spinner: 'el-icon-loading',
          background: 'rgba(0, 0, 0, 0.7)'
        });
        
        // 调用删除API
        axios.delete(`/api/recipe/delete/${row.id}`)
          .then(() => {
            loading.close();
            this.$message.success('删除成功!');
            this.fetchRecipeList();
          })
          .catch(error => {
            loading.close();
            this.$message.error('删除失败: ' + (error.response && error.response.data && error.response.data.message || error.message));
          });
      }).catch(() => {
        // 用户取消删除，不做操作
      });
    },
    
    // 批量删除
    batchDelete() {
      if (this.selection.length === 0) {
        this.$message.warning('请先选择要删除的项目');
        return;
      }
      
      this.$confirm(`确定要删除选中的 ${this.selection.length} 项吗?`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        // 显示加载状态
        const loading = this.$loading({
          lock: true,
          text: '正在批量删除...',
          spinner: 'el-icon-loading',
          background: 'rgba(0, 0, 0, 0.7)'
        });
        
        // 获取要删除的ID列表
        const ids = this.selection.map(item => item.id);
        const idStr = ids.join(',');
        
        // 调用批量删除API
        axios.delete(`/api/recipe/batchDelete?ids=${idStr}`)
          .then(() => {
            loading.close();
            this.$message.success(`成功删除了 ${this.selection.length} 项!`);
            this.fetchRecipeList();
          })
          .catch(error => {
            loading.close();
            this.$message.error('批量删除失败: ' + (error.response && error.response.data && error.response.data.message || error.message));
          });
      }).catch(() => {
        // 用户取消删除，不做操作
      });
    },
    
    // 重置表单
    resetRecipeForm() {
      this.recipeForm = {
        id: null,
        name: '',
        description: '',
        image_url: '',
        rating: 5,
        cookTime: '',
        category: ''
      };
      
      if (this.$refs.recipeForm) {
        this.$refs.recipeForm.resetFields();
      }
    },
    
    // 提交表单
    submitRecipeForm() {
      this.$refs.recipeForm.validate(valid => {
        if (valid) {
          // 显示加载状态
          const loading = this.$loading({
            lock: true,
            text: this.dialogType === 'add' ? '正在添加...' : '正在更新...',
            spinner: 'el-icon-loading',
            background: 'rgba(0, 0, 0, 0.7)'
          });
          
          // 确保必要的字段都有值
          if (!this.recipeForm.image_url) {
            this.recipeForm.image_url = '/assets/下载.jpg';
          }
          
          // 准备提交的数据
          const recipeData = {
            ...this.recipeForm
          };
          
          // 根据类型决定调用哪个API
          const apiUrl = this.dialogType === 'add' ? '/api/recipe/add' : '/api/recipe/update';
          
          // 调用API
          axios.post(apiUrl, recipeData)
            .then(() => {
              loading.close();
              this.$message.success(this.dialogType === 'add' ? '添加成功!' : '更新成功!');
              this.dialogVisible = false;
              this.fetchRecipeList();
            })
            .catch(error => {
              loading.close();
              this.$message.error((error.response && error.response.data && error.response.data.message) || (this.dialogType === 'add' ? '添加失败!' : '更新失败!'));
            });
        } else {
          return false;
        }
      });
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
    
    // 获取菜谱列表
    fetchRecipeList() {
      this.loading = true;
      
      // 直接使用模拟数据 (临时方案，解决接口404问题)
      setTimeout(() => {
        this.recipeList = [
          { id: 1, name: '红烧肉', category: '川菜', cook_time: '45分钟', rating: 4.5, description: '经典家常菜，肥而不腻，色泽红亮，口感醇厚。', image_url: '/assets/下载.jpg', createTime: '2023-05-22 16:30:38', status: 1 },
          { id: 2, name: '麻婆豆腐', category: '川菜', cook_time: '30分钟', rating: 4.6, description: '麻辣鲜香，下饭神器。', image_url: '/assets/下载1.jpg', createTime: '2023-05-22 16:30:38', status: 1 },
          { id: 3, name: '宫保鸡丁', category: '川菜', cook_time: '25分钟', rating: 4.8, description: '鲜香辣爽，口感丰富。', image_url: '/assets/下载2.jpg', createTime: '2023-05-22 16:30:38', status: 1 },
          { id: 4, name: '清蒸鱼', category: '粤菜', cook_time: '20分钟', rating: 4.7, description: '鲜嫩可口，保留食材原汁原味。', image_url: '/assets/下载.jpg', createTime: '2023-05-22 16:30:38', status: 1 },
          { id: 5, name: '东坡肉', category: '江浙菜', cook_time: '90分钟', rating: 4.9, description: '色泽红润，肥而不腻，入口即化。', image_url: '/assets/下载1.jpg', createTime: '2023-05-22 16:30:38', status: 1 }
        ];
        this.pagination.total = this.recipeList.length;
        this.loading = false;
      }, 500); // 增加500ms延迟模拟网络请求

      // 注意：等后端API准备好后，用以下代码替换上面的模拟数据代码
      /*
      axios.get('/api/recipe/list')
        .then(response => {
          // 处理真实API响应
        })
        .catch(error => {
          // 处理错误
        })
        .finally(() => {
          this.loading = false;
        });
      */
    },
  }
}
</script>

<style scoped>
.recipe-management {
  padding: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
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

.filter-container {
  margin-bottom: 20px;
}

.filter-form {
  display: flex;
  flex-wrap: wrap;
}

.table-container {
  margin-bottom: 20px;
}

.table-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.pagination-container {
  margin-top: 20px;
  text-align: right;
}

.image-error {
  display: flex;
  justify-content: center;
  align-items: center;
  width: 100%;
  height: 100%;
  background-color: #f5f7fa;
  color: #909399;
  font-size: 30px;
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