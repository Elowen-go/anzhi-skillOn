import { getUserInfo } from '../../utils/storage';
import { getSubpageHeaderTopPadding, goBackOrSwitchTab } from '../../utils/subpage-navigation';
Page({
  data: { nickname: '', headerTopPadding: 52 },
  onLoad() { const user = getUserInfo() || {}; this.setData({ nickname: user.nickname || user.username || '技能用户', headerTopPadding: getSubpageHeaderTopPadding() }); },
  goBack() { goBackOrSwitchTab('/pages/profile/index'); },
  editProfile() { wx.navigateTo({ url: '/pages/profile/edit' }); },
  openMessages() { wx.switchTab({ url: '/pages/messages/index' }); },
  showAbout() { wx.showModal({ title: '关于 Skillon', content: '连接技能与服务，让每一次交换都更有价值。', showCancel: false }); }
});
