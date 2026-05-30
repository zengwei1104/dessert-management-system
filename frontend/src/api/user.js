import api from './axios'

export const getUserInfo = () => api.get('/user/info')

export const changePassword = (data) => api.post('/user/change-password', data)
