import { API_URLS } from '../utils/config';
import { get, post, put } from '../utils/request';
import { withQuery } from '../utils/query';
import type { ChatConversation, ChatMessage } from '../types';

export const getConversations = (userId: string) =>
  get<ChatConversation[]>(`${API_URLS.chat.conversations}${userId}`, {}, false);
export const createConversation = (userId1: string, userId2: string | number) =>
  post<ChatConversation>(withQuery(API_URLS.chat.conversations.slice(0, -1), { userId1, userId2 }), {});
export const getChatMessages = (conversationId: string | number) =>
  get<ChatMessage[]>(`${API_URLS.chat.messages}${conversationId}`, {}, false);
export const sendChatMessage = (data: Record<string, unknown>) => post<boolean>(API_URLS.chat.send, data, false);
export const markChatRead = (messageId: string | number) =>
  put<boolean>(`${API_URLS.chat.messages}read/${messageId}`, {}, false);

