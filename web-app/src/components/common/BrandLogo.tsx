import { Building2 } from 'lucide-react'
import { Link } from 'react-router-dom'

interface BrandLogoProps {
  to?: string
  showSubtitle?: boolean
}

export function BrandLogo({ to = '/', showSubtitle = false }: BrandLogoProps) {
  return (
    <Link to={to} className="inline-flex items-center gap-3 group focus:outline-none">
      <div className="w-10 h-10 rounded-xl bg-[#079B68] flex items-center justify-center text-white shadow-sm group-hover:bg-[#057A52] transition-colors">
        <Building2 className="w-5 h-5" />
      </div>
      <div>
        <div className="flex items-center gap-1.5">
          <span className="text-xl font-extrabold tracking-tight text-[#172B2A] dark:text-[#F1F5F2]">
            RentMate
          </span>
          <span className="px-2 py-0.5 text-xs font-extrabold rounded-md bg-[#079B68] text-white">
            AI
          </span>
        </div>
        {showSubtitle && (
          <p className="text-[11px] font-medium text-[#5B6E6D] dark:text-[#B0BBB5] leading-tight">
            Smart Rental Management
          </p>
        )}
      </div>
    </Link>
  )
}
