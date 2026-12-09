import { useEffect, useState, type ChangeEvent, type FormEvent } from 'react'
import { useMutation } from '@tanstack/react-query'
import { Camera, CheckCircle2, Loader2, Mail, MapPin, Phone, Trash2, User as UserIcon } from 'lucide-react'
import { useAuth } from '../context/AuthContext'
import { profileService } from '../services/profileService'
import { extractApiErrorMessage } from '../services/apiClient'
import { resolveBackendAssetUrl } from '../config/env'
import { PageContainer } from '../components/common/PageContainer'
import { ErrorBanner } from '../components/common/ErrorBanner'

export function ProfilePage() {
  const { user, refreshProfile } = useAuth()

  const [name, setName] = useState(user?.name ?? '')
  const [phone, setPhone] = useState(user?.phone ?? '')
  const [city, setCity] = useState(user?.city ?? '')
  const [area, setArea] = useState(user?.area ?? '')
  const [address, setAddress] = useState(user?.address ?? '')
  const [previewUrl, setPreviewUrl] = useState<string | null>(null)
  const [error, setError] = useState<string | null>(null)
  const [successMsg, setSuccessMsg] = useState<string | null>(null)

  useEffect(() => {
    if (user) {
      setName(user.name)
      setPhone(user.phone)
      setCity(user.city ?? '')
      setArea(user.area ?? '')
      setAddress(user.address ?? '')
    }
  }, [user])

  const updateMutation = useMutation({
    mutationFn: () =>
      profileService.updateProfile({
        name: name.trim(),
        phone: phone.trim(),
        city: city.trim(),
        area: area.trim(),
        address: address.trim()
      }),
    onSuccess: async () => {
      await refreshProfile()
      setError(null)
      setSuccessMsg('Profile details updated successfully.')
    },
    onError: (err) => {
      setSuccessMsg(null)
      setError(extractApiErrorMessage(err))
    }
  })

  const uploadMutation = useMutation({
    mutationFn: (file: File) => profileService.uploadPhoto(file),
    onSuccess: async () => {
      await refreshProfile()
      setPreviewUrl(null)
      setError(null)
      setSuccessMsg('Profile photo updated successfully.')
    },
    onError: (err) => {
      setPreviewUrl(null)
      setSuccessMsg(null)
      setError(extractApiErrorMessage(err))
    }
  })

  const removePhotoMutation = useMutation({
    mutationFn: () => profileService.removePhoto(),
    onSuccess: async () => {
      await refreshProfile()
      setPreviewUrl(null)
      setError(null)
      setSuccessMsg('Profile photo removed.')
    },
    onError: (err) => {
      setSuccessMsg(null)
      setError(extractApiErrorMessage(err))
    }
  })

  const handleFileChange = (e: ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0]
    if (!file) return
    setPreviewUrl(URL.createObjectURL(file))
    setSuccessMsg(null)
    setError(null)
    uploadMutation.mutate(file)
  }

  const handleSubmit = (e: FormEvent) => {
    e.preventDefault()
    if (!name.trim() || updateMutation.isPending) return
    setSuccessMsg(null)
    setError(null)
    updateMutation.mutate()
  }

  const avatarSrc = previewUrl || resolveBackendAssetUrl(user?.profileImage)
  const initials = (user?.name ?? 'RM')
    .split(' ')
    .filter(Boolean)
    .slice(0, 2)
    .map((w) => w[0]?.toUpperCase())
    .join('')

  return (
    <PageContainer
      title="My Profile"
      subtitle="Manage your personal information and profile photo."
    >
      {error && (
        <div className="mb-5">
          <ErrorBanner message={error} />
        </div>
      )}

      {successMsg && (
        <div className="mb-5 p-4 rounded-2xl bg-[#E8F8F1] dark:bg-[#1E3A2F] border border-[#079B68]/40 flex items-center gap-2 text-sm font-semibold text-[#057A52] dark:text-[#4ADE9A]">
          <CheckCircle2 className="w-4 h-4 shrink-0" />
          <span>{successMsg}</span>
        </div>
      )}

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        {/* Left: Avatar & Summary */}
        <div className="rounded-2xl bg-white dark:bg-[#1B211E] border border-[#E5E9E8] dark:border-[#354139] p-6 shadow-card flex flex-col items-center text-center">
          <div className="relative">
            {avatarSrc ? (
              <img
                src={avatarSrc}
                alt={user?.name ?? 'Profile'}
                className="w-28 h-28 rounded-full object-cover border-4 border-[#E8F8F1] dark:border-[#1E3A2F]"
              />
            ) : (
              <div className="w-28 h-28 rounded-full bg-[#079B68] text-white text-2xl font-extrabold flex items-center justify-center border-4 border-[#E8F8F1] dark:border-[#1E3A2F]">
                {initials || 'RM'}
              </div>
            )}
            <label
              htmlFor="profile-photo-upload"
              className="absolute bottom-0 right-0 w-9 h-9 rounded-full bg-[#079B68] hover:bg-[#057A52] text-white flex items-center justify-center cursor-pointer shadow-md"
              title="Upload photo"
            >
              {uploadMutation.isPending ? (
                <Loader2 className="w-4 h-4 animate-spin" />
              ) : (
                <Camera className="w-4 h-4" />
              )}
              <input
                id="profile-photo-upload"
                type="file"
                accept="image/jpeg,image/png,image/webp"
                onChange={handleFileChange}
                className="sr-only"
              />
            </label>
          </div>

          <h2 className="mt-4 text-lg font-bold">{user?.name}</h2>
          <span className="mt-1 px-2.5 py-0.5 rounded-full text-xs font-bold bg-[#E8F8F1] dark:bg-[#1E3A2F] text-[#057A52] dark:text-[#4ADE9A]">
            {user?.role}
          </span>

          <div className="w-full mt-5 pt-4 border-t border-[#E5E9E8] dark:border-[#354139] space-y-2 text-xs text-left text-[#5B6E6D] dark:text-[#B0BBB5]">
            <p className="flex items-center gap-2">
              <Mail className="w-4 h-4 text-[#079B68]" />
              {user?.email}
            </p>
            <p className="flex items-center gap-2">
              <Phone className="w-4 h-4 text-[#079B68]" />
              {user?.phone || 'No phone set'}
            </p>
            {(user?.city || user?.area) && (
              <p className="flex items-center gap-2">
                <MapPin className="w-4 h-4 text-[#079B68]" />
                {[user?.area, user?.city].filter(Boolean).join(', ')}
              </p>
            )}
          </div>

          {user?.profileImage && (
            <button
              type="button"
              disabled={removePhotoMutation.isPending}
              onClick={() => removePhotoMutation.mutate()}
              className="mt-5 inline-flex items-center gap-1.5 px-3.5 py-2 rounded-xl border border-red-200 dark:border-red-900/60 text-xs font-semibold text-red-600 dark:text-[#F87171] hover:bg-red-50 dark:hover:bg-red-950/30"
            >
              <Trash2 className="w-3.5 h-3.5" />
              Remove Photo
            </button>
          )}
        </div>

        {/* Right: Edit Form */}
        <form
          onSubmit={handleSubmit}
          className="lg:col-span-2 rounded-2xl bg-white dark:bg-[#1B211E] border border-[#E5E9E8] dark:border-[#354139] p-6 shadow-card space-y-4"
        >
          <div className="flex items-center gap-2 pb-2 border-b border-[#E5E9E8] dark:border-[#354139]">
            <UserIcon className="w-4 h-4 text-[#079B68]" />
            <h3 className="font-bold text-base">Edit Profile Details</h3>
          </div>

          <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
            <div>
              <label htmlFor="prof-name" className="block text-xs font-semibold mb-1.5">
                Full Name *
              </label>
              <input
                id="prof-name"
                type="text"
                required
                value={name}
                onChange={(e) => setName(e.target.value)}
                className="w-full px-3.5 py-2.5 rounded-xl border border-[#E5E9E8] dark:border-[#354139] bg-[#F5F8F6] dark:bg-[#242C27] text-sm"
              />
            </div>

            <div>
              <label htmlFor="prof-phone" className="block text-xs font-semibold mb-1.5">
                Phone Number *
              </label>
              <input
                id="prof-phone"
                type="tel"
                required
                value={phone}
                onChange={(e) => setPhone(e.target.value)}
                className="w-full px-3.5 py-2.5 rounded-xl border border-[#E5E9E8] dark:border-[#354139] bg-[#F5F8F6] dark:bg-[#242C27] text-sm"
              />
            </div>

            <div>
              <label htmlFor="prof-city" className="block text-xs font-semibold mb-1.5">
                City
              </label>
              <input
                id="prof-city"
                type="text"
                value={city}
                onChange={(e) => setCity(e.target.value)}
                className="w-full px-3.5 py-2.5 rounded-xl border border-[#E5E9E8] dark:border-[#354139] bg-[#F5F8F6] dark:bg-[#242C27] text-sm"
              />
            </div>

            <div>
              <label htmlFor="prof-area" className="block text-xs font-semibold mb-1.5">
                Area / Locality
              </label>
              <input
                id="prof-area"
                type="text"
                value={area}
                onChange={(e) => setArea(e.target.value)}
                className="w-full px-3.5 py-2.5 rounded-xl border border-[#E5E9E8] dark:border-[#354139] bg-[#F5F8F6] dark:bg-[#242C27] text-sm"
              />
            </div>
          </div>

          <div>
            <label htmlFor="prof-address" className="block text-xs font-semibold mb-1.5">
              Address
            </label>
            <input
              id="prof-address"
              type="text"
              value={address}
              onChange={(e) => setAddress(e.target.value)}
              className="w-full px-3.5 py-2.5 rounded-xl border border-[#E5E9E8] dark:border-[#354139] bg-[#F5F8F6] dark:bg-[#242C27] text-sm"
            />
          </div>

          <div className="pt-2 flex justify-end">
            <button
              type="submit"
              disabled={updateMutation.isPending}
              className="inline-flex items-center gap-2 px-5 py-2.5 rounded-xl bg-[#079B68] hover:bg-[#057A52] text-white text-sm font-semibold disabled:opacity-60"
            >
              {updateMutation.isPending && <Loader2 className="w-4 h-4 animate-spin" />}
              Save Changes
            </button>
          </div>
        </form>
      </div>
    </PageContainer>
  )
}
