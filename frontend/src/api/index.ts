import axios from 'axios'
import type { AxiosResponse } from 'axios'
import { ElMessage } from 'element-plus'

const api = axios.create({
  baseURL: '/api',
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json'
  }
})

api.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

api.interceptors.response.use(
  (response: AxiosResponse) => {
    const res = response.data
    if (res.code !== 200) {
      ElMessage.error(res.message || '请求失败')
      return Promise.reject(new Error(res.message || '请求失败'))
    }
    return res
  },
  (error) => {
    ElMessage.error(error.message || '网络错误')
    return Promise.reject(error)
  }
)

export const userApi = {
  login: (data: { username: string; password: string }) =>
    api.post('/users/login', data),
  register: (data: any) =>
    api.post('/users/register', data),
  getById: (id: number) =>
    api.get(`/users/${id}`),
  update: (id: number, data: any) =>
    api.put(`/users/${id}`, data),
  list: () =>
    api.get('/users')
}

export const dishApi = {
  getFeatured: () =>
    api.get('/dishes/featured'),
  list: () =>
    api.get('/dishes'),
  getById: (id: number) =>
    api.get(`/dishes/${id}`),
  page: (params: { pageNum?: number; pageSize?: number; name?: string; categoryId?: number }) =>
    api.get('/dishes/page', { params }),
  create: (data: any) =>
    api.post('/dishes', data),
  update: (id: number, data: any) =>
    api.put(`/dishes/${id}`, data),
  delete: (id: number) =>
    api.delete(`/dishes/${id}`),
  toggleFeatured: (id: number) =>
    api.put(`/dishes/${id}/featured`),
  cleanUnpopular: () =>
    api.post('/dishes/clean-unpopular')
}

export const categoryApi = {
  list: () =>
    api.get('/categories'),
  page: (params: { pageNum?: number; pageSize?: number }) =>
    api.get('/categories/page', { params }),
  getById: (id: number) =>
    api.get(`/categories/${id}`),
  create: (data: any) =>
    api.post('/categories', data),
  update: (id: number, data: any) =>
    api.put(`/categories/${id}`, data),
  delete: (id: number) =>
    api.delete(`/categories/${id}`)
}

export const tableApi = {
  getAvailable: () =>
    api.get('/tables/available'),
  list: () =>
    api.get('/tables'),
  page: (params: { pageNum?: number; pageSize?: number; status?: number }) =>
    api.get('/tables/page', { params }),
  getById: (id: number) =>
    api.get(`/tables/${id}`),
  create: (data: any) =>
    api.post('/tables', data),
  update: (id: number, data: any) =>
    api.put(`/tables/${id}`, data),
  updateStatus: (id: number, status: number) =>
    api.put(`/tables/${id}/status`, null, { params: { status } }),
  delete: (id: number) =>
    api.delete(`/tables/${id}`)
}

export const orderApi = {
  getByUserId: (userId: number) =>
    api.get(`/orders/user/${userId}`),
  list: () =>
    api.get('/orders'),
  page: (params: { pageNum?: number; pageSize?: number; userId?: number; status?: number }) =>
    api.get('/orders/page', { params }),
  getById: (id: number) =>
    api.get(`/orders/${id}`),
  create: (data: any) =>
    api.post('/orders', data),
  updateStatus: (id: number, status: number) =>
    api.put(`/orders/${id}/status`, null, { params: { status } }),
  cancel: (id: number) =>
    api.post(`/orders/${id}/cancel`)
}

export const reservationApi = {
  getByUserId: (userId: number) =>
    api.get(`/reservations/user/${userId}`),
  list: () =>
    api.get('/reservations'),
  page: (params: { pageNum?: number; pageSize?: number; userId?: number; status?: number }) =>
    api.get('/reservations/page', { params }),
  getById: (id: number) =>
    api.get(`/reservations/${id}`),
  create: (data: any) =>
    api.post('/reservations', data),
  updateStatus: (id: number, status: number) =>
    api.put(`/reservations/${id}/status`, null, { params: { status } }),
  cancel: (id: number) =>
    api.post(`/reservations/${id}/cancel`)
}

export default api