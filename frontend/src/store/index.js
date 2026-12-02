import Vue from 'vue'
import Vuex from 'vuex'
import Cookies from 'js-cookie'
import axios from 'axios'
import community from './modules/community'

Vue.use(Vuex)

export default new Vuex.Store({
  modules: {
    community
  },
  state: {
    token: Cookies.get('token'),
    userInfo: JSON.parse(localStorage.getItem('userInfo')) || {}
  },
  mutations: {
    SET_TOKEN(state, token) {
      state.token = token
      Cookies.set('token', token, { expires: 1 }) // 1 day
    },
    SET_USER_INFO(state, userInfo) {
      state.userInfo = userInfo
      localStorage.setItem('userInfo', JSON.stringify(userInfo))
    },
    LOGOUT(state) {
      state.token = null
      state.userInfo = {}
      Cookies.remove('token')
      localStorage.removeItem('userInfo')
    }
  },
  actions: {
    // Login action
    login({ commit }, loginData) {
      return new Promise((resolve, reject) => {
        console.log('尝试登录用户:', loginData.username)
        console.log('登录请求数据格式:', JSON.stringify(loginData))
        
        // 确保传递正确的登录数据格式
        const formattedData = {
          username: loginData.username,
          password: loginData.password
        }
        
        axios.post('/api/user/login', formattedData)
          .then(response => {
            console.log('登录API完整响应:', response)
            
            // 检查响应状态码
            if (!response.data) {
              console.error('登录API响应格式异常，缺少data字段')
              return reject(new Error('登录响应格式异常'))
            }
            
            // 直接处理标准响应格式
            // 后端返回格式是 { code: 200, data: { ... }, message: "success" }
            const responseBody = response.data
            
            // 检查是否成功
            if (responseBody.code !== 200 && responseBody.code !== 0) {
              console.error('登录API返回错误状态码:', responseBody.code, responseBody.message)
              return reject(new Error(responseBody.message || '登录失败'))
            }
            
            // 获取实际的数据部分
            const responseData = responseBody.data || {}
            console.log('登录API响应数据:', responseData)
            
            if (!responseData.token) {
              console.error('登录API响应缺少token字段:', responseData)
              return reject(new Error('登录响应缺少token'))
            }
            
            // 检查administrators字段的值
            console.log('用户管理员状态(原始值):', responseData.administrators)
            
            // 检查管理员状态 - 增加多种可能的格式支持
            const isAdmin = 
              responseData.administrators === "管理员" || 
              responseData.administrators === true || 
              responseData.administrators === 1 || 
              responseData.administrators === "1" ||
              responseData.administrators === "true" ||
              responseData.administrator === true;
            
            console.log('最终管理员状态判断结果:', isAdmin);
            
            // 确保用户数据已正确设置
            const userInfo = {
              id: responseData.userId || responseData.id || 0,
              username: responseData.username || loginData.username,
              avatar: responseData.avatar || 'default-avatar.png',
              administrator: isAdmin
            }
            
            // 先存储令牌
            commit('SET_TOKEN', responseData.token)
            // 然后存储用户信息
            commit('SET_USER_INFO', userInfo)
            
            console.log('Vuex状态更新完成, 管理员状态:', isAdmin)
            
            // 确保这些数据已经被同步到localStorage/cookie
            // 强制同步确保数据已写入
            localStorage.setItem('userInfo', JSON.stringify(userInfo))
            Cookies.set('token', responseData.token, { expires: 1 })
            
            // 确认一下数据是否真的已保存
            console.log('存储验证：', {
              token: Cookies.get('token'),
              userInfo: JSON.parse(localStorage.getItem('userInfo'))
            })
            
            resolve(responseData)
          })
          .catch(error => {
            console.error('登录API调用失败:', error)
            
            if (error.response) {
              console.error('错误响应状态码:', error.response.status)
              console.error('错误响应数据:', error.response.data)
              const errorMsg = error.response.data && error.response.data.message ? error.response.data.message : '服务器错误'
              reject(new Error(errorMsg))
            } else if (error.request) {
              console.error('未收到响应:', error.request)
              reject(new Error('服务器没有响应，请检查网络连接'))
            } else {
              console.error('请求配置错误:', error.message)
              reject(error)
            }
          })
      })
    },
    
    // Register action
    register(_, registerData) {
      return new Promise((resolve, reject) => {
        axios.post('/api/user/register', registerData)
          .then(response => {
            resolve(response.data)
          })
          .catch(error => {
            reject(error)
          })
      })
    },
    
    // Logout action
    logout({ commit }) {
      commit('LOGOUT')
    },
    
    // Get user info
    getUserInfo({ commit }, userId) {
      return new Promise((resolve, reject) => {
        axios.get(`/api/user/info/${userId}`)
          .then(response => {
            const { data } = response.data
            
            // 确保正确解析管理员状态
            commit('SET_USER_INFO', {
              id: data.id,
              username: data.username,
              avatar: data.avatar,
              administrator: data.administrators === "管理员"
            })
            
            resolve(data)
          })
          .catch(error => {
            reject(error)
          })
      })
    },
    
    // 创建管理员账号并直接登录
    createAndLoginAdmin({ dispatch }) {
      return new Promise((resolve, reject) => {
        // 先创建管理员账号
        axios.post('/api/user/create-admin')
          .then(response => {
            const { data } = response
            // 使用返回的管理员账号登录
            dispatch('login', {
              username: data.username,
              password: data.password
            })
              .then(loginResponse => {
                resolve(loginResponse)
              })
              .catch(error => {
                reject(error)
              })
          })
          .catch(error => {
            reject(error)
          })
      })
    }
  },
  getters: {
    token: state => state.token,
    userInfo: state => state.userInfo,
    isLoggedIn: state => !!state.token
  }
}) 