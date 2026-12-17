import { getService, getServiceReviews } from '../../api/service';
import { addCollection, checkCollection, removeCollection } from '../../api/collection';
import { getCurrentUserId, isLoggedIn } from '../../utils/storage';
import { requireLogin } from '../../utils/auth';
import { normalizePage } from '../../utils/request';
import type { Evaluation, Service } from '../../types';
import { addBrowseHistory } from '../../utils/history';

Page({
  data: { service: null as Service | null, isCollected: false, loading: true, loadError: false, reviewList: [] as Evaluation[], ratingStars: '☆☆☆☆☆', merchantInitial: 'S' },
  onLoad(options: Record<string, string>) { if (options.id) this.loadServiceDetail(options.id); else this.setData({ loading: false, loadError: true }); },
  async loadServiceDetail(serviceId: string) {
    this.setData({ loading: true, loadError: false });
    try {
      const service = await getService(serviceId);
      addBrowseHistory({ type: 'service', id: String(service.id), title: service.title, image: service.coverImage });
      this.setData({ service, loading: false, ratingStars: this.buildStars(service.rating || 0), merchantInitial: (service.merchantName || 'S').slice(0, 1) });
      this.loadReviews(serviceId); this.loadCollectionStatus(serviceId);
    } catch (_error) { this.setData({ service: null, loading: false, loadError: true }); }
  },
  buildStars(rating: number) { const filled = Math.max(0, Math.min(5, Math.round(rating))); return '★'.repeat(filled) + '☆'.repeat(5 - filled); },
  async loadReviews(serviceId: string) { try { const response = await getServiceReviews(serviceId); this.setData({ reviewList: normalizePage<Evaluation>(response).records }); } catch (_error) { this.setData({ reviewList: [] }); } },
  async loadCollectionStatus(serviceId: string) { const userId = getCurrentUserId(); if (!userId || !isLoggedIn()) return; try { this.setData({ isCollected: await checkCollection(userId, serviceId) }); } catch (_error) { } },
  retry() { const id = this.data.service?.id; if (id) this.loadServiceDetail(String(id)); },
  goBack() { wx.navigateBack(); },
  async toggleCollect() { const service = this.data.service; const userId = getCurrentUserId(); if (!service || !requireLogin(`/pages/services/detail?id=${service.id}`) || !userId) return; try { if (this.data.isCollected) await removeCollection(userId, service.id); else await addCollection(userId, service.id); const isCollected = !this.data.isCollected; this.setData({ isCollected }); wx.showToast({ title: isCollected ? '已收藏' : '已取消收藏', icon: 'success' }); } catch (_error) { } },
  goToShare() { wx.showShareMenu({ withShareTicket: true }); wx.showToast({ title: '可通过右上角分享', icon: 'none' }); },
  goToChat() { const service = this.data.service; if (!service || !requireLogin(`/pages/services/detail?id=${service.id}`)) return; if (!service.merchantUserId) { wx.showToast({ title: '暂时无法联系该服务商', icon: 'none' }); return; } wx.navigateTo({ url: `/pages/chat/list?targetUserId=${service.merchantUserId}` }); },
  buyNow() { const service = this.data.service; if (!service || !requireLogin(`/pages/services/detail?id=${service.id}`)) return; wx.navigateTo({ url: `/pages/orders/create?serviceId=${service.id}` }); },
  onShareAppMessage() { const service = this.data.service; return { title: service?.title || 'Skillon 技能服务', path: `/pages/services/detail?id=${service?.id || ''}` }; }
});
