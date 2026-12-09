import { NavLink } from 'react-router-dom'
import { useAuth } from '../../context/AuthContext'
import { BrandLogo } from '../common/BrandLogo'
import { getNavItemsForRole } from './navItems'

export function Sidebar() {
  const { user } = useAuth()
  const role = user?.role ?? 'TENANT'
  const navItems = getNavItemsForRole(role)
  const homeRoute = role === 'LANDLORD' ? '/landlord/dashboard' : '/tenant/dashboard'

  return (
    <aside className="hidden lg:flex lg:flex-col lg:w-64 lg:fixed lg:inset-y-0 bg-white dark:bg-[#1B211E] border-r border-[#E5E9E8] dark:border-[#354139] z-30">
      <div className="h-16 px-5 flex items-center border-b border-[#E5E9E8] dark:border-[#354139]">
        <BrandLogo to={homeRoute} showSubtitle />
      </div>

      <div className="px-4 py-3">
        <span className="inline-flex items-center px-2.5 py-1 rounded-full text-xs font-semibold bg-[#E8F8F1] text-[#057A52] dark:bg-[#1E3A2F] dark:text-[#4ADE9A]">
          {role === 'LANDLORD' ? 'Landlord Portal' : 'Tenant Portal'}
        </span>
      </div>

      <nav className="flex-1 px-3 pb-4 space-y-1 overflow-y-auto">
        {navItems.map((item) => {
          const Icon = item.icon
          return (
            <NavLink
              key={item.to}
              to={item.to}
              className={({ isActive }) =>
                `flex items-center gap-3 px-3 py-2.5 rounded-xl text-sm font-medium transition-colors ${
                  isActive
                    ? 'bg-[#E8F8F1] text-[#057A52] dark:bg-[#1E3A2F] dark:text-[#4ADE9A] font-semibold'
                    : 'text-[#5B6E6D] dark:text-[#B0BBB5] hover:bg-[#F5F8F6] dark:hover:bg-[#242C27] hover:text-[#172B2A] dark:hover:text-[#F1F5F2]'
                }`
              }
            >
              <Icon className="w-4 h-4 shrink-0" />
              <span>{item.label}</span>
            </NavLink>
          )
        })}
      </nav>
    </aside>
  )
}
