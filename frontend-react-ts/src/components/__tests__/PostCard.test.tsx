import { describe, it, expect, vi, beforeEach } from 'vitest'
import { render, screen, waitFor } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import PostCard from '../PostCard'
import { api } from '../../api/client'
import { useAuthStore } from '../../store/authStore'
import type { CommentResponse, PostResponse } from '../../types/social'

vi.mock('../../api/client', () => ({
  api: { post: vi.fn(), get: vi.fn(), delete: vi.fn() },
}))

function makePost(overrides: Partial<PostResponse> = {}): PostResponse {
  return {
    id: 'post-1',
    authorId: 'author-1',
    authorName: 'Ada Lovelace',
    content: 'Anyone up for CS study group tonight?',
    mediaUrls: [],
    likeCount: 2,
    commentCount: 1,
    likedByMe: false,
    savedByMe: false,
    followingAuthor: false,
    createdAt: new Date().toISOString(),
    ...overrides,
  }
}

describe('PostCard', () => {
  beforeEach(() => {
    vi.clearAllMocks()
    useAuthStore.setState({
      token: 'jwt', email: 'me@campus.edu', fullName: 'Me', userId: 'my-id', roles: [], isAuthenticated: true,
    })
  })

  it('renders post content, author, and like/comment counts', () => {
    render(<PostCard post={makePost()} onChanged={vi.fn()} />)

    expect(screen.getByText('Anyone up for CS study group tonight?')).toBeInTheDocument()
    expect(screen.getByText('Ada Lovelace')).toBeInTheDocument()
    expect(screen.getByText(/♡ 2/)).toBeInTheDocument()
    expect(screen.getByText(/💬 1/)).toBeInTheDocument()
  })

  it('toggles like and calls onChanged to refresh the feed', async () => {
    const user = userEvent.setup()
    const onChanged = vi.fn()
    vi.mocked(api.post).mockResolvedValueOnce({})

    render(<PostCard post={makePost()} onChanged={onChanged} />)

    await user.click(screen.getByText(/♡ 2/))

    await waitFor(() => {
      expect(api.post).toHaveBeenCalledWith('/posts/post-1/like')
      expect(onChanged).toHaveBeenCalled()
    })
  })

  it('loads and displays comments when the comment count is clicked', async () => {
    const user = userEvent.setup()
    const comments: CommentResponse[] = [
      { id: 'c1', authorId: 'author-2', authorName: 'Bob', content: 'Count me in!', createdAt: new Date().toISOString() },
    ]
    vi.mocked(api.get).mockResolvedValueOnce({ data: comments })

    render(<PostCard post={makePost()} onChanged={vi.fn()} />)

    await user.click(screen.getByText(/💬 1/))

    expect(await screen.findByText('Count me in!')).toBeInTheDocument()
    expect(screen.getByText(/Bob:/)).toBeInTheDocument()
    expect(api.get).toHaveBeenCalledWith('/posts/post-1/comments')
  })

  it('shows a Follow button for other users but not for your own post', () => {
    const { rerender } = render(<PostCard post={makePost({ authorId: 'someone-else' })} onChanged={vi.fn()} />)
    expect(screen.getByRole('button', { name: 'Follow' })).toBeInTheDocument()

    rerender(<PostCard post={makePost({ authorId: 'my-id' })} onChanged={vi.fn()} />)
    expect(screen.queryByRole('button', { name: /follow/i })).not.toBeInTheDocument()
  })

  it('clicking Follow calls the follow endpoint and shows Following after refresh', async () => {
    const user = userEvent.setup()
    const onChanged = vi.fn()
    vi.mocked(api.post).mockResolvedValueOnce({ data: { following: true, followerCount: 1, followingCount: 0 } })

    render(<PostCard post={makePost({ authorId: 'someone-else', followingAuthor: false })} onChanged={onChanged} />)

    await user.click(screen.getByRole('button', { name: 'Follow' }))

    await waitFor(() => {
      expect(api.post).toHaveBeenCalledWith('/users/someone-else/follow')
      expect(onChanged).toHaveBeenCalled()
    })
  })

  it('clicking the save button toggles save state and refreshes', async () => {
    const user = userEvent.setup()
    const onChanged = vi.fn()
    vi.mocked(api.post).mockResolvedValueOnce({})

    render(<PostCard post={makePost({ savedByMe: false })} onChanged={onChanged} />)

    await user.click(screen.getByRole('button', { name: 'Save post' }))

    await waitFor(() => {
      expect(api.post).toHaveBeenCalledWith('/posts/post-1/save')
      expect(onChanged).toHaveBeenCalled()
    })
  })
})
