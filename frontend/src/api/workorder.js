import request from './request'

export const getWorkOrderPage = (params) => request.get('/work-order/page', { params })
export const getWorkOrderByRequestId = (requestId) => request.get(`/work-order/request/${requestId}`)
export const reviewRepair = (data) => request.post('/work-order/review', data)
export const assignStaff = (data) => request.post('/work-order/assign', data)
export const startWork = (data) => request.post('/work-order/start', data)
export const finishWork = (data) => request.post('/work-order/finish', data)
export const acceptWork = (data) => request.post('/work-order/accept', data)
