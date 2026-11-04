package com.smamove.rentmate

import com.google.gson.Gson
import com.smamove.rentmate.data.remote.dto.*
import com.smamove.rentmate.model.*
import org.junit.Assert.*
import org.junit.Test

class AppUnitTest {

    private val gson = Gson()

    @Test
    fun userRole_enumVerification() {
        assertEquals(UserRole.TENANT, UserRole.valueOf("TENANT"))
        assertEquals(UserRole.LANDLORD, UserRole.valueOf("LANDLORD"))
    }

    @Test
    fun userDto_jsonDeserialization() {
        val json = """
            {
                "id": "1",
                "name": "Rajesh Mehta",
                "email": "rajesh@rentmate.ai",
                "phone": "+91 98230 11223",
                "role": "LANDLORD",
                "propertyName": "Green Residency",
                "unitDetails": "Flat 204",
                "monthlyRent": "₹15,000",
                "leaseEnds": "30 September 2027",
                "landlordName": ""
            }
        """.trimIndent()

        val dto = gson.fromJson(json, UserDto::class.java)
        assertEquals("1", dto.id)
        assertEquals("Rajesh Mehta", dto.name)
        assertEquals("rajesh@rentmate.ai", dto.email)
        assertEquals("LANDLORD", dto.role)
    }

    @Test
    fun apiResponse_genericWrapperDeserialization() {
        val json = """
            {
                "status": "success",
                "message": "Login successful.",
                "data": {
                    "token": "test-bearer-token-12345",
                    "user": {
                        "id": "2",
                        "name": "Aarav Shah",
                        "email": "aarav@rentmate.ai",
                        "phone": "+91 98765 43210",
                        "role": "TENANT"
                    }
                }
            }
        """.trimIndent()

        val type = object : com.google.gson.reflect.TypeToken<ApiResponse<AuthData>>() {}.type
        val response: ApiResponse<AuthData> = gson.fromJson(json, type)

        assertEquals("success", response.status)
        assertEquals("Login successful.", response.message)
        assertNotNull(response.data)
        assertEquals("test-bearer-token-12345", response.data?.token)
        assertEquals("Aarav Shah", response.data?.user?.name)
    }

    @Test
    fun propertiesData_deserialization() {
        val json = """
            {
                "status": "success",
                "message": "Properties retrieved.",
                "data": {
                    "properties": [
                        {
                            "id": "1",
                            "name": "Green Residency",
                            "address": "Flat 204, Baner Road, Pune",
                            "status": "Occupied",
                            "rentAmount": "₹15,000 / month"
                        }
                    ]
                }
            }
        """.trimIndent()

        val type = object : com.google.gson.reflect.TypeToken<ApiResponse<PropertiesData>>() {}.type
        val response: ApiResponse<PropertiesData> = gson.fromJson(json, type)

        assertEquals("success", response.status)
        val props = response.data?.properties
        assertNotNull(props)
        assertEquals(1, props?.size)
        assertEquals("Green Residency", props?.first()?.name)
        assertEquals("Occupied", props?.first()?.status)
    }

    @Test
    fun landlordStatsDto_defaultValues() {
        val stats = LandlordStatsDto()
        assertEquals(0, stats.totalProperties)
        assertEquals(0, stats.occupiedProperties)
        assertEquals(0, stats.vacantProperties)
        assertEquals("₹0", stats.pendingRent)
        assertEquals("₹0", stats.collectedRent)
    }

    @Test
    fun rentalPredictionData_deserialization() {
        val json = """
            {
                "status": "success",
                "message": "Rental price predicted successfully.",
                "data": {
                    "predictionId": "42",
                    "predictedRent": "₹38,250",
                    "predictedRentAmount": 38250.0,
                    "estimatedMinRent": "₹33,650",
                    "estimatedMaxRent": "₹42,850",
                    "estimatedRange": "₹33,650 – ₹42,850",
                    "currency": "INR",
                    "modelVersion": "v1.0-rf",
                    "confidence": "High (94%+ model fit)",
                    "explanation": "Key rental drivers: 2 BHK Apartment spanning 1250 sq ft in Bengaluru.",
                    "inputSummary": "2 BHK Apartment in Indiranagar, Bengaluru (1250 sq ft)",
                    "predictionStatus": "Completed",
                    "disclaimer": "This is an AI-generated statistical estimate based on recent housing rental market data."
                }
            }
        """.trimIndent()

        val type = object : com.google.gson.reflect.TypeToken<ApiResponse<RentalPredictionData>>() {}.type
        val response: ApiResponse<RentalPredictionData> = gson.fromJson(json, type)

        assertEquals("success", response.status)
        val data = response.data
        assertNotNull(data)
        assertEquals("42", data?.predictionId)
        assertEquals("₹38,250", data?.predictedRent)
        assertEquals(38250.0, data?.predictedRentAmount ?: 0.0, 0.01)
        assertEquals("v1.0-rf", data?.modelVersion)
        assertEquals("INR", data?.currency)
    }

    @Test
    fun predictionHistory_deserialization() {
        val json = """
            {
                "status": "success",
                "message": "History retrieved successfully.",
                "data": {
                    "history": [
                        {
                            "id": "1",
                            "summary": "2 BHK Apartment in Indiranagar, Bengaluru (1250 sq ft)",
                            "predictedRent": "₹38,250",
                            "predictedRentAmount": 38250.0,
                            "estimatedRange": "₹33,650 – ₹42,850",
                            "modelVersion": "v1.0-rf",
                            "date": "03 Nov 2026, 01:44 PM"
                        }
                    ]
                }
            }
        """.trimIndent()

        val type = object : com.google.gson.reflect.TypeToken<ApiResponse<PredictionHistoryData>>() {}.type
        val response: ApiResponse<PredictionHistoryData> = gson.fromJson(json, type)

        assertEquals("success", response.status)
        val history = response.data?.history
        assertNotNull(history)
        assertEquals(1, history?.size)
        assertEquals("₹38,250", history?.first()?.predictedRent)
    }

    @Test
    fun rentPredictionRequest_serializationVerification() {
        val request = RentPredictionRequest(
            city = "Pune",
            locality = "Baner",
            propertyType = "Apartment",
            bhk = 2,
            bathrooms = 2,
            areaSqft = 1150.0,
            furnishing = "Semi-Furnished",
            parking = "Covered",
            amenities = listOf("Lift", "Gym", "Power Backup"),
            propertyAge = 3,
            propertyId = null
        )

        val json = gson.toJson(request)
        assertTrue(json.contains("\"city\":\"Pune\""))
        assertTrue(json.contains("\"locality\":\"Baner\""))
        assertTrue(json.contains("\"property_type\":\"Apartment\""))
        assertTrue(json.contains("\"bhk\":2"))
        assertTrue(json.contains("\"bathrooms\":2"))
        assertTrue(json.contains("\"area_sqft\":1150.0"))
        assertTrue(json.contains("\"furnishing\":\"Semi-Furnished\""))
        assertTrue(json.contains("\"parking\":\"Covered\""))
        assertTrue(json.contains("\"property_age\":3"))

        // Verify deserialization back to request model
        val deserialized = gson.fromJson(json, RentPredictionRequest::class.java)
        assertEquals("Pune", deserialized.city)
        assertEquals("Baner", deserialized.locality)
        assertEquals("Apartment", deserialized.propertyType)
        assertEquals(2, deserialized.bhk)
        assertEquals(1150.0, deserialized.areaSqft, 0.01)
        assertEquals(3, deserialized.amenities.size)
    }

    @Test
    fun user_profileAndLocationProperties() {
        val user = User(
            id = "2",
            name = "Aarav Shah",
            city = "Pune",
            area = "Baner",
            address = "Flat 204, Green Residency",
            profileImage = "uploads/profiles/user_2_test.jpg",
            latitude = 18.5590,
            longitude = 73.7868
        )

        assertEquals("Baner, Pune", user.formattedLocation)
        assertEquals("http://10.0.2.2:8000/uploads/profiles/user_2_test.jpg", user.getFullProfileImageUrl("http://10.0.2.2:8000/api/"))

        val fullUrlUser = user.copy(profileImage = "https://cdn.rentmate.ai/photos/profile.jpg")
        assertEquals("https://cdn.rentmate.ai/photos/profile.jpg", fullUrlUser.getFullProfileImageUrl())
    }

    @Test
    fun userDto_withProfileAndLocation_jsonDeserialization() {
        val json = """
            {
                "id": "2",
                "name": "Aarav Shah",
                "email": "aarav@rentmate.ai",
                "phone": "+91 98765 43210",
                "role": "TENANT",
                "profileImage": "uploads/profiles/user_2_12345.jpg",
                "latitude": 18.5590,
                "longitude": 73.7868,
                "city": "Pune",
                "area": "Baner",
                "address": "Flat 204, Green Residency, Baner Road, Pune"
            }
        """.trimIndent()

        val dto = gson.fromJson(json, UserDto::class.java)
        assertEquals("2", dto.id)
        assertEquals("Aarav Shah", dto.name)
        assertEquals("uploads/profiles/user_2_12345.jpg", dto.profileImage)
        assertEquals(18.5590, dto.latitude ?: 0.0, 0.0001)
        assertEquals(73.7868, dto.longitude ?: 0.0, 0.0001)
        assertEquals("Pune", dto.city)
        assertEquals("Baner", dto.area)
    }

    @Test
    fun retrofit_apiService_interfaceValidation_noWildcardTypes() {
        // Retrofit eagerly validates all methods and parameter types in ApiService.
        // If any method contains Map<String, ?> or invalid wildcards, this will throw an IllegalArgumentException.
        val retrofit = retrofit2.Retrofit.Builder()
            .baseUrl("http://127.0.0.1:8000/api/")
            .addConverterFactory(retrofit2.converter.gson.GsonConverterFactory.create())
            .validateEagerly(true)
            .build()

        val service = retrofit.create(com.smamove.rentmate.data.remote.ApiService::class.java)
        assertNotNull(service)
    }

    @Test
    fun quickActionsConfig_defaultsAndCustomization() {
        val defaultConfig = com.smamove.rentmate.model.QuickActionsConfig()
        assertTrue(defaultConfig.isVisible)
        assertTrue(defaultConfig.showPayRent)
        assertTrue(defaultConfig.showReceipts)
        assertTrue(defaultConfig.showMaintenance)
        assertTrue(defaultConfig.showChat)
        assertEquals(4, defaultConfig.enabledCount)
        assertTrue(defaultConfig.hasAnyEnabled)

        // Test custom configuration with some features disabled
        val customConfig = defaultConfig.copy(
            showPayRent = true,
            showReceipts = true,
            showMaintenance = false,
            showChat = false
        )
        assertEquals(2, customConfig.enabledCount)
        assertTrue(customConfig.hasAnyEnabled)

        // Test hidden section
        val hiddenConfig = customConfig.copy(isVisible = false)
        assertFalse(hiddenConfig.hasAnyEnabled)

        // Test all disabled
        val allDisabled = defaultConfig.copy(
            showPayRent = false,
            showReceipts = false,
            showMaintenance = false,
            showChat = false
        )
        assertEquals(0, allDisabled.enabledCount)
        assertFalse(allDisabled.hasAnyEnabled)
    }

    @Test
    fun changePasswordRequest_serialization() {
        val req = ChangePasswordRequest(
            currentPassword = "oldPassword123",
            newPassword = "newPassword456",
            confirmPassword = "newPassword456"
        )

        val json = gson.toJson(req)
        assertTrue(json.contains("\"current_password\":\"oldPassword123\""))
        assertTrue(json.contains("\"new_password\":\"newPassword456\""))
        assertTrue(json.contains("\"confirm_password\":\"newPassword456\""))

        val deserialized = gson.fromJson(json, ChangePasswordRequest::class.java)
        assertEquals("oldPassword123", deserialized.currentPassword)
        assertEquals("newPassword456", deserialized.newPassword)
        assertEquals("newPassword456", deserialized.confirmPassword)
    }

    @Test
    fun biometricStatus_types() {
        val available = com.smamove.rentmate.utils.BiometricStatus.Available
        assertNotNull(available)

        val notEnrolled = com.smamove.rentmate.utils.BiometricStatus.NotEnrolled("Enroll fingerprint first")
        assertEquals("Enroll fingerprint first", notEnrolled.message)

        val noHw = com.smamove.rentmate.utils.BiometricStatus.NoHardware("No sensor")
        assertEquals("No sensor", noHw.message)
    }

    @Test
    fun mobileNumber_validationRules() {
        val isValidPhone: (String) -> Boolean = { phone ->
            phone.length == 10 && phone.all { it.isDigit() }
        }

        // Valid 10-digit mobile numbers
        assertTrue(isValidPhone("9876543210"))
        assertTrue(isValidPhone("9123456789"))
        assertTrue(isValidPhone("0123456789"))

        // Invalid: less than 10 digits
        assertFalse(isValidPhone("987654321"))
        assertFalse(isValidPhone("12345"))
        assertFalse(isValidPhone(""))

        // Invalid: more than 10 digits
        assertFalse(isValidPhone("98765432101"))
        assertFalse(isValidPhone("+919876543210"))

        // Invalid: contains non-digits, spaces, or special characters
        assertFalse(isValidPhone("98765abcd0"))
        assertFalse(isValidPhone("98765 43210"))
        assertFalse(isValidPhone("98765-43210"))
        assertFalse(isValidPhone("98765@3210"))
    }

    @Test
    fun passwordComplexity_validationRules() {
        val validatePassword: (String) -> Boolean = { pwd ->
            val hasMinLength = pwd.length >= 8
            val hasUppercase = pwd.any { it.isUpperCase() }
            val hasLowercase = pwd.any { it.isLowerCase() }
            val hasDigit = pwd.any { it.isDigit() }
            val hasSpecialChar = pwd.any { !it.isLetterOrDigit() }
            hasMinLength && hasUppercase && hasLowercase && hasDigit && hasSpecialChar
        }

        // Valid passwords satisfying all 5 criteria
        assertTrue(validatePassword("PassSecure123!"))
        assertTrue(validatePassword("RentMate#2026"))
        assertTrue(validatePassword("Strong@P4ss"))

        // Invalid: less than 8 characters
        assertFalse(validatePassword("Ab1!"))
        assertFalse(validatePassword("P@ss1"))

        // Invalid: missing uppercase
        assertFalse(validatePassword("passsecure123!"))

        // Invalid: missing lowercase
        assertFalse(validatePassword("PASSSECURE123!"))

        // Invalid: missing digit
        assertFalse(validatePassword("PassSecure!@#"))

        // Invalid: missing special character
        assertFalse(validatePassword("PassSecure1234"))
    }

    @Test
    fun registrationRequest_serialization() {
        val registerReq = RegisterRequest(
            name = "Test User",
            email = "test@rentmate.ai",
            phone = "9876543210",
            password = "PassSecure123!",
            role = "tenant"
        )

        val json = gson.toJson(registerReq)
        assertTrue(json.contains("\"phone\":\"9876543210\""))
        assertTrue(json.contains("\"password\":\"PassSecure123!\""))
        assertTrue(json.contains("\"role\":\"tenant\""))

        val deserialized = gson.fromJson(json, RegisterRequest::class.java)
        assertEquals("9876543210", deserialized.phone)
        assertEquals("PassSecure123!", deserialized.password)
    }
}
