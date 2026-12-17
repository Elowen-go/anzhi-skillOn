import { acceptApplication, completeSkill, getMyApplications, getMySkills, getSkill, getSkillApplications, rejectApplication, withdrawApplication } from '../../api/skill';
import { getCurrentUserId } from '../../utils/storage';
import type { SkillExchange, SkillExchangeApply } from '../../types';
import { getSubpageHeaderTopPadding, goBackOrSwitchTab } from '../../utils/subpage-navigation';

interface ApplicationCard extends SkillExchangeApply { skillTitle: string; ownerId: string | number; skillStatus: number; }
interface ReceivedCard extends SkillExchangeApply { skillTitle: string; skillStatus: number; }

Page({
  data: { tab: 'skills', skills: [] as SkillExchange[], applications: [] as ApplicationCard[], receivedApplications: [] as ReceivedCard[], loading: true, loadError: false, headerTopPadding: 52 },
  onLoad() { this.setData({ headerTopPadding: getSubpageHeaderTopPadding() }); this.loadData(); },
  goBack() { goBackOrSwitchTab('/pages/profile/index'); },
  onShow() { if (getCurrentUserId()) this.loadData(); },
  async loadData() {
    const userId = getCurrentUserId();
    if (!userId) { this.setData({ loading: false }); return; }
    this.setData({ loading: true, loadError: false });
    try {
      const [skills, applications] = await Promise.all([getMySkills(userId), getMyApplications(userId)]);
      const applicationCards = await Promise.all(applications.map(async item => { const skill = await getSkill(item.skillExchangeId); return { ...item, skillTitle: skill.title, ownerId: skill.userId, skillStatus: skill.status }; }));
      const receivedGroups = await Promise.all(skills.map(async skill => (await getSkillApplications(skill.id)).map(item => ({ ...item, skillTitle: skill.title, skillStatus: skill.status }))));
      this.setData({ skills, applications: applicationCards, receivedApplications: receivedGroups.flat(), loading: false });
    } catch (_error) { this.setData({ loading: false, loadError: true }); }
  },
  switchTab(e: WechatMiniprogram.TouchEvent) { this.setData({ tab: e.currentTarget.dataset.tab }); },
  retry() { this.loadData(); },
  openSkill(e: WechatMiniprogram.TouchEvent) { wx.navigateTo({ url: `/pages/skill/detail?id=${e.currentTarget.dataset.id}` }); },
  withdraw(e: WechatMiniprogram.TouchEvent) { this.confirmAction('撤回申请', '确定撤回这条申请吗？', () => withdrawApplication(e.currentTarget.dataset.id), '已撤回'); },
  accept(e: WechatMiniprogram.TouchEvent) { this.confirmAction('接受申请', '接受后其他申请将自动拒绝，是否继续？', () => acceptApplication(e.currentTarget.dataset.id), '已接受'); },
  reject(e: WechatMiniprogram.TouchEvent) { this.confirmAction('拒绝申请', '确定拒绝这条申请吗？', () => rejectApplication(e.currentTarget.dataset.id), '已拒绝'); },
  complete(e: WechatMiniprogram.TouchEvent) { this.confirmAction('确认完成', '确认本次技能交换已经完成？双方都确认后交换将结束。', () => completeSkill(e.currentTarget.dataset.id), '已确认'); },
  evaluate(e: WechatMiniprogram.TouchEvent) { const { skillId, userId } = e.currentTarget.dataset; wx.navigateTo({ url: `/pages/evaluations/create?skillExchangeId=${skillId}&evaluateeId=${userId}` }); },
  confirmAction(title: string, content: string, action: () => Promise<boolean>, successTitle: string) { wx.showModal({ title, content, success: async ({ confirm }) => { if (!confirm) return; try { await action(); wx.showToast({ title: successTitle, icon: 'success' }); this.loadData(); } catch (_error) { } } }); }
});
