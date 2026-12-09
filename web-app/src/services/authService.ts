import { apiClient } from './apiClient'
import type { ApiResponse, AuthData, LoginRequest, RegisterRequest, User } from '../types/api'

export const authService = {
  async login(payload: LoginRequest): Promise<AuthData> {
    const res = await apiClient.post<ApiResponse<AuthData>>('/auth/login.php', payload)
    if (res.data.status !== 'success' || !res.data.data?.token || !res.data.data?.user) {
      throw new Error(res.data.message || 'Login failed.')
    }
    return res.data.data
  },

  async register(payload: RegisterRequest): Promise<AuthData> {
    const res = await apiClient.post<ApiResponse<AuthData>>('/auth/register.php', payload)
    if (res.data.status !== 'success' || !res.data.data?.token || !res.data.data?.user) {
      throw new Error(res.data.message || 'Registration failed.')
    }
    return res.data.data
  },

  async getMe(): Promise<User> {
    const res = await apiClient.get<ApiResponse<{ user: User }>>('/auth/me.php')
    if (res.data.status !== 'success' || !res.data.data?.user) {
      throw new Error(res.data.message || 'Failed to retrieve profile.')
    }
    return res.data.data.user
  },

  async logout(): Promise<void> {
    await apiClient.post<ApiResponse>('/auth/logout.php')
  }
}
