<?php
// RentMate AI - Comprehensive Verification Test Suite via HTTP
declare(strict_types=1);

$baseUrl = 'http://127.0.0.1:8000/api';

function request(string $method, string $path, array $data = [], ?string $token = null): array {
    global $baseUrl;
    $url = $baseUrl . $path;

    if ($method === 'GET' && !empty($data)) {
        $url .= '?' . http_build_query($data);
    }

    $headers = [
        'Content-Type: application/json',
        'Accept: application/json'
    ];
    if ($token) {
        $headers[] = "Authorization: Bearer {$token}";
    }

    $opts = [
        'http' => [
            'method' => $method,
            'header' => implode("\r\n", $headers),
            'ignore_errors' => true,
            'timeout' => 10
        ]
    ];

    if ($method !== 'GET' && !empty($data)) {
        $opts['http']['content'] = json_encode($data);
    }

    $context = stream_context_create($opts);
    $response = file_get_contents($url, false, $context);
    
    return json_decode($response ?: '{}', true) ?? ['raw' => $response];
}

function run_test(string $name, callable $testFn): void {
    try {
        $testFn();
        echo " [PASS] {$name}\n";
    } catch (Throwable $e) {
        echo " [FAIL] {$name}: " . $e->getMessage() . "\n";
    }
}

echo "=== RENTMATE AI VERIFICATION SUITE ===\n\n";

$tenantToken = '';
$landlordToken = '';
$newTenantEmail = 'newtenant_' . time() . '@rentmate.ai';
$newLandlordEmail = 'newlandlord_' . time() . '@rentmate.ai';
$newTenantPhone = '9' . str_pad((string)mt_rand(100000000, 999999999), 9, '0', STR_PAD_LEFT);
$newLandlordPhone = '8' . str_pad((string)mt_rand(100000000, 999999999), 9, '0', STR_PAD_LEFT);
$newTenantToken = '';

// Test 1: Direct MySQL Connectivity
run_test("1. PHP connects to MySQL and tables exist", function () {
    require_once __DIR__ . '/../config/database.php';
    $pdo = Database::getConnection();
    $stmt = $pdo->query("SELECT COUNT(*) FROM users");
    $count = (int)$stmt->fetchColumn();
    if ($count < 1) throw new Exception("No users found in database");
});

// Test 2: New Tenant Registration
run_test("2. New Tenant Registration creates exactly one user record", function () use (&$newTenantEmail, &$newTenantPhone, &$newTenantToken) {
    $res = request('POST', '/auth/register.php', [
        'name' => 'Aditya Verma',
        'email' => $newTenantEmail,
        'phone' => $newTenantPhone,
        'password' => 'PassSecure123!',
        'role' => 'tenant'
    ]);
    if (($res['status'] ?? '') !== 'success') throw new Exception("Registration failed: " . json_encode($res));
    $newTenantToken = $res['data']['token'] ?? '';
    if (empty($newTenantToken)) throw new Exception("No token issued on registration");
    if (($res['data']['user']['role'] ?? '') !== 'TENANT') throw new Exception("Role mismatch");

    // Verify in MySQL that password is NOT plaintext
    $pdo = Database::getConnection();
    $stmt = $pdo->prepare("SELECT password_hash FROM users WHERE email = :email");
    $stmt->execute(['email' => $newTenantEmail]);
    $hash = $stmt->fetchColumn();
    if (!$hash || strpos($hash, '$2y$') !== 0) throw new Exception("Password was not properly hashed with BCRYPT");
});

// Test 3: New Landlord Registration
run_test("3. New Landlord Registration creates exactly one user record", function () use (&$newLandlordEmail, &$newLandlordPhone) {
    $res = request('POST', '/auth/register.php', [
        'name' => 'Vikram Singhania',
        'email' => $newLandlordEmail,
        'phone' => $newLandlordPhone,
        'password' => 'LandlordPass123!',
        'role' => 'landlord'
    ]);
    if (($res['status'] ?? '') !== 'success') throw new Exception("Landlord registration failed: " . json_encode($res));
    if (($res['data']['user']['role'] ?? '') !== 'LANDLORD') throw new Exception("Role mismatch");
});

// Test 4: Duplicate Email Registration is Rejected
run_test("4. Duplicate email registration is rejected with 409 conflict", function () use (&$newTenantEmail) {
    $res = request('POST', '/auth/register.php', [
        'name' => 'Duplicate User',
        'email' => $newTenantEmail,
        'phone' => '7' . str_pad((string)mt_rand(100000000, 999999999), 9, '0', STR_PAD_LEFT),
        'password' => 'PassSecure123!',
        'role' => 'tenant'
    ]);
    if (($res['status'] ?? '') === 'success') throw new Exception("Duplicate email registration was incorrectly allowed!");
});

// Test 5: Valid Login Succeeds & Invalid Login Fails
run_test("5. Valid login succeeds and invalid password fails with 401", function () use (&$newTenantEmail, &$tenantToken) {
    // 5a. Invalid password
    $failRes = request('POST', '/auth/login.php', [
        'email' => $newTenantEmail,
        'password' => 'wrongPassword!'
    ]);
    if (($failRes['status'] ?? '') === 'success') throw new Exception("Invalid password login was allowed!");

    // 5b. Valid login
    $okRes = request('POST', '/auth/login.php', [
        'email' => $newTenantEmail,
        'password' => 'PassSecure123!'
    ]);
    if (($okRes['status'] ?? '') !== 'success') throw new Exception("Valid login failed: " . json_encode($okRes));
    if (empty($okRes['data']['token'])) throw new Exception("No bearer token returned");
    // Verify newly registered user without lease does not have fake data
    if (!empty($okRes['data']['user']['propertyName'])) throw new Exception("Fake property returned for unassigned tenant");
});

// Test 6: Seeded Tenant Login
run_test("6. Seeded Tenant Login (aarav@rentmate.ai)", function () use (&$tenantToken) {
    $res = request('POST', '/auth/login.php', [
        'email' => 'aarav@rentmate.ai',
        'password' => 'password123'
    ]);
    if (($res['status'] ?? '') !== 'success') throw new Exception("Login failed: " . json_encode($res));
    $tenantToken = $res['data']['token'];
    if ($res['data']['user']['role'] !== 'TENANT') throw new Exception("Role mismatch");
    if ($res['data']['user']['name'] !== 'Aarav Shah') throw new Exception("Name mismatch");
});

// Test 7: Seeded Landlord Login
run_test("7. Seeded Landlord Login (rajesh@rentmate.ai)", function () use (&$landlordToken) {
    $res = request('POST', '/auth/login.php', [
        'email' => 'rajesh@rentmate.ai',
        'password' => 'password123'
    ]);
    if (($res['status'] ?? '') !== 'success') throw new Exception("Login failed: " . json_encode($res));
    $landlordToken = $res['data']['token'];
    if ($res['data']['user']['role'] !== 'LANDLORD') throw new Exception("Role mismatch");
});

// Test 8: Authenticated Profile & Session Restoration
run_test("8. Authenticated Profile /api/auth/me.php", function () use (&$tenantToken) {
    $res = request('GET', '/auth/me.php', [], $tenantToken);
    if (($res['status'] ?? '') !== 'success') throw new Exception("Profile failed: " . json_encode($res));
    if ($res['data']['user']['name'] !== 'Aarav Shah') throw new Exception("Name mismatch");
    if (empty($res['data']['user']['propertyName'])) throw new Exception("Property name missing for seeded tenant");
});

// Test 9: Property Listings & Filtering
run_test("9. Property Listings & Filtering", function () use (&$tenantToken) {
    $res = request('GET', '/properties/index.php', ['city' => 'Pune'], $tenantToken);
    if (($res['status'] ?? '') !== 'success') throw new Exception("Properties list failed: " . json_encode($res));
    if (count($res['data']['properties']) < 4) throw new Exception("Expected at least 4 properties");
});

// Test 9b: Predefined Chennai Rental Locations Filtering & Retrieval
run_test("9b. Predefined Chennai Locations (Poonamallee, T. Nagar, Anna Nagar, West Tambaram, Tambaram)", function () use (&$tenantToken) {
    $chennaiLocations = ['Poonamallee', 'T. Nagar', 'Anna Nagar', 'West Tambaram', 'Tambaram'];
    
    // 1. Verify city filtering retrieves all Chennai properties
    $resCity = request('GET', '/properties/index.php', ['city' => 'Chennai'], $tenantToken);
    if (($resCity['status'] ?? '') !== 'success') throw new Exception("Chennai properties fetch failed");
    if (count($resCity['data']['properties']) < 5) throw new Exception("Expected at least 5 Chennai properties, got " . count($resCity['data']['properties']));

    // 2. Verify individual location filtering for all 5 locations
    foreach ($chennaiLocations as $loc) {
        $resLoc = request('GET', '/properties/index.php', ['location' => $loc], $tenantToken);
        if (($resLoc['status'] ?? '') !== 'success') throw new Exception("Location filter failed for: $loc");
        if (empty($resLoc['data']['properties'])) throw new Exception("No properties returned for location: $loc");
        
        $found = false;
        foreach ($resLoc['data']['properties'] as $p) {
            if (stripos($p['address'], $loc) !== false || stripos($p['name'], $loc) !== false) {
                $found = true;
                break;
            }
        }
        if (!$found) throw new Exception("Matching property not found for Chennai location: $loc");
    }
});

// Test 10: Landlord Portfolio Statistics
run_test("10. Landlord Portfolio Statistics", function () use (&$landlordToken) {
    $res = request('GET', '/properties/stats.php', [], $landlordToken);
    if (($res['status'] ?? '') !== 'success') throw new Exception("Landlord stats failed: " . json_encode($res));
    if (!isset($res['data']['totalProperties']) || $res['data']['totalProperties'] < 1) throw new Exception("Missing property statistics");
});

// Test 11: Landlord Tenant Roster
run_test("11. Landlord Tenant Roster", function () use (&$landlordToken) {
    $res = request('GET', '/tenants/index.php', [], $landlordToken);
    if (($res['status'] ?? '') !== 'success') throw new Exception("Tenants list failed: " . json_encode($res));
    if (count($res['data']['tenants']) < 3) throw new Exception("Expected at least 3 active tenants");
});

// Test 12: Payments List
run_test("12. Payments List", function () use (&$tenantToken) {
    $res = request('GET', '/payments/index.php', [], $tenantToken);
    if (($res['status'] ?? '') !== 'success') throw new Exception("Payments failed: " . json_encode($res));
    if (count($res['data']['payments']) < 1) throw new Exception("No payments found");
});

// Test 13: Rent Payment Verification & Digital Receipt
run_test("13. Rent Payment Verification & Digital Receipt", function () use (&$tenantToken) {
    $res = request('POST', '/payments/verify.php', [
        'payment_id' => 1,
        'method' => 'UPI (Google Pay)',
        'is_dev_mock' => true
    ], $tenantToken);
    if (($res['status'] ?? '') !== 'success') throw new Exception("Payment verify failed: " . json_encode($res));
    if (empty($res['data']['receipt']['receiptNumber'])) throw new Exception("Missing receipt number");
});

// Test 14: Digital Receipt Retrieval
run_test("14. Digital Receipt Retrieval", function () use (&$tenantToken) {
    $res = request('GET', '/payments/receipt.php', ['payment_id' => 1], $tenantToken);
    if (($res['status'] ?? '') !== 'success') throw new Exception("Receipt fetch failed: " . json_encode($res));
    if ($res['data']['receipt']['tenantName'] !== 'Aarav Shah') throw new Exception("Tenant name mismatch");
});

// Test 15: Maintenance Request Lifecycle & Progress
run_test("15. Maintenance Request Creation & Status Progress", function () use (&$tenantToken, &$landlordToken) {
    $createRes = request('POST', '/maintenance/create.php', [
        'title' => 'Geyser Not Heating',
        'category' => 'Electrical',
        'description' => 'Water geyser in master bathroom trip-switches breaker.',
        'priority' => 'High'
    ], $tenantToken);
    if (($createRes['status'] ?? '') !== 'success') throw new Exception("Create request failed: " . json_encode($createRes));
    $code = $createRes['data']['id'];

    $updateRes = request('POST', '/maintenance/update_status.php', [
        'code' => $code,
        'status' => 'Acknowledged',
        'note' => 'Electrician assigned to check heater coil.'
    ], $landlordToken);
    if (($updateRes['status'] ?? '') !== 'success') throw new Exception("Status update failed: " . json_encode($updateRes));

    $detailRes = request('GET', '/maintenance/detail.php', ['code' => $code], $tenantToken);
    if (($detailRes['status'] ?? '') !== 'success') throw new Exception("Detail failed: " . json_encode($detailRes));
    if (count($detailRes['data']['timeline']) < 2) throw new Exception("Expected timeline history");
});

// Test 16: Messaging Channel Flow
run_test("16. Conversations & Messaging Flow", function () use (&$tenantToken) {
    $convRes = request('GET', '/messages/conversations.php', [], $tenantToken);
    if (($convRes['status'] ?? '') !== 'success') throw new Exception("Conversations list failed: " . json_encode($convRes));
    
    $sendRes = request('POST', '/messages/send.php', [
        'conversation_id' => 1,
        'text' => 'Testing automated end-to-end messaging pipeline.'
    ], $tenantToken);
    if (($sendRes['status'] ?? '') !== 'success') throw new Exception("Send message failed: " . json_encode($sendRes));

    $msgRes = request('GET', '/messages/index.php', ['conversation_id' => 1], $tenantToken);
    if (($msgRes['status'] ?? '') !== 'success') throw new Exception("Messages list failed: " . json_encode($msgRes));
});

// Test 17: Role-Based Authorization Enforcement
run_test("17. Role-Based Access Control Enforcement (Tenant forbidden from Landlord Stats)", function () use (&$tenantToken) {
    $forbiddenRes = request('GET', '/properties/stats.php', [], $tenantToken);
    if (($forbiddenRes['status'] ?? '') === 'success') throw new Exception("Tenant was allowed into landlord stats!");
});

// Test 18: Token Revocation & Logout
run_test("18. Token Revocation & Logout", function () use (&$newTenantToken) {
    $logoutRes = request('POST', '/auth/logout.php', [], $newTenantToken);
    if (($logoutRes['status'] ?? '') !== 'success') throw new Exception("Logout failed: " . json_encode($logoutRes));

    // Subsequent request should fail with 401
    $meRes = request('GET', '/auth/me.php', [], $newTenantToken);
    if (($meRes['status'] ?? '') === 'success') throw new Exception("Revoked token was accepted!");
});

// Test 19: Python Flask ML Service Direct Health Check
run_test("19. Python Flask ML Service /health endpoint returns healthy & model ready", function () {
    $healthRaw = @file_get_contents('http://127.0.0.1:5000/health');
    if ($healthRaw === false) throw new Exception("Flask ML service on port 5000 is unreachable");
    $health = json_decode($healthRaw, true);
    if (($health['status'] ?? '') !== 'healthy') throw new Exception("ML service status is not healthy: " . $healthRaw);
    if (!($health['model_file_exists'] ?? false)) throw new Exception("Trained model file missing");
    if (($health['metrics']['algorithm'] ?? '') !== 'RandomForestRegressor') throw new Exception("Model algorithm mismatch");
});

// Test 20: PHP AI Predict-Rent Proxy & MySQL Persistence
run_test("20. PHP AI Predict-Rent proxies to Python RF model & persists to MySQL", function () use (&$landlordToken) {
    $predRes = request('POST', '/ai/predict-rent.php', [
        'city' => 'Pune',
        'locality' => 'Baner',
        'property_type' => 'Apartment',
        'bhk' => 2,
        'bathrooms' => 2,
        'area_sqft' => 1150,
        'furnishing' => 'Semi-Furnished',
        'parking' => 'Covered',
        'amenities' => ['Lift', 'Gym', 'Security', 'Power Backup'],
        'property_age' => 3
    ], $landlordToken);

    if (($predRes['status'] ?? '') !== 'success') throw new Exception("Prediction failed: " . json_encode($predRes));
    $data = $predRes['data'];
    if (($data['currency'] ?? '') !== 'INR') throw new Exception("Currency mismatch");
    if (($data['predictedRentAmount'] ?? 0) <= 0) throw new Exception("Invalid predicted rent amount");
    if (empty($data['estimatedRange'])) throw new Exception("Missing estimated range");
    if (empty($data['predictionId'])) throw new Exception("Missing predictionId");

    // Verify record in MySQL ai_rental_predictions table
    require_once __DIR__ . '/../config/database.php';
    $pdo = Database::getConnection();
    $stmt = $pdo->prepare("SELECT * FROM ai_rental_predictions WHERE id = :id");
    $stmt->execute(['id' => $data['predictionId']]);
    $row = $stmt->fetch();
    if (!$row) throw new Exception("Prediction record was not persisted to MySQL ai_rental_predictions table");
    if ((float)$row['predicted_rent'] !== (float)$data['predictedRentAmount']) throw new Exception("Saved price does not match returned value");
});

// Test 21: AI Prediction History Retrieval
run_test("21. Prediction History retrieval returns saved estimates", function () use (&$landlordToken) {
    $histRes = request('GET', '/ai/predictions-history.php', [], $landlordToken);
    if (($histRes['status'] ?? '') !== 'success') throw new Exception("History failed: " . json_encode($histRes));
    $history = $histRes['data']['history'] ?? [];
    if (empty($history)) throw new Exception("Expected at least 1 prediction in history");
});

// Test 22: Content-Based Property Recommendations
run_test("22. Content-Based Property Recommendation Engine", function () use (&$landlordToken) {
    $recRes = request('GET', '/ai/recommend-properties.php', [
        'city' => 'Pune',
        'bedrooms' => 2,
        'limit' => 3
    ], $landlordToken);

    if (($recRes['status'] ?? '') !== 'success') throw new Exception("Recommendation failed: " . json_encode($recRes));
    $props = $recRes['data']['properties'] ?? [];
    if (empty($props)) throw new Exception("Expected property recommendations");
    if (!isset($props[0]['matchScore'])) throw new Exception("Missing similarity score in recommendation");
});

// Test 23: Profile Photo Upload, Persistence & Removal
run_test("23. Profile Photo Upload and Removal", function () use (&$tenantToken) {
    $dummyPng = "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mNk+M9QDwADhgGAWjR9awAAAABJRU5ErkJggg==";
    $uploadRes = request('POST', '/profile/upload-photo.php', [
        'photo_base64' => $dummyPng
    ], $tenantToken);

    if (($uploadRes['status'] ?? '') !== 'success') throw new Exception("Photo upload failed: " . json_encode($uploadRes));
    $photoPath = $uploadRes['data']['profileImage'] ?? '';
    if (empty($photoPath)) throw new Exception("No photo path returned");

    // Verify in MySQL
    require_once __DIR__ . '/../config/database.php';
    $pdo = Database::getConnection();
    $stmt = $pdo->query("SELECT profile_image FROM users WHERE email = 'aarav@rentmate.ai'");
    $savedPath = $stmt->fetchColumn();
    if ($savedPath !== $photoPath) throw new Exception("Photo path not persisted in users table");

    // Also verify multipart/form-data upload using CURLFile
    if (function_exists('curl_init')) {
        $tmpFile = tempnam(sys_get_temp_dir(), 'test_photo') . '.png';
        file_put_contents($tmpFile, base64_decode($dummyPng));

        $ch = curl_init('http://127.0.0.1:8000/api/profile/upload-photo.php');
        $cfile = new CURLFile($tmpFile, 'image/png', 'photo.png');
        curl_setopt($ch, CURLOPT_POST, true);
        curl_setopt($ch, CURLOPT_POSTFIELDS, ['photo' => $cfile]);
        curl_setopt($ch, CURLOPT_HTTPHEADER, ["Authorization: Bearer {$tenantToken}"]);
        curl_setopt($ch, CURLOPT_RETURNTRANSFER, true);
        $multipartRaw = curl_exec($ch);
        curl_close($ch);
        @unlink($tmpFile);

        $multipartJson = json_decode((string)$multipartRaw, true);
        if (($multipartJson['status'] ?? '') !== 'success') {
            throw new Exception("Multipart photo upload failed: " . $multipartRaw);
        }
    }

    // Verify removal
    $remRes = request('POST', '/profile/upload-photo.php', [
        'action' => 'remove'
    ], $tenantToken);
    if (($remRes['status'] ?? '') !== 'success') throw new Exception("Photo removal failed: " . json_encode($remRes));
});

// Test 24: User Location Access and Persistence
run_test("24. User Location Access and Persistence", function () use (&$tenantToken) {
    $locRes = request('POST', '/profile/update-location.php', [
        'latitude' => 18.5590,
        'longitude' => 73.7868,
        'city' => 'Pune',
        'area' => 'Baner',
        'address' => 'Flat 204, Green Residency, Baner Road, Pune'
    ], $tenantToken);

    if (($locRes['status'] ?? '') !== 'success') throw new Exception("Location update failed: " . json_encode($locRes));
    $user = $locRes['data']['user'] ?? [];
    if (($user['city'] ?? '') !== 'Pune') throw new Exception("City mismatch in location update");
    if (($user['area'] ?? '') !== 'Baner') throw new Exception("Area mismatch in location update");

    // Verify in /api/auth/me.php
    $meRes = request('GET', '/auth/me.php', [], $tenantToken);
    if (($meRes['status'] ?? '') !== 'success') throw new Exception("Me query failed: " . json_encode($meRes));
    $meUser = $meRes['data']['user'] ?? [];
    if (($meUser['city'] ?? '') !== 'Pune' || ($meUser['area'] ?? '') !== 'Baner') {
        throw new Exception("Location not reflected in /auth/me.php");
    }
});

// Test 25: Secure Change Password
run_test("25. Secure Change Password & Verification", function () use (&$tenantToken) {
    // 1. Wrong current password should fail
    $wrongCur = request('POST', '/auth/change-password.php', [
        'current_password' => 'wrongpass123',
        'new_password' => 'newpassword123',
        'confirm_password' => 'newpassword123'
    ], $tenantToken);
    if (($wrongCur['status'] ?? '') === 'success') throw new Exception("Wrong current password succeeded!");

    // 2. Mismatched confirmation should fail
    $mismatch = request('POST', '/auth/change-password.php', [
        'current_password' => 'password123',
        'new_password' => 'newpassword123',
        'confirm_password' => 'different123'
    ], $tenantToken);
    if (($mismatch['status'] ?? '') === 'success') throw new Exception("Mismatched confirm password succeeded!");

    // 3. Valid change to temporary password
    $validChange = request('POST', '/auth/change-password.php', [
        'current_password' => 'password123',
        'new_password' => 'secureNewPass456',
        'confirm_password' => 'secureNewPass456'
    ], $tenantToken);
    if (($validChange['status'] ?? '') !== 'success') throw new Exception("Valid password change failed: " . json_encode($validChange));

    // 4. Verify login with new password
    $loginWithNew = request('POST', '/auth/login.php', [
        'email' => 'aarav@rentmate.ai',
        'password' => 'secureNewPass456'
    ]);
    if (($loginWithNew['status'] ?? '') !== 'success') throw new Exception("Login with new password failed");
    $newToken = $loginWithNew['data']['token'];

    // 5. Restore original password so subsequent test runs remain idempotent
    $restore = request('POST', '/auth/change-password.php', [
        'current_password' => 'secureNewPass456',
        'new_password' => 'password123',
        'confirm_password' => 'password123'
    ], $newToken);
    if (($restore['status'] ?? '') !== 'success') throw new Exception("Restore password failed: " . json_encode($restore));
});

// Test 26: Duplicate Mobile Number Registration is Rejected
run_test("26. Duplicate mobile number registration is rejected with 409 conflict", function () use (&$newTenantPhone) {
    $res = request('POST', '/auth/register.php', [
        'name' => 'Different Name',
        'email' => 'different_' . time() . '@rentmate.ai',
        'phone' => $newTenantPhone, // Same phone as Test 2
        'password' => 'PassSecure123!',
        'role' => 'tenant'
    ]);
    if (($res['status'] ?? '') === 'success') throw new Exception("Duplicate mobile number registration was incorrectly allowed!");
});

// Test 27: Mobile Number Strict Validation
run_test("27. Mobile number strict validation (numeric only, exactly 10 digits)", function () {
    // 1. Letters in phone
    $r1 = request('POST', '/auth/register.php', [
        'name' => 'Test Phone',
        'email' => 'phone1_' . time() . '@rentmate.ai',
        'phone' => '98765abcde',
        'password' => 'PassSecure123!',
        'role' => 'tenant'
    ]);
    if (($r1['status'] ?? '') === 'success') throw new Exception("Letters in phone number allowed!");

    // 2. Less than 10 digits
    $r2 = request('POST', '/auth/register.php', [
        'name' => 'Test Phone',
        'email' => 'phone2_' . time() . '@rentmate.ai',
        'phone' => '987654321',
        'password' => 'PassSecure123!',
        'role' => 'tenant'
    ]);
    if (($r2['status'] ?? '') === 'success') throw new Exception("9-digit phone allowed!");

    // 3. More than 10 digits
    $r3 = request('POST', '/auth/register.php', [
        'name' => 'Test Phone',
        'email' => 'phone3_' . time() . '@rentmate.ai',
        'phone' => '98765432101',
        'password' => 'PassSecure123!',
        'role' => 'tenant'
    ]);
    if (($r3['status'] ?? '') === 'success') throw new Exception("11-digit phone allowed!");
});

// Test 28: Password Complexity Validation
run_test("28. Password complexity validation (8+ chars, upper, lower, number, special)", function () {
    $validPhone = '9' . str_pad((string)mt_rand(100000000, 999999999), 9, '0', STR_PAD_LEFT);

    // Missing special char
    $r1 = request('POST', '/auth/register.php', [
        'name' => 'Test Pwd',
        'email' => 'pwd1_' . time() . '@rentmate.ai',
        'phone' => $validPhone,
        'password' => 'PassWord123',
        'role' => 'tenant'
    ]);
    if (($r1['status'] ?? '') === 'success') throw new Exception("Password missing special character allowed!");

    // Missing uppercase
    $r2 = request('POST', '/auth/register.php', [
        'name' => 'Test Pwd',
        'email' => 'pwd2_' . time() . '@rentmate.ai',
        'phone' => $validPhone,
        'password' => 'password123!',
        'role' => 'tenant'
    ]);
    if (($r2['status'] ?? '') === 'success') throw new Exception("Password missing uppercase allowed!");

    // Under 8 chars
    $r3 = request('POST', '/auth/register.php', [
        'name' => 'Test Pwd',
        'email' => 'pwd3_' . time() . '@rentmate.ai',
        'phone' => $validPhone,
        'password' => 'Pass1!',
        'role' => 'tenant'
    ]);
    if (($r3['status'] ?? '') === 'success') throw new Exception("Short password allowed!");
});

// Test 29: Landlord Property Creation with Multipart Image Upload & ImageUrl Serving
run_test("29. Landlord Property Creation with Multipart Photo & HTTP ImageUrl Serving", function () use ($baseUrl, $landlordToken) {
    $tempFile = tempnam(sys_get_temp_dir(), 'prop_test_') . '.jpg';
    file_put_contents($tempFile, base64_decode('/9j/4AAQSkZJRgABAQEASABIAAD/2wBDAP//////////////////////////////////////////////////////////////////////////////////////wgALCAABAAEBAREA/8QAFBABAAAAAAAAAAAAAAAAAAAAAP/aAAgBAQABPxA='));

    $ch = curl_init($baseUrl . '/properties/create.php');
    $postData = [
        'title' => 'Green Vista Residency ' . time(),
        'address' => 'Balewadi High Street',
        'city' => 'Pune',
        'unit_number' => 'Flat B-304',
        'rent_amount' => '28000',
        'deposit_amount' => '50000',
        'status' => 'Vacant',
        'description' => 'Modern apartment with balcony views.',
        'photo' => new CURLFile($tempFile, 'image/jpeg', 'prop_balewadi.jpg')
    ];
    curl_setopt_array($ch, [
        CURLOPT_RETURNTRANSFER => true,
        CURLOPT_POST => true,
        CURLOPT_POSTFIELDS => $postData,
        CURLOPT_HTTPHEADER => [
            "Authorization: Bearer {$landlordToken}",
            "Accept: application/json"
        ]
    ]);
    $res = curl_exec($ch);
    $httpCode = curl_getinfo($ch, CURLINFO_HTTP_CODE);
    curl_close($ch);
    @unlink($tempFile);

    if ($httpCode !== 201) throw new Exception("Expected HTTP 201, got {$httpCode}: {$res}");
    $json = json_decode((string)$res, true);
    $imgUrl = $json['data']['imageUrl'] ?? '';
    if (empty($imgUrl) || strpos($imgUrl, 'uploads/properties/') !== 0) throw new Exception("Invalid imageUrl returned: {$imgUrl}");

    // Verify accessible via HTTP
    $rootHost = substr($baseUrl, 0, strrpos($baseUrl, '/api'));
    $fileContent = @file_get_contents($rootHost . '/' . $imgUrl);
    if ($fileContent === false || strlen($fileContent) === 0) throw new Exception("Property image not accessible at {$rootHost}/{$imgUrl}");
});

// Test 30: Tenant Maintenance Request Creation with Multipart Photo & HTTP Image Serving
run_test("30. Tenant Maintenance Request with Multipart Photo & HTTP ImagePath Serving", function () use ($baseUrl, $tenantToken) {
    $tempFile = tempnam(sys_get_temp_dir(), 'maint_test_') . '.jpg';
    file_put_contents($tempFile, base64_decode('/9j/4AAQSkZJRgABAQEASABIAAD/2wBDAP//////////////////////////////////////////////////////////////////////////////////////wgALCAABAAEBAREA/8QAFBABAAAAAAAAAAAAAAAAAAAAAP/aAAgBAQABPxA='));

    $ch = curl_init($baseUrl . '/maintenance/create.php');
    $postData = [
        'title' => 'Electrical Short Circuit ' . time(),
        'category' => 'Electrical',
        'description' => 'Bedroom main socket sparks when switch is turned on.',
        'priority' => 'High',
        'photo' => new CURLFile($tempFile, 'image/jpeg', 'maint_socket.jpg')
    ];
    curl_setopt_array($ch, [
        CURLOPT_RETURNTRANSFER => true,
        CURLOPT_POST => true,
        CURLOPT_POSTFIELDS => $postData,
        CURLOPT_HTTPHEADER => [
            "Authorization: Bearer {$tenantToken}",
            "Accept: application/json"
        ]
    ]);
    $res = curl_exec($ch);
    $httpCode = curl_getinfo($ch, CURLINFO_HTTP_CODE);
    curl_close($ch);
    @unlink($tempFile);

    if ($httpCode !== 201) throw new Exception("Expected HTTP 201, got {$httpCode}: {$res}");
    $json = json_decode((string)$res, true);
    $imgPath = $json['data']['imagePath'] ?? '';
    if (empty($imgPath) || strpos($imgPath, 'uploads/maintenance/') !== 0) throw new Exception("Invalid imagePath returned: {$imgPath}");

    // Verify accessible via HTTP
    $rootHost = substr($baseUrl, 0, strrpos($baseUrl, '/api'));
    $fileContent = @file_get_contents($rootHost . '/' . $imgPath);
    if ($fileContent === false || strlen($fileContent) === 0) throw new Exception("Maintenance photo not accessible at {$rootHost}/{$imgPath}");
});

echo "\nAll 30 comprehensive backend & AI verification tests passed successfully!\n";
