import {
  Bell,
  Building2,
  CreditCard,
  LayoutDashboard,
  MessageSquare,
  Search,
  Settings,
  Sparkles,
  User,
  Users,
  Wrench,
  type LucideIcon
} from 'lucide-react'
import type { UserRole } from '../../types/api'

export interface NavItem {
  label: string
  to: string
  icon: LucideIcon
}

export function getNavItemsForRole(role: UserRole): NavItem[] {
  const isLandlord = role === 'LANDLORD'
  const dashboardRoute = isLandlord ? '/landlord/dashboard' : '/tenant/dashboard'

  const items: NavItem[] = [
    { label: 'Dashboard', to: dashboardRoute, icon: LayoutDashboard },
    { label: 'Properties', to: '/properties', icon: Building2 },
    { label: 'Search Location', to: '/search', icon: Search }
  ]

  if (isLandlord) {
    items.push({ label: 'Manage Tenants', to: '/tenants', icon: Users })
  } else {
    items.push({ label: 'Pay Rent', to: '/pay-rent', icon: CreditCard })
  }

  items.push(
    { label: 'Payments & Receipts', to: '/payments', icon: CreditCard },
    { label: 'Maintenance', to: '/maintenance', icon: Wrench },
    { label: 'Messages', to: '/messages', icon: MessageSquare },
    { label: 'AI Assistant', to: '/ai-predictor', icon: Sparkles },
    { label: 'Notifications', to: '/notifications', icon: Bell },
    { label: 'Profile', to: '/profile', icon: User },
    { label: 'Settings', to: '/settings', icon: Settings }
  )

  return items
}
