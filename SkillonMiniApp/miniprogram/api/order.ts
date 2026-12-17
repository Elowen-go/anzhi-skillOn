import { API_URLS } from '../utils/config';
import { get, normalizePage, post, put, type ApiPage } from '../utils/request';
import { withQuery } from '../utils/query';
import type { Order } from '../types';

export const getOrders = async (
  userId: string,
  params: Record<string, string | number>
): Promise<ApiPage<Order>> => normalizePage<Order>(await get(`${API_URLS.order.list}${userId}`, params, false));

export const getOrder = (id: string | number) => get<Order>(`${API_URLS.order.detail}${id}`, {}, false);
export const getOrderByNo = (orderNo: string) =>
  get<Order>(`${API_URLS.order.byNo}${encodeURIComponent(orderNo)}`, {}, false);
export const createOrder = (data: Record<string, unknown>) => post<Order>(API_URLS.order.create, data);
export const cancelOrder = (id: string | number) => put<boolean>(`${API_URLS.order.cancel}${id}`, {});
export const completeOrder = (id: string | number) => put<boolean>(`${API_URLS.order.complete}${id}`, {});
export const payOrder = (id: string | number, paymentMethod: number) =>
  put<boolean>(withQuery(`${API_URLS.order.pay}${id}`, { paymentMethod }), {});
