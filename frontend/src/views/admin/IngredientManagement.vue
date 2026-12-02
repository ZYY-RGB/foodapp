<template>
  <div class="ingredient-management">
    <div class="page-header">
      <div>
        <h2>食材管理</h2>
        <p class="page-description">管理所有食材信息，包括添加、编辑、删除食材等操作</p>
      </div>
      <el-button type="primary" icon="el-icon-plus" @click="handleAddIngredient">
        添加食材
      </el-button>
    </div>
    
    <el-card class="filter-container">
      <el-form :inline="true" :model="filterForm" class="filter-form">
        <el-form-item label="食材名称">
          <el-input v-model="filterForm.name" placeholder="请输入食材名称" clearable></el-input>
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="filterForm.category" placeholder="请选择分类" clearable>
            <el-option v-for="item in categoryOptions" :key="item.value" :label="item.label" :value="item.value"></el-option>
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
        <span>食材列表</span>
        <div class="header-operations">
          <el-button size="small" type="primary" plain icon="el-icon-refresh" @click="fetchIngredientList">刷新</el-button>
          <el-button size="small" type="danger" plain icon="el-icon-delete" @click="batchDelete" :disabled="selection.length === 0">批量删除</el-button>
        </div>
      </div>
      
      <el-table
        v-loading="loading"
        :data="ingredientList"
        border
        style="width: 100%"
        ref="ingredientTable"
        @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55"></el-table-column>
        <el-table-column prop="id" label="ID" width="80"></el-table-column>
        <el-table-column prop="name" label="食材名称" min-width="150"></el-table-column>
        <el-table-column prop="category" label="分类" width="120"></el-table-column>
        <el-table-column label="添加时间" width="170">
          <template slot-scope="scope">
            <span>{{ formatDateTime(scope.row.createTime || scope.row.create_time) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template slot-scope="scope">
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
    
    <!-- 添加/编辑食材对话框 -->
    <el-dialog :title="dialogTitle" :visible.sync="dialogVisible" width="500px">
      <el-form ref="ingredientForm" :model="ingredientForm" :rules="ingredientRules" label-width="100px">
        <el-form-item label="食材名称" prop="name">
          <el-input v-model="ingredientForm.name" placeholder="请输入食材名称"></el-input>
        </el-form-item>
        <el-form-item label="分类" prop="category">
          <el-select v-model="ingredientForm.category" placeholder="请选择分类" style="width: 100%;">
            <el-option v-for="item in categoryOptions" :key="item.value" :label="item.label" :value="item.value"></el-option>
          </el-select>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="submitIngredientForm">确 定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import axios from 'axios'

export default {
  name: 'IngredientManagement',
  data() {
    return {
      // 表格数据
      ingredientList: [],
      loading: false,
      selection: [],
      
      // 筛选表单
      filterForm: {
        name: '',
        category: ''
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
      ingredientForm: {
        id: null,
        name: '',
        category: ''
      },
      
      // 表单验证规则
      ingredientRules: {
        name: [
          { required: true, message: '请输入食材名称', trigger: 'blur' },
          { min: 1, max: 20, message: '长度在 1 到 20 个字符', trigger: 'blur' }
        ],
        category: [
          { required: true, message: '请选择食材分类', trigger: 'change' }
        ]
      },
      
      // 分类选项
      categoryOptions: [
        { value: '肉类', label: '肉类' },
        { value: '蔬菜', label: '蔬菜' },
        { value: '水果', label: '水果' },
        { value: '海鲜', label: '海鲜' },
        { value: '豆制品', label: '豆制品' },
        { value: '调料', label: '调料' },
        { value: '香料', label: '香料' },
        { value: '调味品', label: '调味品' },
        { value: '坚果', label: '坚果' },
        { value: '其他', label: '其他' }
      ]
    }
  },
  computed: {
    dialogTitle() {
      return this.dialogType === 'add' ? '添加食材' : '编辑食材'
    }
  },
  created() {
    this.fetchIngredientList();
  },
  methods: {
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
        console.error('日期格式化错误:', e);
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
      this.fetchIngredientList();
    },
    
    // 当前页改变
    handleCurrentChange(val) {
      this.pagination.currentPage = val;
      this.fetchIngredientList();
    },
    
    // 搜索
    handleSearch() {
      this.pagination.currentPage = 1;
      this.fetchIngredientList();
    },
    
    // 重置筛选
    resetFilter() {
      this.filterForm = {
        name: '',
        category: ''
      };
      this.pagination.currentPage = 1;
      this.fetchIngredientList();
    },
    
    // 添加食材
    handleAddIngredient() {
      this.dialogType = 'add';
      this.resetIngredientForm();
      
      // 设置默认值
      this.ingredientForm.category = this.categoryOptions[0].value;
      
      this.dialogVisible = true;
    },
    
    // 编辑食材
    handleEdit(row) {
      this.dialogType = 'edit';
      this.ingredientForm = { 
        id: row.id,
        name: row.name,
        category: row.category
      };
      this.dialogVisible = true;
    },
    
    // 删除食材
    handleDelete(row) {
      this.$confirm(`确定要删除食材"${row.name}"吗?`, '提示', {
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
        axios.delete(`/api/ingredient/delete/${row.id}`)
          .then(() => {
            loading.close();
            this.$message.success('删除成功!');
            this.fetchIngredientList();
          })
          .catch(error => {
            loading.close();
            console.error('删除失败:', error);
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
        axios.delete(`/api/ingredient/batchDelete?ids=${idStr}`)
          .then(() => {
            loading.close();
            this.$message.success(`成功删除了 ${this.selection.length} 项!`);
            this.fetchIngredientList();
          })
          .catch(error => {
                          loading.close();
              console.error('批量删除失败:', error);
              this.$message.error('批量删除失败: ' + (error.response && error.response.data && error.response.data.message || error.message));
          });
      }).catch(() => {
        // 用户取消删除，不做操作
      });
    },
    
    // 重置表单
    resetIngredientForm() {
      this.ingredientForm = {
        id: null,
        name: '',
        category: ''
      };
      
      if (this.$refs.ingredientForm) {
        this.$refs.ingredientForm.resetFields();
      }
    },
    
    // 提交表单
    submitIngredientForm() {
      this.$refs.ingredientForm.validate(valid => {
        if (valid) {
          // 显示加载状态
          const loading = this.$loading({
            lock: true,
            text: this.dialogType === 'add' ? '正在添加...' : '正在更新...',
            spinner: 'el-icon-loading',
            background: 'rgba(0, 0, 0, 0.7)'
          });
          
          // 准备提交的数据
          const ingredientData = {
            ...this.ingredientForm
          };
          
          // 根据类型决定调用哪个API
          const apiUrl = this.dialogType === 'add' ? '/api/ingredient/add' : '/api/ingredient/update';
          
          // 调用API
          axios.post(apiUrl, ingredientData)
            .then(() => {
              loading.close();
              this.$message.success(this.dialogType === 'add' ? '添加成功!' : '更新成功!');
              this.dialogVisible = false;
              this.fetchIngredientList();
            })
            .catch(error => {
              loading.close();
              console.error(this.dialogType === 'add' ? '添加失败:' : '更新失败:', error);
              this.$message.error((error.response && error.response.data && error.response.data.message) || (this.dialogType === 'add' ? '添加失败!' : '更新失败!'));
            });
        } else {
          return false;
        }
      });
    },
    
    // 获取食材列表
    fetchIngredientList() {
      this.loading = true;
      
      // 调用API获取食材列表
      axios.get('/api/ingredient/list')
        .then(response => {
          console.log('获取食材列表响应:', response);
          
          let ingredientData = [];
          
          if (response.data) {
            // 处理不同格式的响应
            if (Array.isArray(response.data)) {
              ingredientData = response.data;
              this.pagination.total = ingredientData.length;
            } else if (response.data.content && Array.isArray(response.data.content)) {
              // Spring Data JPA分页格式
              ingredientData = response.data.content;
              this.pagination.total = response.data.totalElements || ingredientData.length;
            } else if (response.data.list && Array.isArray(response.data.list)) {
              // 常见的自定义分页格式
              ingredientData = response.data.list;
              this.pagination.total = response.data.total || ingredientData.length;
            }
          }
          
          // 处理食材数据，确保所有必要的字段
          this.ingredientList = ingredientData.map(item => ({
            id: item.id,
            name: item.name,
            category: item.category || '其他',
            createTime: item.create_time || item.createTime || ''
          }));
          
          this.$message.success('获取食材列表成功');
        })
        .catch(error => {
          console.error('获取食材列表失败:', error);
          this.$message.error('获取食材列表失败: ' + (error.response && error.response.data && error.response.data.message || error.message));
          
          // 使用模拟数据
          this.ingredientList = [
            { id: 1, name: '猪肉', category: '肉类', createTime: '2023-05-22 16:31:46' },
            { id: 2, name: '生姜', category: '调料', createTime: '2023-05-22 16:31:46' },
            { id: 3, name: '大蒜', category: '调料', createTime: '2023-05-22 16:31:46' },
            { id: 4, name: '八角', category: '香料', createTime: '2023-05-22 16:31:46' },
            { id: 5, name: '桂皮', category: '香料', createTime: '2023-05-22 16:31:46' },
            { id: 6, name: '干辣椒', category: '调料', createTime: '2023-05-22 16:31:46' },
            { id: 7, name: '酱油', category: '调味品', createTime: '2023-05-22 16:31:46' },
            { id: 8, name: '料酒', category: '调味品', createTime: '2023-05-22 16:31:46' },
            { id: 9, name: '白糖', category: '调味品', createTime: '2023-05-22 16:31:46' },
            { id: 10, name: '豆腐', category: '豆制品', createTime: '2023-05-22 16:31:46' }
          ];
          this.pagination.total = this.ingredientList.length;
        })
        .finally(() => {
          this.loading = false;
        });
    }
  }
}
</script>

<style scoped>
.ingredient-management {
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
</style> 