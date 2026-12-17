import { requireLogin } from '../../utils/auth';

Component({
  properties: {
    active: {
      type: String,
      value: 'home'
    },
    unreadCount: {
      type: Number,
      value: 0
    }
  },

  data: {
    publishVisible: false
  },

  methods: {
    navigate(e: any) {
      const target = e.currentTarget.dataset.target as string;
      const routes: Record<string, string> = {
        home: '/pages/index/index',
        market: '/pages/services/list',
        messages: '/pages/messages/index',
        profile: '/pages/profile/index'
      };

      if (target === this.properties.active || !routes[target]) {
        return;
      }

      wx.switchTab({ url: routes[target] });
    },

    openPublish() {
      this.setData({ publishVisible: true });
    },

    closePublish() {
      this.setData({ publishVisible: false });
    },

    keepSheetOpen() {
      // Prevent the backdrop tap from closing the sheet.
    },

    choosePublishAction(e: any) {
      const action = e.currentTarget.dataset.action as string;
      this.setData({ publishVisible: false });

      if (action === 'service') {
        wx.switchTab({ url: '/pages/services/list' });
        return;
      }

      if (action === 'match') {
        const target = '/pages/skill/list?mode=match';
        if (requireLogin(target)) {
          wx.navigateTo({ url: target });
        }
        return;
      }

      wx.navigateTo({
        url: action === 'exchange'
          ? '/pages/skill/create?mode=exchange'
          : '/pages/skill/create?mode=demand'
      });
    }
  }
});
