import { describe, it, expect, vi, beforeEach } from 'vitest'
import { render, screen, waitFor } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import AdminPage from '../AdminPage'
import { api } from '../../api/client'

vi.mock('../../api/client', () => ({
  api: { get: vi.fn(), post: vi.fn(), delete: vi.fn() },
}))

describe('AdminPage — broadcast alert form', () => {
  beforeEach(() => {
    vi.clearAllMocks()
    vi.mocked(api.get).mockResolvedValue({ data: [] }) // open reports, loaded on mount
  })

  it('disables Send until a message is entered', async () => {
    render(<AdminPage />)
    await waitFor(() => expect(api.get).toHaveBeenCalledWith('/admin/reports'))

    expect(screen.getByRole('button', { name: /send to all users/i })).toBeDisabled()
  })

  it('sends the broadcast with title + message, then clears the form and shows confirmation', async () => {
    const user = userEvent.setup()
    vi.mocked(api.post).mockResolvedValueOnce({})

    render(<AdminPage />)
    await waitFor(() => expect(api.get).toHaveBeenCalledWith('/admin/reports'))

    await user.type(screen.getByPlaceholderText(/campus closure/i), 'Campus closure')
    await user.type(screen.getByPlaceholderText(/message shown to every user/i), 'Classes cancelled tomorrow.')
    await user.click(screen.getByRole('button', { name: /send to all users/i }))

    await waitFor(() => {
      expect(api.post).toHaveBeenCalledWith('/admin/broadcast', {
        title: 'Campus closure',
        message: 'Classes cancelled tomorrow.',
      })
    })
    expect(await screen.findByText('Sent ✓')).toBeInTheDocument()
    expect(screen.getByPlaceholderText(/campus closure/i)).toHaveValue('')
  })

  it('sends with an empty title when only a message is provided', async () => {
    const user = userEvent.setup()
    vi.mocked(api.post).mockResolvedValueOnce({})

    render(<AdminPage />)
    await waitFor(() => expect(api.get).toHaveBeenCalledWith('/admin/reports'))

    await user.type(screen.getByPlaceholderText(/message shown to every user/i), 'Server maintenance at midnight.')
    await user.click(screen.getByRole('button', { name: /send to all users/i }))

    await waitFor(() => {
      expect(api.post).toHaveBeenCalledWith('/admin/broadcast', {
        title: '',
        message: 'Server maintenance at midnight.',
      })
    })
  })
})
