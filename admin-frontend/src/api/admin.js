import request from './request'

// ---------- 景点 ----------
export const adminPageAttractions = (params) => request.get('/admin/attractions', { params })
export const adminCreateAttraction = (data) => request.post('/admin/attractions', data)
export const adminUpdateAttraction = (id, data) => request.put(`/admin/attractions/${id}`, data)
export const adminUpdateAttractionStatus = (id, status) =>
  request.put(`/admin/attractions/${id}/status`, { status })
export const adminAddSku = (id, data) => request.post(`/admin/attractions/${id}/skus`, data)
export const adminUpdateSku = (skuId, data) => request.put(`/admin/attractions/skus/${skuId}`, data)
export const adminUpdateSkuStatus = (skuId, status) =>
  request.put(`/admin/attractions/skus/${skuId}/status`, { status })

// ---------- 酒店 ----------
export const adminPageHotels = (params) => request.get('/admin/hotels', { params })
export const adminCreateHotel = (data) => request.post('/admin/hotels', data)
export const adminUpdateHotel = (id, data) => request.put(`/admin/hotels/${id}`, data)
export const adminUpdateHotelStatus = (id, status) =>
  request.put(`/admin/hotels/${id}/status`, { status })
export const adminListRoomTypes = (id) => request.get(`/admin/hotels/${id}/room-types`)
export const adminAddRoomType = (id, data) => request.post(`/admin/hotels/${id}/room-types`, data)
export const adminUpdateRoomType = (roomTypeId, data) =>
  request.put(`/admin/hotels/room-types/${roomTypeId}`, data)
export const adminUpdateRoomTypeStatus = (roomTypeId, status) =>
  request.put(`/admin/hotels/room-types/${roomTypeId}/status`, { status })

// ---------- 交通 ----------
export const adminPageTransports = (params) => request.get('/admin/transports', { params })
export const adminCreateTransport = (data) => request.post('/admin/transports', data)
export const adminUpdateTransport = (id, data) => request.put(`/admin/transports/${id}`, data)
export const adminUpdateTransportStatus = (id, status) =>
  request.put(`/admin/transports/${id}/status`, { status })
export const adminListSeats = (id) => request.get(`/admin/transports/${id}/seats`)
export const adminAddSeat = (id, data) => request.post(`/admin/transports/${id}/seats`, data)
export const adminUpdateSeat = (seatId, data) => request.put(`/admin/transports/seats/${seatId}`, data)
export const adminUpdateSeatStatus = (seatId, status) =>
  request.put(`/admin/transports/seats/${seatId}/status`, { status })

// ---------- 分类(景点) ----------
export const listCategories = () => request.get('/attractions/categories')

// ---------- 订单/用户/索引 ----------
export const adminPageOrders = (params) => request.get('/admin/orders', { params })
export const adminPageUsers = (params) => request.get('/admin/users', { params })
export const adminSyncSearch = (type) => request.post('/admin/search/sync', null, { params: { type } })
