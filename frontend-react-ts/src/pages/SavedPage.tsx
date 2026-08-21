import { useEffect, useState } from 'react'
import { api } from '../api/client'
import PostCard from '../components/PostCard'
import type { PageResponse, PostResponse } from '../types/social'

export default function SavedPage() {
  const [posts, setPosts] = useState<PostResponse[]>([])
  const [loading, setLoading] = useState(true)

  async function load() {
    setLoading(true)
    try {
      const { data } = await api.get<PageResponse<PostResponse>>('/posts/saved', { params: { page: 0, size: 20 } })
      setPosts(data.content)
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    load()
  }, [])

  return (
    <div className="mx-auto max-w-xl">
      <h1 className="mb-4 text-2xl font-bold text-gray-800">Saved</h1>
      {loading && <p className="text-sm text-gray-400">Loading…</p>}
      {!loading && posts.length === 0 && (
        <p className="text-sm text-gray-400">Nothing saved yet — tap 📑 on a post to save it for later.</p>
      )}
      {posts.map((post) => (
        <PostCard key={post.id} post={post} onChanged={load} />
      ))}
    </div>
  )
}
