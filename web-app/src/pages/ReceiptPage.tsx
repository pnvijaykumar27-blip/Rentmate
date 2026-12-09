import { useQuery } from '@tanstack/react-query'
import { Link, useParams } from 'react-router-dom'
import { ArrowLeft, CheckCircle2, Printer } from 'lucide-react'
import { paymentService } from '../services/paymentService'
import { extractApiErrorMessage } from '../services/apiClient'
import { PageContainer } from '../components/common/PageContainer'
import { LoadingSpinner } from '../components/common/LoadingSpinner'
import { ErrorBanner } from '../components/common/ErrorBanner'

export function ReceiptPage() {
  const { id } = useParams<{ id: string }>()

  const receiptQuery = useQuery({
    queryKey: ['payments', 'receipt', id],
    queryFn: () => paymentService.getReceipt(id!),
    enabled: Boolean(id)
  })

  if (receiptQuery.isLoading) {
    return (
      <PageContainer>
        <LoadingSpinner label="Loading verified digital receipt..." />
      </PageContainer>
    )
  }

  if (receiptQuery.isError || !receiptQuery.data) {
    return (
      <PageContainer>
        <ErrorBanner
          message={extractApiErrorMessage(receiptQuery.error, 'Receipt not found.')}
          onRetry={() => void receiptQuery.refetch()}
        />
      </PageContainer>
    )
  }

  const r = receiptQuery.data

  return (
    <PageContainer
      title="Digital Rent Receipt"
      subtitle={`Official receipt #${r.receiptNumber}`}
      actions={
        <div className="flex items-center gap-2.5 print:hidden">
          <Link
            to="/payments"
            className="inline-flex items-center gap-1.5 px-3.5 py-2 rounded-xl border border-[#E5E9E8] dark:border-[#354139] text-sm font-semibold"
          >
            <ArrowLeft className="w-4 h-4" />
            Back
          </Link>
          <button
            type="button"
            onClick={() => window.print()}
            className="inline-flex items-center gap-2 px-4 py-2 rounded-xl bg-[#079B68] hover:bg-[#057A52] text-white text-sm font-semibold"
          >
            <Printer className="w-4 h-4" />
            Print / Save PDF
          </button>
        </div>
      }
    >
      <div className="max-w-2xl mx-auto rounded-2xl bg-white dark:bg-[#1B211E] border border-[#E5E9E8] dark:border-[#354139] p-6 sm:p-8 shadow-card">
        <div className="flex items-start justify-between gap-4 pb-6 border-b border-[#E5E9E8] dark:border-[#354139]">
          <div>
            <div className="inline-flex items-center gap-1.5 px-2.5 py-1 rounded-full text-xs font-semibold bg-[#E8F8F1] text-[#057A52] dark:bg-[#1E3A2F] dark:text-[#4ADE9A]">
              <CheckCircle2 className="w-3.5 h-3.5" />
              Payment Verified
            </div>
            <h2 className="mt-3 text-xl font-extrabold text-[#172B2A] dark:text-[#F1F5F2]">
              RentMate AI — Rent Receipt
            </h2>
            <p className="text-xs text-[#5B6E6D] dark:text-[#B0BBB5] mt-0.5">
              Receipt No: <span className="font-mono font-semibold">{r.receiptNumber}</span>
            </p>
          </div>
          <div className="text-right">
            <p className="text-xs text-[#5B6E6D] dark:text-[#B0BBB5]">Amount Paid</p>
            <p className="text-2xl font-extrabold text-[#079B68] dark:text-[#4ADE9A]">{r.amount}</p>
            <p className="text-xs text-[#5B6E6D] dark:text-[#B0BBB5] mt-1">Issued {r.issueDate}</p>
          </div>
        </div>

        <div className="mt-6 grid grid-cols-1 sm:grid-cols-2 gap-4 text-sm">
          <div className="p-3.5 rounded-xl bg-[#F5F8F6] dark:bg-[#242C27]">
            <p className="text-xs text-[#5B6E6D] dark:text-[#B0BBB5]">Tenant Name</p>
            <p className="mt-0.5 font-semibold">{r.tenantName}</p>
          </div>
          <div className="p-3.5 rounded-xl bg-[#F5F8F6] dark:bg-[#242C27]">
            <p className="text-xs text-[#5B6E6D] dark:text-[#B0BBB5]">Landlord Name</p>
            <p className="mt-0.5 font-semibold">{r.landlordName}</p>
          </div>
          <div className="p-3.5 rounded-xl bg-[#F5F8F6] dark:bg-[#242C27] sm:col-span-2">
            <p className="text-xs text-[#5B6E6D] dark:text-[#B0BBB5]">Property Details</p>
            <p className="mt-0.5 font-semibold">{r.propertyDetails}</p>
          </div>
          <div className="p-3.5 rounded-xl bg-[#F5F8F6] dark:bg-[#242C27]">
            <p className="text-xs text-[#5B6E6D] dark:text-[#B0BBB5]">Payment Method</p>
            <p className="mt-0.5 font-semibold">{r.paymentMethod}</p>
          </div>
          <div className="p-3.5 rounded-xl bg-[#F5F8F6] dark:bg-[#242C27]">
            <p className="text-xs text-[#5B6E6D] dark:text-[#B0BBB5]">Transaction Reference</p>
            <p className="mt-0.5 font-mono text-xs font-semibold break-all">{r.transactionId}</p>
          </div>
        </div>

        {r.notes && (
          <p className="mt-6 pt-4 border-t border-[#E5E9E8] dark:border-[#354139] text-xs text-[#5B6E6D] dark:text-[#B0BBB5]">
            {r.notes}
          </p>
        )}
      </div>
    </PageContainer>
  )
}
