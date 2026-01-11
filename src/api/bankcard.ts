import { get, post, put, del } from '@/utils/request'

export interface BankCard {
  id: number
  cardNumber: string
  bankName: string
  cardType: number
  balance: number
  creditLimit?: number
  remark?: string
}

export interface CreateBankCardParams {
  cardNumber: string
  bankName: string
  cardType: number
  balance?: number
  creditLimit?: number
  remark?: string
}

export const getBankCards = () => {
  return get<{ code: number; data: BankCard[] }>('/bank-card')
}

export const createBankCard = (data: CreateBankCardParams) => {
  return post<{ code: number; data: BankCard }>('/bank-card', data)
}

export const updateBankCard = (id: number, data: CreateBankCardParams) => {
  return put<{ code: number; data: null }>(`/bank-card/${id}`, data)
}

export const deleteBankCard = (id: number) => {
  return del<{ code: number; data: null }>(`/bank-card/${id}`)
}
