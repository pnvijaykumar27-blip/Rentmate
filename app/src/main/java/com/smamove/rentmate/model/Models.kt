package com.smamove.rentmate.model

import com.smamove.rentmate.data.remote.ApiClient
import com.smamove.rentmate.utils.ImageHelper

enum class UserRole {
    TENANT,
    LANDLORD
}

data class User(
    val id: String = "",
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val role: UserRole = UserRole.TENANT,
    val propertyName: String = "",
    val unitDetails: String = "",
    val monthlyRent: String = "",
    val leaseEnds: String = "",
    val landlordName: String = "",
    val landlordPhone: String = "+91 98230 11223",
    val profileImage: String = "",
    val latitude: Double? = null,
    val longitude: Double? = null,
    val city: String = "",
    val area: String = "",
    val address: String = ""
) {
    fun getFullProfileImageUrl(baseUrl: String = ApiClient.getBaseUrl()): String {
        return ImageHelper.buildFullImageUrl(profileImage, baseUrl)
    }

    val formattedLocation: String
        get() = when {
            area.isNotBlank() && city.isNotBlank() -> "$area, $city"
            city.isNotBlank() -> city
            address.isNotBlank() -> address
            else -> "Location not set"
        }
}

data class Property(
    val id: String = "",
    val name: String = "",
    val address: String = "",
    val status: String = "Vacant", // "Occupied", "Vacant", "Maintenance"
    val rentAmount: String = "₹0",
    val city: String = "Pune",
    val unitNumber: String = "",
    val depositAmount: Double = 45000.0,
    val description: String = "Modern, spacious home featuring modular kitchen, well-ventilated rooms, power backup, and round-the-clock security.",
    val landlordName: String = "Rajesh Mehta",
    val landlordPhone: String = "+91 98230 11223",
    val bedrooms: Int = 2,
    val bathrooms: Int = 2,
    val areaSqFt: Double = 1150.0,
    val propertyType: String = "Apartment",
    val furnishing: String = "Semi-Furnished",
    val parking: String = "Covered",
    val rating: Double = 4.8,
    val isFavorite: Boolean = false,
    val imageUrl: String = "",
    val isDemo: Boolean = false,
    val amenities: String = ""
) {
    fun getFullImageUrl(baseUrl: String = ApiClient.getBaseUrl()): String {
        return ImageHelper.buildFullImageUrl(imageUrl, baseUrl)
    }

    val rawRentValue: Double
        get() = rentAmount.filter { it.isDigit() }.toDoubleOrNull() ?: 0.0
}

data class Tenant(
    val id: String,
    val initials: String,
    val name: String,
    val propertyDetails: String,
    val phone: String,
    val status: String, // "Paid", "Pending", "Overdue"
    val leaseEnds: String,
    val leaseId: String = "",
    val email: String = "",
    val profileImage: String = "",
    val propertyId: String = "",
    val propertyName: String = "",
    val unitNumber: String = "",
    val monthlyRent: Double = 0.0,
    val depositAmount: Double = 0.0,
    val joiningDate: String = "",
    val agreementStatus: String = "Active"
)

data class TenantSummary(
    val totalActive: Int = 0,
    val paidCount: Int = 0,
    val pendingCount: Int = 0,
    val overdueCount: Int = 0
)

data class TenantPaymentRecord(
    val id: String,
    val amount: Double,
    val dueDate: String,
    val paidDate: String,
    val status: String,
    val method: String
)

data class TenantMaintenanceRecord(
    val id: String,
    val title: String,
    val description: String,
    val status: String,
    val priority: String,
    val createdAt: String
)

data class TenantDetail(
    val id: String,
    val leaseId: String,
    val name: String,
    val email: String,
    val phone: String,
    val profileImage: String,
    val propertyId: String,
    val propertyName: String,
    val propertyAddress: String,
    val propertyCity: String,
    val unitNumber: String,
    val landlordName: String,
    val landlordPhone: String,
    val monthlyRent: Double,
    val depositAmount: Double,
    val joiningDate: String,
    val leaseEnds: String,
    val agreementStatus: String,
    val payments: List<TenantPaymentRecord> = emptyList(),
    val maintenanceRequests: List<TenantMaintenanceRecord> = emptyList()
)

data class InvitationInfo(
    val invitationCode: String,
    val propertyId: String,
    val propertyTitle: String,
    val propertyAddress: String = "",
    val landlordName: String = "",
    val monthlyRent: Double = 0.0,
    val depositAmount: Double = 0.0,
    val expiresAt: String = ""
)

data class RentalPayment(
    val id: String,
    val tenantName: String,
    val propertyDetails: String,
    val amount: String,
    val status: String, // "Paid", "Overdue", "Pending"
    val dateOrDue: String,
    val paymentMethod: String = ""
)

data class MaintenanceRequest(
    val id: String,
    val title: String,
    val category: String,
    val date: String,
    val priority: String, // "Low", "Medium", "High"
    val status: String, // "Submitted", "Acknowledged", "Repair Scheduled", "Visit & Resolution", "Completed"
    val description: String,
    val note: String = "",
    val imagePath: String = ""
) {
    fun getFullImageUrl(baseUrl: String = ApiClient.getBaseUrl()): String {
        return ImageHelper.buildFullImageUrl(imagePath, baseUrl)
    }
}

data class ChatMessage(
    val id: String,
    val senderName: String,
    val text: String,
    val time: String,
    val isFromMe: Boolean,
    val isRead: Boolean = true
)

data class Conversation(
    val id: String,
    val name: String,
    val initials: String,
    val category: String,
    val lastMessage: String,
    val time: String,
    val unreadCount: Int = 0
)

data class RentReceipt(
    val id: String = "",
    val receiptNumber: String = "",
    val issueDate: String = "",
    val tenantName: String = "",
    val landlordName: String = "",
    val propertyDetails: String = "",
    val amount: String = "",
    val paymentMethod: String = "",
    val transactionId: String = "",
    val notes: String = ""
)
