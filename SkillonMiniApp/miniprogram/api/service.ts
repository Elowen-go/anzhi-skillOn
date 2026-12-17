import { API_URLS } from '../utils/config';
import { get, normalizePage, type ApiPage } from '../utils/request';
import { normalizeService } from '../utils/models';
import { withQuery } from '../utils/query';
import type { Evaluation, Service } from '../types';

export const getServices = async (params: Record<string, string | number>): Promise<ApiPage<Service>> => {
  const page = normalizePage<Service>(await get(API_URLS.service.search, params, false));
  return { ...page, records: page.records.map(normalizeService) };
};

export const getService = async (id: string | number): Promise<Service> =>
  normalizeService(await get<Service>(`${API_URLS.service.detail}${id}`, {}, false));

export const getServiceReviews = (id: string | number) =>
  get<ApiPage<Evaluation>>(withQuery(`${API_URLS.evaluation.create}/service/${id}`, { page: 1, size: 10 }), {}, false);

