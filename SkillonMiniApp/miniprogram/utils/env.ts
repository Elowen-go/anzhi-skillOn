export type AppEnvironment = 'development' | 'trial' | 'release';

interface EnvironmentConfig {
  apiBaseUrl: string;
}

const ENVIRONMENTS: Record<AppEnvironment, EnvironmentConfig> = {
  development: {
    apiBaseUrl: 'http://localhost:8080'
  },
  trial: {
    apiBaseUrl: 'https://api-test.skillon.example.com'
  },
  release: {
    apiBaseUrl: 'https://api.skillon.example.com'
  }
};

const API_OVERRIDE_KEY = 'skillon_api_base_url';

export const getAppEnvironment = (): AppEnvironment => {
  try {
    const info = wx.getAccountInfoSync();
    const envVersion = info.miniProgram.envVersion;
    return envVersion === 'release' ? 'release' : envVersion === 'trial' ? 'trial' : 'development';
  } catch (_error) {
    return 'development';
  }
};

export const getApiBaseUrl = (): string => {
  const override = wx.getStorageSync(API_OVERRIDE_KEY) as string;
  if (override) return override.replace(/\/$/, '');
  return ENVIRONMENTS[getAppEnvironment()].apiBaseUrl.replace(/\/$/, '');
};

export const setDevelopmentApiBaseUrl = (url: string): void => {
  if (getAppEnvironment() !== 'development') return;
  const normalized = url.trim().replace(/\/$/, '');
  if (normalized) wx.setStorageSync(API_OVERRIDE_KEY, normalized);
  else wx.removeStorageSync(API_OVERRIDE_KEY);
};
