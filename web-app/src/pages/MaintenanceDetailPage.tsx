import { useEffect, useState, type FormEvent } from 'react'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { Link, useParams } from 'react-router-dom'
import { ArrowLeft, CheckCircle2, Clock, Loader2 } from 'lucide-react'
import { useAuth } from '../context/AuthContext'
import { maintenanceService } from '../services/maintenanceService'
import { extractApiErrorMessage } from '../services/apiClient'
import { resolveBackendAssetUrl } from '../config/env'
import { PageContainer } from '../components/common/PageContainer'
import { LoadingSpinner } from '../components/common/LoadingSpinner'
import { ErrorBanner } from '../components/common/ErrorBanner'

const VALID_STATUSES = ['Submitted', 'Acknowledged', 'Repair Scheduled', 'Visit & Resolution', 'Completed']

export function MaintenanceDetailPage() {
  const { id } = useParams<{ id: string }>()
  const { user } = useAuth()
  const isLandlord = user?.role === 'LANDLORD'
  const queryClient = useQueryClient()

  const detailQuery = useQuery({
    queryKey: ['maintenance', 'detail', id],
    queryFn: () => maintenanceService.getDetail(id!),
    enabled: Boolean(id)
  })

  const [nextStatus, setNextStatus] = useState('Acknowledged')
  const [note, setNote] = useState('')
  const [updateError, setUpdateError] = useState<string | null>(null)

  useEffect(() => {
    if (detailQuery.data?.request.status) {
      setNextStatus(detailQuery.data.request.status)
    }
  }, [detailQuery.data?.request.status])

  const updateMutation = useMutation({
    mutationFn: () => maintenanceService.updateStatus(id!, nextStatus, note.trim()),
    onSuccess: () => {
      setNote('')
      setUpdateError(null)
      void queryClient.invalidateQueries({ queryKey: ['maintenance'] })
      void queryClient.invalidateQueries({ queryKey: ['landlord'] })
    },
    onError: (err) => setUpdateError(extractApiErrorMessage(err))
  })

  const handleUpdateSubmit = (e: FormEvent) => {
    e.preventDefault()
    if (updateMutation.isPending) return
    updateMutation.mutate()
  }

  if (detailQuery.isLoading) {
    return (
      <PageContainer>
        <LoadingSpinner label="Loading maintenance ticket..." />
      </PageContainer>
    )
  }

  if (detailQuery.isError || !detailQuery.data) {
    return (
      <PageContainer>
        <ErrorBanner
          message={extractApiErrorMessage(detailQuery.error, 'Maintenance request not found.')}
          onRetry={() => void detailQuery.refetch()}
        />
      </PageContainer>
    )
  }

  const { request: req, timeline } = detailQuery.data
  const imgSrc = resolveBackendAssetUrl(req.imagePath)

  return (
    <PageContainer
      title={`${req.id} — ${req.title}`}
      subtitle={`${req.propertyTitle} · ${req.category} · Submitted ${req.date}`}
      actions={
        <Link
          to="/maintenance"
          className="inline-flex items-center gap-1.5 px-3.5 py-2 rounded-xl border border-[#E5E9E8] dark:border-[#354139] text-sm font-semibold"
        >
          <ArrowLeft className="w-4 h-4" />
          Back
        </Link>
      }
    >
      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        <div className="lg:col-span-2 space-y-6">
          <div className="rounded-2xl bg-white dark:bg-[#1B211E] border border-[#E5E9E8] dark:border-[#354139] p-6 shadow-card space-y-4">
            <div className="flex items-center justify-between flex-wrap gap-2">
              <span className="px-3 py-1 rounded-full text-xs font-semibold bg-[#E8F8F1] text-[#057A52] dark:bg-[#1E3A2F] dark:text-[#4ADE9A]">
                {req.status}
              </span>
              <span className="text-xs text-[#5B6E6D] dark:text-[#B0BBB5]">
                Priority: <strong>{req.priority}</strong>
              </span>
            </div>

            <p className="text-sm text-[#172B2A] dark:text-[#F1F5F2] leading-relaxed">{req.description}</p>

            {imgSrc && (
              <div>
                <p className="text-xs font-semibold text-[#5B6E6D] dark:text-[#B0BBB5] mb-2">Attached Photo</p>
                <img
                  src={imgSrc}
                  alt={req.title}
                  className="max-h-72 rounded-xl object-cover border border-[#E5E9E8] dark:border-[#354139]"
                />
              </div>
            )}
          </div>

          {/* Timeline */}
          <div className="rounded-2xl bg-white dark:bg-[#1B211E] border border-[#E5E9E8] dark:border-[#354139] p-6 shadow-card">
            <h2 className="text-base font-bold mb-4">Status Timeline</h2>
            {timeline.length === 0 ? (
              <p className="text-xs text-[#5B6E6D] dark:text-[#B0BBB5]">No timeline updates recorded yet.</p>
            ) : (
              <div className="space-y-4">
                {timeline.map((step, idx) => (
                  <div key={idx} className="flex items-start gap-3">
                    <div className="w-7 h-7 rounded-full bg-[#E8F8F1] dark:bg-[#1E3A2F] text-[#079B68] dark:text-[#4ADE9A] flex items-center justify-center shrink-0 mt-0.5">
                      {step.status === 'Completed' ? (
                        <CheckCircle2 className="w-4 h-4" />
                      ) : (
                        <Clock className="w-4 h-4" />
                      )}
                    </div>
                    <div>
                      <p className="text-sm font-bold">{step.status}</p>
                      <p className="text-xs text-[#5B6E6D] dark:text-[#B0BBB5] mt-0.5">{step.update_note}</p>
                      <p className="text-[11px] text-[#5B6E6D]/80 mt-0.5">
                        Updated by {step.updated_by} · {step.created_at}
                      </p>
                    </div>
                  </div>
                ))}
              </div>
            )}
          </div>
        </div>

        {/* Right: Contacts & Landlord Status Control */}
        <div className="space-y-6">
          <div className="rounded-2xl bg-white dark:bg-[#1B211E] border border-[#E5E9E8] dark:border-[#354139] p-6 shadow-card text-xs space-y-2">
            <h3 className="text-sm font-bold text-[#172B2A] dark:text-[#F1F5F2]">Ticket Participants</h3>
            <p className="text-[#5B6E6D] dark:text-[#B0BBB5]">
              Tenant: <strong className="text-[#172B2A] dark:text-[#F1F5F2]">{req.tenantName}</strong>
            </p>
            {req.landlordName && (
              <p className="text-[#5B6E6D] dark:text-[#B0BBB5]">
                Landlord: <strong className="text-[#172B2A] dark:text-[#F1F5F2]">{req.landlordName}</strong>
              </p>
            )}
          </div>

          {isLandlord && (
            <form
              onSubmit={handleUpdateSubmit}
              className="rounded-2xl bg-white dark:bg-[#1B211E] border border-[#E5E9E8] dark:border-[#354139] p-6 shadow-card space-y-4"
            >
              <h3 className="text-base font-bold">Update Ticket Status</h3>
              {updateError && <ErrorBanner message={updateError} />}

              <div>
                <label className="block text-xs font-semibold mb-1.5">New Status</label>
                <select
                  value={nextStatus}
                  onChange={(e) => setNextStatus(e.target.value)}
                  className="w-full px-3.5 py-2.5 rounded-xl border border-[#E5E9E8] dark:border-[#354139] bg-[#F5F8F6] dark:bg-[#242C27] text-sm"
                >
                  {VALID_STATUSES.map((st) => (
                    <option key={st} value={st}>
                      {st}
                    </option>
                  ))}
                </select>
              </div>

              <div>
                <label className="block text-xs font-semibold mb-1.5">Progress Note (optional)</label>
                <textarea
                  rows={3}
                  value={note}
                  onChange={(e) => setNote(e.target.value)}
                  placeholder="e.g. Plumber scheduled for tomorrow 10 AM..."
                  className="w-full px-3.5 py-2.5 rounded-xl border border-[#E5E9E8] dark:border-[#354139] bg-[#F5F8F6] dark:bg-[#242C27] text-sm"
                />
              </div>

              <button
                type="submit"
                disabled={updateMutation.isPending}
                className="w-full inline-flex items-center justify-center gap-2 py-2.5 rounded-xl bg-[#079B68] hover:bg-[#057A52] text-white text-sm font-semibold disabled:opacity-60"
              >
                {updateMutation.isPending && <Loader2 className="w-4 h-4 animate-spin" />}
                Update Status &amp; Notify Tenant
              </button>
            </form>
          )}
        </div>
      </div>
    </PageContainer>
  )
}
