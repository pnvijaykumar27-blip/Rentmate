import { useState } from 'react'
import { useQuery } from '@tanstack/react-query'
import { MapPin, Search } from 'lucide-react'
import { propertyService } from '../services/propertyService'
import { locationService } from '../services/locationService'
import { extractApiErrorMessage } from '../services/apiClient'
import { useDebounce } from '../hooks/useDebounce'
import { PageContainer } from '../components/common/PageContainer'
import { ErrorBanner } from '../components/common/ErrorBanner'
import { EmptyState } from '../components/common/EmptyState'
import { SkeletonCard } from '../components/common/SkeletonCard'
import { PropertyCard } from '../components/properties/PropertyCard'
import {
  TamilNaduLocationSelector,
  type SelectedLocationValue
} from '../components/location/TamilNaduLocationSelector'

export function LocationSearchPage() {
  const [loc, setLoc] = useState<SelectedLocationValue>({
    state: 'Tamil Nadu',
    district: '',
    city: '',
    locality: ''
  })
  const [quickQuery, setQuickQuery] = useState('')
  const debouncedQuick = useDebounce(quickQuery, 300)

  const autocompleteQuery = useQuery({
    queryKey: ['locations', 'search', debouncedQuick],
    queryFn: () => locationService.searchLocations(debouncedQuick, loc.state),
    enabled: debouncedQuick.trim().length >= 2
  })

  const propertiesQuery = useQuery({
    queryKey: ['properties', 'by-location', loc.city, loc.locality],
    queryFn: () =>
      propertyService.getProperties({
        city: loc.city || undefined,
        location: loc.locality || undefined,
        limit: 12,
        page: 1
      })
  })

  const properties = propertiesQuery.data?.properties ?? []

  return (
    <PageContainer
      title="Search Tamil Nadu Locations"
      subtitle="Explore rentals across Chennai, Poonamallee, T Nagar, Anna Nagar, Tambaram, Coimbatore, Madurai, Trichy, Salem, Vellore & Tirunelveli."
    >
      <div className="rounded-2xl bg-white dark:bg-[#1B211E] border border-[#E5E9E8] dark:border-[#354139] p-6 shadow-card space-y-5 mb-8">
        <TamilNaduLocationSelector value={loc} onChange={setLoc} />

        {/* Quick Autocomplete Search */}
        <div className="pt-4 border-t border-[#E5E9E8] dark:border-[#354139] relative">
          <label className="block text-xs font-semibold mb-1.5">
            Quick Location Autocomplete
          </label>
          <div className="relative">
            <Search className="w-4 h-4 text-[#5B6E6D] absolute left-3.5 top-1/2 -translate-y-1/2" />
            <input
              type="text"
              value={quickQuery}
              onChange={(e) => setQuickQuery(e.target.value)}
              placeholder="Type a Tamil Nadu locality or city (e.g. Poonamallee, T Nagar, Coimbatore)..."
              className="w-full pl-10 pr-4 py-2.5 rounded-xl border border-[#E5E9E8] dark:border-[#354139] bg-[#F5F8F6] dark:bg-[#242C27] text-sm"
            />
          </div>

          {(autocompleteQuery.data?.length ?? 0) > 0 && (
            <div className="mt-2 flex flex-wrap gap-2">
              {autocompleteQuery.data!.slice(0, 8).map((item) => (
                <button
                  key={item.id}
                  type="button"
                  onClick={() => {
                    setLoc({
                      state: item.state,
                      district: item.district,
                      city: item.city,
                      locality: item.locality
                    })
                    setQuickQuery('')
                  }}
                  className="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-full text-xs font-medium bg-[#E8F8F1] dark:bg-[#1E3A2F] text-[#057A52] dark:text-[#4ADE9A] hover:opacity-90"
                >
                  <MapPin className="w-3 h-3" />
                  {item.locality ? `${item.locality}, ${item.city}` : item.city} ({item.district})
                </button>
              ))}
            </div>
          )}
        </div>
      </div>

      {propertiesQuery.isError && (
        <div className="mb-6">
          <ErrorBanner
            message={extractApiErrorMessage(propertiesQuery.error)}
            onRetry={() => void propertiesQuery.refetch()}
          />
        </div>
      )}

      <div className="mb-4 flex items-center justify-between">
        <h2 className="text-lg font-bold text-[#172B2A] dark:text-[#F1F5F2]">
          {loc.locality || loc.city
            ? `Properties in ${[loc.locality, loc.city].filter(Boolean).join(', ')}`
            : 'All Available Properties'}
        </h2>
        <span className="text-xs text-[#5B6E6D] dark:text-[#B0BBB5]">{properties.length} shown</span>
      </div>

      {propertiesQuery.isLoading ? (
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
          {Array.from({ length: 3 }).map((_, i) => (
            <SkeletonCard key={i} />
          ))}
        </div>
      ) : properties.length === 0 ? (
        <EmptyState
          icon={MapPin}
          title="No properties in this selected location"
          description="Try choosing a broader city or district above."
        />
      ) : (
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
          {properties.map((p) => (
            <PropertyCard key={p.id} property={p} />
          ))}
        </div>
      )}
    </PageContainer>
  )
}
