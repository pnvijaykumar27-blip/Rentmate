import { useState } from 'react'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { Link } from 'react-router-dom'
import { CheckCircle2, CreditCard, FileText, Info, Loader2, ShieldCheck } from 'lucide-react'
import { paymentService } from '../services/paymentService'
import { dashboardService } from '../services/dashboardService'
import { extractApiErrorMessage } from '../services/apiClient'
import { PageContainer } from '../components/common/PageContainer'
import { ErrorBanner } from '../components/common/ErrorBanner'
import { EmptyState } from '../components/common/EmptyState'
import { SkeletonStatBox } from '../components/common/SkeletonCard'
import type { InitiatePaymentData, VerifyPaymentData } from '../types/api'

const PAYMENT_METHODS = [
  'UPI (Google Pay)',
  'UPI (PhonePe)',
  'UPI (Paytm)',
  'Net Banking',
  'Debit / Credit Card'
]

export function PayRentPage() {
  const queryClient = useQueryClient()
  const [selectedMethod, setSelectedMethod] = useState(PAYMENT_METHODS[0])
  const [initiated, setInitiated] = useState<InitiatePaymentData | null>(null)
  const [verifiedResult, setVerifiedResult] = useState<VerifyPaymentData | null>(null)
  const [error, setError] = useState<string | null>(null)

  const leasesQuery = useQuery({
    queryKey: ['tenant', 'leases'],
    queryFn: () => dashboardService.getLeases()
  })

  const paymentsQuery = useQuery({
    queryKey: ['payments', 'list'],
    queryFn: () => paymentService.getPayments()
  })

  const activeLease = (leasesQuery.data ?? []).find((l) => l.agreement_status === 'Active') ?? leasesQuery.data?.[0]
  const payments = paymentsQuery.data ?? []
  const pendingPayments = payments.filter(
    (p) => p.status.toLowerCase() === 'pending' || p.status.toLowerCase() === 'overdue'
  )
  const nextDue = pendingPayments[0]

  const initiateMutation = useMutation({
    mutationFn: (paymentId?: number) => paymentService.initiatePayment(paymentId, selectedMethod),
    onSuccess: (data) => {
      setInitiated(data)
      setVerifiedResult(null)
      setError(null)
    },
    onError: (err) => setError(extractApiErrorMessage(err))
  })

  const verifyMutation = useMutation({
    mutationFn: () =>
      paymentService.verifyPayment(initiated!.paymentId, initiated!.orderId, initiated!.paymentMethod),
    onSuccess: (data) => {
      setVerifiedResult(data)
      setInitiated(null)
      setError(null)
      void queryClient.invalidateQueries({ queryKey: ['payments'] })
      void queryClient.invalidateQueries({ queryKey: ['tenant'] })
      void queryClient.invalidateQueries({ queryKey: ['landlord'] })
    },
    onError: (err) => setError(extractApiErrorMessage(err))
  })

  return (
    <PageContainer
      title="Pay Rent"
      subtitle="Review your active lease, initiate rent payment, and receive a backend-verified digital receipt."
      actions={
        <Link
          to="/payments"
          className="inline-flex items-center gap-2 px-4 py-2.5 rounded-xl border border-[#E5E9E8] dark:border-[#354139] bg-white dark:bg-[#1B211E] text-sm font-semibold"
        >
          <FileText className="w-4 h-4 text-[#079B68] dark:text-[#4ADE9A]" />
          Payment History
        </Link>
      }
    >
      {error && (
        <div className="mb-6">
          <ErrorBanner message={error} />
        </div>
      )}

      {verifiedResult && (
        <div className="mb-6 rounded-2xl bg-[#E8F8F1] dark:bg-[#1E3A2F] border border-[#079B68]/30 p-6">
          <div className="flex items-start justify-between gap-4 flex-wrap">
            <div className="flex items-start gap-3">
              <CheckCircle2 className="w-6 h-6 text-[#079B68] dark:text-[#4ADE9A] shrink-0 mt-0.5" />
              <div>
                <h2 className="text-lg font-bold text-[#172B2A] dark:text-[#F1F5F2]">
                  Rent Payment Verified
                </h2>
                <p className="text-sm text-[#5B6E6D] dark:text-[#B0BBB5] mt-0.5">
                  Backend confirmed status: <strong>{verifiedResult.status}</strong>
                  {verifiedResult.receipt?.transactionId
                    ? ` · Ref: ${verifiedResult.receipt.transactionId}`
                    : ''}
                </p>
              </div>
            </div>
            <Link
              to={`/payments/${verifiedResult.paymentId}/receipt`}
              className="inline-flex items-center gap-2 px-4 py-2 rounded-xl bg-[#079B68] text-white text-sm font-semibold"
            >
              <FileText className="w-4 h-4" />
              View Digital Receipt
            </Link>
          </div>
        </div>
      )}

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        <div className="lg:col-span-2 space-y-6">
          {/* Active Lease Summary */}
          {leasesQuery.isLoading ? (
            <SkeletonStatBox />
          ) : activeLease ? (
            <div className="rounded-2xl bg-white dark:bg-[#1B211E] border border-[#E5E9E8] dark:border-[#354139] p-6 shadow-card">
              <div className="flex items-start justify-between gap-4 flex-wrap">
                <div>
                  <span className="text-xs font-semibold uppercase tracking-wider text-[#079B68] dark:text-[#4ADE9A]">
                    Active Lease
                  </span>
                  <h2 className="mt-1 text-xl font-bold">{activeLease.property_title}</h2>
                  <p className="text-xs text-[#5B6E6D] dark:text-[#B0BBB5] mt-0.5">
                    {activeLease.property_address} · Landlord: {activeLease.landlord_name}
                  </p>
                </div>
                <div className="sm:text-right">
                  <p className="text-xs text-[#5B6E6D] dark:text-[#B0BBB5]">Monthly Rent</p>
                  <p className="text-2xl font-extrabold text-[#079B68] dark:text-[#4ADE9A]">
                    ₹{Number(activeLease.rent_amount).toLocaleString('en-IN')}
                  </p>
                </div>
              </div>
            </div>
          ) : null}

          {/* Payment Initiation / Verification Card */}
          {paymentsQuery.isLoading ? (
            <SkeletonStatBox />
          ) : !nextDue && !initiated ? (
            <EmptyState
              icon={CheckCircle2}
              title="No pending rent dues"
              description="All your rent payments are up to date. You can review past receipts in Payment History."
              action={
                <Link
                  to="/payments"
                  className="inline-flex items-center gap-2 px-4 py-2 rounded-xl bg-[#079B68] text-white text-sm font-semibold"
                >
                  View Payment History
                </Link>
              }
            />
          ) : (
            <div className="rounded-2xl bg-white dark:bg-[#1B211E] border border-[#E5E9E8] dark:border-[#354139] p-6 shadow-card space-y-5">
              <div className="flex items-start justify-between gap-3">
                <div>
                  <h3 className="text-lg font-bold">
                    {initiated ? 'Confirm & Verify Payment' : 'Upcoming Rent Due'}
                  </h3>
                  <p className="text-xs text-[#5B6E6D] dark:text-[#B0BBB5]">
                    {initiated
                      ? `Order Reference: ${initiated.orderId} · ${initiated.propertyTitle}`
                      : `${nextDue?.propertyDetails} · ${nextDue?.dateOrDue}`}
                  </p>
                </div>
                <span className="text-xl font-extrabold text-[#079B68] dark:text-[#4ADE9A]">
                  {initiated ? initiated.formattedAmount : nextDue?.amount}
                </span>
              </div>

              {!initiated ? (
                <>
                  <div>
                    <label className="block text-xs font-semibold mb-2">Select Payment Method</label>
                    <div className="grid grid-cols-1 sm:grid-cols-2 gap-2.5">
                      {PAYMENT_METHODS.map((method) => (
                        <button
                          key={method}
                          type="button"
                          onClick={() => setSelectedMethod(method)}
                          className={`p-3 rounded-xl border text-left text-xs font-semibold transition-colors ${
                            selectedMethod === method
                              ? 'border-[#079B68] bg-[#E8F8F1] text-[#057A52] dark:border-[#4ADE9A] dark:bg-[#1E3A2F] dark:text-[#4ADE9A]'
                              : 'border-[#E5E9E8] dark:border-[#354139] bg-[#F5F8F6] dark:bg-[#242C27]'
                          }`}
                        >
                          {method}
                        </button>
                      ))}
                    </div>
                  </div>

                  <button
                    type="button"
                    disabled={initiateMutation.isPending}
                    onClick={() => initiateMutation.mutate(Number(nextDue?.id))}
                    className="w-full inline-flex items-center justify-center gap-2 py-3 rounded-xl bg-[#079B68] hover:bg-[#057A52] text-white text-sm font-semibold disabled:opacity-60"
                  >
                    {initiateMutation.isPending ? (
                      <Loader2 className="w-4 h-4 animate-spin" />
                    ) : (
                      <CreditCard className="w-4 h-4" />
                    )}
                    {initiateMutation.isPending ? 'Initiating...' : `Proceed to Pay ${nextDue?.amount}`}
                  </button>
                </>
              ) : (
                <div className="space-y-4">
                  <div className="p-3.5 rounded-xl bg-amber-50 dark:bg-amber-950/30 border border-amber-200 dark:border-amber-800/50 flex items-start gap-2.5 text-xs text-amber-900 dark:text-amber-200">
                    <Info className="w-4 h-4 shrink-0 mt-0.5" />
                    <span>
                      <strong>Backend Sandbox Verification Mode:</strong> Your PHP backend is configured in{' '}
                      <code>{initiated.mode}</code> mode. Confirming will verify the transaction server-side in MySQL and generate an official receipt.
                    </span>
                  </div>

                  <div className="flex gap-3">
                    <button
                      type="button"
                      disabled={verifyMutation.isPending}
                      onClick={() => setInitiated(null)}
                      className="flex-1 py-2.5 rounded-xl border border-[#E5E9E8] dark:border-[#354139] text-sm font-semibold"
                    >
                      Cancel
                    </button>
                    <button
                      type="button"
                      disabled={verifyMutation.isPending}
                      onClick={() => verifyMutation.mutate()}
                      className="flex-1 inline-flex items-center justify-center gap-2 py-2.5 rounded-xl bg-[#079B68] hover:bg-[#057A52] text-white text-sm font-semibold disabled:opacity-60"
                    >
                      {verifyMutation.isPending ? (
                        <Loader2 className="w-4 h-4 animate-spin" />
                      ) : (
                        <ShieldCheck className="w-4 h-4" />
                      )}
                      {verifyMutation.isPending ? 'Verifying...' : 'Confirm & Verify Payment'}
                    </button>
                  </div>
                </div>
              )}
            </div>
          )}
        </div>

        {/* Right: Recent Payments */}
        <div className="rounded-2xl bg-white dark:bg-[#1B211E] border border-[#E5E9E8] dark:border-[#354139] p-6 shadow-card">
          <h3 className="text-base font-bold mb-4">Recent Payments</h3>
          {payments.length === 0 ? (
            <p className="text-xs text-[#5B6E6D] dark:text-[#B0BBB5]">No payment records yet.</p>
          ) : (
            <div className="space-y-3">
              {payments.slice(0, 5).map((p) => (
                <div key={p.id} className="p-3 rounded-xl bg-[#F5F8F6] dark:bg-[#242C27] flex items-center justify-between text-xs">
                  <div>
                    <p className="font-bold text-sm">{p.amount}</p>
                    <p className="text-[#5B6E6D] dark:text-[#B0BBB5]">{p.dateOrDue}</p>
                  </div>
                  {p.status === 'Paid' ? (
                    <Link
                      to={`/payments/${p.id}/receipt`}
                      className="font-semibold text-[#079B68] dark:text-[#4ADE9A] hover:underline"
                    >
                      Receipt →
                    </Link>
                  ) : (
                    <span className="px-2 py-0.5 rounded-full bg-amber-100 text-amber-800 font-semibold">
                      {p.status}
                    </span>
                  )}
                </div>
              ))}
            </div>
          )}
        </div>
      </div>
    </PageContainer>
  )
}
