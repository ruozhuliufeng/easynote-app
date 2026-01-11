import { get, post, put, del } from '@/utils/request'

export interface Income {
  id: number
  ledgerId: number
  categoryId?: number
  bankCardId?: number
  amount: number
  source?: string
  remark?: string
  incomeDate: string
}

export interface CreateIncomeParams {
  ledgerId: number
  categoryId?: number
  bankCardId?: number
  amount: number
  source?: string
  remark?: string
  incomeDate: string
}

export interface IncomeQueryParams {
  ledgerId?: number
  categoryId?: number
  startDate?: string
  endDate?: string
  page?: number
  size?: number
}

export const getIncomes = (params?: IncomeQueryParams) => {
  return get<{ code: number; data: { records: Income[]; total: number } }>('/income', params)
}

export const createIncome = (data: CreateIncomeParams) => {
  return post<{ code: number; data: Income }>('/income', data)
}

export const updateIncome = (id: number, data: CreateIncomeParams) => {
  return put<{ code: number; data: null }>(`/income/${id}`, data)
}

export const deleteIncome = (id: number) => {
  return del<{ code: number; data: null }>(`/income/${id}`)
}
