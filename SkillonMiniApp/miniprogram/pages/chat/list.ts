import { createConversation, getConversations } from '../../api/chat';
import { getUser } from '../../api/user';
import { getCurrentUserId } from '../../utils/storage';
import type { ChatConversation, User } from '../../types';
import { getSubpageHeaderTopPadding, goBackOrSwitchTab } from '../../utils/subpage-navigation';
import { resolveAssetUrl } from '../../utils/url';

interface ConversationCard extends ChatConversation { otherUserId: string; name: string; initial: string; avatar: string; lastMessage: string; time: string; }

const getDisplayName = (user?: User): string => {
  const nickname = String(user?.nickname || '').trim();
  const username = String(user?.username || '').trim();
  if (nickname) return nickname;
  if (username && !/^wx_[a-f0-9]{24}$/i.test(username)) return username;
  return '技能伙伴';
};

const getAvatarUrl = (user?: User): string => {
  const avatar = String(user?.avatar || '').trim();
  if (!avatar || /(?:placeholder|default[-_]?avatar)/i.test(avatar)) return '';
  return resolveAssetUrl(avatar);
};

const toConversationCard = (conversation: ChatConversation, currentUserId: string, user?: User): ConversationCard => {
  const otherUserId = String(conversation.userId1) === currentUserId
    ? String(conversation.userId2)
    : String(conversation.userId1);
  const name = getDisplayName(user);
  return {
    ...conversation,
    otherUserId,
    name,
    initial: name.slice(0, 1),
    avatar: getAvatarUrl(user),
    lastMessage: conversation.lastMessage || '开始聊天吧',
    time: conversation.updateTime || conversation.createTime || ''
  };
};

Page({
  pageActive: true,
  loadingConversations: false,
  openingChat: false,
  data: { conversationList: [] as ConversationCard[], visibleConversations: [] as ConversationCard[], searchKeyword: '', loading: true, loadError: false, targetUserId: '', loadedOnce: false, headerTopPadding: 52 },
  onLoad(options: Record<string, string>) { this.setData({ targetUserId: options.targetUserId || '', headerTopPadding: getSubpageHeaderTopPadding() }); this.loadConversations(); },
  goBack() { this.pageActive = false; goBackOrSwitchTab('/pages/messages/index'); },
  onShow() { this.pageActive = true; if (this.data.loadedOnce && getCurrentUserId()) this.loadConversations(); },
  onHide() { this.pageActive = false; },
  onUnload() { this.pageActive = false; },
  async loadConversations() {
    if (this.loadingConversations) return;
    const userId = getCurrentUserId();
    if (!userId) { this.setData({ loading: false }); return; }
    this.loadingConversations = true;
    this.setData({ loading: true, loadError: false });
    try {
      const conversations = await getConversations(userId);
      const otherUserIds = Array.from(new Set(conversations.map(item =>
        String(item.userId1) === userId ? String(item.userId2) : String(item.userId1)
      )));
      const profileResults = await Promise.allSettled(otherUserIds.map(id => getUser(id)));
      const profiles = new Map<string, User>();
      profileResults.forEach((result, index) => {
        if (result.status === 'fulfilled') profiles.set(otherUserIds[index], result.value);
      });
      if (!this.pageActive) return;
      const cards = conversations.map(item => {
        const otherUserId = String(item.userId1) === userId ? String(item.userId2) : String(item.userId1);
        return toConversationCard(item, userId, profiles.get(otherUserId));
      });
      const targetUserId = this.data.targetUserId;
      const keyword = this.data.searchKeyword;
      this.setData({ conversationList: cards, visibleConversations: cards.filter(item => !keyword || item.name.includes(keyword)), loading: false, loadedOnce: true, targetUserId: '' });
      if (targetUserId) await this.openTargetConversation(targetUserId);
    } catch (_error) {
      if (this.pageActive) this.setData({ conversationList: [], visibleConversations: [], loading: false, loadError: true });
    } finally { this.loadingConversations = false; }
  },
  retry() { this.loadConversations(); },
  onSearchInput(e: WechatMiniprogram.Input) { const searchKeyword = e.detail.value; this.setData({ searchKeyword, visibleConversations: this.data.conversationList.filter(item => !searchKeyword || item.name.includes(searchKeyword)) }); },
  async openTargetConversation(targetUserId: string) {
    const currentUserId = getCurrentUserId();
    if (!this.pageActive || !currentUserId || !targetUserId || currentUserId === targetUserId) return;
    const existing = this.data.conversationList.find(item => String(item.userId1) === targetUserId || String(item.userId2) === targetUserId);
    if (existing) { this.openChat(existing, true); return; }
    try {
      const [conversation, profile] = await Promise.all([
        createConversation(currentUserId, targetUserId),
        getUser(targetUserId).catch(() => undefined)
      ]);
      this.openChat(toConversationCard(conversation, currentUserId, profile), true);
    }
    catch (_error) {
      if (this.pageActive) this.setData({ targetUserId, loadError: true });
    }
  },
  openChat(e: WechatMiniprogram.TouchEvent | ConversationCard, replaceList = false) {
    if (!this.pageActive || this.openingChat) return;
    const conversation = 'currentTarget' in e ? this.data.conversationList.find(item => String(item.id) === String(e.currentTarget.dataset.id)) : e;
    if (!conversation) return;
    this.openingChat = true;
    const options = {
      url: `/pages/chat/detail?id=${conversation.id}&name=${encodeURIComponent(conversation.name)}`,
      fail: () => {
        if (!this.pageActive) return;
        if (replaceList) this.setData({ targetUserId: conversation.otherUserId, loadError: true });
        wx.showToast({ title: '无法打开聊天，请重试', icon: 'none' });
      },
      complete: () => { this.openingChat = false; }
    };
    // 定向联系时替换中转页，使返回直接回到商品或技能详情。
    if (replaceList) wx.redirectTo(options);
    else wx.navigateTo(options);
  },
  goToChatDetail(e: WechatMiniprogram.TouchEvent) { this.openChat(e); },
  onAvatarError(e: WechatMiniprogram.ImageError) {
    const index = Number(e.currentTarget.dataset.index);
    if (!Number.isInteger(index) || !this.data.visibleConversations[index]) return;
    const id = this.data.visibleConversations[index].id;
    const visibleConversations = this.data.visibleConversations.map(item => item.id === id ? { ...item, avatar: '' } : item);
    const conversationList = this.data.conversationList.map(item => item.id === id ? { ...item, avatar: '' } : item);
    this.setData({ visibleConversations, conversationList });
  },
  noop() { }
});
