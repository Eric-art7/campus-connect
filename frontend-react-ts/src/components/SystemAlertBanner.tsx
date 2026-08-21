import { useEffect, useRef, useState } from 'react'
import { Client } from '@stomp/stompjs'
import SockJS from 'sockjs-client'
import { useAuthStore } from '../store/authStore'
import type { BroadcastAlertPayload } from '../types/social'

// Subscribes to /topic/broadcast the moment a user is logged into the dashboard, so an
// admin alert (e.g. "campus closure") shows up instantly for everyone currently online,
// on top of the per-user Notification row they'll also see in their Notifications tab.
export default function SystemAlertBanner() {
  const token = useAuthStore((s) => s.token)
  const [alerts, setAlerts] = useState<BroadcastAlertPayload[]>([])
  const clientRef = useRef<Client | null>(null)

  useEffect(() => {
    if (!token) return

    const client = new Client({
      webSocketFactory: () => new SockJS('/ws') as any,
      connectHeaders: { Authorization: `Bearer ${token}` },
      reconnectDelay: 3000,
      onConnect: () => {
        client.subscribe('/topic/broadcast', (msg) => {
          const alert: BroadcastAlertPayload = JSON.parse(msg.body)
          setAlerts((prev) => [alert, ...prev])
        })
      },
    })
    client.activate()
    clientRef.current = client

    return () => {
      client.deactivate()
    }
  }, [token])

  if (alerts.length === 0) return null

  return (
    <div className="fixed left-0 right-0 top-0 z-50 flex flex-col gap-1 p-2">
      {alerts.map((alert, i) => (
        <div
          key={i}
          className="mx-auto flex w-full max-w-2xl items-start justify-between gap-3 rounded-xl border border-amber-300 bg-amber-50 p-3 shadow-md"
        >
          <div>
            {alert.title && <div className="text-sm font-semibold text-amber-800">📢 {alert.title}</div>}
            <div className="text-sm text-amber-700">{alert.message}</div>
          </div>
          <button
            onClick={() => setAlerts((prev) => prev.filter((_, idx) => idx !== i))}
            className="shrink-0 text-amber-500 hover:text-amber-700"
          >
            ✕
          </button>
        </div>
      ))}
    </div>
  )
}
