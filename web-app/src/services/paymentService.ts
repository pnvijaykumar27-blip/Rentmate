import { apiClient } from './apiClient'
import type {
  ApiResponse,
  InitiatePaymentData,
  PaymentItem,
  PaymentSummary,
  ReceiptData,
  VerifyPaymentData
} from '../types/api'

export const paymentService = {
  async getPayments(status?: string): Promise<PaymentItem[]> {
    const res = await apiClient.get<ApiResponse<{ payments: PaymentItem[] }>>('/payments/index.php', {
      params: status && status !== 'All' ? { status } : undefined
    })
    if (res.data.status !== 'success' || !res.data.data) {
      throw new Error(res.data.message || 'Failed to load payments.')
    }
    return res.data.data.payments ?? []
  },

  async getSummary(): Promise<PaymentSummary> {
    const res = await apiClient.get<ApiResponse<PaymentSummary>>('/payments/summary.php')
    if (res.data.status !== 'success' || !res.data.data) {
      throw new Error(res.data.message || 'Failed to load payment summary.')
    }
    return res.data.data
  },

  async initiatePayment(paymentId?: number, method = 'UPI (Google Pay)'): Promise<InitiatePaymentData> {
    const res = await apiClient.post<ApiResponse<InitiatePaymentData>>('/payments/initiate.php', {
      payment_id: paymentId,
      method
    })
    if (res.data.status !== 'success' || !res.data.data) {
      throw new Error(res.data.message || 'Failed to initiate payment.')
    }
    return res.data.data
  },

  async verifyPayment(paymentId: number, orderId: string, method: string): Promise<VerifyPaymentData> {
    const res = await apiClient.post<ApiResponse<VerifyPaymentData>>('/payments/verify.php', {
      payment_id: paymentId,
      order_id: orderId,
      method
    })
    if (res.data.status !== 'success' || !res.data.data) {
      throw new Error(res.data.message || 'Payment verification failed.')
    }
    return res.data.data
  },

  async getReceipt(paymentId: string): Promise<ReceiptData> {
    const res = await apiClient.get<ApiResponse<{ receipt: ReceiptData }>>('/payments/receipt.php', {
      params: { payment_id: paymentId }
    })
    if (res.data.status !== 'success' || !res.data.data?.receipt) {
      throw new Error(res.data.message || 'Receipt not found.')
    }
    return res.data.data.receipt
  }
}
