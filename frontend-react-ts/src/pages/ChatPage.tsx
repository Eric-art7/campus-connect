import { useEffect, useRef, useState } from 'react'
import { Client } from '@stomp/stompjs'
import SockJS from 'sockjs-client'
import { useLocation } from 'react-router-dom'
import { api } from '../api/client'
import { useAuthStore } from '../store/authStore'
import type { ChatMessageResponse, GroupResponse } from '../types/social'

export default function ChatPage() {
  const location = useLocation()
  const token = useAuthStore((s) => s.token)
  const myEmail = useAuthStore((s) => s.email)

  const [myGroups, setMyGroups] = useState<GroupResponse[]>([])
  const [selectedGroupId, setSelectedGroupId] = useState<string | null>(
    (location.state as any)?.groupId ?? null
  )
  const [chatRoomId, setChatRoomId] = useState<string | null>(null)
  const [messages, setMessages] = useState<ChatMessageResponse[]>([])
  const [draft, setDraft] = useState('')
  const clientRef = useRef<Client | null>(null)
  const bottomRef = useRef<HTMLDivElement>(null)

  useEffect(() => {
    api.get<GroupResponse[]>('/groups/mine').then(({ data }) => {
      setMyGroups(data)
      if (!selectedGroupId && data.length > 0) setSelectedGroupId(data[0].id)
    })
  }, [])

  useEffect(() => {
    if (!selectedGroupId) return
    let active = true

    async function connect() {
      const { data } = await api.get<{ chatRoomId: string }>(`/groups/${selectedGroupId}/chat-room`)
      if (!active) return
      setChatRoomId(data.chatRoomId)

      const history = await api.get<ChatMessageResponse[]>(`/chat/rooms/${data.chatRoomId}/messages`)
      if (!active) return
      setMessages(history.data)

      clientRef.current?.deactivate()

      const client = new Client({
        webSocketFactory: () => new SockJS('/ws') as any,
        connectHeaders: { Authorization: `Bearer ${token}` },
        reconnectDelay: 3000,
        onConnect: () => {
          client.subscribe(`/topic/room.${data.chatRoomId}`, (msg) => {
            const body: ChatMessageResponse = JSON.parse(msg.body)
            setMessages((prev) => [...prev, body])
          })
        },
      })
      client.activate()
      clientRef.current = client
    }

    connect()
    return () => {
      active = false
      clientRef.current?.deactivate()
    }
  }, [selectedGroupId])

  useEffect(() => {
    bottomRef.current?.scrollIntoView({ behavior: 'smooth' })
  }, [messages])

  function send() {
    if (!draft.trim() || !chatRoomId || !clientRef.current?.connected) return
    clientRef.current.publish({
      destination: '/app/chat.send',
      body: JSON.stringify({ chatRoomId, content: draft }),
    })
    setDraft('')
  }

  return (
    <div className="mx-auto flex h-[calc(100vh-3rem)] max-w-3xl gap-4">
      <div className="w-48 shrink-0 border-r border-gray-200 pr-3">
        <h2 className="mb-2 text-sm font-semibold text-gray-500">Your groups</h2>
        {myGroups.map((g) => (
          <button
            key={g.id}
            onClick={() => setSelectedGroupId(g.id)}
            className={`mb-1 block w-full rounded-lg px-2 py-1.5 text-left text-sm ${
              selectedGroupId === g.id ? 'bg-indigo-50 text-indigo-600 font-medium' : 'text-gray-600 hover:bg-gray-100'
            }`}
          >
            {g.name}
          </button>
        ))}
        {myGroups.length === 0 && <p className="text-xs text-gray-400">Join a group to chat.</p>}
      </div>

      <div className="flex flex-1 flex-col">
        <div className="flex-1 overflow-y-auto rounded-xl border border-gray-200 bg-white p-3">
          {messages.map((m) => (
            <div key={m.id} className="mb-2 text-sm">
              <span className={`font-semibold ${m.senderName === myEmail ? 'text-indigo-600' : 'text-gray-700'}`}>
                {m.senderName}:{' '}
              </span>
              <span className="text-gray-600">{m.content}</span>
            </div>
          ))}
          <div ref={bottomRef} />
        </div>
        <div className="mt-2 flex gap-2">
          <input
            value={draft}
            onChange={(e) => setDraft(e.target.value)}
            onKeyDown={(e) => e.key === 'Enter' && send()}
            placeholder="Type a message…"
            className="flex-1 rounded-lg border border-gray-300 px-3 py-2 text-sm"
          />
          <button onClick={send} className="rounded-lg bg-indigo-600 px-4 py-2 text-sm font-semibold text-white">
            Send
          </button>
        </div>
      </div>
    </div>
  )
}
