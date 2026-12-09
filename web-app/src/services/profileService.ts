import { apiClient } from './apiClient'
import type { ApiResponse, User } from '../types/api'

export interface UpdateProfileInput {
  name: string
  phone: string
  city?: string
  area?: string
  address?: string
}

export const profileService = {
  async updateProfile(input: UpdateProfileInput): Promise<User> {
    const res = await apiClient.post<ApiResponse<{ user?: User } | User>>('/profile/update.php', input)
    if (res.data.status !== 'success') {
      throw new Error(res.data.message || 'Failed to update profile.')
    }
    const payload = res.data.data
    if (payload && 'user' in payload && payload.user) return payload.user
    return payload as User
  },

  async uploadPhoto(file: File): Promise<string> {
    const formData = new FormData()
    formData.append('photo', file)
    const res = await apiClient.post<ApiResponse<{ profileImage?: string }>>('/profile/upload-photo.php', formData)
    if (res.data.status !== 'success') {
      throw new Error(res.data.message || 'Failed to upload profile photo.')
    }
    return res.data.data?.profileImage ?? ''
  },

  async removePhoto(): Promise<void> {
    const res = await apiClient.post<ApiResponse>('/profile/upload-photo.php', { action: 'remove' })
    if (res.data.status !== 'success') {
      throw new Error(res.data.message || 'Failed to remove profile photo.')
    }
  },

  async changePassword(currentPassword: string, newPassword: string, confirmPassword: string): Promise<void> {
    const res = await apiClient.post<ApiResponse>('/auth/change-password.php', {
      current_password: currentPassword,
      new_password: newPassword,
      confirm_password: confirmPassword
    })
    if (res.data.status !== 'success') {
      throw new Error(res.data.message || 'Failed to change password.')
    }
  }
}
