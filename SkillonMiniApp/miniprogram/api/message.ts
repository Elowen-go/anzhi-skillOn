import { API_URLS } from '../utils/config';
import { get, normalizePage, put, type ApiPage } from '../utils/request';
import type { Message } from '../types';

export const getMessages = async (userId: string): Promise<ApiPage<Message>> =>
  normalizePage<Message>(await get(`${API_URLS.message.list}${userId}`, { page: 1, size: 50 }, false));
export const markMessageRead = (id: string | number) => put<boolean>(`${API_URLS.message.markRead}${id}`, {}, false);
export const markAllMessagesRead = (userId: string) => put<boolean>(`${API_URLS.message.markAllRead}${userId}`, {}, false);

