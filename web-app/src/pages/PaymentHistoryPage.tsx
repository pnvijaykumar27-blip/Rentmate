import { useState } from 'react'
import { useQuery } from '@tanstack/react-query'
import { Link } from 'react-router-dom'
import { CreditCard, FileText, Search } from 'lucide-react'
import { useAuth } from '../context/AuthContext'
import { paymentService } from '../services/paymentService'
import { extractApiErrorMessage } from '../services/apiClient'
import { PageContainer } from '../components/common/PageContainer'
import { ErrorBanner } from '../components/common/ErrorBanner'
import { EmptyState } from '../components/common/EmptyState'
import { SkeletonStatBox } from '../components/common/SkeletonCard'

export function PaymentHistoryPage() {
  const { user } = useAuth()
  const isLandlord = user?.role === 'LANDLORD'
  const [statusFilter, setStatusFilter] = useState('All')
  const [searchQuery, setSearchQuery] = useState('')

  const paymentsQuery = useQuery({
    queryKey: ['payments', 'list', statusFilter],
    queryFn: () => paymentService.getPayments(statusFilter)
  })

  const summaryQuery = useQuery({
    queryKey: ['landlord', 'payment-summary'],
    queryFn: () => paymentService.getSummary(),
    enabled: isLandlord
  })

  const payments = (paymentsQuery.data ?? []).filter((p) => {
    if (!searchQuery.trim()) return true
    const q = searchQuery.toLowerCase()
    return (
      p.propertyDetails.toLowerCase().includes(q) ||
      p.tenantName.toLowerCase().includes(q) ||
      p.transactionReference.toLowerCase().includes(q)
    )
  })

  return (
    <PageContainer
      title="Payment History & Receipts"
      subtitle="View rent payments, transaction references, and verified digital receipts."
      actions={
        !isLandlord ? (
          <Link
            to="/pay-rent"
            className="inline-flex items-center gap-2 px-4 py-2.5 rounded-xl bg-[#079B68] hover:bg-[#057A52] text-white text-sm font-semibold"
          >
            <CreditCard className="w-4 h-4" />
            Pay Rent
          </Link>
        ) : undefined
      }
    >
      {isLandlord && summaryQuery.data && (
        <div className="grid grid-cols-1 sm:grid-cols-3 gap-4 mb-6">
          <div className="rounded-2xl bg-white dark:bg-[#1B211E] border border-[#E5E9E8] dark:border-[#354139] p-4 shadow-card">
            <p className="text-xs text-[#5B6E6D] dark:text-[#B0BBB5]">Total Collected</p>
            <p className="mt-1 text-xl font-extrabold text-[#079B68] dark:text-[#4ADE9A]">
              {summaryQuery.data.totalCollected}
            </p>
          </div>
          <div className="rounded-2xl bg-white dark:bg-[#1B211E] border border-[#E5E9E8] dark:border-[#354139] p-4 shadow-card">
            <p className="text-xs text-[#5B6E6D] dark:text-[#B0BBB5]">Pending</p>
            <p className="mt-1 text-xl font-extrabold text-amber-600 dark:text-amber-400">
              {summaryQuery.data.totalPending}
            </p>
          </div>
          <div className="rounded-2xl bg-white dark:bg-[#1B211E] border border-[#E5E9E8] dark:border-[#354139] p-4 shadow-card">
            <p className="text-xs text-[#5B6E6D] dark:text-[#B0BBB5]">Overdue</p>
            <p className="mt-1 text-xl font-extrabold text-red-600 dark:text-[#F87171]">
              {summaryQuery.data.totalOverdue}
            </p>
          </div>
        </div>
      )}

      {/* Filters */}
      <div className="rounded-2xl bg-white dark:bg-[#1B211E] border border-[#E5E9E8] dark:border-[#354139] p-4 shadow-card mb-6 flex flex-col sm:flex-row gap-3">
        <div className="relative flex-1">
          <Search className="w-4 h-4 text-[#5B6E6D] absolute left-3.5 top-1/2 -translate-y-1/2" />
          <input
            type="text"
            value={searchQuery}
            onChange={(e) => setSearchQuery(e.target.value)}
            placeholder="Filter by property, tenant, or transaction ID..."
            className="w-full pl-10 pr-4 py-2.5 rounded-xl border border-[#E5E9E8] dark:border-[#354139] bg-[#F5F8F6] dark:bg-[#242C27] text-sm"
          />
        </div>
        <div className="flex items-center gap-2 overflow-x-auto">
          {['All', 'Paid', 'Pending', 'Overdue'].map((st) => (
            <button
              key={st}
              type="button"
              onClick={() => setStatusFilter(st)}
              className={`px-3.5 py-2 rounded-xl text-xs font-semibold ${
                statusFilter === st
                  ? 'bg-[#079B68] text-white'
                  : 'bg-[#F5F8F6] dark:bg-[#242C27] text-[#5B6E6D] dark:text-[#B0BBB5]'
              }`}
            >
              {st}
            </button>
          ))}
        </div>
      </div>

      {paymentsQuery.isError && (
        <div className="mb-6">
          <ErrorBanner
            message={extractApiErrorMessage(paymentsQuery.error)}
            onRetry={() => void paymentsQuery.refetch()}
          />
        </div>
      )}

      {paymentsQuery.isLoading ? (
        <div className="space-y-3">
          <SkeletonStatBox />
          <SkeletonStatBox />
        </div>
      ) : payments.length === 0 ? (
        <EmptyState
          icon={CreditCard}
          title="No payment records found"
          description="No rent payments match your current filter."
        />
      ) : (
        <div className="rounded-2xl bg-white dark:bg-[#1B211E] border border-[#E5E9E8] dark:border-[#354139] shadow-card overflow-hidden">
          <div className="overflow-x-auto">
            <table className="w-full text-left border-collapse">
              <thead>
                <tr className="border-b border-[#E5E9E8] dark:border-[#354139] bg-[#F5F8F6] dark:bg-[#242C27] text-xs font-semibold text-[#5B6E6D] dark:text-[#B0BBB5]">
                  <th className="py-3.5 px-4">Property</th>
                  {isLandlord && <th className="py-3.5 px-4">Tenant</th>}
                  <th className="py-3.5 px-4">Amount</th>
                  <th className="py-3.5 px-4">Date / Status Info</th>
                  <th className="py-3.5 px-4">Status</th>
                  <th className="py-3.5 px-4 text-right">Action</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-[#E5E9E8] dark:divide-[#354139] text-sm">
                {payments.map((p) => (
                  <tr key={p.id} className="hover:bg-[#F5F8F6]/60 dark:hover:bg-[#242C27]/40">
                    <td className="py-3.5 px-4 font-semibold text-[#172B2A] dark:text-[#F1F5F2]">
                      <div>{p.propertyDetails}</div>
                      {p.transactionReference && (
                        <div className="text-[11px] font-mono text-[#5B6E6D] dark:text-[#B0BBB5]">
                          {p.transactionReference}
                        </div>
                      )}
                    </td>
                    {isLandlord && <td className="py-3.5 px-4 text-xs">{p.tenantName}</td>}
                    <td className="py-3.5 px-4 font-bold text-[#079B68] dark:text-[#4ADE9A]">{p.amount}</td>
                    <td className="py-3.5 px-4 text-xs text-[#5B6E6D] dark:text-[#B0BBB5]">{p.dateOrDue}</td>
                    <td className="py-3.5 px-4">
                      <span
                        className={`px-2.5 py-1 rounded-full text-xs font-semibold ${
                          p.status === 'Paid'
                            ? 'bg-emerald-100 text-emerald-800 dark:bg-emerald-950 dark:text-emerald-300'
                            : p.status === 'Overdue'
                            ? 'bg-red-100 text-red-800 dark:bg-red-950 dark:text-red-300'
                            : 'bg-amber-100 text-amber-800 dark:bg-amber-950 dark:text-amber-300'
                        }`}
                      >
                        {p.status}
                      </span>
                    </td>
                    <td className="py-3.5 px-4 text-right">
                      {p.status === 'Paid' ? (
                        <Link
                          to={`/payments/${p.id}/receipt`}
                          className="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-lg bg-[#E8F8F1] dark:bg-[#1E3A2F] text-[#057A52] dark:text-[#4ADE9A] text-xs font-semibold"
                        >
                          <FileText className="w-3.5 h-3.5" />
                          Receipt
                        </Link>
                      ) : !isLandlord ? (
                        <Link
                          to="/pay-rent"
                          className="inline-flex items-center gap-1 px-3 py-1.5 rounded-lg bg-[#079B68] text-white text-xs font-semibold"
                        >
                          Pay Now
                        </Link>
                      ) : (
                        <span className="text-xs text-[#5B6E6D]">—</span>
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}
    </PageContainer>
  )
}
