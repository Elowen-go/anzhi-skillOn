import { get, put } from '../../utils/request';
import { API_URLS } from '../../utils/config';
import type { Message } from '../../types';
import { getUserInfo } from '../../utils/storage';

interface MessageCard extends Message {
  title: string;
  typeLabel: string;
  icon: string;
  color: string;
}

Page({
  data: {
    messageList: [] as MessageCard[],
    allMessages: [] as MessageCard[],
    currentType: '',
    currentTypeLabel: '最近消息',
    unreadCount: 3,
    loading: false,
    headerTopPadding: 54,
    menuRightSpace: 96,
    messageShortcuts: [
      { type: '2', label: '订单通知', icon: '▣', color: 'green', count: 1 },
      { type: '3', label: '交换申请', icon: '♥', color: 'pink', count: 1 },
      { type: '1', label: '系统通知', icon: '★', color: 'yellow', count: 1 },
      { type: 'chat', label: '会话消息', icon: '●', color: 'blue', count: 0 }
    ]
  },

  onLoad() {
    this.setSafeArea();
    this.loadMessages();
  },

  onShow() {
    wx.hideTabBar({ animation: false });
  },

  setSafeArea() {
    const systemInfo = wx.getSystemInfoSync();
    const menuButton = wx.getMenuButtonBoundingClientRect();
    const statusBarHeight = systemInfo.statusBarHeight || 24;
    const windowWidth = systemInfo.windowWidth || 375;
    const sideSpace = Math.max(88, windowWidth - menuButton.left + 8);
    this.setData({
      headerTopPadding: statusBarHeight + 8,
      menuRightSpace: sideSpace
    });
  },

  normalizeMessage(message: Message): MessageCard {
    const typeMeta: Record<number, { title: string; label: string; icon: string; color: string }> = {
      1: { title: '平台通知', label: '系统通知', icon: '★', color: 'yellow' },
      2: { title: '订单服务助手', label: '订单通知', icon: '▣', color: 'green' },
      3: { title: '技能交换助手', label: '交换申请', icon: '♥', color: 'pink' }
    };
    const meta = typeMeta[message.type] || typeMeta[1];
    return {
      ...message,
      title: meta.title,
      typeLabel: meta.label,
      icon: meta.icon,
      color: meta.color
    };
  },

  async loadMessages() {
    this.setData({ loading: true });
    try {
      const user = getUserInfo();
      const userId = user?.id || 1;
      const data = await get(API_URLS.message.list + userId, {}, false);
      const messages = (data?.data || data || []) as Message[];
      const normalized = messages.map(item => this.normalizeMessage(item));
      this.setMessageData(normalized);
    } catch (error) {
      console.error('加载消息失败:', error);
      this.loadMockMessages();
    } finally {
      this.setData({ loading: false });
    }
  },

  setMessageData(messages: MessageCard[]) {
    const unreadCount = messages.filter(item => item.isRead === 0).length;
    const shortcuts = this.data.messageShortcuts.map(item => ({
      ...item,
      count: item.type === 'chat'
        ? 0
        : messages.filter(message => String(message.type) === item.type && message.isRead === 0).length
    }));
    this.setData({
      allMessages: messages,
      messageList: this.filterMessages(messages, this.data.currentType),
      unreadCount,
      messageShortcuts: shortcuts
    });
  },

  filterMessages(messages: MessageCard[], type: string): MessageCard[] {
    if (!type || type === 'chat') return messages;
    return messages.filter(item => String(item.type) === type);
  },

  loadMockMessages() {
    const mockMessages = [
      { id: 1, senderId: 1, receiverId: 2, content: '订单 SKL20260921001 已创建，请在 30 分钟内完成支付。', type: 2, isRead: 0, createTime: '10分钟前' },
      { id: 2, senderId: 3, receiverId: 2, content: '张明设计师接受了你的技能交换申请，现在可以开始沟通。', type: 3, isRead: 0, createTime: '30分钟前' },
      { id: 3, senderId: 1, receiverId: 2, content: '技能匹配推荐已更新，为你找到了 4 位合适的交换伙伴。', type: 1, isRead: 0, createTime: '1小时前' },
      { id: 4, senderId: 1, receiverId: 2, content: '商家已接单，将按约定时间与你联系。', type: 2, isRead: 1, createTime: '昨天 14:30' },
      { id: 5, senderId: 4, receiverId: 2, content: '你的交换申请已成功提交，请等待对方确认。', type: 3, isRead: 1, createTime: '昨天 10:20' }
    ] as Message[];
    this.setMessageData(mockMessages.map(item => this.normalizeMessage(item)));
  },

  selectShortcut(e: any) {
    const type = e.currentTarget.dataset.type as string;
    if (type === 'chat') {
      wx.navigateTo({ url: '/pages/chat/list' });
      return;
    }
    const shortcut = this.data.messageShortcuts.find(item => item.type === type);
    const nextType = this.data.currentType === type ? '' : type;
    this.setData({
      currentType: nextType,
      currentTypeLabel: nextType ? shortcut?.label || '最近消息' : '最近消息',
      messageList: this.filterMessages(this.data.allMessages, nextType)
    });
  },

  async openMessage(e: any) {
    const messageId = Number(e.currentTarget.dataset.id);
    const message = this.data.allMessages.find(item => item.id === messageId);
    if (!message) return;
    if (message.isRead === 0) await this.markRead(messageId);

    if (message.type === 2) {
      wx.navigateTo({ url: '/pages/orders/list' });
    } else if (message.type === 3) {
      wx.navigateTo({ url: '/pages/skill/list' });
    } else {
      wx.showModal({ title: message.title, content: message.content, showCancel: false });
    }
  },

  async markRead(messageId: number) {
    try {
      await put(API_URLS.message.markRead + messageId, {}, false);
    } catch (error) {
      console.error('标记已读失败:', error);
    }

    const updated = this.data.allMessages.map(item => item.id === messageId ? { ...item, isRead: 1 } : item);
    this.setMessageData(updated);
  },

  async markAllRead() {
    const user = getUserInfo();
    const userId = user?.id || 1;
    try {
      await put(API_URLS.message.markAllRead + userId, {}, false);
    } catch (error) {
      console.error('全部标记已读失败:', error);
    }
    const updated = this.data.allMessages.map(item => ({ ...item, isRead: 1 }));
    this.setMessageData(updated);
    wx.showToast({ title: '已全部标记为已读', icon: 'success' });
  }
});
