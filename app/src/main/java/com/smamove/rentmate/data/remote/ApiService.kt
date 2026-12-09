package com.smamove.rentmate.data.remote

import com.smamove.rentmate.data.remote.dto.*
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    // Auth
    @POST("auth/register.php")
    suspend fun register(@Body request: RegisterRequest): Response<ApiResponse<AuthData>>

    @POST("auth/login.php")
    suspend fun login(@Body request: LoginRequest): Response<ApiResponse<AuthData>>

    @GET("auth/me.php")
    suspend fun getProfile(): Response<ApiResponse<UserDataWrapper>>

    @GET("auth/me.php")
    suspend fun getProfileWithToken(@Header("Authorization") bearerToken: String): Response<ApiResponse<UserDataWrapper>>

    @POST("auth/logout.php")
    suspend fun logout(): Response<ApiResponse<EmptyData>>

    @POST("auth/logout.php")
    suspend fun logoutWithToken(@Header("Authorization") bearerToken: String): Response<ApiResponse<EmptyData>>

    @POST("auth/change-password.php")
    suspend fun changePassword(@Body request: ChangePasswordRequest): Response<ApiResponse<EmptyData>>

    // Properties
    @GET("locations/index.php")
    suspend fun getLocations(
        @Query("action") action: String? = null,
        @Query("state") state: String? = "Tamil Nadu",
        @Query("district") district: String? = null,
        @Query("city") city: String? = null,
        @Query("q") query: String? = null
    ): Response<ApiResponse<LocationsData>>

    @GET("properties/index.php")
    suspend fun getProperties(
        @Query("city") city: String? = null,
        @Query("location") location: String? = null,
        @Query("search") search: String? = null,
        @Query("status") status: String? = null,
        @Query("property_type") propertyType: String? = null,
        @Query("bhk") bhk: Int? = null,
        @Query("min_rent") minRent: Double? = null,
        @Query("max_rent") maxRent: Double? = null,
        @Query("sort") sort: String? = null,
        @Query("my_properties") myProperties: Int? = null,
        @Query("page") page: Int? = 1,
        @Query("limit") limit: Int? = 10
    ): Response<ApiResponse<PropertiesData>>

    @GET("properties/stats.php")
    suspend fun getLandlordStats(): Response<ApiResponse<LandlordStatsDto>>

    @POST("properties/create.php")
    suspend fun createProperty(@Body request: CreatePropertyRequest): Response<ApiResponse<PropertyDto>>

    @POST("properties/update.php")
    suspend fun updateProperty(@Body request: UpdatePropertyRequest): Response<ApiResponse<Any>>

    @Multipart
    @POST("properties/update.php")
    suspend fun updatePropertyMultipart(
        @PartMap parts: Map<String, @JvmSuppressWildcards RequestBody>,
        @Part photo: MultipartBody.Part
    ): Response<ApiResponse<Any>>

    @Multipart
    @POST("properties/create.php")
    suspend fun createPropertyMultipart(
        @PartMap parts: Map<String, @JvmSuppressWildcards RequestBody>,
        @Part photo: MultipartBody.Part?
    ): Response<ApiResponse<PropertyDto>>

    @POST("properties/delete.php")
    suspend fun deleteProperty(@Query("id") id: Int): Response<ApiResponse<EmptyData>>

    // Tenants
    @GET("tenants/index.php")
    suspend fun getTenants(
        @Query("search") search: String? = null,
        @Query("status") status: String? = null
    ): Response<ApiResponse<TenantsData>>

    @POST("tenants/add_tenant.php")
    suspend fun addTenant(@Body request: AddTenantRequest): Response<ApiResponse<TenantDto>>

    @POST("tenants/update_tenant.php")
    suspend fun updateTenant(@Body request: UpdateTenantRequest): Response<ApiResponse<Any>>

    @POST("tenants/delete_tenant.php")
    suspend fun deleteTenant(@Body request: DeleteTenantRequest): Response<ApiResponse<Any>>

    @GET("tenants/get_tenant_details.php")
    suspend fun getTenantDetails(
        @Query("tenant_id") tenantId: String? = null,
        @Query("lease_id") leaseId: String? = null
    ): Response<ApiResponse<TenantDetailDto>>

    @POST("tenants/generate_invitation.php")
    suspend fun generateInvitation(@Body request: GenerateInvitationRequest): Response<ApiResponse<InvitationDto>>

    @GET("tenants/verify_invitation.php")
    suspend fun verifyInvitation(@Query("code") code: String): Response<ApiResponse<InvitationDto>>

    @POST("tenants/assign_tenant.php")
    suspend fun assignTenant(@Body request: AssignTenantRequest): Response<ApiResponse<Any>>

    // Payments
    @GET("payments/index.php")
    suspend fun getPayments(@Query("status") status: String? = null): Response<ApiResponse<PaymentsData>>

    @POST("payments/initiate.php")
    suspend fun initiatePayment(@Body request: InitiatePaymentRequest): Response<ApiResponse<InitiatePaymentData>>

    @POST("payments/verify.php")
    suspend fun verifyPayment(@Body request: VerifyPaymentRequest): Response<ApiResponse<VerifyPaymentData>>

    @GET("payments/receipt.php")
    suspend fun getReceipt(@Query("payment_id") paymentId: String? = null): Response<ApiResponse<ReceiptData>>

    // Maintenance
    @GET("maintenance/index.php")
    suspend fun getMaintenanceRequests(@Query("status") status: String? = null): Response<ApiResponse<MaintenanceData>>

    @POST("maintenance/create.php")
    suspend fun createMaintenanceRequest(@Body request: CreateMaintenanceRequest): Response<ApiResponse<MaintenanceRequestDto>>

    @Multipart
    @POST("maintenance/create.php")
    suspend fun createMaintenanceRequestMultipart(
        @PartMap parts: Map<String, @JvmSuppressWildcards RequestBody>,
        @Part photo: MultipartBody.Part?
    ): Response<ApiResponse<MaintenanceRequestDto>>

    @POST("maintenance/update_status.php")
    suspend fun updateMaintenanceStatus(@Body request: UpdateMaintenanceStatusRequest): Response<ApiResponse<EmptyData>>

    // Messages
    @GET("messages/conversations.php")
    suspend fun getConversations(): Response<ApiResponse<ConversationsData>>

    @GET("messages/index.php")
    suspend fun getMessages(@Query("conversation_id") conversationId: String? = null): Response<ApiResponse<MessagesData>>

    @POST("messages/send.php")
    suspend fun sendMessage(@Body request: SendMessageRequest): Response<ApiResponse<MessageDto>>

    @POST("messages/mark_read.php")
    suspend fun markMessagesRead(@Body request: MarkReadRequest): Response<ApiResponse<EmptyData>>

    // AI & Machine Learning
    @POST("ai/predict-rent.php")
    suspend fun predictRent(@Body request: RentPredictionRequest): Response<ApiResponse<RentalPredictionData>>

    @GET("ai/predictions-history.php")
    suspend fun getPredictionHistory(): Response<ApiResponse<PredictionHistoryData>>

    @GET("ai/recommend-properties.php")
    suspend fun getRecommendations(
        @Query("property_id") propertyId: String? = null,
        @Query("city") city: String? = null,
        @Query("property_type") propertyType: String? = null,
        @Query("max_rent") maxRent: Double? = null,
        @Query("bedrooms") bedrooms: Int? = null,
        @Query("limit") limit: Int? = 5
    ): Response<ApiResponse<PropertiesData>>

    // Profile Photo & Location Management
    @Multipart
    @POST("profile/upload-photo.php")
    suspend fun uploadProfilePhotoMultipart(
        @Part photo: MultipartBody.Part
    ): Response<ApiResponse<ProfilePhotoData>>

    @POST("profile/upload-photo.php")
    suspend fun removeProfilePhoto(
        @Body request: RemovePhotoRequest
    ): Response<ApiResponse<ProfilePhotoData>>

    @POST("profile/update-location.php")
    suspend fun updateLocation(
        @Body request: UpdateLocationRequest
    ): Response<ApiResponse<UserDataWrapper>>

    @POST("profile/update.php")
    suspend fun updateProfile(
        @Body request: UpdateProfileRequest
    ): Response<ApiResponse<UserDataWrapper>>
}
