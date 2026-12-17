import { getMessages, markAllMessagesRead, markMessageRead } from '../../api/message';
import { getOrderByNo, getOrders } from '../../api/order';
import type { Message } from '../../types';
import { getCurrentUserId } from '../../utils/storage';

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
    unreadCount: 0,
    loading: false,
    loadError: false,
    headerTopPadding: 54,
    menuRightSpace: 96,
    messageShortcuts: [
      { type: '2', label: '订单通知', icon: '▣', color: 'green', count: 0 },
      { type: '3', label: '交换申请', icon: '♥', color: 'pink', count: 0 },
      { type: '1', label: '系统通知', icon: '★', color: 'yellow', count: 0 },
      { type: 'chat', label: '会话消息', icon: '●', color: 'blue', count: 0 }
    ]
  },

  onLoad() {
    this.setSafeArea();
  },

  onShow() {
    wx.hideTabBar({ animation: false });
    this.loadMessages();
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
      const userId = getCurrentUserId();
      if (!userId) { this.setData({ loading: false }); return; }
      const data = await getMessages(userId);
      const normalized = data.records.map(item => this.normalizeMessage(item));
      this.setMessageData(normalized);
    } catch (error) {
      console.error('加载消息失败:', error);
      this.setData({ messageList: [], allMessages: [], loadError: true });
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
    const messageId = String(e.currentTarget.dataset.id || '');
    const message = this.data.allMessages.find(item => String(item.id) === messageId);
    if (!message) return;
    if (message.isRead === 0) void this.markRead(message.id);

    if (message.type === 2) {
      await this.openOrderNotification(message);
    } else if (message.type === 3) {
      wx.navigateTo({ url: '/pages/skill/list' });
    } else {
      wx.showModal({ title: message.title, content: message.content, showCancel: false });
    }
  },

  async openOrderNotification(message: MessageCard) {
    const orderNo = this.getOrderNoFromMessage(message.content);
    const userId = getCurrentUserId();
    if (!orderNo || !userId) {
      wx.navigateTo({ url: '/pages/orders/list' });
      return;
    }

    try {
      const order = await getOrderByNo(orderNo);
      wx.navigateTo({ url: `/pages/orders/detail?id=${order.id}` });
      return;
    } catch (error) {
      // Older backend processes do not expose the order-number endpoint yet.
      // Fall back to the established user order list so existing notifications
      // can still open their detail page without waiting for a server restart.
      console.warn('按订单号定位订单失败，尝试从订单列表匹配:', error);
    }

    try {
      const page = await getOrders(userId, { page: 1, size: 100 });
      const order = page.records.find(item => item.orderNo === orderNo);
      if (order) {
        wx.navigateTo({ url: `/pages/orders/detail?id=${order.id}` });
        return;
      }
    } catch (error) {
      console.error('从订单列表定位订单失败:', error);
    }

    wx.showToast({ title: '未找到对应订单，已打开订单列表', icon: 'none' });
    wx.navigateTo({ url: '/pages/orders/list' });
  },

  getOrderNoFromMessage(content: string) {
    return content.match(/\bORDER[A-Z0-9_-]+\b/i)?.[0] || '';
  },

  async markRead(messageId: string | number) {
    try {
      await markMessageRead(messageId);
    } catch (error) {
      console.error('标记已读失败:', error);
    }

    const updated = this.data.allMessages.map(item => String(item.id) === String(messageId) ? { ...item, isRead: 1 } : item);
    this.setMessageData(updated);
  },

  async markAllRead() {
    const userId = getCurrentUserId();
    if (!userId) return;
    try {
      await markAllMessagesRead(userId);
    } catch (error) {
      console.error('全部标记已读失败:', error);
    }
    const updated = this.data.allMessages.map(item => ({ ...item, isRead: 1 }));
    this.setMessageData(updated);
    wx.showToast({ title: '已全部标记为已读', icon: 'success' });
  }
});
