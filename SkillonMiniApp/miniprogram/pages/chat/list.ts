import { get } from '../../utils/request';
import { API_URLS } from '../../utils/config';

interface Conversation {
  id: number;
  name: string;
  avatar: string;
  lastMessage: string;
  time: string;
  unreadCount: number;
}

Page({
  data: {
    conversationList: [] as Conversation[],
    searchKeyword: ''
  },

  onLoad() {
    this.loadConversations();
  },

  onShow() {
    this.loadConversations();
  },

  async loadConversations() {
    try {
      const data = await get(API_URLS.chat.conversations, {}, false);
      const conversations = data.data || data;
      this.setData({ conversationList: conversations });
    } catch (error) {
      console.error('加载聊天列表失败:', error);
      this.loadMockConversations();
    }
  },

  loadMockConversations() {
    const mockConversations: Conversation[] = [
      { id: 1, name: '设计师小王', avatar: 'https://mmbiz.qpic.cn/mmbiz/icTdbqWNOwNRna42FI242Lcia07jQodd2FJGIYQfG0LAJGFxM4FbnQP6yfMxBgJ0F3YRqJCJ1aPAK2dQagdusBZg/0', lastMessage: '好的，我已经收到您的需求，明天给您出初稿...', time: '5分钟前', unreadCount: 2 },
      { id: 2, name: '张明设计师', avatar: 'https://design.gemcoder.com/staticResource/echoAiSystemImages/3b377f1239031c2f1cc37226e12684a3.png', lastMessage: '关于技能交换，我们什么时候方便聊聊？', time: '30分钟前', unreadCount: 1 },
      { id: 3, name: '李摄影', avatar: 'https://design.gemcoder.com/staticResource/echoAiSystemImages/81f05abddd71a0167719f03239bc7d6d.png', lastMessage: '好的，没问题，周末可以约拍', time: '2小时前', unreadCount: 0 },
      { id: 4, name: '客服中心', avatar: 'https://mmbiz.qpic.cn/mmbiz/icTdbqWNOwNRna42FI242Lcia07jQodd2FJGIYQfG0LAJGFxM4FbnQP6yfMxBgJ0F3YRqJCJ1aPAK2dQagdusBZg/0', lastMessage: '您好，请问有什么可以帮助您的？', time: '昨天', unreadCount: 0 }
    ];
    this.setData({ conversationList: mockConversations });
  },

  onSearchInput(e: any) {
    this.setData({ searchKeyword: e.detail.value });
  },

  goToChatDetail(e: any) {
    const id = e.currentTarget.dataset.id;
    const name = e.currentTarget.dataset.name;
    wx.navigateTo({
      url: `/pages/chat/detail?id=${id}&name=${encodeURIComponent(name)}`
    });
  }
});