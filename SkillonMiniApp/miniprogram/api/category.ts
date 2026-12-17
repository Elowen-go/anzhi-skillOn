import type { CategoryTreeNode } from '../types';
import { API_URLS } from '../utils/config';
import { get } from '../utils/request';

export const getCategoryTree = async (): Promise<CategoryTreeNode[]> => {
  const categories = await get<CategoryTreeNode[]>(API_URLS.category.tree, {}, false);
  return Array.isArray(categories) ? categories : [];
};
