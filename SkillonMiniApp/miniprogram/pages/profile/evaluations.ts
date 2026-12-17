import { get } from '../../utils/request';
import { API_URLS } from '../../utils/config';
import { getCurrentUserId } from '../../utils/storage';
import { getSubpageHeaderTopPadding, goBackOrSwitchTab } from '../../utils/subpage-navigation';

Page({
  data: { evaluations: [] as Array<Record<string, unknown>>, loading: true, headerTopPadding: 52 },
  onLoad() {
    this.setData({ headerTopPadding: getSubpageHeaderTopPadding() });
    this.load();
  },
  goBack() {
    goBackOrSwitchTab('/pages/profile/index');
  },
  async load() {
    const userId = getCurrentUserId();
    if (!userId) { this.setData({ loading: false }); return; }
    try {
      const data = await get<Record<string, Array<Record<string, unknown>>>>(`${API_URLS.evaluation.user}${userId}`, {}, false);
      const evaluations = [...(data.orderEvaluations || []), ...(data.skillEvaluations || [])];
      this.setData({ evaluations, loading: false });
    } catch (_error) { this.setData({ evaluations: [], loading: false }); }
  }
});
