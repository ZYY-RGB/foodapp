import axios from 'axios'

// 社区模块状态管理
const state = {
  posts: [],
  currentPost: null,
  loading: false,
  error: null,
  total: 0,
  page: 1,
  pageSize: 10,
  filter: 'all'
}

const mutations = {
  SET_LOADING(state, status) {
    state.loading = status
  },
  SET_ERROR(state, error) {
    state.error = error
  },
  SET_POSTS(state, { posts, total }) {
    state.posts = posts
    state.total = total || posts.length
  },
  SET_CURRENT_POST(state, post) {
    state.currentPost = post
  },
  SET_PAGINATION(state, { page, pageSize }) {
    if (page) state.page = page
    if (pageSize) state.pageSize = pageSize
  },
  SET_FILTER(state, filter) {
    state.filter = filter
  },
  ADD_POST(state, post) {
    state.posts.unshift(post)
    state.total += 1
  },
  UPDATE_POST(state, updatedPost) {
    const index = state.posts.findIndex(p => p.id === updatedPost.id)
    if (index !== -1) {
      state.posts.splice(index, 1, updatedPost)
    }
    // 如果当前查看的是这个帖子，也更新它
    if (state.currentPost && state.currentPost.id === updatedPost.id) {
      state.currentPost = updatedPost
    }
  },
  REMOVE_POST(state, postId) {
    state.posts = state.posts.filter(p => p.id !== postId)
    state.total -= 1
    // 如果当前查看的是这个帖子，清除它
    if (state.currentPost && state.currentPost.id === postId) {
      state.currentPost = null
    }
  },
  ADD_COMMENT(state, { postId, comment }) {
    // 更新帖子列表中的评论
    const post = state.posts.find(p => p.id === postId)
    if (post) {
      if (!post.comments) {
        post.comments = []
      }
      post.comments.push(comment)
    }
    
    // 更新当前查看的帖子的评论
    if (state.currentPost && state.currentPost.id === postId) {
      if (!state.currentPost.comments) {
        state.currentPost.comments = []
      }
      state.currentPost.comments.push(comment)
    }
  },
  TOGGLE_LIKE_POST(state, { postId, liked }) {
    // 更新帖子列表中的点赞状态
    const post = state.posts.find(p => p.id === postId)
    if (post) {
      post.liked = liked
      post.likes = liked ? (post.likes + 1) : Math.max(0, post.likes - 1)
    }
    
    // 更新当前查看的帖子的点赞状态
    if (state.currentPost && state.currentPost.id === postId) {
      state.currentPost.liked = liked
      state.currentPost.likes = liked ? (state.currentPost.likes + 1) : Math.max(0, state.currentPost.likes - 1)
    }
  }
}

const actions = {
  // 获取帖子列表
  fetchPosts({ commit, state }) {
    commit('SET_LOADING', true)
    commit('SET_ERROR', null)
    
    // API调用
    return new Promise((resolve) => {
      axios.get('/api/community/posts', {
        params: {
          page: state.page,
          pageSize: state.pageSize,
          filter: state.filter
        }
      })
      .then(response => {
        const { data } = response.data
        commit('SET_POSTS', {
          posts: data.items || [],
          total: data.total || 0
        })
        commit('SET_LOADING', false)
        resolve(data)
      })
      .catch(error => {
        commit('SET_ERROR', error.message || '获取帖子失败')
        commit('SET_LOADING', false)
        
        // 使用模拟数据（仅在开发环境）
        if (process.env.NODE_ENV !== 'production') {
          const mockPosts = getMockPosts()
          commit('SET_POSTS', { 
            posts: mockPosts,
            total: 24
          })
        }
      })
    })
  },
  
  // 获取单个帖子详情
  fetchPostDetail({ commit }, postId) {
    commit('SET_LOADING', true)
    
    return new Promise((resolve) => {
      axios.get(`/api/community/posts/${postId}`)
        .then(response => {
          const { data } = response.data
          commit('SET_CURRENT_POST', data)
          commit('SET_LOADING', false)
          resolve(data)
        })
        .catch(error => {
          commit('SET_ERROR', error.message || '获取帖子详情失败')
          commit('SET_LOADING', false)
          
          // 使用模拟数据（仅在开发环境）
          if (process.env.NODE_ENV !== 'production') {
            const mockPost = getMockPostDetail(postId)
            commit('SET_CURRENT_POST', mockPost)
          }
        })
    })
  },
  
  // 创建新帖子
  createPost({ commit }, postData) {
    commit('SET_LOADING', true)
    
    return new Promise((resolve) => {
      axios.post('/api/community/posts', postData)
        .then(response => {
          const { data } = response.data
          
          // 如果返回了完整的帖子数据，则添加到列表
          if (data && data.postId) {
            // 通常后端只会返回ID，需要重新获取帖子列表
            // 这里简化处理，可以根据实际情况调整
            commit('ADD_POST', {
              id: data.postId,
              ...postData,
              likes: 0,
              liked: false,
              comments: [],
              createdAt: new Date()
            })
          }
          
          commit('SET_LOADING', false)
          resolve(data)
        })
        .catch(error => {
          commit('SET_ERROR', error.message || '创建帖子失败')
          commit('SET_LOADING', false)
        })
    })
  },
  
  // 更新帖子
  updatePost({ commit }, { postId, postData }) {
    commit('SET_LOADING', true)
    
    return new Promise((resolve) => {
      axios.put(`/api/community/posts/${postId}`, postData)
        .then(response => {
          const { data } = response.data
          
          // 更新帖子数据
          const updatedPost = {
            id: postId,
            ...postData,
            updatedAt: new Date()
          }
          
          commit('UPDATE_POST', updatedPost)
          commit('SET_LOADING', false)
          resolve(data)
        })
        .catch(error => {
          commit('SET_ERROR', error.message || '更新帖子失败')
          commit('SET_LOADING', false)
        })
    })
  },
  
  // 删除帖子
  deletePost({ commit }, postId) {
    commit('SET_LOADING', true)
    
    return new Promise((resolve) => {
      axios.delete(`/api/community/posts/${postId}`)
        .then(response => {
          commit('REMOVE_POST', postId)
          commit('SET_LOADING', false)
          resolve(response.data)
        })
        .catch(error => {
          commit('SET_ERROR', error.message || '删除帖子失败')
          commit('SET_LOADING', false)
        })
    })
  },
  
  // 添加评论
  addComment({ commit, rootGetters }, { postId, content }) {
    return new Promise((resolve) => {
      axios.post(`/api/community/posts/${postId}/comments`, { content })
        .then(response => {
          const { data } = response.data
          
          // 如果后端返回了完整的评论数据，则添加到帖子中
          if (data && data.commentId) {
            const userInfo = rootGetters.userInfo
            
            // 创建评论对象
            const comment = {
              id: data.commentId,
              content,
              createdAt: new Date(),
              author: {
                id: userInfo.id,
                username: userInfo.username,
                avatar: userInfo.avatar || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'
              },
              liked: false,
              likeCount: 0
            }
            
            commit('ADD_COMMENT', { postId, comment })
          }
          
          resolve(data)
        })
        .catch(error => {
          commit('SET_ERROR', error.message || '添加评论失败')
        })
    })
  },
  
  // 点赞/取消点赞
  toggleLikePost({ commit }, { postId, liked }) {
    return new Promise((resolve) => {
      axios.post(`/api/community/posts/${postId}/like`, { liked })
        .then(response => {
          commit('TOGGLE_LIKE_POST', { postId, liked })
          resolve(response.data)
        })
        .catch(error => {
          commit('SET_ERROR', error.message || '操作失败')
        })
    })
  },
  
  // 设置分页
  setPagination({ commit, dispatch }, { page, pageSize }) {
    commit('SET_PAGINATION', { page, pageSize })
    return dispatch('fetchPosts')
  },
  
  // 设置过滤条件
  setFilter({ commit, dispatch }, filter) {
    commit('SET_FILTER', filter)
    return dispatch('fetchPosts')
  }
}

const getters = {
  posts: state => state.posts,
  currentPost: state => state.currentPost,
  loading: state => state.loading,
  error: state => state.error,
  pagination: state => ({
    page: state.page,
    pageSize: state.pageSize,
    total: state.total
  }),
  filter: state => state.filter
}

// 生成模拟数据的辅助函数（仅供开发环境使用）
function getMockPosts() {
  return [
    {
      id: 1,
      title: '我的第一次面包制作经验',
      content: '今天第一次尝试自己做面包，虽然形状有点奇怪，但是味道还不错！想请教一下各位大神，怎样才能让面包更蓬松？',
      createdAt: new Date(Date.now() - 3600000 * 2),
      images: [
        'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'
      ],
      tags: ['烘焙', '面包', '新手'],
      author: {
        id: 1,
        username: '美食爱好者',
        avatar: 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'
      },
      likes: 15,
      liked: false,
      commentCount: 1
    },
    {
      id: 2,
      title: '分享一个超简单的红烧肉做法',
      content: '周末尝试了一个简化版的红烧肉做法，只需要5种食材就能完成，而且非常入味！有兴趣的朋友可以一起交流。',
      createdAt: new Date(Date.now() - 3600000 * 24),
      images: [
        'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png',
        'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'
      ],
      tags: ['红烧肉', '家常菜', '快手菜'],
      author: {
        id: 3,
        username: '家常菜专家',
        avatar: 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'
      },
      likes: 42,
      liked: true,
      commentCount: 2
    }
  ]
}

function getMockPostDetail(postId) {
  const post = getMockPosts().find(p => p.id == postId) || getMockPosts()[0]
  post.comments = [
    {
      id: 1,
      content: '面包发酵时间要足够，烤箱预热也很重要！',
      createdAt: new Date(Date.now() - 3600000),
      author: {
        id: 2,
        username: '烘焙达人',
        avatar: 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'
      },
      liked: false,
      likeCount: 3
    },
    {
      id: 2,
      content: '看起来很美味！能分享具体的步骤吗？',
      createdAt: new Date(Date.now() - 3600000 * 12),
      author: {
        id: 4,
        username: '美食探索者',
        avatar: 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'
      },
      liked: false,
      likeCount: 5
    }
  ]
  return post
}

export default {
  namespaced: true,
  state,
  mutations,
  actions,
  getters
} 