import { API_URLS } from '../utils/config';
import { del, get, post } from '../utils/request';
import { withQuery } from '../utils/query';
import type { Collection } from '../types';

export const checkCollection = (userId: string, serviceId: string | number) =>
  get<boolean>(withQuery(API_URLS.collection.check, { userId, serviceId }), {}, false);
export const addCollection = (userId: string, serviceId: string | number) =>
  post<boolean>(withQuery(API_URLS.collection.add, { userId, serviceId }), {});
export const removeCollection = (userId: string, serviceId: string | number) =>
  del<boolean>(withQuery(API_URLS.collection.remove, { userId, serviceId }));
export const getCollections = (userId: string) =>
  get<Collection[]>(`${API_URLS.collection.list}${userId}`, {}, false);
