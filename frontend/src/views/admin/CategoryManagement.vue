<template>
  <div class="category-management">
    <div class="page-header">
      <div>
        <h2>美食分类管理</h2>
        <p class="page-description">管理美食分类，包括添加、编辑、删除分类等操作</p>
      </div>
      <el-button type="primary" icon="el-icon-plus" @click="handleAddCategory">
        添加分类
      </el-button>
    </div>

    <el-row :gutter="20">
      <!-- 分类列表 -->
      <el-col :span="16">
        <el-card class="category-list-card">
          <div slot="header" class="card-header">
            <span>分类列表</span>
            <el-button size="small" type="primary" plain icon="el-icon-refresh" @click="loadCategories">刷新</el-button>
          </div>

          <el-table
            v-loading="loading"
            :data="categories"
            border
            style="width: 100%">
            <el-table-column prop="value" label="分类代码" width="150"></el-table-column>
            <el-table-column prop="label" label="分类名称" width="150"></el-table-column>
            <el-table-column prop="count" label="美食数量" width="120">
              <template slot-scope="scope">
                <el-tag type="info">{{ scope.row.count || 0 }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="description" label="描述" min-width="200"></el-table-column>
            <el-table-column label="操作" width="180" fixed="right">
              <template slot-scope="scope">
                <el-button size="mini" type="warning" @click="handleEdit(scope.row)">编辑</el-button>
                <el-button size="mini" type="danger" @click="handleDelete(scope.row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>

      <!-- 分类统计 -->
      <el-col :span="8">
        <el-card class="stats-card">
          <div slot="header">
            <span>分类统计</span>
          </div>
          <div class="stats-content">
            <div class="stat-item">
              <div class="stat-label">总分类数</div>
              <div class="stat-value">{{ categories.length }}</div>
            </div>
            <div class="stat-item">
              <div class="stat-label">总美食数</div>
              <div class="stat-value">{{ totalFoodCount }}</div>
            </div>
            <div class="stat-item">
              <div class="stat-label">平均每类</div>
              <div class="stat-value">{{ avgFoodPerCategory }}</div>
            </div>
          </div>

          <el-divider></el-divider>

          <div class="top-categories">
            <h4>热门分类 TOP 5</h4>
            <div v-for="(item, index) in topCategories" :key="index" class="top-item">
              <span class="rank">{{ index + 1 }}</span>
              <span class="name">{{ item.label }}</span>
              <span class="count">{{ item.count }}</span>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 添加/编辑分类对话框 -->
    <el-dialog :title="dialogTitle" :visible.sync="dialogVisible" width="500px">
      <el-form ref="categoryForm" :model="categoryForm" :rules="categoryRules" label-width="100px">
        <el-form-item label="分类代码" prop="value">
          <el-input v-model="categoryForm.value" placeholder="请输入分类代码（英文）" :disabled="dialogType === 'edit'"></el-input>
        </el-form-item>
        <el-form-item label="分类名称" prop="label">
          <el-input v-model="categoryForm.label" placeholder="请输入分类名称（中文）"></el-input>
        </el-form-item>
        <el-form-item label="分类描述" prop="description">
          <el-input type="textarea" v-model="categoryForm.description" :rows="4" placeholder="请输入分类描述"></el-input>
        </el-form-item>
        <el-form-item label="排序" prop="sort">
          <el-input-number v-model="categoryForm.sort" :min="0" :max="999"></el-input-number>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="submitForm">确 定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import axios from 'axios'

export default {
  name: 'CategoryManagement',
  data() {
    return {
      loading: false,
      categories: [],
      dialogVisible: false,
      dialogType: 'add',
      categoryForm: {
        value: '',
        label: '',
        description: '',
        sort: 0
      },
      categoryRules: {
        value: [
          { required: true, message: '请输入分类代码', trigger: 'blur' },
          { pattern: /^[a-zA-Z]+$/, message: '分类代码只能包含英文字母', trigger: 'blur' }
        ],
        label: [
          { required: true, message: '请输入分类名称', trigger: 'blur' },
          { min: 2, max: 20, message: '长度在 2 到 20 个字符', trigger: 'blur' }
        ],
        description: [
          { max: 200, message: '描述不能超过 200 个字符', trigger: 'blur' }
        ]
      }
    }
  },
  computed: {
    dialogTitle() {
      return this.dialogType === 'add' ? '添加分类' : '编辑分类'
    },
    totalFoodCount() {
      return this.categories.reduce((sum, item) => sum + (item.count || 0), 0)
    },
    avgFoodPerCategory() {
      if (this.categories.length === 0) return 0
      return Math.round(this.totalFoodCount / this.categories.length)
    },
    topCategories() {
      return [...this.categories]
        .sort((a, b) => (b.count || 0) - (a.count || 0))
        .slice(0, 5)
    }
  },
  created() {
    this.loadCategories()
  },
  methods: {
    // 加载分类列表
    loadCategories() {
      this.loading = true
      
      // 获取分类统计数据
      axios.get('/api/food/category/stats')
        .then(response => {
          const statsData = response.data.data || response.data
          
          // 默认分类列表
          const defaultCategories = [
            { value: '川菜', label: '川菜', description: '以麻辣鲜香著称的四川菜系', sort: 1 },
            { value: '粤菜', label: '粤菜', description: '注重原汁原味的广东菜系', sort: 2 },
            { value: '湘菜', label: '湘菜', description: '以辣味浓郁著称的湖南菜系', sort: 3 },
            { value: '东北菜', label: '东北菜', description: '分量大、味道浓的东北菜系', sort: 4 },
            { value: '江浙菜', label: '江浙菜', description: '清淡鲜美的江浙菜系', sort: 5 },
            { value: '西北菜', label: '西北菜', description: '豪放粗犷的西北菜系', sort: 6 },
            { value: '京菜', label: '京菜', description: '宫廷风味的北京菜系', sort: 7 },
            { value: '海鲜', label: '海鲜', description: '新鲜美味的海鲜类', sort: 8 },
            { value: '火锅', label: '火锅', description: '热气腾腾的火锅美食', sort: 9 },
            { value: '小吃', label: '小吃', description: '各地特色小吃', sort: 10 },
            { value: '甜点', label: '甜点', description: '甜蜜可口的甜品', sort: 11 },
            { value: '饮品', label: '饮品', description: '各类饮料饮品', sort: 12 }
          ]

          // 合并统计数据
          this.categories = defaultCategories.map(cat => {
            const stat = statsData.find(s => s.category === cat.value || s.name === cat.value)
            return {
              ...cat,
              count: stat ? (stat.count || stat.value || 0) : 0
            }
          })

          this.loading = false
        })
        .catch(() => {
          this.loading = false
          this.$message.error('加载分类数据失败')
        })
    },

    // 添加分类
    handleAddCategory() {
      this.dialogType = 'add'
      this.resetForm()
      this.dialogVisible = true
    },

    // 编辑分类
    handleEdit(row) {
      this.dialogType = 'edit'
      this.categoryForm = { ...row }
      this.dialogVisible = true
    },

    // 删除分类
    handleDelete(row) {
      if (row.count > 0) {
        this.$confirm(`该分类下还有 ${row.count} 个美食，删除后这些美食将变为未分类状态，确定要删除吗？`, '警告', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(() => {
          this.performDelete(row)
        })
      } else {
        this.$confirm(`确定要删除分类"${row.label}"吗？`, '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(() => {
          this.performDelete(row)
        })
      }
    },

    // 执行删除
    performDelete(row) {
      const index = this.categories.findIndex(c => c.value === row.value)
      if (index !== -1) {
        this.categories.splice(index, 1)
        this.$message.success('删除成功!')
        this.saveCategories()
      }
    },

    // 提交表单
    submitForm() {
      this.$refs.categoryForm.validate(valid => {
        if (valid) {
          if (this.dialogType === 'add') {
            // 检查是否已存在
            const exists = this.categories.some(c => c.value === this.categoryForm.value)
            if (exists) {
              this.$message.error('该分类代码已存在!')
              return
            }
            
            this.categories.push({
              ...this.categoryForm,
              count: 0
            })
            this.$message.success('添加成功!')
          } else {
            const index = this.categories.findIndex(c => c.value === this.categoryForm.value)
            if (index !== -1) {
              this.categories[index] = {
                ...this.categoryForm,
                count: this.categories[index].count
              }
              this.$message.success('更新成功!')
            }
          }
          
          this.saveCategories()
          this.dialogVisible = false
        }
      })
    },

    // 保存分类到本地存储
    saveCategories() {
      localStorage.setItem('foodapp_categories', JSON.stringify(this.categories))
    },

    // 重置表单
    resetForm() {
      this.categoryForm = {
        value: '',
        label: '',
        description: '',
        sort: this.categories.length + 1
      }
      if (this.$refs.categoryForm) {
        this.$refs.categoryForm.resetFields()
      }
    }
  }
}
</script>

<style scoped>
.category-management {
  padding: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-header h2 {
  margin: 0 0 10px 0;
  font-size: 24px;
  color: #303133;
}

.page-description {
  margin: 0;
  color: #909399;
  font-size: 14px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.stats-card {
  height: 100%;
}

.stats-content {
  display: flex;
  justify-content: space-around;
  margin-bottom: 20px;
}

.stat-item {
  text-align: center;
}

.stat-label {
  font-size: 14px;
  color: #909399;
  margin-bottom: 10px;
}

.stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #409eff;
}

.top-categories h4 {
  margin: 0 0 15px 0;
  font-size: 16px;
  color: #303133;
}

.top-item {
  display: flex;
  align-items: center;
  padding: 10px 0;
  border-bottom: 1px solid #ebeef5;
}

.top-item:last-child {
  border-bottom: none;
}

.top-item .rank {
  width: 30px;
  height: 30px;
  line-height: 30px;
  text-align: center;
  background: #409eff;
  color: white;
  border-radius: 50%;
  font-weight: bold;
  margin-right: 15px;
}

.top-item .name {
  flex: 1;
  font-size: 14px;
  color: #606266;
}

.top-item .count {
  font-size: 16px;
  font-weight: bold;
  color: #409eff;
}
</style>
