import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { Bell, CheckCheck, Loader2 } from 'lucide-react'
import { notificationService } from '../services/notificationService'
import { extractApiErrorMessage } from '../services/apiClient'
import { PageContainer } from '../components/common/PageContainer'
import { ErrorBanner } from '../components/common/ErrorBanner'
import { EmptyState } from '../components/common/EmptyState'
import { SkeletonStatBox } from '../components/common/SkeletonCard'

export function NotificationsPage() {
  const queryClient = useQueryClient()

  const notificationsQuery = useQuery({
    queryKey: ['notifications', 'list'],
    queryFn: () => notificationService.getNotifications(),
    refetchInterval: 15000,
    refetchIntervalInBackground: false
  })

  const markReadMutation = useMutation({
    mutationFn: (id?: number) => notificationService.markRead(id),
    onSuccess: () => {
      void queryClient.invalidateQueries({ queryKey: ['notifications'] })
    }
  })

  const notifications = notificationsQuery.data ?? []
  const unreadCount = notifications.filter((n) => Number(n.is_read) === 0).length

  return (
    <PageContainer
      title="Notifications"
      subtitle={unreadCount > 0 ? `You have ${unreadCount} unread notification(s).` : 'All caught up!'}
      actions={
        unreadCount > 0 ? (
          <button
            type="button"
            disabled={markReadMutation.isPending}
            onClick={() => markReadMutation.mutate(undefined)}
            className="inline-flex items-center gap-2 px-4 py-2.5 rounded-xl bg-[#079B68] hover:bg-[#057A52] text-white text-sm font-semibold disabled:opacity-60"
          >
            {markReadMutation.isPending ? (
              <Loader2 className="w-4 h-4 animate-spin" />
            ) : (
              <CheckCheck className="w-4 h-4" />
            )}
            Mark All as Read
          </button>
        ) : undefined
      }
    >
      {notificationsQuery.isError && (
        <div className="mb-6">
          <ErrorBanner
            message={extractApiErrorMessage(notificationsQuery.error)}
            onRetry={() => void notificationsQuery.refetch()}
          />
        </div>
      )}

      {notificationsQuery.isLoading ? (
        <div className="space-y-3">
          <SkeletonStatBox />
          <SkeletonStatBox />
          <SkeletonStatBox />
        </div>
      ) : notifications.length === 0 ? (
        <EmptyState
          icon={Bell}
          title="No notifications yet"
          description="Rent reminders, payment receipts, and maintenance updates will appear here."
        />
      ) : (
        <div className="space-y-3 max-w-3xl">
          {notifications.map((n) => {
            const isUnread = Number(n.is_read) === 0
            return (
              <div
                key={n.id}
                onClick={() => {
                  if (isUnread && !markReadMutation.isPending) {
                    markReadMutation.mutate(n.id)
                  }
                }}
                className={`rounded-2xl border p-4 transition-colors cursor-pointer ${
                  isUnread
                    ? 'bg-[#E8F8F1]/60 dark:bg-[#1E3A2F]/40 border-[#079B68]/40'
                    : 'bg-white dark:bg-[#1B211E] border-[#E5E9E8] dark:border-[#354139]'
                }`}
              >
                <div className="flex items-start justify-between gap-3">
                  <div className="flex items-start gap-3">
                    <div
                      className={`w-9 h-9 rounded-xl flex items-center justify-center shrink-0 ${
                        isUnread
                          ? 'bg-[#079B68] text-white'
                          : 'bg-[#F5F8F6] dark:bg-[#242C27] text-[#5B6E6D] dark:text-[#B0BBB5]'
                      }`}
                    >
                      <Bell className="w-4 h-4" />
                    </div>
                    <div>
                      <div className="flex items-center gap-2">
                        <h3 className="font-bold text-sm">{n.title}</h3>
                        {isUnread && (
                          <span className="px-2 py-0.5 rounded-full text-[10px] font-bold bg-[#079B68] text-white">
                            New
                          </span>
                        )}
                      </div>
                      <p className="text-xs text-[#5B6E6D] dark:text-[#B0BBB5] mt-1">{n.message}</p>
                    </div>
                  </div>
                  <span className="text-[11px] text-[#5B6E6D] dark:text-[#B0BBB5] shrink-0">
                    {new Date(n.created_at).toLocaleDateString('en-IN', {
                      day: 'numeric',
                      month: 'short'
                    })}
                  </span>
                </div>
              </div>
            )
          })}
        </div>
      )}
    </PageContainer>
  )
}
