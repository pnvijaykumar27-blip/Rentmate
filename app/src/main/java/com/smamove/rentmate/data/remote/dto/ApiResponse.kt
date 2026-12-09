package com.smamove.rentmate.data.remote.dto

import com.google.gson.annotations.SerializedName

data class ApiResponse<T>(
    @SerializedName("status") val status: String,
    @SerializedName("message") val message: String?,
    @SerializedName("data") val data: T? = null,
    @SerializedName("errors") val errors: Map<String, String>? = null
)

data class AuthData(
    @SerializedName("token") val token: String?,
    @SerializedName("user") val user: UserDto?
)

data class UserDto(
    @SerializedName("id") val id: String,
    @SerializedName("name") val name: String,
    @SerializedName("email") val email: String,
    @SerializedName("phone") val phone: String,
    @SerializedName("role") val role: String,
    @SerializedName("profileImage") val profileImage: String? = null,
    @SerializedName("latitude") val latitude: Double? = null,
    @SerializedName("longitude") val longitude: Double? = null,
    @SerializedName("city") val city: String? = null,
    @SerializedName("area") val area: String? = null,
    @SerializedName("address") val address: String? = null,
    @SerializedName("propertyName") val propertyName: String? = null,
    @SerializedName("unitDetails") val unitDetails: String? = null,
    @SerializedName("monthlyRent") val monthlyRent: String? = null,
    @SerializedName("leaseEnds") val leaseEnds: String? = null,
    @SerializedName("landlordName") val landlordName: String? = null
)

data class PropertiesData(
    @SerializedName("properties") val properties: List<PropertyDto> = emptyList(),
    @SerializedName("pagination") val pagination: PaginationMetaDto? = null
)

data class PaginationMetaDto(
    @SerializedName("total") val total: Int = 0,
    @SerializedName("page") val page: Int = 1,
    @SerializedName("limit") val limit: Int = 10,
    @SerializedName("pages") val pages: Int = 1,
    @SerializedName("hasMore") val hasMore: Boolean = false
)

data class PropertyDto(
    @SerializedName("id") val id: String,
    @SerializedName("name") val name: String,
    @SerializedName("address") val address: String,
    @SerializedName("city") val city: String? = null,
    @SerializedName("unitNumber") val unitNumber: String? = null,
    @SerializedName("status") val status: String,
    @SerializedName("rentAmount") val rentAmount: String,
    @SerializedName("depositAmount") val depositAmount: Double? = null,
    @SerializedName("description") val description: String? = null,
    @SerializedName("imageUrl") val imageUrl: String? = null,
    @SerializedName("landlordName") val landlordName: String? = null,
    @SerializedName("landlordPhone") val landlordPhone: String? = null,
    @SerializedName("propertyType") val propertyType: String? = null,
    @SerializedName("bedrooms") val bedrooms: Int? = null,
    @SerializedName("bathrooms") val bathrooms: Int? = null,
    @SerializedName("areaSqFt") val areaSqFt: Double? = null,
    @SerializedName("furnishing") val furnishing: String? = null,
    @SerializedName("parking") val parking: String? = null,
    @SerializedName("amenities") val amenities: String? = null,
    @SerializedName("isDemo") val isDemo: Boolean? = null
)

data class LandlordStatsDto(
    @SerializedName("totalProperties") val totalProperties: Int = 0,
    @SerializedName("occupiedProperties") val occupiedProperties: Int = 0,
    @SerializedName("vacantProperties") val vacantProperties: Int = 0,
    @SerializedName("pendingRent") val pendingRent: String = "₹0",
    @SerializedName("collectedRent") val collectedRent: String = "₹0"
)

data class TenantSummaryDto(
    @SerializedName("totalActive") val totalActive: Int = 0,
    @SerializedName("paidCount") val paidCount: Int = 0,
    @SerializedName("pendingCount") val pendingCount: Int = 0,
    @SerializedName("overdueCount") val overdueCount: Int = 0
)

data class TenantsData(
    @SerializedName("summary") val summary: TenantSummaryDto? = null,
    @SerializedName("tenants") val tenants: List<TenantDto> = emptyList()
)

data class TenantDto(
    @SerializedName("id") val id: String,
    @SerializedName("leaseId") val leaseId: String? = null,
    @SerializedName("initials") val initials: String,
    @SerializedName("name") val name: String,
    @SerializedName("propertyId") val propertyId: String? = null,
    @SerializedName("propertyName") val propertyName: String? = null,
    @SerializedName("unitNumber") val unitNumber: String? = null,
    @SerializedName("propertyDetails") val propertyDetails: String,
    @SerializedName("phone") val phone: String,
    @SerializedName("email") val email: String? = null,
    @SerializedName("profileImage") val profileImage: String? = null,
    @SerializedName("monthlyRent") val monthlyRent: Double? = null,
    @SerializedName("depositAmount") val depositAmount: Double? = null,
    @SerializedName("joiningDate") val joiningDate: String? = null,
    @SerializedName("leaseEnds") val leaseEnds: String,
    @SerializedName("status") val status: String,
    @SerializedName("agreementStatus") val agreementStatus: String? = null
)

data class AddTenantRequest(
    @SerializedName("name") val name: String,
    @SerializedName("phone") val phone: String,
    @SerializedName("email") val email: String,
    @SerializedName("property_id") val propertyId: Int,
    @SerializedName("monthly_rent") val monthlyRent: Double,
    @SerializedName("security_deposit") val securityDeposit: Double,
    @SerializedName("move_in_date") val moveInDate: String
)

data class UpdateTenantRequest(
    @SerializedName("lease_id") val leaseId: Int,
    @SerializedName("tenant_id") val tenantId: Int,
    @SerializedName("name") val name: String,
    @SerializedName("phone") val phone: String,
    @SerializedName("email") val email: String,
    @SerializedName("monthly_rent") val monthlyRent: Double,
    @SerializedName("security_deposit") val securityDeposit: Double
)

data class DeleteTenantRequest(
    @SerializedName("lease_id") val leaseId: Int,
    @SerializedName("tenant_id") val tenantId: Int
)

data class TenantPaymentDto(
    @SerializedName("id") val id: String,
    @SerializedName("amount") val amount: Double,
    @SerializedName("dueDate") val dueDate: String,
    @SerializedName("paidDate") val paidDate: String? = null,
    @SerializedName("status") val status: String,
    @SerializedName("method") val method: String? = null
)

data class TenantMaintenanceDto(
    @SerializedName("id") val id: String,
    @SerializedName("title") val title: String,
    @SerializedName("description") val description: String? = null,
    @SerializedName("status") val status: String,
    @SerializedName("priority") val priority: String? = null,
    @SerializedName("createdAt") val createdAt: String
)

data class TenantDetailDto(
    @SerializedName("id") val id: String,
    @SerializedName("leaseId") val leaseId: String,
    @SerializedName("name") val name: String,
    @SerializedName("email") val email: String,
    @SerializedName("phone") val phone: String,
    @SerializedName("profileImage") val profileImage: String? = null,
    @SerializedName("propertyId") val propertyId: String,
    @SerializedName("propertyName") val propertyName: String,
    @SerializedName("propertyAddress") val propertyAddress: String,
    @SerializedName("propertyCity") val propertyCity: String,
    @SerializedName("unitNumber") val unitNumber: String? = null,
    @SerializedName("landlordName") val landlordName: String? = null,
    @SerializedName("landlordPhone") val landlordPhone: String? = null,
    @SerializedName("monthlyRent") val monthlyRent: Double,
    @SerializedName("depositAmount") val depositAmount: Double,
    @SerializedName("joiningDate") val joiningDate: String,
    @SerializedName("leaseEnds") val leaseEnds: String,
    @SerializedName("agreementStatus") val agreementStatus: String,
    @SerializedName("payments") val payments: List<TenantPaymentDto> = emptyList(),
    @SerializedName("maintenanceRequests") val maintenanceRequests: List<TenantMaintenanceDto> = emptyList()
)

data class GenerateInvitationRequest(
    @SerializedName("property_id") val propertyId: Int,
    @SerializedName("monthly_rent") val monthlyRent: Double? = null,
    @SerializedName("deposit_amount") val depositAmount: Double? = null
)

data class InvitationDto(
    @SerializedName("invitationCode") val invitationCode: String,
    @SerializedName("propertyId") val propertyId: String,
    @SerializedName("propertyTitle") val propertyTitle: String,
    @SerializedName("propertyAddress") val propertyAddress: String? = null,
    @SerializedName("landlordName") val landlordName: String? = null,
    @SerializedName("monthlyRent") val monthlyRent: Double? = null,
    @SerializedName("depositAmount") val depositAmount: Double? = null,
    @SerializedName("expiresAt") val expiresAt: String? = null
)

data class AssignTenantRequest(
    @SerializedName("invitation_code") val invitationCode: String,
    @SerializedName("move_in_date") val moveInDate: String? = null
)

data class PaymentsData(
    @SerializedName("payments") val payments: List<PaymentDto> = emptyList()
)

data class PaymentDto(
    @SerializedName("id") val id: String,
    @SerializedName("tenantName") val tenantName: String,
    @SerializedName("propertyDetails") val propertyDetails: String,
    @SerializedName("amount") val amount: String,
    @SerializedName("status") val status: String,
    @SerializedName("dateOrDue") val dateOrDue: String,
    @SerializedName("paymentMethod") val paymentMethod: String? = null
)

data class VerifyPaymentData(
    @SerializedName("paymentId") val paymentId: String,
    @SerializedName("status") val status: String,
    @SerializedName("dateOrDue") val dateOrDue: String?,
    @SerializedName("receipt") val receipt: ReceiptDto?
)

data class ReceiptData(
    @SerializedName("receipt") val receipt: ReceiptDto
)

data class ReceiptDto(
    @SerializedName("id") val id: String,
    @SerializedName("receiptNumber") val receiptNumber: String,
    @SerializedName("issueDate") val issueDate: String,
    @SerializedName("tenantName") val tenantName: String,
    @SerializedName("landlordName") val landlordName: String,
    @SerializedName("propertyDetails") val propertyDetails: String,
    @SerializedName("amount") val amount: String,
    @SerializedName("paymentMethod") val paymentMethod: String,
    @SerializedName("transactionId") val transactionId: String,
    @SerializedName("notes") val notes: String?
)

data class MaintenanceData(
    @SerializedName("requests") val requests: List<MaintenanceRequestDto> = emptyList()
)

data class MaintenanceRequestDto(
    @SerializedName("id") val id: String,
    @SerializedName("title") val title: String,
    @SerializedName("category") val category: String,
    @SerializedName("date") val date: String,
    @SerializedName("priority") val priority: String,
    @SerializedName("status") val status: String,
    @SerializedName("description") val description: String,
    @SerializedName("note") val note: String? = null,
    @SerializedName("imagePath") val imagePath: String? = null
)

data class ConversationsData(
    @SerializedName("conversations") val conversations: List<ConversationDto> = emptyList()
)

data class ConversationDto(
    @SerializedName("id") val id: String,
    @SerializedName("name") val name: String,
    @SerializedName("initials") val initials: String,
    @SerializedName("category") val category: String,
    @SerializedName("lastMessage") val lastMessage: String,
    @SerializedName("time") val time: String,
    @SerializedName("unreadCount") val unreadCount: Int = 0
)

data class MessagesData(
    @SerializedName("conversationId") val conversationId: Int? = null,
    @SerializedName("messages") val messages: List<MessageDto> = emptyList()
)

data class MessageDto(
    @SerializedName("id") val id: String,
    @SerializedName("senderName") val senderName: String,
    @SerializedName("text") val text: String,
    @SerializedName("time") val time: String,
    @SerializedName("isFromMe") val isFromMe: Boolean,
    @SerializedName("isRead") val isRead: Boolean = true
)

data class LocationInsightsDto(
    @SerializedName("locality") val locality: String = "",
    @SerializedName("city") val city: String = "",
    @SerializedName("district") val district: String = "",
    @SerializedName("pin_code") val pinCode: String = "",
    @SerializedName("latitude") val latitude: Double? = null,
    @SerializedName("longitude") val longitude: Double? = null,
    @SerializedName("distance_to_center_km") val distanceToCenterKm: Double? = null,
    @SerializedName("metro_distance_km") val metroDistanceKm: Double? = null,
    @SerializedName("railway_distance_km") val railwayDistanceKm: Double? = null,
    @SerializedName("schools_nearby") val schoolsNearby: Int = 0,
    @SerializedName("hospitals_nearby") val hospitalsNearby: Int = 0,
    @SerializedName("it_parks_nearby") val itParksNearby: Int = 0,
    @SerializedName("nearest_transit") val nearestTransit: String = "",
    @SerializedName("market_tier") val marketTier: String = ""
)

data class RentalPredictionData(
    @SerializedName("predictionId") val predictionId: String = "",
    @SerializedName("predictedRent") val predictedRent: String = "",
    @SerializedName("predictedRentAmount") val predictedRentAmount: Double = 0.0,
    @SerializedName("estimatedMinRent") val estimatedMinRent: String = "",
    @SerializedName("estimatedMaxRent") val estimatedMaxRent: String = "",
    @SerializedName("estimatedRange") val estimatedRange: String = "",
    @SerializedName("currency") val currency: String = "INR",
    @SerializedName("modelVersion") val modelVersion: String = "",
    @SerializedName("confidence") val confidence: String = "",
    @SerializedName("explanation") val explanation: String = "",
    @SerializedName("inputSummary") val inputSummary: String = "",
    @SerializedName("predictionStatus") val predictionStatus: String = "",
    @SerializedName("locationInsights") val locationInsights: LocationInsightsDto? = null,
    @SerializedName("disclaimer") val disclaimer: String = ""
)

data class PredictionHistoryData(
    @SerializedName("history") val history: List<PredictionHistoryItemDto> = emptyList()
)

data class PredictionHistoryItemDto(
    @SerializedName("id") val id: String = "",
    @SerializedName("summary") val summary: String = "",
    @SerializedName("predictedRent") val predictedRent: String = "",
    @SerializedName("predictedRentAmount") val predictedRentAmount: Double = 0.0,
    @SerializedName("estimatedRange") val estimatedRange: String = "",
    @SerializedName("modelVersion") val modelVersion: String = "",
    @SerializedName("date") val date: String = ""
)

data class UserDataWrapper(
    @SerializedName("user") val user: UserDto? = null
)

data class ProfilePhotoData(
    @SerializedName("profileImage") val profileImage: String? = null,
    @SerializedName("user") val user: UserDto? = null
)

data class RemovePhotoRequest(
    @SerializedName("action") val action: String = "remove"
)

data class UpdateLocationRequest(
    @SerializedName("latitude") val latitude: Double? = null,
    @SerializedName("longitude") val longitude: Double? = null,
    @SerializedName("city") val city: String? = null,
    @SerializedName("area") val area: String? = null,
    @SerializedName("address") val address: String? = null
)

data class UpdateProfileRequest(
    @SerializedName("name") val name: String,
    @SerializedName("phone") val phone: String,
    @SerializedName("city") val city: String,
    @SerializedName("area") val area: String,
    @SerializedName("address") val address: String
)

data class InitiatePaymentRequest(
    @SerializedName("lease_id") val leaseId: Int,
    @SerializedName("amount") val amount: Double,
    @SerializedName("payment_method") val paymentMethod: String
)

data class InitiatePaymentData(
    @SerializedName("paymentId") val paymentId: String = "",
    @SerializedName("amount") val amount: Double = 0.0,
    @SerializedName("status") val status: String = ""
)

data class VerifyPaymentRequest(
    @SerializedName("payment_id") val paymentId: Int,
    @SerializedName("method") val method: String,
    @SerializedName("is_dev_mock") val isDevMock: Boolean = true
)

data class UpdateMaintenanceStatusRequest(
    @SerializedName("request_id") val requestId: String,
    @SerializedName("status") val status: String,
    @SerializedName("note") val note: String? = null
)

data class SendMessageRequest(
    @SerializedName("conversation_id") val conversationId: Int,
    @SerializedName("text") val text: String,
    @SerializedName("property_id") val propertyId: Int? = null
)

data class MarkReadRequest(
    @SerializedName("conversation_id") val conversationId: Int
)

data class EmptyData(
    @SerializedName("success") val success: Boolean = true
)

data class RegisterRequest(
    @SerializedName("name") val name: String,
    @SerializedName("email") val email: String,
    @SerializedName("phone") val phone: String,
    @SerializedName("role") val role: String,
    @SerializedName("password") val password: String
)

data class LoginRequest(
    @SerializedName("email") val email: String,
    @SerializedName("password") val password: String,
    @SerializedName("role") val role: String? = null
)

data class CreateMaintenanceRequest(
    @SerializedName("title") val title: String,
    @SerializedName("category") val category: String,
    @SerializedName("priority") val priority: String,
    @SerializedName("description") val description: String,
    @SerializedName("unit_details") val unitDetails: String? = null
)

data class ChangePasswordRequest(
    @SerializedName("current_password") val currentPassword: String,
    @SerializedName("new_password") val newPassword: String,
    @SerializedName("confirm_password") val confirmPassword: String
)

data class CreatePropertyRequest(
    @SerializedName("title") val title: String,
    @SerializedName("address") val address: String,
    @SerializedName("city") val city: String,
    @SerializedName("rent_amount") val rentAmount: Double,
    @SerializedName("unit_number") val unitNumber: String = "",
    @SerializedName("deposit_amount") val depositAmount: Double = 0.0,
    @SerializedName("description") val description: String = "",
    @SerializedName("status") val status: String = "Vacant",
    @SerializedName("landlord_name") val landlordName: String = "",
    @SerializedName("landlord_phone") val landlordPhone: String = ""
)

data class LocationsData(
    @SerializedName("values") val values: List<String> = emptyList(),
    @SerializedName("items") val items: List<LocationItemDto> = emptyList()
)

data class LocationItemDto(
    @SerializedName("id") val id: String? = null,
    @SerializedName("state") val state: String = "Tamil Nadu",
    @SerializedName("district") val district: String = "",
    @SerializedName("city") val city: String = "",
    @SerializedName("locality") val locality: String = ""
)

data class UpdatePropertyRequest(
    @SerializedName("id") val id: Int,
    @SerializedName("title") val title: String? = null,
    @SerializedName("address") val address: String? = null,
    @SerializedName("city") val city: String? = null,
    @SerializedName("rent_amount") val rentAmount: Double? = null,
    @SerializedName("deposit_amount") val depositAmount: Double? = null,
    @SerializedName("bhk") val bhk: Int? = null,
    @SerializedName("bathrooms") val bathrooms: Int? = null,
    @SerializedName("area_sqft") val areaSqFt: Double? = null,
    @SerializedName("furnishing") val furnishing: String? = null,
    @SerializedName("parking") val parking: String? = null,
    @SerializedName("description") val description: String? = null,
    @SerializedName("status") val status: String? = null,
    @SerializedName("landlord_name") val landlordName: String? = null,
    @SerializedName("landlord_phone") val landlordPhone: String? = null
)



