import { useState } from 'react'
import { api } from '../api/client'
import type { AiChatResponse } from '../types/social'

interface ChatTurn {
  role: 'user' | 'assistant'
  content: string
}

export default function AIPage() {
  const [messages, setMessages] = useState<ChatTurn[]>([])
  const [prompt, setPrompt] = useState('')
  const [loading, setLoading] = useState(false)

  async function send() {
    if (!prompt.trim()) return
    const userTurn: ChatTurn = { role: 'user', content: prompt }
    setMessages((prev) => [...prev, userTurn])
    setPrompt('')
    setLoading(true)
    try {
      const { data } = await api.post<AiChatResponse>('/ai/chat', { prompt: userTurn.content })
      setMessages((prev) => [...prev, { role: 'assistant', content: data.answer }])
    } catch {
      setMessages((prev) => [...prev, { role: 'assistant', content: 'Something went wrong — try again.' }])
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="mx-auto flex h-[calc(100vh-3rem)] max-w-2xl flex-col">
      <h1 className="mb-4 text-2xl font-bold text-gray-800">AI Assistant</h1>
      <p className="mb-4 text-sm text-gray-500">
        Ask things like "find internship posts" or "summarize what CS study groups are up to".
      </p>

      <div className="flex-1 overflow-y-auto rounded-xl border border-gray-200 bg-white p-4">
        {messages.length === 0 && <p className="text-sm text-gray-400">No messages yet — ask something!</p>}
        {messages.map((m, i) => (
          <div key={i} className={`mb-3 ${m.role === 'user' ? 'text-right' : 'text-left'}`}>
            <span
              className={`inline-block max-w-[80%] rounded-2xl px-3 py-2 text-sm ${
                m.role === 'user' ? 'bg-indigo-600 text-white' : 'bg-gray-100 text-gray-800'
              }`}
            >
              {m.content}
            </span>
          </div>
        ))}
        {loading && <p className="text-sm text-gray-400">Thinking…</p>}
      </div>

      <div className="mt-3 flex gap-2">
        <input
          value={prompt}
          onChange={(e) => setPrompt(e.target.value)}
          onKeyDown={(e) => e.key === 'Enter' && send()}
          placeholder="Ask CampusConnect AI…"
          className="flex-1 rounded-lg border border-gray-300 px-3 py-2 text-sm"
        />
        <button onClick={send} className="rounded-lg bg-indigo-600 px-4 py-2 text-sm font-semibold text-white">
          Send
        </button>
      </div>
    </div>
  )
}
