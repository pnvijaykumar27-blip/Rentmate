import { useState } from 'react'
import { useQuery } from '@tanstack/react-query'
import { Link } from 'react-router-dom'
import {
  Building2,
  Calendar,
  CreditCard,
  FileText,
  Home,
  KeyRound,
  MessageSquare,
  Search,
  Sparkles,
  Wrench
} from 'lucide-react'
import { useAuth } from '../context/AuthContext'
import { dashboardService } from '../services/dashboardService'
import { extractApiErrorMessage } from '../services/apiClient'
import { PageContainer } from '../components/common/PageContainer'
import { ErrorBanner } from '../components/common/ErrorBanner'
import { EmptyState } from '../components/common/EmptyState'
import { SkeletonStatBox } from '../components/common/SkeletonCard'
import { JoinPropertyModal } from '../components/tenants/JoinPropertyModal'

export function TenantDashboardPage() {
  const { user } = useAuth()
  const [joinModalOpen, setJoinModalOpen] = useState(false)

  const leasesQuery = useQuery({
    queryKey: ['tenant', 'leases'],
    queryFn: () => dashboardService.getLeases()
  })

  const paymentsQuery = useQuery({
    queryKey: ['tenant', 'payments'],
    queryFn: () => dashboardService.getPayments()
  })

  const maintenanceQuery = useQuery({
    queryKey: ['tenant', 'maintenance'],
    queryFn: () => dashboardService.getMaintenanceRequests()
  })

  const activeLease = (leasesQuery.data ?? []).find((l) => l.agreement_status === 'Active') ?? leasesQuery.data?.[0]
  const payments = paymentsQuery.data ?? []
  const pendingPayment = payments.find(
    (p) => p.status.toLowerCase() === 'pending' || p.status.toLowerCase() === 'overdue'
  )
  const maintenanceList = maintenanceQuery.data ?? []
  const activeMaintenance = maintenanceList.filter((m) => m.status !== 'Completed')

  const firstError = leasesQuery.error || paymentsQuery.error || maintenanceQuery.error

  return (
    <PageContainer
      title={`Welcome, ${user?.name || 'Tenant'}`}
      subtitle="Your rental home, upcoming rent, and quick actions · Synced with Android & MySQL"
      actions={
        <div className="flex items-center gap-2.5">
          <button
            type="button"
            onClick={() => setJoinModalOpen(true)}
            className="inline-flex items-center gap-2 px-4 py-2.5 rounded-xl bg-[#079B68] hover:bg-[#057A52] text-white text-sm font-semibold transition-colors"
          >
            <KeyRound className="w-4 h-4" />
            Join via Invite Code
          </button>
          <Link
            to="/search"
            className="inline-flex items-center gap-2 px-4 py-2.5 rounded-xl border border-[#E5E9E8] dark:border-[#354139] bg-white dark:bg-[#1B211E] text-sm font-semibold hover:bg-[#F5F8F6] dark:hover:bg-[#242C27] transition-colors"
          >
            <Search className="w-4 h-4 text-[#079B68] dark:text-[#4ADE9A]" />
            Search Rentals
          </Link>
        </div>
      }
    >
      {firstError && (
        <div className="mb-6">
          <ErrorBanner
            message={extractApiErrorMessage(firstError)}
            onRetry={() => {
              void leasesQuery.refetch()
              void paymentsQuery.refetch()
              void maintenanceQuery.refetch()
            }}
          />
        </div>
      )}

      {/* Top Summary Cards */}
      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        {/* Current Rental & Active Lease */}
        {leasesQuery.isLoading ? (
          <SkeletonStatBox />
        ) : activeLease ? (
          <div className="lg:col-span-2 rounded-2xl bg-gradient-to-br from-[#079B68] to-[#057A52] text-white p-6 shadow-soft">
            <div className="flex items-start justify-between gap-4 flex-wrap">
              <div>
                <span className="inline-flex items-center gap-1.5 px-2.5 py-1 rounded-full text-xs font-semibold bg-white/15">
                  <Home className="w-3.5 h-3.5" />
                  Active Lease · {activeLease.agreement_status}
                </span>
                <h2 className="mt-3 text-xl sm:text-2xl font-extrabold">
                  {activeLease.property_title}
                </h2>
                <p className="text-sm text-white/85 mt-0.5">
                  {activeLease.property_address}
                  {activeLease.unit_number ? ` · Unit ${activeLease.unit_number}` : ''}
                </p>
              </div>

              <div className="text-left sm:text-right">
                <p className="text-xs text-white/80">Monthly Rent</p>
                <p className="text-2xl font-extrabold">
                  ₹{Number(activeLease.rent_amount).toLocaleString('en-IN')}
                </p>
                <p className="text-xs text-white/80 mt-1 flex items-center sm:justify-end gap-1">
                  <Calendar className="w-3.5 h-3.5" />
                  Ends {activeLease.end_date}
                </p>
              </div>
            </div>

            <div className="mt-5 pt-4 border-t border-white/20 flex flex-wrap items-center justify-between gap-3 text-xs">
              <span>
                Landlord: <strong>{activeLease.landlord_name}</strong> ({activeLease.landlord_phone})
              </span>
              <Link
                to={`/properties/${activeLease.property_id}`}
                className="font-semibold underline hover:text-white/90"
              >
                View Property Details →
              </Link>
            </div>
          </div>
        ) : (
          <div className="lg:col-span-2">
            <EmptyState
              icon={Building2}
              title="No active lease assigned yet"
              description="Browse available properties in Tamil Nadu or join a property using your landlord's invitation code."
              action={
                <Link
                  to="/properties"
                  className="inline-flex items-center gap-2 px-4 py-2 rounded-xl bg-[#079B68] text-white text-sm font-semibold"
                >
                  Browse Properties
                </Link>
              }
            />
          </div>
        )}

        {/* Next Rent Due Status */}
        {paymentsQuery.isLoading ? (
          <SkeletonStatBox />
        ) : (
          <div className="rounded-2xl bg-white dark:bg-[#1B211E] border border-[#E5E9E8] dark:border-[#354139] p-6 shadow-card flex flex-col justify-between">
            <div>
              <span className="text-xs font-semibold uppercase tracking-wider text-[#5B6E6D] dark:text-[#B0BBB5]">
                Rent Payment Status
              </span>
              {pendingPayment ? (
                <>
                  <p className="mt-2 text-2xl font-extrabold text-[#172B2A] dark:text-[#F1F5F2]">
                    {pendingPayment.amount}
                  </p>
                  <p className="mt-1 text-xs font-medium text-amber-600 dark:text-amber-400">
                    {pendingPayment.status} · {pendingPayment.dateOrDue}
                  </p>
                </>
              ) : (
                <>
                  <p className="mt-2 text-xl font-extrabold text-[#079B68] dark:text-[#4ADE9A]">
                    All Caught Up
                  </p>
                  <p className="mt-1 text-xs text-[#5B6E6D] dark:text-[#B0BBB5]">
                    {payments.length > 0
                      ? 'No pending rent dues at this time.'
                      : 'No rent invoices recorded yet.'}
                  </p>
                </>
              )}
            </div>

            <Link
              to="/pay-rent"
              className="mt-5 w-full inline-flex items-center justify-center gap-2 py-2.5 rounded-xl bg-[#079B68] hover:bg-[#057A52] text-white text-sm font-semibold transition-colors"
            >
              <CreditCard className="w-4 h-4" />
              {pendingPayment ? 'Pay Rent Now' : 'View Rent Payments'}
            </Link>
          </div>
        )}
      </div>

      {/* Quick Actions */}
      <div className="mt-8">
        <h2 className="text-lg font-bold text-[#172B2A] dark:text-[#F1F5F2] mb-4">Quick Actions</h2>
        <div className="grid grid-cols-2 sm:grid-cols-3 lg:grid-cols-5 gap-4">
          {[
            { label: 'Pay Rent', to: '/pay-rent', icon: CreditCard },
            { label: 'Receipts', to: '/payments', icon: FileText },
            { label: 'Maintenance', to: '/maintenance', icon: Wrench },
            { label: 'Messages', to: '/messages', icon: MessageSquare },
            { label: 'AI Valuation', to: '/ai-predictor', icon: Sparkles }
          ].map((item) => {
            const Icon = item.icon
            return (
              <Link
                key={item.to}
                to={item.to}
                className="rounded-2xl bg-white dark:bg-[#1B211E] border border-[#E5E9E8] dark:border-[#354139] p-4 shadow-card hover:border-[#079B68] dark:hover:border-[#4ADE9A] transition-colors flex flex-col items-center text-center gap-2.5"
              >
                <div className="w-10 h-10 rounded-xl bg-[#E8F8F1] dark:bg-[#1E3A2F] text-[#079B68] dark:text-[#4ADE9A] flex items-center justify-center">
                  <Icon className="w-5 h-5" />
                </div>
                <span className="text-xs sm:text-sm font-semibold text-[#172B2A] dark:text-[#F1F5F2]">
                  {item.label}
                </span>
              </Link>
            )
          })}
        </div>
      </div>

      {/* Recent Payments & Maintenance Summary */}
      <div className="mt-8 grid grid-cols-1 lg:grid-cols-2 gap-6">
        {/* Recent Payments */}
        <div className="rounded-2xl bg-white dark:bg-[#1B211E] border border-[#E5E9E8] dark:border-[#354139] p-6 shadow-card">
          <div className="flex items-center justify-between mb-4">
            <h2 className="text-base font-bold text-[#172B2A] dark:text-[#F1F5F2]">
              Recent Payment History
            </h2>
            <Link to="/payments" className="text-xs font-semibold text-[#079B68] dark:text-[#4ADE9A] hover:underline">
              View all →
            </Link>
          </div>

          {paymentsQuery.isLoading ? (
            <SkeletonStatBox />
          ) : payments.length === 0 ? (
            <p className="text-sm text-[#5B6E6D] dark:text-[#B0BBB5]">No payment records found.</p>
          ) : (
            <div className="space-y-3">
              {payments.slice(0, 4).map((pmt) => (
                <div
                  key={pmt.id}
                  className="p-3.5 rounded-xl bg-[#F5F8F6] dark:bg-[#242C27] flex items-center justify-between gap-3"
                >
                  <div>
                    <p className="text-sm font-bold text-[#172B2A] dark:text-[#F1F5F2]">{pmt.amount}</p>
                    <p className="text-xs text-[#5B6E6D] dark:text-[#B0BBB5]">{pmt.dateOrDue}</p>
                  </div>
                  <span
                    className={`px-2.5 py-1 rounded-full text-xs font-semibold ${
                      pmt.status === 'Paid'
                        ? 'bg-emerald-100 text-emerald-800 dark:bg-emerald-950 dark:text-emerald-300'
                        : 'bg-amber-100 text-amber-800 dark:bg-amber-950 dark:text-amber-300'
                    }`}
                  >
                    {pmt.status}
                  </span>
                </div>
              ))}
            </div>
          )}
        </div>

        {/* Maintenance Summary */}
        <div className="rounded-2xl bg-white dark:bg-[#1B211E] border border-[#E5E9E8] dark:border-[#354139] p-6 shadow-card">
          <div className="flex items-center justify-between mb-4">
            <h2 className="text-base font-bold text-[#172B2A] dark:text-[#F1F5F2]">
              Maintenance Requests ({activeMaintenance.length} Open)
            </h2>
            <Link to="/maintenance" className="text-xs font-semibold text-[#079B68] dark:text-[#4ADE9A] hover:underline">
              View all →
            </Link>
          </div>

          {maintenanceQuery.isLoading ? (
            <SkeletonStatBox />
          ) : maintenanceList.length === 0 ? (
            <p className="text-sm text-[#5B6E6D] dark:text-[#B0BBB5]">No maintenance requests submitted.</p>
          ) : (
            <div className="space-y-3">
              {maintenanceList.slice(0, 4).map((req) => (
                <div
                  key={req.id}
                  className="p-3.5 rounded-xl bg-[#F5F8F6] dark:bg-[#242C27] flex items-center justify-between gap-3"
                >
                  <div>
                    <p className="text-sm font-bold text-[#172B2A] dark:text-[#F1F5F2]">{req.title}</p>
                    <p className="text-xs text-[#5B6E6D] dark:text-[#B0BBB5]">
                      {req.id} · {req.category} · {req.date}
                    </p>
                  </div>
                  <span className="px-2.5 py-1 rounded-full text-xs font-semibold bg-[#E8F8F1] text-[#057A52] dark:bg-[#1E3A2F] dark:text-[#4ADE9A]">
                    {req.status}
                  </span>
                </div>
              ))}
            </div>
          )}
        </div>
      </div>

      <JoinPropertyModal open={joinModalOpen} onClose={() => setJoinModalOpen(false)} />
    </PageContainer>
  )
}
