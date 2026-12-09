import { useState, type FormEvent } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { Check, Eye, EyeOff, Loader2, Lock, Mail, Phone, User as UserIcon, X } from 'lucide-react'
import { useAuth } from '../context/AuthContext'
import {
  evaluatePasswordRules,
  sanitizeMobileInput,
  validateEmail,
  validateMobile
} from '../utils/validation'
import { ErrorBanner } from '../components/common/ErrorBanner'
import type { UserRole } from '../types/api'

interface RegisterFieldErrors {
  name?: string
  email?: string
  phone?: string
  password?: string
  confirmPassword?: string
}

export function RegisterPage() {
  const { register, selectedRole, setSelectedRole, isLoading } = useAuth()
  const navigate = useNavigate()

  const [role, setRole] = useState<UserRole>(selectedRole)
  const [name, setName] = useState('')
  const [email, setEmail] = useState('')
  const [phone, setPhone] = useState('')
  const [password, setPassword] = useState('')
  const [confirmPassword, setConfirmPassword] = useState('')
  const [showPassword, setShowPassword] = useState(false)
  const [showConfirmPassword, setShowConfirmPassword] = useState(false)

  const [fieldErrors, setFieldErrors] = useState<RegisterFieldErrors>({})
  const [apiError, setApiError] = useState<string | null>(null)

  const pwdRules = evaluatePasswordRules(password)

  const handleRoleSwitch = (nextRole: UserRole) => {
    setRole(nextRole)
    setSelectedRole(nextRole)
  }

  const handlePhoneChange = (raw: string) => {
    // Strictly digits only (0-9), max 10 digits, matching Android SignUpScreen & register.php
    setPhone(sanitizeMobileInput(raw))
  }

  const handleSubmit = async (e: FormEvent) => {
    e.preventDefault()
    if (isLoading) return

    setApiError(null)
    const errors: RegisterFieldErrors = {}

    if (name.trim().length < 2) {
      errors.name = 'Full name must be at least 2 characters.'
    }
    const emailErr = validateEmail(email)
    if (emailErr) errors.email = emailErr

    const phoneErr = validateMobile(phone)
    if (phoneErr) errors.phone = phoneErr

    if (!pwdRules.isValid) {
      errors.password = 'Password does not meet all security requirements.'
    }
    if (confirmPassword !== password) {
      errors.confirmPassword = 'Passwords do not match.'
    }

    if (Object.keys(errors).length > 0) {
      setFieldErrors(errors)
      return
    }
    setFieldErrors({})

    try {
      const createdUser = await register({
        name: name.trim(),
        email: email.trim().toLowerCase(),
        phone,
        password,
        role: role === 'LANDLORD' ? 'landlord' : 'tenant'
      })
      const target = createdUser.role === 'LANDLORD' ? '/landlord/dashboard' : '/tenant/dashboard'
      navigate(target, { replace: true })
    } catch (err) {
      setApiError(err instanceof Error ? err.message : 'Registration failed.')
    }
  }

  return (
    <div className="min-h-[calc(100vh-140px)] bg-[#F5F8F6] dark:bg-[#121614] py-10 px-4 sm:px-6 flex items-center justify-center">
      <div className="max-w-lg w-full bg-white dark:bg-[#1B211E] border border-[#E5E9E8] dark:border-[#354139] rounded-2xl p-6 sm:p-8 shadow-card">
        <div>
          <h1 className="text-2xl font-bold text-[#172B2A] dark:text-[#F1F5F2]">Create Account</h1>
          <p className="mt-1 text-sm text-[#5B6E6D] dark:text-[#B0BBB5]">
            Register once to access RentMate AI on both Web and Android.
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
            <ErrorBanner title="Registration Failed" message={apiError} />
          </div>
        )}

        <form onSubmit={(e) => void handleSubmit(e)} className="mt-6 space-y-4" noValidate>
          {/* Full Name */}
          <div>
            <label htmlFor="reg-name" className="block text-xs font-semibold text-[#172B2A] dark:text-[#F1F5F2] mb-1.5">
              Full Name
            </label>
            <div className="relative">
              <UserIcon className="w-4 h-4 text-[#5B6E6D] dark:text-[#B0BBB5] absolute left-3.5 top-1/2 -translate-y-1/2" />
              <input
                id="reg-name"
                type="text"
                value={name}
                onChange={(e) => setName(e.target.value)}
                placeholder="e.g. Karthik Subramanian"
                className="w-full pl-10 pr-4 py-2.5 rounded-xl border border-[#E5E9E8] dark:border-[#354139] bg-[#F5F8F6] dark:bg-[#242C27] text-sm text-[#172B2A] dark:text-[#F1F5F2] focus:outline-none focus:ring-2 focus:ring-[#079B68]"
              />
            </div>
            {fieldErrors.name && <p className="mt-1 text-xs text-red-600 dark:text-[#F87171]">{fieldErrors.name}</p>}
          </div>

          {/* Email */}
          <div>
            <label htmlFor="reg-email" className="block text-xs font-semibold text-[#172B2A] dark:text-[#F1F5F2] mb-1.5">
              Email Address
            </label>
            <div className="relative">
              <Mail className="w-4 h-4 text-[#5B6E6D] dark:text-[#B0BBB5] absolute left-3.5 top-1/2 -translate-y-1/2" />
              <input
                id="reg-email"
                type="email"
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                placeholder="you@example.com"
                className="w-full pl-10 pr-4 py-2.5 rounded-xl border border-[#E5E9E8] dark:border-[#354139] bg-[#F5F8F6] dark:bg-[#242C27] text-sm text-[#172B2A] dark:text-[#F1F5F2] focus:outline-none focus:ring-2 focus:ring-[#079B68]"
              />
            </div>
            {fieldErrors.email && <p className="mt-1 text-xs text-red-600 dark:text-[#F87171]">{fieldErrors.email}</p>}
          </div>

          {/* Strict 10-Digit Mobile */}
          <div>
            <div className="flex items-center justify-between mb-1.5">
              <label htmlFor="reg-phone" className="text-xs font-semibold text-[#172B2A] dark:text-[#F1F5F2]">
                Mobile Number (10 digits)
              </label>
              <span className="text-[11px] font-medium text-[#5B6E6D] dark:text-[#B0BBB5]">
                {phone.length}/10 digits
              </span>
            </div>
            <div className="relative">
              <Phone className="w-4 h-4 text-[#5B6E6D] dark:text-[#B0BBB5] absolute left-3.5 top-1/2 -translate-y-1/2" />
              <input
                id="reg-phone"
                type="tel"
                inputMode="numeric"
                maxLength={10}
                value={phone}
                onChange={(e) => handlePhoneChange(e.target.value)}
                placeholder="9876543210"
                className="w-full pl-10 pr-4 py-2.5 rounded-xl border border-[#E5E9E8] dark:border-[#354139] bg-[#F5F8F6] dark:bg-[#242C27] text-sm text-[#172B2A] dark:text-[#F1F5F2] focus:outline-none focus:ring-2 focus:ring-[#079B68]"
              />
            </div>
            {fieldErrors.phone && <p className="mt-1 text-xs text-red-600 dark:text-[#F87171]">{fieldErrors.phone}</p>}
          </div>

          {/* Password */}
          <div>
            <label htmlFor="reg-password" className="block text-xs font-semibold text-[#172B2A] dark:text-[#F1F5F2] mb-1.5">
              Password
            </label>
            <div className="relative">
              <Lock className="w-4 h-4 text-[#5B6E6D] dark:text-[#B0BBB5] absolute left-3.5 top-1/2 -translate-y-1/2" />
              <input
                id="reg-password"
                type={showPassword ? 'text' : 'password'}
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                placeholder="Create a strong password"
                className="w-full pl-10 pr-11 py-2.5 rounded-xl border border-[#E5E9E8] dark:border-[#354139] bg-[#F5F8F6] dark:bg-[#242C27] text-sm text-[#172B2A] dark:text-[#F1F5F2] focus:outline-none focus:ring-2 focus:ring-[#079B68]"
              />
              <button
                type="button"
                onClick={() => setShowPassword((prev) => !prev)}
                aria-label={showPassword ? 'Hide password' : 'Show password'}
                className="absolute right-3 top-1/2 -translate-y-1/2 text-[#5B6E6D] dark:text-[#B0BBB5]"
              >
                {showPassword ? <EyeOff className="w-4 h-4" /> : <Eye className="w-4 h-4" />}
              </button>
            </div>
            {fieldErrors.password && (
              <p className="mt-1 text-xs text-red-600 dark:text-[#F87171]">{fieldErrors.password}</p>
            )}

            {/* Live Password Requirements */}
            <div className="mt-2.5 grid grid-cols-1 sm:grid-cols-2 gap-1.5 p-3 rounded-xl bg-[#F5F8F6] dark:bg-[#242C27] border border-[#E5E9E8] dark:border-[#354139]">
              {[
                { ok: pwdRules.minLength, label: 'Minimum 8 characters' },
                { ok: pwdRules.hasUpper, label: 'Uppercase letter (A–Z)' },
                { ok: pwdRules.hasLower, label: 'Lowercase letter (a–z)' },
                { ok: pwdRules.hasDigit, label: 'Numeric digit (0–9)' },
                { ok: pwdRules.hasSpecial, label: 'Special character (!@#$)' }
              ].map((rule) => (
                <div key={rule.label} className="flex items-center gap-1.5 text-[11px]">
                  {rule.ok ? (
                    <Check className="w-3.5 h-3.5 text-[#079B68] dark:text-[#4ADE9A] shrink-0" />
                  ) : (
                    <X className="w-3.5 h-3.5 text-[#5B6E6D] dark:text-[#B0BBB5] shrink-0" />
                  )}
                  <span
                    className={
                      rule.ok
                        ? 'text-[#057A52] dark:text-[#4ADE9A] font-medium'
                        : 'text-[#5B6E6D] dark:text-[#B0BBB5]'
                    }
                  >
                    {rule.label}
                  </span>
                </div>
              ))}
            </div>
          </div>

          {/* Confirm Password */}
          <div>
            <label
              htmlFor="reg-confirm-password"
              className="block text-xs font-semibold text-[#172B2A] dark:text-[#F1F5F2] mb-1.5"
            >
              Confirm Password
            </label>
            <div className="relative">
              <Lock className="w-4 h-4 text-[#5B6E6D] dark:text-[#B0BBB5] absolute left-3.5 top-1/2 -translate-y-1/2" />
              <input
                id="reg-confirm-password"
                type={showConfirmPassword ? 'text' : 'password'}
                value={confirmPassword}
                onChange={(e) => setConfirmPassword(e.target.value)}
                placeholder="Re-enter your password"
                className="w-full pl-10 pr-11 py-2.5 rounded-xl border border-[#E5E9E8] dark:border-[#354139] bg-[#F5F8F6] dark:bg-[#242C27] text-sm text-[#172B2A] dark:text-[#F1F5F2] focus:outline-none focus:ring-2 focus:ring-[#079B68]"
              />
              <button
                type="button"
                onClick={() => setShowConfirmPassword((prev) => !prev)}
                aria-label={showConfirmPassword ? 'Hide confirm password' : 'Show confirm password'}
                className="absolute right-3 top-1/2 -translate-y-1/2 text-[#5B6E6D] dark:text-[#B0BBB5]"
              >
                {showConfirmPassword ? <EyeOff className="w-4 h-4" /> : <Eye className="w-4 h-4" />}
              </button>
            </div>
            {fieldErrors.confirmPassword && (
              <p className="mt-1 text-xs text-red-600 dark:text-[#F87171]">{fieldErrors.confirmPassword}</p>
            )}
          </div>

          <button
            type="submit"
            disabled={isLoading}
            className="w-full inline-flex items-center justify-center gap-2 py-3 rounded-xl bg-[#079B68] hover:bg-[#057A52] disabled:opacity-60 text-white text-sm font-semibold transition-colors"
          >
            {isLoading && <Loader2 className="w-4 h-4 animate-spin" />}
            {isLoading
              ? 'Creating Account...'
              : `Create ${role === 'LANDLORD' ? 'Landlord' : 'Tenant'} Account`}
          </button>
        </form>

        <p className="mt-6 text-center text-xs text-[#5B6E6D] dark:text-[#B0BBB5]">
          Already have an account?{' '}
          <Link to="/login" className="font-semibold text-[#079B68] dark:text-[#4ADE9A] hover:underline">
            Sign In
          </Link>
        </p>
      </div>
    </div>
  )
}
