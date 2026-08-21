export interface AuthResponse {
  token: string
  email: string
  fullName: string
}

export interface UserSummary {
  id: string
  email: string
  fullName: string
  roles: string[]
}
