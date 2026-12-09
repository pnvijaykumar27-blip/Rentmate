import { apiClient } from './apiClient'
import type { ApiResponse, LandlordStats, Property, PropertyDetail } from '../types/api'

export interface PropertiesQueryParams {
  city?: string
  location?: string
  search?: string
  status?: string
  property_type?: string
  bhk?: number
  min_rent?: number
  max_rent?: number
  sort?: string
  my_properties?: 1 | 0
  page?: number
  limit?: number
}

export interface PropertiesResponseData {
  properties: Property[]
  pagination: {
    total: number
    page: number
    limit: number
    totalPages: number
    hasMore: boolean
  }
}

export interface PropertyMutationInput {
  id?: number | string
  title: string
  address: string
  city: string
  unit_number?: string
  rent_amount: number
  deposit_amount: number
  description?: string
  status: string
  property_type?: string
  bhk?: number
  bathrooms?: number
  area_sqft?: number
  furnishing?: string
  parking?: string
  amenities?: string
  landlord_name?: string
  landlord_phone?: string
  photoFile?: File | null
}

export const propertyService = {
  async getPublicProperties(limit = 6, page = 1): Promise<PropertiesResponseData> {
    return this.getProperties({ limit, page })
  },

  async getProperties(params: PropertiesQueryParams = {}): Promise<PropertiesResponseData> {
    const cleanParams: Record<string, string | number> = {}
    Object.entries(params).forEach(([k, v]) => {
      if (v !== undefined && v !== null && v !== '' && v !== 'All') {
        cleanParams[k] = v
      }
    })
    const res = await apiClient.get<ApiResponse<PropertiesResponseData>>('/properties/index.php', {
      params: cleanParams
    })
    if (res.data.status !== 'success' || !res.data.data) {
      throw new Error(res.data.message || 'Failed to load properties.')
    }
    return res.data.data
  },

  async getPropertyDetail(id: string | number): Promise<PropertyDetail> {
    const res = await apiClient.get<ApiResponse<PropertyDetail>>('/properties/detail.php', {
      params: { id }
    })
    if (res.data.status !== 'success' || !res.data.data) {
      throw new Error(res.data.message || 'Property not found.')
    }
    return res.data.data
  },

  async getLandlordStats(): Promise<LandlordStats> {
    const res = await apiClient.get<ApiResponse<LandlordStats>>('/properties/stats.php')
    if (res.data.status !== 'success' || !res.data.data) {
      throw new Error(res.data.message || 'Failed to load landlord statistics.')
    }
    return res.data.data
  },

  async createProperty(input: PropertyMutationInput): Promise<Property> {
    const formData = new FormData()
    formData.append('title', input.title)
    formData.append('address', input.address)
    formData.append('city', input.city)
    if (input.unit_number) formData.append('unit_number', input.unit_number)
    formData.append('rent_amount', String(input.rent_amount))
    formData.append('deposit_amount', String(input.deposit_amount))
    if (input.description) formData.append('description', input.description)
    formData.append('status', input.status)
    if (input.landlord_name) formData.append('landlord_name', input.landlord_name)
    if (input.landlord_phone) formData.append('landlord_phone', input.landlord_phone)
    if (input.photoFile) {
      formData.append('photo', input.photoFile)
    }

    const res = await apiClient.post<ApiResponse<Property>>('/properties/create.php', formData)
    if (res.data.status !== 'success' || !res.data.data) {
      throw new Error(res.data.message || 'Failed to create property.')
    }

    const created = res.data.data
    // Persist extended specs (bhk, bathrooms, area_sqft, furnishing, parking) via update.php if provided
    if (created.id && (input.bhk || input.bathrooms || input.area_sqft || input.furnishing || input.parking)) {
      try {
        await apiClient.post('/properties/update.php', {
          id: Number(created.id),
          bhk: input.bhk,
          bathrooms: input.bathrooms,
          area_sqft: input.area_sqft,
          furnishing: input.furnishing,
          parking: input.parking
        })
      } catch {
        // Non-fatal if optional specs update fails
      }
    }

    return created
  },

  async updateProperty(id: string | number, input: PropertyMutationInput): Promise<void> {
    const formData = new FormData()
    formData.append('id', String(id))
    formData.append('title', input.title)
    formData.append('address', input.address)
    formData.append('city', input.city)
    formData.append('rent_amount', String(input.rent_amount))
    formData.append('deposit_amount', String(input.deposit_amount))
    formData.append('status', input.status)
    if (input.description !== undefined) formData.append('description', input.description)
    if (input.bhk) formData.append('bhk', String(input.bhk))
    if (input.bathrooms) formData.append('bathrooms', String(input.bathrooms))
    if (input.area_sqft) formData.append('area_sqft', String(input.area_sqft))
    if (input.furnishing) formData.append('furnishing', input.furnishing)
    if (input.parking) formData.append('parking', input.parking)
    if (input.landlord_name) formData.append('landlord_name', input.landlord_name)
    if (input.landlord_phone) formData.append('landlord_phone', input.landlord_phone)
    if (input.photoFile) {
      formData.append('photo', input.photoFile)
    }

    const res = await apiClient.post<ApiResponse>('/properties/update.php', formData)
    if (res.data.status !== 'success') {
      throw new Error(res.data.message || 'Failed to update property.')
    }
  },

  async deleteProperty(id: string | number): Promise<void> {
    const res = await apiClient.post<ApiResponse>(`/properties/delete.php?id=${id}`, { id: Number(id) })
    if (res.data.status !== 'success') {
      throw new Error(res.data.message || 'Failed to delete property.')
    }
  },

  async toggleFavorite(propertyId: string | number): Promise<boolean> {
    const res = await apiClient.post<ApiResponse<{ isFavorite: boolean }>>('/properties/toggle_favorite.php', {
      property_id: Number(propertyId)
    })
    if (res.data.status !== 'success' || !res.data.data) {
      throw new Error(res.data.message || 'Failed to update favorite.')
    }
    return res.data.data.isFavorite
  },

  async getRecommendations(propertyId?: string, city?: string): Promise<Property[]> {
    const res = await apiClient.get<ApiResponse<{ properties?: Property[]; recommendations?: Property[] }>>(
      '/ai/recommend-properties.php',
      {
        params: {
          property_id: propertyId,
          city,
          limit: 4
        }
      }
    )
    if (res.data.status !== 'success' || !res.data.data) {
      return []
    }
    return res.data.data.recommendations ?? res.data.data.properties ?? []
  }
}
