import { Loader2 } from 'lucide-react'

interface LoadingSpinnerProps {
  label?: string
  fullScreen?: boolean
}

export function LoadingSpinner({ label = 'Loading...', fullScreen = false }: LoadingSpinnerProps) {
  if (fullScreen) {
    return (
      <div className="min-h-screen flex flex-col items-center justify-center bg-[#F5F8F6] dark:bg-[#121614] px-4">
        <Loader2 className="w-8 h-8 text-[#079B68] dark:text-[#4ADE9A] animate-spin" />
        <p className="mt-3 text-sm font-medium text-[#5B6E6D] dark:text-[#B0BBB5]">{label}</p>
      </div>
    )
  }

  return (
    <div className="flex items-center justify-center py-10">
      <Loader2 className="w-6 h-6 text-[#079B68] dark:text-[#4ADE9A] animate-spin" />
      <span className="ml-2.5 text-sm font-medium text-[#5B6E6D] dark:text-[#B0BBB5]">{label}</span>
    </div>
  )
}
