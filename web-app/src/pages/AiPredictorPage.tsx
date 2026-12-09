import { useState, type FormEvent } from 'react'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { Link } from 'react-router-dom'
import { Cpu, History, Loader2, Sparkles } from 'lucide-react'
import { aiService } from '../services/aiService'
import { extractApiErrorMessage } from '../services/apiClient'
import { PageContainer } from '../components/common/PageContainer'
import { ErrorBanner } from '../components/common/ErrorBanner'
import { EmptyState } from '../components/common/EmptyState'
import { SkeletonStatBox } from '../components/common/SkeletonCard'
import { TamilNaduLocationSelector, type SelectedLocationValue } from '../components/location/TamilNaduLocationSelector'
import type { Property, RentPredictionResult } from '../types/api'

const AMENITY_OPTIONS = ['Lift', 'Gym', 'Swimming Pool', 'Security', 'Clubhouse', 'Power Backup', 'Garden']

export function AiPredictorPage() {
  const queryClient = useQueryClient()

  const [location, setLocation] = useState<SelectedLocationValue>({
    state: 'Tamil Nadu',
    district: 'Chennai',
    city: 'Chennai',
    locality: 'Anna Nagar'
  })
  const [propertyType, setPropertyType] = useState('Apartment')
  const [bhk, setBhk] = useState(2)
  const [bathrooms, setBathrooms] = useState(2)
  const [areaSqft, setAreaSqft] = useState('1050')
  const [propertyAge, setPropertyAge] = useState('4')
  const [furnishing, setFurnishing] = useState('Semi-Furnished')
  const [parking, setParking] = useState('Covered')
  const [amenities, setAmenities] = useState<string[]>(['Lift', 'Security', 'Power Backup'])

  const [result, setResult] = useState<RentPredictionResult | null>(null)
  const [recommendations, setRecommendations] = useState<Property[]>([])
  const [formError, setFormError] = useState<string | null>(null)

  const historyQuery = useQuery({
    queryKey: ['ai', 'history'],
    queryFn: () => aiService.getPredictionHistory()
  })

  const predictMutation = useMutation({
    mutationFn: () =>
      aiService.predictRent({
        city: location.city.trim() || 'Chennai',
        locality: location.locality.trim() || location.district.trim() || 'Anna Nagar',
        property_type: propertyType,
        bhk,
        bathrooms,
        area_sqft: Number(areaSqft),
        furnishing,
        parking,
        property_age: Number(propertyAge || 0),
        amenities
      }),
    onSuccess: async (data) => {
      setResult(data)
      setFormError(null)
      void queryClient.invalidateQueries({ queryKey: ['ai', 'history'] })
      const recs = await aiService.getRecommendations({
        city: location.city.trim(),
        location: location.locality.trim(),
        property_type: propertyType,
        max_rent: Math.round(data.predictedRentAmount * 1.25),
        bedrooms: bhk,
        limit: 4
      })
      setRecommendations(recs)
    },
    onError: (err) => setFormError(extractApiErrorMessage(err))
  })

  const toggleAmenity = (item: string) => {
    setAmenities((prev) => (prev.includes(item) ? prev.filter((a) => a !== item) : [...prev, item]))
  }

  const handleSubmit = (e: FormEvent) => {
    e.preventDefault()
    if (predictMutation.isPending) return
    setFormError(null)
    const areaVal = Number(areaSqft)
    if (!Number.isFinite(areaVal) || areaVal < 100 || areaVal > 20000) {
      setFormError('Built-up area must be between 100 and 20,000 sq ft.')
      return
    }
    predictMutation.mutate()
  }

  const history = historyQuery.data ?? []

  return (
    <PageContainer
      title="AI Rent Predictor"
      subtitle="Estimate fair monthly rent in ₹ using our trained Random Forest ML model."
    >
      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        {/* Form */}
        <form
          onSubmit={handleSubmit}
          className="lg:col-span-2 rounded-2xl bg-white dark:bg-[#1B211E] border border-[#E5E9E8] dark:border-[#354139] p-6 shadow-card space-y-5"
        >
          {formError && <ErrorBanner message={formError} />}

          <div>
            <h2 className="text-sm font-bold mb-2">Location</h2>
            <TamilNaduLocationSelector value={location} onChange={setLocation} />
          </div>

          <div className="grid grid-cols-1 sm:grid-cols-3 gap-4">
            <div>
              <label className="block text-xs font-semibold mb-1.5">Property Type</label>
              <select
                value={propertyType}
                onChange={(e) => setPropertyType(e.target.value)}
                className="w-full px-3.5 py-2.5 rounded-xl border border-[#E5E9E8] dark:border-[#354139] bg-[#F5F8F6] dark:bg-[#242C27] text-sm"
              >
                {['Apartment', 'House', 'Villa', 'Studio'].map((t) => (
                  <option key={t} value={t}>
                    {t}
                  </option>
                ))}
              </select>
            </div>
            <div>
              <label className="block text-xs font-semibold mb-1.5">BHK</label>
              <select
                value={bhk}
                onChange={(e) => setBhk(Number(e.target.value))}
                className="w-full px-3.5 py-2.5 rounded-xl border border-[#E5E9E8] dark:border-[#354139] bg-[#F5F8F6] dark:bg-[#242C27] text-sm"
              >
                {[1, 2, 3, 4, 5].map((n) => (
                  <option key={n} value={n}>
                    {n} BHK
                  </option>
                ))}
              </select>
            </div>
            <div>
              <label className="block text-xs font-semibold mb-1.5">Bathrooms</label>
              <select
                value={bathrooms}
                onChange={(e) => setBathrooms(Number(e.target.value))}
                className="w-full px-3.5 py-2.5 rounded-xl border border-[#E5E9E8] dark:border-[#354139] bg-[#F5F8F6] dark:bg-[#242C27] text-sm"
              >
                {[1, 2, 3, 4, 5].map((n) => (
                  <option key={n} value={n}>
                    {n} Bath
                  </option>
                ))}
              </select>
            </div>
          </div>

          <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
            <div>
              <label className="block text-xs font-semibold mb-1.5">Built-up Area (sq ft) *</label>
              <input
                type="number"
                required
                min={100}
                max={20000}
                value={areaSqft}
                onChange={(e) => setAreaSqft(e.target.value)}
                className="w-full px-3.5 py-2.5 rounded-xl border border-[#E5E9E8] dark:border-[#354139] bg-[#F5F8F6] dark:bg-[#242C27] text-sm"
              />
            </div>
            <div>
              <label className="block text-xs font-semibold mb-1.5">Property Age (yrs)</label>
              <input
                type="number"
                min={0}
                max={100}
                value={propertyAge}
                onChange={(e) => setPropertyAge(e.target.value)}
                className="w-full px-3.5 py-2.5 rounded-xl border border-[#E5E9E8] dark:border-[#354139] bg-[#F5F8F6] dark:bg-[#242C27] text-sm"
              />
            </div>
            <div>
              <label className="block text-xs font-semibold mb-1.5">Furnishing</label>
              <select
                value={furnishing}
                onChange={(e) => setFurnishing(e.target.value)}
                className="w-full px-3.5 py-2.5 rounded-xl border border-[#E5E9E8] dark:border-[#354139] bg-[#F5F8F6] dark:bg-[#242C27] text-sm"
              >
                {['Furnished', 'Semi-Furnished', 'Unfurnished'].map((f) => (
                  <option key={f} value={f}>
                    {f}
                  </option>
                ))}
              </select>
            </div>
            <div>
              <label className="block text-xs font-semibold mb-1.5">Parking</label>
              <select
                value={parking}
                onChange={(e) => setParking(e.target.value)}
                className="w-full px-3.5 py-2.5 rounded-xl border border-[#E5E9E8] dark:border-[#354139] bg-[#F5F8F6] dark:bg-[#242C27] text-sm"
              >
                {['Covered', 'Open', 'None'].map((p) => (
                  <option key={p} value={p}>
                    {p}
                  </option>
                ))}
              </select>
            </div>
          </div>

          <div>
            <label className="block text-xs font-semibold mb-2">Amenities</label>
            <div className="flex flex-wrap gap-2">
              {AMENITY_OPTIONS.map((a) => {
                const active = amenities.includes(a)
                return (
                  <button
                    key={a}
                    type="button"
                    onClick={() => toggleAmenity(a)}
                    className={`px-3 py-1.5 rounded-xl text-xs font-semibold border transition-colors ${
                      active
                        ? 'bg-[#079B68] border-[#079B68] text-white'
                        : 'bg-[#F5F8F6] dark:bg-[#242C27] border-[#E5E9E8] dark:border-[#354139] text-[#5B6E6D] dark:text-[#B0BBB5]'
                    }`}
                  >
                    {a}
                  </button>
                )
              })}
            </div>
          </div>

          <button
            type="submit"
            disabled={predictMutation.isPending}
            className="inline-flex items-center gap-2 px-6 py-3 rounded-xl bg-[#079B68] hover:bg-[#057A52] text-white text-sm font-semibold disabled:opacity-60"
          >
            {predictMutation.isPending ? (
              <Loader2 className="w-4 h-4 animate-spin" />
            ) : (
              <Sparkles className="w-4 h-4" />
            )}
            Predict Monthly Rent
          </button>
        </form>

        {/* Result & Model Info */}
        <div className="space-y-5">
          {result ? (
            <div className="rounded-2xl bg-gradient-to-br from-[#079B68] to-[#057A52] text-white p-6 shadow-soft">
              <div className="flex items-center gap-2 text-xs font-semibold uppercase tracking-wider text-white/80">
                <Cpu className="w-4 h-4" />
                Random Forest ({result.modelVersion}) · {result.confidence} Confidence
              </div>
              <p className="mt-3 text-3xl font-extrabold">{result.predictedRent}/mo</p>
              <p className="mt-1 text-xs text-white/90">Estimated Range: {result.estimatedRange}</p>
              <p className="mt-3 text-xs text-white/90 leading-relaxed">{result.explanation}</p>
              <p className="mt-4 pt-3 border-t border-white/20 text-[11px] text-white/75">{result.disclaimer}</p>
            </div>
          ) : (
            <div className="rounded-2xl bg-white dark:bg-[#1B211E] border border-[#E5E9E8] dark:border-[#354139] p-6 shadow-card text-center">
              <Cpu className="w-8 h-8 text-[#079B68] mx-auto mb-2" />
              <h3 className="font-bold text-sm">Random Forest ML Ready</h3>
              <p className="text-xs text-[#5B6E6D] dark:text-[#B0BBB5] mt-1">
                Enter property attributes and click Predict Monthly Rent to run live inference.
              </p>
            </div>
          )}

          {recommendations.length > 0 && (
            <div className="rounded-2xl bg-white dark:bg-[#1B211E] border border-[#E5E9E8] dark:border-[#354139] p-5 shadow-card space-y-3">
              <h3 className="font-bold text-sm">Matching Properties</h3>
              {recommendations.map((p) => (
                <Link
                  key={p.id}
                  to={`/properties/${p.id}`}
                  className="block p-3 rounded-xl bg-[#F5F8F6] dark:bg-[#242C27] hover:border-[#079B68] border border-transparent transition-colors"
                >
                  <p className="font-semibold text-xs truncate">{p.name}</p>
                  <p className="text-[11px] text-[#079B68] dark:text-[#4ADE9A] font-bold mt-0.5">{p.rentAmount}</p>
                </Link>
              ))}
            </div>
          )}
        </div>
      </div>

      {/* Prediction History */}
      <div className="mt-8 rounded-2xl bg-white dark:bg-[#1B211E] border border-[#E5E9E8] dark:border-[#354139] p-6 shadow-card">
        <div className="flex items-center gap-2 mb-4">
          <History className="w-4 h-4 text-[#079B68]" />
          <h2 className="text-base font-bold">Prediction History</h2>
        </div>

        {historyQuery.isLoading ? (
          <div className="space-y-3">
            <SkeletonStatBox />
            <SkeletonStatBox />
          </div>
        ) : historyQuery.isError ? (
          <ErrorBanner
            message={extractApiErrorMessage(historyQuery.error)}
            onRetry={() => void historyQuery.refetch()}
          />
        ) : history.length === 0 ? (
          <EmptyState
            icon={History}
            title="No predictions yet"
            description="Your saved AI rent estimates will appear here."
          />
        ) : (
          <div className="grid grid-cols-1 md:grid-cols-2 gap-3">
            {history.map((h) => (
              <div
                key={h.id}
                className="p-4 rounded-xl bg-[#F5F8F6] dark:bg-[#242C27] flex items-center justify-between gap-3"
              >
                <div className="min-w-0">
                  <p className="font-semibold text-xs truncate">{h.summary}</p>
                  <p className="text-[11px] text-[#5B6E6D] dark:text-[#B0BBB5] mt-0.5">
                    {h.modelVersion} · {h.date}
                  </p>
                </div>
                <div className="text-right shrink-0">
                  <p className="font-bold text-sm text-[#079B68] dark:text-[#4ADE9A]">{h.predictedRent}</p>
                  <p className="text-[10px] text-[#5B6E6D] dark:text-[#B0BBB5]">{h.estimatedRange}</p>
                </div>
              </div>
            ))}
          </div>
        )}
      </div>
    </PageContainer>
  )
}
