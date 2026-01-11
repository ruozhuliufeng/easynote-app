import { get, post, put, del } from '@/utils/request'

export interface Family {
  id: number
  name: string
  description?: string
  inviteCode: string
  createUser: number
}

export interface FamilyMember {
  id: number
  familyId: number
  userId: number
  username: string
  nickname?: string
  phone?: string
  role: number
  createTime: string
}

export const getCurrentFamily = () => {
  return get<{ code: number; data: Family | null }>('/family/current')
}

export const createFamily = (data: { name: string; description?: string }) => {
  return post<{ code: number; data: Family }>('/family', data)
}

export const updateFamily = (data: { name: string; description?: string }) => {
  return put<{ code: number; data: null }>('/family', data)
}

export const joinFamily = (inviteCode: string) => {
  return post<{ code: number; data: null }>('/family/join', { inviteCode })
}

export const leaveFamily = () => {
  return post<{ code: number; data: null }>('/family/leave')
}

export const getFamilyMembers = (familyId: number) => {
  return get<{ code: number; data: FamilyMember[] }>(`/family/${familyId}/members`)
}

export const removeFamilyMember = (memberId: number) => {
  return del<{ code: number; data: null }>(`/family/member/${memberId}`)
}
