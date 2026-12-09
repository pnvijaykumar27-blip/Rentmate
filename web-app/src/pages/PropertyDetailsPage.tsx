import { useQuery } from '@tanstack/react-query'
import { Link, useParams } from 'react-router-dom'
import {
  ArrowLeft,
  Bath,
  BedDouble,
  Building2,
  Car,
  Edit3,
  MapPin,
  Maximize2,
  Phone,
  ShieldCheck,
  Sparkles,
  User as UserIcon
} from 'lucide-react'
import { useAuth } from '../context/AuthContext'
import { propertyService } from '../services/propertyService'
import { extractApiErrorMessage } from '../services/apiClient'
import { resolveBackendAssetUrl } from '../config/env'
import { PageContainer } from '../components/common/PageContainer'
import { LoadingSpinner } from '../components/common/LoadingSpinner'
import { ErrorBanner } from '../components/common/ErrorBanner'
import { PropertyCard } from '../components/properties/PropertyCard'

export function PropertyDetailsPage() {
  const { id } = useParams<{ id: string }>()
  const { user } = useAuth()

  const detailQuery = useQuery({
    queryKey: ['properties', 'detail', id],
    queryFn: () => propertyService.getPropertyDetail(id!),
    enabled: Boolean(id)
  })

  const recsQuery = useQuery({
    queryKey: ['properties', 'recommendations', id],
    queryFn: () => propertyService.getRecommendations(id, detailQuery.data?.city),
    enabled: Boolean(id && detailQuery.data)
  })

  if (detailQuery.isLoading) {
    return (
      <PageContainer>
        <LoadingSpinner label="Loading property details..." />
      </PageContainer>
    )
  }

  if (detailQuery.isError || !detailQuery.data) {
    return (
      <PageContainer>
        <ErrorBanner
          message={extractApiErrorMessage(detailQuery.error, 'Property not found.')}
          onRetry={() => void detailQuery.refetch()}
        />
      </PageContainer>
    )
  }

  const prop = detailQuery.data
  const mainImage = resolveBackendAssetUrl(prop.imageUrl || prop.images?.[0]?.image_path)
  const isOwner = user?.role === 'LANDLORD' && String(prop.landlord?.id) === String(user.id)
  const amenitiesList = (prop.amenities || '')
    .split(',')
    .map((a) => a.trim())
    .filter(Boolean)

  return (
    <PageContainer
      actions={
        <div className="flex items-center gap-2.5">
          <Link
            to="/properties"
            className="inline-flex items-center gap-1.5 px-3.5 py-2 rounded-xl border border-[#E5E9E8] dark:border-[#354139] text-sm font-semibold hover:bg-[#F5F8F6] dark:hover:bg-[#242C27]"
          >
            <ArrowLeft className="w-4 h-4" />
            Back
          </Link>
          {isOwner && (
            <Link
              to={`/properties/${prop.id}/edit`}
              className="inline-flex items-center gap-1.5 px-4 py-2 rounded-xl bg-[#079B68] hover:bg-[#057A52] text-white text-sm font-semibold"
            >
              <Edit3 className="w-4 h-4" />
              Edit Property
            </Link>
          )}
        </div>
      }
    >
      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        {/* Left: Main Property Info */}
        <div className="lg:col-span-2 space-y-6">
          <div className="rounded-2xl overflow-hidden bg-white dark:bg-[#1B211E] border border-[#E5E9E8] dark:border-[#354139] shadow-card">
            <div className="h-64 sm:h-80 bg-[#E8F8F1] dark:bg-[#242C27] relative">
              {mainImage ? (
                <img src={mainImage} alt={prop.name} className="w-full h-full object-cover" />
              ) : (
                <div className="w-full h-full flex items-center justify-center text-[#079B68] dark:text-[#4ADE9A]">
                  <Building2 className="w-16 h-16 opacity-50" />
                </div>
              )}
              <span className="absolute top-4 left-4 px-3 py-1 rounded-full text-xs font-bold bg-white/95 dark:bg-[#1B211E]/95 text-[#079B68] dark:text-[#4ADE9A] shadow-sm">
                {prop.status}
              </span>
            </div>

            <div className="p-6">
              <div className="flex flex-col sm:flex-row sm:items-start sm:justify-between gap-4">
                <div>
                  <h1 className="text-2xl font-extrabold text-[#172B2A] dark:text-[#F1F5F2]">{prop.name}</h1>
                  <p className="mt-1 flex items-center gap-1.5 text-sm text-[#5B6E6D] dark:text-[#B0BBB5]">
                    <MapPin className="w-4 h-4 text-[#079B68] dark:text-[#4ADE9A] shrink-0" />
                    {prop.address}, {prop.city}
                    {prop.unitNumber ? ` · Unit ${prop.unitNumber}` : ''}
                  </p>
                </div>

                <div className="sm:text-right">
                  <p className="text-2xl font-extrabold text-[#079B68] dark:text-[#4ADE9A]">{prop.rentAmount}</p>
                  <p className="text-xs text-[#5B6E6D] dark:text-[#B0BBB5]">Deposit: {prop.depositAmount}</p>
                </div>
              </div>

              {/* Specs Grid */}
              <div className="mt-6 grid grid-cols-2 sm:grid-cols-4 gap-3">
                <div className="p-3.5 rounded-xl bg-[#F5F8F6] dark:bg-[#242C27]">
                  <div className="flex items-center gap-1.5 text-xs text-[#5B6E6D] dark:text-[#B0BBB5]">
                    <BedDouble className="w-4 h-4 text-[#079B68] dark:text-[#4ADE9A]" />
                    Bedrooms
                  </div>
                  <p className="mt-1 text-sm font-bold text-[#172B2A] dark:text-[#F1F5F2]">{prop.bedrooms} BHK</p>
                </div>
                <div className="p-3.5 rounded-xl bg-[#F5F8F6] dark:bg-[#242C27]">
                  <div className="flex items-center gap-1.5 text-xs text-[#5B6E6D] dark:text-[#B0BBB5]">
                    <Bath className="w-4 h-4 text-[#079B68] dark:text-[#4ADE9A]" />
                    Bathrooms
                  </div>
                  <p className="mt-1 text-sm font-bold text-[#172B2A] dark:text-[#F1F5F2]">{prop.bathrooms}</p>
                </div>
                <div className="p-3.5 rounded-xl bg-[#F5F8F6] dark:bg-[#242C27]">
                  <div className="flex items-center gap-1.5 text-xs text-[#5B6E6D] dark:text-[#B0BBB5]">
                    <Maximize2 className="w-4 h-4 text-[#079B68] dark:text-[#4ADE9A]" />
                    Built-up Area
                  </div>
                  <p className="mt-1 text-sm font-bold text-[#172B2A] dark:text-[#F1F5F2]">{prop.areaSqFt} sq ft</p>
                </div>
                <div className="p-3.5 rounded-xl bg-[#F5F8F6] dark:bg-[#242C27]">
                  <div className="flex items-center gap-1.5 text-xs text-[#5B6E6D] dark:text-[#B0BBB5]">
                    <Car className="w-4 h-4 text-[#079B68] dark:text-[#4ADE9A]" />
                    Parking
                  </div>
                  <p className="mt-1 text-sm font-bold text-[#172B2A] dark:text-[#F1F5F2]">
                    {prop.parking || 'Covered'}
                  </p>
                </div>
              </div>

              {prop.description && (
                <div className="mt-6">
                  <h2 className="text-sm font-bold text-[#172B2A] dark:text-[#F1F5F2]">Description</h2>
                  <p className="mt-1.5 text-sm text-[#5B6E6D] dark:text-[#B0BBB5] leading-relaxed">
                    {prop.description}
                  </p>
                </div>
              )}

              {amenitiesList.length > 0 && (
                <div className="mt-6">
                  <h2 className="text-sm font-bold text-[#172B2A] dark:text-[#F1F5F2]">Amenities &amp; Features</h2>
                  <div className="mt-2.5 flex flex-wrap gap-2">
                    {amenitiesList.map((am) => (
                      <span
                        key={am}
                        className="px-3 py-1 rounded-full text-xs font-medium bg-[#E8F8F1] text-[#057A52] dark:bg-[#1E3A2F] dark:text-[#4ADE9A]"
                      >
                        {am}
                      </span>
                    ))}
                  </div>
                </div>
              )}
            </div>
          </div>
        </div>

        {/* Right: Landlord Contact & Details */}
        <div className="space-y-6">
          <div className="rounded-2xl bg-white dark:bg-[#1B211E] border border-[#E5E9E8] dark:border-[#354139] p-6 shadow-card">
            <h2 className="text-base font-bold text-[#172B2A] dark:text-[#F1F5F2]">Landlord Contact</h2>
            <div className="mt-4 flex items-center gap-3">
              <div className="w-11 h-11 rounded-xl bg-[#079B68] text-white flex items-center justify-center font-bold">
                <UserIcon className="w-5 h-5" />
              </div>
              <div>
                <p className="text-sm font-bold text-[#172B2A] dark:text-[#F1F5F2]">
                  {prop.landlord?.name || prop.landlordName}
                </p>
                <p className="text-xs text-[#5B6E6D] dark:text-[#B0BBB5]">
                  {prop.landlord?.email || 'Verified Landlord'}
                </p>
              </div>
            </div>
            <div className="mt-4 p-3 rounded-xl bg-[#F5F8F6] dark:bg-[#242C27] flex items-center gap-2 text-xs font-semibold">
              <Phone className="w-4 h-4 text-[#079B68] dark:text-[#4ADE9A]" />
              {prop.landlord?.phone || prop.landlordPhone}
            </div>
            <div className="mt-4 space-y-2 text-xs text-[#5B6E6D] dark:text-[#B0BBB5]">
              <p>
                Type: <strong className="text-[#172B2A] dark:text-[#F1F5F2]">{prop.propertyType}</strong>
              </p>
              <p>
                Furnishing: <strong className="text-[#172B2A] dark:text-[#F1F5F2]">{prop.furnishing}</strong>
              </p>
            </div>
            <Link
              to="/messages"
              className="mt-5 w-full inline-flex items-center justify-center py-2.5 rounded-xl bg-[#079B68] hover:bg-[#057A52] text-white text-sm font-semibold transition-colors"
            >
              Message Landlord
            </Link>
          </div>

          {prop.activeTenant && (
            <div className="rounded-2xl bg-white dark:bg-[#1B211E] border border-[#E5E9E8] dark:border-[#354139] p-6 shadow-card">
              <div className="flex items-center gap-2 text-sm font-bold text-[#172B2A] dark:text-[#F1F5F2]">
                <ShieldCheck className="w-4 h-4 text-[#079B68] dark:text-[#4ADE9A]" />
                Current Tenant
              </div>
              <p className="mt-2 text-sm font-semibold">{prop.activeTenant.name}</p>
              <p className="text-xs text-[#5B6E6D] dark:text-[#B0BBB5]">{prop.activeTenant.phone}</p>
              <p className="mt-1 text-xs text-[#079B68] dark:text-[#4ADE9A]">
                Lease ends {prop.activeTenant.leaseEnds}
              </p>
            </div>
          )}
        </div>
      </div>

      {/* AI Recommended Properties */}
      {(recsQuery.data?.length ?? 0) > 0 && (
        <div className="mt-10">
          <div className="flex items-center gap-2 mb-4">
            <Sparkles className="w-5 h-5 text-[#079B68] dark:text-[#4ADE9A]" />
            <h2 className="text-lg font-bold text-[#172B2A] dark:text-[#F1F5F2]">
              AI Recommended Similar Properties
            </h2>
          </div>
          <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-5">
            {recsQuery.data!.map((rec) => (
              <PropertyCard key={rec.id} property={rec} />
            ))}
          </div>
        </div>
      )}
    </PageContainer>
  )
}
