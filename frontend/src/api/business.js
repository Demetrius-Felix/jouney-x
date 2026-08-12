import request from './request'

// ---------- 景点 ----------
export const pageAttractions = (params) => request.get('/attractions/page', { params })
export const getAttraction = (id) => request.get(`/attractions/${id}`)
export const listCategories = () => request.get('/attractions/categories')

// ---------- 酒店 ----------
export const pageHotels = (params) => request.get('/hotels/page', { params })
export const getHotel = (id) => request.get(`/hotels/${id}`)
export const listHotelCities = () => request.get('/hotels/cities')

// ---------- 交通 ----------
export const pageTransports = (params) => request.get('/transports/page', { params })
export const getTransport = (id) => request.get(`/transports/${id}`)

// ---------- 搜索 ----------
export const searchAll = (params) => request.get('/search', { params })
export const suggestSearch = (q, limit = 10) => request.get('/search/suggest', { params: { q, limit } })
export const hotWords = () => request.get('/search/hot')
export const myHistory = () => request.get('/search/history')
export const clearHistory = () => request.delete('/search/history')
