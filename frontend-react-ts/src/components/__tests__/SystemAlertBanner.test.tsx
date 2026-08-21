import { describe, it, expect, vi, beforeEach } from 'vitest'
import { render, screen, act } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import SystemAlertBanner from '../SystemAlertBanner'
import { useAuthStore } from '../../store/authStore'
import { Client } from '@stomp/stompjs'

// A minimal fake STOMP client: activate() synchronously fires onConnect (as if the
// handshake succeeded instantly), and subscribe() just remembers the callback so the
// test can simulate an incoming broadcast frame by invoking it directly.
vi.mock('@stomp/stompjs', () => {
  class MockClient {
    static instances: MockClient[] = []
    private onConnect?: () => void
    subscribeCallback?: (msg: { body: string }) => void

    constructor(config: { onConnect?: () => void }) {
      this.onConnect = config.onConnect
      MockClient.instances.push(this)
    }
    activate() {
      this.onConnect?.()
    }
    subscribe(_destination: string, callback: (msg: { body: string }) => void) {
      this.subscribeCallback = callback
      return { id: 'sub-1' }
    }
    deactivate() {}
  }
  return { Client: MockClient }
})

vi.mock('sockjs-client', () => ({ default: vi.fn() }))

const MockedClient = Client as unknown as {
  instances: { subscribeCallback?: (msg: { body: string }) => void }[]
}

function emitBroadcast(payload: { title?: string; message: string; sentAt: string }) {
  const instance = MockedClient.instances[MockedClient.instances.length - 1]
  act(() => {
    instance.subscribeCallback?.({ body: JSON.stringify(payload) })
  })
}

describe('SystemAlertBanner', () => {
  beforeEach(() => {
    MockedClient.instances.length = 0
    useAuthStore.setState({
      token: 'jwt-token', email: 'me@campus.edu', fullName: 'Me', userId: 'my-id', roles: [], isAuthenticated: true,
    })
  })

  it('renders nothing before any broadcast arrives', () => {
    render(<SystemAlertBanner />)
    expect(screen.queryByText(/📢/)).not.toBeInTheDocument()
  })

  it('does not connect at all when there is no auth token', () => {
    useAuthStore.setState({ token: null })
    render(<SystemAlertBanner />)
    expect(MockedClient.instances).toHaveLength(0)
  })

  it('shows the alert banner the instant a broadcast arrives', () => {
    render(<SystemAlertBanner />)

    emitBroadcast({ title: 'Campus closure', message: 'Classes cancelled tomorrow.', sentAt: new Date().toISOString() })

    expect(screen.getByText(/Campus closure/)).toBeInTheDocument()
    expect(screen.getByText('Classes cancelled tomorrow.')).toBeInTheDocument()
  })

  it('stacks multiple broadcasts, newest first', () => {
    render(<SystemAlertBanner />)

    emitBroadcast({ title: 'First', message: 'First message', sentAt: new Date().toISOString() })
    emitBroadcast({ title: 'Second', message: 'Second message', sentAt: new Date().toISOString() })

    const messages = screen.getAllByText(/message$/)
    expect(messages[0]).toHaveTextContent('Second message')
    expect(messages[1]).toHaveTextContent('First message')
  })

  it('dismisses a banner when its close button is clicked', async () => {
    const user = userEvent.setup()
    render(<SystemAlertBanner />)

    emitBroadcast({ title: 'Campus closure', message: 'Classes cancelled tomorrow.', sentAt: new Date().toISOString() })
    expect(screen.getByText('Classes cancelled tomorrow.')).toBeInTheDocument()

    await user.click(screen.getByText('✕'))

    expect(screen.queryByText('Classes cancelled tomorrow.')).not.toBeInTheDocument()
  })
})
