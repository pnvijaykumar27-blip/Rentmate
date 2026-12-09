import { Link } from 'react-router-dom'
import { Building2, Edit3, Heart, MapPin, Trash2 } from 'lucide-react'
import { resolveBackendAssetUrl } from '../../config/env'
import type { Property } from '../../types/api'

interface PropertyCardProps {
  property: Property
  onToggleFavorite?: (id: string) => void
  isFavorite?: boolean
  showLandlordActions?: boolean
  onDelete?: (property: Property) => void
}

export function PropertyCard({
  property,
  onToggleFavorite,
  isFavorite,
  showLandlordActions = false,
  onDelete
}: PropertyCardProps) {
  const imgSrc = resolveBackendAssetUrl(property.imageUrl)
  const fav = isFavorite ?? Boolean(property.isFavorite)

  const statusStyles =
    property.status === 'Vacant'
      ? 'bg-emerald-100 text-emerald-800 dark:bg-emerald-950 dark:text-emerald-300'
      : property.status === 'Occupied'
      ? 'bg-blue-100 text-blue-800 dark:bg-blue-950 dark:text-blue-300'
      : 'bg-amber-100 text-amber-800 dark:bg-amber-950 dark:text-amber-300'

  return (
    <div className="rounded-2xl overflow-hidden bg-white dark:bg-[#1B211E] border border-[#E5E9E8] dark:border-[#354139] shadow-card flex flex-col hover:border-[#079B68]/50 dark:hover:border-[#4ADE9A]/50 transition-colors">
      <div className="h-44 bg-[#E8F8F1] dark:bg-[#242C27] relative overflow-hidden">
        <Link to={`/properties/${property.id}`} className="block w-full h-full">
          {imgSrc ? (
            <img
              src={imgSrc}
              alt={property.name}
              className="w-full h-full object-cover"
              loading="lazy"
            />
          ) : (
            <div className="w-full h-full flex items-center justify-center text-[#079B68] dark:text-[#4ADE9A]">
              <Building2 className="w-10 h-10 opacity-60" />
            </div>
          )}
        </Link>

        <span className={`absolute top-3 left-3 px-2.5 py-1 rounded-full text-xs font-semibold ${statusStyles}`}>
          {property.status}
        </span>

        {onToggleFavorite && (
          <button
            type="button"
            onClick={() => onToggleFavorite(property.id)}
            aria-label={fav ? 'Remove from favorites' : 'Save to favorites'}
            className="absolute top-3 right-3 w-8 h-8 rounded-full bg-white/90 dark:bg-[#1B211E]/90 flex items-center justify-center shadow-sm hover:scale-105 transition-transform"
          >
            <Heart
              className={`w-4 h-4 ${
                fav ? 'fill-red-500 text-red-500' : 'text-[#5B6E6D] dark:text-[#B0BBB5]'
              }`}
            />
          </button>
        )}
      </div>

      <div className="p-5 flex-1 flex flex-col justify-between">
        <div>
          <Link
            to={`/properties/${property.id}`}
            className="text-base font-bold text-[#172B2A] dark:text-[#F1F5F2] hover:text-[#079B68] dark:hover:text-[#4ADE9A] line-clamp-1"
          >
            {property.name}
          </Link>
          <p className="mt-1 flex items-center gap-1 text-xs text-[#5B6E6D] dark:text-[#B0BBB5]">
            <MapPin className="w-3.5 h-3.5 shrink-0 text-[#079B68] dark:text-[#4ADE9A]" />
            <span className="truncate">
              {property.address}, {property.city}
            </span>
          </p>

          <div className="mt-3 flex flex-wrap gap-1.5 text-[11px] font-medium text-[#5B6E6D] dark:text-[#B0BBB5]">
            {property.bedrooms ? (
              <span className="px-2 py-0.5 rounded-md bg-[#F5F8F6] dark:bg-[#242C27]">
                {property.bedrooms} BHK
              </span>
            ) : null}
            {property.propertyType ? (
              <span className="px-2 py-0.5 rounded-md bg-[#F5F8F6] dark:bg-[#242C27]">
                {property.propertyType}
              </span>
            ) : null}
            {property.furnishing ? (
              <span className="px-2 py-0.5 rounded-md bg-[#F5F8F6] dark:bg-[#242C27]">
                {property.furnishing}
              </span>
            ) : null}
          </div>
        </div>

        <div className="mt-4 pt-3 border-t border-[#E5E9E8] dark:border-[#354139] flex items-center justify-between gap-2">
          <span className="text-sm sm:text-base font-extrabold text-[#079B68] dark:text-[#4ADE9A]">
            {property.rentAmount}
          </span>

          {showLandlordActions ? (
            <div className="flex items-center gap-1.5">
              <Link
                to={`/properties/${property.id}/edit`}
                title="Edit Property"
                className="p-1.5 rounded-lg border border-[#E5E9E8] dark:border-[#354139] text-[#5B6E6D] dark:text-[#B0BBB5] hover:text-[#079B68] dark:hover:text-[#4ADE9A] hover:bg-[#F5F8F6] dark:hover:bg-[#242C27]"
              >
                <Edit3 className="w-4 h-4" />
              </Link>
              {onDelete && (
                <button
                  type="button"
                  onClick={() => onDelete(property)}
                  title="Delete Property"
                  className="p-1.5 rounded-lg border border-[#E5E9E8] dark:border-[#354139] text-red-600 dark:text-[#F87171] hover:bg-red-50 dark:hover:bg-[#451A1A]/40"
                >
                  <Trash2 className="w-4 h-4" />
                </button>
              )}
            </div>
          ) : (
            <Link
              to={`/properties/${property.id}`}
              className="text-xs font-semibold text-[#172B2A] dark:text-[#F1F5F2] hover:text-[#079B68] dark:hover:text-[#4ADE9A]"
            >
              Details →
            </Link>
          )}
        </div>
      </div>
    </div>
  )
}
