import { useEffect, useState, type ChangeEvent, type FormEvent } from 'react'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { Link, useNavigate, useParams } from 'react-router-dom'
import { ArrowLeft, ImagePlus, Loader2 } from 'lucide-react'
import { useAuth } from '../context/AuthContext'
import { propertyService } from '../services/propertyService'
import { extractApiErrorMessage } from '../services/apiClient'
import { resolveBackendAssetUrl } from '../config/env'
import { PageContainer } from '../components/common/PageContainer'
import { LoadingSpinner } from '../components/common/LoadingSpinner'
import { ErrorBanner } from '../components/common/ErrorBanner'
import {
  TamilNaduLocationSelector,
  type SelectedLocationValue
} from '../components/location/TamilNaduLocationSelector'

export function PropertyFormPage() {
  const { id } = useParams<{ id: string }>()
  const isEdit = Boolean(id)
  const { user } = useAuth()
  const navigate = useNavigate()
  const queryClient = useQueryClient()

  const detailQuery = useQuery({
    queryKey: ['properties', 'detail', id],
    queryFn: () => propertyService.getPropertyDetail(id!),
    enabled: isEdit
  })

  const [title, setTitle] = useState('')
  const [address, setAddress] = useState('')
  const [city, setCity] = useState('Chennai')
  const [unitNumber, setUnitNumber] = useState('')
  const [rentAmount, setRentAmount] = useState('')
  const [depositAmount, setDepositAmount] = useState('0')
  const [status, setStatus] = useState('Vacant')
  const [propertyType, setPropertyType] = useState('Apartment')
  const [bhk, setBhk] = useState('2')
  const [bathrooms, setBathrooms] = useState('2')
  const [areaSqft, setAreaSqft] = useState('1100')
  const [furnishing, setFurnishing] = useState('Semi-Furnished')
  const [parking, setParking] = useState('Covered')
  const [description, setDescription] = useState('')
  const [amenities, setAmenities] = useState('Lift, Power Backup, Security')

  const [locSelector, setLocSelector] = useState<SelectedLocationValue>({
    state: 'Tamil Nadu',
    district: '',
    city: '',
    locality: ''
  })

  const [photoFile, setPhotoFile] = useState<File | null>(null)
  const [photoPreview, setPhotoPreview] = useState<string>('')
  const [formError, setFormError] = useState<string | null>(null)

  useEffect(() => {
    if (isEdit && detailQuery.data) {
      const p = detailQuery.data
      setTitle(p.name)
      setAddress(p.address)
      setCity(p.city)
      setUnitNumber(p.unitNumber || '')
      setRentAmount(p.rentAmount.replace(/[^0-9.]/g, ''))
      setDepositAmount(p.depositAmount.replace(/[^0-9.]/g, '') || '0')
      setStatus(p.status || 'Vacant')
      setPropertyType(p.propertyType || 'Apartment')
      setBhk(String(p.bedrooms || 2))
      setBathrooms(String(p.bathrooms || 2))
      setAreaSqft(String(p.areaSqFt || 1000))
      setFurnishing(p.furnishing || 'Semi-Furnished')
      setParking(p.parking || 'Covered')
      setDescription(p.description || '')
      setAmenities(p.amenities || '')
      if (p.imageUrl) {
        setPhotoPreview(resolveBackendAssetUrl(p.imageUrl))
      }
    }
  }, [isEdit, detailQuery.data])

  const handleLocationChange = (next: SelectedLocationValue) => {
    setLocSelector(next)
    if (next.city) setCity(next.city)
    if (next.locality && !address) {
      setAddress(next.locality)
    } else if (next.locality) {
      setAddress(next.locality)
    }
  }

  const handleFileChange = (e: ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0]
    if (!file) return
    setPhotoFile(file)
    setPhotoPreview(URL.createObjectURL(file))
  }

  const mutation = useMutation({
    mutationFn: async () => {
      const payload = {
        title: title.trim(),
        address: address.trim(),
        city: city.trim(),
        unit_number: unitNumber.trim(),
        rent_amount: Number(rentAmount),
        deposit_amount: Number(depositAmount || 0),
        description: description.trim(),
        status,
        property_type: propertyType,
        bhk: Number(bhk),
        bathrooms: Number(bathrooms),
        area_sqft: Number(areaSqft),
        furnishing,
        parking,
        amenities: amenities.trim(),
        landlord_name: user?.name,
        landlord_phone: user?.phone,
        photoFile
      }

      if (isEdit && id) {
        await propertyService.updateProperty(id, payload)
        return id
      }
      const created = await propertyService.createProperty(payload)
      return created.id
    },
    onSuccess: (targetId) => {
      void queryClient.invalidateQueries({ queryKey: ['properties'] })
      void queryClient.invalidateQueries({ queryKey: ['landlord'] })
      navigate(`/properties/${targetId}`)
    },
    onError: (err) => setFormError(extractApiErrorMessage(err))
  })

  const handleSubmit = (e: FormEvent) => {
    e.preventDefault()
    if (mutation.isPending) return
    setFormError(null)

    if (!title.trim() || !address.trim() || !city.trim() || Number(rentAmount) <= 0) {
      setFormError('Title, address, city, and a positive monthly rent amount are required.')
      return
    }
    mutation.mutate()
  }

  if (isEdit && detailQuery.isLoading) {
    return (
      <PageContainer>
        <LoadingSpinner label="Loading property for editing..." />
      </PageContainer>
    )
  }

  return (
    <PageContainer
      title={isEdit ? 'Edit Property' : 'Add New Property'}
      subtitle="Saved directly to the shared MySQL database and visible on Android immediately."
      actions={
        <Link
          to="/properties"
          className="inline-flex items-center gap-1.5 px-3.5 py-2 rounded-xl border border-[#E5E9E8] dark:border-[#354139] text-sm font-semibold"
        >
          <ArrowLeft className="w-4 h-4" />
          Back
        </Link>
      }
    >
      <form
        onSubmit={handleSubmit}
        className="rounded-2xl bg-white dark:bg-[#1B211E] border border-[#E5E9E8] dark:border-[#354139] p-6 sm:p-8 shadow-card space-y-6"
      >
        {formError && <ErrorBanner message={formError} />}

        <TamilNaduLocationSelector value={locSelector} onChange={handleLocationChange} />

        <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
          <div>
            <label htmlFor="prop-title" className="block text-xs font-semibold mb-1.5">
              Property Title *
            </label>
            <input
              id="prop-title"
              type="text"
              required
              value={title}
              onChange={(e) => setTitle(e.target.value)}
              placeholder="e.g. Emerald Residency 2BHK"
              className="w-full px-3.5 py-2.5 rounded-xl border border-[#E5E9E8] dark:border-[#354139] bg-[#F5F8F6] dark:bg-[#242C27] text-sm"
            />
          </div>

          <div>
            <label htmlFor="prop-city" className="block text-xs font-semibold mb-1.5">
              City *
            </label>
            <input
              id="prop-city"
              type="text"
              required
              value={city}
              onChange={(e) => setCity(e.target.value)}
              placeholder="e.g. Chennai, Coimbatore"
              className="w-full px-3.5 py-2.5 rounded-xl border border-[#E5E9E8] dark:border-[#354139] bg-[#F5F8F6] dark:bg-[#242C27] text-sm"
            />
          </div>

          <div>
            <label htmlFor="prop-address" className="block text-xs font-semibold mb-1.5">
              Street / Locality Address *
            </label>
            <input
              id="prop-address"
              type="text"
              required
              value={address}
              onChange={(e) => setAddress(e.target.value)}
              placeholder="e.g. Anna Nagar West"
              className="w-full px-3.5 py-2.5 rounded-xl border border-[#E5E9E8] dark:border-[#354139] bg-[#F5F8F6] dark:bg-[#242C27] text-sm"
            />
          </div>

          <div>
            <label htmlFor="prop-unit" className="block text-xs font-semibold mb-1.5">
              Unit / Flat Number
            </label>
            <input
              id="prop-unit"
              type="text"
              value={unitNumber}
              onChange={(e) => setUnitNumber(e.target.value)}
              placeholder="e.g. Flat 3B"
              className="w-full px-3.5 py-2.5 rounded-xl border border-[#E5E9E8] dark:border-[#354139] bg-[#F5F8F6] dark:bg-[#242C27] text-sm"
            />
          </div>

          <div>
            <label htmlFor="prop-rent" className="block text-xs font-semibold mb-1.5">
              Monthly Rent (₹) *
            </label>
            <input
              id="prop-rent"
              type="number"
              required
              min="1"
              value={rentAmount}
              onChange={(e) => setRentAmount(e.target.value)}
              placeholder="25000"
              className="w-full px-3.5 py-2.5 rounded-xl border border-[#E5E9E8] dark:border-[#354139] bg-[#F5F8F6] dark:bg-[#242C27] text-sm"
            />
          </div>

          <div>
            <label htmlFor="prop-deposit" className="block text-xs font-semibold mb-1.5">
              Security Deposit (₹)
            </label>
            <input
              id="prop-deposit"
              type="number"
              min="0"
              value={depositAmount}
              onChange={(e) => setDepositAmount(e.target.value)}
              className="w-full px-3.5 py-2.5 rounded-xl border border-[#E5E9E8] dark:border-[#354139] bg-[#F5F8F6] dark:bg-[#242C27] text-sm"
            />
          </div>
        </div>

        <div className="grid grid-cols-2 sm:grid-cols-3 lg:grid-cols-6 gap-3">
          <div>
            <label className="block text-xs font-semibold mb-1.5">Status</label>
            <select
              value={status}
              onChange={(e) => setStatus(e.target.value)}
              className="w-full px-3 py-2.5 rounded-xl border border-[#E5E9E8] dark:border-[#354139] bg-[#F5F8F6] dark:bg-[#242C27] text-xs font-medium"
            >
              <option value="Vacant">Vacant</option>
              <option value="Occupied">Occupied</option>
              <option value="Maintenance">Maintenance</option>
            </select>
          </div>
          <div>
            <label className="block text-xs font-semibold mb-1.5">Type</label>
            <select
              value={propertyType}
              onChange={(e) => setPropertyType(e.target.value)}
              className="w-full px-3 py-2.5 rounded-xl border border-[#E5E9E8] dark:border-[#354139] bg-[#F5F8F6] dark:bg-[#242C27] text-xs font-medium"
            >
              <option value="Apartment">Apartment</option>
              <option value="Independent House">Independent House</option>
              <option value="Villa">Villa</option>
              <option value="Studio Apartment">Studio</option>
            </select>
          </div>
          <div>
            <label className="block text-xs font-semibold mb-1.5">BHK</label>
            <input
              type="number"
              min="1"
              max="10"
              value={bhk}
              onChange={(e) => setBhk(e.target.value)}
              className="w-full px-3 py-2.5 rounded-xl border border-[#E5E9E8] dark:border-[#354139] bg-[#F5F8F6] dark:bg-[#242C27] text-xs"
            />
          </div>
          <div>
            <label className="block text-xs font-semibold mb-1.5">Bathrooms</label>
            <input
              type="number"
              min="1"
              max="10"
              value={bathrooms}
              onChange={(e) => setBathrooms(e.target.value)}
              className="w-full px-3 py-2.5 rounded-xl border border-[#E5E9E8] dark:border-[#354139] bg-[#F5F8F6] dark:bg-[#242C27] text-xs"
            />
          </div>
          <div>
            <label className="block text-xs font-semibold mb-1.5">Area (sq ft)</label>
            <input
              type="number"
              min="100"
              value={areaSqft}
              onChange={(e) => setAreaSqft(e.target.value)}
              className="w-full px-3 py-2.5 rounded-xl border border-[#E5E9E8] dark:border-[#354139] bg-[#F5F8F6] dark:bg-[#242C27] text-xs"
            />
          </div>
          <div>
            <label className="block text-xs font-semibold mb-1.5">Furnishing</label>
            <select
              value={furnishing}
              onChange={(e) => setFurnishing(e.target.value)}
              className="w-full px-3 py-2.5 rounded-xl border border-[#E5E9E8] dark:border-[#354139] bg-[#F5F8F6] dark:bg-[#242C27] text-xs font-medium"
            >
              <option value="Unfurnished">Unfurnished</option>
              <option value="Semi-Furnished">Semi-Furnished</option>
              <option value="Fully Furnished">Fully Furnished</option>
            </select>
          </div>
        </div>

        <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
          <div>
            <label className="block text-xs font-semibold mb-1.5">Parking</label>
            <select
              value={parking}
              onChange={(e) => setParking(e.target.value)}
              className="w-full px-3.5 py-2.5 rounded-xl border border-[#E5E9E8] dark:border-[#354139] bg-[#F5F8F6] dark:bg-[#242C27] text-sm"
            >
              <option value="Covered">Covered</option>
              <option value="Open">Open</option>
              <option value="None">None</option>
            </select>
          </div>
          <div>
            <label className="block text-xs font-semibold mb-1.5">Amenities (comma-separated)</label>
            <input
              type="text"
              value={amenities}
              onChange={(e) => setAmenities(e.target.value)}
              placeholder="Lift, Gym, Security, Power Backup"
              className="w-full px-3.5 py-2.5 rounded-xl border border-[#E5E9E8] dark:border-[#354139] bg-[#F5F8F6] dark:bg-[#242C27] text-sm"
            />
          </div>
        </div>

        <div>
          <label className="block text-xs font-semibold mb-1.5">Description</label>
          <textarea
            rows={3}
            value={description}
            onChange={(e) => setDescription(e.target.value)}
            placeholder="Describe key highlights, proximity to metro/schools, and house rules..."
            className="w-full px-3.5 py-2.5 rounded-xl border border-[#E5E9E8] dark:border-[#354139] bg-[#F5F8F6] dark:bg-[#242C27] text-sm"
          />
        </div>

        {/* Image Upload */}
        <div>
          <label className="block text-xs font-semibold mb-1.5">Property Photo (JPG / PNG / WEBP)</label>
          <div className="flex flex-col sm:flex-row items-start sm:items-center gap-4">
            <label className="cursor-pointer inline-flex items-center gap-2 px-4 py-2.5 rounded-xl border border-dashed border-[#079B68] text-[#079B68] dark:text-[#4ADE9A] text-sm font-semibold hover:bg-[#E8F8F1]/50 dark:hover:bg-[#1E3A2F]/40">
              <ImagePlus className="w-4 h-4" />
              {photoFile ? photoFile.name : 'Choose Image File'}
              <input type="file" accept="image/jpeg,image/png,image/webp" onChange={handleFileChange} className="hidden" />
            </label>

            {photoPreview && (
              <img
                src={photoPreview}
                alt="Property preview"
                className="w-28 h-20 rounded-xl object-cover border border-[#E5E9E8] dark:border-[#354139]"
              />
            )}
          </div>
        </div>

        <div className="pt-2 flex justify-end gap-3">
          <Link
            to="/properties"
            className="px-5 py-2.5 rounded-xl border border-[#E5E9E8] dark:border-[#354139] text-sm font-semibold"
          >
            Cancel
          </Link>
          <button
            type="submit"
            disabled={mutation.isPending}
            className="inline-flex items-center gap-2 px-6 py-2.5 rounded-xl bg-[#079B68] hover:bg-[#057A52] text-white text-sm font-semibold disabled:opacity-60"
          >
            {mutation.isPending && <Loader2 className="w-4 h-4 animate-spin" />}
            {isEdit ? 'Save Changes' : 'Publish Property'}
          </button>
        </div>
      </form>
    </PageContainer>
  )
}
