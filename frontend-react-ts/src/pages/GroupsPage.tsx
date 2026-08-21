import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { api } from '../api/client'
import type { GroupResponse } from '../types/social'

export default function GroupsPage() {
  const [groups, setGroups] = useState<GroupResponse[]>([])
  const [myGroupIds, setMyGroupIds] = useState<Set<string>>(new Set())
  const [name, setName] = useState('')
  const [description, setDescription] = useState('')
  const [loading, setLoading] = useState(true)
  const navigate = useNavigate()

  async function load() {
    setLoading(true)
    try {
      const [all, mine] = await Promise.all([
        api.get<GroupResponse[]>('/groups'),
        api.get<GroupResponse[]>('/groups/mine'),
      ])
      setGroups(all.data)
      setMyGroupIds(new Set(mine.data.map((g) => g.id)))
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    load()
  }, [])

  async function createGroup() {
    if (!name.trim()) return
    await api.post('/groups', { name, description })
    setName('')
    setDescription('')
    load()
  }

  async function joinGroup(id: string) {
    await api.post(`/groups/${id}/join`)
    load()
  }

  return (
    <div className="mx-auto max-w-2xl">
      <h1 className="mb-4 text-2xl font-bold text-gray-800">Groups</h1>

      <div className="mb-6 rounded-xl border border-gray-200 bg-white p-4">
        <h2 className="mb-2 text-sm font-semibold text-gray-700">Create a group</h2>
        <input
          value={name}
          onChange={(e) => setName(e.target.value)}
          placeholder="Group name"
          className="mb-2 w-full rounded-lg border border-gray-300 px-3 py-1.5 text-sm"
        />
        <input
          value={description}
          onChange={(e) => setDescription(e.target.value)}
          placeholder="Description (optional)"
          className="mb-2 w-full rounded-lg border border-gray-300 px-3 py-1.5 text-sm"
        />
        <button onClick={createGroup} className="rounded-lg bg-indigo-600 px-4 py-1.5 text-sm font-semibold text-white">
          Create
        </button>
      </div>

      {loading && <p className="text-sm text-gray-400">Loading…</p>}

      <div className="grid gap-3">
        {groups.map((g) => (
          <div key={g.id} className="flex items-center justify-between rounded-xl border border-gray-200 bg-white p-4">
            <div>
              <div className="font-semibold text-gray-800">{g.name}</div>
              <div className="text-sm text-gray-500">{g.description}</div>
              <div className="text-xs text-gray-400">{g.memberCount} members</div>
            </div>
            {myGroupIds.has(g.id) ? (
              <button
                onClick={() => navigate('/chat', { state: { groupId: g.id } })}
                className="rounded-lg bg-gray-100 px-3 py-1.5 text-sm font-medium text-gray-700"
              >
                Open chat
              </button>
            ) : (
              <button
                onClick={() => joinGroup(g.id)}
                className="rounded-lg bg-indigo-600 px-3 py-1.5 text-sm font-medium text-white"
              >
                Join
              </button>
            )}
          </div>
        ))}
      </div>
    </div>
  )
}
