import { useState } from 'react'
import { useQuery } from '@tanstack/react-query'
import { ChevronDown, Loader2, MapPin, Search, X } from 'lucide-react'
import { locationService } from '../../services/locationService'

export interface SelectedLocationValue {
  state: string
  district: string
  city: string
  locality: string
}

interface SearchableDropdownProps {
  label: string
  value: string
  options: string[]
  placeholder: string
  disabled?: boolean
  loading?: boolean
  onChange: (value: string) => void
}

function SearchableDropdown({
  label,
  value,
  options,
  placeholder,
  disabled = false,
  loading = false,
  onChange
}: SearchableDropdownProps) {
  const [open, setOpen] = useState(false)
  const [filterText, setFilterText] = useState('')

  const filteredOptions = options.filter((opt) =>
    opt.toLowerCase().includes(filterText.trim().toLowerCase())
  )

  return (
    <div className="relative">
      <label className="block text-xs font-semibold text-[#172B2A] dark:text-[#F1F5F2] mb-1.5">
        {label}
      </label>
      <button
        type="button"
        disabled={disabled}
        onClick={() => setOpen((prev) => !prev)}
        className="w-full px-3.5 py-2.5 rounded-xl border border-[#E5E9E8] dark:border-[#354139] bg-[#F5F8F6] dark:bg-[#242C27] text-sm text-left flex items-center justify-between gap-2 disabled:opacity-50 focus:outline-none focus:ring-2 focus:ring-[#079B68]"
      >
        <span className={value ? 'text-[#172B2A] dark:text-[#F1F5F2] font-medium truncate' : 'text-[#5B6E6D] dark:text-[#B0BBB5]'}>
          {value || placeholder}
        </span>
        <span className="flex items-center gap-1 shrink-0">
          {loading && <Loader2 className="w-3.5 h-3.5 animate-spin text-[#079B68]" />}
          {value && !disabled && (
            <span
              role="button"
              tabIndex={0}
              onClick={(e) => {
                e.stopPropagation()
                onChange('')
                setFilterText('')
              }}
              onKeyDown={(e) => {
                if (e.key === 'Enter') {
                  e.stopPropagation()
                  onChange('')
                }
              }}
              className="p-0.5 rounded hover:bg-[#E5E9E8] dark:hover:bg-[#354139]"
            >
              <X className="w-3.5 h-3.5 text-[#5B6E6D]" />
            </span>
          )}
          <ChevronDown className="w-4 h-4 text-[#5B6E6D]" />
        </span>
      </button>

      {open && !disabled && (
        <div className="absolute z-40 mt-1.5 w-full rounded-xl bg-white dark:bg-[#1B211E] border border-[#E5E9E8] dark:border-[#354139] shadow-lg overflow-hidden">
          <div className="p-2 border-b border-[#E5E9E8] dark:border-[#354139] flex items-center gap-2">
            <Search className="w-3.5 h-3.5 text-[#5B6E6D]" />
            <input
              type="text"
              value={filterText}
              onChange={(e) => setFilterText(e.target.value)}
              placeholder={`Filter ${label.toLowerCase()}...`}
              autoFocus
              className="w-full bg-transparent text-xs text-[#172B2A] dark:text-[#F1F5F2] focus:outline-none"
            />
          </div>
          <div className="max-h-52 overflow-y-auto py-1">
            {loading ? (
              <p className="px-3 py-3 text-xs text-[#5B6E6D] text-center">Loading...</p>
            ) : filteredOptions.length === 0 ? (
              <p className="px-3 py-3 text-xs text-[#5B6E6D] text-center">No matching options</p>
            ) : (
              filteredOptions.map((opt) => (
                <button
                  key={opt}
                  type="button"
                  onClick={() => {
                    onChange(opt)
                    setFilterText('')
                    setOpen(false)
                  }}
                  className={`w-full text-left px-3.5 py-2 text-xs transition-colors ${
                    opt === value
                      ? 'bg-[#E8F8F1] dark:bg-[#1E3A2F] text-[#057A52] dark:text-[#4ADE9A] font-semibold'
                      : 'text-[#172B2A] dark:text-[#F1F5F2] hover:bg-[#F5F8F6] dark:hover:bg-[#242C27]'
                  }`}
                >
                  {opt}
                </button>
              ))
            )}
          </div>
        </div>
      )}
    </div>
  )
}

interface TamilNaduLocationSelectorProps {
  value: SelectedLocationValue
  onChange: (next: SelectedLocationValue) => void
}

export function TamilNaduLocationSelector({ value, onChange }: TamilNaduLocationSelectorProps) {
  const { data: states = ['Tamil Nadu'], isLoading: loadingStates } = useQuery({
    queryKey: ['locations', 'states'],
    queryFn: () => locationService.getStates(),
    staleTime: 1000 * 60 * 30
  })

  const { data: districts = [], isLoading: loadingDistricts } = useQuery({
    queryKey: ['locations', 'districts', value.state],
    queryFn: () => locationService.getDistricts(value.state),
    enabled: Boolean(value.state),
    staleTime: 1000 * 60 * 15
  })

  const { data: cities = [], isLoading: loadingCities } = useQuery({
    queryKey: ['locations', 'cities', value.state, value.district],
    queryFn: () => locationService.getCities(value.state, value.district),
    enabled: Boolean(value.state),
    staleTime: 1000 * 60 * 15
  })

  const { data: localities = [], isLoading: loadingLocalities } = useQuery({
    queryKey: ['locations', 'localities', value.state, value.district, value.city],
    queryFn: () => locationService.getLocalities(value.state, value.city, value.district),
    enabled: Boolean(value.state && (value.city || value.district)),
    staleTime: 1000 * 60 * 15
  })

  return (
    <div className="space-y-3">
      <div className="flex items-center gap-1.5 text-xs font-semibold text-[#079B68] dark:text-[#4ADE9A]">
        <MapPin className="w-3.5 h-3.5" />
        Tamil Nadu Dependent Location Selector (Live MySQL Records)
      </div>

      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-3">
        <SearchableDropdown
          label="State"
          value={value.state}
          options={states}
          placeholder="Select State"
          loading={loadingStates}
          onChange={(state) => onChange({ state: state || 'Tamil Nadu', district: '', city: '', locality: '' })}
        />

        <SearchableDropdown
          label="District"
          value={value.district}
          options={districts}
          placeholder="Select District"
          disabled={!value.state}
          loading={loadingDistricts}
          onChange={(district) => onChange({ ...value, district, city: '', locality: '' })}
        />

        <SearchableDropdown
          label="City"
          value={value.city}
          options={cities}
          placeholder="Select City"
          disabled={!value.state}
          loading={loadingCities}
          onChange={(city) => onChange({ ...value, city, locality: '' })}
        />

        <SearchableDropdown
          label="Locality"
          value={value.locality}
          options={localities}
          placeholder="Select Locality"
          disabled={!value.city && !value.district}
          loading={loadingLocalities}
          onChange={(locality) => onChange({ ...value, locality })}
        />
      </div>
    </div>
  )
}
