<template>
  <div class="food-add">
    <div class="page-header">
      <h2>{{ isEdit ? '编辑美食' : '添加美食' }}</h2>
      <p class="page-description">{{ isEdit ? '修改美食信息' : '添加新的美食到系统中' }}</p>
    </div>

    <el-card class="form-container">
      <el-form ref="foodForm" :model="foodForm" :rules="foodRules" label-width="120px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="美食名称" prop="name">
              <el-input v-model="foodForm.name" placeholder="请输入美食名称" clearable></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="美食分类" prop="category">
              <el-select v-model="foodForm.category" placeholder="请选择分类" style="width: 100%;" clearable>
                <el-option v-for="item in categoryOptions" :key="item.value" :label="item.label" :value="item.value"></el-option>
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="烹饪时间" prop="cookTime">
              <el-input v-model="foodForm.cookTime" placeholder="例如: 30分钟" clearable>
                <template slot="append">分钟</template>
              </el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="价格" prop="price">
              <el-input-number v-model="foodForm.price" :min="0" :precision="2" :step="1" style="width: 100%;"></el-input-number>
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="评分" prop="rating">
          <el-rate v-model="foodForm.rating" show-text :texts="['极差', '失望', '一般', '满意', '惊喜']"></el-rate>
          <span style="margin-left: 10px; color: #999;">{{ foodForm.rating }}星</span>
        </el-form-item>

        <el-form-item label="美食描述" prop="description">
          <el-input type="textarea" v-model="foodForm.description" :rows="6" placeholder="请输入美食的详细描述，包括口味、特色、适合人群等"></el-input>
        </el-form-item>

        <el-form-item label="美食图片" prop="image">
          <el-upload
            class="image-uploader"
            action="/api/upload"
            :show-file-list="false"
            :on-success="handleUploadSuccess"
            :before-upload="beforeUpload"
            :on-error="handleUploadError">
            <img v-if="foodForm.image" :src="getImageUrl(foodForm.image)" class="preview-image">
            <div v-else class="upload-placeholder">
              <i class="el-icon-plus"></i>
              <div class="upload-text">点击上传图片</div>
              <div class="upload-tip">支持 JPG、PNG、GIF 格式，大小不超过 2MB</div>
            </div>
          </el-upload>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="submitForm" :loading="submitting">
            <i class="el-icon-check"></i> {{ isEdit ? '保存修改' : '立即添加' }}
          </el-button>
          <el-button @click="resetForm">
            <i class="el-icon-refresh-left"></i> 重置
          </el-button>
          <el-button @click="goBack">
            <i class="el-icon-back"></i> 返回列表
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script>
import axios from 'axios'

export default {
  name: 'FoodAdd',
  data() {
    return {
      isEdit: false,
      submitting: false,
      foodForm: {
        id: null,
        name: '',
        description: '',
        image: '',
        rating: 5,
        cookTime: '30',
        category: '',
        price: 0
      },
      foodRules: {
        name: [
          { required: true, message: '请输入美食名称', trigger: 'blur' },
          { min: 2, max: 50, message: '长度在 2 到 50 个字符', trigger: 'blur' }
        ],
        description: [
          { required: true, message: '请输入美食描述', trigger: 'blur' },
          { min: 10, max: 1000, message: '长度在 10 到 1000 个字符', trigger: 'blur' }
        ],
        cookTime: [
          { required: true, message: '请输入烹饪时间', trigger: 'blur' }
        ],
        category: [
          { required: true, message: '请选择美食分类', trigger: 'change' }
        ],
        rating: [
          { required: true, message: '请选择评分', trigger: 'change' }
        ],
        price: [
          { required: true, message: '请输入价格', trigger: 'blur' }
        ]
      },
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
      imageMap: {
        '下载.jpg': require('@/assets/下载.jpg'),
        '下载1.jpg': require('@/assets/下载1.jpg'),
        '下载2.jpg': require('@/assets/下载2.jpg')
      }
    }
  },
  created() {
    // 检查是否为编辑模式
    if (this.$route.query.id) {
      this.isEdit = true
      this.loadFoodData(this.$route.query.id)
    }
  },
  methods: {
    // 加载美食数据（编辑模式）
    loadFoodData(id) {
      const loading = this.$loading({
        lock: true,
        text: '加载中...',
        spinner: 'el-icon-loading',
        background: 'rgba(0, 0, 0, 0.7)'
      })

      axios.get(`/api/food/${id}`)
        .then(response => {
          const data = response.data.data || response.data
          this.foodForm = {
            id: data.id,
            name: data.name,
            description: data.description,
            image: this.extractImageName(data.image_url || data.image),
            rating: data.rating || 5,
            cookTime: (data.cook_time || data.cookTime || '30').replace('分钟', ''),
            category: data.category,
            price: data.price || 0
          }
          loading.close()
        })
        .catch(error => {
          loading.close()
          const errorMsg = error.response && error.response.data && error.response.data.message 
            ? error.response.data.message 
            : error.message
          this.$message.error('加载美食数据失败: ' + errorMsg)
          this.goBack()
        })
    },

    // 提取图片名称
    extractImageName(url) {
      if (!url) return '下载.jpg'
      const fileName = url.split('/').pop()
      return fileName || '下载.jpg'
    },

    // 获取图片URL
    getImageUrl(url) {
      if (!url) return require('@/assets/下载.jpg')
      if (this.imageMap[url]) return this.imageMap[url]
      if (url.startsWith('http') || url.startsWith('/api/')) return url
      return require('@/assets/下载.jpg')
    },

    // 上传前检查
    beforeUpload(file) {
      const isImage = ['image/jpeg', 'image/png', 'image/jpg', 'image/gif'].includes(file.type)
      const isLt2M = file.size / 1024 / 1024 < 2

      if (!isImage) {
        this.$message.error('上传图片只能是 JPG/PNG/GIF 格式!')
      }
      if (!isLt2M) {
        this.$message.error('上传图片大小不能超过 2MB!')
      }
      return isImage && isLt2M
    },

    // 上传成功
    handleUploadSuccess(res) {
      console.log('上传响应:', res)
      
      if (res && res.code === 200 && res.data) {
        // 后端返回格式: { code: 200, message: "上传成功", data: { url: "/uploads/...", filename: "..." } }
        const imageUrl = res.data.url
        this.foodForm.image = this.extractImageName(imageUrl)
        this.$message.success('图片上传成功!')
      } else {
        console.error('上传失败，响应格式不正确:', res)
        this.$message.error('图片上传失败!')
      }
    },

    // 上传失败
    handleUploadError() {
      this.$message.error('图片上传失败，请重试!')
    },

    // 提交表单
    submitForm() {
      this.$refs.foodForm.validate(valid => {
        if (valid) {
          this.submitting = true

          const foodData = {
            id: this.isEdit ? this.foodForm.id : undefined,
            name: this.foodForm.name,
            description: this.foodForm.description,
            price: this.foodForm.price,
            category: this.foodForm.category,
            image_url: '/assets/' + (this.foodForm.image || '下载.jpg'),
            cook_time: this.foodForm.cookTime.toString().replace('分钟', '') + '分钟',
            rating: this.foodForm.rating,
            status: 1
          }

          const apiUrl = this.isEdit ? '/api/food/update' : '/api/food/add'
          
          axios.post(apiUrl, foodData)
            .then(() => {
              this.submitting = false
              this.$message.success(this.isEdit ? '美食更新成功!' : '美食添加成功!')
              setTimeout(() => {
                this.goBack()
              }, 1000)
            })
            .catch(error => {
              this.submitting = false
              const errorMsg = error.response && error.response.data && error.response.data.message 
                ? error.response.data.message 
                : (this.isEdit ? '更新失败!' : '添加失败!')
              this.$message.error(errorMsg)
            })
        }
      })
    },

    // 重置表单
    resetForm() {
      this.$refs.foodForm.resetFields()
      this.foodForm = {
        id: null,
        name: '',
        description: '',
        image: '',
        rating: 5,
        cookTime: '30',
        category: '',
        price: 0
      }
    },

    // 返回列表
    goBack() {
      this.$router.push('/admin/food')
    }
  }
}
</script>

<style scoped>
.food-add {
  padding: 20px;
}

.page-header {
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

.form-container {
  max-width: 900px;
}

.image-uploader {
  display: inline-block;
}

.preview-image {
  width: 200px;
  height: 200px;
  object-fit: cover;
  border-radius: 6px;
  cursor: pointer;
  border: 1px solid #dcdfe6;
}

.upload-placeholder {
  width: 200px;
  height: 200px;
  border: 2px dashed #d9d9d9;
  border-radius: 6px;
  cursor: pointer;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  transition: all 0.3s;
}

.upload-placeholder:hover {
  border-color: #409eff;
}

.upload-placeholder i {
  font-size: 48px;
  color: #c0c4cc;
  margin-bottom: 10px;
}

.upload-text {
  font-size: 14px;
  color: #606266;
  margin-bottom: 5px;
}

.upload-tip {
  font-size: 12px;
  color: #909399;
  text-align: center;
  padding: 0 10px;
}
</style>
