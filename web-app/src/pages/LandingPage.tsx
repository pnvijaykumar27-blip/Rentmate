import { useEffect, useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import {
  ArrowRight,
  Building2,
  CreditCard,
  Home,
  KeyRound,
  MapPin,
  ShieldCheck,
  Sparkles,
  Wrench
} from 'lucide-react'
import { useAuth } from '../context/AuthContext'
import { propertyService } from '../services/propertyService'
import { extractApiErrorMessage } from '../services/apiClient'
import { resolveBackendAssetUrl } from '../config/env'
import { LoadingSpinner } from '../components/common/LoadingSpinner'
import { ErrorBanner } from '../components/common/ErrorBanner'
import type { Property } from '../types/api'

export function LandingPage() {
  const { setSelectedRole, isAuthenticated, user } = useAuth()
  const navigate = useNavigate()

  const [properties, setProperties] = useState<Property[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)

  const loadFeatured = async () => {
    setLoading(true)
    setError(null)
    try {
      const data = await propertyService.getPublicProperties(6, 1)
      setProperties(data.properties || [])
    } catch (err) {
      setError(extractApiErrorMessage(err, 'Unable to load featured properties.'))
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    void loadFeatured()
  }, [])

  const handleRoleEntry = (role: 'TENANT' | 'LANDLORD') => {
    if (isAuthenticated && user) {
      navigate(user.role === 'LANDLORD' ? '/landlord/dashboard' : '/tenant/dashboard')
      return
    }
    setSelectedRole(role)
    navigate('/login')
  }

  return (
    <div>
      {/* Hero Section */}
      <section className="relative overflow-hidden bg-gradient-to-b from-[#E8F8F1]/65 via-white to-white dark:from-[#1E3A2F]/35 dark:via-[#121614] dark:to-[#121614] border-b border-[#E5E9E8] dark:border-[#354139]">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-14 sm:py-20">
          <div className="grid grid-cols-1 lg:grid-cols-12 gap-10 items-center">
            <div className="lg:col-span-7">
              <div className="inline-flex items-center gap-2 px-3 py-1.5 rounded-full bg-[#E8F8F1] dark:bg-[#1E3A2F] text-[#057A52] dark:text-[#4ADE9A] text-xs font-semibold mb-5">
                <Sparkles className="w-3.5 h-3.5" />
                One Shared Platform · Android & Web
              </div>
              <h1 className="text-3xl sm:text-5xl font-extrabold tracking-tight text-[#172B2A] dark:text-[#F1F5F2] leading-[1.12]">
                Smart House Rental &amp;{' '}
                <span className="text-[#079B68] dark:text-[#4ADE9A]">Property Management</span>
              </h1>
              <p className="mt-4 text-base sm:text-lg text-[#5B6E6D] dark:text-[#B0BBB5] max-w-2xl leading-relaxed">
                Manage properties, collect rent, track maintenance requests, chat securely, and predict fair market rent with Random Forest AI — synchronized in real time with your RentMate Android app.
              </p>

              <div className="mt-8 flex flex-wrap items-center gap-3.5">
                <Link
                  to={isAuthenticated ? '/properties' : '/role-selection'}
                  className="inline-flex items-center gap-2 px-6 py-3 rounded-xl bg-[#079B68] hover:bg-[#057A52] text-white font-semibold text-sm shadow-soft transition-colors"
                >
                  Find Rental Properties
                  <ArrowRight className="w-4 h-4" />
                </Link>
                <button
                  type="button"
                  onClick={() => handleRoleEntry('LANDLORD')}
                  className="inline-flex items-center gap-2 px-5 py-3 rounded-xl border border-[#E5E9E8] dark:border-[#354139] bg-white dark:bg-[#1B211E] hover:bg-[#F5F8F6] dark:hover:bg-[#242C27] text-sm font-semibold text-[#172B2A] dark:text-[#F1F5F2] transition-colors"
                >
                  <Building2 className="w-4 h-4 text-[#079B68] dark:text-[#4ADE9A]" />
                  Landlord Portal
                </button>
                <button
                  type="button"
                  onClick={() => handleRoleEntry('TENANT')}
                  className="inline-flex items-center gap-2 px-5 py-3 rounded-xl border border-[#E5E9E8] dark:border-[#354139] bg-white dark:bg-[#1B211E] hover:bg-[#F5F8F6] dark:hover:bg-[#242C27] text-sm font-semibold text-[#172B2A] dark:text-[#F1F5F2] transition-colors"
                >
                  <KeyRound className="w-4 h-4 text-[#079B68] dark:text-[#4ADE9A]" />
                  Tenant Portal
                </button>
              </div>
            </div>

            {/* Dual Role Summary Card */}
            <div className="lg:col-span-5">
              <div className="rounded-2xl bg-white dark:bg-[#1B211E] border border-[#E5E9E8] dark:border-[#354139] p-6 shadow-card space-y-4">
                <div className="flex items-center justify-between">
                  <span className="text-xs font-bold uppercase tracking-wider text-[#079B68] dark:text-[#4ADE9A]">
                    Unified Ecosystem
                  </span>
                  <span className="text-xs px-2.5 py-0.5 rounded-full bg-[#F5F8F6] dark:bg-[#242C27] text-[#5B6E6D] dark:text-[#B0BBB5] font-medium">
                    Same Account
                  </span>
                </div>
                <div
                  onClick={() => handleRoleEntry('LANDLORD')}
                  className="cursor-pointer p-4 rounded-xl bg-[#F5F8F6] dark:bg-[#242C27] border border-[#E5E9E8] dark:border-[#354139] hover:border-[#079B68] dark:hover:border-[#4ADE9A] transition-colors"
                >
                  <div className="flex items-center justify-between">
                    <div className="flex items-center gap-3">
                      <div className="w-10 h-10 rounded-xl bg-[#079B68] text-white flex items-center justify-center">
                        <Building2 className="w-5 h-5" />
                      </div>
                      <div>
                        <h3 className="text-sm font-bold text-[#172B2A] dark:text-[#F1F5F2]">
                          I am a Landlord
                        </h3>
                        <p className="text-xs text-[#5B6E6D] dark:text-[#B0BBB5]">
                          Properties, tenants, rent analytics &amp; AI pricing
                        </p>
                      </div>
                    </div>
                    <ArrowRight className="w-4 h-4 text-[#5B6E6D] dark:text-[#B0BBB5]" />
                  </div>
                </div>

                <div
                  onClick={() => handleRoleEntry('TENANT')}
                  className="cursor-pointer p-4 rounded-xl bg-[#F5F8F6] dark:bg-[#242C27] border border-[#E5E9E8] dark:border-[#354139] hover:border-[#079B68] dark:hover:border-[#4ADE9A] transition-colors"
                >
                  <div className="flex items-center justify-between">
                    <div className="flex items-center gap-3">
                      <div className="w-10 h-10 rounded-xl bg-[#E8F8F1] dark:bg-[#1E3A2F] text-[#079B68] dark:text-[#4ADE9A] flex items-center justify-center">
                        <Home className="w-5 h-5" />
                      </div>
                      <div>
                        <h3 className="text-sm font-bold text-[#172B2A] dark:text-[#F1F5F2]">
                          I am a Tenant
                        </h3>
                        <p className="text-xs text-[#5B6E6D] dark:text-[#B0BBB5]">
                          Pay rent, download receipts, track maintenance
                        </p>
                      </div>
                    </div>
                    <ArrowRight className="w-4 h-4 text-[#5B6E6D] dark:text-[#B0BBB5]" />
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </section>

      {/* Core Features */}
      <section id="features" className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-14">
        <div className="text-center max-w-2xl mx-auto">
          <h2 className="text-2xl sm:text-3xl font-bold text-[#172B2A] dark:text-[#F1F5F2]">
            Everything Needed for Effortless Renting
          </h2>
          <p className="mt-2 text-sm sm:text-base text-[#5B6E6D] dark:text-[#B0BBB5]">
            Built on one shared backend so actions on Web and Android stay seamlessly in sync.
          </p>
        </div>

        <div className="mt-10 grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-5">
          {[
            {
              icon: CreditCard,
              title: 'Rent & Digital Receipts',
              desc: 'Track due dates, verify rent payments, and access verified digital receipts.'
            },
            {
              icon: Wrench,
              title: 'Maintenance Tracking',
              desc: 'Submit issues with photos and follow a 4-step resolution timeline.'
            },
            {
              icon: Sparkles,
              title: 'AI Rent Prediction',
              desc: 'Random Forest Regression estimates fair monthly rent in INR.'
            },
            {
              icon: ShieldCheck,
              title: 'Shared Secure Access',
              desc: 'Role-protected Landlord and Tenant portals using your existing account.'
            }
          ].map((item) => {
            const Icon = item.icon
            return (
              <div
                key={item.title}
                className="p-5 rounded-2xl bg-white dark:bg-[#1B211E] border border-[#E5E9E8] dark:border-[#354139] shadow-card"
              >
                <div className="w-10 h-10 rounded-xl bg-[#E8F8F1] dark:bg-[#1E3A2F] text-[#079B68] dark:text-[#4ADE9A] flex items-center justify-center">
                  <Icon className="w-5 h-5" />
                </div>
                <h3 className="mt-4 text-base font-bold text-[#172B2A] dark:text-[#F1F5F2]">{item.title}</h3>
                <p className="mt-1.5 text-sm text-[#5B6E6D] dark:text-[#B0BBB5] leading-relaxed">{item.desc}</p>
              </div>
            )
          })}
        </div>
      </section>

      {/* Featured Properties (Live from PHP API) */}
      <section
        id="featured-properties"
        className="bg-[#F5F8F6] dark:bg-[#161B18] border-t border-[#E5E9E8] dark:border-[#354139] py-14"
      >
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="flex flex-col sm:flex-row sm:items-end justify-between gap-4 mb-8">
            <div>
              <h2 className="text-2xl sm:text-3xl font-bold text-[#172B2A] dark:text-[#F1F5F2]">
                Featured Rental Properties
              </h2>
              <p className="mt-1 text-sm text-[#5B6E6D] dark:text-[#B0BBB5]">
                Live listings retrieved directly from the shared RentMate MySQL database.
              </p>
            </div>
            <Link
              to="/login"
              className="inline-flex items-center gap-1.5 text-sm font-semibold text-[#079B68] dark:text-[#4ADE9A] hover:underline"
            >
              Sign in to view all
              <ArrowRight className="w-4 h-4" />
            </Link>
          </div>

          {loading ? (
            <LoadingSpinner label="Loading featured properties from PHP backend..." />
          ) : error ? (
            <ErrorBanner message={error} onRetry={() => void loadFeatured()} />
          ) : properties.length === 0 ? (
            <div className="rounded-2xl bg-white dark:bg-[#1B211E] border border-[#E5E9E8] dark:border-[#354139] p-10 text-center">
              <p className="text-sm text-[#5B6E6D] dark:text-[#B0BBB5]">
                No properties available yet. Landlords can add properties after logging in.
              </p>
            </div>
          ) : (
            <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
              {properties.map((prop) => {
                const imgSrc = resolveBackendAssetUrl(prop.imageUrl)
                return (
                  <div
                    key={prop.id}
                    className="rounded-2xl overflow-hidden bg-white dark:bg-[#1B211E] border border-[#E5E9E8] dark:border-[#354139] shadow-card flex flex-col"
                  >
                    <div className="h-44 bg-[#E8F8F1] dark:bg-[#242C27] relative overflow-hidden">
                      {imgSrc ? (
                        <img
                          src={imgSrc}
                          alt={prop.name}
                          className="w-full h-full object-cover"
                          loading="lazy"
                        />
                      ) : (
                        <div className="w-full h-full flex items-center justify-center text-[#079B68] dark:text-[#4ADE9A]">
                          <Building2 className="w-10 h-10 opacity-60" />
                        </div>
                      )}
                      <span
                        className={`absolute top-3 right-3 px-2.5 py-1 rounded-full text-xs font-semibold ${
                          prop.status === 'Vacant'
                            ? 'bg-emerald-100 text-emerald-800 dark:bg-emerald-950 dark:text-emerald-300'
                            : 'bg-slate-100 text-slate-800 dark:bg-slate-800 dark:text-slate-200'
                        }`}
                      >
                        {prop.status}
                      </span>
                    </div>

                    <div className="p-5 flex-1 flex flex-col justify-between">
                      <div>
                        <div className="flex items-start justify-between gap-2">
                          <h3 className="text-base font-bold text-[#172B2A] dark:text-[#F1F5F2] line-clamp-1">
                            {prop.name}
                          </h3>
                        </div>
                        <p className="mt-1 flex items-center gap-1 text-xs text-[#5B6E6D] dark:text-[#B0BBB5]">
                          <MapPin className="w-3.5 h-3.5 shrink-0 text-[#079B68] dark:text-[#4ADE9A]" />
                          <span className="truncate">
                            {prop.address}, {prop.city}
                          </span>
                        </p>
                        <div className="mt-3 flex flex-wrap gap-2 text-xs text-[#5B6E6D] dark:text-[#B0BBB5]">
                          {prop.bedrooms ? (
                            <span className="px-2 py-0.5 rounded-md bg-[#F5F8F6] dark:bg-[#242C27]">
                              {prop.bedrooms} BHK
                            </span>
                          ) : null}
                          {prop.propertyType ? (
                            <span className="px-2 py-0.5 rounded-md bg-[#F5F8F6] dark:bg-[#242C27]">
                              {prop.propertyType}
                            </span>
                          ) : null}
                          {prop.furnishing ? (
                            <span className="px-2 py-0.5 rounded-md bg-[#F5F8F6] dark:bg-[#242C27]">
                              {prop.furnishing}
                            </span>
                          ) : null}
                        </div>
                      </div>

                      <div className="mt-4 pt-3 border-t border-[#E5E9E8] dark:border-[#354139] flex items-center justify-between">
                        <span className="text-base font-extrabold text-[#079B68] dark:text-[#4ADE9A]">
                          {prop.rentAmount}
                        </span>
                        <Link
                          to="/login"
                          className="text-xs font-semibold text-[#172B2A] dark:text-[#F1F5F2] hover:text-[#079B68] dark:hover:text-[#4ADE9A]"
                        >
                          View Details →
                        </Link>
                      </div>
                    </div>
                  </div>
                )
              })}
            </div>
          )}
        </div>
      </section>
    </div>
  )
}
