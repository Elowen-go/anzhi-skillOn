const HISTORY_KEY = 'skillon_browse_history';
export interface HistoryEntry { type: 'service' | 'skill'; id: string; title: string; image?: string; viewedAt: string; }

export const getBrowseHistory = (): HistoryEntry[] => {
  const value = wx.getStorageSync(HISTORY_KEY);
  return Array.isArray(value) ? value as HistoryEntry[] : [];
};

export const addBrowseHistory = (entry: Omit<HistoryEntry, 'viewedAt'>): void => {
  const next = [{ ...entry, viewedAt: new Date().toISOString() }, ...getBrowseHistory().filter(item => !(item.type === entry.type && item.id === entry.id))].slice(0, 50);
  wx.setStorageSync(HISTORY_KEY, next);
};

export const clearBrowseHistory = (): void => { wx.removeStorageSync(HISTORY_KEY); };
