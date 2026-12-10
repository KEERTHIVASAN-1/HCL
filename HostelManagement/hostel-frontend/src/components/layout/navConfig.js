import {
  Bell,
  BedDouble,
  ClipboardList,
  FileBarChart,
  LayoutDashboard,
  Receipt,
  Settings,
  Sparkles,
  UserRound,
  Users,
  Building2,
  DoorOpen,
  MessageSquareWarning,
} from 'lucide-react'

export const NAV_ITEMS = [
  { label: 'Dashboard', to: '/dashboard', icon: LayoutDashboard, roles: ['ADMIN', 'WARDEN', 'STUDENT'] },
  { label: 'Students', to: '/students', icon: Users, roles: ['ADMIN', 'WARDEN'] },
  { label: 'Rooms', to: '/rooms', icon: Building2, roles: ['ADMIN', 'WARDEN'] },
  { label: 'Applications', to: '/applications', icon: ClipboardList, roles: ['ADMIN', 'WARDEN'] },
  { label: 'Allocations', to: '/allocations', icon: DoorOpen, roles: ['ADMIN', 'WARDEN'] },
  { label: 'Smart Allocation', to: '/smart-allocation', icon: Sparkles, roles: ['ADMIN', 'WARDEN'] },
  { label: 'Complaints', to: '/complaints', icon: MessageSquareWarning, roles: ['ADMIN', 'WARDEN'] },
  { label: 'Fees', to: '/fees', icon: Receipt, roles: ['ADMIN'] },
  { label: 'Reports', to: '/reports', icon: FileBarChart, roles: ['ADMIN'] },
  { label: 'My Room', to: '/my-room', icon: BedDouble, roles: ['STUDENT'] },
  { label: 'Apply', to: '/apply', icon: ClipboardList, roles: ['STUDENT'] },
  { label: 'My Complaints', to: '/my-complaints', icon: MessageSquareWarning, roles: ['STUDENT'] },
  { label: 'My Fees', to: '/my-fees', icon: Receipt, roles: ['STUDENT'] },
  { label: 'Notifications', to: '/notifications', icon: Bell, roles: ['ADMIN', 'WARDEN', 'STUDENT'] },
  { label: 'Profile', to: '/profile', icon: UserRound, roles: ['STUDENT'] },
  { label: 'Settings', to: '/settings', icon: Settings, roles: ['ADMIN', 'WARDEN', 'STUDENT'] },
]

export function navForRole(role) {
  return NAV_ITEMS.filter((item) => item.roles.includes(role))
}
