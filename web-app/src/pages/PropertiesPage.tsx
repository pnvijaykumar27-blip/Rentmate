import { useEffect, useState } from 'react'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { Link, useSearchParams } from 'react-router-dom'
import { Building2, ChevronLeft, ChevronRight, Filter, Plus, Search, X } from 'lucide-react'
import { useAuth } from '../context/AuthContext'
import { propertyService } from '../services/propertyService'
import { extractApiErrorMessage } from '../services/apiClient'
import { useDebounce } from '../hooks/useDebounce'
import { PageContainer } from '../components/common/PageContainer'
import { ErrorBanner } from '../components/common/ErrorBanner'
import { EmptyState } from '../components/common/EmptyState'
import { SkeletonCard } from '../components/common/SkeletonCard'
import { PropertyCard } from '../components/properties/PropertyCard'
import type { Property } from '../types/api'

export function PropertiesPage() {
  const { user } = useAuth()
  const isLandlord = user?.role === 'LANDLORD'
  const queryClient = useQueryClient()
  const [searchParams] = useSearchParams()

  const [searchInput, setSearchInput] = useState('')
  const debouncedSearch = useDebounce(searchInput, 350)

  const [city, setCity] = useState('')
  const [locationFilter, setLocationFilter] = useState('')
  const [propertyType, setPropertyType] = useState('')
  const [bhk, setBhk] = useState('')
  const [minRent, setMinRent] = useState('')
  const [maxRent, setMaxRent] = useState('')
  const [sort, setSort] = useState('')
  const [myPropertiesOnly, setMyPropertiesOnly] = useState(searchParams.get('mine') === '1')
  const [page, setPage] = useState(1)
  const [showFilters, setShowFilters] = useState(false)

  const [favoriteIds, setFavoriteIds] = useState<Record<string, boolean>>({})
  const [propertyToDelete, setPropertyToDelete] = useState<Property | null>(null)
  const [actionError, setActionError] = useState<string | null>(null)

  useEffect(() => {
    setPage(1)
  }, [debouncedSearch, city, locationFilter, propertyType, bhk, minRent, maxRent, sort, myPropertiesOnly])

  const propertiesQuery = useQuery({
    queryKey: [
      'properties',
      'list',
      {
        search: debouncedSearch,
        city,
        location: locationFilter,
        property_type: propertyType,
        bhk,
        min_rent: minRent,
        max_rent: maxRent,
        sort,
        my_properties: myPropertiesOnly ? 1 : 0,
        page
      }
    ],
    queryFn: () =>
      propertyService.getProperties({
        search: debouncedSearch || undefined,
        city: city || undefined,
        location: locationFilter || undefined,
        property_type: propertyType || undefined,
        bhk: bhk ? Number(bhk) : undefined,
        min_rent: minRent ? Number(minRent) : undefined,
        max_rent: maxRent ? Number(maxRent) : undefined,
        sort: sort || undefined,
        my_properties: isLandlord && myPropertiesOnly ? 1 : undefined,
        page,
        limit: 9
      })
  })

  const favMutation = useMutation({
    mutationFn: (id: string) => propertyService.toggleFavorite(id),
    onSuccess: (isFav, id) => {
      setFavoriteIds((prev) => ({ ...prev, [id]: isFav }))
    },
    onError: (err) => setActionError(extractApiErrorMessage(err))
  })

  const deleteMutation = useMutation({
    mutationFn: (id: string) => propertyService.deleteProperty(id),
    onSuccess: () => {
      setPropertyToDelete(null)
      void queryClient.invalidateQueries({ queryKey: ['properties'] })
      void queryClient.invalidateQueries({ queryKey: ['landlord'] })
    },
    onError: (err) => setActionError(extractApiErrorMessage(err))
  })

  const resetFilters = () => {
    setSearchInput('')
    setCity('')
    setLocationFilter('')
    setPropertyType('')
    setBhk('')
    setMinRent('')
    setMaxRent('')
    setSort('')
    setMyPropertiesOnly(false)
    setPage(1)
  }

  const properties = propertiesQuery.data?.properties ?? []
  const pagination = propertiesQuery.data?.pagination

  return (
    <PageContainer
      title="Properties"
      subtitle="Browse live rental properties from MySQL with real-time filters and pagination."
      actions={
        isLandlord ? (
          <Link
            to="/properties/new"
            className="inline-flex items-center gap-2 px-4 py-2.5 rounded-xl bg-[#079B68] hover:bg-[#057A52] text-white text-sm font-semibold transition-colors"
          >
            <Plus className="w-4 h-4" />
            Add Property
          </Link>
        ) : undefined
      }
    >
      {/* Search & Controls Bar */}
      <div className="rounded-2xl bg-white dark:bg-[#1B211E] border border-[#E5E9E8] dark:border-[#354139] p-4 shadow-card mb-6 space-y-4">
        <div className="flex flex-col md:flex-row gap-3">
          <div className="relative flex-1">
            <Search className="w-4 h-4 text-[#5B6E6D] dark:text-[#B0BBB5] absolute left-3.5 top-1/2 -translate-y-1/2" />
            <input
              type="text"
              value={searchInput}
              onChange={(e) => setSearchInput(e.target.value)}
              placeholder="Search by title, address, or neighborhood..."
              className="w-full pl-10 pr-4 py-2.5 rounded-xl border border-[#E5E9E8] dark:border-[#354139] bg-[#F5F8F6] dark:bg-[#242C27] text-sm text-[#172B2A] dark:text-[#F1F5F2] focus:outline-none focus:ring-2 focus:ring-[#079B68]"
            />
          </div>

          <div className="flex flex-wrap items-center gap-2.5">
            {isLandlord && (
              <button
                type="button"
                onClick={() => setMyPropertiesOnly((prev) => !prev)}
                className={`px-3.5 py-2.5 rounded-xl text-xs font-semibold border transition-colors ${
                  myPropertiesOnly
                    ? 'bg-[#E8F8F1] border-[#079B68] text-[#057A52] dark:bg-[#1E3A2F] dark:border-[#4ADE9A] dark:text-[#4ADE9A]'
                    : 'border-[#E5E9E8] dark:border-[#354139] bg-[#F5F8F6] dark:bg-[#242C27] text-[#5B6E6D] dark:text-[#B0BBB5]'
                }`}
              >
                My Properties Only
              </button>
            )}

            <button
              type="button"
              onClick={() => setShowFilters((prev) => !prev)}
              className="inline-flex items-center gap-1.5 px-3.5 py-2.5 rounded-xl border border-[#E5E9E8] dark:border-[#354139] bg-[#F5F8F6] dark:bg-[#242C27] text-xs font-semibold text-[#172B2A] dark:text-[#F1F5F2]"
            >
              <Filter className="w-3.5 h-3.5 text-[#079B68] dark:text-[#4ADE9A]" />
              Filters
            </button>

            <select
              value={sort}
              onChange={(e) => setSort(e.target.value)}
              aria-label="Sort properties"
              className="px-3.5 py-2.5 rounded-xl border border-[#E5E9E8] dark:border-[#354139] bg-[#F5F8F6] dark:bg-[#242C27] text-xs font-semibold text-[#172B2A] dark:text-[#F1F5F2] focus:outline-none focus:ring-2 focus:ring-[#079B68]"
            >
              <option value="">Sort: Default</option>
              <option value="rent_asc">Rent: Low to High</option>
              <option value="rent_desc">Rent: High to Low</option>
            </select>
          </div>
        </div>

        {showFilters && (
          <div className="pt-4 border-t border-[#E5E9E8] dark:border-[#354139] grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-6 gap-3">
            <input
              type="text"
              value={city}
              onChange={(e) => setCity(e.target.value)}
              placeholder="City (e.g. Chennai)"
              className="px-3 py-2 rounded-xl border border-[#E5E9E8] dark:border-[#354139] bg-[#F5F8F6] dark:bg-[#242C27] text-xs"
            />
            <input
              type="text"
              value={locationFilter}
              onChange={(e) => setLocationFilter(e.target.value)}
              placeholder="Locality (e.g. T Nagar)"
              className="px-3 py-2 rounded-xl border border-[#E5E9E8] dark:border-[#354139] bg-[#F5F8F6] dark:bg-[#242C27] text-xs"
            />
            <select
              value={propertyType}
              onChange={(e) => setPropertyType(e.target.value)}
              className="px-3 py-2 rounded-xl border border-[#E5E9E8] dark:border-[#354139] bg-[#F5F8F6] dark:bg-[#242C27] text-xs"
            >
              <option value="">All Property Types</option>
              <option value="Apartment">Apartment</option>
              <option value="House">Independent House</option>
              <option value="Villa">Villa</option>
              <option value="Studio">Studio Apartment</option>
            </select>
            <select
              value={bhk}
              onChange={(e) => setBhk(e.target.value)}
              className="px-3 py-2 rounded-xl border border-[#E5E9E8] dark:border-[#354139] bg-[#F5F8F6] dark:bg-[#242C27] text-xs"
            >
              <option value="">Any BHK</option>
              <option value="1">1 BHK</option>
              <option value="2">2 BHK</option>
              <option value="3">3 BHK</option>
              <option value="4">4+ BHK</option>
            </select>
            <input
              type="number"
              min="0"
              value={minRent}
              onChange={(e) => setMinRent(e.target.value)}
              placeholder="Min Rent (₹)"
              className="px-3 py-2 rounded-xl border border-[#E5E9E8] dark:border-[#354139] bg-[#F5F8F6] dark:bg-[#242C27] text-xs"
            />
            <div className="flex gap-2">
              <input
                type="number"
                min="0"
                value={maxRent}
                onChange={(e) => setMaxRent(e.target.value)}
                placeholder="Max Rent (₹)"
                className="w-full px-3 py-2 rounded-xl border border-[#E5E9E8] dark:border-[#354139] bg-[#F5F8F6] dark:bg-[#242C27] text-xs"
              />
              <button
                type="button"
                onClick={resetFilters}
                title="Reset filters"
                className="p-2 rounded-xl border border-[#E5E9E8] dark:border-[#354139] text-[#5B6E6D] hover:text-red-600"
              >
                <X className="w-4 h-4" />
              </button>
            </div>
          </div>
        )}
      </div>

      {actionError && (
        <div className="mb-4">
          <ErrorBanner message={actionError} />
        </div>
      )}

      {propertiesQuery.isError && (
        <div className="mb-6">
          <ErrorBanner
            message={extractApiErrorMessage(propertiesQuery.error)}
            onRetry={() => void propertiesQuery.refetch()}
          />
        </div>
      )}

      {propertiesQuery.isLoading ? (
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
          {Array.from({ length: 6 }).map((_, idx) => (
            <SkeletonCard key={idx} />
          ))}
        </div>
      ) : properties.length === 0 ? (
        <EmptyState
          icon={Building2}
          title="No matching properties found"
          description="Try adjusting your search query, location, BHK, or rent range filters."
          action={
            <button
              type="button"
              onClick={resetFilters}
              className="px-4 py-2 rounded-xl bg-[#079B68] text-white text-sm font-semibold"
            >
              Reset Filters
            </button>
          }
        />
      ) : (
        <>
          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
            {properties.map((prop) => (
              <PropertyCard
                key={prop.id}
                property={prop}
                isFavorite={favoriteIds[prop.id] ?? prop.isFavorite}
                onToggleFavorite={(id) => favMutation.mutate(id)}
                showLandlordActions={isLandlord && myPropertiesOnly}
                onDelete={(p) => setPropertyToDelete(p)}
              />
            ))}
          </div>

          {pagination && pagination.totalPages > 1 && (
            <div className="mt-8 flex items-center justify-between border-t border-[#E5E9E8] dark:border-[#354139] pt-5">
              <p className="text-xs text-[#5B6E6D] dark:text-[#B0BBB5]">
                Page <strong>{pagination.page}</strong> of <strong>{pagination.totalPages}</strong> ({pagination.total} total)
              </p>
              <div className="flex items-center gap-2">
                <button
                  type="button"
                  disabled={page <= 1}
                  onClick={() => setPage((p) => Math.max(1, p - 1))}
                  className="inline-flex items-center gap-1 px-3 py-1.5 rounded-xl border border-[#E5E9E8] dark:border-[#354139] text-xs font-semibold disabled:opacity-40"
                >
                  <ChevronLeft className="w-4 h-4" />
                  Previous
                </button>
                <button
                  type="button"
                  disabled={!pagination.hasMore}
                  onClick={() => setPage((p) => p + 1)}
                  className="inline-flex items-center gap-1 px-3 py-1.5 rounded-xl border border-[#E5E9E8] dark:border-[#354139] text-xs font-semibold disabled:opacity-40"
                >
                  Next
                  <ChevronRight className="w-4 h-4" />
                </button>
              </div>
            </div>
          )}
        </>
      )}

      {/* Delete Confirmation Modal */}
      {propertyToDelete && (
        <div className="fixed inset-0 z-50 bg-black/50 flex items-center justify-center p-4">
          <div className="max-w-md w-full rounded-2xl bg-white dark:bg-[#1B211E] border border-[#E5E9E8] dark:border-[#354139] p-6 shadow-xl">
            <h3 className="text-lg font-bold text-[#172B2A] dark:text-[#F1F5F2]">Delete Property?</h3>
            <p className="mt-2 text-sm text-[#5B6E6D] dark:text-[#B0BBB5]">
              Are you sure you want to delete <strong>{propertyToDelete.name}</strong>? This removes it permanently from MySQL.
            </p>
            <div className="mt-6 flex justify-end gap-2.5">
              <button
                type="button"
                onClick={() => setPropertyToDelete(null)}
                className="px-4 py-2 rounded-xl border border-[#E5E9E8] dark:border-[#354139] text-sm font-semibold"
              >
                Cancel
              </button>
              <button
                type="button"
                disabled={deleteMutation.isPending}
                onClick={() => deleteMutation.mutate(propertyToDelete.id)}
                className="px-4 py-2 rounded-xl bg-red-600 hover:bg-red-700 text-white text-sm font-semibold disabled:opacity-60"
              >
                {deleteMutation.isPending ? 'Deleting...' : 'Delete'}
              </button>
            </div>
          </div>
        </div>
      )}
    </PageContainer>
  )
}
