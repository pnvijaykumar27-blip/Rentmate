export function SkeletonCard() {
  return (
    <div className="rounded-2xl overflow-hidden bg-white dark:bg-[#1B211E] border border-[#E5E9E8] dark:border-[#354139] shadow-card animate-pulse">
      <div className="h-44 bg-[#E5E9E8] dark:bg-[#242C27]" />
      <div className="p-5 space-y-3">
        <div className="h-4 bg-[#E5E9E8] dark:bg-[#242C27] rounded w-3/4" />
        <div className="h-3 bg-[#E5E9E8] dark:bg-[#242C27] rounded w-1/2" />
        <div className="flex gap-2 pt-1">
          <div className="h-5 bg-[#E5E9E8] dark:bg-[#242C27] rounded w-14" />
          <div className="h-5 bg-[#E5E9E8] dark:bg-[#242C27] rounded w-20" />
        </div>
        <div className="pt-3 border-t border-[#E5E9E8] dark:border-[#354139] flex justify-between">
          <div className="h-5 bg-[#E5E9E8] dark:bg-[#242C27] rounded w-24" />
          <div className="h-4 bg-[#E5E9E8] dark:bg-[#242C27] rounded w-16" />
        </div>
      </div>
    </div>
  )
}

export function SkeletonStatBox() {
  return (
    <div className="rounded-2xl bg-white dark:bg-[#1B211E] border border-[#E5E9E8] dark:border-[#354139] p-5 shadow-card animate-pulse">
      <div className="h-3 bg-[#E5E9E8] dark:bg-[#242C27] rounded w-24" />
      <div className="mt-3 h-7 bg-[#E5E9E8] dark:bg-[#242C27] rounded w-16" />
      <div className="mt-2 h-3 bg-[#E5E9E8] dark:bg-[#242C27] rounded w-28" />
    </div>
  )
}
