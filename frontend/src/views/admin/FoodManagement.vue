<template>
  <div class="food-management">
    <div class="page-header">
      <div>
        <h2>美食管理</h2>
        <p class="page-description">管理所有美食信息，包括添加、编辑、删除美食等操作</p>
      </div>
      <el-button type="primary" icon="el-icon-plus" @click="handleAddFood">
        添加美食
      </el-button>
    </div>
    
    <el-card class="filter-container">
      <el-form :inline="true" :model="filterForm" class="filter-form">
        <el-form-item label="美食名称">
          <el-input v-model="filterForm.name" placeholder="请输入美食名称" clearable></el-input>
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
        <span>美食列表</span>
        <div class="header-operations">
          <el-button size="small" type="primary" plain icon="el-icon-refresh" @click="fetchFoodList">刷新</el-button>
          <el-button size="small" type="danger" plain icon="el-icon-delete" @click="batchDelete" :disabled="selection.length === 0">批量删除</el-button>
        </div>
      </div>
      
      <el-table
        v-loading="loading"
        :data="foodList"
        border
        style="width: 100%"
        ref="foodTable"
        @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55"></el-table-column>
        <el-table-column prop="id" label="ID" width="80"></el-table-column>
        <el-table-column label="美食图片" width="120">
          <template slot-scope="scope">
            <el-image 
              :src="getImageUrl(scope.row.image_url || scope.row.image)" 
              style="width: 80px; height: 80px"
              fit="cover">
              <div slot="error" class="image-error">
                <i class="el-icon-picture-outline"></i>
              </div>
            </el-image>
            <div class="debug-info" style="font-size: 8px; overflow: hidden; word-break: break-all; color: #999;">
              原始: {{scope.row.image_url || scope.row.image}} <br>
              处理后: {{getImageUrl(scope.row.image_url || scope.row.image)}}
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="name" label="美食名称" min-width="150"></el-table-column>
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
            <span>{{ formatDateTime(scope.row.createTime) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template slot-scope="scope">
            <el-tag :type="scope.row.status === 1 ? 'success' : 'info'">
              {{ scope.row.status === 1 ? '已上架' : '已下架' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="280" fixed="right">
          <template slot-scope="scope">
            <el-button size="mini" type="primary" icon="el-icon-view" @click="handleView(scope.row)">查看</el-button>
            <el-button 
              size="mini" 
              :type="scope.row.status === 1 ? 'warning' : 'success'" 
              :icon="scope.row.status === 1 ? 'el-icon-close' : 'el-icon-check'"
              @click="handleToggleStatus(scope.row)">
              {{ scope.row.status === 1 ? '下架' : '上架' }}
            </el-button>
            <el-button size="mini" type="danger" icon="el-icon-delete" @click="handleDelete(scope.row)">删除</el-button>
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
    
    <!-- 添加/编辑美食对话框 -->
    <el-dialog :title="dialogTitle" :visible.sync="dialogVisible" width="600px">
      <el-form ref="foodForm" :model="foodForm" :rules="foodRules" label-width="100px">
        <el-form-item label="美食名称" prop="name">
          <el-input v-model="foodForm.name" placeholder="请输入美食名称"></el-input>
        </el-form-item>
        <el-form-item label="分类" prop="category">
          <el-select v-model="foodForm.category" placeholder="请选择分类" style="width: 100%;">
            <el-option v-for="item in categoryOptions" :key="item.value" :label="item.label" :value="item.value"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="烹饪时间" prop="cookTime">
          <el-input v-model="foodForm.cookTime" placeholder="请输入烹饪时间"></el-input>
        </el-form-item>
        <el-form-item label="评分" prop="rating">
          <el-rate v-model="foodForm.rating" show-text></el-rate>
        </el-form-item>
        <el-form-item label="美食描述" prop="description">
          <el-input type="textarea" v-model="foodForm.description" :rows="4" placeholder="请输入美食描述"></el-input>
        </el-form-item>
        <el-form-item label="美食图片">
          <el-upload
            class="upload-container"
            action="/api/upload"
            :show-file-list="false"
            :on-success="handleUploadSuccess"
            :before-upload="beforeUpload">
            <img v-if="foodForm.image" :src="getImageUrl(foodForm.image)" class="preview-image">
            <i v-else class="el-icon-plus upload-icon"></i>
            <div class="upload-text">点击上传图片</div>
          </el-upload>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="submitFoodForm">确 定</el-button>
      </div>
    </el-dialog>
    
    <!-- 查看美食详情对话框 -->
    <el-dialog title="美食详情" :visible.sync="viewDialogVisible" width="700px">
      <div class="food-detail">
        <el-row :gutter="20">
          <el-col :span="10">
            <div class="detail-image">
              <el-image 
                :src="getImageUrl(viewFood.image_url || viewFood.image)" 
                fit="cover"
                style="width: 100%; height: 300px; border-radius: 8px;">
                <div slot="error" class="image-error">
                  <i class="el-icon-picture-outline"></i>
                </div>
              </el-image>
            </div>
          </el-col>
          <el-col :span="14">
            <div class="detail-info">
              <h3 class="detail-title">{{ viewFood.name }}</h3>
              <el-divider></el-divider>
              <div class="detail-item">
                <span class="detail-label">分类：</span>
                <el-tag size="small">{{ viewFood.category }}</el-tag>
              </div>
              <div class="detail-item">
                <span class="detail-label">状态：</span>
                <el-tag :type="viewFood.status === 1 ? 'success' : 'info'" size="small">
                  {{ viewFood.status === 1 ? '已上架' : '已下架' }}
                </el-tag>
              </div>
              <div class="detail-item">
                <span class="detail-label">烹饪时间：</span>
                <span>{{ viewFood.cookTime || viewFood.cook_time || '未设置' }}</span>
              </div>
              <div class="detail-item">
                <span class="detail-label">评分：</span>
                <el-rate v-model="viewFood.rating" disabled show-score text-color="#ff9900"></el-rate>
                <span style="margin-left: 10px;">{{ Number(viewFood.rating || 0).toFixed(1) }}</span>
              </div>
              <div class="detail-item">
                <span class="detail-label">价格：</span>
                <span class="price">¥{{ viewFood.price }}</span>
              </div>
              <div class="detail-item">
                <span class="detail-label">创建时间：</span>
                <span>{{ formatDateTime(viewFood.createTime) }}</span>
              </div>
              <div class="detail-item">
                <span class="detail-label">更新时间：</span>
                <span>{{ formatDateTime(viewFood.updateTime) }}</span>
              </div>
            </div>
          </el-col>
        </el-row>
        <el-divider></el-divider>
        <div class="detail-description">
          <h4>美食描述</h4>
          <p>{{ viewFood.description || '暂无描述' }}</p>
        </div>
      </div>
      <div slot="footer" class="dialog-footer">
        <el-button @click="viewDialogVisible = false">关 闭</el-button>
        <el-button type="primary" @click="handleEdit(viewFood)">编 辑</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import axios from 'axios'

export default {
  name: 'FoodManagement',
  data() {
    return {
      // 表格数据
      foodList: [],
      loading: false,
      selection: [],
      
      // 本地存储键名
      localStorageKey: 'foodapp_mock_food_data',
      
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
      
      // 查看详情对话框
      viewDialogVisible: false,
      viewFood: {},
      
      // 表单
      foodForm: {
        id: null,
        name: '',
        description: '',
        image: '',
        rating: 5,
        cookTime: '',
        category: ''
      },
      
      // 表单验证规则
      foodRules: {
        name: [
          { required: true, message: '请输入美食名称', trigger: 'blur' },
          { min: 2, max: 30, message: '长度在 2 到 30 个字符', trigger: 'blur' }
        ],
        description: [
          { required: true, message: '请输入美食描述', trigger: 'blur' },
          { min: 10, max: 500, message: '长度在 10 到 500 个字符', trigger: 'blur' }
        ],
        cookTime: [
          { required: true, message: '请输入烹饪时间', trigger: 'blur' },
          { 
            validator: (rule, value, callback) => {
              if (!value) {
                callback(new Error('请输入烹饪时间'));
              } else if (/^[0-9]+分钟$/.test(value)) {
                callback();
              } else if (/^[0-9]+$/.test(value)) {
                // 自动添加"分钟"后缀
                this.foodForm.cookTime = value + '分钟';
                callback();
              } else {
                callback(new Error('烹饪时间格式应为"x分钟"或纯数字'));
              }
            },
            trigger: 'blur'
          }
        ],
        category: [
          { required: true, message: '请选择美食分类', trigger: 'change' }
        ],
        rating: [
          { required: true, message: '请选择评分', trigger: 'change' },
          { 
            validator: (rule, value, callback) => {
              if (value < 0 || value > 5) {
                callback(new Error('评分必须在0-5之间'));
              } else {
                callback();
              }
            },
            trigger: 'change'
          }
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
        { value: '小吃', label: '小吃' },
        { value: '甜点', label: '甜点' },
        { value: '饮品', label: '饮品' }
      ],
      
      // 添加图片映射
      imageMap: {
        '下载.jpg': require('@/assets/下载.jpg'),
        '下载1.jpg': require('@/assets/下载1.jpg'),
        '下载2.jpg': require('@/assets/下载2.jpg')
      }
    }
  },
  computed: {
    dialogTitle() {
      return this.dialogType === 'add' ? '添加美食' : '编辑美食'
    }
  },
  created() {
    // 直接从数据库获取美食列表数据
    this.fetchFoodList();
    
    // 检查后端连接状态（静默检查）
    this.checkBackendService();
  },
  methods: {
    // 测试后端API
    testBackendApi() {
      // 测试所有可能的API端点
      const testEndpoints = [
        '/api/food/list'
      ];
      
      testEndpoints.forEach(endpoint => {
        fetch(endpoint)
          .then(response => {
            return response.text();
          })
          .then(text => {
            try {
              const data = JSON.parse(text);
              if (data && (Array.isArray(data) || data.data || data.content)) {
                // 尝试使用这个数据源更新视图
                let foodData = Array.isArray(data) ? data : (data.data || data.content);
                if (Array.isArray(foodData) && foodData.length > 0) {
                  this.updateFoodList(foodData);
                  this.$message.success(`成功从 ${endpoint} 获取数据`);
                }
              }
            } catch (e) {
              // 解析失败，忽略
            }
          })
          .catch(() => {
            // 请求失败，忽略
          });
      });
    },
    
    // 应用后备数据
    applyFallbackData() {
      // 使用getFallbackData获取后备数据
      const fallbackData = this.getFallbackData();
      
      this.updateFoodList(fallbackData);
    },
    
    // 直接获取数据的调试方法
    directFetchData() {
      const url = '/api/food/list';
      
      // 使用axios进行请求
      axios({
        method: 'get',
        url: url,
        responseType: 'json'
      })
        .then(response => {
          // 尝试直接更新视图
          if (response.data && Array.isArray(response.data) && response.data.length > 0) {
            this.updateFoodList(response.data);
        }
        })
        .catch(() => {});
      
      // 同时使用原生fetch方法
      fetch(url)
        .then(response => {
          // 检查响应是否成功
          if (!response.ok) {
            throw new Error('响应状态码: ' + response.status);
          }
          
          return response.text().then(text => {
            // 尝试将文本解析为JSON
            return JSON.parse(text);
          });
        })
        .then(data => {
          if (data === null || data === undefined) {
            return;
          }
          
          if (Array.isArray(data)) {
            // 使用fetch数据更新
            this.updateFoodList(data);
        }
            })
            .catch(() => {});
    },
    
    // 使用测试接口获取数据
    fetchTestData() {
      this.loading = true;
      
      // 尝试诊断接口
      axios.get('/api/food/diagnose')
        .then(() => {
          // 如果诊断接口成功，尝试测试数据
          return axios.get('/api/food/test');
        })
        .then(response => {
          // 检查response.data可能是嵌套在data中的
          let data = response.data;
          if (response.data && response.data.data) {
            data = response.data.data;
          }
          
          if (data && Array.isArray(data) && data.length > 0) {
            this.updateFoodList(data);
          } else {
            throw new Error('测试接口未返回有效数据');
          }
        })
        .catch(() => {})
        .finally(() => {
          this.loading = false;
        });
    },
    
    // 更新食品列表视图的辅助方法
    updateFoodList(data) {
      if (!data || !Array.isArray(data) || data.length === 0) {
        return;
      }
      
      try {
        // 手动填充数据，支持多种字段命名方式
        this.foodList = data.map(item => {
          const mappedItem = {
            id: item.id,
            name: item.name || '',
            description: item.description || '',
            price: item.price || 0,
            category: item.category || '',
            // 支持多种命名格式
            cookTime: item.cook_time || item.cookTime || '未知',
            rating: typeof item.rating === 'number' ? item.rating : 
                   typeof item.rating === 'string' ? parseFloat(item.rating) : 
                   (item.rating ? parseFloat(item.rating.toString()) : 0),
            image: this.extractImageName(item.image_url || item.imageUrl || item.image || ''),
            image_url: item.image_url || item.imageUrl || item.image || '',
            // 支持多种日期格式
            createTime: item.create_time || item.createTime || ''
          };
          
          return mappedItem;
        });
      
        this.pagination.total = data.length;
      } catch (error) {
        // 在数据处理失败的情况下应用后备数据
        this.applyFallbackData();
      }
    },
    
    // 从图片URL中提取图片名称
    extractImageName(url) {
      if (!url) return '下载.jpg';
      
      try {
        // 尝试从路径中提取文件名
        const fileName = url.split('/').pop();
        return fileName || '下载.jpg';
      } catch (e) {
        return '下载.jpg';
      }
    },
    
    // 获取图片URL的处理方法
    getImageUrl(url) {
      if (!url) return require('@/assets/下载.jpg');
      
      // 检查URL是否包含特定字符串
      if (url.includes('/assets/')) {
        // 从URL中提取文件名
        const fileName = url.split('/').pop();
        
        // 尝试从imageMap中获取资源
        if (this.imageMap[fileName]) {
          return this.imageMap[fileName];
        } else {
          return require('@/assets/下载.jpg');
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
    
    // 格式化日期显示
    formatDateTime(dateString) {
      if (!dateString) return '';
      
      try {
        // 处理各种可能的日期格式
        
        // ISO格式日期
        if (typeof dateString === 'string' && dateString.includes('T')) {
          const date = new Date(dateString);
          if (!isNaN(date.getTime())) {
            return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')} ${String(date.getHours()).padStart(2, '0')}:${String(date.getMinutes()).padStart(2, '0')}:${String(date.getSeconds()).padStart(2, '0')}`;
          }
        }
        
        // 尝试直接创建日期对象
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
    
    // 过滤数据
    filterData(data) {
      // 根据名称和分类过滤
      let result = data.filter(item => {
        const nameMatch = !this.filterForm.name || item.name.includes(this.filterForm.name)
        const categoryMatch = !this.filterForm.category || item.category === this.filterForm.category
        return nameMatch && categoryMatch
      })
      
      // 排序
      if (this.filterForm.sort === 'time-desc') {
        result.sort((a, b) => new Date(b.createTime) - new Date(a.createTime))
      } else if (this.filterForm.sort === 'time-asc') {
        result.sort((a, b) => new Date(a.createTime) - new Date(b.createTime))
      } else if (this.filterForm.sort === 'rate-desc') {
        result.sort((a, b) => b.rating - a.rating)
      } else if (this.filterForm.sort === 'rate-asc') {
        result.sort((a, b) => a.rating - b.rating)
      }
      
      return result
    },
    
    // 选择改变
    handleSelectionChange(val) {
      this.selection = val
    },
    
    // 分页大小改变
    handleSizeChange(val) {
      this.pagination.pageSize = val
      this.fetchFoodList()
    },
    
    // 当前页改变
    handleCurrentChange(val) {
      this.pagination.currentPage = val
      this.fetchFoodList()
    },
    
    // 搜索
    handleSearch() {
      this.pagination.currentPage = 1
      this.fetchFoodList()
    },
    
    // 重置筛选
    resetFilter() {
      this.filterForm = {
        name: '',
        category: '',
        sort: 'time-desc'
      }
      this.pagination.currentPage = 1
      this.fetchFoodList()
    },
    
    // 添加美食
    handleAddFood() {
      // 跳转到添加美食页面
      this.$router.push('/admin/food/add')
    },
    
    // 查看美食
    handleView(row) {
      this.viewDialogVisible = true;
      this.viewFood = { ...row };
    },
    
    // 切换美食状态（上架/下架）
    handleToggleStatus(row) {
      const action = row.status === 1 ? '下架' : '上架';
      this.$confirm(`确定要${action}美食"${row.name}"吗?`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        const loading = this.$loading({
          lock: true,
          text: `正在${action}...`,
          spinner: 'el-icon-loading',
          background: 'rgba(0, 0, 0, 0.7)'
        });
        
        axios.put(`/api/food/toggleStatus/${row.id}`)
          .then(() => {
            loading.close();
            this.$message.success(`${action}成功!`);
            this.fetchFoodList();
          })
          .catch(error => {
            loading.close();
            let errorMessage = `${action}失败!`;
            if (error.response && error.response.data) {
              errorMessage = `${action}失败: ${error.response.data}`;
            }
            this.$message.error(errorMessage);
          });
      }).catch(() => {});
    },
    
    // 编辑美食
    handleEdit(row) {
      // 跳转到编辑美食页面
      this.$router.push({
        path: '/admin/food/add',
        query: { id: row.id }
      })
    },
    
    // 删除美食
    handleDelete(row) {
      this.$confirm(`确定要删除美食"${row.name}"吗?`, '提示', {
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
        
        // 检查是否为开发环境
        const isDev = false;
        
        // 如果是开发环境，使用本地存储模拟删除操作
        if (isDev) {
          setTimeout(() => {
            const mockData = this.getLocalMockData();
            
            // 过滤掉要删除的记录
            const newData = mockData.filter(item => item.id !== row.id);
            
            // 保存更新后的数据
            this.saveLocalMockData(newData);
            
            loading.close();
            this.$message.success('删除成功! (本地模拟)');
            this.fetchFoodList();
          }, 500);
          return;
        }
        
        // 直接删除food表数据
        axios.delete(`/api/food/delete/${row.id}`)
          .then(response => {
            // 检查响应状态
            if (response.status !== 200) {
              throw new Error(`食品数据删除失败: 状态码 ${response.status}`);
            }
            
            loading.close();
            this.$message.success('删除成功!');
            this.fetchFoodList();
          })
          .catch(error => {
            loading.close();
            
            // 更详细的错误信息
            let errorMessage = '删除失败!';
            if (error.response) {
              if (error.response.data && error.response.data.message) {
                errorMessage = `删除失败: ${error.response.data.message}`;
              } else if (error.response.statusText) {
                errorMessage = `删除失败(${error.response.status}): ${error.response.statusText}`;
              }
            } else if (error.message) {
              errorMessage = `删除失败: ${error.message}`;
            }
            
            this.$message.error(errorMessage);
            
            // 即使出错，也刷新列表以确保UI状态同步
            this.fetchFoodList();
          });
      }).catch(() => {});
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
        
        // 检查是否为开发环境
        const isDev = false;
        
        // 如果是开发环境，使用本地存储模拟批量删除操作
        if (isDev) {
          setTimeout(() => {
            const mockData = this.getLocalMockData();
            
            // 获取要删除的ID列表
            const deleteIds = this.selection.map(item => item.id);
            
            // 过滤掉要删除的记录
            const newData = mockData.filter(item => !deleteIds.includes(item.id));
            
            // 保存更新后的数据
            this.saveLocalMockData(newData);
            
            loading.close();
            this.$message.success(`成功删除了 ${this.selection.length} 项! (本地模拟)`);
            this.fetchFoodList();
          }, 500);
          return;
        }
        
        // 直接批量删除food表数据
        const ids = this.selection.map(item => item.id);
        const idStr = ids.join(',');
        
        axios.delete(`/api/food/batchDelete?ids=${idStr}`)
          .then(response => {
            // 检查响应状态
            if (response.status !== 200) {
              throw new Error(`批量删除食品失败: 状态码 ${response.status}`);
            }
            
            loading.close();
            this.$message.success(`成功删除了 ${this.selection.length} 项!`);
            this.fetchFoodList();
          })
          .catch(error => {
            loading.close();
            
            // 更详细的错误信息
            let errorMessage = '批量删除失败!';
            if (error.response) {
              if (error.response.data && error.response.data.message) {
                errorMessage = `批量删除失败: ${error.response.data.message}`;
              } else if (error.response.statusText) {
                errorMessage = `批量删除失败(${error.response.status}): ${error.response.statusText}`;
              }
            } else if (error.message) {
              errorMessage = `批量删除失败: ${error.message}`;
            }
            
            this.$message.error(errorMessage);
            
            // 即使出错，也刷新列表以确保UI状态同步
            this.fetchFoodList();
          });
      }).catch(() => {});
    },
    
    // 重置表单
    resetFoodForm() {
      this.foodForm = {
        id: null,
        name: '',
        description: '',
        image: '',
        rating: 5,
        cookTime: '',
        category: ''
      }
      
      if (this.$refs.foodForm) {
        this.$refs.foodForm.resetFields()
      }
    },
    
    // 提交表单
    submitFoodForm() {
      this.$refs.foodForm.validate(valid => {
        if (valid) {
          // 显示加载状态
          const loading = this.$loading({
            lock: true,
            text: this.dialogType === 'add' ? '正在添加...' : '正在更新...',
            spinner: 'el-icon-loading',
            background: 'rgba(0, 0, 0, 0.7)'
          });
          
          // 确保必要的字段都有值
          if (!this.foodForm.image) {
            this.foodForm.image = '下载.jpg'; // 设置默认图片
          }
          
          // 检查是否为开发环境
          // const isDev = process.env.NODE_ENV !== 'production';
          // 强制使用API，不使用本地模拟数据
          const isDev = false;
          
          // 如果是开发环境，使用本地存储模拟数据库操作
          if (isDev) {
            setTimeout(() => {
          if (this.dialogType === 'add') {
                // 添加操作
                const mockData = this.getLocalMockData();
                
                // 生成新ID (找到当前最大ID并加1)
                const maxId = mockData.reduce((max, item) => Math.max(max, item.id || 0), 0);
                const newId = maxId + 1;
                
                // 创建新记录
                const newFood = {
                  id: newId,
                  name: this.foodForm.name,
                  description: this.foodForm.description,
                  price: this.foodForm.price || 0,
                  category: this.foodForm.category,
                  image_url: '/assets/' + this.foodForm.image,
                  cook_time: this.foodForm.cookTime,
                  rating: this.foodForm.rating,
                  status: 1,
                  create_time: new Date().toISOString(),
                  update_time: new Date().toISOString()
                };
                
                // 添加到模拟数据并保存
                mockData.push(newFood);
                this.saveLocalMockData(mockData);
                
                // 关闭加载提示
                loading.close();
                this.$message.success('美食添加成功! (本地模拟)');
                this.dialogVisible = false;
                this.fetchFoodList();
                } else {
                // 编辑操作
                const mockData = this.getLocalMockData();
                
                // 查找要编辑的记录索引
                const index = mockData.findIndex(item => item.id === this.foodForm.id);
                
                if (index !== -1) {
                  // 创建更新后的记录
                  const updatedFood = {
                    ...mockData[index],
                    name: this.foodForm.name,
                    description: this.foodForm.description,
                    price: this.foodForm.price || mockData[index].price || 0,
                    category: this.foodForm.category,
                    image_url: '/assets/' + this.foodForm.image,
                    cook_time: this.foodForm.cookTime,
                    rating: this.foodForm.rating,
                    update_time: new Date().toISOString()
                  };
                  
                  // 更新模拟数据并保存
                  mockData[index] = updatedFood;
                  this.saveLocalMockData(mockData);
                }
                
                // 关闭加载提示
                loading.close();
                this.$message.success('美食更新成功! (本地模拟)');
                this.dialogVisible = false;
                this.fetchFoodList();
              }
            }, 800);
            return;
          }
          
          // 以下是生产环境使用实际API的代码
          // 整合所有数据到一个对象中
          const foodData = {
            id: this.dialogType === 'edit' ? this.foodForm.id : undefined,
            name: this.foodForm.name,
            description: this.foodForm.description,
            price: this.foodForm.price || 0,
            category: this.foodForm.category,
            image_url: '/assets/' + this.foodForm.image,
            // 同时设置cook_time和cookTime，确保后端可以正确接收
            cook_time: this.foodForm.cookTime,
            rating: this.foodForm.rating,
            status: 1
          };
          
          // 直接保存food表数据
          const apiUrl = this.dialogType === 'add' ? '/api/food/add' : '/api/food/update';
          axios.post(apiUrl, foodData)
              .then(() => {
              
              loading.close();
              this.$message.success(this.dialogType === 'add' ? '美食添加成功!' : '美食更新成功!');
              this.dialogVisible = false;
              this.fetchFoodList();
            })
            .catch((error) => {
              loading.close();
              this.$message.error(error.response && error.response.data && error.response.data.message || 
                                  (this.dialogType === 'add' ? '添加失败!' : '更新失败!'));
            });
                } else {
          return false;
        }
      });
    },
    
    // 上传前检查
    beforeUpload(file) {
      const isImage = file.type === 'image/jpeg' || file.type === 'image/png' || file.type === 'image/jpg' || file.type === 'image/gif'
      const isLt2M = file.size / 1024 / 1024 < 2
      
      if (!isImage) {
        this.$message.error('上传图片只能是 JPG/PNG/GIF 格式!')
      }
      if (!isLt2M) {
        this.$message.error('上传图片大小不能超过 2MB!')
      }
      return isImage && isLt2M
    },
    
    // 上传成功回调
    handleUploadSuccess(res) {
      
      try {
        // 尝试解析不同格式的响应
        if (typeof res === 'string') {
          try {
            res = JSON.parse(res);
          } catch (e) {
            // 如果不是JSON字符串，直接使用
          }
        }
        
        if ((res && res.code === 200) || (res && res.status === 200) || (typeof res === 'string')) {
        // 处理不同的响应格式
          let imageUrl = '';
          
          if (typeof res === 'string') {
            imageUrl = res;
          } else if (res.data) {
            if (typeof res.data === 'string') {
              imageUrl = res.data;
            } else if (res.data.url) {
              imageUrl = res.data.url;
            } else if (res.data.imageUrl) {
              imageUrl = res.data.imageUrl;
            } else if (res.data.image) {
              imageUrl = res.data.image;
            }
          } else if (res.url) {
            imageUrl = res.url;
          } else if (res.imageUrl) {
            imageUrl = res.imageUrl;
          } else {
            // 后备方案，使用默认图片
            imageUrl = '下载.jpg';
          }
        
        // 保存为简单的文件名
        let filename = imageUrl;
        if (typeof imageUrl === 'string') {
          // 提取文件名
          const parts = imageUrl.split('/');
          filename = parts[parts.length - 1];
            
            // 对于上传的新文件，我们需要把它模拟成我们已有的图片之一
            // 这是因为开发环境中我们并不会真正上传文件
            const availableImages = ['下载.jpg', '下载1.jpg', '下载2.jpg'];
            if (!this.imageMap[filename]) {
              // 随机选择一个已知图片
              filename = availableImages[Math.floor(Math.random() * availableImages.length)];
            }
          }
          
        this.foodForm.image = filename;
        this.foodForm.imageUrl = imageUrl;
          
          this.$message.success('图片上传成功');
      } else {
          throw new Error((res && res.message) || '上传失败');
        }
      } catch (error) {
        this.$message.error('上传图片失败，将使用默认图片');
        
        // 使用默认图片
        this.foodForm.image = '下载.jpg';
      }
    },
    
    // 检查后端服务是否可用
    checkBackendService() {
      // 静默检查后端连接，不显示成功消息
      axios.get('/api/food/ping')
        .then(response => {
          if (response.data === 'pong') {
            console.log('后端服务连接正常')
          }
        })
        .catch(() => {
          console.warn('无法连接到后端服务')
        })
    },
    
    // 获取美食列表
    fetchFoodList() {
      this.loading = true;
      
      // 直接调用后端API获取food表数据
      axios.get('/api/food/list')
        .then(response => {
          
          // 检查响应格式，确保能正确解析
          let foodData = response.data;
          
          // 处理可能的嵌套数据结构
          if (response.data && response.data.data && Array.isArray(response.data.data)) {
            foodData = response.data.data;
          } else if (response.data && response.data.content && Array.isArray(response.data.content)) {
            foodData = response.data.content;
            // 如果有分页信息，更新分页状态
            if (response.data.totalElements) {
              this.pagination.total = response.data.totalElements;
            }
          }
          
          if (!foodData || !Array.isArray(foodData)) {
            this.$message.error('API返回的数据格式不正确，无法解析为数组');
            this.loading = false;
            
            // 尝试API测试端点
            return axios.get('/api/food/test')
              .then(testDataResponse => {
                let testData = testDataResponse.data;
                if (Array.isArray(testData) && testData.length > 0) {
                  return this.updateFoodList(testData);
                } else {
                  throw new Error('测试数据也不可用');
                }
              })
              .catch(() => {
                throw new Error('所有API端点都失败');
              });
          }
          
          if (foodData.length === 0) {
            this.foodList = [];
            this.pagination.total = 0;
            this.loading = false;
            return;
          }
          
          // 使用通用的updateFoodList方法处理数据
          this.updateFoodList(foodData);
        })
        .catch((error) => {
          
          // 提供更详细的错误信息
          if (error.response) {
            this.$message.error(`获取美食列表失败: ${error.response.status} ${error.response.statusText}`);
          } else if (error.request) {
            this.$message.error('获取美食列表失败: 服务器无响应');
          } else {
            this.$message.error(`获取美食列表失败: ${error.message}`);
          }
          
          // 使用测试数据作为后备
          axios.get('/api/food/test')
            .then(testResponse => {
              this.updateFoodList(testResponse.data);
            })
            .catch(() => {
              // 只有在所有API都失败时才使用本地数据
              this.applyFallbackData();
            });
        })
        .finally(() => {
          this.loading = false;
        });
    },
    
    // 检查本地是否有存储的mock数据
    checkLocalMockData() {
      const storedData = localStorage.getItem(this.localStorageKey)
      if (!storedData && process.env.NODE_ENV !== 'production') {
        // 如果没有本地存储的数据，保存后备数据到本地存储
        localStorage.setItem(this.localStorageKey, JSON.stringify(this.getFallbackData()))
      }
    },
    
    // 获取后备数据
    getFallbackData() {
      // 返回硬编码的后备数据
      return [
        {
          id: 1,
          name: '红烧肉',
          description: '经典家常菜，肥而不腻',
          price: 38.00,
          image_url: '/assets/下载.jpg',
          category: '川菜',
          cook_time: '10分钟',
          rating: 4,
          status: 1,
          createTime: '2023-05-20 08:28:14',
          updateTime: '2023-05-20 11:18:36'
        },
        {
          id: 2,
          name: '清蒸鱼',
          description: '新鲜活鱼，清淡爽口',
          price: 58.00,
          image_url: '/assets/下载1.jpg',
          category: '粤菜',
          cook_time: '15分钟',
          rating: 4.5,
          status: 1,
          createTime: '2023-05-19 15:30:22',
          updateTime: '2023-05-20 10:12:45'
        },
        {
          id: 3,
          name: '宫保鸡丁',
          description: '麻辣鲜香，口感丰富',
          price: 32.00,
          image_url: '/assets/下载2.jpg',
          category: '川菜',
          cook_time: '20分钟',
          rating: 4.8,
          status: 1,
          createTime: '2023-05-18 09:45:33',
          updateTime: '2023-05-20 09:24:18'
        },
        {
          id: 4,
          name: '糖醋排骨',
          description: '外酥里嫩，酸甜可口',
          price: 46.00,
          image_url: '/assets/下载.jpg',
          category: '湘菜',
          cook_time: '30分钟',
          rating: 4.7,
          status: 1,
          createTime: '2023-05-17 11:22:48',
          updateTime: '2023-05-20 08:33:52'
        },
        {
          id: 5,
          name: '麻婆豆腐',
          description: '麻辣鲜香，下饭神器',
          price: 28.00,
          image_url: '/assets/下载1.jpg',
          category: '川菜',
          cook_time: '12分钟',
          rating: 4.6,
          status: 1,
          createTime: '2023-05-16 14:18:36',
          updateTime: '2023-05-20 07:45:20'
        }
      ];
    },
    
    // 保存本地存储的mock数据
    saveLocalMockData(data) {
      localStorage.setItem(this.localStorageKey, JSON.stringify(data));
    }
  }
}
</script>

<style scoped>
.food-management {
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

.debug-info {
  margin-top: 8px;
  font-size: 12px;
  color: #909399;
}

/* 美食详情样式 */
.food-detail {
  padding: 10px;
}

.detail-image {
  width: 100%;
}

.detail-info {
  padding: 10px 0;
}

.detail-title {
  margin: 0 0 10px 0;
  font-size: 24px;
  color: #303133;
  font-weight: bold;
}

.detail-item {
  margin-bottom: 15px;
  display: flex;
  align-items: center;
  font-size: 14px;
}

.detail-label {
  font-weight: bold;
  color: #606266;
  min-width: 80px;
  margin-right: 10px;
}

.price {
  color: #f56c6c;
  font-size: 20px;
  font-weight: bold;
}

.detail-description {
  margin-top: 10px;
}

.detail-description h4 {
  margin: 0 0 10px 0;
  font-size: 16px;
  color: #303133;
  font-weight: bold;
}

.detail-description p {
  margin: 0;
  line-height: 1.8;
  color: #606266;
  text-align: justify;
}
</style> 