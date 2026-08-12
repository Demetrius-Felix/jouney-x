import request from './request'

// ---------- 认证 ----------
export const sendCode = (data) => request.post('/auth/code', data)
export const register = (data) => request.post('/auth/register', data)
export const login = (data) => request.post('/auth/login', data)
export const refresh = (refreshToken) => request.post('/auth/refresh', { refreshToken })

// ---------- 用户 ----------
export const getUserMe = () => request.get('/users/me')
export const updateUserMe = (data) => request.put('/users/me', data)
export const getUserById = (id) => request.get(`/users/${id}`)

export const listAddresses = () => request.get('/users/me/addresses')
export const addAddress = (data) => request.post('/users/me/addresses', data)
export const updateAddress = (id, data) => request.put(`/users/me/addresses/${id}`, data)
export const deleteAddress = (id) => request.delete(`/users/me/addresses/${id}`)
export const setDefaultAddress = (id) => request.put(`/users/me/addresses/${id}/default`)

export const listTravelers = () => request.get('/users/me/travelers')
export const addTraveler = (data) => request.post('/users/me/travelers', data)
export const updateTraveler = (id, data) => request.put(`/users/me/travelers/${id}`, data)
export const deleteTraveler = (id) => request.delete(`/users/me/travelers/${id}`)
