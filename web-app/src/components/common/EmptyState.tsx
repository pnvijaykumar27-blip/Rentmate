import type { ReactNode } from 'react'
import type { LucideIcon } from 'lucide-react'

interface EmptyStateProps {
  icon: LucideIcon
  title: string
  description: string
  action?: ReactNode
}

export function EmptyState({ icon: Icon, title, description, action }: EmptyStateProps) {
  return (
    <div className="rounded-2xl bg-white dark:bg-[#1B211E] border border-[#E5E9E8] dark:border-[#354139] p-10 text-center shadow-card">
      <div className="w-12 h-12 mx-auto rounded-2xl bg-[#E8F8F1] dark:bg-[#1E3A2F] text-[#079B68] dark:text-[#4ADE9A] flex items-center justify-center">
        <Icon className="w-6 h-6" />
      </div>
      <h3 className="mt-4 text-base font-bold text-[#172B2A] dark:text-[#F1F5F2]">{title}</h3>
      <p className="mt-1.5 text-sm text-[#5B6E6D] dark:text-[#B0BBB5] max-w-md mx-auto">{description}</p>
      {action && <div className="mt-5">{action}</div>}
    </div>
  )
}
