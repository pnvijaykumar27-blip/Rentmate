<?php
// Live End-to-End Registration & Auth Verification
declare(strict_types=1);

$baseUrl = 'http://127.0.0.1:8000/api';

function postJson(string $url, array $data): array {
    $ch = curl_init($url);
    curl_setopt($ch, CURLOPT_RETURNTRANSFER, true);
    curl_setopt($ch, CURLOPT_POST, true);
    curl_setopt($ch, CURLOPT_POSTFIELDS, json_encode($data));
    curl_setopt($ch, CURLOPT_HTTPHEADER, [
        'Content-Type: application/json',
        'Accept: application/json'
    ]);
    $response = curl_exec($ch);
    $httpCode = curl_getinfo($ch, CURLINFO_HTTP_CODE);
    curl_close($ch);
    return [
        'code' => $httpCode,
        'body' => json_decode((string)$response, true)
    ];
}

echo "=== RENTMATE AI REGISTRATION FLOW VERIFICATION ===\n\n";

$uniqueId = time() . '_' . rand(1000, 9999);
$newEmail = "liveuser_{$uniqueId}@rentmate.ai";
$newPhone = (string)rand(7000000000, 9999999999);
$newPassword = "PassSecure123!";

// 1. Valid registration
echo "[TEST 1] Register new user ($newEmail, phone: $newPhone)... ";
$res = postJson("$baseUrl/auth/register.php", [
    'name' => 'Live Test User',
    'email' => $newEmail,
    'phone' => $newPhone,
    'password' => $newPassword,
    'role' => 'tenant'
]);

if ($res['code'] === 201 && ($res['body']['status'] ?? '') === 'success') {
    echo "PASS (HTTP 201, User ID: {$res['body']['data']['user']['id']})\n";
} else {
    echo "FAIL (HTTP {$res['code']}): " . json_encode($res['body']) . "\n";
    exit(1);
}

// 2. Login with newly registered user
echo "[TEST 2] Login with newly registered user... ";
$loginRes = postJson("$baseUrl/auth/login.php", [
    'email' => $newEmail,
    'password' => $newPassword
]);

if ($loginRes['code'] === 200 && ($loginRes['body']['status'] ?? '') === 'success') {
    echo "PASS (HTTP 200, Token: " . substr($loginRes['body']['data']['token'], 0, 15) . "...)\n";
} else {
    echo "FAIL (HTTP {$loginRes['code']}): " . json_encode($loginRes['body']) . "\n";
    exit(1);
}

// 3. Duplicate email registration
echo "[TEST 3] Duplicate email registration rejection... ";
$dupEmailRes = postJson("$baseUrl/auth/register.php", [
    'name' => 'Duplicate Email User',
    'email' => $newEmail,
    'phone' => (string)rand(7000000000, 9999999999),
    'password' => $newPassword,
    'role' => 'tenant'
]);

if ($dupEmailRes['code'] === 409 && str_contains($dupEmailRes['body']['message'] ?? '', 'email')) {
    echo "PASS (HTTP 409: '{$dupEmailRes['body']['message']}')\n";
} else {
    echo "FAIL: Expected 409 with email duplicate message, got: " . json_encode($dupEmailRes) . "\n";
    exit(1);
}

// 4. Duplicate mobile number registration
echo "[TEST 4] Duplicate mobile number registration rejection... ";
$dupPhoneRes = postJson("$baseUrl/auth/register.php", [
    'name' => 'Duplicate Phone User',
    'email' => "another_{$uniqueId}@rentmate.ai",
    'phone' => $newPhone,
    'password' => $newPassword,
    'role' => 'tenant'
]);

if ($dupPhoneRes['code'] === 409 && str_contains($dupPhoneRes['body']['message'] ?? '', 'mobile')) {
    echo "PASS (HTTP 409: '{$dupPhoneRes['body']['message']}')\n";
} else {
    echo "FAIL: Expected 409 with mobile duplicate message, got: " . json_encode($dupPhoneRes) . "\n";
    exit(1);
}

// 5. Registration with +91 country code in mobile field (should normalize and accept)
$newEmail2 = "withplus91_{$uniqueId}@rentmate.ai";
$newPhoneRaw = "+91" . rand(7000000000, 9999999999);
echo "[TEST 5] Register user with '+91' mobile input ($newPhoneRaw)... ";
$plus91Res = postJson("$baseUrl/auth/register.php", [
    'name' => 'Plus 91 User',
    'email' => $newEmail2,
    'phone' => $newPhoneRaw,
    'password' => $newPassword,
    'role' => 'tenant'
]);

if ($plus91Res['code'] === 201 && ($plus91Res['body']['status'] ?? '') === 'success') {
    $storedPhone = $plus91Res['body']['data']['user']['phone'];
    if (strlen($storedPhone) === 10 && !str_contains($storedPhone, '+91')) {
        echo "PASS (HTTP 201, Normalized phone: '$storedPhone')\n";
    } else {
        echo "FAIL: Stored phone still has country code: '$storedPhone'\n";
        exit(1);
    }
} else {
    echo "FAIL: " . json_encode($plus91Res) . "\n";
    exit(1);
}

// 6. Mobile number invalid format (less than 10 digits or letters)
echo "[TEST 6] Invalid mobile number rejection... ";
$badPhoneRes = postJson("$baseUrl/auth/register.php", [
    'name' => 'Bad Phone User',
    'email' => "badphone_{$uniqueId}@rentmate.ai",
    'phone' => '98765',
    'password' => $newPassword,
    'role' => 'tenant'
]);

if ($badPhoneRes['code'] === 422) {
    echo "PASS (HTTP 422: '{$badPhoneRes['body']['message']}')\n";
} else {
    echo "FAIL: Expected 422, got " . json_encode($badPhoneRes) . "\n";
    exit(1);
}

// 7. Password complexity violation
echo "[TEST 7] Password complexity rejection... ";
$badPwdRes = postJson("$baseUrl/auth/register.php", [
    'name' => 'Bad Password User',
    'email' => "badpwd_{$uniqueId}@rentmate.ai",
    'phone' => (string)rand(7000000000, 9999999999),
    'password' => 'simple',
    'role' => 'tenant'
]);

if ($badPwdRes['code'] === 422) {
    echo "PASS (HTTP 422: '{$badPwdRes['body']['message']}')\n";
} else {
    echo "FAIL: Expected 422, got " . json_encode($badPwdRes) . "\n";
    exit(1);
}

echo "\nALL 7 REGISTRATION & AUTH INTEGRATION TESTS PASSED!\n";
