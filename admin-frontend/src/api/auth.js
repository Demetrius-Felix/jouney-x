import request from './request'

export const login = (data) => request.post('/auth/login', data)
export const getUserMe = () => request.get('/users/me')
