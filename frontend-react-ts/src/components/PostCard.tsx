import { useState } from 'react'
import { api } from '../api/client'
import { useAuthStore } from '../store/authStore'
import type { CommentResponse, FollowStatusResponse, PostResponse } from '../types/social'

export default function PostCard({ post, onChanged }: { post: PostResponse; onChanged: () => void }) {
  const myUserId = useAuthStore((s) => s.userId)
  const [showComments, setShowComments] = useState(false)
  const [comments, setComments] = useState<CommentResponse[]>([])
  const [newComment, setNewComment] = useState('')
  const [loadingComments, setLoadingComments] = useState(false)
  const [followBusy, setFollowBusy] = useState(false)

  async function toggleLike() {
    await api.post(`/posts/${post.id}/like`)
    onChanged()
  }

  async function toggleSave() {
    await api.post(`/posts/${post.id}/save`)
    onChanged()
  }

  async function toggleFollow() {
    setFollowBusy(true)
    try {
      if (post.followingAuthor) {
        await api.delete<FollowStatusResponse>(`/users/${post.authorId}/follow`)
      } else {
        await api.post<FollowStatusResponse>(`/users/${post.authorId}/follow`)
      }
      onChanged()
    } finally {
      setFollowBusy(false)
    }
  }

  async function loadComments() {
    setLoadingComments(true)
    try {
      const { data } = await api.get<CommentResponse[]>(`/posts/${post.id}/comments`)
      setComments(data)
      setShowComments(true)
    } finally {
      setLoadingComments(false)
    }
  }

  async function submitComment() {
    if (!newComment.trim()) return
    const { data } = await api.post<CommentResponse>(`/posts/${post.id}/comments`, { content: newComment })
    setComments((prev) => [...prev, data])
    setNewComment('')
    onChanged()
  }

  return (
    <div className="mb-4 rounded-xl border border-gray-200 bg-white p-4">
      <div className="mb-2 flex items-center gap-2">
        <div className="flex h-9 w-9 items-center justify-center rounded-full bg-indigo-100 text-sm font-semibold text-indigo-600">
          {post.authorName.charAt(0).toUpperCase()}
        </div>
        <div className="flex-1">
          <div className="text-sm font-semibold text-gray-800">{post.authorName}</div>
          <div className="text-xs text-gray-400">{new Date(post.createdAt).toLocaleString()}</div>
        </div>
        {myUserId && myUserId !== post.authorId && (
          <button
            onClick={toggleFollow}
            disabled={followBusy}
            className={`shrink-0 rounded-full px-2.5 py-1 text-xs font-medium disabled:opacity-50 ${
              post.followingAuthor ? 'bg-gray-100 text-gray-600' : 'bg-indigo-600 text-white'
            }`}
          >
            {post.followingAuthor ? 'Following' : 'Follow'}
          </button>
        )}
      </div>

      <p className="mb-3 whitespace-pre-wrap text-sm text-gray-800">{post.content}</p>

      {post.mediaUrls?.length > 0 && (
        <div className="mb-3 grid grid-cols-2 gap-2">
          {post.mediaUrls.map((url) => (
            <img key={url} src={url} className="rounded-lg object-cover" />
          ))}
        </div>
      )}

      <div className="flex gap-4 border-t border-gray-100 pt-2 text-sm text-gray-500">
        <button onClick={toggleLike} className={post.likedByMe ? 'font-semibold text-pink-600' : ''}>
          {post.likedByMe ? '♥' : '♡'} {post.likeCount}
        </button>
        <button onClick={showComments ? () => setShowComments(false) : loadComments}>
          💬 {post.commentCount} {loadingComments ? '…' : ''}
        </button>
        <button
          onClick={toggleSave}
          className={`ml-auto ${post.savedByMe ? 'font-semibold text-indigo-600' : ''}`}
          aria-label={post.savedByMe ? 'Unsave post' : 'Save post'}
        >
          {post.savedByMe ? '🔖' : '📑'}
        </button>
      </div>

      {showComments && (
        <div className="mt-3 border-t border-gray-100 pt-3">
          {comments.map((c) => (
            <div key={c.id} className="mb-2 text-sm">
              <span className="font-semibold text-gray-700">{c.authorName}: </span>
              <span className="text-gray-600">{c.content}</span>
            </div>
          ))}
          <div className="mt-2 flex gap-2">
            <input
              value={newComment}
              onChange={(e) => setNewComment(e.target.value)}
              onKeyDown={(e) => e.key === 'Enter' && submitComment()}
              placeholder="Write a comment…"
              className="flex-1 rounded-lg border border-gray-300 px-3 py-1.5 text-sm"
            />
            <button onClick={submitComment} className="rounded-lg bg-indigo-600 px-3 py-1.5 text-sm text-white">
              Post
            </button>
          </div>
        </div>
      )}
    </div>
  )
}
