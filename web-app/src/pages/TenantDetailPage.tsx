import { useQuery } from '@tanstack/react-query'
import { Link, useParams, useSearchParams } from 'react-router-dom'
import { ArrowLeft, Building2, Calendar, Mail, Phone } from 'lucide-react'
import { tenantService } from '../services/tenantService'
import { extractApiErrorMessage } from '../services/apiClient'
import { resolveBackendAssetUrl } from '../config/env'
import { PageContainer } from '../components/common/PageContainer'
import { LoadingSpinner } from '../components/common/LoadingSpinner'
import { ErrorBanner } from '../components/common/ErrorBanner'

export function TenantDetailPage() {
  const { id } = useParams<{ id: string }>()
  const [searchParams] = useSearchParams()
  const leaseId = searchParams.get('leaseId') || undefined

  const detailQuery = useQuery({
    queryKey: ['tenants', 'detail', id, leaseId],
    queryFn: () => tenantService.getTenantDetails(id, leaseId),
    enabled: Boolean(id || leaseId)
  })

  if (detailQuery.isLoading) {
    return (
      <PageContainer>
        <LoadingSpinner label="Loading tenant details..." />
      </PageContainer>
    )
  }

  if (detailQuery.isError || !detailQuery.data) {
    return (
      <PageContainer>
        <ErrorBanner
          message={extractApiErrorMessage(detailQuery.error, 'Tenant details could not be loaded.')}
          onRetry={() => void detailQuery.refetch()}
        />
      </PageContainer>
    )
  }

  const t = detailQuery.data
  const avatar = resolveBackendAssetUrl(t.profileImage)

  return (
    <PageContainer
      title={t.name}
      subtitle={`${t.propertyName} · ${t.agreementStatus} Lease`}
      actions={
        <Link
          to="/tenants"
          className="inline-flex items-center gap-1.5 px-3.5 py-2 rounded-xl border border-[#E5E9E8] dark:border-[#354139] text-sm font-semibold"
        >
          <ArrowLeft className="w-4 h-4" />
          Back to Tenants
        </Link>
      }
    >
      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        <div className="rounded-2xl bg-white dark:bg-[#1B211E] border border-[#E5E9E8] dark:border-[#354139] p-6 shadow-card space-y-4">
          <div className="flex items-center gap-3">
            {avatar ? (
              <img src={avatar} alt={t.name} className="w-14 h-14 rounded-2xl object-cover" />
            ) : (
              <div className="w-14 h-14 rounded-2xl bg-[#079B68] text-white font-bold text-lg flex items-center justify-center">
                {t.name.slice(0, 2).toUpperCase()}
              </div>
            )}
            <div>
              <h2 className="text-lg font-bold">{t.name}</h2>
              <span className="text-xs font-semibold text-[#079B68] dark:text-[#4ADE9A]">{t.agreementStatus}</span>
            </div>
          </div>

          <div className="space-y-2 text-xs text-[#5B6E6D] dark:text-[#B0BBB5] pt-2 border-t border-[#E5E9E8] dark:border-[#354139]">
            <p className="flex items-center gap-2">
              <Mail className="w-4 h-4 text-[#079B68]" />
              {t.email}
            </p>
            <p className="flex items-center gap-2">
              <Phone className="w-4 h-4 text-[#079B68]" />
              {t.phone}
            </p>
            <p className="flex items-center gap-2">
              <Building2 className="w-4 h-4 text-[#079B68]" />
              {t.propertyName}, {t.propertyCity}
            </p>
            <p className="flex items-center gap-2">
              <Calendar className="w-4 h-4 text-[#079B68]" />
              {t.joiningDate} → {t.leaseEnds}
            </p>
          </div>

          <div className="p-3.5 rounded-xl bg-[#F5F8F6] dark:bg-[#242C27] flex justify-between text-xs">
            <div>
              <p className="text-[#5B6E6D] dark:text-[#B0BBB5]">Monthly Rent</p>
              <p className="font-bold text-sm text-[#079B68] dark:text-[#4ADE9A]">
                ₹{t.monthlyRent.toLocaleString('en-IN')}
              </p>
            </div>
            <div className="text-right">
              <p className="text-[#5B6E6D] dark:text-[#B0BBB5]">Deposit</p>
              <p className="font-bold text-sm">₹{t.depositAmount.toLocaleString('en-IN')}</p>
            </div>
          </div>
        </div>

        <div className="lg:col-span-2 space-y-6">
          <div className="rounded-2xl bg-white dark:bg-[#1B211E] border border-[#E5E9E8] dark:border-[#354139] p-6 shadow-card">
            <h3 className="text-base font-bold mb-4">Recent Payments</h3>
            {t.payments.length === 0 ? (
              <p className="text-sm text-[#5B6E6D] dark:text-[#B0BBB5]">No payment records for this lease yet.</p>
            ) : (
              <div className="space-y-2.5">
                {t.payments.map((p) => (
                  <div
                    key={p.id}
                    className="p-3 rounded-xl bg-[#F5F8F6] dark:bg-[#242C27] flex items-center justify-between text-xs"
                  >
                    <div>
                      <p className="font-bold text-sm">₹{p.amount.toLocaleString('en-IN')}</p>
                      <p className="text-[#5B6E6D] dark:text-[#B0BBB5]">Due {p.dueDate}</p>
                    </div>
                    <span className="px-2.5 py-1 rounded-full font-semibold bg-[#E8F8F1] text-[#057A52] dark:bg-[#1E3A2F] dark:text-[#4ADE9A]">
                      {p.status}
                    </span>
                  </div>
                ))}
              </div>
            )}
          </div>

          <div className="rounded-2xl bg-white dark:bg-[#1B211E] border border-[#E5E9E8] dark:border-[#354139] p-6 shadow-card">
            <h3 className="text-base font-bold mb-4">Maintenance History</h3>
            {t.maintenanceRequests.length === 0 ? (
              <p className="text-sm text-[#5B6E6D] dark:text-[#B0BBB5]">No maintenance requests submitted.</p>
            ) : (
              <div className="space-y-2.5">
                {t.maintenanceRequests.map((m) => (
                  <div
                    key={m.id}
                    className="p-3 rounded-xl bg-[#F5F8F6] dark:bg-[#242C27] flex items-center justify-between text-xs"
                  >
                    <div>
                      <p className="font-bold text-sm">{m.title}</p>
                      <p className="text-[#5B6E6D] dark:text-[#B0BBB5]">{m.createdAt}</p>
                    </div>
                    <span className="px-2.5 py-1 rounded-full font-semibold bg-[#E8F8F1] text-[#057A52] dark:bg-[#1E3A2F] dark:text-[#4ADE9A]">
                      {m.status}
                    </span>
                  </div>
                ))}
              </div>
            )}
          </div>
        </div>
      </div>
    </PageContainer>
  )
}
