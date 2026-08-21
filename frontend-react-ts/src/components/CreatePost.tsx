import { useRef, useState } from 'react'
import { api } from '../api/client'

interface UploadResponse {
  url: string
  publicId: string
}

export default function CreatePost({ onCreated }: { onCreated: () => void }) {
  const [content, setContent] = useState('')
  const [imageUrl, setImageUrl] = useState<string | null>(null)
  const [uploading, setUploading] = useState(false)
  const [uploadError, setUploadError] = useState<string | null>(null)
  const [posting, setPosting] = useState(false)
  const fileInputRef = useRef<HTMLInputElement>(null)

  async function handleFileSelect(e: React.ChangeEvent<HTMLInputElement>) {
    const file = e.target.files?.[0]
    if (!file) return

    setUploadError(null)
    setUploading(true)
    try {
      const formData = new FormData()
      formData.append('file', file)
      const { data } = await api.post<UploadResponse>('/uploads', formData)
      setImageUrl(data.url)
    } catch (err: any) {
      setUploadError(err.response?.data?.error ?? 'Upload failed')
    } finally {
      setUploading(false)
      if (fileInputRef.current) fileInputRef.current.value = ''
    }
  }

  async function submit() {
    if (!content.trim()) return
    setPosting(true)
    try {
      await api.post('/posts', {
        content,
        mediaUrls: imageUrl ? [imageUrl] : [],
      })
      setContent('')
      setImageUrl(null)
      onCreated()
    } finally {
      setPosting(false)
    }
  }

  return (
    <div className="mb-4 rounded-xl border border-gray-200 bg-white p-4">
      <textarea
        value={content}
        onChange={(e) => setContent(e.target.value)}
        placeholder="Share something with campus…"
        rows={3}
        className="w-full resize-none rounded-lg border border-gray-300 p-2 text-sm"
      />

      {imageUrl && (
        <div className="relative mt-2 inline-block">
          <img src={imageUrl} className="max-h-40 rounded-lg object-cover" />
          <button
            onClick={() => setImageUrl(null)}
            className="absolute -right-2 -top-2 flex h-6 w-6 items-center justify-center rounded-full bg-gray-800 text-xs text-white"
          >
            ✕
          </button>
        </div>
      )}

      {uploadError && <p className="mt-2 text-xs text-red-600">{uploadError}</p>}

      <div className="mt-3 flex items-center justify-between">
        <label className="cursor-pointer text-sm text-indigo-600 hover:underline">
          {uploading ? 'Uploading…' : imageUrl ? 'Change image' : '📷 Add image'}
          <input
            ref={fileInputRef}
            type="file"
            accept="image/jpeg,image/png,image/webp,image/gif"
            onChange={handleFileSelect}
            disabled={uploading}
            className="hidden"
          />
        </label>

        <button
          onClick={submit}
          disabled={posting || uploading || !content.trim()}
          className="rounded-lg bg-indigo-600 px-4 py-1.5 text-sm font-semibold text-white disabled:opacity-50"
        >
          {posting ? 'Posting…' : 'Post'}
        </button>
      </div>
    </div>
  )
}
