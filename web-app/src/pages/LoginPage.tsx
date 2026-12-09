import { useState, type FormEvent } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { Eye, EyeOff, Loader2, Lock, Mail } from 'lucide-react'
import { useAuth } from '../context/AuthContext'
import { validateLoginIdentifier } from '../utils/validation'
import { ErrorBanner } from '../components/common/ErrorBanner'
import type { UserRole } from '../types/api'

export function LoginPage() {
  const { login, selectedRole, setSelectedRole, isLoading } = useAuth()
  const navigate = useNavigate()

  const [role, setRole] = useState<UserRole>(selectedRole)
  const [identifier, setIdentifier] = useState('')
  const [password, setPassword] = useState('')
  const [showPassword, setShowPassword] = useState(false)

  const [fieldErrors, setFieldErrors] = useState<{ identifier?: string; password?: string }>({})
  const [apiError, setApiError] = useState<string | null>(null)

  const handleRoleSwitch = (nextRole: UserRole) => {
    setRole(nextRole)
    setSelectedRole(nextRole)
    setApiError(null)
  }

  const handleSubmit = async (e: FormEvent) => {
    e.preventDefault()
    if (isLoading) return

    setApiError(null)
    const idError = validateLoginIdentifier(identifier)
    const pwdError = password ? null : 'Password is required.'

    if (idError || pwdError) {
      setFieldErrors({
        identifier: idError ?? undefined,
        password: pwdError ?? undefined
      })
      return
    }
    setFieldErrors({})

    try {
      const loggedInUser = await login({
        email: identifier.trim(),
        password,
        role: role === 'LANDLORD' ? 'landlord' : 'tenant'
      })
      const target = loggedInUser.role === 'LANDLORD' ? '/landlord/dashboard' : '/tenant/dashboard'
      navigate(target, { replace: true })
    } catch (err) {
      setApiError(err instanceof Error ? err.message : 'Login failed. Please try again.')
    }
  }

  return (
    <div className="min-h-[calc(100vh-140px)] bg-[#F5F8F6] dark:bg-[#121614] py-12 px-4 sm:px-6 flex items-center justify-center">
      <div className="max-w-md w-full bg-white dark:bg-[#1B211E] border border-[#E5E9E8] dark:border-[#354139] rounded-2xl p-6 sm:p-8 shadow-card">
        <div>
          <h1 className="text-2xl font-bold text-[#172B2A] dark:text-[#F1F5F2]">Welcome Back</h1>
          <p className="mt-1 text-sm text-[#5B6E6D] dark:text-[#B0BBB5]">
            Sign in with your RentMate Android or Web account.
          </p>
        </div>

        {/* Role Selector */}
        <div className="mt-5 grid grid-cols-2 gap-2 p-1 rounded-xl bg-[#F5F8F6] dark:bg-[#242C27] border border-[#E5E9E8] dark:border-[#354139]">
          {(['TENANT', 'LANDLORD'] as const).map((r) => (
            <button
              key={r}
              type="button"
              onClick={() => handleRoleSwitch(r)}
              className={`py-2 rounded-lg text-xs font-bold transition-colors ${
                role === r
                  ? 'bg-[#079B68] text-white shadow-sm'
                  : 'text-[#5B6E6D] dark:text-[#B0BBB5] hover:text-[#172B2A] dark:hover:text-[#F1F5F2]'
              }`}
            >
              {r === 'TENANT' ? 'Tenant' : 'Landlord'}
            </button>
          ))}
        </div>

        {apiError && (
          <div className="mt-5">
            <ErrorBanner title="Sign In Failed" message={apiError} />
          </div>
        )}

        <form onSubmit={(e) => void handleSubmit(e)} className="mt-6 space-y-4" noValidate>
          <div>
            <label
              htmlFor="login-identifier"
              className="block text-xs font-semibold text-[#172B2A] dark:text-[#F1F5F2] mb-1.5"
            >
              Email or 10-Digit Mobile Number
            </label>
            <div className="relative">
              <Mail className="w-4 h-4 text-[#5B6E6D] dark:text-[#B0BBB5] absolute left-3.5 top-1/2 -translate-y-1/2" />
              <input
                id="login-identifier"
                type="text"
                autoComplete="username"
                value={identifier}
                onChange={(e) => setIdentifier(e.target.value)}
                placeholder="e.g. aarav@rentmate.ai or 9876543210"
                className="w-full pl-10 pr-4 py-2.5 rounded-xl border border-[#E5E9E8] dark:border-[#354139] bg-[#F5F8F6] dark:bg-[#242C27] text-sm text-[#172B2A] dark:text-[#F1F5F2] placeholder:text-[#5B6E6D]/60 focus:outline-none focus:ring-2 focus:ring-[#079B68]"
              />
            </div>
            {fieldErrors.identifier && (
              <p className="mt-1 text-xs text-red-600 dark:text-[#F87171]">{fieldErrors.identifier}</p>
            )}
          </div>

          <div>
            <label
              htmlFor="login-password"
              className="block text-xs font-semibold text-[#172B2A] dark:text-[#F1F5F2] mb-1.5"
            >
              Password
            </label>
            <div className="relative">
              <Lock className="w-4 h-4 text-[#5B6E6D] dark:text-[#B0BBB5] absolute left-3.5 top-1/2 -translate-y-1/2" />
              <input
                id="login-password"
                type={showPassword ? 'text' : 'password'}
                autoComplete="current-password"
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                placeholder="Enter your password"
                className="w-full pl-10 pr-11 py-2.5 rounded-xl border border-[#E5E9E8] dark:border-[#354139] bg-[#F5F8F6] dark:bg-[#242C27] text-sm text-[#172B2A] dark:text-[#F1F5F2] placeholder:text-[#5B6E6D]/60 focus:outline-none focus:ring-2 focus:ring-[#079B68]"
              />
              <button
                type="button"
                onClick={() => setShowPassword((prev) => !prev)}
                aria-label={showPassword ? 'Hide password' : 'Show password'}
                className="absolute right-3 top-1/2 -translate-y-1/2 text-[#5B6E6D] dark:text-[#B0BBB5] hover:text-[#172B2A]"
              >
                {showPassword ? <EyeOff className="w-4 h-4" /> : <Eye className="w-4 h-4" />}
              </button>
            </div>
            {fieldErrors.password && (
              <p className="mt-1 text-xs text-red-600 dark:text-[#F87171]">{fieldErrors.password}</p>
            )}
          </div>

          <button
            type="submit"
            disabled={isLoading}
            className="w-full inline-flex items-center justify-center gap-2 py-3 rounded-xl bg-[#079B68] hover:bg-[#057A52] disabled:opacity-60 text-white text-sm font-semibold transition-colors"
          >
            {isLoading && <Loader2 className="w-4 h-4 animate-spin" />}
            {isLoading ? 'Signing In...' : `Sign In as ${role === 'LANDLORD' ? 'Landlord' : 'Tenant'}`}
          </button>
        </form>

        <p className="mt-6 text-center text-xs text-[#5B6E6D] dark:text-[#B0BBB5]">
          Don&apos;t have an account?{' '}
          <Link to="/register" className="font-semibold text-[#079B68] dark:text-[#4ADE9A] hover:underline">
            Create Account
          </Link>
        </p>
      </div>
    </div>
  )
}
