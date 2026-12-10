import { useAuth } from '../context/AuthContext'
import AdminDashboard from './admin/AdminDashboard'
import WardenDashboard from './warden/WardenDashboard'
import StudentDashboard from './student/StudentDashboard'

export default function DashboardRouter() {
  const { user } = useAuth()
  if (user.role === 'WARDEN') return <WardenDashboard />
  if (user.role === 'STUDENT') return <StudentDashboard />
  return <AdminDashboard />
}
