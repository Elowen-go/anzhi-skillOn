import { get, post } from '../../utils/request';
import { API_URLS } from '../../utils/config';
import type { Message } from '../../types';

Page({
  data: {
    messageList: [] as Message[],
    currentType: '',
    currentTypeLabel: '全部',
    unreadCount: 3,
    messageTypes: [
      { value: '', label: '全部' },
      { value: '1', label: '系统通知' },
      { value: '2', label: '订单消息' },
      { value: '3', label: '技能交换' }
    ]
  },

  onLoad() {
    this.loadMessages();
  },

  async loadMessages() {
    try {
      const data = await get(API_URLS.message.list + '1', {}, false);
      const messages = data.data || data;
      this.setData({ messageList: messages });
    } catch (error) {
      console.error('加载消息失败:', error);
      this.loadMockMessages();
    }
  },

  loadMockMessages() {
    const mockMessages: Message[] = [
      { id: 1, content: '您的订单 SKL20240115001 已提交成功，请尽快完成支付', type: 2, isRead: 0, createTime: '10分钟前' },
      { id: 2, content: '用户 张明设计师 接受了您的技能交换申请，请尽快联系对方', type: 3, isRead: 0, createTime: '30分钟前' },
      { id: 3, content: '平台新功能上线：技能匹配推荐功能已开启', type: 1, isRead: 0, createTime: '1小时前' },
      { id: 4, content: '您的订单 SKL20240114002 商家已接单', type: 2, isRead: 1, createTime: '昨天 14:30' },
      { id: 5, content: '技能交换申请已提交，等待对方确认', type: 3, isRead: 1, createTime: '昨天 10:20' }
    ];
    
    const filteredMessages = this.data.currentType 
      ? mockMessages.filter(msg => msg.type.toString() === this.data.currentType)
      : mockMessages;
    
    this.setData({ messageList: filteredMessages });
  },

  switchType(e: any) {
    const value = e.currentTarget.dataset.value;
    const option = this.data.messageTypes.find(opt => opt.value === value);
    this.setData({ 
      currentType: value, 
      currentTypeLabel: option?.label || '全部' 
    });
    this.loadMessages();
  },

  async markRead(e: any) {
    const messageId = e.currentTarget.dataset.id;
    
    try {
      await post(API_URLS.message.markRead + messageId, {});
      
      const updatedList = this.data.messageList.map(msg => 
        msg.id === messageId ? { ...msg, isRead: 1 } : msg
      );
      this.setData({ messageList: updatedList });
      
      if (this.data.unreadCount > 0) {
        this.setData({ unreadCount: this.data.unreadCount - 1 });
      }
    } catch (error) {
      console.error('标记已读失败:', error);
    }
  }
});