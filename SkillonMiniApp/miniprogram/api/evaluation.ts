import { API_URLS } from '../utils/config';
import { post } from '../utils/request';
export const createEvaluation = (data: Record<string, unknown>) => post(API_URLS.evaluation.create, data);

