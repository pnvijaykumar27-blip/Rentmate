import { NavLink } from 'react-router-dom'
import { X } from 'lucide-react'
import { useAuth } from '../../context/AuthContext'
import { BrandLogo } from '../common/BrandLogo'
import { getNavItemsForRole } from './navItems'

interface MobileNavProps {
  open: boolean
  onClose: () => void
}

export function MobileNav({ open, onClose }: MobileNavProps) {
  const { user } = useAuth()
  const role = user?.role ?? 'TENANT'
  const navItems = getNavItemsForRole(role)
  const homeRoute = role === 'LANDLORD' ? '/landlord/dashboard' : '/tenant/dashboard'

  if (!open) return null

  return (
    <div className="fixed inset-0 z-50 lg:hidden flex">
      <div
        className="fixed inset-0 bg-black/50"
        onClick={onClose}
        aria-hidden="true"
      />
      <div className="relative w-72 max-w-[85vw] bg-white dark:bg-[#1B211E] h-full flex flex-col border-r border-[#E5E9E8] dark:border-[#354139] shadow-xl">
        <div className="h-16 px-4 flex items-center justify-between border-b border-[#E5E9E8] dark:border-[#354139]">
          <BrandLogo to={homeRoute} />
          <button
            type="button"
            onClick={onClose}
            aria-label="Close navigation menu"
            className="p-2 rounded-xl text-[#5B6E6D] dark:text-[#B0BBB5] hover:bg-[#F5F8F6] dark:hover:bg-[#242C27]"
          >
            <X className="w-5 h-5" />
          </button>
        </div>

        <nav className="flex-1 p-3 space-y-1 overflow-y-auto">
          {navItems.map((item) => {
            const Icon = item.icon
            return (
              <NavLink
                key={item.to}
                to={item.to}
                onClick={onClose}
                className={({ isActive }) =>
                  `flex items-center gap-3 px-3 py-2.5 rounded-xl text-sm font-medium transition-colors ${
                    isActive
                      ? 'bg-[#E8F8F1] text-[#057A52] dark:bg-[#1E3A2F] dark:text-[#4ADE9A] font-semibold'
                      : 'text-[#5B6E6D] dark:text-[#B0BBB5] hover:bg-[#F5F8F6] dark:hover:bg-[#242C27]'
                  }`
                }
              >
                <Icon className="w-4 h-4 shrink-0" />
                <span>{item.label}</span>
              </NavLink>
            )
          })}
        </nav>
      </div>
    </div>
  )
}
