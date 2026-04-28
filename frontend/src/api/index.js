import axios from 'axios'
import { ElMessage } from 'element-plus'

const request = axios.create({
  baseURL: '/api',
  timeout: 30000
})

request.interceptors.request.use(
  config => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers['token'] = token
    }
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

request.interceptors.response.use(
  response => {
    const res = response.data
    if (res.code !== 200) {
      ElMessage.error(res.message || '请求失败')
      if (res.code === 401) {
        localStorage.removeItem('token')
        localStorage.removeItem('userInfo')
        window.location.href = '/login'
      }
      return Promise.reject(new Error(res.message || '请求失败'))
    }
    return res
  },
  error => {
    ElMessage.error(error.message || '网络错误')
    return Promise.reject(error)
  }
)

export const login = (data) => request.post('/login', data)

export const getUserInfo = () => request.get('/user/info')

export const getTableList = (params) => request.get('/table/list', { params })
export const getTablePage = (params) => request.get('/table/page', { params })
export const getTableById = (id) => request.get(`/table/${id}`)
export const addTable = (data) => request.post('/table', data)
export const updateTable = (id, data) => request.put(`/table/${id}`, data)
export const deleteTable = (id) => request.delete(`/table/${id}`)

export const getCategoryList = () => request.get('/dish/category/list')
export const addCategory = (data) => request.post('/dish/category', data)
export const updateCategory = (id, data) => request.put(`/dish/category/${id}`, data)
export const deleteCategory = (id) => request.delete(`/dish/category/${id}`)

export const getDishList = (params) => request.get('/dish/list', { params })
export const getDishPage = (params) => request.get('/dish/page', { params })
export const getFeaturedDishes = () => request.get('/dish/featured')
export const getNonPopularDishes = () => request.get('/dish/non-popular')
export const getDishById = (id) => request.get(`/dish/${id}`)
export const addDish = (data) => request.post('/dish', data)
export const updateDish = (id, data) => request.put(`/dish/${id}`, data)
export const updateDishPrice = (id, data) => request.put(`/dish/${id}/price`, data)
export const toggleFeatured = (id) => request.put(`/dish/${id}/toggle-featured`)
export const deleteDish = (id) => request.delete(`/dish/${id}`)
export const deleteNonPopularDish = (id) => request.delete(`/dish/non-popular/${id}`)

export const getOrderPage = (params) => request.get('/order/page', { params })
export const getOrderDetail = (id) => request.get(`/order/${id}`)
export const reserveTable = (data) => request.post('/order/reserve', data)
export const createOrder = (data) => request.post('/order', data)
export const addOrderItems = (orderId, data) => request.post(`/order/${orderId}/items`, data)
export const cancelOrder = (orderId, data) => request.put(`/order/${orderId}/cancel`, data)
export const completeOrder = (orderId) => request.put(`/order/${orderId}/complete`)
export const getActiveOrderByTableId = (tableId) => request.get(`/order/table/${tableId}/active`)

export default request
