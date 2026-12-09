import { useState } from 'react'
import { useMutation, useQueryClient } from '@tanstack/react-query'
import { CheckCircle2, KeyRound, Loader2 } from 'lucide-react'
import { tenantService } from '../../services/tenantService'
import { extractApiErrorMessage } from '../../services/apiClient'
import { ErrorBanner } from '../common/ErrorBanner'
import type { VerifiedInvitation } from '../../types/api'

interface JoinPropertyModalProps {
  open: boolean
  onClose: () => void
}

export function JoinPropertyModal({ open, onClose }: JoinPropertyModalProps) {
  const queryClient = useQueryClient()
  const [code, setCode] = useState('')
  const [verified, setVerified] = useState<VerifiedInvitation | null>(null)
  const [error, setError] = useState<string | null>(null)
  const [assignedSuccess, setAssignedSuccess] = useState<string | null>(null)

  const verifyMutation = useMutation({
    mutationFn: () => tenantService.verifyInvitation(code),
    onSuccess: (data) => {
      setVerified(data)
      setError(null)
    },
    onError: (err) => {
      setVerified(null)
      setError(extractApiErrorMessage(err))
    }
  })

  const assignMutation = useMutation({
    mutationFn: () => tenantService.assignTenant(verified!.invitationCode),
    onSuccess: () => {
      void queryClient.invalidateQueries({ queryKey: ['tenant'] })
      setAssignedSuccess(`You have joined ${verified?.propertyTitle ?? 'the property'}!`)
      setCode('')
      setVerified(null)
      setError(null)
    },
    onError: (err) => setError(extractApiErrorMessage(err))
  })

  if (!open) return null

  return (
    <div className="fixed inset-0 z-50 bg-black/50 flex items-center justify-center p-4">
      <div className="max-w-md w-full rounded-2xl bg-white dark:bg-[#1B211E] border border-[#E5E9E8] dark:border-[#354139] p-6 shadow-xl">
        <div className="flex items-center gap-2.5">
          <div className="w-9 h-9 rounded-xl bg-[#E8F8F1] dark:bg-[#1E3A2F] text-[#079B68] dark:text-[#4ADE9A] flex items-center justify-center">
            <KeyRound className="w-4 h-4" />
          </div>
          <div>
            <h2 className="text-lg font-bold">Join Property via Invitation</h2>
            <p className="text-xs text-[#5B6E6D] dark:text-[#B0BBB5]">Enter the code shared by your landlord.</p>
          </div>
        </div>

        {assignedSuccess && (
          <div className="mt-4 p-4 rounded-xl bg-[#E8F8F1] dark:bg-[#1E3A2F] border border-[#079B68]/40 flex items-center gap-2 text-xs font-semibold text-[#057A52] dark:text-[#4ADE9A]">
            <CheckCircle2 className="w-4 h-4 shrink-0" />
            <span>{assignedSuccess}</span>
          </div>
        )}

        {error && (
          <div className="mt-4">
            <ErrorBanner message={error} />
          </div>
        )}

        <div className="mt-4 flex gap-2">
          <input
            type="text"
            value={code}
            onChange={(e) => {
              setCode(e.target.value.toUpperCase())
              setVerified(null)
            }}
            placeholder="e.g. RM-A1B2C3"
            className="flex-1 px-3.5 py-2.5 rounded-xl border border-[#E5E9E8] dark:border-[#354139] bg-[#F5F8F6] dark:bg-[#242C27] text-sm font-mono uppercase"
          />
          <button
            type="button"
            disabled={!code.trim() || verifyMutation.isPending}
            onClick={() => verifyMutation.mutate()}
            className="px-4 py-2.5 rounded-xl bg-[#079B68] hover:bg-[#057A52] text-white text-xs font-semibold disabled:opacity-50"
          >
            {verifyMutation.isPending ? 'Checking...' : 'Verify'}
          </button>
        </div>

        {verified && (
          <div className="mt-4 p-4 rounded-xl bg-[#E8F8F1] dark:bg-[#1E3A2F]/60 border border-[#079B68]/30 space-y-1.5">
            <div className="flex items-center gap-1.5 text-xs font-bold text-[#057A52] dark:text-[#4ADE9A]">
              <CheckCircle2 className="w-4 h-4" />
              Valid Property Invitation
            </div>
            <p className="text-sm font-bold text-[#172B2A] dark:text-[#F1F5F2]">{verified.propertyTitle}</p>
            <p className="text-xs text-[#5B6E6D] dark:text-[#B0BBB5]">
              {verified.propertyAddress}, {verified.propertyCity}
            </p>
            <p className="text-xs text-[#5B6E6D] dark:text-[#B0BBB5]">
              Landlord: <strong>{verified.landlordName}</strong> · Rent:{' '}
              <strong>₹{verified.monthlyRent.toLocaleString('en-IN')}/mo</strong>
            </p>
          </div>
        )}

        <div className="mt-6 flex justify-end gap-2.5">
          <button
            type="button"
            onClick={() => {
              setAssignedSuccess(null)
              setError(null)
              onClose()
            }}
            className="px-4 py-2 rounded-xl border border-[#E5E9E8] dark:border-[#354139] text-sm font-semibold"
          >
            {assignedSuccess ? 'Done' : 'Cancel'}
          </button>
          {verified && (
            <button
              type="button"
              disabled={assignMutation.isPending}
              onClick={() => assignMutation.mutate()}
              className="inline-flex items-center gap-2 px-4 py-2 rounded-xl bg-[#079B68] hover:bg-[#057A52] text-white text-sm font-semibold disabled:opacity-60"
            >
              {assignMutation.isPending && <Loader2 className="w-4 h-4 animate-spin" />}
              Confirm &amp; Join Property
            </button>
          )}
        </div>
      </div>
    </div>
  )
}
