import { Navigate, Outlet, useLocation } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import { LoadingSpinner } from '../components/common/LoadingSpinner'
import type { UserRole } from '../types/api'

interface ProtectedRouteProps {
  allowedRoles?: UserRole[]
}

export function ProtectedRoute({ allowedRoles }: ProtectedRouteProps) {
  const { isAuthenticated, isInitializing, user } = useAuth()
  const location = useLocation()

  if (isInitializing) {
    return <LoadingSpinner fullScreen label="Verifying your RentMate session..." />
  }

  if (!isAuthenticated || !user) {
    return <Navigate to="/login" state={{ from: location }} replace />
  }

  if (allowedRoles && !allowedRoles.includes(user.role)) {
    const fallbackRoute = user.role === 'LANDLORD' ? '/landlord/dashboard' : '/tenant/dashboard'
    return <Navigate to={fallbackRoute} replace />
  }

  return <Outlet />
}

export function PublicOnlyRoute() {
  const { isAuthenticated, isInitializing, user } = useAuth()

  if (isInitializing) {
    return <LoadingSpinner fullScreen label="Loading RentMate AI..." />
  }

  if (isAuthenticated && user) {
    const dashboardRoute = user.role === 'LANDLORD' ? '/landlord/dashboard' : '/tenant/dashboard'
    return <Navigate to={dashboardRoute} replace />
  }

  return <Outlet />
}
