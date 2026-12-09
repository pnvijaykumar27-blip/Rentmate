import { useQuery } from '@tanstack/react-query'
import { Link } from 'react-router-dom'
import {
  AlertTriangle,
  ArrowRight,
  Building2,
  CheckCircle2,
  CreditCard,
  Plus,
  Sparkles,
  Users,
  Wrench
} from 'lucide-react'
import { useAuth } from '../context/AuthContext'
import { propertyService } from '../services/propertyService'
import { dashboardService } from '../services/dashboardService'
import { extractApiErrorMessage } from '../services/apiClient'
import { PageContainer } from '../components/common/PageContainer'
import { ErrorBanner } from '../components/common/ErrorBanner'
import { EmptyState } from '../components/common/EmptyState'
import { SkeletonStatBox } from '../components/common/SkeletonCard'
import { PropertyCard } from '../components/properties/PropertyCard'

export function LandlordDashboardPage() {
  const { user } = useAuth()

  const statsQuery = useQuery({
    queryKey: ['landlord', 'stats'],
    queryFn: () => propertyService.getLandlordStats()
  })

  const summaryQuery = useQuery({
    queryKey: ['landlord', 'payment-summary'],
    queryFn: () => dashboardService.getPaymentSummary()
  })

  const myPropsQuery = useQuery({
    queryKey: ['properties', 'my-recent'],
    queryFn: () => propertyService.getProperties({ my_properties: 1, limit: 4, page: 1 })
  })

  const tenantsQuery = useQuery({
    queryKey: ['landlord', 'tenants-count'],
    queryFn: () => dashboardService.getTenants()
  })

  const maintenanceQuery = useQuery({
    queryKey: ['maintenance', 'landlord-recent'],
    queryFn: () => dashboardService.getMaintenanceRequests()
  })

  const isLoadingStats = statsQuery.isLoading || summaryQuery.isLoading || tenantsQuery.isLoading
  const statsError = statsQuery.error || summaryQuery.error

  const stats = statsQuery.data
  const summary = summaryQuery.data
  const recentProperties = myPropsQuery.data?.properties ?? []
  const recentMaintenance = (maintenanceQuery.data ?? []).slice(0, 4)
  const totalTenants = tenantsQuery.data?.total ?? 0

  return (
    <PageContainer
      title={`Welcome, ${user?.name || 'Landlord'}`}
      subtitle="Portfolio overview · Live data synchronized with MySQL & Android"
      actions={
        <>
          <Link
            to="/properties/new"
            className="inline-flex items-center gap-2 px-4 py-2.5 rounded-xl bg-[#079B68] hover:bg-[#057A52] text-white text-sm font-semibold transition-colors"
          >
            <Plus className="w-4 h-4" />
            Add Property
          </Link>
          <Link
            to="/ai-predictor"
            className="hidden sm:inline-flex items-center gap-2 px-4 py-2.5 rounded-xl border border-[#E5E9E8] dark:border-[#354139] bg-white dark:bg-[#1B211E] text-sm font-semibold hover:bg-[#F5F8F6] dark:hover:bg-[#242C27] transition-colors"
          >
            <Sparkles className="w-4 h-4 text-[#079B68] dark:text-[#4ADE9A]" />
            AI Rent Predictor
          </Link>
        </>
      }
    >
      {statsError && (
        <div className="mb-6">
          <ErrorBanner
            message={extractApiErrorMessage(statsError)}
            onRetry={() => {
              void statsQuery.refetch()
              void summaryQuery.refetch()
            }}
          />
        </div>
      )}

      {/* KPI Grid */}
      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
        {isLoadingStats ? (
          <>
            <SkeletonStatBox />
            <SkeletonStatBox />
            <SkeletonStatBox />
            <SkeletonStatBox />
          </>
        ) : (
          <>
            <div className="rounded-2xl bg-white dark:bg-[#1B211E] border border-[#E5E9E8] dark:border-[#354139] p-5 shadow-card">
              <div className="flex items-center justify-between">
                <span className="text-xs font-semibold text-[#5B6E6D] dark:text-[#B0BBB5]">Total Properties</span>
                <Building2 className="w-4 h-4 text-[#079B68] dark:text-[#4ADE9A]" />
              </div>
              <p className="mt-2 text-2xl font-extrabold text-[#172B2A] dark:text-[#F1F5F2]">
                {stats?.totalProperties ?? 0}
              </p>
              <p className="mt-1 text-xs text-[#5B6E6D] dark:text-[#B0BBB5]">
                {stats?.occupiedProperties ?? 0} Occupied · {stats?.vacantProperties ?? 0} Vacant
              </p>
            </div>

            <div className="rounded-2xl bg-white dark:bg-[#1B211E] border border-[#E5E9E8] dark:border-[#354139] p-5 shadow-card">
              <div className="flex items-center justify-between">
                <span className="text-xs font-semibold text-[#5B6E6D] dark:text-[#B0BBB5]">Active Tenants</span>
                <Users className="w-4 h-4 text-[#079B68] dark:text-[#4ADE9A]" />
              </div>
              <p className="mt-2 text-2xl font-extrabold text-[#172B2A] dark:text-[#F1F5F2]">
                {totalTenants}
              </p>
              <Link
                to="/tenants"
                className="mt-1 inline-block text-xs font-semibold text-[#079B68] dark:text-[#4ADE9A] hover:underline"
              >
                Manage tenants →
              </Link>
            </div>

            <div className="rounded-2xl bg-white dark:bg-[#1B211E] border border-[#E5E9E8] dark:border-[#354139] p-5 shadow-card">
              <div className="flex items-center justify-between">
                <span className="text-xs font-semibold text-[#5B6E6D] dark:text-[#B0BBB5]">Rent Collected</span>
                <CheckCircle2 className="w-4 h-4 text-[#079B68] dark:text-[#4ADE9A]" />
              </div>
              <p className="mt-2 text-2xl font-extrabold text-[#079B68] dark:text-[#4ADE9A]">
                {summary?.totalCollected ?? stats?.collectedRent ?? '₹0'}
              </p>
              <p className="mt-1 text-xs text-[#5B6E6D] dark:text-[#B0BBB5]">
                {summary?.countPaid ?? 0} verified payments ({summary?.collectionPercentage ?? 0}%)
              </p>
            </div>

            <div className="rounded-2xl bg-white dark:bg-[#1B211E] border border-[#E5E9E8] dark:border-[#354139] p-5 shadow-card">
              <div className="flex items-center justify-between">
                <span className="text-xs font-semibold text-[#5B6E6D] dark:text-[#B0BBB5]">Pending / Overdue</span>
                <AlertTriangle className="w-4 h-4 text-amber-500" />
              </div>
              <p className="mt-2 text-2xl font-extrabold text-[#172B2A] dark:text-[#F1F5F2]">
                {stats?.pendingRent ?? '₹0'}
              </p>
              <p className="mt-1 text-xs text-[#5B6E6D] dark:text-[#B0BBB5]">
                {summary?.countPending ?? 0} pending · {summary?.countOverdue ?? 0} overdue
              </p>
            </div>
          </>
        )}
      </div>

      {/* Collection Progress & Quick Navigation */}
      <div className="mt-6 grid grid-cols-1 lg:grid-cols-3 gap-6">
        <div className="lg:col-span-2 rounded-2xl bg-white dark:bg-[#1B211E] border border-[#E5E9E8] dark:border-[#354139] p-6 shadow-card">
          <div className="flex items-center justify-between">
            <div>
              <h2 className="text-base font-bold text-[#172B2A] dark:text-[#F1F5F2]">
                Rent Collection Analytics
              </h2>
              <p className="text-xs text-[#5B6E6D] dark:text-[#B0BBB5]">
                Paid vs Pending &amp; Overdue breakdown
              </p>
            </div>
            <Link
              to="/payments"
              className="text-xs font-semibold text-[#079B68] dark:text-[#4ADE9A] hover:underline"
            >
              View all payments →
            </Link>
          </div>

          <div className="mt-5">
            <div className="flex items-center justify-between text-xs font-semibold mb-2">
              <span className="text-[#5B6E6D] dark:text-[#B0BBB5]">Collection Rate</span>
              <span className="text-[#079B68] dark:text-[#4ADE9A]">
                {summary?.collectionPercentage ?? 0}%
              </span>
            </div>
            <div className="w-full h-3 rounded-full bg-[#E5E9E8] dark:bg-[#242C27] overflow-hidden">
              <div
                className="h-full rounded-full bg-[#079B68] dark:bg-[#4ADE9A] transition-all"
                style={{ width: `${Math.min(100, summary?.collectionPercentage ?? 0)}%` }}
              />
            </div>

            <div className="mt-5 grid grid-cols-3 gap-3">
              <div className="p-3 rounded-xl bg-[#E8F8F1]/60 dark:bg-[#1E3A2F]/40">
                <p className="text-[11px] font-medium text-[#5B6E6D] dark:text-[#B0BBB5]">Collected</p>
                <p className="mt-0.5 text-sm font-bold text-[#057A52] dark:text-[#4ADE9A]">
                  {summary?.totalCollected ?? '₹0'}
                </p>
              </div>
              <div className="p-3 rounded-xl bg-amber-50 dark:bg-amber-950/30">
                <p className="text-[11px] font-medium text-[#5B6E6D] dark:text-[#B0BBB5]">Pending</p>
                <p className="mt-0.5 text-sm font-bold text-amber-700 dark:text-amber-300">
                  {summary?.totalPending ?? '₹0'}
                </p>
              </div>
              <div className="p-3 rounded-xl bg-red-50 dark:bg-[#451A1A]/40">
                <p className="text-[11px] font-medium text-[#5B6E6D] dark:text-[#B0BBB5]">Overdue</p>
                <p className="mt-0.5 text-sm font-bold text-red-700 dark:text-red-300">
                  {summary?.totalOverdue ?? '₹0'}
                </p>
              </div>
            </div>
          </div>
        </div>

        {/* Quick Actions */}
        <div className="rounded-2xl bg-white dark:bg-[#1B211E] border border-[#E5E9E8] dark:border-[#354139] p-6 shadow-card">
          <h2 className="text-base font-bold text-[#172B2A] dark:text-[#F1F5F2]">Quick Actions</h2>
          <div className="mt-4 space-y-2.5">
            {[
              { label: 'Add New Property', to: '/properties/new', icon: Plus },
              { label: 'Manage Tenants & Invites', to: '/tenants', icon: Users },
              { label: 'View Payments & Receipts', to: '/payments', icon: CreditCard },
              { label: 'Maintenance Tickets', to: '/maintenance', icon: Wrench },
              { label: 'Search Tamil Nadu Locations', to: '/search', icon: Building2 }
            ].map((act) => {
              const Icon = act.icon
              return (
                <Link
                  key={act.to}
                  to={act.to}
                  className="flex items-center justify-between p-3 rounded-xl bg-[#F5F8F6] dark:bg-[#242C27] hover:bg-[#E8F8F1] dark:hover:bg-[#1E3A2F] text-sm font-medium text-[#172B2A] dark:text-[#F1F5F2] transition-colors"
                >
                  <span className="flex items-center gap-2.5">
                    <Icon className="w-4 h-4 text-[#079B68] dark:text-[#4ADE9A]" />
                    {act.label}
                  </span>
                  <ArrowRight className="w-4 h-4 text-[#5B6E6D]" />
                </Link>
              )
            })}
          </div>
        </div>
      </div>

      {/* Recent Maintenance Requests */}
      <div className="mt-8">
        <div className="flex items-center justify-between mb-4">
          <h2 className="text-lg font-bold text-[#172B2A] dark:text-[#F1F5F2]">
            Recent Maintenance Requests
          </h2>
          <Link
            to="/maintenance"
            className="text-xs font-semibold text-[#079B68] dark:text-[#4ADE9A] hover:underline"
          >
            View all →
          </Link>
        </div>

        {maintenanceQuery.isLoading ? (
          <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
            <SkeletonStatBox />
            <SkeletonStatBox />
          </div>
        ) : recentMaintenance.length === 0 ? (
          <EmptyState
            icon={Wrench}
            title="No maintenance requests"
            description="Maintenance tickets submitted by your tenants will appear here."
          />
        ) : (
          <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
            {recentMaintenance.map((req) => (
              <div
                key={req.id}
                className="rounded-2xl bg-white dark:bg-[#1B211E] border border-[#E5E9E8] dark:border-[#354139] p-4 shadow-card flex items-start justify-between gap-3"
              >
                <div>
                  <div className="flex items-center gap-2">
                    <span className="text-xs font-mono font-semibold text-[#079B68] dark:text-[#4ADE9A]">
                      {req.id}
                    </span>
                    <span className="text-xs px-2 py-0.5 rounded-full bg-[#F5F8F6] dark:bg-[#242C27] text-[#5B6E6D] dark:text-[#B0BBB5]">
                      {req.category}
                    </span>
                  </div>
                  <h3 className="mt-1.5 text-sm font-bold text-[#172B2A] dark:text-[#F1F5F2]">{req.title}</h3>
                  <p className="text-xs text-[#5B6E6D] dark:text-[#B0BBB5] mt-0.5">
                    {req.propertyTitle} · {req.tenantName} · {req.date}
                  </p>
                </div>
                <span className="px-2.5 py-1 rounded-full text-xs font-semibold bg-[#E8F8F1] text-[#057A52] dark:bg-[#1E3A2F] dark:text-[#4ADE9A] shrink-0">
                  {req.status}
                </span>
              </div>
            ))}
          </div>
        )}
      </div>

      {/* Recently Added Properties */}
      <div className="mt-8">
        <div className="flex items-center justify-between mb-4">
          <h2 className="text-lg font-bold text-[#172B2A] dark:text-[#F1F5F2]">Your Properties</h2>
          <Link
            to="/properties?mine=1"
            className="text-xs font-semibold text-[#079B68] dark:text-[#4ADE9A] hover:underline"
          >
            Manage all →
          </Link>
        </div>

        {myPropsQuery.isLoading ? (
          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-5">
            <SkeletonStatBox />
            <SkeletonStatBox />
          </div>
        ) : recentProperties.length === 0 ? (
          <EmptyState
            icon={Building2}
            title="No properties added yet"
            description="Add your first rental property to start managing tenants and rent collection."
            action={
              <Link
                to="/properties/new"
                className="inline-flex items-center gap-2 px-4 py-2 rounded-xl bg-[#079B68] text-white text-sm font-semibold"
              >
                <Plus className="w-4 h-4" />
                Add Property
              </Link>
            }
          />
        ) : (
          <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-5">
            {recentProperties.map((prop) => (
              <PropertyCard key={prop.id} property={prop} showLandlordActions />
            ))}
          </div>
        )}
      </div>
    </PageContainer>
  )
}
