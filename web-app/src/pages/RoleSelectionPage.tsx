import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { ArrowLeft, ArrowRight, Building2, Check, Home } from 'lucide-react'
import { useAuth } from '../context/AuthContext'
import type { UserRole } from '../types/api'

export function RoleSelectionPage() {
  const { selectedRole, setSelectedRole } = useAuth()
  const [role, setRole] = useState<UserRole>(selectedRole)
  const navigate = useNavigate()

  const handleContinue = (destination: '/register' | '/login') => {
    setSelectedRole(role)
    navigate(destination)
  }

  return (
    <div className="min-h-[calc(100vh-140px)] bg-[#F5F8F6] dark:bg-[#121614] py-12 px-4 sm:px-6 flex items-center justify-center">
      <div className="max-w-2xl w-full bg-white dark:bg-[#1B211E] border border-[#E5E9E8] dark:border-[#354139] rounded-2xl p-6 sm:p-8 shadow-card">
        <Link
          to="/"
          className="inline-flex items-center gap-1.5 text-sm font-medium text-[#5B6E6D] dark:text-[#B0BBB5] hover:text-[#079B68] dark:hover:text-[#4ADE9A]"
        >
          <ArrowLeft className="w-4 h-4" />
          Back to Home
        </Link>

        <div className="mt-6">
          <h1 className="text-2xl sm:text-3xl font-bold text-[#172B2A] dark:text-[#F1F5F2]">
            How will you use RentMate?
          </h1>
          <p className="mt-1.5 text-sm text-[#5B6E6D] dark:text-[#B0BBB5]">
            Choose your role to personalize dashboards, tools, and permissions. Your account works across both Android and Web.
          </p>
        </div>

        <div className="mt-7 grid grid-cols-1 sm:grid-cols-2 gap-4">
          {/* Tenant Card */}
          <button
            type="button"
            onClick={() => setRole('TENANT')}
            className={`text-left p-5 rounded-2xl border-2 transition-colors ${
              role === 'TENANT'
                ? 'border-[#079B68] bg-[#E8F8F1]/60 dark:border-[#4ADE9A] dark:bg-[#1E3A2F]/50'
                : 'border-[#E5E9E8] dark:border-[#354139] bg-white dark:bg-[#242C27] hover:border-[#079B68]/50'
            }`}
          >
            <div className="flex items-center justify-between">
              <div className="w-11 h-11 rounded-xl bg-[#079B68] text-white flex items-center justify-center">
                <Home className="w-5 h-5" />
              </div>
              {role === 'TENANT' && (
                <span className="w-6 h-6 rounded-full bg-[#079B68] text-white flex items-center justify-center">
                  <Check className="w-3.5 h-3.5" />
                </span>
              )}
            </div>
            <h2 className="mt-4 text-lg font-bold text-[#172B2A] dark:text-[#F1F5F2]">Tenant</h2>
            <p className="mt-1 text-xs text-[#5B6E6D] dark:text-[#B0BBB5] leading-relaxed">
              Browse verified rentals, pay monthly rent, download digital receipts, and submit maintenance requests.
            </p>
          </button>

          {/* Landlord Card */}
          <button
            type="button"
            onClick={() => setRole('LANDLORD')}
            className={`text-left p-5 rounded-2xl border-2 transition-colors ${
              role === 'LANDLORD'
                ? 'border-[#079B68] bg-[#E8F8F1]/60 dark:border-[#4ADE9A] dark:bg-[#1E3A2F]/50'
                : 'border-[#E5E9E8] dark:border-[#354139] bg-white dark:bg-[#242C27] hover:border-[#079B68]/50'
            }`}
          >
            <div className="flex items-center justify-between">
              <div className="w-11 h-11 rounded-xl bg-[#079B68] text-white flex items-center justify-center">
                <Building2 className="w-5 h-5" />
              </div>
              {role === 'LANDLORD' && (
                <span className="w-6 h-6 rounded-full bg-[#079B68] text-white flex items-center justify-center">
                  <Check className="w-3.5 h-3.5" />
                </span>
              )}
            </div>
            <h2 className="mt-4 text-lg font-bold text-[#172B2A] dark:text-[#F1F5F2]">Landlord</h2>
            <p className="mt-1 text-xs text-[#5B6E6D] dark:text-[#B0BBB5] leading-relaxed">
              Manage properties, onboard tenants with invitation codes, monitor rent collection, and run AI valuations.
            </p>
          </button>
        </div>

        <div className="mt-8 flex flex-col sm:flex-row gap-3">
          <button
            type="button"
            onClick={() => handleContinue('/register')}
            className="flex-1 inline-flex items-center justify-center gap-2 px-5 py-3 rounded-xl bg-[#079B68] hover:bg-[#057A52] text-white text-sm font-semibold transition-colors"
          >
            Create {role === 'LANDLORD' ? 'Landlord' : 'Tenant'} Account
            <ArrowRight className="w-4 h-4" />
          </button>
          <button
            type="button"
            onClick={() => handleContinue('/login')}
            className="flex-1 inline-flex items-center justify-center px-5 py-3 rounded-xl border border-[#E5E9E8] dark:border-[#354139] text-sm font-semibold text-[#172B2A] dark:text-[#F1F5F2] hover:bg-[#F5F8F6] dark:hover:bg-[#242C27] transition-colors"
          >
            Already have an account? Log In
          </button>
        </div>
      </div>
    </div>
  )
}
