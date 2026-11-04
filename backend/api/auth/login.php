<?php
// RentMate AI - User Login API
declare(strict_types=1);

require_once __DIR__ . '/../../config/database.php';
require_once __DIR__ . '/../../config/cors.php';
require_once __DIR__ . '/../../middleware/auth.php';

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    send_error('Method Not Allowed', 405);
}

$input = get_request_data();
$email = strtolower(trim($input['email'] ?? ''));
$password = $input['password'] ?? '';
$requestedRole = isset($input['role']) ? strtolower(trim($input['role'])) : null;

if (empty($email) || empty($password)) {
    send_error('Email and password are required.', 400);
}

$pdo = Database::getConnection();

$stmt = $pdo->prepare("
    SELECT id, name, email, phone, password_hash, role, account_status, profile_image, latitude, longitude, city, area, address
    FROM users
    WHERE email = :email
    LIMIT 1
");
$stmt->execute(['email' => $email]);
$user = $stmt->fetch();

if (!$user || !password_verify($password, $user['password_hash'])) {
    send_error('Invalid email or password.', 401);
}

if ($user['account_status'] !== 'active') {
    send_error('Your account has been deactivated. Please contact support.', 403);
}

// Issue new session token
$userId = (int)$user['id'];
$token = issue_token($userId, $_SERVER['HTTP_USER_AGENT'] ?? 'Android Client');

audit_log($userId, 'USER_LOGIN', 'users', $userId, 'Successful login');

// Enrich user with active lease and property metadata
$leaseInfo = null;
if ($user['role'] === 'tenant') {
    $leaseStmt = $pdo->prepare("
        SELECT l.id AS lease_id, l.rent_amount, l.end_date, l.agreement_status,
               p.title AS property_name, p.address AS unit_details,
               landlord.name AS landlord_name
        FROM leases l
        INNER JOIN properties p ON l.property_id = p.id
        INNER JOIN users landlord ON l.landlord_id = landlord.id
        WHERE l.tenant_id = :tenant_id AND l.agreement_status = 'Active'
        ORDER BY l.id DESC
        LIMIT 1
    ");
    $leaseStmt->execute(['tenant_id' => $userId]);
    $leaseInfo = $leaseStmt->fetch() ?: null;
}

$userData = [
    'id' => (string)$user['id'],
    'name' => $user['name'],
    'email' => $user['email'],
    'phone' => $user['phone'],
    'role' => strtoupper($user['role']),
    'profileImage' => $user['profile_image'] ?? '',
    'latitude' => $user['latitude'] !== null ? (float)$user['latitude'] : null,
    'longitude' => $user['longitude'] !== null ? (float)$user['longitude'] : null,
    'city' => $user['city'] ?? '',
    'area' => $user['area'] ?? '',
    'address' => $user['address'] ?? '',
    'propertyName' => $leaseInfo['property_name'] ?? '',
    'unitDetails' => $leaseInfo['unit_details'] ?? '',
    'monthlyRent' => isset($leaseInfo['rent_amount']) ? '₹' . number_format((float)$leaseInfo['rent_amount']) : '',
    'leaseEnds' => isset($leaseInfo['end_date']) ? date('d F Y', strtotime($leaseInfo['end_date'])) : '',
    'landlordName' => $leaseInfo['landlord_name'] ?? ''
];

send_success('Login successful.', [
    'token' => $token,
    'user' => $userData
]);

