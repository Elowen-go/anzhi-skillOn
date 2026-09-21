import { post, get } from '../../utils/request';
import { API_URLS, STORAGE_KEYS } from '../../utils/config';
import { isLoggedIn } from '../../utils/storage';
import type { Category } from '../../types';

interface CategoryOption {
  id: string;
  name: string;
}

interface PublishForm {
  title: string;
  iCan: string;
  iWant: string;
  categoryId: string;
  city: string;
  learnType: number;
  description: string;
  tags: string[];
  coverImage: string;
}

Page({
  data: {
    mode: 'exchange',
    pageTitle: '发布技能交换',
    pageSubtitle: '用你擅长的，交换你想学的',
    headerTopPadding: 52,
    menuRightSpace: 94,
    submitting: false,
    uploading: false,
    agreed: true,
    tagInput: '',
    coverPreview: '',
    categoryName: '请选择技能分类',
    categories: [
      { id: '1', name: '设计' },
      { id: '2', name: '编程' },
      { id: '3', name: '视频' },
      { id: '4', name: '音频' },
      { id: '5', name: '写作' },
      { id: '6', name: '摄影' },
      { id: '7', name: '营销' }
    ] as CategoryOption[],
    form: {
      title: '',
      iCan: '',
      iWant: '',
      categoryId: '',
      city: '',
      learnType: 0,
      description: '',
      tags: [] as string[],
      coverImage: ''
    } as PublishForm
  },

  onLoad(options: Record<string, string>) {
    this.setSafeArea();
    this.applyMode(options.mode === 'demand' ? 'demand' : 'exchange');
    this.loadCategories();
  },

  setSafeArea() {
    const systemInfo = wx.getSystemInfoSync();
    const menuButton = wx.getMenuButtonBoundingClientRect();
    const statusBarHeight = systemInfo.statusBarHeight || 24;
    const windowWidth = systemInfo.windowWidth || 375;
    this.setData({
      headerTopPadding: statusBarHeight + 8,
      menuRightSpace: Math.max(88, windowWidth - menuButton.left + 8)
    });
  },

  applyMode(mode: string) {
    const isDemand = mode === 'demand';
    this.setData({
      mode: isDemand ? 'demand' : 'exchange',
      pageTitle: isDemand ? '发布学习需求' : '发布技能交换',
      pageSubtitle: isDemand ? '说清楚想学什么，更容易遇见合适的人' : '用你擅长的，交换你想学的'
    });
  },

  switchMode(e: any) {
    const mode = e.currentTarget.dataset.mode as string;
    if (mode === this.data.mode) return;
    this.applyMode(mode);
  },

  async loadCategories() {
    try {
      const data = await get(API_URLS.category.list, {}, false);
      const categories = (Array.isArray(data) ? data : []) as Category[];
      if (categories.length > 0) {
        this.setData({
          categories: categories
            .filter(item => item.status !== 0)
            .map(item => ({ id: String(item.id), name: item.name }))
        });
      }
    } catch (error) {
      console.error('加载技能分类失败:', error);
    }
  },

  goBack() {
    wx.navigateBack({
      fail: () => wx.switchTab({ url: '/pages/index/index' })
    });
  },

  onFieldInput(e: any) {
    const field = e.currentTarget.dataset.field as keyof PublishForm;
    this.setData({ [`form.${field}`]: e.detail.value });
  },

  chooseCategory() {
    wx.showActionSheet({
      itemList: this.data.categories.map(item => item.name),
      success: (res) => {
        const category = this.data.categories[res.tapIndex];
        this.setData({
          'form.categoryId': category.id,
          categoryName: category.name
        });
      }
    });
  },

  selectLearnType(e: any) {
    this.setData({ 'form.learnType': Number(e.currentTarget.dataset.value) });
  },

  onTagInput(e: any) {
    this.setData({ tagInput: e.detail.value });
  },

  addTag() {
    const tag = this.data.tagInput.trim().replace(/^#/, '');
    if (!tag) return;
    if (this.data.form.tags.length >= 5) {
      wx.showToast({ title: '最多添加 5 个标签', icon: 'none' });
      return;
    }
    if (this.data.form.tags.includes(tag)) {
      wx.showToast({ title: '这个标签已经添加了', icon: 'none' });
      return;
    }
    this.setData({
      'form.tags': [...this.data.form.tags, tag],
      tagInput: ''
    });
  },

  removeTag(e: any) {
    const index = Number(e.currentTarget.dataset.index);
    this.setData({
      'form.tags': this.data.form.tags.filter((_, itemIndex) => itemIndex !== index)
    });
  },

  chooseCover() {
    if (this.data.uploading) return;
    wx.chooseMedia({
      count: 1,
      mediaType: ['image'],
      sourceType: ['album', 'camera'],
      sizeType: ['compressed'],
      success: (res) => {
        const filePath = res.tempFiles[0]?.tempFilePath;
        if (!filePath) return;
        this.setData({ coverPreview: filePath });
        this.uploadCover(filePath);
      }
    });
  },

  uploadCover(filePath: string) {
    const token = wx.getStorageSync(STORAGE_KEYS.USER_TOKEN);
    if (!token) {
      wx.showToast({ title: '登录后才能上传封面', icon: 'none' });
      return;
    }

    this.setData({ uploading: true });
    wx.uploadFile({
      url: API_URLS.file.upload,
      filePath,
      name: 'file',
      header: { Authorization: `Bearer ${token}` },
      success: (res) => {
        try {
          const response = JSON.parse(res.data) as { code: number; data?: string; message?: string };
          if ((response.code === 0 || response.code === 200) && response.data) {
            this.setData({ 'form.coverImage': response.data });
            wx.showToast({ title: '封面上传成功', icon: 'success' });
          } else {
            wx.showToast({ title: response.message || '封面上传失败', icon: 'none' });
          }
        } catch (error) {
          console.error('解析上传响应失败:', error);
          wx.showToast({ title: '封面上传失败', icon: 'none' });
        }
      },
      fail: () => wx.showToast({ title: '封面上传失败', icon: 'none' }),
      complete: () => this.setData({ uploading: false })
    });
  },

  removeCover() {
    this.setData({ coverPreview: '', 'form.coverImage': '' });
  },

  toggleAgreement() {
    this.setData({ agreed: !this.data.agreed });
  },

  validateForm(): string {
    const { form, mode, agreed, uploading } = this.data;
    if (form.title.trim().length < 4) return '标题至少填写 4 个字';
    if (mode === 'exchange' && !form.iCan.trim()) return '请填写你能提供的技能';
    if (!form.iWant.trim()) return '请填写你想学习的技能';
    if (!form.categoryId) return '请选择技能分类';
    if (!form.city.trim()) return '请填写所在城市';
    if (form.description.trim().length < 10) return '详细说明至少填写 10 个字';
    if (uploading) return '请等待封面上传完成';
    if (!agreed) return '请先阅读并同意发布规范';
    return '';
  },

  async submitForm() {
    if (this.data.submitting) return;
    if (!isLoggedIn()) {
      wx.showToast({ title: '请先登录后再发布', icon: 'none' });
      return;
    }

    const validationMessage = this.validateForm();
    if (validationMessage) {
      wx.showToast({ title: validationMessage, icon: 'none' });
      return;
    }

    const { form, mode } = this.data;
    const payload = {
      title: form.title.trim(),
      iCan: form.iCan.trim() || '可协商',
      iWant: form.iWant.trim(),
      categoryId: Number(form.categoryId),
      tags: form.tags.join(','),
      city: form.city.trim(),
      description: form.description.trim(),
      learnType: form.learnType,
      coverImage: form.coverImage,
      status: 1,
      viewCount: 0,
      applyCount: 0
    };

    this.setData({ submitting: true });
    try {
      const created = await post(API_URLS.skill.create, payload);
      wx.showToast({
        title: mode === 'demand' ? '需求发布成功' : '技能发布成功',
        icon: 'success',
        duration: 1300
      });
      setTimeout(() => {
        if (created?.id) {
          wx.redirectTo({ url: `/pages/skill/detail?id=${created.id}` });
        } else {
          wx.redirectTo({ url: '/pages/skill/list' });
        }
      }, 1300);
    } catch (error) {
      console.error('发布技能失败:', error);
      wx.showToast({ title: '发布失败，请稍后重试', icon: 'none' });
    } finally {
      this.setData({ submitting: false });
    }
  }
});
