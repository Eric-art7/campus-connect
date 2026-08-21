import { useEffect, useState } from 'react'
import { api } from '../api/client'

interface ReportResponse {
  id: string
  reporterId: string
  targetPostId: string | null
  targetUserId: string | null
  reason: string
  status: string
  createdAt: string
}

export default function AdminPage() {
  const [reports, setReports] = useState<ReportResponse[]>([])
  const [banUserId, setBanUserId] = useState('')
  const [deletePostId, setDeletePostId] = useState('')
  const [alertTitle, setAlertTitle] = useState('')
  const [alertMessage, setAlertMessage] = useState('')
  const [sendingAlert, setSendingAlert] = useState(false)
  const [alertSent, setAlertSent] = useState(false)

  async function load() {
    const { data } = await api.get<ReportResponse[]>('/admin/reports')
    setReports(data)
  }

  useEffect(() => {
    load()
  }, [])

  async function sendAlert() {
    if (!alertMessage.trim()) return
    setSendingAlert(true)
    setAlertSent(false)
    try {
      await api.post('/admin/broadcast', { title: alertTitle, message: alertMessage })
      setAlertTitle('')
      setAlertMessage('')
      setAlertSent(true)
    } finally {
      setSendingAlert(false)
    }
  }

  async function resolve(id: string, status: string) {
    await api.post(`/admin/reports/${id}/resolve`, { status })
    load()
  }

  async function banUser() {
    if (!banUserId.trim()) return
    await api.post(`/admin/users/${banUserId}/ban`)
    setBanUserId('')
  }

  async function deletePost() {
    if (!deletePostId.trim()) return
    await api.delete(`/admin/posts/${deletePostId}`)
    setDeletePostId('')
  }

  return (
    <div className="mx-auto max-w-2xl">
      <h1 className="mb-4 text-2xl font-bold text-gray-800">Admin</h1>

      <div className="mb-6 rounded-xl border border-amber-200 bg-amber-50 p-4">
        <h2 className="mb-2 text-sm font-semibold text-amber-800">📢 Send alert to all users</h2>
        <input
          value={alertTitle}
          onChange={(e) => setAlertTitle(e.target.value)}
          placeholder="Title (optional) — e.g. Campus closure"
          className="mb-2 w-full rounded-lg border border-amber-300 bg-white px-3 py-1.5 text-sm"
        />
        <textarea
          value={alertMessage}
          onChange={(e) => setAlertMessage(e.target.value)}
          placeholder="Message shown to every user, delivered instantly to anyone online and saved to everyone's Notifications tab."
          rows={2}
          className="mb-2 w-full resize-none rounded-lg border border-amber-300 bg-white p-2 text-sm"
        />
        <div className="flex items-center gap-3">
          <button
            onClick={sendAlert}
            disabled={sendingAlert || !alertMessage.trim()}
            className="rounded-lg bg-amber-600 px-4 py-1.5 text-sm font-semibold text-white disabled:opacity-50"
          >
            {sendingAlert ? 'Sending…' : 'Send to all users'}
          </button>
          {alertSent && <span className="text-xs text-amber-700">Sent ✓</span>}
        </div>
      </div>

      <div className="mb-6 grid grid-cols-2 gap-4">
        <div className="rounded-xl border border-gray-200 bg-white p-4">
          <h2 className="mb-2 text-sm font-semibold text-gray-700">Ban a user</h2>
          <input
            value={banUserId}
            onChange={(e) => setBanUserId(e.target.value)}
            placeholder="User ID"
            className="mb-2 w-full rounded-lg border border-gray-300 px-3 py-1.5 text-sm"
          />
          <button onClick={banUser} className="rounded-lg bg-red-600 px-3 py-1.5 text-sm font-medium text-white">
            Ban
          </button>
        </div>
        <div className="rounded-xl border border-gray-200 bg-white p-4">
          <h2 className="mb-2 text-sm font-semibold text-gray-700">Delete a post</h2>
          <input
            value={deletePostId}
            onChange={(e) => setDeletePostId(e.target.value)}
            placeholder="Post ID"
            className="mb-2 w-full rounded-lg border border-gray-300 px-3 py-1.5 text-sm"
          />
          <button onClick={deletePost} className="rounded-lg bg-red-600 px-3 py-1.5 text-sm font-medium text-white">
            Delete
          </button>
        </div>
      </div>

      <h2 className="mb-2 text-lg font-semibold text-gray-800">Open reports</h2>
      {reports.length === 0 && <p className="text-sm text-gray-400">No open reports.</p>}
      {reports.map((r) => (
        <div key={r.id} className="mb-2 rounded-xl border border-gray-200 bg-white p-3 text-sm">
          <div className="text-gray-800">{r.reason}</div>
          <div className="text-xs text-gray-400">
            {r.targetPostId ? `Post ${r.targetPostId}` : r.targetUserId ? `User ${r.targetUserId}` : ''}
          </div>
          <div className="mt-2 flex gap-2">
            <button onClick={() => resolve(r.id, 'RESOLVED')} className="rounded bg-green-600 px-2 py-1 text-xs text-white">
              Resolve
            </button>
            <button onClick={() => resolve(r.id, 'DISMISSED')} className="rounded bg-gray-400 px-2 py-1 text-xs text-white">
              Dismiss
            </button>
          </div>
        </div>
      ))}
    </div>
  )
}
