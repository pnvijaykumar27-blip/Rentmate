import type { ReactNode } from 'react'

interface PageContainerProps {
  title?: string
  subtitle?: string
  actions?: ReactNode
  children: ReactNode
}

export function PageContainer({ title, subtitle, actions, children }: PageContainerProps) {
  return (
    <div className="max-w-7xl mx-auto w-full px-4 sm:px-6 lg:px-8 py-6 sm:py-8">
      {(title || subtitle || actions) && (
        <div className="mb-6 flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
          <div>
            {title && (
              <h1 className="text-2xl sm:text-3xl font-bold tracking-tight text-[#172B2A] dark:text-[#F1F5F2]">
                {title}
              </h1>
            )}
            {subtitle && (
              <p className="mt-1 text-sm text-[#5B6E6D] dark:text-[#B0BBB5]">{subtitle}</p>
            )}
          </div>
          {actions && <div className="flex items-center gap-3 shrink-0">{actions}</div>}
        </div>
      )}
      {children}
    </div>
  )
}
