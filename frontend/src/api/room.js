import request from './request'

export const getRoomPage = (params) => request.get('/room/page', { params })
export const getRoomById = (id) => request.get(`/room/${id}`)
export const createRoom = (data) => request.post('/room', data)
export const updateRoom = (data) => request.put('/room', data)
export const deleteRoom = (id) => request.delete(`/room/${id}`)
export const getBeds = (roomId) => request.get(`/room/${roomId}/beds`)
export const assignBed = (data) => request.post('/room/bed/assign', data)
export const checkoutBed = (bedId) => request.post(`/room/bed/checkout/${bedId}`)
