import { useEffect, useState } from 'react'
import { api } from '../api/client'
import CreatePost from '../components/CreatePost'
import PostCard from '../components/PostCard'
import type { PageResponse, PostResponse } from '../types/social'

type FeedMode = 'latest' | 'for-you'

export default function FeedPage() {
  const [mode, setMode] = useState<FeedMode>('latest')
  const [posts, setPosts] = useState<PostResponse[]>([])
  const [loading, setLoading] = useState(true)

  async function loadFeed(activeMode: FeedMode = mode) {
    setLoading(true)
    try {
      const endpoint = activeMode === 'for-you' ? '/posts/for-you' : '/posts'
      const { data } = await api.get<PageResponse<PostResponse>>(endpoint, { params: { page: 0, size: 20 } })
      setPosts(data.content)
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    loadFeed(mode)
  }, [mode])

  return (
    <div className="mx-auto max-w-xl">
      <div className="mb-4 flex items-center justify-between">
        <h1 className="text-2xl font-bold text-gray-800">Feed</h1>
        <div className="flex rounded-lg border border-gray-200 bg-white p-0.5 text-sm">
          <button
            onClick={() => setMode('latest')}
            className={`rounded-md px-3 py-1 font-medium ${mode === 'latest' ? 'bg-indigo-600 text-white' : 'text-gray-500'}`}
          >
            Latest
          </button>
          <button
            onClick={() => setMode('for-you')}
            className={`rounded-md px-3 py-1 font-medium ${mode === 'for-you' ? 'bg-indigo-600 text-white' : 'text-gray-500'}`}
          >
            For You
          </button>
        </div>
      </div>

      <CreatePost onCreated={() => loadFeed()} />
      {loading && <p className="text-sm text-gray-400">Loading…</p>}
      {!loading && posts.length === 0 && mode === 'for-you' && (
        <p className="text-sm text-gray-400">Follow some people to see their posts ranked here first.</p>
      )}
      {!loading && posts.length === 0 && mode === 'latest' && (
        <p className="text-sm text-gray-400">No posts yet — be the first to share something.</p>
      )}
      {posts.map((post) => (
        <PostCard key={post.id} post={post} onChanged={() => loadFeed()} />
      ))}
    </div>
  )
}
