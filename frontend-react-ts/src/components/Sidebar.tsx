import { NavLink } from 'react-router-dom'
import { useAuthStore } from '../store/authStore'

const navItems = [
  { to: '/feed', label: 'Feed', icon: '🏠' },
  { to: '/groups', label: 'Groups', icon: '👥' },
  { to: '/chat', label: 'Chat', icon: '💬' },
  { to: '/study', label: 'Study Rooms', icon: '📚' },
  { to: '/saved', label: 'Saved', icon: '🔖' },
  { to: '/ai', label: 'AI Assistant', icon: '✨' },
  { to: '/notifications', label: 'Notifications', icon: '🔔' },
]

export default function Sidebar() {
  const { fullName, logout, roles } = useAuthStore()
  const isAdmin = roles.includes('ADMIN')

  return (
    <aside className="flex h-screen w-60 flex-col justify-between border-r border-gray-200 bg-white p-4">
      <div>
        <div className="mb-8 px-2 text-xl font-bold text-indigo-600">CampusConnect</div>
        <nav className="flex flex-col gap-1">
          {navItems.map((item) => (
            <NavLink
              key={item.to}
              to={item.to}
              className={({ isActive }) =>
                `flex items-center gap-3 rounded-lg px-3 py-2 text-sm font-medium transition-colors ${
                  isActive
                    ? 'bg-indigo-50 text-indigo-600'
                    : 'text-gray-600 hover:bg-gray-100'
                }`
              }
            >
              <span>{item.icon}</span>
              <span>{item.label}</span>
            </NavLink>
          ))}
          {isAdmin && (
            <NavLink
              to="/admin"
              className={({ isActive }) =>
                `flex items-center gap-3 rounded-lg px-3 py-2 text-sm font-medium transition-colors ${
                  isActive ? 'bg-red-50 text-red-600' : 'text-gray-600 hover:bg-gray-100'
                }`
              }
            >
              <span>🛡️</span>
              <span>Admin</span>
            </NavLink>
          )}
        </nav>
      </div>

      <div className="border-t border-gray-200 pt-4">
        <div className="mb-2 px-2 text-sm font-medium text-gray-700">{fullName}</div>
        <button
          onClick={logout}
          className="w-full rounded-lg px-3 py-2 text-left text-sm text-gray-500 hover:bg-gray-100"
        >
          Log out
        </button>
      </div>
    </aside>
  )
}
