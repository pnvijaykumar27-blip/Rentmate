import { useState, type ChangeEvent, type FormEvent } from 'react'
import { useMutation, useQueryClient } from '@tanstack/react-query'
import { Link, useNavigate } from 'react-router-dom'
import { ArrowLeft, ImagePlus, Loader2 } from 'lucide-react'
import { maintenanceService } from '../services/maintenanceService'
import { extractApiErrorMessage } from '../services/apiClient'
import { PageContainer } from '../components/common/PageContainer'
import { ErrorBanner } from '../components/common/ErrorBanner'

export function NewMaintenancePage() {
  const navigate = useNavigate()
  const queryClient = useQueryClient()

  const [title, setTitle] = useState('')
  const [category, setCategory] = useState('Plumbing')
  const [priority, setPriority] = useState<'Low' | 'Medium' | 'High'>('Medium')
  const [description, setDescription] = useState('')
  const [photoFile, setPhotoFile] = useState<File | null>(null)
  const [photoPreview, setPhotoPreview] = useState('')
  const [error, setError] = useState<string | null>(null)

  const mutation = useMutation({
    mutationFn: () =>
      maintenanceService.createRequest({
        title: title.trim(),
        category,
        priority,
        description: description.trim(),
        photoFile
      }),
    onSuccess: (created) => {
      void queryClient.invalidateQueries({ queryKey: ['maintenance'] })
      void queryClient.invalidateQueries({ queryKey: ['tenant'] })
      navigate(`/maintenance/${created.id}`)
    },
    onError: (err) => setError(extractApiErrorMessage(err))
  })

  const handleFileChange = (e: ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0]
    if (!file) return
    setPhotoFile(file)
    setPhotoPreview(URL.createObjectURL(file))
  }

  const handleSubmit = (e: FormEvent) => {
    e.preventDefault()
    if (mutation.isPending) return
    setError(null)
    if (!description.trim()) {
      setError('Please describe the maintenance issue.')
      return
    }
    mutation.mutate()
  }

  return (
    <PageContainer
      title="New Maintenance Request"
      subtitle="Submit a repair ticket with optional photo evidence to your landlord."
      actions={
        <Link
          to="/maintenance"
          className="inline-flex items-center gap-1.5 px-3.5 py-2 rounded-xl border border-[#E5E9E8] dark:border-[#354139] text-sm font-semibold"
        >
          <ArrowLeft className="w-4 h-4" />
          Back
        </Link>
      }
    >
      <form
        onSubmit={handleSubmit}
        className="max-w-2xl rounded-2xl bg-white dark:bg-[#1B211E] border border-[#E5E9E8] dark:border-[#354139] p-6 sm:p-8 shadow-card space-y-5"
      >
        {error && <ErrorBanner message={error} />}

        <div>
          <label htmlFor="maint-title" className="block text-xs font-semibold mb-1.5">
            Issue Title *
          </label>
          <input
            id="maint-title"
            type="text"
            required
            value={title}
            onChange={(e) => setTitle(e.target.value)}
            placeholder="e.g. Kitchen Sink Leakage"
            className="w-full px-3.5 py-2.5 rounded-xl border border-[#E5E9E8] dark:border-[#354139] bg-[#F5F8F6] dark:bg-[#242C27] text-sm"
          />
        </div>

        <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
          <div>
            <label className="block text-xs font-semibold mb-1.5">Category</label>
            <select
              value={category}
              onChange={(e) => setCategory(e.target.value)}
              className="w-full px-3.5 py-2.5 rounded-xl border border-[#E5E9E8] dark:border-[#354139] bg-[#F5F8F6] dark:bg-[#242C27] text-sm"
            >
              <option value="Plumbing">Plumbing</option>
              <option value="Electrical">Electrical</option>
              <option value="Carpentry">Carpentry</option>
              <option value="Appliances">Appliances</option>
              <option value="Painting">Painting</option>
              <option value="Other">Other</option>
            </select>
          </div>

          <div>
            <label className="block text-xs font-semibold mb-1.5">Priority</label>
            <select
              value={priority}
              onChange={(e) => setPriority(e.target.value as 'Low' | 'Medium' | 'High')}
              className="w-full px-3.5 py-2.5 rounded-xl border border-[#E5E9E8] dark:border-[#354139] bg-[#F5F8F6] dark:bg-[#242C27] text-sm"
            >
              <option value="Low">Low</option>
              <option value="Medium">Medium</option>
              <option value="High">High</option>
            </select>
          </div>
        </div>

        <div>
          <label htmlFor="maint-desc" className="block text-xs font-semibold mb-1.5">
            Detailed Description *
          </label>
          <textarea
            id="maint-desc"
            rows={4}
            required
            value={description}
            onChange={(e) => setDescription(e.target.value)}
            placeholder="Explain where the issue is located and how urgent it is..."
            className="w-full px-3.5 py-2.5 rounded-xl border border-[#E5E9E8] dark:border-[#354139] bg-[#F5F8F6] dark:bg-[#242C27] text-sm"
          />
        </div>

        <div>
          <label className="block text-xs font-semibold mb-1.5">Attach Issue Photo (optional)</label>
          <div className="flex flex-col sm:flex-row items-start sm:items-center gap-4">
            <label className="cursor-pointer inline-flex items-center gap-2 px-4 py-2.5 rounded-xl border border-dashed border-[#079B68] text-[#079B68] dark:text-[#4ADE9A] text-sm font-semibold">
              <ImagePlus className="w-4 h-4" />
              {photoFile ? photoFile.name : 'Upload / Capture Photo'}
              <input type="file" accept="image/jpeg,image/png,image/webp" onChange={handleFileChange} className="hidden" />
            </label>
            {photoPreview && (
              <img
                src={photoPreview}
                alt="Issue preview"
                className="w-28 h-20 rounded-xl object-cover border border-[#E5E9E8] dark:border-[#354139]"
              />
            )}
          </div>
        </div>

        <div className="pt-2 flex justify-end gap-3">
          <Link
            to="/maintenance"
            className="px-5 py-2.5 rounded-xl border border-[#E5E9E8] dark:border-[#354139] text-sm font-semibold"
          >
            Cancel
          </Link>
          <button
            type="submit"
            disabled={mutation.isPending}
            className="inline-flex items-center gap-2 px-6 py-2.5 rounded-xl bg-[#079B68] hover:bg-[#057A52] text-white text-sm font-semibold disabled:opacity-60"
          >
            {mutation.isPending && <Loader2 className="w-4 h-4 animate-spin" />}
            Submit Request
          </button>
        </div>
      </form>
    </PageContainer>
  )
}
