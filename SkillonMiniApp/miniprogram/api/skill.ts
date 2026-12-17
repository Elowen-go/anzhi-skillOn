import { API_URLS, BASE_URL } from '../utils/config';
import { del, get, normalizePage, post, put, type ApiPage } from '../utils/request';
import { normalizeSkill } from '../utils/models';
import { withQuery } from '../utils/query';
import type { SkillExchange, SkillExchangeApply, SkillExchangeMatch } from '../types';

export const getSkills = async (params: Record<string, string | number>): Promise<ApiPage<SkillExchange>> => {
  const page = normalizePage<SkillExchange>(await get(API_URLS.skill.search, params, false));
  return { ...page, records: page.records.map(normalizeSkill) };
};

export const getHotSkills = async (topN = 8): Promise<SkillExchange[]> => {
  const records = await get<SkillExchange[]>(API_URLS.skill.hot, { topN }, false);
  return (records || []).map(normalizeSkill);
};

export const getSkillCities = async (): Promise<string[]> => {
  const cities = await get<string[]>(API_URLS.skill.cities, {}, false);
  return Array.isArray(cities) ? cities.filter(Boolean) : [];
};

export const getSkill = async (id: string | number): Promise<SkillExchange> =>
  normalizeSkill(await get<SkillExchange>(`${API_URLS.skill.detail}${id}`, {}, false));

export const createSkill = (data: Record<string, unknown>) => post<SkillExchange>(API_URLS.skill.create, data);
export const updateSkill = (id: string | number, data: Record<string, unknown>) =>
  put<SkillExchange>(`${API_URLS.skill.detail}${id}`, data);
export const deleteSkill = (id: string | number) => del<boolean>(`${API_URLS.skill.detail}${id}`);

export const applySkill = (id: string | number, description: string) =>
  post<SkillExchange>(withQuery(`${API_URLS.skill.apply}${id}`, { applyDescription: description }), {});

export const getMySkills = async (userId: string) => {
  const records = await get<SkillExchange[]>(`${BASE_URL}/skill-exchange/user/${userId}`, {}, false);
  return (records || []).map(normalizeSkill);
};
export const getMyApplications = (userId: string) =>
  get<SkillExchangeApply[]>(`${API_URLS.skill.myApplications}${userId}`, {}, false);
export const getSkillApplications = (skillId: string | number) =>
  get<SkillExchangeApply[]>(`${BASE_URL}/skill-exchange/applications/${skillId}`, {}, false);
export const acceptApplication = (id: string | number) =>
  post<boolean>(`${BASE_URL}/skill-exchange/application/accept/${id}`, {});
export const rejectApplication = (id: string | number) =>
  post<boolean>(`${BASE_URL}/skill-exchange/application/reject/${id}`, {});
export const withdrawApplication = (id: string | number) =>
  post<boolean>(`${BASE_URL}/skill-exchange/application/withdraw/${id}`, {});
export const completeSkill = (id: string | number) =>
  post<boolean>(`${BASE_URL}/skill-exchange/complete/${id}`, {});
export const evaluateSkill = (
  id: string | number,
  evaluateeId: string | number,
  rating: number,
  comment: string
) => post<boolean>(withQuery(`${BASE_URL}/skill-exchange/evaluate/${id}`, { evaluateeId, rating, comment }), {});
export const getSkillMatches = async (userId: string, limit = 3): Promise<SkillExchangeMatch[]> => {
  const records = await get<SkillExchangeMatch[]>(
    `${BASE_URL}/skill-exchange/match/user/${userId}`,
    { limit }
  );
  return (records || []).map(item => ({
    ...item,
    skillExchange: normalizeSkill(item.skillExchange)
  }));
};
