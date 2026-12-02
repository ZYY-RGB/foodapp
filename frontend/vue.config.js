module.exports = {
  devServer: {
    port: 8083,
    proxy: {
      '/api': {
        target: 'http://localhost:8086',  // 确保这个端口与后端一致
        changeOrigin: true,
        secure: false,
        ws: true,
        logLevel: 'debug',  // 增加日志级别，方便调试
        pathRewrite: {
          '^/api': '/api'  // 保持 /api 前缀
        },
        onProxyReq: function(proxyReq, req, res) {
          // 打印代理请求信息
          console.log('代理请求:', req.method, req.url);
        },
        onProxyRes: function(proxyRes, req, res) {
          // 打印代理响应信息
          console.log('代理响应:', proxyRes.statusCode, req.url);
        },
        onError: function(err, req, res) {
          // 打印代理错误信息
          console.error('代理错误:', err);
        }
      },
      // 添加登录路由特殊处理
      '/login': {
        target: 'http://localhost:8086/api/user',  
        changeOrigin: true,
        pathRewrite: {
          '^/login': '/login'
        }
      },
      // 添加备用路径配置
      '/system': {
        target: 'http://localhost:8086/api',
        changeOrigin: true,
        pathRewrite: {
          '^/system': '/system'
        }
      },
      // 添加图片资源处理
      '/assets': {
        target: 'http://localhost:8086',
        changeOrigin: true
      }
    },
    // 放宽CORS限制
    headers: {
      'Access-Control-Allow-Origin': '*',
      'Access-Control-Allow-Methods': 'GET, POST, PUT, DELETE, PATCH, OPTIONS',
      'Access-Control-Allow-Headers': 'X-Requested-With, content-type, Authorization'
    }
  },
  // 生产环境不生成sourceMap
  productionSourceMap: false
} 