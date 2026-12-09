import { useState } from 'react'
import { useQuery } from '@tanstack/react-query'
import { Link } from 'react-router-dom'
import { Plus, Wrench } from 'lucide-react'
import { useAuth } from '../context/AuthContext'
import { maintenanceService } from '../services/maintenanceService'
import { extractApiErrorMessage } from '../services/apiClient'
import { PageContainer } from '../components/common/PageContainer'
import { ErrorBanner } from '../components/common/ErrorBanner'
import { EmptyState } from '../components/common/EmptyState'
import { SkeletonStatBox } from '../components/common/SkeletonCard'

const STATUS_FILTERS = ['All', 'Submitted', 'Acknowledged', 'Repair Scheduled', 'Visit & Resolution', 'Completed']

export function MaintenancePage() {
  const { user } = useAuth()
  const isTenant = user?.role === 'TENANT'
  const [statusFilter, setStatusFilter] = useState('All')

  const maintenanceQuery = useQuery({
    queryKey: ['maintenance', 'list', statusFilter],
    queryFn: () => maintenanceService.getRequests(statusFilter)
  })

  const requests = maintenanceQuery.data ?? []

  return (
    <PageContainer
      title="Maintenance Requests"
      subtitle={
        isTenant
          ? 'Submit repair requests with photos and track landlord progress updates.'
          : 'Review tenant maintenance tickets and update resolution status.'
      }
      actions={
        isTenant ? (
          <Link
            to="/maintenance/new"
            className="inline-flex items-center gap-2 px-4 py-2.5 rounded-xl bg-[#079B68] hover:bg-[#057A52] text-white text-sm font-semibold"
          >
            <Plus className="w-4 h-4" />
            New Request
          </Link>
        ) : undefined
      }
    >
      {/* Status Tabs */}
      <div className="flex items-center gap-2 overflow-x-auto pb-2 mb-6">
        {STATUS_FILTERS.map((st) => (
          <button
            key={st}
            type="button"
            onClick={() => setStatusFilter(st)}
            className={`px-3.5 py-2 rounded-xl text-xs font-semibold whitespace-nowrap transition-colors ${
              statusFilter === st
                ? 'bg-[#079B68] text-white'
                : 'bg-white dark:bg-[#1B211E] border border-[#E5E9E8] dark:border-[#354139] text-[#5B6E6D] dark:text-[#B0BBB5]'
            }`}
          >
            {st}
          </button>
        ))}
      </div>

      {maintenanceQuery.isError && (
        <div className="mb-6">
          <ErrorBanner
            message={extractApiErrorMessage(maintenanceQuery.error)}
            onRetry={() => void maintenanceQuery.refetch()}
          />
        </div>
      )}

      {maintenanceQuery.isLoading ? (
        <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
          <SkeletonStatBox />
          <SkeletonStatBox />
        </div>
      ) : requests.length === 0 ? (
        <EmptyState
          icon={Wrench}
          title="No maintenance requests found"
          description={
            isTenant
              ? 'Need a repair? Submit a new maintenance request with a photo.'
              : 'No maintenance tickets match this status filter.'
          }
          action={
            isTenant ? (
              <Link
                to="/maintenance/new"
                className="inline-flex items-center gap-2 px-4 py-2 rounded-xl bg-[#079B68] text-white text-sm font-semibold"
              >
                <Plus className="w-4 h-4" />
                Submit Request
              </Link>
            ) : undefined
          }
        />
      ) : (
        <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
          {requests.map((req) => (
            <Link
              key={req.id}
              to={`/maintenance/${req.id}`}
              className="rounded-2xl bg-white dark:bg-[#1B211E] border border-[#E5E9E8] dark:border-[#354139] p-5 shadow-card hover:border-[#079B68] dark:hover:border-[#4ADE9A] transition-colors flex flex-col justify-between gap-3"
            >
              <div>
                <div className="flex items-center justify-between gap-2">
                  <span className="text-xs font-mono font-bold text-[#079B68] dark:text-[#4ADE9A]">{req.id}</span>
                  <span
                    className={`px-2.5 py-0.5 rounded-full text-xs font-semibold ${
                      req.priority === 'High'
                        ? 'bg-red-100 text-red-800 dark:bg-red-950 dark:text-red-300'
                        : req.priority === 'Medium'
                        ? 'bg-amber-100 text-amber-800 dark:bg-amber-950 dark:text-amber-300'
                        : 'bg-slate-100 text-slate-700 dark:bg-slate-800 dark:text-slate-300'
                    }`}
                  >
                    {req.priority}
                  </span>
                </div>

                <h3 className="mt-2 text-base font-bold text-[#172B2A] dark:text-[#F1F5F2]">{req.title}</h3>
                <p className="mt-1 text-xs text-[#5B6E6D] dark:text-[#B0BBB5] line-clamp-2">{req.description}</p>
              </div>

              <div className="pt-3 border-t border-[#E5E9E8] dark:border-[#354139] flex items-center justify-between text-xs">
                <span className="text-[#5B6E6D] dark:text-[#B0BBB5]">
                  {req.propertyTitle} · {req.date}
                </span>
                <span className="px-2.5 py-1 rounded-full font-semibold bg-[#E8F8F1] text-[#057A52] dark:bg-[#1E3A2F] dark:text-[#4ADE9A]">
                  {req.status}
                </span>
              </div>
            </Link>
          ))}
        </div>
      )}
    </PageContainer>
  )
}
