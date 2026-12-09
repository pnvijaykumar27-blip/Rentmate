import { apiClient } from './apiClient'
import type {
  ApiResponse,
  PredictionHistoryItem,
  Property,
  RentPredictionInput,
  RentPredictionResult
} from '../types/api'

export const aiService = {
  async predictRent(input: RentPredictionInput): Promise<RentPredictionResult> {
    const res = await apiClient.post<ApiResponse<RentPredictionResult>>('/ai/predict-rent.php', input)
    if (res.data.status !== 'success' || !res.data.data) {
      throw new Error(res.data.message || 'Rental prediction failed.')
    }
    return res.data.data
  },

  async getPredictionHistory(): Promise<PredictionHistoryItem[]> {
    const res = await apiClient.get<ApiResponse<{ history: PredictionHistoryItem[] }>>(
      '/ai/predictions-history.php'
    )
    if (res.data.status !== 'success' || !res.data.data) {
      throw new Error(res.data.message || 'Failed to load prediction history.')
    }
    return res.data.data.history ?? []
  },

  async getRecommendations(params: {
    city?: string
    location?: string
    property_type?: string
    max_rent?: number
    bedrooms?: number
    limit?: number
  }): Promise<Property[]> {
    const res = await apiClient.get<ApiResponse<{ properties: Property[] }>>(
      '/ai/recommend-properties.php',
      { params }
    )
    if (res.data.status !== 'success' || !res.data.data) {
      return []
    }
    return res.data.data.properties ?? []
  }
}
