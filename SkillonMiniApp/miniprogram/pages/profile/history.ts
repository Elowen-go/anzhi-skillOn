import { getBrowseHistory, clearBrowseHistory, type HistoryEntry } from '../../utils/history';
import { getSubpageHeaderTopPadding, goBackOrSwitchTab } from '../../utils/subpage-navigation';

Page({
  data: { entries: [] as HistoryEntry[], loading: true, headerTopPadding: 52 },
  onLoad() { this.setData({ headerTopPadding: getSubpageHeaderTopPadding() }); },
  goBack() { goBackOrSwitchTab('/pages/profile/index'); },
  onShow() { this.setData({ entries: getBrowseHistory(), loading: false }); },
  openEntry(e: WechatMiniprogram.TouchEvent) { const { type, id } = e.currentTarget.dataset; wx.navigateTo({ url: `/pages/${type === 'service' ? 'services' : 'skill'}/detail?id=${id}` }); },
  clear() { wx.showModal({ title: '清空浏览记录', content: '确定清空全部浏览记录吗？', success: ({ confirm }) => { if (confirm) { clearBrowseHistory(); this.setData({ entries: [] }); } } }); }
});
