import { useEffect } from 'react'
import { Outlet } from 'react-router-dom'
import Sidebar from '../components/Sidebar'
import AiAssistant from '../components/AiAssistant'
import SystemAlertBanner from '../components/SystemAlertBanner'
import { api } from '../api/client'
import { useAuthStore } from '../store/authStore'
import type { UserSummary } from '../types'

export default function DashboardLayout() {
  const setUserSummary = useAuthStore((s) => s.setUserSummary)

  useEffect(() => {
    api.get<UserSummary>('/me').then(({ data }) => setUserSummary(data)).catch(() => {})
  }, [])

  return (
    <div className="flex">
      <SystemAlertBanner />
      <Sidebar />
      <main className="flex-1 overflow-y-auto bg-gray-50 p-6">
        <Outlet />
      </main>
      <AiAssistant />
    </div>
  )
}
