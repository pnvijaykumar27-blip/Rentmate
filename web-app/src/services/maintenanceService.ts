import { apiClient } from './apiClient'
import type { ApiResponse, MaintenanceDetailData, MaintenanceItem } from '../types/api'

export interface CreateMaintenanceInput {
  title: string
  category: string
  description: string
  priority: 'Low' | 'Medium' | 'High'
  photoFile?: File | null
}

export const maintenanceService = {
  async getRequests(status?: string): Promise<MaintenanceItem[]> {
    const res = await apiClient.get<ApiResponse<{ requests: MaintenanceItem[] }>>('/maintenance/index.php', {
      params: status && status !== 'All' ? { status } : undefined
    })
    if (res.data.status !== 'success' || !res.data.data) {
      throw new Error(res.data.message || 'Failed to load maintenance requests.')
    }
    return res.data.data.requests ?? []
  },

  async getDetail(codeOrId: string): Promise<MaintenanceDetailData> {
    const res = await apiClient.get<ApiResponse<MaintenanceDetailData>>('/maintenance/detail.php', {
      params: { code: codeOrId }
    })
    if (res.data.status !== 'success' || !res.data.data) {
      throw new Error(res.data.message || 'Maintenance request not found.')
    }
    return res.data.data
  },

  async createRequest(input: CreateMaintenanceInput): Promise<MaintenanceItem> {
    const formData = new FormData()
    formData.append('title', input.title)
    formData.append('category', input.category)
    formData.append('description', input.description)
    formData.append('priority', input.priority)
    if (input.photoFile) {
      formData.append('photo', input.photoFile)
    }

    const res = await apiClient.post<ApiResponse<MaintenanceItem>>('/maintenance/create.php', formData)
    if (res.data.status !== 'success' || !res.data.data) {
      throw new Error(res.data.message || 'Failed to submit maintenance request.')
    }
    return res.data.data
  },

  async updateStatus(codeOrId: string, status: string, note: string): Promise<void> {
    const res = await apiClient.post<ApiResponse>('/maintenance/update_status.php', {
      code: codeOrId,
      status,
      note
    })
    if (res.data.status !== 'success') {
      throw new Error(res.data.message || 'Failed to update maintenance status.')
    }
  }
}
