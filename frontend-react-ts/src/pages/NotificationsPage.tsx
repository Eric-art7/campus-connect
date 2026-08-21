import { useEffect, useState } from 'react'
import { api } from '../api/client'

interface NotificationResponse {
  id: string
  type: string
  payload: string
  isRead: boolean
  createdAt: string
}

export default function NotificationsPage() {
  const [items, setItems] = useState<NotificationResponse[]>([])

  async function load() {
    const { data } = await api.get<NotificationResponse[]>('/notifications')
    setItems(data)
  }

  useEffect(() => {
    load()
  }, [])

  async function markRead(id: string) {
    await api.post(`/notifications/${id}/read`)
    load()
  }

  function renderPayload(n: NotificationResponse) {
    if (n.type === 'SYSTEM_ALERT') {
      try {
        const parsed = JSON.parse(n.payload)
        return (
          <>
            {parsed.title && <div className="text-xs font-semibold text-amber-700">📢 {parsed.title}</div>}
            <div className="text-xs text-gray-500">{parsed.message}</div>
          </>
        )
      } catch {
        // fall through to raw payload below
      }
    }
    return n.payload && <div className="text-xs text-gray-500">{n.payload}</div>
  }

  return (
    <div className="mx-auto max-w-xl">
      <h1 className="mb-4 text-2xl font-bold text-gray-800">Notifications</h1>
      {items.length === 0 && <p className="text-sm text-gray-400">You're all caught up.</p>}
      {items.map((n) => (
        <div
          key={n.id}
          onClick={() => !n.isRead && markRead(n.id)}
          className={`mb-2 cursor-pointer rounded-xl border p-3 text-sm ${
            n.isRead ? 'border-gray-200 bg-white text-gray-500' : 'border-indigo-200 bg-indigo-50 text-gray-800'
          }`}
        >
          <div className="font-medium">{n.type.replaceAll('_', ' ')}</div>
          {renderPayload(n)}
          <div className="mt-1 text-xs text-gray-400">{new Date(n.createdAt).toLocaleString()}</div>
        </div>
      ))}
    </div>
  )
}
