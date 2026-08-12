import request from './request'

// ---------- 订单 ----------
export const createOrder = (data) => request.post('/orders', data)
export const pageMyOrders = (params) => request.get('/orders/page', { params })
export const getOrder = (id) => request.get(`/orders/${id}`)
export const payOrder = (id) => request.post(`/orders/${id}/pay`)
export const cancelOrder = (id) => request.post(`/orders/${id}/cancel`)
export const refundOrder = (id) => request.post(`/orders/${id}/refund`)

// ---------- 收藏 ----------
export const addFavorite = (data) => request.post('/favorites', data)
export const removeFavorite = (targetType, targetId) =>
  request.delete('/favorites', { params: { targetType, targetId } })
export const checkFavorite = (targetType, targetId) =>
  request.get('/favorites/check', { params: { targetType, targetId } })
export const pageFavorites = (params) => request.get('/favorites/page', { params })

// ---------- 评价 ----------
export const pageReviews = (params) => request.get('/reviews/page', { params })
export const reviewStats = (targetType, targetId) =>
  request.get('/reviews/stats', { params: { targetType, targetId } })
export const pageMyReviews = (params) => request.get('/reviews/mine', { params })
export const createReview = (data) => request.post('/reviews', data)
export const toggleLike = (id) => request.post(`/reviews/${id}/like`)
export const deleteReview = (id) => request.delete(`/reviews/${id}`)

// ---------- 行程 ----------
export const pageMyItineraries = (params) => request.get('/itineraries/page', { params })
export const pageSharedItineraries = (params) => request.get('/itineraries/shared', { params })
export const getItinerary = (id) => request.get(`/itineraries/${id}`)
export const createItinerary = (data) => request.post('/itineraries', data)
export const updateItinerary = (id, data) => request.put(`/itineraries/${id}`, data)
export const deleteItinerary = (id) => request.delete(`/itineraries/${id}`)
export const publishItinerary = (id) => request.put(`/itineraries/${id}/publish`)
export const listItineraryItems = (id) => request.get(`/itineraries/${id}/items`)
export const addItineraryItem = (id, data) => request.post(`/itineraries/${id}/items`, data)
export const updateItineraryItem = (id, itemId, data) => request.put(`/itineraries/${id}/items/${itemId}`, data)
export const deleteItineraryItem = (id, itemId) => request.delete(`/itineraries/${id}/items/${itemId}`)
