import { Navigate, Route, Routes } from 'react-router-dom'
import AppLayout from '../components/layout/AppLayout'
import LoginPage from '../pages/auth/LoginPage'
import DashboardRouter from '../pages/DashboardRouter'
import StudentsPage from '../pages/admin/StudentsPage'
import StudentDetailsPage from '../pages/admin/StudentDetailsPage'
import RoomsPage from '../pages/admin/RoomsPage'
import RoomDetailsPage from '../pages/admin/RoomDetailsPage'
import ApplicationsPage from '../pages/admin/ApplicationsPage'
import AllocationsPage from '../pages/admin/AllocationsPage'
import SmartAllocationPage from '../pages/admin/SmartAllocationPage'
import ComplaintsPage from '../pages/admin/ComplaintsPage'
import ComplaintDetailsPage from '../pages/admin/ComplaintDetailsPage'
import FeesPage from '../pages/admin/FeesPage'
import ReportsPage from '../pages/admin/ReportsPage'
import SettingsPage from '../pages/admin/SettingsPage'
import NotificationsPage from '../pages/admin/NotificationsPage'
import StudentRoomPage from '../pages/student/StudentRoomPage'
import StudentApplyPage from '../pages/student/StudentApplyPage'
import StudentComplaintsPage from '../pages/student/StudentComplaintsPage'
import StudentFeesPage from '../pages/student/StudentFeesPage'
import StudentProfilePage from '../pages/student/StudentProfilePage'
import ProtectedRoute from './ProtectedRoute'

export default function AppRoutes() {
  return (
    <Routes>
      <Route path="/login" element={<LoginPage />} />
      <Route element={<ProtectedRoute />}>
        <Route element={<AppLayout />}>
          <Route path="/dashboard" element={<DashboardRouter />} />
          <Route path="/notifications" element={<NotificationsPage />} />
          <Route path="/settings" element={<SettingsPage />} />

          <Route element={<ProtectedRoute roles={['ADMIN', 'WARDEN']} />}>
            <Route path="/students" element={<StudentsPage />} />
            <Route path="/students/:id" element={<StudentDetailsPage />} />
            <Route path="/rooms" element={<RoomsPage />} />
            <Route path="/rooms/:id" element={<RoomDetailsPage />} />
            <Route path="/applications" element={<ApplicationsPage />} />
            <Route path="/allocations" element={<AllocationsPage />} />
            <Route path="/smart-allocation" element={<SmartAllocationPage />} />
            <Route path="/complaints" element={<ComplaintsPage />} />
            <Route path="/complaints/:id" element={<ComplaintDetailsPage />} />
          </Route>

          <Route element={<ProtectedRoute roles={['ADMIN']} />}>
            <Route path="/fees" element={<FeesPage />} />
            <Route path="/reports" element={<ReportsPage />} />
          </Route>

          <Route element={<ProtectedRoute roles={['STUDENT']} />}>
            <Route path="/my-room" element={<StudentRoomPage />} />
            <Route path="/apply" element={<StudentApplyPage />} />
            <Route path="/my-complaints" element={<StudentComplaintsPage />} />
            <Route path="/my-fees" element={<StudentFeesPage />} />
            <Route path="/profile" element={<StudentProfilePage />} />
          </Route>
        </Route>
      </Route>
      <Route path="*" element={<Navigate to="/dashboard" replace />} />
    </Routes>
  )
}
