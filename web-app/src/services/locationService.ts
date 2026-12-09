import { apiClient } from './apiClient'
import type { ApiResponse, LocationRecord } from '../types/api'

export const locationService = {
  async getStates(): Promise<string[]> {
    const res = await apiClient.get<ApiResponse<{ values: string[] }>>('/locations/index.php', {
      params: { action: 'states' }
    })
    return res.data.data?.values ?? ['Tamil Nadu']
  },

  async getDistricts(state = 'Tamil Nadu'): Promise<string[]> {
    const res = await apiClient.get<ApiResponse<{ values: string[] }>>('/locations/index.php', {
      params: { action: 'districts', state }
    })
    return res.data.data?.values ?? []
  },

  async getCities(state = 'Tamil Nadu', district = ''): Promise<string[]> {
    const res = await apiClient.get<ApiResponse<{ values: string[] }>>('/locations/index.php', {
      params: { action: 'cities', state, district: district || undefined }
    })
    return res.data.data?.values ?? []
  },

  async getLocalities(state = 'Tamil Nadu', city = '', district = ''): Promise<string[]> {
    const res = await apiClient.get<ApiResponse<{ values: string[] }>>('/locations/index.php', {
      params: {
        action: 'localities',
        state,
        city: city || undefined,
        district: district || undefined
      }
    })
    return res.data.data?.values ?? []
  },

  async searchLocations(query: string, state = 'Tamil Nadu'): Promise<LocationRecord[]> {
    const res = await apiClient.get<ApiResponse<{ items: LocationRecord[] }>>('/locations/index.php', {
      params: { q: query, state }
    })
    return res.data.data?.items ?? []
  }
}
