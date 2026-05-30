import api from './axios'

export const getDesserts = () => api.get('/desserts')
export const createDessert = (data) => api.post('/desserts', data)
export const updateDessert = (id, data) => api.put(`/desserts/${id}`, data)
export const deleteDessert = (id) => api.delete(`/desserts/${id}`)
export const uploadImage = (formData) => api.post('/upload', formData)