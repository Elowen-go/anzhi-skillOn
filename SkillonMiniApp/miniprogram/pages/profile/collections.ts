import { getCollections } from '../../api/collection';
import { getService } from '../../api/service';
import { getCurrentUserId } from '../../utils/storage';
import { getSubpageHeaderTopPadding, goBackOrSwitchTab } from '../../utils/subpage-navigation';

interface CollectionCard { id: string | number; serviceId: string | number; title: string; merchantName: string; createTime: string; }
Page({
  data: { collections: [] as CollectionCard[], loading: true, headerTopPadding: 52 },
  onLoad() { this.setData({ headerTopPadding: getSubpageHeaderTopPadding() }); this.load(); },
  goBack() { goBackOrSwitchTab('/pages/profile/index'); },
  async load() { const userId = getCurrentUserId(); if (!userId) { this.setData({ loading: false }); return; } try { const rows = await getCollections(userId); const collections = await Promise.all(rows.map(async row => { try { const service = await getService(row.serviceId); return { id: row.id, serviceId: row.serviceId, title: service.title, merchantName: service.merchantName || '认证服务商', createTime: row.createTime }; } catch (_error) { return { id: row.id, serviceId: row.serviceId, title: '服务已下架', merchantName: '', createTime: row.createTime }; } })); this.setData({ collections, loading: false }); } catch (_error) { this.setData({ collections: [], loading: false }); } },
  openService(e: WechatMiniprogram.TouchEvent) { wx.navigateTo({ url: `/pages/services/detail?id=${e.currentTarget.dataset.id}` }); }
});
