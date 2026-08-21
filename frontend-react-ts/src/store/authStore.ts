import { create } from 'zustand'
import type { AuthResponse, UserSummary } from '../types'

interface AuthState {
  token: string | null
  email: string | null
  fullName: string | null
  userId: string | null
  roles: string[]
  isAuthenticated: boolean
  setAuth: (auth: AuthResponse) => void
  setUserSummary: (summary: UserSummary) => void
  logout: () => void
}

const STORAGE_KEY = 'campusconnect_auth'

function loadInitial(): Pick<AuthState, 'token' | 'email' | 'fullName' | 'userId' | 'roles'> {
  try {
    const raw = sessionStorage.getItem(STORAGE_KEY)
    if (raw) return JSON.parse(raw)
  } catch {
    // ignore
  }
  return { token: null, email: null, fullName: null, userId: null, roles: [] }
}

export const useAuthStore = create<AuthState>((set, get) => ({
  ...loadInitial(),
  isAuthenticated: !!loadInitial().token,
  setAuth: (auth) => {
    const next = {
      token: auth.token,
      email: auth.email,
      fullName: auth.fullName,
      userId: get().userId,
      roles: get().roles,
    }
    sessionStorage.setItem(STORAGE_KEY, JSON.stringify(next))
    set({ ...next, isAuthenticated: true })
  },
  setUserSummary: (summary) => {
    const raw = sessionStorage.getItem(STORAGE_KEY)
    const parsed = raw ? JSON.parse(raw) : {}
    const next = { ...parsed, userId: summary.id, roles: summary.roles }
    sessionStorage.setItem(STORAGE_KEY, JSON.stringify(next))
    set({ userId: summary.id, roles: summary.roles })
  },
  logout: () => {
    sessionStorage.removeItem(STORAGE_KEY)
    set({ token: null, email: null, fullName: null, userId: null, roles: [], isAuthenticated: false })
  },
}))
