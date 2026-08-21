import { describe, it, expect, vi, beforeEach } from 'vitest'
import { render, screen, waitFor } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import FeedPage from '../FeedPage'
import { api } from '../../api/client'
import type { PostResponse } from '../../types/social'

vi.mock('../../api/client', () => ({
  api: { get: vi.fn() },
}))

// Isolate FeedPage's own logic (mode switching, which endpoint it calls, empty states)
// from CreatePost/PostCard internals, which have their own dedicated tests.
vi.mock('../../components/CreatePost', () => ({
  default: ({ onCreated }: { onCreated: () => void }) => (
    <button onClick={onCreated}>mock-create-post</button>
  ),
}))
vi.mock('../../components/PostCard', () => ({
  default: ({ post }: { post: PostResponse }) => <div>{post.content}</div>,
}))

function makePost(content: string): PostResponse {
  return {
    id: content,
    authorId: 'author-1',
    authorName: 'Ada',
    content,
    mediaUrls: [],
    likeCount: 0,
    commentCount: 0,
    likedByMe: false,
    savedByMe: false,
    followingAuthor: false,
    createdAt: new Date().toISOString(),
  }
}

describe('FeedPage', () => {
  beforeEach(() => {
    vi.clearAllMocks()
  })

  it('loads the Latest feed from /posts by default', async () => {
    vi.mocked(api.get).mockResolvedValueOnce({ data: { content: [makePost('Hello campus')] } })

    render(<FeedPage />)

    expect(await screen.findByText('Hello campus')).toBeInTheDocument()
    expect(api.get).toHaveBeenCalledWith('/posts', { params: { page: 0, size: 20 } })
  })

  it('switches to /posts/for-you when the For You tab is clicked', async () => {
    const user = userEvent.setup()
    vi.mocked(api.get)
      .mockResolvedValueOnce({ data: { content: [] } }) // initial Latest load
      .mockResolvedValueOnce({ data: { content: [makePost('Followed post')] } }) // For You load

    render(<FeedPage />)
    await waitFor(() => expect(api.get).toHaveBeenCalledTimes(1))

    await user.click(screen.getByRole('button', { name: 'For You' }))

    await waitFor(() => {
      expect(api.get).toHaveBeenLastCalledWith('/posts/for-you', { params: { page: 0, size: 20 } })
    })
    expect(await screen.findByText('Followed post')).toBeInTheDocument()
  })

  it('shows a For-You-specific empty state when following nobody', async () => {
    const user = userEvent.setup()
    vi.mocked(api.get)
      .mockResolvedValueOnce({ data: { content: [] } })
      .mockResolvedValueOnce({ data: { content: [] } })

    render(<FeedPage />)
    await user.click(screen.getByRole('button', { name: 'For You' }))

    expect(await screen.findByText(/Follow some people/i)).toBeInTheDocument()
  })

  it('refetches the current feed when CreatePost reports a new post', async () => {
    const user = userEvent.setup()
    vi.mocked(api.get).mockResolvedValue({ data: { content: [] } })

    render(<FeedPage />)
    await waitFor(() => expect(api.get).toHaveBeenCalledTimes(1))

    await user.click(screen.getByText('mock-create-post'))

    await waitFor(() => expect(api.get).toHaveBeenCalledTimes(2))
  })
})
