import { get, post, put, del } from '@/utils/request'

export interface Expense {
  id: number
  ledgerId: number
  categoryId?: number
  bankCardId?: number
  amount: number
  purpose?: string
  remark?: string
  expenseDate: string
}

export interface CreateExpenseParams {
  ledgerId: number
  categoryId?: number
  bankCardId?: number
  amount: number
  purpose?: string
  remark?: string
  expenseDate: string
}

export interface ExpenseQueryParams {
  ledgerId?: number
  categoryId?: number
  startDate?: string
  endDate?: string
  page?: number
  size?: number
}

export const getExpenses = (params?: ExpenseQueryParams) => {
  return get<{ code: number; data: { records: Expense[]; total: number } }>('/expense', params)
}

export const createExpense = (data: CreateExpenseParams) => {
  return post<{ code: number; data: Expense }>('/expense', data)
}

export const updateExpense = (id: number, data: CreateExpenseParams) => {
  return put<{ code: number; data: null }>(`/expense/${id}`, data)
}

export const deleteExpense = (id: number) => {
  return del<{ code: number; data: null }>(`/expense/${id}`)
}
