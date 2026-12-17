import { post } from '../utils/request';
import { BASE_URL } from '../utils/config';
export const submitComplaint = (data: Record<string, unknown>) => post<boolean>(`${BASE_URL}/complaints`, data);
