import { get } from '@/utils/request'

export interface Category {
  id: number
  name: string
  icon?: string
  type: number // 1-收入 2-支出
  parentId?: number
  sort: number
}

export const getCategories = (type?: number) => {
  return get<{ code: number; data: Category[] }>('/category', type ? { type } : undefined)
}
