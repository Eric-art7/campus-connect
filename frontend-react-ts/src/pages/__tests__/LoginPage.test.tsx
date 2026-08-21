import { describe, it, expect, vi, beforeEach } from 'vitest'
import { render, screen, waitFor } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter } from 'react-router-dom'
import LoginPage from '../LoginPage'
import { api } from '../../api/client'
import { useAuthStore } from '../../store/authStore'

vi.mock('../../api/client', () => ({
  api: { post: vi.fn() },
}))

const mockedNavigate = vi.fn()
vi.mock('react-router-dom', async () => {
  const actual = await vi.importActual<typeof import('react-router-dom')>('react-router-dom')
  return { ...actual, useNavigate: () => mockedNavigate }
})

function renderLoginPage() {
  return render(
    <MemoryRouter>
      <LoginPage />
    </MemoryRouter>
  )
}

describe('LoginPage', () => {
  beforeEach(() => {
    vi.clearAllMocks()
    useAuthStore.setState({
      token: null, email: null, fullName: null, userId: null, roles: [], isAuthenticated: false,
    })
    sessionStorage.clear()
  })

  it('renders the login form', () => {
    renderLoginPage()
    expect(screen.getByText('CampusConnect')).toBeInTheDocument()
    expect(screen.getByLabelText('Email')).toBeInTheDocument()
    expect(screen.getByLabelText('Password')).toBeInTheDocument()
    expect(screen.getByRole('button', { name: /log in/i })).toBeInTheDocument()
  })

  it('submits credentials, stores the returned auth, and navigates to /feed', async () => {
    const user = userEvent.setup()
    vi.mocked(api.post).mockResolvedValueOnce({
      data: { token: 'jwt-token', email: 'ada@campus.edu', fullName: 'Ada Lovelace' },
    })

    renderLoginPage()

    await user.type(screen.getByLabelText('Email'), 'ada@campus.edu')
    await user.type(screen.getByLabelText('Password'), 'password123')
    await user.click(screen.getByRole('button', { name: /log in/i }))

    await waitFor(() => {
      expect(api.post).toHaveBeenCalledWith('/auth/login', { email: 'ada@campus.edu', password: 'password123' })
    })

    await waitFor(() => {
      expect(useAuthStore.getState().token).toBe('jwt-token')
      expect(useAuthStore.getState().isAuthenticated).toBe(true)
    })

    expect(mockedNavigate).toHaveBeenCalledWith('/feed')
  })

  it('shows the server error message and does not navigate on failed login', async () => {
    const user = userEvent.setup()
    vi.mocked(api.post).mockRejectedValueOnce({
      response: { data: { error: 'Invalid email or password' } },
    })

    renderLoginPage()

    await user.type(screen.getByLabelText('Email'), 'ada@campus.edu')
    await user.type(screen.getByLabelText('Password'), 'wrong-password')
    await user.click(screen.getByRole('button', { name: /log in/i }))

    expect(await screen.findByText('Invalid email or password')).toBeInTheDocument()
    expect(mockedNavigate).not.toHaveBeenCalled()
    expect(useAuthStore.getState().isAuthenticated).toBe(false)
  })
})
