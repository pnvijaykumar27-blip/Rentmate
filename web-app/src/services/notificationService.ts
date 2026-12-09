import { apiClient } from './apiClient'
import type { ApiResponse, NotificationItem } from '../types/api'

export const notificationService = {
  async getNotifications(): Promise<NotificationItem[]> {
    const res = await apiClient.get<ApiResponse<{ notifications: NotificationItem[] }>>('/notifications/index.php')
    if (res.data.status !== 'success' || !res.data.data) {
      throw new Error(res.data.message || 'Failed to load notifications.')
    }
    return res.data.data.notifications ?? []
  },

  async markRead(id?: number): Promise<void> {
    const res = await apiClient.post<ApiResponse>('/notifications/mark_read.php', id ? { id } : {})
    if (res.data.status !== 'success') {
      throw new Error(res.data.message || 'Failed to update notification status.')
    }
  }
}
