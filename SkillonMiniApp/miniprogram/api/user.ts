import { API_URLS } from '../utils/config';
import { get, post, put } from '../utils/request';
import type { User } from '../types';

export const getUser = (id: string | number) => get<User>(`${API_URLS.user.info}${id}`, {}, false);
export const updateProfile = (data: Record<string, unknown>) => put<User>(API_URLS.user.update, data);
export const changePassword = (oldPassword: string, newPassword: string) =>
  post<boolean>(API_URLS.user.changePassword, { oldPassword, newPassword });

