import request from './request'

export const getNotificationPage = (params) => request.get('/notification/page', { params })
export const getUnreadCount = () => request.get('/notification/unread-count')
export const markAsRead = (id) => request.put(`/notification/${id}/read`)
export const markAllAsRead = () => request.put('/notification/read-all')
