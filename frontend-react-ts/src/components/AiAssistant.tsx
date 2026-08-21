import { useState } from 'react'
import { api } from '../api/client'
import type { AiChatResponse } from '../types/social'

interface ChatTurn {
  role: 'user' | 'assistant'
  content: string
}

// Bottom-right floating AI button, available from every dashboard page.
export default function AiAssistant() {
  const [open, setOpen] = useState(false)
  const [messages, setMessages] = useState<ChatTurn[]>([])
  const [prompt, setPrompt] = useState('')
  const [loading, setLoading] = useState(false)

  async function send() {
    if (!prompt.trim()) return
    setMessages((prev) => [...prev, { role: 'user', content: prompt }])
    const currentPrompt = prompt
    setPrompt('')
    setLoading(true)
    try {
      const { data } = await api.post<AiChatResponse>('/ai/chat', { prompt: currentPrompt })
      setMessages((prev) => [...prev, { role: 'assistant', content: data.answer }])
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="fixed bottom-6 right-6 z-50">
      {open && (
        <div className="mb-3 flex h-96 w-80 flex-col rounded-xl border border-gray-200 bg-white shadow-xl">
          <div className="flex items-center justify-between border-b border-gray-100 p-3">
            <span className="text-sm font-semibold text-gray-700">AI Assistant</span>
            <button onClick={() => setOpen(false)} className="text-gray-400">✕</button>
          </div>
          <div className="flex-1 overflow-y-auto p-3">
            {messages.map((m, i) => (
              <div key={i} className={`mb-2 ${m.role === 'user' ? 'text-right' : 'text-left'}`}>
                <span
                  className={`inline-block max-w-[85%] rounded-xl px-2.5 py-1.5 text-xs ${
                    m.role === 'user' ? 'bg-indigo-600 text-white' : 'bg-gray-100 text-gray-800'
                  }`}
                >
                  {m.content}
                </span>
              </div>
            ))}
            {loading && <p className="text-xs text-gray-400">Thinking…</p>}
          </div>
          <div className="flex gap-1 border-t border-gray-100 p-2">
            <input
              value={prompt}
              onChange={(e) => setPrompt(e.target.value)}
              onKeyDown={(e) => e.key === 'Enter' && send()}
              placeholder="Ask something…"
              className="flex-1 rounded-lg border border-gray-300 px-2 py-1 text-xs"
            />
            <button onClick={send} className="rounded-lg bg-indigo-600 px-2 py-1 text-xs text-white">
              Go
            </button>
          </div>
        </div>
      )}
      <button
        onClick={() => setOpen((o) => !o)}
        className="flex h-12 w-12 items-center justify-center rounded-full bg-indigo-600 text-xl text-white shadow-lg hover:bg-indigo-700"
      >
        ✨
      </button>
    </div>
  )
}
