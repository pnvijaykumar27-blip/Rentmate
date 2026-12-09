import { useEffect, useRef, useState, type FormEvent } from 'react'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { ArrowLeft, Loader2, MessageSquare, Search, Send } from 'lucide-react'
import { messageService } from '../services/messageService'
import { extractApiErrorMessage } from '../services/apiClient'
import { PageContainer } from '../components/common/PageContainer'
import { ErrorBanner } from '../components/common/ErrorBanner'
import { EmptyState } from '../components/common/EmptyState'
import { SkeletonStatBox } from '../components/common/SkeletonCard'

export function MessagesPage() {
  const queryClient = useQueryClient()
  const [selectedConvId, setSelectedConvId] = useState<string | null>(null)
  const [searchQuery, setSearchQuery] = useState('')
  const [messageText, setMessageText] = useState('')
  const [sendError, setSendError] = useState<string | null>(null)
  const messagesEndRef = useRef<HTMLDivElement | null>(null)

  const conversationsQuery = useQuery({
    queryKey: ['messages', 'conversations'],
    queryFn: () => messageService.getConversations(),
    refetchInterval: 8000,
    refetchIntervalInBackground: false
  })

  const conversations = conversationsQuery.data ?? []

  useEffect(() => {
    if (!selectedConvId && conversations.length > 0) {
      setSelectedConvId(conversations[0].id)
    }
  }, [conversations, selectedConvId])

  const activeConv = conversations.find((c) => c.id === selectedConvId) ?? null

  const messagesQuery = useQuery({
    queryKey: ['messages', 'thread', selectedConvId],
    queryFn: () => messageService.getMessages(selectedConvId ?? undefined),
    enabled: Boolean(selectedConvId),
    refetchInterval: 4000,
    refetchIntervalInBackground: false
  })

  const markReadMutation = useMutation({
    mutationFn: (convId: number) => messageService.markRead(convId),
    onSuccess: () => {
      void queryClient.invalidateQueries({ queryKey: ['messages', 'conversations'] })
    }
  })

  useEffect(() => {
    if (selectedConvId && activeConv && activeConv.unreadCount > 0 && !markReadMutation.isPending) {
      markReadMutation.mutate(Number(selectedConvId))
    }
  }, [selectedConvId, activeConv?.unreadCount])

  useEffect(() => {
    messagesEndRef.current?.scrollIntoView({ behavior: 'smooth' })
  }, [messagesQuery.data?.messages.length])

  const sendMutation = useMutation({
    mutationFn: () =>
      messageService.sendMessage(
        messageText,
        selectedConvId ? Number(selectedConvId) : undefined
      ),
    onSuccess: (res) => {
      setMessageText('')
      setSendError(null)
      if (!selectedConvId && res.conversationId) {
        setSelectedConvId(String(res.conversationId))
      }
      void queryClient.invalidateQueries({ queryKey: ['messages'] })
    },
    onError: (err) => setSendError(extractApiErrorMessage(err))
  })

  const handleSend = (e: FormEvent) => {
    e.preventDefault()
    if (!messageText.trim() || sendMutation.isPending) return
    sendMutation.mutate()
  }

  const filteredConvs = conversations.filter((c) => {
    if (!searchQuery.trim()) return true
    const q = searchQuery.toLowerCase()
    return (
      c.name.toLowerCase().includes(q) ||
      c.lastMessage.toLowerCase().includes(q) ||
      c.category.toLowerCase().includes(q)
    )
  })

  const messages = messagesQuery.data?.messages ?? []

  return (
    <PageContainer
      title="Messages"
      subtitle="Communicate directly with landlords and tenants with real-time conversation updates."
    >
      {conversationsQuery.isError && (
        <div className="mb-4">
          <ErrorBanner
            message={extractApiErrorMessage(conversationsQuery.error)}
            onRetry={() => void conversationsQuery.refetch()}
          />
        </div>
      )}

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-5 min-h-[540px]">
        {/* Left: Conversations List */}
        <div
          className={`rounded-2xl bg-white dark:bg-[#1B211E] border border-[#E5E9E8] dark:border-[#354139] p-4 shadow-card flex flex-col ${
            selectedConvId ? 'hidden lg:flex' : 'flex'
          }`}
        >
          <div className="relative mb-3">
            <Search className="w-4 h-4 text-[#5B6E6D] absolute left-3 top-1/2 -translate-y-1/2" />
            <input
              type="text"
              value={searchQuery}
              onChange={(e) => setSearchQuery(e.target.value)}
              placeholder="Search conversations..."
              className="w-full pl-9 pr-3 py-2 rounded-xl border border-[#E5E9E8] dark:border-[#354139] bg-[#F5F8F6] dark:bg-[#242C27] text-sm"
            />
          </div>

          {conversationsQuery.isLoading ? (
            <div className="space-y-3">
              <SkeletonStatBox />
              <SkeletonStatBox />
            </div>
          ) : filteredConvs.length === 0 ? (
            <EmptyState
              icon={MessageSquare}
              title="No conversations"
              description="Messages with your landlord or tenants will appear here."
            />
          ) : (
            <div className="space-y-2 overflow-y-auto flex-1">
              {filteredConvs.map((c) => {
                const isSelected = c.id === selectedConvId
                return (
                  <button
                    key={c.id}
                    type="button"
                    onClick={() => setSelectedConvId(c.id)}
                    className={`w-full text-left p-3 rounded-xl border transition-colors flex items-center gap-3 ${
                      isSelected
                        ? 'bg-[#E8F8F1] dark:bg-[#1E3A2F] border-[#079B68]/40'
                        : 'bg-[#F5F8F6]/60 dark:bg-[#242C27]/60 border-transparent hover:border-[#E5E9E8] dark:hover:border-[#354139]'
                    }`}
                  >
                    <div className="w-10 h-10 rounded-full bg-[#079B68] text-white font-bold text-xs flex items-center justify-center shrink-0">
                      {c.initials}
                    </div>
                    <div className="min-w-0 flex-1">
                      <div className="flex items-center justify-between gap-2">
                        <p className="font-bold text-sm truncate">{c.name}</p>
                        <span className="text-[11px] text-[#5B6E6D] dark:text-[#B0BBB5] shrink-0">{c.time}</span>
                      </div>
                      <div className="flex items-center justify-between gap-2 mt-0.5">
                        <p className="text-xs text-[#5B6E6D] dark:text-[#B0BBB5] truncate">{c.lastMessage}</p>
                        {c.unreadCount > 0 && (
                          <span className="px-1.5 py-0.5 rounded-full bg-[#079B68] text-white text-[10px] font-bold">
                            {c.unreadCount}
                          </span>
                        )}
                      </div>
                    </div>
                  </button>
                )
              })}
            </div>
          )}
        </div>

        {/* Right: Active Chat Thread */}
        <div
          className={`lg:col-span-2 rounded-2xl bg-white dark:bg-[#1B211E] border border-[#E5E9E8] dark:border-[#354139] shadow-card flex flex-col overflow-hidden ${
            !selectedConvId ? 'hidden lg:flex' : 'flex'
          }`}
        >
          {activeConv ? (
            <>
              {/* Chat Header */}
              <div className="px-5 py-3.5 border-b border-[#E5E9E8] dark:border-[#354139] flex items-center gap-3">
                <button
                  type="button"
                  onClick={() => setSelectedConvId(null)}
                  className="lg:hidden p-1.5 rounded-lg border border-[#E5E9E8] dark:border-[#354139]"
                  aria-label="Back to conversations"
                >
                  <ArrowLeft className="w-4 h-4" />
                </button>
                <div className="w-9 h-9 rounded-full bg-[#079B68] text-white font-bold text-xs flex items-center justify-center">
                  {activeConv.initials}
                </div>
                <div>
                  <h2 className="font-bold text-sm">{activeConv.name}</h2>
                  <p className="text-xs text-[#079B68] dark:text-[#4ADE9A]">{activeConv.category}</p>
                </div>
              </div>

              {/* Messages */}
              <div className="flex-1 p-5 space-y-3 overflow-y-auto max-h-[420px] bg-[#F5F8F6]/50 dark:bg-[#141816]/40">
                {messagesQuery.isLoading ? (
                  <div className="space-y-3">
                    <SkeletonStatBox />
                    <SkeletonStatBox />
                  </div>
                ) : messagesQuery.isError ? (
                  <ErrorBanner
                    message={extractApiErrorMessage(messagesQuery.error)}
                    onRetry={() => void messagesQuery.refetch()}
                  />
                ) : messages.length === 0 ? (
                  <EmptyState
                    icon={MessageSquare}
                    title="No messages yet"
                    description="Start the conversation by sending a message below."
                  />
                ) : (
                  messages.map((m) => (
                    <div
                      key={m.id}
                      className={`flex ${m.isFromMe ? 'justify-end' : 'justify-start'}`}
                    >
                      <div
                        className={`max-w-[78%] rounded-2xl px-4 py-2.5 text-sm shadow-sm ${
                          m.isFromMe
                            ? 'bg-[#079B68] text-white rounded-br-sm'
                            : 'bg-white dark:bg-[#242C27] text-[#172B2A] dark:text-[#F1F5F2] border border-[#E5E9E8] dark:border-[#354139] rounded-bl-sm'
                        }`}
                      >
                        <p className="whitespace-pre-wrap break-words">{m.text}</p>
                        <p
                          className={`mt-1 text-[10px] text-right ${
                            m.isFromMe ? 'text-white/75' : 'text-[#5B6E6D] dark:text-[#B0BBB5]'
                          }`}
                        >
                          {m.time}
                        </p>
                      </div>
                    </div>
                  ))
                )}
                <div ref={messagesEndRef} />
              </div>

              {sendError && (
                <div className="px-4 py-2 bg-red-50 dark:bg-red-950/30 text-xs text-red-700 dark:text-red-300">
                  {sendError}
                </div>
              )}

              {/* Input Bar */}
              <form
                onSubmit={handleSend}
                className="p-3.5 border-t border-[#E5E9E8] dark:border-[#354139] flex items-center gap-2.5"
              >
                <input
                  type="text"
                  value={messageText}
                  onChange={(e) => setMessageText(e.target.value)}
                  placeholder="Type a message..."
                  className="flex-1 px-4 py-2.5 rounded-xl border border-[#E5E9E8] dark:border-[#354139] bg-[#F5F8F6] dark:bg-[#242C27] text-sm"
                />
                <button
                  type="submit"
                  disabled={!messageText.trim() || sendMutation.isPending}
                  className="inline-flex items-center gap-1.5 px-4 py-2.5 rounded-xl bg-[#079B68] hover:bg-[#057A52] text-white text-sm font-semibold disabled:opacity-50"
                >
                  {sendMutation.isPending ? (
                    <Loader2 className="w-4 h-4 animate-spin" />
                  ) : (
                    <Send className="w-4 h-4" />
                  )}
                  Send
                </button>
              </form>
            </>
          ) : (
            <div className="flex-1 flex items-center justify-center p-8">
              <EmptyState
                icon={MessageSquare}
                title="Select a conversation"
                description="Choose a conversation from the left to view messages."
              />
            </div>
          )}
        </div>
      </div>
    </PageContainer>
  )
}
