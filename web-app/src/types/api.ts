export type UserRole = 'TENANT' | 'LANDLORD'

export interface ApiResponse<T = unknown> {
  status: 'success' | 'error'
  message: string
  data?: T
  errors?: Record<string, string>
}

export interface User {
  id: string
  name: string
  email: string
  phone: string
  role: UserRole
  accountStatus?: string
  profileImage?: string
  latitude?: number | null
  longitude?: number | null
  city?: string
  area?: string
  address?: string
  propertyName?: string
  unitDetails?: string
  monthlyRent?: string
  leaseEnds?: string
  landlordName?: string
}

export interface AuthData {
  token: string
  user: User
}

export interface LoginRequest {
  email: string
  password: string
  role?: 'tenant' | 'landlord'
}

export interface RegisterRequest {
  name: string
  email: string
  phone: string
  password: string
  role: 'tenant' | 'landlord'
}

export interface Property {
  id: string
  name: string
  address: string
  city: string
  unitNumber?: string
  status: 'Occupied' | 'Vacant' | 'Maintenance' | string
  rentAmount: string
  rawRent: number
  depositAmount: number
  imageUrl?: string
  landlordName?: string
  landlordPhone?: string
  propertyType?: string
  bedrooms?: number
  bathrooms?: number
  areaSqFt?: number
  furnishing?: string
  parking?: string
  amenities?: string
  isDemo?: boolean
  isFavorite?: boolean
  matchScore?: number
  matchReasons?: string[]
}

export interface PropertyImageItem {
  id: number
  image_path: string
  caption?: string
  is_primary: number
}

export interface PropertyDetail {
  id: string
  name: string
  address: string
  city: string
  unitNumber?: string
  status: string
  rentAmount: string
  depositAmount: string
  description?: string
  imageUrl?: string
  propertyType?: string
  bedrooms: number
  bathrooms: number
  areaSqFt: number
  furnishing?: string
  parking?: string
  amenities?: string
  isDemo?: boolean
  landlordName?: string
  landlordPhone?: string
  landlord?: {
    id: number
    name: string
    email: string
    phone: string
  }
  activeTenant?: {
    id: number
    name: string
    phone: string
    leaseEnds: string
  } | null
  images?: PropertyImageItem[]
}

export interface LandlordStats {
  totalProperties: number
  occupiedProperties: number
  vacantProperties: number
  pendingRent: string
  pendingRentAmount: number
  collectedRent: string
  collectedRentAmount: number
}

export interface PaymentSummary {
  totalCollected: string
  totalPending: string
  totalOverdue: string
  rawCollected: number
  rawPending: number
  rawOverdue: number
  countPaid: number
  countPending: number
  countOverdue: number
  collectionPercentage: number
}

export interface PaymentItem {
  id: string
  tenantName: string
  propertyDetails: string
  amount: string
  rawAmount: number
  status: 'Paid' | 'Pending' | 'Overdue' | 'Failed' | string
  dateOrDue: string
  paymentMethod: string
  transactionReference: string
}

export interface InitiatePaymentData {
  paymentId: number
  orderId: string
  amount: number
  formattedAmount: string
  currency: string
  propertyTitle: string
  landlordName: string
  paymentMethod: string
  mode: string
}

export interface ReceiptData {
  id: string
  receiptNumber: string
  issueDate: string
  tenantName: string
  landlordName: string
  propertyDetails: string
  amount: string
  rawAmount?: number
  paymentMethod: string
  transactionId: string
  notes?: string
}

export interface VerifyPaymentData {
  paymentId: string
  status: string
  receipt: ReceiptData | null
  idempotent?: boolean
}

export interface MaintenanceItem {
  id: string
  dbId: number
  title: string
  category: string
  date: string
  priority: 'Low' | 'Medium' | 'High' | string
  status: string
  description: string
  note?: string
  imagePath?: string
  tenantName: string
  landlordName?: string
  propertyTitle: string
}

export interface MaintenanceTimelineItem {
  status: string
  update_note: string
  created_at: string
  updated_by: string
}

export interface MaintenanceDetailData {
  request: MaintenanceItem
  timeline: MaintenanceTimelineItem[]
}

export interface TenantItem {
  id: string
  leaseId: string
  initials: string
  name: string
  propertyId: string
  propertyName: string
  unitNumber: string
  propertyDetails: string
  phone: string
  email: string
  profileImage?: string
  monthlyRent: number
  depositAmount: number
  joiningDate: string
  leaseEnds: string
  status: 'Paid' | 'Pending' | 'Overdue' | string
  agreementStatus: string
}

export interface TenantsSummary {
  totalActive: number
  paidCount: number
  pendingCount: number
  overdueCount: number
}

export interface TenantDetail {
  id: string
  leaseId: string
  name: string
  email: string
  phone: string
  profileImage?: string
  propertyId: string
  propertyName: string
  propertyAddress: string
  propertyCity: string
  unitNumber: string
  landlordName: string
  landlordPhone: string
  monthlyRent: number
  depositAmount: number
  joiningDate: string
  leaseEnds: string
  agreementStatus: string
  payments: Array<{
    id: string
    amount: number
    dueDate: string
    paidDate: string
    status: string
    method: string
  }>
  maintenanceRequests: Array<{
    id: string
    title: string
    description: string
    status: string
    priority: string
    createdAt: string
  }>
}

export interface GeneratedInvitation {
  invitationCode: string
  propertyId: string
  propertyTitle: string
  monthlyRent: number
  depositAmount: number
  expiresAt: string
}

export interface VerifiedInvitation {
  valid: boolean
  invitationCode: string
  propertyId: string
  propertyTitle: string
  propertyAddress: string
  propertyCity: string
  landlordId: string
  landlordName: string
  monthlyRent: number
  depositAmount: number
}

export interface LeaseItem {
  id: number
  property_id: number
  tenant_id: number
  landlord_id: number
  start_date: string
  end_date: string
  rent_amount: string
  deposit_amount: string
  agreement_status: string
  property_title: string
  property_address: string
  unit_number?: string
  tenant_name: string
  tenant_phone: string
  tenant_email: string
  landlord_name: string
  landlord_phone: string
}

export interface LocationRecord {
  id: number
  state: string
  district: string
  city: string
  locality: string
}

export interface ConversationItem {
  id: string
  name: string
  initials: string
  category: string
  lastMessage: string
  time: string
  unreadCount: number
}

export interface ChatMessageItem {
  id: string
  senderName: string
  text: string
  time: string
  isFromMe: boolean
  isRead: boolean
}

export interface NotificationItem {
  id: number
  title: string
  message: string
  type: string
  is_read: number
  created_at: string
}

export interface RentPredictionInput {
  city: string
  locality: string
  property_type: string
  bhk: number
  bathrooms: number
  area_sqft: number
  furnishing: string
  parking: string
  property_age: number
  amenities: string[]
}

export interface RentPredictionResult {
  predictionId: string
  predictedRent: string
  predictedRentAmount: number
  estimatedMinRent: string
  estimatedMaxRent: string
  estimatedRange: string
  currency: string
  modelVersion: string
  confidence: string
  explanation: string
  inputSummary: string
  predictionStatus: string
  disclaimer: string
}

export interface PredictionHistoryItem {
  id: string
  summary: string
  predictedRent: string
  predictedRentAmount: number
  estimatedRange: string
  modelVersion: string
  date: string
}
