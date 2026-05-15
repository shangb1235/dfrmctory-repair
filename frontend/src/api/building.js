import request from './request'

export const getBuildingPage = (params) => request.get('/building/page', { params })
export const getBuildingById = (id) => request.get(`/building/${id}`)
export const createBuilding = (data) => request.post('/building', data)
export const updateBuilding = (data) => request.put('/building', data)
export const deleteBuilding = (id) => request.delete(`/building/${id}`)
