import { Building2, CheckCircle2, KeyRound, Mail, Phone, ShieldCheck } from 'lucide-react'
import { useAuth } from '../context/AuthContext'
import { PageContainer } from '../components/common/PageContainer'

interface DashboardShellPageProps {
  sectionTitle: string
  description?: string
}

export function DashboardShellPage({ sectionTitle, description }: DashboardShellPageProps) {
  const { user } = useAuth()
  const isLandlord = user?.role === 'LANDLORD'

  return (
    <PageContainer
      title={sectionTitle}
      subtitle={
        description ||
        `Authenticated ${isLandlord ? 'Landlord' : 'Tenant'} session synced with shared MySQL database.`
      }
    >
      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        <div className="lg:col-span-2 rounded-2xl bg-white dark:bg-[#1B211E] border border-[#E5E9E8] dark:border-[#354139] p-6 shadow-card">
          <div className="flex items-center gap-3">
            <div className="w-11 h-11 rounded-xl bg-[#E8F8F1] dark:bg-[#1E3A2F] text-[#079B68] dark:text-[#4ADE9A] flex items-center justify-center">
              {isLandlord ? <Building2 className="w-5 h-5" /> : <KeyRound className="w-5 h-5" />}
            </div>
            <div>
              <h2 className="text-lg font-bold text-[#172B2A] dark:text-[#F1F5F2]">
                {isLandlord ? 'Landlord Workspace Active' : 'Tenant Workspace Active'}
              </h2>
              <p className="text-xs text-[#5B6E6D] dark:text-[#B0BBB5]">
                Verified via GET /api/auth/me.php · Role: {user?.role}
              </p>
            </div>
          </div>

          <div className="mt-6 grid grid-cols-1 sm:grid-cols-2 gap-4 text-sm">
            <div className="p-4 rounded-xl bg-[#F5F8F6] dark:bg-[#242C27] border border-[#E5E9E8] dark:border-[#354139]">
              <p className="text-xs font-medium text-[#5B6E6D] dark:text-[#B0BBB5]">Account Name</p>
              <p className="mt-1 font-semibold text-[#172B2A] dark:text-[#F1F5F2]">{user?.name}</p>
            </div>
            <div className="p-4 rounded-xl bg-[#F5F8F6] dark:bg-[#242C27] border border-[#E5E9E8] dark:border-[#354139]">
              <p className="text-xs font-medium text-[#5B6E6D] dark:text-[#B0BBB5]">Role</p>
              <p className="mt-1 font-semibold text-[#079B68] dark:text-[#4ADE9A]">{user?.role}</p>
            </div>
            <div className="p-4 rounded-xl bg-[#F5F8F6] dark:bg-[#242C27] border border-[#E5E9E8] dark:border-[#354139]">
              <p className="text-xs font-medium text-[#5B6E6D] dark:text-[#B0BBB5] flex items-center gap-1">
                <Mail className="w-3.5 h-3.5" /> Email
              </p>
              <p className="mt-1 font-semibold text-[#172B2A] dark:text-[#F1F5F2]">{user?.email}</p>
            </div>
            <div className="p-4 rounded-xl bg-[#F5F8F6] dark:bg-[#242C27] border border-[#E5E9E8] dark:border-[#354139]">
              <p className="text-xs font-medium text-[#5B6E6D] dark:text-[#B0BBB5] flex items-center gap-1">
                <Phone className="w-3.5 h-3.5" /> Mobile
              </p>
              <p className="mt-1 font-semibold text-[#172B2A] dark:text-[#F1F5F2]">{user?.phone}</p>
            </div>
          </div>

          {!isLandlord && user?.propertyName && (
            <div className="mt-4 p-4 rounded-xl bg-[#E8F8F1]/60 dark:bg-[#1E3A2F]/40 border border-[#079B68]/25">
              <p className="text-xs font-semibold text-[#057A52] dark:text-[#4ADE9A]">Active Lease</p>
              <p className="mt-1 text-sm font-bold text-[#172B2A] dark:text-[#F1F5F2]">
                {user.propertyName} — {user.monthlyRent}
              </p>
              <p className="text-xs text-[#5B6E6D] dark:text-[#B0BBB5] mt-0.5">
                {user.unitDetails} · Landlord: {user.landlordName}
              </p>
            </div>
          )}
        </div>

        <div className="rounded-2xl bg-white dark:bg-[#1B211E] border border-[#E5E9E8] dark:border-[#354139] p-6 shadow-card">
          <div className="flex items-center gap-2 text-sm font-bold text-[#172B2A] dark:text-[#F1F5F2]">
            <ShieldCheck className="w-4 h-4 text-[#079B68] dark:text-[#4ADE9A]" />
            Step 03 Verified
          </div>
          <ul className="mt-4 space-y-2.5 text-xs text-[#5B6E6D] dark:text-[#B0BBB5]">
            <li className="flex items-center gap-2">
              <CheckCircle2 className="w-4 h-4 text-[#079B68] dark:text-[#4ADE9A] shrink-0" />
              Shared PHP Bearer Token Authentication
            </li>
            <li className="flex items-center gap-2">
              <CheckCircle2 className="w-4 h-4 text-[#079B68] dark:text-[#4ADE9A] shrink-0" />
              Role-Based Protected Routing
            </li>
            <li className="flex items-center gap-2">
              <CheckCircle2 className="w-4 h-4 text-[#079B68] dark:text-[#4ADE9A] shrink-0" />
              Persistent Session Across Refresh
            </li>
            <li className="flex items-center gap-2">
              <CheckCircle2 className="w-4 h-4 text-[#079B68] dark:text-[#4ADE9A] shrink-0" />
              Light &amp; Dark Theme + Responsive Shell
            </li>
          </ul>
        </div>
      </div>
    </PageContainer>
  )
}
