import { describe, it, expect, vi, beforeEach } from 'vitest'
import { render, screen, waitFor } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import CreatePost from '../CreatePost'
import { api } from '../../api/client'

vi.mock('../../api/client', () => ({
  api: { post: vi.fn() },
}))

describe('CreatePost', () => {
  beforeEach(() => {
    vi.clearAllMocks()
  })

  it('disables the Post button until there is content', async () => {
    const user = userEvent.setup()
    render(<CreatePost onCreated={vi.fn()} />)

    expect(screen.getByRole('button', { name: 'Post' })).toBeDisabled()

    await user.type(screen.getByPlaceholderText(/share something/i), 'Hello campus')
    expect(screen.getByRole('button', { name: 'Post' })).toBeEnabled()
  })

  it('submits text-only content, clears the form, and notifies the parent', async () => {
    const user = userEvent.setup()
    const onCreated = vi.fn()
    vi.mocked(api.post).mockResolvedValueOnce({})

    render(<CreatePost onCreated={onCreated} />)

    const textarea = screen.getByPlaceholderText(/share something/i)
    await user.type(textarea, 'Hello campus')
    await user.click(screen.getByRole('button', { name: 'Post' }))

    await waitFor(() => {
      expect(api.post).toHaveBeenCalledWith('/posts', { content: 'Hello campus', mediaUrls: [] })
      expect(onCreated).toHaveBeenCalled()
    })
    expect(textarea).toHaveValue('')
  })

  it('uploads a selected image and includes its URL when posting', async () => {
    const user = userEvent.setup()
    vi.mocked(api.post)
      .mockResolvedValueOnce({ data: { url: 'https://res.cloudinary.com/demo/sample.jpg', publicId: 'sample' } }) // /uploads
      .mockResolvedValueOnce({}) // /posts

    render(<CreatePost onCreated={vi.fn()} />)

    const file = new File(['fake-bytes'], 'photo.png', { type: 'image/png' })
    const fileInput = screen.getByLabelText(/add image/i)
    await user.upload(fileInput, file)

    await waitFor(() => {
      expect(api.post).toHaveBeenCalledWith('/uploads', expect.any(FormData))
    })
    expect(await screen.findByText(/change image/i)).toBeInTheDocument()

    await user.type(screen.getByPlaceholderText(/share something/i), 'Check this out')
    await user.click(screen.getByRole('button', { name: 'Post' }))

    await waitFor(() => {
      expect(api.post).toHaveBeenCalledWith('/posts', {
        content: 'Check this out',
        mediaUrls: ['https://res.cloudinary.com/demo/sample.jpg'],
      })
    })
  })

  it('shows an error message when upload fails', async () => {
    const user = userEvent.setup()
    vi.mocked(api.post).mockRejectedValueOnce({ response: { data: { error: 'Unsupported file type: application/pdf' } } })

    render(<CreatePost onCreated={vi.fn()} />)

    const file = new File(['fake-bytes'], 'resume.pdf', { type: 'application/pdf' })
    await user.upload(screen.getByLabelText(/add image/i), file)

    expect(await screen.findByText('Unsupported file type: application/pdf')).toBeInTheDocument()
  })
})
