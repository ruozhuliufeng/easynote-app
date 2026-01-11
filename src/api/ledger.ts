import { get, post, put, del } from '@/utils/request'

// 类型定义
export interface Ledger {
  id: number
  name: string
  icon?: string
  description?: string
  userId: number
  familyId?: number
  isPublic: number
  isFamilyLedger: boolean
  totalIncome: number
  totalExpense: number
  balance: number
}

export interface CreateLedgerParams {
  name: string
  icon?: string
  description?: string
  familyId?: number
  isPublic?: number
}

// API
export const getLedgers = () => {
  return get<{ code: number; data: Ledger[] }>('/ledger/my')
}

export const getLedger = (id: number) => {
  return get<{ code: number; data: Ledger }>(`/ledger/${id}`)
}

export const createLedger = (data: CreateLedgerParams) => {
  return post<{ code: number; data: Ledger }>('/ledger', data)
}

export const updateLedger = (id: number, data: CreateLedgerParams) => {
  return put<{ code: number; data: null }>(`/ledger/${id}`, data)
}

export const deleteLedger = (id: number) => {
  return del<{ code: number; data: null }>(`/ledger/${id}`)
}
