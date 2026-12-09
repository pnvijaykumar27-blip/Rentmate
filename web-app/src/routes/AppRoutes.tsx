import { Navigate, Route, Routes } from 'react-router-dom'
import { AppLayout } from '../layouts/AppLayout'
import { PublicLayout } from '../layouts/PublicLayout'
import { ProtectedRoute, PublicOnlyRoute } from './ProtectedRoute'
import { LandingPage } from '../pages/LandingPage'
import { RoleSelectionPage } from '../pages/RoleSelectionPage'
import { LoginPage } from '../pages/LoginPage'
import { RegisterPage } from '../pages/RegisterPage'
import { LandlordDashboardPage } from '../pages/LandlordDashboardPage'
import { TenantDashboardPage } from '../pages/TenantDashboardPage'
import { PropertiesPage } from '../pages/PropertiesPage'
import { PropertyDetailsPage } from '../pages/PropertyDetailsPage'
import { PropertyFormPage } from '../pages/PropertyFormPage'
import { LocationSearchPage } from '../pages/LocationSearchPage'
import { TenantsManagePage } from '../pages/TenantsManagePage'
import { TenantDetailPage } from '../pages/TenantDetailPage'
import { PayRentPage } from '../pages/PayRentPage'
import { PaymentHistoryPage } from '../pages/PaymentHistoryPage'
import { ReceiptPage } from '../pages/ReceiptPage'
import { MaintenancePage } from '../pages/MaintenancePage'
import { NewMaintenancePage } from '../pages/NewMaintenancePage'
import { MaintenanceDetailPage } from '../pages/MaintenanceDetailPage'
import { MessagesPage } from '../pages/MessagesPage'
import { NotificationsPage } from '../pages/NotificationsPage'
import { AiPredictorPage } from '../pages/AiPredictorPage'
import { ProfilePage } from '../pages/ProfilePage'
import { SettingsPage } from '../pages/SettingsPage'

export function AppRoutes() {
  return (
    <Routes>
      {/* Public Landing & Auth Routes */}
      <Route element={<PublicLayout />}>
        <Route path="/" element={<LandingPage />} />

        <Route element={<PublicOnlyRoute />}>
          <Route path="/role-selection" element={<RoleSelectionPage />} />
          <Route path="/login" element={<LoginPage />} />
          <Route path="/register" element={<RegisterPage />} />
        </Route>
      </Route>

      {/* Protected Landlord-Only Routes */}
      <Route element={<ProtectedRoute allowedRoles={['LANDLORD']} />}>
        <Route element={<AppLayout />}>
          <Route path="/landlord/dashboard" element={<LandlordDashboardPage />} />
          <Route path="/properties/new" element={<PropertyFormPage />} />
          <Route path="/properties/:id/edit" element={<PropertyFormPage />} />
          <Route path="/tenants" element={<TenantsManagePage />} />
          <Route path="/tenants/:id" element={<TenantDetailPage />} />
        </Route>
      </Route>

      {/* Protected Tenant-Only Routes */}
      <Route element={<ProtectedRoute allowedRoles={['TENANT']} />}>
        <Route element={<AppLayout />}>
          <Route path="/tenant/dashboard" element={<TenantDashboardPage />} />
          <Route path="/pay-rent" element={<PayRentPage />} />
          <Route path="/maintenance/new" element={<NewMaintenancePage />} />
        </Route>
      </Route>

      {/* Shared Authenticated Routes (Both Landlord & Tenant) */}
      <Route element={<ProtectedRoute allowedRoles={['LANDLORD', 'TENANT']} />}>
        <Route element={<AppLayout />}>
          <Route path="/properties" element={<PropertiesPage />} />
          <Route path="/properties/:id" element={<PropertyDetailsPage />} />
          <Route path="/search" element={<LocationSearchPage />} />
          <Route path="/payments" element={<PaymentHistoryPage />} />
          <Route path="/payments/:id/receipt" element={<ReceiptPage />} />
          <Route path="/maintenance" element={<MaintenancePage />} />
          <Route path="/maintenance/:id" element={<MaintenanceDetailPage />} />
          <Route path="/messages" element={<MessagesPage />} />
          <Route path="/ai-predictor" element={<AiPredictorPage />} />
          <Route path="/notifications" element={<NotificationsPage />} />
          <Route path="/profile" element={<ProfilePage />} />
          <Route path="/settings" element={<SettingsPage />} />
        </Route>
      </Route>

      {/* Catch-all */}
      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  )
}
