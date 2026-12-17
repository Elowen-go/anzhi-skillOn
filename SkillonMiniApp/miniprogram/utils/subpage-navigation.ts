export const getSubpageHeaderTopPadding = (): number => {
  const system = wx.getSystemInfoSync();
  const menu = wx.getMenuButtonBoundingClientRect();
  return Math.max((system.statusBarHeight || 24) + 8, menu.top);
};

export const goBackOrSwitchTab = (tabUrl: string): void => {
  wx.navigateBack({ fail: () => wx.switchTab({ url: tabUrl }) });
};
