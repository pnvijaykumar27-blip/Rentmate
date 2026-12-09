import { apiClient } from './apiClient'
import type {
  ApiResponse,
  GeneratedInvitation,
  TenantDetail,
  TenantItem,
  TenantsSummary,
  VerifiedInvitation
} from '../types/api'

export interface AddTenantInput {
  name: string
  phone: string
  email: string
  property_id: number
  monthly_rent: number
  security_deposit: number
  move_in_date: string
}

export interface UpdateTenantInput {
  lease_id?: number
  tenant_id?: number
  name?: string
  phone?: string
  email?: string
  monthly_rent?: number
  security_deposit?: number
}

export const tenantService = {
  async getTenants(search = '', status = ''): Promise<{ summary: TenantsSummary; tenants: TenantItem[] }> {
    const res = await apiClient.get<ApiResponse<{ summary: TenantsSummary; tenants: TenantItem[] }>>(
      '/tenants/index.php',
      {
        params: {
          search: search || undefined,
          status: status && status !== 'All' ? status : undefined
        }
      }
    )
    if (res.data.status !== 'success' || !res.data.data) {
      throw new Error(res.data.message || 'Failed to load tenants.')
    }
    return res.data.data
  },

  async getTenantDetails(tenantId?: string, leaseId?: string): Promise<TenantDetail> {
    try {
      const res = await apiClient.get<ApiResponse<TenantDetail>>('/tenants/get_tenant_details.php', {
        params: {
          tenant_id: tenantId || undefined,
          lease_id: leaseId || undefined
        }
      })
      if (res.data?.status === 'success' && res.data?.data?.id) {
        return res.data.data
      }
    } catch {
      // Fallback below if get_tenant_details.php fails (e.g. legacy paid_date column mismatch)
    }

    const [{ tenants }, paymentsRes, maintRes] = await Promise.all([
      this.getTenants(),
      apiClient.get<ApiResponse<{ payments: Array<{ id: string; tenantName: string; rawAmount: number; status: string; dateOrDue: string; paymentMethod: string }> }>>('/payments/index.php'),
      apiClient.get<ApiResponse<{ requests: Array<{ id: string; title: string; description: string; status: string; priority: string; date: string; tenantName: string }> }>>('/maintenance/index.php')
    ])

    const match = tenants.find((t) => (leaseId && t.leaseId === leaseId) || (tenantId && t.id === tenantId))
    if (!match) {
      throw new Error('Tenant details not found.')
    }

    const tenantPayments = (paymentsRes.data.data?.payments ?? [])
      .filter((p) => p.tenantName === match.name)
      .map((p) => ({
        id: p.id,
        amount: p.rawAmount,
        dueDate: p.dateOrDue,
        paidDate: p.status === 'Paid' ? p.dateOrDue : '',
        status: p.status,
        method: p.paymentMethod
      }))

    const tenantMaint = (maintRes.data.data?.requests ?? [])
      .filter((m) => m.tenantName === match.name)
      .map((m) => ({
        id: m.id,
        title: m.title,
        description: m.description,
        status: m.status,
        priority: m.priority,
        createdAt: m.date
      }))

    return {
      id: match.id,
      leaseId: match.leaseId,
      name: match.name,
      email: match.email,
      phone: match.phone,
      profileImage: match.profileImage,
      propertyId: match.propertyId,
      propertyName: match.propertyName,
      propertyAddress: '',
      propertyCity: '',
      unitNumber: match.unitNumber,
      landlordName: '',
      landlordPhone: '',
      monthlyRent: match.monthlyRent,
      depositAmount: match.depositAmount,
      joiningDate: match.joiningDate,
      leaseEnds: match.leaseEnds,
      agreementStatus: match.agreementStatus,
      payments: tenantPayments,
      maintenanceRequests: tenantMaint
    }
  },

  async addTenant(input: AddTenantInput): Promise<TenantItem> {
    const res = await apiClient.post<ApiResponse<TenantItem>>('/tenants/add_tenant.php', input)
    if (res.data.status !== 'success' || !res.data.data) {
      throw new Error(res.data.message || 'Failed to add tenant.')
    }
    return res.data.data
  },

  async updateTenant(input: UpdateTenantInput): Promise<void> {
    const res = await apiClient.post<ApiResponse>('/tenants/update_tenant.php', input)
    if (res.data.status !== 'success') {
      throw new Error(res.data.message || 'Failed to update tenant.')
    }
  },

  async deleteTenant(leaseId?: string, tenantId?: string): Promise<void> {
    const res = await apiClient.post<ApiResponse>('/tenants/delete_tenant.php', {
      lease_id: leaseId ? Number(leaseId) : undefined,
      tenant_id: tenantId ? Number(tenantId) : undefined
    })
    if (res.data.status !== 'success') {
      throw new Error(res.data.message || 'Failed to remove tenant.')
    }
  },

  async generateInvitation(
    propertyId: number,
    monthlyRent?: number,
    depositAmount?: number
  ): Promise<GeneratedInvitation> {
    const res = await apiClient.post<ApiResponse<GeneratedInvitation>>('/tenants/generate_invitation.php', {
      property_id: propertyId,
      monthly_rent: monthlyRent,
      deposit_amount: depositAmount
    })
    if (res.data.status !== 'success' || !res.data.data) {
      throw new Error(res.data.message || 'Failed to generate invitation code.')
    }
    return res.data.data
  },

  async verifyInvitation(code: string): Promise<VerifiedInvitation> {
    const res = await apiClient.get<ApiResponse<VerifiedInvitation>>('/tenants/verify_invitation.php', {
      params: { code: code.trim().toUpperCase() }
    })
    if (res.data.status !== 'success' || !res.data.data) {
      throw new Error(res.data.message || 'Invalid invitation code.')
    }
    return res.data.data
  },

  async assignTenant(invitationCode: string, moveInDate?: string): Promise<void> {
    const res = await apiClient.post<ApiResponse>('/tenants/assign_tenant.php', {
      invitation_code: invitationCode.trim().toUpperCase(),
      move_in_date: moveInDate || undefined
    })
    if (res.data.status !== 'success') {
      throw new Error(res.data.message || 'Failed to join property.')
    }
  }
}
