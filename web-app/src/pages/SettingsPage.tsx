import { useState, type FormEvent } from 'react'
import { useMutation } from '@tanstack/react-query'
import { CheckCircle2, KeyRound, Loader2, LogOut, Moon, Sun } from 'lucide-react'
import { useAuth } from '../context/AuthContext'
import { useTheme } from '../context/ThemeContext'
import { profileService } from '../services/profileService'
import { extractApiErrorMessage } from '../services/apiClient'
import { PageContainer } from '../components/common/PageContainer'
import { ErrorBanner } from '../components/common/ErrorBanner'

export function SettingsPage() {
  const { user, logout } = useAuth()
  const { theme, setTheme } = useTheme()

  const [currentPassword, setCurrentPassword] = useState('')
  const [newPassword, setNewPassword] = useState('')
  const [confirmPassword, setConfirmPassword] = useState('')
  const [pwError, setPwError] = useState<string | null>(null)
  const [pwSuccess, setPwSuccess] = useState<string | null>(null)

  const passwordMutation = useMutation({
    mutationFn: () => profileService.changePassword(currentPassword, newPassword, confirmPassword),
    onSuccess: () => {
      setCurrentPassword('')
      setNewPassword('')
      setConfirmPassword('')
      setPwError(null)
      setPwSuccess('Password updated successfully.')
    },
    onError: (err) => {
      setPwSuccess(null)
      setPwError(extractApiErrorMessage(err))
    }
  })

  const handlePasswordSubmit = (e: FormEvent) => {
    e.preventDefault()
    if (passwordMutation.isPending) return
    setPwError(null)
    setPwSuccess(null)
    if (newPassword.length < 6) {
      setPwError('New password must be at least 6 characters.')
      return
    }
    if (newPassword !== confirmPassword) {
      setPwError('New password and confirmation do not match.')
      return
    }
    passwordMutation.mutate()
  }

  return (
    <PageContainer
      title="Settings"
      subtitle="Customize appearance, security, and account preferences."
    >
      <div className="max-w-3xl space-y-6">
        {/* Theme Preference */}
        <div className="rounded-2xl bg-white dark:bg-[#1B211E] border border-[#E5E9E8] dark:border-[#354139] p-6 shadow-card">
          <h2 className="text-base font-bold mb-1">Appearance</h2>
          <p className="text-xs text-[#5B6E6D] dark:text-[#B0BBB5] mb-4">
            Choose Light or Dark theme. Your preference is saved automatically.
          </p>
          <div className="grid grid-cols-2 gap-3 max-w-sm">
            <button
              type="button"
              onClick={() => setTheme('light')}
              className={`flex items-center justify-center gap-2 px-4 py-3 rounded-xl border text-sm font-semibold transition-colors ${
                theme === 'light'
                  ? 'bg-[#E8F8F1] border-[#079B68] text-[#057A52]'
                  : 'border-[#E5E9E8] dark:border-[#354139] text-[#5B6E6D] dark:text-[#B0BBB5]'
              }`}
            >
              <Sun className="w-4 h-4" />
              Light Mode
            </button>
            <button
              type="button"
              onClick={() => setTheme('dark')}
              className={`flex items-center justify-center gap-2 px-4 py-3 rounded-xl border text-sm font-semibold transition-colors ${
                theme === 'dark'
                  ? 'bg-[#1E3A2F] border-[#4ADE9A] text-[#4ADE9A]'
                  : 'border-[#E5E9E8] dark:border-[#354139] text-[#5B6E6D] dark:text-[#B0BBB5]'
              }`}
            >
              <Moon className="w-4 h-4" />
              Dark Mode
            </button>
          </div>
        </div>

        {/* Change Password */}
        <form
          onSubmit={handlePasswordSubmit}
          className="rounded-2xl bg-white dark:bg-[#1B211E] border border-[#E5E9E8] dark:border-[#354139] p-6 shadow-card space-y-4"
        >
          <div className="flex items-center gap-2">
            <KeyRound className="w-4 h-4 text-[#079B68]" />
            <h2 className="text-base font-bold">Change Password</h2>
          </div>

          {pwError && <ErrorBanner message={pwError} />}
          {pwSuccess && (
            <div className="p-3.5 rounded-xl bg-[#E8F8F1] dark:bg-[#1E3A2F] border border-[#079B68]/40 flex items-center gap-2 text-xs font-semibold text-[#057A52] dark:text-[#4ADE9A]">
              <CheckCircle2 className="w-4 h-4 shrink-0" />
              <span>{pwSuccess}</span>
            </div>
          )}

          <div className="grid grid-cols-1 sm:grid-cols-3 gap-3">
            <input
              type="password"
              required
              value={currentPassword}
              onChange={(e) => setCurrentPassword(e.target.value)}
              placeholder="Current password"
              className="px-3.5 py-2.5 rounded-xl border border-[#E5E9E8] dark:border-[#354139] bg-[#F5F8F6] dark:bg-[#242C27] text-sm"
            />
            <input
              type="password"
              required
              value={newPassword}
              onChange={(e) => setNewPassword(e.target.value)}
              placeholder="New password"
              className="px-3.5 py-2.5 rounded-xl border border-[#E5E9E8] dark:border-[#354139] bg-[#F5F8F6] dark:bg-[#242C27] text-sm"
            />
            <input
              type="password"
              required
              value={confirmPassword}
              onChange={(e) => setConfirmPassword(e.target.value)}
              placeholder="Confirm new password"
              className="px-3.5 py-2.5 rounded-xl border border-[#E5E9E8] dark:border-[#354139] bg-[#F5F8F6] dark:bg-[#242C27] text-sm"
            />
          </div>

          <button
            type="submit"
            disabled={passwordMutation.isPending}
            className="inline-flex items-center gap-2 px-4 py-2.5 rounded-xl bg-[#079B68] hover:bg-[#057A52] text-white text-sm font-semibold disabled:opacity-60"
          >
            {passwordMutation.isPending && <Loader2 className="w-4 h-4 animate-spin" />}
            Update Password
          </button>
        </form>

        {/* Account & Logout */}
        <div className="rounded-2xl bg-white dark:bg-[#1B211E] border border-[#E5E9E8] dark:border-[#354139] p-6 shadow-card flex items-center justify-between gap-4 flex-wrap">
          <div>
            <h2 className="text-base font-bold">Account Session</h2>
            <p className="text-xs text-[#5B6E6D] dark:text-[#B0BBB5] mt-0.5">
              Signed in as <strong>{user?.email}</strong> ({user?.role})
            </p>
          </div>
          <button
            type="button"
            onClick={() => void logout()}
            className="inline-flex items-center gap-2 px-4 py-2.5 rounded-xl border border-red-200 dark:border-red-900/60 text-sm font-semibold text-red-600 dark:text-[#F87171] hover:bg-red-50 dark:hover:bg-red-950/30"
          >
            <LogOut className="w-4 h-4" />
            Logout
          </button>
        </div>
      </div>
    </PageContainer>
  )
}
