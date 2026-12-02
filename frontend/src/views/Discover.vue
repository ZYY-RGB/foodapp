<template>
  <div class="discover-container">
    <div class="discover-header">
      <h1>发现附近美食</h1>
      <p>探索您周边的特色餐厅和美食</p>
    </div>

    <div class="search-bar">
      <el-input
        v-model="searchKeyword"
        placeholder="搜索美食、餐厅..."
        prefix-icon="el-icon-search"
        @keyup.enter.native="searchNearby"
        class="search-input">
        <el-button slot="append" @click="searchNearby">搜索</el-button>
      </el-input>
      <el-button type="primary" @click="locateMe" icon="el-icon-location">定位我的位置</el-button>
    </div>

    <div class="map-container">
      <div id="baiduMap" class="baidu-map"></div>
      
      <div class="restaurant-list">
        <el-card v-if="loading" class="loading-card">
          <el-skeleton :rows="5" animated />
        </el-card>
        
        <div v-else-if="restaurants.length === 0" class="empty-state">
          <i class="el-icon-location-outline"></i>
          <p>暂无附近美食信息</p>
          <el-button type="primary" @click="locateMe">定位我的位置</el-button>
        </div>
        
        <el-card 
          v-else
          v-for="(restaurant, index) in restaurants" 
          :key="index" 
          class="restaurant-card"
          shadow="hover"
          @click.native="selectRestaurant(restaurant)">
          <div class="restaurant-info">
            <div class="restaurant-header">
              <h3>{{ restaurant.name }}</h3>
              <el-tag v-if="restaurant.type" size="small">{{ restaurant.type }}</el-tag>
            </div>
            <div class="restaurant-detail">
              <p><i class="el-icon-location"></i> {{ restaurant.address }}</p>
              <p v-if="restaurant.distance"><i class="el-icon-map-location"></i> 距离: {{ restaurant.distance }}</p>
              <p v-if="restaurant.phone"><i class="el-icon-phone"></i> {{ restaurant.phone }}</p>
            </div>
            <div class="restaurant-actions">
              <el-button size="small" type="text" @click.stop="navigateTo(restaurant)">
                <i class="el-icon-guide"></i> 导航
              </el-button>
              <el-button size="small" type="text" @click.stop="viewDetail(restaurant)">
                <i class="el-icon-view"></i> 详情
              </el-button>
            </div>
          </div>
        </el-card>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'Discover',
  data() {
    return {
      map: null,
      searchKeyword: '美食',
      currentLocation: null,
      restaurants: [],
      loading: false,
      markers: []
    }
  },
  mounted() {
    this.loadBaiduMapScript()
  },
  beforeDestroy() {
    // 清理地图资源
    if (this.map) {
      this.map = null
    }
  },
  methods: {
    // 加载百度地图脚本
    loadBaiduMapScript() {
      if (window.BMap) {
        this.initMap()
        return
      }

      // 显示加载提示
      const loading = this.$loading({
        lock: true,
        text: '正在加载地图...',
        spinner: 'el-icon-loading',
        background: 'rgba(0, 0, 0, 0.7)'
      })

      const script = document.createElement('script')
      // 百度地图AK密钥
      script.src = 'https://api.map.baidu.com/api?v=3.0&ak=as935sQ15dp5vbKyRVfCPN2sxE4B2wRj&callback=initBaiduMap'
      script.async = true
      
      // 加载超时处理
      const timeout = setTimeout(() => {
        loading.close()
        this.$message.error('地图加载超时,请刷新页面重试')
      }, 15000)
      
      window.initBaiduMap = () => {
        clearTimeout(timeout)
        loading.close()
        this.initMap()
      }
      
      script.onerror = () => {
        clearTimeout(timeout)
        loading.close()
        this.$message.error('地图加载失败,请检查网络连接')
      }
      
      document.head.appendChild(script)
    },
    
    // 初始化地图
    initMap() {
      // 创建地图实例
      this.map = new window.BMap.Map('baiduMap')
      
      // 设置默认中心点(北京天安门)
      const point = new window.BMap.Point(116.404, 39.915)
      this.map.centerAndZoom(point, 15)
      
      // 启用滚轮缩放
      this.map.enableScrollWheelZoom(true)
      
      // 添加地图控件
      this.map.addControl(new window.BMap.NavigationControl())
      this.map.addControl(new window.BMap.ScaleControl())
      this.map.addControl(new window.BMap.OverviewMapControl())
      
      // 自动定位
      this.locateMe()
    },
    
    // 定位当前位置
    locateMe() {
      if (!this.map) {
        this.$message.warning('地图正在加载中,请稍候...')
        return
      }
      
      this.loading = true
      
      // 方法1: 使用百度地图定位
      const geolocation = new window.BMap.Geolocation()
      
      geolocation.getCurrentPosition((result) => {
        if (geolocation.getStatus() === window.BMAP_STATUS_SUCCESS) {
          this.currentLocation = result.point
          
          // 设置地图中心点
          this.map.centerAndZoom(result.point, 15)
          
          // 清除之前的标记
          this.map.clearOverlays()
          
          // 添加当前位置标记
          const marker = new window.BMap.Marker(result.point, {
            icon: new window.BMap.Icon(
              'data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iMzIiIGhlaWdodD0iMzIiIHZpZXdCb3g9IjAgMCAzMiAzMiIgZmlsbD0ibm9uZSIgeG1sbnM9Imh0dHA6Ly93d3cudzMub3JnLzIwMDAvc3ZnIj4KPGNpcmNsZSBjeD0iMTYiIGN5PSIxNiIgcj0iMTQiIGZpbGw9IiM0MDlFRkYiIGZpbGwtb3BhY2l0eT0iMC4zIi8+CjxjaXJjbGUgY3g9IjE2IiBjeT0iMTYiIHI9IjgiIGZpbGw9IiM0MDlFRkYiLz4KPGNpcmNsZSBjeD0iMTYiIGN5PSIxNiIgcj0iNCIgZmlsbD0id2hpdGUiLz4KPC9zdmc+',
              new window.BMap.Size(32, 32)
            )
          })
          this.map.addOverlay(marker)
          
          // 添加定位圆圈
          const circle = new window.BMap.Circle(result.point, 1000, {
            strokeColor: '#409EFF',
            strokeWeight: 2,
            strokeOpacity: 0.5,
            fillColor: '#409EFF',
            fillOpacity: 0.1
          })
          this.map.addOverlay(circle)
          
          this.$message.success('定位成功')
          
          // 搜索附近美食
          this.searchNearby()
        } else {
          // 百度定位失败,尝试使用浏览器定位
          this.tryBrowserGeolocation()
        }
      }, { enableHighAccuracy: true })
    },
    
    // 尝试使用浏览器原生定位
    tryBrowserGeolocation() {
      if (!navigator.geolocation) {
        this.$message.error('您的浏览器不支持定位功能')
        this.useDefaultLocation()
        return
      }
      
      navigator.geolocation.getCurrentPosition(
        (position) => {
          // 将GPS坐标转换为百度坐标
          const ggPoint = new window.BMap.Point(position.coords.longitude, position.coords.latitude)
          
          // 坐标转换
          const convertor = new window.BMap.Convertor()
          convertor.translate([ggPoint], 1, 5, (data) => {
            if (data.status === 0) {
              this.currentLocation = data.points[0]
              
              // 设置地图中心点
              this.map.centerAndZoom(this.currentLocation, 15)
              
              // 清除之前的标记
              this.map.clearOverlays()
              
              // 添加当前位置标记
              const marker = new window.BMap.Marker(this.currentLocation)
              this.map.addOverlay(marker)
              
              // 添加定位圆圈
              const circle = new window.BMap.Circle(this.currentLocation, 1000, {
                strokeColor: '#409EFF',
                strokeWeight: 2,
                strokeOpacity: 0.5,
                fillColor: '#409EFF',
                fillOpacity: 0.1
              })
              this.map.addOverlay(circle)
              
              this.$message.success('定位成功')
              
              // 搜索附近美食
              this.searchNearby()
            } else {
              this.$message.warning('坐标转换失败,使用默认位置')
              this.useDefaultLocation()
            }
          })
        },
        (error) => {
          let errorMsg = '定位失败'
          switch(error.code) {
            case error.PERMISSION_DENIED:
              errorMsg = '您拒绝了定位请求,请在浏览器设置中允许定位'
              break
            case error.POSITION_UNAVAILABLE:
              errorMsg = '位置信息不可用'
              break
            case error.TIMEOUT:
              errorMsg = '定位请求超时'
              break
          }
          this.$message.warning(errorMsg + ',使用默认位置')
          this.useDefaultLocation()
        },
        {
          enableHighAccuracy: true,
          timeout: 10000,
          maximumAge: 0
        }
      )
    },
    
    // 使用默认位置(北京)
    useDefaultLocation() {
      this.loading = false
      const defaultPoint = new window.BMap.Point(116.404, 39.915)
      this.currentLocation = defaultPoint
      this.map.centerAndZoom(defaultPoint, 13)
      
      // 添加提示
      this.$notify({
        title: '提示',
        message: '已使用默认位置(北京),您可以手动搜索其他地区',
        type: 'info',
        duration: 3000
      })
      
      // 搜索附近美食
      this.searchNearby()
    },
    
    // 搜索附近美食
    searchNearby() {
      if (!this.map) {
        this.$message.warning('地图正在加载中,请稍候...')
        return
      }
      
      this.loading = true
      
      // 清除之前的标记
      this.clearMarkers()
      
      // 获取当前地图中心点
      const center = this.currentLocation || this.map.getCenter()
      
      // 使用百度地图POI搜索
      const local = new window.BMap.LocalSearch(this.map, {
        renderOptions: { map: this.map, autoViewport: false },
        onSearchComplete: (results) => {
          this.loading = false
          
          if (local.getStatus() === window.BMAP_STATUS_SUCCESS) {
            this.restaurants = []
            const numPois = results.getCurrentNumPois()
            
            if (numPois === 0) {
              this.$message.info('附近暂无相关美食信息,请尝试其他关键词')
              return
            }
            
            // 遍历搜索结果
            for (let i = 0; i < Math.min(numPois, 20); i++) { // 最多显示20个
              const poi = results.getPoi(i)
              
              if (!poi || !poi.point) continue
              
              // 添加到餐厅列表
              this.restaurants.push({
                name: poi.title || '未知餐厅',
                address: poi.address || '地址未知',
                phone: poi.phoneNumber || '暂无电话',
                type: this.getPoiType(poi.type),
                point: poi.point,
                distance: this.calculateDistance(center, poi.point)
              })
              
              // 添加标记
              const marker = new window.BMap.Marker(poi.point)
              this.map.addOverlay(marker)
              this.markers.push(marker)
              
              // 添加点击事件
              marker.addEventListener('click', () => {
                this.showInfoWindow(poi)
              })
            }
            
            this.$message.success(`找到 ${this.restaurants.length} 个相关结果`)
          } else if (local.getStatus() === window.BMAP_STATUS_CITY_LIST) {
            this.$message.warning('搜索结果在多个城市,请缩小搜索范围')
          } else if (local.getStatus() === window.BMAP_STATUS_UNKNOWN_LOCATION) {
            this.$message.error('位置信息无效,请重新定位')
          } else if (local.getStatus() === window.BMAP_STATUS_INVALID_REQUEST) {
            this.$message.error('搜索请求无效,请检查搜索关键词')
          } else {
            this.$message.error('搜索失败,请稍后重试')
          }
        }
      })
      
      // 执行搜索
      try {
        local.searchNearby(this.searchKeyword, center, 2000)
      } catch (error) {
        this.loading = false
        this.$message.error('搜索出错: ' + error.message)
      }
    },
    
    // 获取POI类型
    getPoiType(type) {
      const typeMap = {
        0: '餐厅',
        1: '酒店',
        2: '休闲娱乐',
        3: '生活服务',
        4: '购物',
        5: '美食',
        6: '旅游景点',
        7: '交通设施',
        8: '金融',
        9: '房地产',
        10: '公司企业',
        11: '政府机构',
        12: '出入口',
        13: '自然地物'
      }
      return typeMap[type] || '美食'
    },
    
    // 清除地图标记
    clearMarkers() {
      this.markers.forEach(marker => {
        this.map.removeOverlay(marker)
      })
      this.markers = []
    },
    
    // 显示信息窗口
    showInfoWindow(poi) {
      const infoWindow = new window.BMap.InfoWindow(`
        <div style="padding: 10px;">
          <h4 style="margin: 0 0 10px 0;">${poi.title}</h4>
          <p style="margin: 5px 0;"><strong>地址:</strong> ${poi.address}</p>
          ${poi.phoneNumber ? `<p style="margin: 5px 0;"><strong>电话:</strong> ${poi.phoneNumber}</p>` : ''}
        </div>
      `)
      this.map.openInfoWindow(infoWindow, poi.point)
    },
    
    // 计算距离
    calculateDistance(point1, point2) {
      if (!point1 || !point2) return '未知'
      
      const distance = this.map.getDistance(point1, point2)
      
      if (distance < 1000) {
        return Math.round(distance) + 'm'
      } else {
        return (distance / 1000).toFixed(1) + 'km'
      }
    },
    
    // 选择餐厅
    selectRestaurant(restaurant) {
      if (restaurant.point) {
        this.map.centerAndZoom(restaurant.point, 17)
        this.showInfoWindow({
          title: restaurant.name,
          address: restaurant.address,
          phoneNumber: restaurant.phone,
          point: restaurant.point
        })
      }
    },
    
    // 导航到餐厅
    navigateTo(restaurant) {
      if (!restaurant.point) {
        this.$message.warning('无法获取餐厅位置信息')
        return
      }
      
      // 打开百度地图导航
      const url = `https://api.map.baidu.com/direction?origin=latlng:${this.currentLocation ? this.currentLocation.lat + ',' + this.currentLocation.lng : ''}&destination=latlng:${restaurant.point.lat},${restaurant.point.lng}&mode=driving&region=${encodeURIComponent(restaurant.address)}&output=html&src=webapp.baidu.openAPIdemo`
      
      window.open(url, '_blank')
    },
    
    // 查看详情
    viewDetail(restaurant) {
      this.$alert(`
        <div style="text-align: left;">
          <h3>${restaurant.name}</h3>
          <p><strong>地址:</strong> ${restaurant.address}</p>
          <p><strong>电话:</strong> ${restaurant.phone}</p>
          <p><strong>距离:</strong> ${restaurant.distance}</p>
        </div>
      `, '餐厅详情', {
        dangerouslyUseHTMLString: true,
        confirmButtonText: '关闭'
      })
    }
  }
}
</script>

<style scoped>
.discover-container {
  min-height: 100vh;
  background: #f5f7fa;
  padding: 20px;
}

.discover-header {
  text-align: center;
  margin-bottom: 30px;
}

.discover-header h1 {
  font-size: 32px;
  color: #303133;
  margin-bottom: 10px;
}

.discover-header p {
  font-size: 16px;
  color: #909399;
}

.search-bar {
  max-width: 800px;
  margin: 0 auto 20px;
  display: flex;
  gap: 10px;
}

.search-input {
  flex: 1;
}

.map-container {
  display: flex;
  gap: 20px;
  max-width: 1400px;
  margin: 0 auto;
  height: calc(100vh - 250px);
}

.baidu-map {
  flex: 1;
  min-height: 500px;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.restaurant-list {
  width: 350px;
  overflow-y: auto;
  padding-right: 10px;
}

.restaurant-list::-webkit-scrollbar {
  width: 6px;
}

.restaurant-list::-webkit-scrollbar-thumb {
  background: #dcdfe6;
  border-radius: 3px;
}

.loading-card {
  margin-bottom: 15px;
}

.empty-state {
  text-align: center;
  padding: 60px 20px;
  color: #909399;
}

.empty-state i {
  font-size: 64px;
  color: #dcdfe6;
  margin-bottom: 20px;
}

.restaurant-card {
  margin-bottom: 15px;
  cursor: pointer;
  transition: all 0.3s;
}

.restaurant-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.15);
}

.restaurant-info {
  padding: 5px;
}

.restaurant-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.restaurant-header h3 {
  margin: 0;
  font-size: 16px;
  color: #303133;
}

.restaurant-detail p {
  margin: 5px 0;
  font-size: 14px;
  color: #606266;
  display: flex;
  align-items: center;
}

.restaurant-detail i {
  margin-right: 5px;
  color: #909399;
}

.restaurant-actions {
  margin-top: 10px;
  padding-top: 10px;
  border-top: 1px solid #ebeef5;
  display: flex;
  justify-content: space-around;
}

@media (max-width: 768px) {
  .map-container {
    flex-direction: column;
    height: auto;
  }
  
  .baidu-map {
    height: 400px;
  }
  
  .restaurant-list {
    width: 100%;
    max-height: 500px;
  }
  
  .search-bar {
    flex-direction: column;
  }
}
</style>
