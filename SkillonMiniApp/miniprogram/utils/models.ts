import type { Service, SkillExchange } from '../types';
import { resolveAssetUrl } from './url';

const PLACEHOLDER_AVATAR_PATTERN = /(?:^|\/)(?:placeholder|default[-_]?avatar)(?:\.[^/?#]+)?(?:[?#].*)?$/i;

const resolveAvatarUrl = (value?: string | null): string => {
  const avatar = value?.trim() || '';
  return avatar && !PLACEHOLDER_AVATAR_PATTERN.test(avatar) ? resolveAssetUrl(avatar) : '';
};

export const normalizeSkill = (source: SkillExchange): SkillExchange => {
  const userDisplayName = source.userNickname || source.username || '技能伙伴';

  return {
    ...source,
    iCan: source.iCan || source.provideSkill || '',
    iWant: source.iWant || source.wantSkill || '',
    provideSkill: source.iCan || source.provideSkill || '',
    wantSkill: source.iWant || source.wantSkill || '',
    userAvatar: resolveAvatarUrl(source.userAvatar),
    userDisplayName,
    userInitial: userDisplayName.slice(0, 1),
    coverImage: resolveAssetUrl(source.coverImage)
  };
};

export const normalizeService = (source: Service): Service => ({
  ...source,
  coverImage: resolveAssetUrl(source.coverImage || source.images),
  detailImages: source.detailImages
    ? source.detailImages.split(',').map(resolveAssetUrl).join(',')
    : '',
  merchantAvatar: resolveAvatarUrl(source.merchantAvatar),
  orderCount: source.orderCount ?? source.salesCount ?? 0,
  salesCount: source.salesCount ?? source.orderCount ?? 0,
  images: resolveAssetUrl(source.coverImage || source.images)
});
