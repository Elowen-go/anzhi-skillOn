import { getApiBaseUrl } from './env';

const ABSOLUTE_URL_PATTERN = /^https?:\/\//i;

export const resolveAssetUrl = (value?: string | null): string => {
  if (!value) return '';
  if (ABSOLUTE_URL_PATTERN.test(value) || value.startsWith('wxfile://') || value.startsWith('data:')) {
    return value;
  }

  const cleanPath = value.startsWith('/') ? value : `/api/files/${value}`;
  return `${getApiBaseUrl()}${cleanPath}`;
};

