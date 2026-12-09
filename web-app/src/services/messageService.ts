import { apiClient } from './apiClient'
import type { ApiResponse, ChatMessageItem, ConversationItem } from '../types/api'

export const messageService = {
  async getConversations(): Promise<ConversationItem[]> {
    const res = await apiClient.get<ApiResponse<{ conversations: ConversationItem[] }>>('/messages/conversations.php')
    if (res.data.status !== 'success' || !res.data.data) {
      throw new Error(res.data.message || 'Failed to load conversations.')
    }
    return res.data.data.conversations ?? []
  },

  async getMessages(conversationId?: string): Promise<{ conversationId: number | null; messages: ChatMessageItem[] }> {
    const res = await apiClient.get<ApiResponse<{ conversationId?: number; messages: ChatMessageItem[] }>>(
      '/messages/index.php',
      {
        params: conversationId ? { conversation_id: conversationId } : undefined
      }
    )
    if (res.data.status !== 'success' || !res.data.data) {
      throw new Error(res.data.message || 'Failed to load messages.')
    }
    return {
      conversationId: res.data.data.conversationId ?? null,
      messages: res.data.data.messages ?? []
    }
  },

  async sendMessage(text: string, conversationId?: number): Promise<{ conversationId: number; messageId: number }> {
    const res = await apiClient.post<ApiResponse<{ conversationId: number; messageId: number }>>('/messages/send.php', {
      text: text.trim(),
      conversation_id: conversationId ?? 0
    })
    if (res.data.status !== 'success' || !res.data.data) {
      throw new Error(res.data.message || 'Failed to send message.')
    }
    return res.data.data
  },

  async markRead(conversationId: number): Promise<void> {
    const res = await apiClient.post<ApiResponse>('/messages/mark_read.php', {
      conversation_id: conversationId
    })
    if (res.data.status !== 'success') {
      throw new Error(res.data.message || 'Failed to mark messages as read.')
    }
  }
}
