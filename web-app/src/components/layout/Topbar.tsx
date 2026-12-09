import { useEffect, useRef, useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { Bell, ChevronDown, LogOut, Menu, Settings, User as UserIcon } from 'lucide-react'
import { useAuth } from '../../context/AuthContext'
import { resolveBackendAssetUrl } from '../../config/env'
import { ThemeToggle } from '../common/ThemeToggle'
import { BrandLogo } from '../common/BrandLogo'

interface TopbarProps {
  onOpenMobileMenu: () => void
}

export function Topbar({ onOpenMobileMenu }: TopbarProps) {
  const { user, logout } = useAuth()
  const navigate = useNavigate()
  const [menuOpen, setMenuOpen] = useState(false)
  const menuRef = useRef<HTMLDivElement>(null)

  useEffect(() => {
    const handleClickOutside = (e: MouseEvent) => {
      if (menuRef.current && !menuRef.current.contains(e.target as Node)) {
        setMenuOpen(false)
      }
    }
    document.addEventListener('mousedown', handleClickOutside)
    return () => document.removeEventListener('mousedown', handleClickOutside)
  }, [])

  const handleLogout = async () => {
    setMenuOpen(false)
    await logout()
    navigate('/login', { replace: true })
  }

  const avatarUrl = resolveBackendAssetUrl(user?.profileImage)
  const initials = (user?.name || 'R')
    .split(' ')
    .filter(Boolean)
    .slice(0, 2)
    .map((p) => p[0].toUpperCase())
    .join('')

  const homeRoute = user?.role === 'LANDLORD' ? '/landlord/dashboard' : '/tenant/dashboard'

  return (
    <header className="sticky top-0 z-20 h-16 bg-white/95 dark:bg-[#1B211E]/95 backdrop-blur border-b border-[#E5E9E8] dark:border-[#354139] px-3 sm:px-6 flex items-center justify-between gap-2 min-w-0">
      <div className="flex items-center gap-2 sm:gap-3 min-w-0">
        <button
          type="button"
          onClick={onOpenMobileMenu}
          aria-label="Open navigation menu"
          className="lg:hidden p-2 rounded-xl border border-[#E5E9E8] dark:border-[#354139] text-[#172B2A] dark:text-[#F1F5F2] hover:bg-[#F5F8F6] dark:hover:bg-[#242C27] shrink-0"
        >
          <Menu className="w-5 h-5" />
        </button>
        <div className="lg:hidden min-w-0 truncate">
          <BrandLogo to={homeRoute} />
        </div>
        <div className="hidden lg:block">
          <p className="text-sm font-medium text-[#5B6E6D] dark:text-[#B0BBB5]">
            Welcome back, <span className="font-semibold text-[#172B2A] dark:text-[#F1F5F2]">{user?.name}</span>
          </p>
        </div>
      </div>

      <div className="flex items-center gap-1.5 sm:gap-2.5 shrink-0">
        <Link
          to="/notifications"
          aria-label="Notifications"
          title="Notifications"
          className="p-2 rounded-xl border border-[#E5E9E8] dark:border-[#354139] bg-white dark:bg-[#242C27] text-[#5B6E6D] dark:text-[#B0BBB5] hover:text-[#079B68] dark:hover:text-[#4ADE9A] hover:bg-[#F5F8F6] dark:hover:bg-[#2E3832] transition-colors"
        >
          <Bell className="w-4 h-4" />
        </Link>

        <ThemeToggle />

        <div className="relative" ref={menuRef}>
          <button
            type="button"
            onClick={() => setMenuOpen((prev) => !prev)}
            className="flex items-center gap-2.5 pl-1.5 pr-2.5 py-1 rounded-xl border border-[#E5E9E8] dark:border-[#354139] bg-white dark:bg-[#242C27] hover:bg-[#F5F8F6] dark:hover:bg-[#2E3832] transition-colors"
          >
            {avatarUrl ? (
              <img
                src={avatarUrl}
                alt={user?.name || 'Profile'}
                className="w-7 h-7 rounded-lg object-cover"
              />
            ) : (
              <div className="w-7 h-7 rounded-lg bg-[#079B68] text-white text-xs font-bold flex items-center justify-center">
                {initials}
              </div>
            )}
            <div className="hidden sm:block text-left">
              <p className="text-xs font-semibold text-[#172B2A] dark:text-[#F1F5F2] leading-tight max-w-[120px] truncate">
                {user?.name || 'Account'}
              </p>
              <p className="text-[10px] font-medium text-[#079B68] dark:text-[#4ADE9A] leading-tight">
                {user?.role}
              </p>
            </div>
            <ChevronDown className="w-3.5 h-3.5 text-[#5B6E6D] dark:text-[#B0BBB5]" />
          </button>

          {menuOpen && (
            <div className="absolute right-0 mt-2 w-56 rounded-2xl bg-white dark:bg-[#1B211E] border border-[#E5E9E8] dark:border-[#354139] shadow-lg py-1.5 z-40">
              <div className="px-4 py-2 border-b border-[#E5E9E8] dark:border-[#354139]">
                <p className="text-sm font-semibold text-[#172B2A] dark:text-[#F1F5F2] truncate">
                  {user?.name}
                </p>
                <p className="text-xs text-[#5B6E6D] dark:text-[#B0BBB5] truncate">{user?.email}</p>
              </div>
              <Link
                to="/profile"
                onClick={() => setMenuOpen(false)}
                className="flex items-center gap-2.5 px-4 py-2 text-sm text-[#172B2A] dark:text-[#F1F5F2] hover:bg-[#F5F8F6] dark:hover:bg-[#242C27]"
              >
                <UserIcon className="w-4 h-4 text-[#5B6E6D] dark:text-[#B0BBB5]" />
                My Profile
              </Link>
              <Link
                to="/settings"
                onClick={() => setMenuOpen(false)}
                className="flex items-center gap-2.5 px-4 py-2 text-sm text-[#172B2A] dark:text-[#F1F5F2] hover:bg-[#F5F8F6] dark:hover:bg-[#242C27]"
              >
                <Settings className="w-4 h-4 text-[#5B6E6D] dark:text-[#B0BBB5]" />
                Settings
              </Link>
              <button
                type="button"
                onClick={() => void handleLogout()}
                className="w-full flex items-center gap-2.5 px-4 py-2 text-sm text-red-600 dark:text-[#F87171] hover:bg-red-50 dark:hover:bg-[#451A1A]/40 text-left"
              >
                <LogOut className="w-4 h-4" />
                Sign Out
              </button>
            </div>
          )}
        </div>
      </div>
    </header>
  )
}
