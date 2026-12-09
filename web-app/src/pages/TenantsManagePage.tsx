import { useState, type FormEvent } from 'react'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { Link } from 'react-router-dom'
import {
  Check,
  Copy,
  Edit3,
  KeyRound,
  Loader2,
  Mail,
  Phone,
  Plus,
  Search,
  Trash2,
  UserPlus,
  Users
} from 'lucide-react'
import { tenantService } from '../services/tenantService'
import { propertyService } from '../services/propertyService'
import { extractApiErrorMessage } from '../services/apiClient'
import { resolveBackendAssetUrl } from '../config/env'
import { useDebounce } from '../hooks/useDebounce'
import { PageContainer } from '../components/common/PageContainer'
import { ErrorBanner } from '../components/common/ErrorBanner'
import { EmptyState } from '../components/common/EmptyState'
import { SkeletonStatBox } from '../components/common/SkeletonCard'
import type { GeneratedInvitation, TenantItem } from '../types/api'

export function TenantsManagePage() {
  const queryClient = useQueryClient()

  const [searchInput, setSearchInput] = useState('')
  const debouncedSearch = useDebounce(searchInput, 300)
  const [statusFilter, setStatusFilter] = useState('All')
  const [actionError, setActionError] = useState<string | null>(null)

  // Modals
  const [showAddModal, setShowAddModal] = useState(false)
  const [editingTenant, setEditingTenant] = useState<TenantItem | null>(null)
  const [deletingTenant, setDeletingTenant] = useState<TenantItem | null>(null)
  const [showInviteModal, setShowInviteModal] = useState(false)

  // Add Tenant Form
  const [addName, setAddName] = useState('')
  const [addEmail, setAddEmail] = useState('')
  const [addPhone, setAddPhone] = useState('')
  const [addPropertyId, setAddPropertyId] = useState('')
  const [addRent, setAddRent] = useState('')
  const [addDeposit, setAddDeposit] = useState('0')
  const [addMoveIn, setAddMoveIn] = useState(() => new Date().toISOString().slice(0, 10))

  // Edit Tenant Form
  const [editName, setEditName] = useState('')
  const [editEmail, setEditEmail] = useState('')
  const [editPhone, setEditPhone] = useState('')
  const [editRent, setEditRent] = useState('')

  // Invitation Form
  const [invitePropertyId, setInvitePropertyId] = useState('')
  const [generatedInvite, setGeneratedInvite] = useState<GeneratedInvitation | null>(null)
  const [copiedCode, setCopiedCode] = useState(false)

  const tenantsQuery = useQuery({
    queryKey: ['tenants', 'list', debouncedSearch, statusFilter],
    queryFn: () => tenantService.getTenants(debouncedSearch, statusFilter)
  })

  const myPropsQuery = useQuery({
    queryKey: ['properties', 'my-vacant'],
    queryFn: () => propertyService.getProperties({ my_properties: 1, status: 'Vacant', limit: 50, page: 1 }),
    enabled: showAddModal || showInviteModal
  })

  const addMutation = useMutation({
    mutationFn: () =>
      tenantService.addTenant({
        name: addName.trim(),
        email: addEmail.trim(),
        phone: addPhone.replace(/\D/g, '').slice(0, 10),
        property_id: Number(addPropertyId),
        monthly_rent: Number(addRent),
        security_deposit: Number(addDeposit || 0),
        move_in_date: addMoveIn
      }),
    onSuccess: () => {
      setShowAddModal(false)
      setAddName('')
      setAddEmail('')
      setAddPhone('')
      setAddPropertyId('')
      setAddRent('')
      setActionError(null)
      void queryClient.invalidateQueries({ queryKey: ['tenants'] })
      void queryClient.invalidateQueries({ queryKey: ['landlord'] })
      void queryClient.invalidateQueries({ queryKey: ['properties'] })
    },
    onError: (err) => setActionError(extractApiErrorMessage(err))
  })

  const updateMutation = useMutation({
    mutationFn: () =>
      tenantService.updateTenant({
        lease_id: Number(editingTenant!.leaseId),
        tenant_id: Number(editingTenant!.id),
        name: editName.trim(),
        email: editEmail.trim(),
        phone: editPhone.replace(/\D/g, '').slice(0, 10),
        monthly_rent: Number(editRent)
      }),
    onSuccess: () => {
      setEditingTenant(null)
      setActionError(null)
      void queryClient.invalidateQueries({ queryKey: ['tenants'] })
    },
    onError: (err) => setActionError(extractApiErrorMessage(err))
  })

  const deleteMutation = useMutation({
    mutationFn: (t: TenantItem) => tenantService.deleteTenant(t.leaseId, t.id),
    onSuccess: () => {
      setDeletingTenant(null)
      setActionError(null)
      void queryClient.invalidateQueries({ queryKey: ['tenants'] })
      void queryClient.invalidateQueries({ queryKey: ['landlord'] })
      void queryClient.invalidateQueries({ queryKey: ['properties'] })
    },
    onError: (err) => setActionError(extractApiErrorMessage(err))
  })

  const inviteMutation = useMutation({
    mutationFn: () => tenantService.generateInvitation(Number(invitePropertyId)),
    onSuccess: (data) => {
      setGeneratedInvite(data)
      setCopiedCode(false)
      setActionError(null)
    },
    onError: (err) => setActionError(extractApiErrorMessage(err))
  })

  const openEditModal = (t: TenantItem) => {
    setEditingTenant(t)
    setEditName(t.name)
    setEditEmail(t.email)
    setEditPhone(t.phone)
    setEditRent(String(t.monthlyRent))
    setActionError(null)
  }

  const handleCopyCode = async (code: string) => {
    try {
      await navigator.clipboard.writeText(code)
      setCopiedCode(true)
      setTimeout(() => setCopiedCode(false), 2000)
    } catch {
      // Clipboard fallback ignored
    }
  }

  const handleAddSubmit = (e: FormEvent) => {
    e.preventDefault()
    if (addMutation.isPending) return
    addMutation.mutate()
  }

  const handleEditSubmit = (e: FormEvent) => {
    e.preventDefault()
    if (updateMutation.isPending) return
    updateMutation.mutate()
  }

  const summary = tenantsQuery.data?.summary
  const tenants = tenantsQuery.data?.tenants ?? []
  const vacantProperties = myPropsQuery.data?.properties ?? []

  return (
    <PageContainer
      title="Manage Tenants"
      subtitle="View active tenants, manage leases, and generate property invitation codes."
      actions={
        <div className="flex flex-wrap items-center gap-2.5">
          <button
            type="button"
            onClick={() => {
              setGeneratedInvite(null)
              setInvitePropertyId('')
              setActionError(null)
              setShowInviteModal(true)
            }}
            className="inline-flex items-center gap-2 px-4 py-2.5 rounded-xl border border-[#E5E9E8] dark:border-[#354139] bg-white dark:bg-[#1B211E] text-sm font-semibold hover:bg-[#F5F8F6] dark:hover:bg-[#242C27]"
          >
            <KeyRound className="w-4 h-4 text-[#079B68] dark:text-[#4ADE9A]" />
            Generate Invite Code
          </button>
          <button
            type="button"
            onClick={() => {
              setActionError(null)
              setShowAddModal(true)
            }}
            className="inline-flex items-center gap-2 px-4 py-2.5 rounded-xl bg-[#079B68] hover:bg-[#057A52] text-white text-sm font-semibold"
          >
            <UserPlus className="w-4 h-4" />
            Add Tenant
          </button>
        </div>
      }
    >
      {/* Summary Strip */}
      {summary && (
        <div className="grid grid-cols-2 lg:grid-cols-4 gap-4 mb-6">
          {[
            { label: 'Active Tenants', val: summary.totalActive, color: 'text-[#172B2A] dark:text-[#F1F5F2]' },
            { label: 'Paid', val: summary.paidCount, color: 'text-[#079B68] dark:text-[#4ADE9A]' },
            { label: 'Pending', val: summary.pendingCount, color: 'text-amber-600 dark:text-amber-400' },
            { label: 'Overdue', val: summary.overdueCount, color: 'text-red-600 dark:text-[#F87171]' }
          ].map((s) => (
            <div
              key={s.label}
              className="rounded-2xl bg-white dark:bg-[#1B211E] border border-[#E5E9E8] dark:border-[#354139] p-4 shadow-card"
            >
              <p className="text-xs font-medium text-[#5B6E6D] dark:text-[#B0BBB5]">{s.label}</p>
              <p className={`mt-1 text-2xl font-extrabold ${s.color}`}>{s.val}</p>
            </div>
          ))}
        </div>
      )}

      {/* Search & Status Filter */}
      <div className="rounded-2xl bg-white dark:bg-[#1B211E] border border-[#E5E9E8] dark:border-[#354139] p-4 shadow-card mb-6 flex flex-col sm:flex-row gap-3">
        <div className="relative flex-1">
          <Search className="w-4 h-4 text-[#5B6E6D] absolute left-3.5 top-1/2 -translate-y-1/2" />
          <input
            type="text"
            value={searchInput}
            onChange={(e) => setSearchInput(e.target.value)}
            placeholder="Search tenants by name, email, phone, or property..."
            className="w-full pl-10 pr-4 py-2.5 rounded-xl border border-[#E5E9E8] dark:border-[#354139] bg-[#F5F8F6] dark:bg-[#242C27] text-sm"
          />
        </div>
        <div className="flex items-center gap-2 overflow-x-auto">
          {['All', 'Paid', 'Pending', 'Overdue'].map((st) => (
            <button
              key={st}
              type="button"
              onClick={() => setStatusFilter(st)}
              className={`px-3.5 py-2 rounded-xl text-xs font-semibold transition-colors ${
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

      {actionError && (
        <div className="mb-4">
          <ErrorBanner message={actionError} />
        </div>
      )}

      {tenantsQuery.isError && (
        <div className="mb-6">
          <ErrorBanner
            message={extractApiErrorMessage(tenantsQuery.error)}
            onRetry={() => void tenantsQuery.refetch()}
          />
        </div>
      )}

      {tenantsQuery.isLoading ? (
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-5">
          <SkeletonStatBox />
          <SkeletonStatBox />
          <SkeletonStatBox />
        </div>
      ) : tenants.length === 0 ? (
        <EmptyState
          icon={Users}
          title="No tenants found"
          description="Add a tenant directly or generate an invitation code for a vacant property."
          action={
            <button
              type="button"
              onClick={() => setShowAddModal(true)}
              className="inline-flex items-center gap-2 px-4 py-2 rounded-xl bg-[#079B68] text-white text-sm font-semibold"
            >
              <Plus className="w-4 h-4" />
              Add Tenant
            </button>
          }
        />
      ) : (
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-5">
          {tenants.map((t) => {
            const avatar = resolveBackendAssetUrl(t.profileImage)
            return (
              <div
                key={`${t.id}-${t.leaseId}`}
                className="rounded-2xl bg-white dark:bg-[#1B211E] border border-[#E5E9E8] dark:border-[#354139] p-5 shadow-card flex flex-col justify-between"
              >
                <div>
                  <div className="flex items-start justify-between gap-3">
                    <div className="flex items-center gap-3">
                      {avatar ? (
                        <img src={avatar} alt={t.name} className="w-11 h-11 rounded-xl object-cover" />
                      ) : (
                        <div className="w-11 h-11 rounded-xl bg-[#E8F8F1] dark:bg-[#1E3A2F] text-[#057A52] dark:text-[#4ADE9A] font-bold text-sm flex items-center justify-center">
                          {t.initials}
                        </div>
                      )}
                      <div>
                        <Link
                          to={`/tenants/${t.id}?leaseId=${t.leaseId}`}
                          className="text-base font-bold text-[#172B2A] dark:text-[#F1F5F2] hover:text-[#079B68] dark:hover:text-[#4ADE9A]"
                        >
                          {t.name}
                        </Link>
                        <p className="text-xs text-[#5B6E6D] dark:text-[#B0BBB5]">{t.propertyDetails}</p>
                      </div>
                    </div>

                    <span
                      className={`px-2.5 py-1 rounded-full text-xs font-semibold ${
                        t.status === 'Paid'
                          ? 'bg-emerald-100 text-emerald-800 dark:bg-emerald-950 dark:text-emerald-300'
                          : t.status === 'Overdue'
                          ? 'bg-red-100 text-red-800 dark:bg-red-950 dark:text-red-300'
                          : 'bg-amber-100 text-amber-800 dark:bg-amber-950 dark:text-amber-300'
                      }`}
                    >
                      {t.status}
                    </span>
                  </div>

                  <div className="mt-4 space-y-1.5 text-xs text-[#5B6E6D] dark:text-[#B0BBB5]">
                    <p className="flex items-center gap-2">
                      <Phone className="w-3.5 h-3.5 text-[#079B68] dark:text-[#4ADE9A]" />
                      {t.phone || 'N/A'}
                    </p>
                    <p className="flex items-center gap-2 truncate">
                      <Mail className="w-3.5 h-3.5 text-[#079B68] dark:text-[#4ADE9A]" />
                      {t.email}
                    </p>
                  </div>
                </div>

                <div className="mt-4 pt-3 border-t border-[#E5E9E8] dark:border-[#354139] flex items-center justify-between gap-2">
                  <div>
                    <p className="text-sm font-extrabold text-[#079B68] dark:text-[#4ADE9A]">
                      ₹{t.monthlyRent.toLocaleString('en-IN')}/mo
                    </p>
                    <p className="text-[11px] text-[#5B6E6D] dark:text-[#B0BBB5]">Ends {t.leaseEnds}</p>
                  </div>

                  <div className="flex items-center gap-1.5">
                    <Link
                      to={`/tenants/${t.id}?leaseId=${t.leaseId}`}
                      className="px-2.5 py-1.5 rounded-lg bg-[#F5F8F6] dark:bg-[#242C27] text-xs font-semibold hover:text-[#079B68]"
                    >
                      Details
                    </Link>
                    <button
                      type="button"
                      onClick={() => openEditModal(t)}
                      title="Edit Tenant"
                      className="p-1.5 rounded-lg border border-[#E5E9E8] dark:border-[#354139] text-[#5B6E6D] hover:text-[#079B68]"
                    >
                      <Edit3 className="w-3.5 h-3.5" />
                    </button>
                    <button
                      type="button"
                      onClick={() => setDeletingTenant(t)}
                      title="Remove Tenant"
                      className="p-1.5 rounded-lg border border-[#E5E9E8] dark:border-[#354139] text-red-600 hover:bg-red-50 dark:hover:bg-[#451A1A]/40"
                    >
                      <Trash2 className="w-3.5 h-3.5" />
                    </button>
                  </div>
                </div>
              </div>
            )
          })}
        </div>
      )}

      {/* Add Tenant Modal */}
      {showAddModal && (
        <div className="fixed inset-0 z-50 bg-black/50 flex items-center justify-center p-4">
          <div className="max-w-lg w-full rounded-2xl bg-white dark:bg-[#1B211E] border border-[#E5E9E8] dark:border-[#354139] p-6 shadow-xl max-h-[90vh] overflow-y-auto">
            <h2 className="text-lg font-bold">Add &amp; Assign Tenant</h2>
            <form onSubmit={handleAddSubmit} className="mt-4 space-y-3.5">
              <div>
                <label className="block text-xs font-semibold mb-1">Vacant Property *</label>
                <select
                  required
                  value={addPropertyId}
                  onChange={(e) => {
                    const pid = e.target.value
                    setAddPropertyId(pid)
                    const chosen = vacantProperties.find((p) => p.id === pid)
                    if (chosen) {
                      setAddRent(String(chosen.rawRent))
                      setAddDeposit(String(chosen.depositAmount || 0))
                    }
                  }}
                  className="w-full px-3.5 py-2.5 rounded-xl border border-[#E5E9E8] dark:border-[#354139] bg-[#F5F8F6] dark:bg-[#242C27] text-sm"
                >
                  <option value="">Select a vacant property</option>
                  {vacantProperties.map((p) => (
                    <option key={p.id} value={p.id}>
                      {p.name} ({p.city}) — {p.rentAmount}
                    </option>
                  ))}
                </select>
              </div>
              <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
                <div>
                  <label className="block text-xs font-semibold mb-1">Full Name *</label>
                  <input
                    type="text"
                    required
                    value={addName}
                    onChange={(e) => setAddName(e.target.value)}
                    className="w-full px-3.5 py-2 rounded-xl border border-[#E5E9E8] dark:border-[#354139] bg-[#F5F8F6] dark:bg-[#242C27] text-sm"
                  />
                </div>
                <div>
                  <label className="block text-xs font-semibold mb-1">Mobile (10 digits) *</label>
                  <input
                    type="tel"
                    required
                    maxLength={10}
                    value={addPhone}
                    onChange={(e) => setAddPhone(e.target.value.replace(/\D/g, '').slice(0, 10))}
                    className="w-full px-3.5 py-2 rounded-xl border border-[#E5E9E8] dark:border-[#354139] bg-[#F5F8F6] dark:bg-[#242C27] text-sm"
                  />
                </div>
              </div>
              <div>
                <label className="block text-xs font-semibold mb-1">Email *</label>
                <input
                  type="email"
                  required
                  value={addEmail}
                  onChange={(e) => setAddEmail(e.target.value)}
                  className="w-full px-3.5 py-2 rounded-xl border border-[#E5E9E8] dark:border-[#354139] bg-[#F5F8F6] dark:bg-[#242C27] text-sm"
                />
              </div>
              <div className="grid grid-cols-3 gap-3">
                <div>
                  <label className="block text-xs font-semibold mb-1">Rent (₹) *</label>
                  <input
                    type="number"
                    required
                    min="1"
                    value={addRent}
                    onChange={(e) => setAddRent(e.target.value)}
                    className="w-full px-3 py-2 rounded-xl border border-[#E5E9E8] dark:border-[#354139] bg-[#F5F8F6] dark:bg-[#242C27] text-sm"
                  />
                </div>
                <div>
                  <label className="block text-xs font-semibold mb-1">Deposit (₹)</label>
                  <input
                    type="number"
                    min="0"
                    value={addDeposit}
                    onChange={(e) => setAddDeposit(e.target.value)}
                    className="w-full px-3 py-2 rounded-xl border border-[#E5E9E8] dark:border-[#354139] bg-[#F5F8F6] dark:bg-[#242C27] text-sm"
                  />
                </div>
                <div>
                  <label className="block text-xs font-semibold mb-1">Move-in Date</label>
                  <input
                    type="date"
                    value={addMoveIn}
                    onChange={(e) => setAddMoveIn(e.target.value)}
                    className="w-full px-3 py-2 rounded-xl border border-[#E5E9E8] dark:border-[#354139] bg-[#F5F8F6] dark:bg-[#242C27] text-xs"
                  />
                </div>
              </div>
              <div className="pt-3 flex justify-end gap-2.5">
                <button
                  type="button"
                  onClick={() => setShowAddModal(false)}
                  className="px-4 py-2 rounded-xl border border-[#E5E9E8] dark:border-[#354139] text-sm font-semibold"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  disabled={addMutation.isPending}
                  className="inline-flex items-center gap-2 px-5 py-2 rounded-xl bg-[#079B68] text-white text-sm font-semibold disabled:opacity-60"
                >
                  {addMutation.isPending && <Loader2 className="w-4 h-4 animate-spin" />}
                  Assign Tenant
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* Edit Tenant Modal */}
      {editingTenant && (
        <div className="fixed inset-0 z-50 bg-black/50 flex items-center justify-center p-4">
          <div className="max-w-md w-full rounded-2xl bg-white dark:bg-[#1B211E] border border-[#E5E9E8] dark:border-[#354139] p-6 shadow-xl">
            <h2 className="text-lg font-bold">Edit Tenant Details</h2>
            <form onSubmit={handleEditSubmit} className="mt-4 space-y-3.5">
              <div>
                <label className="block text-xs font-semibold mb-1">Full Name</label>
                <input
                  type="text"
                  required
                  value={editName}
                  onChange={(e) => setEditName(e.target.value)}
                  className="w-full px-3.5 py-2 rounded-xl border border-[#E5E9E8] dark:border-[#354139] bg-[#F5F8F6] dark:bg-[#242C27] text-sm"
                />
              </div>
              <div>
                <label className="block text-xs font-semibold mb-1">Email</label>
                <input
                  type="email"
                  required
                  value={editEmail}
                  onChange={(e) => setEditEmail(e.target.value)}
                  className="w-full px-3.5 py-2 rounded-xl border border-[#E5E9E8] dark:border-[#354139] bg-[#F5F8F6] dark:bg-[#242C27] text-sm"
                />
              </div>
              <div>
                <label className="block text-xs font-semibold mb-1">Phone</label>
                <input
                  type="tel"
                  required
                  maxLength={10}
                  value={editPhone}
                  onChange={(e) => setEditPhone(e.target.value.replace(/\D/g, '').slice(0, 10))}
                  className="w-full px-3.5 py-2 rounded-xl border border-[#E5E9E8] dark:border-[#354139] bg-[#F5F8F6] dark:bg-[#242C27] text-sm"
                />
              </div>
              <div>
                <label className="block text-xs font-semibold mb-1">Monthly Rent (₹)</label>
                <input
                  type="number"
                  required
                  min="1"
                  value={editRent}
                  onChange={(e) => setEditRent(e.target.value)}
                  className="w-full px-3.5 py-2 rounded-xl border border-[#E5E9E8] dark:border-[#354139] bg-[#F5F8F6] dark:bg-[#242C27] text-sm"
                />
              </div>
              <div className="pt-3 flex justify-end gap-2.5">
                <button
                  type="button"
                  onClick={() => setEditingTenant(null)}
                  className="px-4 py-2 rounded-xl border border-[#E5E9E8] dark:border-[#354139] text-sm font-semibold"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  disabled={updateMutation.isPending}
                  className="px-5 py-2 rounded-xl bg-[#079B68] text-white text-sm font-semibold disabled:opacity-60"
                >
                  {updateMutation.isPending ? 'Saving...' : 'Save Changes'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* Delete Tenant Confirmation Modal */}
      {deletingTenant && (
        <div className="fixed inset-0 z-50 bg-black/50 flex items-center justify-center p-4">
          <div className="max-w-md w-full rounded-2xl bg-white dark:bg-[#1B211E] border border-[#E5E9E8] dark:border-[#354139] p-6 shadow-xl">
            <h3 className="text-lg font-bold">Remove Tenant Assignment?</h3>
            <p className="mt-2 text-sm text-[#5B6E6D] dark:text-[#B0BBB5]">
              Are you sure you want to terminate <strong>{deletingTenant.name}</strong>&apos;s lease on{' '}
              <strong>{deletingTenant.propertyName}</strong>? The property will be marked Vacant.
            </p>
            <div className="mt-6 flex justify-end gap-2.5">
              <button
                type="button"
                onClick={() => setDeletingTenant(null)}
                className="px-4 py-2 rounded-xl border border-[#E5E9E8] dark:border-[#354139] text-sm font-semibold"
              >
                Cancel
              </button>
              <button
                type="button"
                disabled={deleteMutation.isPending}
                onClick={() => deleteMutation.mutate(deletingTenant)}
                className="px-4 py-2 rounded-xl bg-red-600 hover:bg-red-700 text-white text-sm font-semibold disabled:opacity-60"
              >
                {deleteMutation.isPending ? 'Removing...' : 'Remove Tenant'}
              </button>
            </div>
          </div>
        </div>
      )}

      {/* Generate Invitation Modal */}
      {showInviteModal && (
        <div className="fixed inset-0 z-50 bg-black/50 flex items-center justify-center p-4">
          <div className="max-w-md w-full rounded-2xl bg-white dark:bg-[#1B211E] border border-[#E5E9E8] dark:border-[#354139] p-6 shadow-xl">
            <h2 className="text-lg font-bold">Generate Property Invitation Code</h2>
            <p className="mt-1 text-xs text-[#5B6E6D] dark:text-[#B0BBB5]">
              Share this 7-day code with a tenant so they can link to your vacant property on Web or Android.
            </p>

            <div className="mt-4 space-y-3">
              <select
                value={invitePropertyId}
                onChange={(e) => setInvitePropertyId(e.target.value)}
                className="w-full px-3.5 py-2.5 rounded-xl border border-[#E5E9E8] dark:border-[#354139] bg-[#F5F8F6] dark:bg-[#242C27] text-sm"
              >
                <option value="">Select vacant property</option>
                {vacantProperties.map((p) => (
                  <option key={p.id} value={p.id}>
                    {p.name} ({p.city})
                  </option>
                ))}
              </select>

              {generatedInvite && (
                <div className="p-4 rounded-xl bg-[#E8F8F1] dark:bg-[#1E3A2F] border border-[#079B68]/30 text-center">
                  <p className="text-xs font-medium text-[#057A52] dark:text-[#4ADE9A]">
                    Active Invitation Code (Expires {generatedInvite.expiresAt})
                  </p>
                  <div className="mt-2 flex items-center justify-center gap-2">
                    <span className="text-2xl font-mono font-extrabold tracking-widest text-[#172B2A] dark:text-[#F1F5F2]">
                      {generatedInvite.invitationCode}
                    </span>
                    <button
                      type="button"
                      onClick={() => void handleCopyCode(generatedInvite.invitationCode)}
                      className="p-2 rounded-lg bg-white dark:bg-[#1B211E] border border-[#E5E9E8] dark:border-[#354139]"
                      title="Copy code"
                    >
                      {copiedCode ? (
                        <Check className="w-4 h-4 text-[#079B68]" />
                      ) : (
                        <Copy className="w-4 h-4 text-[#5B6E6D]" />
                      )}
                    </button>
                  </div>
                </div>
              )}

              <div className="pt-2 flex justify-end gap-2.5">
                <button
                  type="button"
                  onClick={() => setShowInviteModal(false)}
                  className="px-4 py-2 rounded-xl border border-[#E5E9E8] dark:border-[#354139] text-sm font-semibold"
                >
                  Close
                </button>
                <button
                  type="button"
                  disabled={!invitePropertyId || inviteMutation.isPending}
                  onClick={() => inviteMutation.mutate()}
                  className="px-4 py-2 rounded-xl bg-[#079B68] text-white text-sm font-semibold disabled:opacity-50"
                >
                  {inviteMutation.isPending ? 'Generating...' : 'Generate Code'}
                </button>
              </div>
            </div>
          </div>
        </div>
      )}
    </PageContainer>
  )
}
