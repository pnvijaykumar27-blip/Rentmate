import { apiClient } from './apiClient'
import type {
  ApiResponse,
  LeaseItem,
  MaintenanceItem,
  PaymentItem,
  PaymentSummary,
  TenantItem
} from '../types/api'

export const dashboardService = {
  async getPaymentSummary(): Promise<PaymentSummary> {
    const res = await apiClient.get<ApiResponse<PaymentSummary>>('/payments/summary.php')
    if (res.data.status !== 'success' || !res.data.data) {
      throw new Error(res.data.message || 'Failed to load payment summary.')
    }
    return res.data.data
  },

  async getPayments(status?: string): Promise<PaymentItem[]> {
    const res = await apiClient.get<ApiResponse<{ payments: PaymentItem[] }>>('/payments/index.php', {
      params: status ? { status } : undefined
    })
    if (res.data.status !== 'success' || !res.data.data) {
      throw new Error(res.data.message || 'Failed to load payments.')
    }
    return res.data.data.payments ?? []
  },

  async getMaintenanceRequests(status?: string): Promise<MaintenanceItem[]> {
    const res = await apiClient.get<ApiResponse<{ requests: MaintenanceItem[] }>>('/maintenance/index.php', {
      params: status ? { status } : undefined
    })
    if (res.data.status !== 'success' || !res.data.data) {
      throw new Error(res.data.message || 'Failed to load maintenance requests.')
    }
    return res.data.data.requests ?? []
  },

  async getTenants(): Promise<{ tenants: TenantItem[]; total: number }> {
    const res = await apiClient.get<ApiResponse<{ tenants: TenantItem[]; total?: number }>>('/tenants/index.php')
    if (res.data.status !== 'success' || !res.data.data) {
      throw new Error(res.data.message || 'Failed to load tenants.')
    }
    const list = res.data.data.tenants ?? []
    return {
      tenants: list,
      total: res.data.data.total ?? list.length
    }
  },

  async getLeases(): Promise<LeaseItem[]> {
    const res = await apiClient.get<ApiResponse<{ leases: LeaseItem[] }>>('/leases/index.php')
    if (res.data.status !== 'success' || !res.data.data) {
      throw new Error(res.data.message || 'Failed to load leases.')
    }
    return res.data.data.leases ?? []
  }
}
