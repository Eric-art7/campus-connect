import { useEffect, useRef, useState } from 'react'
import { api } from '../api/client'
import type { StudyRoomResponse } from '../types/social'

declare global {
  interface Window {
    JitsiMeetExternalAPI: any
  }
}

function loadJitsiScript(): Promise<void> {
  return new Promise((resolve, reject) => {
    if (window.JitsiMeetExternalAPI) return resolve()
    const script = document.createElement('script')
    script.src = 'https://meet.jit.si/external_api.js'
    script.onload = () => resolve()
    script.onerror = reject
    document.body.appendChild(script)
  })
}

export default function StudyPage() {
  const [rooms, setRooms] = useState<StudyRoomResponse[]>([])
  const [title, setTitle] = useState('')
  const [activeRoom, setActiveRoom] = useState<StudyRoomResponse | null>(null)
  const [notes, setNotes] = useState('')
  const jitsiContainerRef = useRef<HTMLDivElement>(null)
  const jitsiApiRef = useRef<any>(null)

  async function load() {
    const { data } = await api.get<StudyRoomResponse[]>('/study-rooms')
    setRooms(data)
  }

  useEffect(() => {
    load()
  }, [])

  async function createRoom() {
    if (!title.trim()) return
    await api.post('/study-rooms', { title })
    setTitle('')
    load()
  }

  async function openRoom(room: StudyRoomResponse) {
    setActiveRoom(room)
    const { data } = await api.get<{ content: string }>(`/study-rooms/${room.id}/notes`)
    setNotes(data.content)

    await loadJitsiScript()
    jitsiApiRef.current?.dispose()
    if (jitsiContainerRef.current) {
      jitsiApiRef.current = new window.JitsiMeetExternalAPI('meet.jit.si', {
        roomName: room.jitsiRoomName,
        parentNode: jitsiContainerRef.current,
        width: '100%',
        height: 360,
      })
    }
  }

  async function saveNotes() {
    if (!activeRoom) return
    await api.put(`/study-rooms/${activeRoom.id}/notes`, { content: notes })
  }

  useEffect(() => {
    return () => jitsiApiRef.current?.dispose()
  }, [])

  return (
    <div className="mx-auto max-w-4xl">
      <h1 className="mb-4 text-2xl font-bold text-gray-800">Study Rooms</h1>

      <div className="mb-6 flex gap-2">
        <input
          value={title}
          onChange={(e) => setTitle(e.target.value)}
          placeholder="New study room title"
          className="flex-1 rounded-lg border border-gray-300 px-3 py-2 text-sm"
        />
        <button onClick={createRoom} className="rounded-lg bg-indigo-600 px-4 py-2 text-sm font-semibold text-white">
          Create room
        </button>
      </div>

      <div className="grid grid-cols-3 gap-4">
        <div className="col-span-1">
          {rooms.map((r) => (
            <button
              key={r.id}
              onClick={() => openRoom(r)}
              className={`mb-2 block w-full rounded-lg border px-3 py-2 text-left text-sm ${
                activeRoom?.id === r.id ? 'border-indigo-400 bg-indigo-50' : 'border-gray-200 bg-white'
              }`}
            >
              {r.title}
            </button>
          ))}
          {rooms.length === 0 && <p className="text-sm text-gray-400">No study rooms yet.</p>}
        </div>

        <div className="col-span-2">
          {activeRoom ? (
            <>
              <div ref={jitsiContainerRef} className="mb-4 overflow-hidden rounded-xl border border-gray-200" />
              <div className="rounded-xl border border-gray-200 bg-white p-3">
                <h3 className="mb-2 text-sm font-semibold text-gray-600">Shared notes</h3>
                <textarea
                  value={notes}
                  onChange={(e) => setNotes(e.target.value)}
                  onBlur={saveNotes}
                  rows={8}
                  className="w-full resize-none rounded-lg border border-gray-300 p-2 text-sm"
                  placeholder="Notes shared by everyone in this room…"
                />
              </div>
            </>
          ) : (
            <div className="rounded-xl border border-dashed border-gray-300 p-10 text-center text-gray-400">
              Select or create a room to join the meeting.
            </div>
          )}
        </div>
      </div>
    </div>
  )
}
