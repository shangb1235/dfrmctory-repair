import request from './request'

export const getRepairPage = (params) => request.get('/repair/page', { params })
export const getRepairById = (id) => request.get(`/repair/${id}`)
export const submitRepair = (data) => request.post('/repair', data)
export const cancelRepair = (id) => request.put(`/repair/${id}/cancel`)
export const rateRepair = (id, data) => request.put(`/repair/${id}/rate`, data)
