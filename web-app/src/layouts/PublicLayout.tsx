import { useState } from 'react'
import { Link, Outlet } from 'react-router-dom'
import { Menu, X } from 'lucide-react'
import { BrandLogo } from '../components/common/BrandLogo'
import { ThemeToggle } from '../components/common/ThemeToggle'
import { useAuth } from '../context/AuthContext'

export function PublicLayout() {
  const { isAuthenticated, user } = useAuth()
  const [mobileOpen, setMobileOpen] = useState(false)
  const dashboardRoute = user?.role === 'LANDLORD' ? '/landlord/dashboard' : '/tenant/dashboard'

  return (
    <div className="min-h-screen flex flex-col bg-white dark:bg-[#121614] text-[#172B2A] dark:text-[#F1F5F2]">
      <header className="sticky top-0 z-30 bg-white/95 dark:bg-[#1B211E]/95 backdrop-blur border-b border-[#E5E9E8] dark:border-[#354139]">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 h-16 flex items-center justify-between gap-4">
          <BrandLogo to="/" showSubtitle />

          <nav className="hidden md:flex items-center gap-6 text-sm font-medium text-[#5B6E6D] dark:text-[#B0BBB5]">
            <a href="/#features" className="hover:text-[#079B68] dark:hover:text-[#4ADE9A] transition-colors">
              Features
            </a>
            <a href="/#featured-properties" className="hover:text-[#079B68] dark:hover:text-[#4ADE9A] transition-colors">
              Properties
            </a>
            <Link to="/role-selection" className="hover:text-[#079B68] dark:hover:text-[#4ADE9A] transition-colors">
              For Landlords & Tenants
            </Link>
          </nav>

          <div className="flex items-center gap-2.5">
            <ThemeToggle />

            {isAuthenticated ? (
              <Link
                to={dashboardRoute}
                className="hidden sm:inline-flex items-center px-4 py-2 rounded-xl bg-[#079B68] hover:bg-[#057A52] text-white text-sm font-semibold transition-colors"
              >
                Go to Dashboard
              </Link>
            ) : (
              <div className="hidden sm:flex items-center gap-2">
                <Link
                  to="/login"
                  className="px-4 py-2 rounded-xl border border-[#E5E9E8] dark:border-[#354139] text-sm font-semibold text-[#172B2A] dark:text-[#F1F5F2] hover:bg-[#F5F8F6] dark:hover:bg-[#242C27] transition-colors"
                >
                  Log In
                </Link>
                <Link
                  to="/role-selection"
                  className="px-4 py-2 rounded-xl bg-[#079B68] hover:bg-[#057A52] text-white text-sm font-semibold transition-colors"
                >
                  Get Started
                </Link>
              </div>
            )}

            <button
              type="button"
              onClick={() => setMobileOpen((prev) => !prev)}
              aria-label="Toggle public menu"
              className="md:hidden p-2 rounded-xl border border-[#E5E9E8] dark:border-[#354139] text-[#172B2A] dark:text-[#F1F5F2]"
            >
              {mobileOpen ? <X className="w-5 h-5" /> : <Menu className="w-5 h-5" />}
            </button>
          </div>
        </div>

        {mobileOpen && (
          <div className="md:hidden border-t border-[#E5E9E8] dark:border-[#354139] bg-white dark:bg-[#1B211E] px-4 py-4 space-y-3">
            <a
              href="#features"
              onClick={() => setMobileOpen(false)}
              className="block text-sm font-medium text-[#5B6E6D] dark:text-[#B0BBB5]"
            >
              Features
            </a>
            <a
              href="#featured-properties"
              onClick={() => setMobileOpen(false)}
              className="block text-sm font-medium text-[#5B6E6D] dark:text-[#B0BBB5]"
            >
              Properties
            </a>
            <div className="pt-2 flex flex-col gap-2">
              {isAuthenticated ? (
                <Link
                  to={dashboardRoute}
                  onClick={() => setMobileOpen(false)}
                  className="w-full text-center px-4 py-2.5 rounded-xl bg-[#079B68] text-white text-sm font-semibold"
                >
                  Go to Dashboard
                </Link>
              ) : (
                <>
                  <Link
                    to="/login"
                    onClick={() => setMobileOpen(false)}
                    className="w-full text-center px-4 py-2.5 rounded-xl border border-[#E5E9E8] dark:border-[#354139] text-sm font-semibold"
                  >
                    Log In
                  </Link>
                  <Link
                    to="/role-selection"
                    onClick={() => setMobileOpen(false)}
                    className="w-full text-center px-4 py-2.5 rounded-xl bg-[#079B68] text-white text-sm font-semibold"
                  >
                    Get Started
                  </Link>
                </>
              )}
            </div>
          </div>
        )}
      </header>

      <main className="flex-1">
        <Outlet />
      </main>

      <footer className="bg-[#F5F8F6] dark:bg-[#1B211E] border-t border-[#E5E9E8] dark:border-[#354139]">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-10">
          <div className="flex flex-col md:flex-row md:items-center md:justify-between gap-6">
            <div>
              <BrandLogo to="/" showSubtitle />
              <p className="mt-2 text-xs text-[#5B6E6D] dark:text-[#B0BBB5] max-w-md">
                Unified rental management for Landlords & Tenants across Android and Web, powered by one shared database and Random Forest AI rental valuation.
              </p>
            </div>
            <div className="flex flex-wrap gap-6 text-sm text-[#5B6E6D] dark:text-[#B0BBB5]">
              <Link to="/role-selection" className="hover:text-[#079B68] dark:hover:text-[#4ADE9A]">
                Get Started
              </Link>
              <Link to="/login" className="hover:text-[#079B68] dark:hover:text-[#4ADE9A]">
                Log In
              </Link>
              <Link to="/register" className="hover:text-[#079B68] dark:hover:text-[#4ADE9A]">
                Create Account
              </Link>
            </div>
          </div>
          <div className="mt-8 pt-6 border-t border-[#E5E9E8] dark:border-[#354139] text-xs text-[#5B6E6D] dark:text-[#B0BBB5] flex flex-col sm:flex-row sm:items-center sm:justify-between gap-2">
            <span>© {new Date().getFullYear()} RentMate AI. All rights reserved.</span>
            <span>Shared Backend · Android + React Web</span>
          </div>
        </div>
      </footer>
    </div>
  )
}
